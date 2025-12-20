package com.wexec.sempati

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.wexec.sempati.core.common.GlobalUiViewModel
import com.wexec.sempati.core.common.LocalGlobalUiViewModel
import com.wexec.sempati.core.common_ui.GlobalLoadingOverlay
import com.wexec.sempati.core.common_ui.NoInternetOverlay // Yeni eklediğimiz
import com.wexec.sempati.navigation.SetupNavGraph
import com.wexec.sempati.ui.theme.SempatiTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SempatiTheme {
                val navController = rememberNavController()

                val globalViewModel: GlobalUiViewModel = hiltViewModel()
                val isLoading by globalViewModel.isLoading.collectAsStateWithLifecycle()
                val isConnected by globalViewModel.isConnected.collectAsStateWithLifecycle()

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
}