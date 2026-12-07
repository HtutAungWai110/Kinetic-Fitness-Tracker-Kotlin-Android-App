package com.example.fitnessapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import com.example.fitnessapp.ui.components.NotificationToastHost
import com.example.fitnessapp.ui.navigation.FitnessNavGraph
import com.example.fitnessapp.ui.theme.FitnessAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as FitnessApplication).container
        setContent {
            FitnessAppTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    FitnessNavGraph(appContainer = appContainer)
                    NotificationToastHost(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .zIndex(1f),
                    )
                }
            }
        }
    }
}
