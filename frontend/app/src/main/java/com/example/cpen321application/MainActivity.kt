package com.example.cpen321application

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.cpen321application.navigation.AppNavHost
import com.example.cpen321application.network.HttpConnections
import com.example.cpen321application.ui.theme.FabricateTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        HttpConnections.watchNetwork(applicationContext)
        enableEdgeToEdge()
        setContent {
            FabricateTheme {
                AppNavHost()
            }
        }
    }
}
