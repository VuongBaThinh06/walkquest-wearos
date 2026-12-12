package com.walkquest.wear.data.repository

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.health.services.client.HealthServices
import androidx.health.services.client.MeasureCallback
import androidx.health.services.client.data.Availability
import androidx.health.services.client.data.DataPointContainer
import androidx.health.services.client.data.DataType
import androidx.health.services.client.data.DeltaDataType
import com.google.common.util.concurrent.ListenableFuture
import com.walkquest.wear.domain.model.SensorSample
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.sin
import kotlin.random.Random

interface HealthSensorRepository {
    fun observeSensorStream(): Flow<SensorSample>
}

class WearHealthSensorRepository(
    context: Context
) : HealthSensorRepository {

    private val appContext = context.applicationContext
    private val measureClient = HealthServices.getClient(appContext).measureClient
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

    override fun observeSensorStream(): Flow<SensorSample> = callbackFlow {
        val supportsHardwareHeartRate = runCatching {
            val capabilities = measureClient.getCapabilitiesAsync().awaitResult()
            DataType.HEART_RATE_BPM in capabilities.supportedDataTypesMeasure
        }.getOrDefault(false)

        val stepSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        val receivedRealHardwareSample = AtomicBoolean(false)

        var stepListener: SensorEventListener? = null
        var measureCallback: MeasureCallback? = null

        if (supportsHardwareHeartRate) {
            var latestBpm = 78
            var pendingSteps = 0
            var initialStepCounterBaseline: Int? = null

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val rawSteps = event.values.firstOrNull()?.toInt() ?: return
                    val baseline = initialStepCounterBaseline ?: rawSteps.also {
                        initialStepCounterBaseline = it
                    }
                    val delta = (rawSteps - baseline).coerceAtLeast(0)
                    if (delta > 0) {
                        initialStepCounterBaseline = rawSteps
                        pendingSteps += delta
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            stepListener = listener

            if (stepSensor != null) {
                sensorManager?.registerListener(
                    listener,
                    stepSensor,
                    SensorManager.SENSOR_DELAY_NORMAL
                )
            }

            val callback = object : MeasureCallback {
                override fun onAvailabilityChanged(
                    dataType: DeltaDataType<*, *>,
                    availability: Availability
                ) = Unit

                override fun onDataReceived(data: DataPointContainer) {
                    val hrPoints = data.getData(DataType.HEART_RATE_BPM)
                    val reading = hrPoints.lastOrNull()?.value?.toInt()
                    if (reading != null && reading > 0) {
                        receivedRealHardwareSample.set(true)
                        latestBpm = reading
                        val stepsToEmit = pendingSteps
                        pendingSteps = 0
                        trySend(
                            SensorSample(
                                stepsDelta = stepsToEmit,
                                heartRateBpm = latestBpm,
                                isSimulated = false
                            )
                        )
                    }
                }
            }
            measureCallback = callback
            measureClient.registerMeasureCallback(DataType.HEART_RATE_BPM, callback)
        }

        // Watchdog: fall back to realistic walking cadence & heart-rate telemetry
        // if no physical PPG callback arrives within 2 seconds (e.g., Wear OS Emulator).
        val fallbackJob = launch {
            if (supportsHardwareHeartRate) {
                delay(2_000L)
            }
            if (!receivedRealHardwareSample.get()) {
                var tick = 0
                while (isActive && !receivedRealHardwareSample.get()) {
                    delay(1_000L)
                    tick++
                    val stepsPerSecond = Random.nextInt(3, 6)
                    val targetWave = 114.0 + 28.0 * sin(tick / 10.0) + Random.nextInt(-2, 3)
                    val simulatedBpm = targetWave.toInt().coerceIn(84, 168)

                    trySend(
                        SensorSample(
                            stepsDelta = stepsPerSecond,
                            heartRateBpm = simulatedBpm,
                            isSimulated = true
                        )
                    )
                }
            }
        }

        awaitClose {
            fallbackJob.cancel()
            stepListener?.let { listener ->
                if (stepSensor != null) {
                    sensorManager?.unregisterListener(listener)
                }
            }
            measureCallback?.let { callback ->
                measureClient.unregisterMeasureCallbackAsync(DataType.HEART_RATE_BPM, callback)
            }
        }
    }
}

private suspend fun <T> ListenableFuture<T>.awaitResult(): T =
    suspendCancellableCoroutine { continuation ->
        addListener(
            {
                try {
                    continuation.resume(get())
                } catch (e: Exception) {
                    continuation.resumeWithException(e)
                }
            },
            Runnable::run
        )
    }