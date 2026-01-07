package com.wexec.sempati

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.wexec.sempati.core.common.GlobalUiViewModel
import com.wexec.sempati.core.common.LocalGlobalUiViewModel
import com.wexec.sempati.core.common_ui.ExoPlayerProvider
import com.wexec.sempati.core.common_ui.GlobalLoadingOverlay
import com.wexec.sempati.core.common_ui.NoInternetOverlay
import com.wexec.sempati.navigation.SetupNavGraph
import com.wexec.sempati.ui.theme.SempatiTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SempatiTheme {
                val navController = rememberNavController()

                val globalViewModel: GlobalUiViewModel = hiltViewModel()
                val isLoading by globalViewModel.isLoading.collectAsStateWithLifecycle()
                val isConnected by globalViewModel.isConnected.collectAsStateWithLifecycle()

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val permissionLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestPermission()
                    ) { isGranted ->
                        if (isGranted) {
                            Log.d("MainActivity", "Bildirim izni verildi ✅")
                        } else {
                            Log.d("MainActivity", "Bildirim izni reddedildi ❌")
                        }
                    }

                    LaunchedEffect(Unit) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }

                CompositionLocalProvider(
                    LocalGlobalUiViewModel provides globalViewModel
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        SetupNavGraph(navController = navController)
                        GlobalLoadingOverlay(isVisible = isLoading)
                        NoInternetOverlay(isVisible = !isConnected)
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ExoPlayerProvider.release()
    }
}
