package com.wexec.sempati

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.wexec.sempati.navigation.SetupNavGraph
import com.wexec.sempati.ui.theme.SempatiTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(

        )
        setContent {
            SempatiTheme {
                SetupNavGraph(rememberNavController())
            }
        }
    }
}