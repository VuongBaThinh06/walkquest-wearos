package com.walkquest.wear.presentation

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.material3.MaterialTheme
import com.walkquest.wear.presentation.ui.WalkQuestScreen
import com.walkquest.wear.presentation.viewmodel.WalkQuestViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        setContent {
            val permissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) { _ -> }

            LaunchedEffect(Unit) {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.BODY_SENSORS,
                        Manifest.permission.ACTIVITY_RECOGNITION
                    )
                )
            }

            val walkQuestViewModel: WalkQuestViewModel = viewModel(
                factory = WalkQuestViewModel.provideFactory(applicationContext)
            )
            val uiState by walkQuestViewModel.uiState.collectAsStateWithLifecycle()

            MaterialTheme {
                WalkQuestScreen(
                    uiState = uiState,
                    onToggleTracking = walkQuestViewModel::toggleTracking,
                    onReset = walkQuestViewModel::resetQuest
                )
            }
        }
    }
}