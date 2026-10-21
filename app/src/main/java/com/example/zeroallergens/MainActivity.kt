package com.example.zeroallergens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.zeroallergens.ui.theme.ZeroAllergensTheme

enum class AppScreen {
    HOME,
    CAMERA
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZeroAllergensTheme {
                var currentScreen by remember { mutableStateOf(AppScreen.HOME) }
                var lastScannedBarcode by remember { mutableStateOf<String?>(null) }

                when (currentScreen) {
                    AppScreen.HOME -> {
                        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                            HomeScreen(
                                onStartScanClick = {
                                    currentScreen = AppScreen.CAMERA
                                },
                                lastScannedBarcode = lastScannedBarcode,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                    AppScreen.CAMERA -> {
                        CameraScreen(
                            onClose = {
                                currentScreen = AppScreen.HOME
                            },
                            onBarcodeScanned = { barcode ->
                                lastScannedBarcode = barcode
                            }
                        )
                    }
                }
            }
        }
    }
}