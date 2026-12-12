package com.walkquest.wear.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import com.walkquest.wear.domain.model.HeartRateZone
import com.walkquest.wear.domain.model.WalkQuestUiState
import java.util.Locale

@Composable
fun WalkQuestScreen(
    uiState: WalkQuestUiState,
    onToggleTracking: () -> Unit,
    onReset: () -> Unit
) {
    val listState = rememberScalingLazyListState()

    AppScaffold(
        timeText = { TimeText() }
    ) {
        ScreenScaffold(scrollState = listState) {
            ScalingLazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = 28.dp,
                    bottom = 36.dp,
                    start = 12.dp,
                    end = 12.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    QuestDialHero(uiState = uiState)
                }

                item {
                    HeartRateAndXpCard(uiState = uiState)
                }

                item {
                    SessionStatsCard(uiState = uiState)
                }

                item {
                    Button(
                        onClick = onToggleTracking,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = if (uiState.isTracking) {
                                Icons.Rounded.Pause
                            } else {
                                Icons.Rounded.PlayArrow
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (uiState.isTracking) "Pause Quest" else "Start Quest",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                item {
                    FilledTonalButton(
                        onClick = onReset,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = uiState.totalSteps > 0 || uiState.elapsedSeconds > 0L
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Reset Session",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                item {
                    Text(
                        text = if (uiState.isSimulatedSensor) {
                            "Sensor: Emulator Telemetry"
                        } else {
                            "Sensor: Health Services API"
                        },
                        style = MaterialTheme.typography.bodyExtraSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun QuestDialHero(uiState: WalkQuestUiState) {
    Box(
        modifier = Modifier.size(146.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            progress = { uiState.questProgress },
            modifier = Modifier.fillMaxSize(),
            strokeWidth = 6.dp
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Text(
                text = "LVL ${uiState.activeQuest.level}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${uiState.totalSteps}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "/ ${uiState.activeQuest.targetSteps} steps",
                style = MaterialTheme.typography.bodyExtraSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = uiState.activeQuest.title,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HeartRateAndXpCard(uiState: WalkQuestUiState) {
    val zoneColor = zoneAccentColor(uiState.heartRateZone)

    Card(
        onClick = {},
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = "Heart Rate",
                    tint = zoneColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = "${uiState.currentHeartRateBpm} BPM",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = uiState.heartRateZone.label,
                        style = MaterialTheme.typography.bodyExtraSmall,
                        color = zoneColor
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "+${uiState.xpEarned} XP",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${uiState.heartRateZone.xpMultiplier}x boost",
                    style = MaterialTheme.typography.bodyExtraSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SessionStatsCard(uiState: WalkQuestUiState) {
    Card(
        onClick = {},
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatColumn(label = "Time", value = formatDuration(uiState.elapsedSeconds))
            StatColumn(label = "Dist", value = String.format(Locale.US, "%.2fkm", uiState.distanceKm))
            StatColumn(label = "Burn", value = "${uiState.caloriesBurned}kcal")
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyExtraSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

private fun zoneAccentColor(zone: HeartRateZone): Color {
    return when (zone) {
        HeartRateZone.RESTING -> Color(0xFF81D4FA)
        HeartRateZone.WARM_UP -> Color(0xFFA5D6A7)
        HeartRateZone.FAT_BURN -> Color(0xFFFFE082)
        HeartRateZone.CARDIO -> Color(0xFFFFAB91)
        HeartRateZone.PEAK -> Color(0xFFEF9A9A)
    }
}

private fun formatDuration(totalSeconds: Long): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}