package com.example.zeroallergens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.zeroallergens.ui.theme.ZeroAllergensTheme
import kotlinx.coroutines.launch

enum class AppScreen {
    SPLASH,
    HOME,
    CAMERA
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        UserSubmissionsCache.init(applicationContext)
        setContent {
            ZeroAllergensTheme {
                var currentScreen by remember { mutableStateOf(AppScreen.SPLASH) }
                var lastScannedBarcode by remember { mutableStateOf<String?>(null) }
                var productUiState by remember { mutableStateOf<ProductUiState>(ProductUiState.Idle) }
                val authViewModel = remember { AuthViewModel() }

                fun loadProduct(barcode: String) {
                    lastScannedBarcode = barcode
                    productUiState = ProductUiState.Loading

                    lifecycleScope.launch {
                        try {
                            val result = ProductRepository.getProduct(barcode)
                            if (result.product != null) {
                                productUiState = ProductUiState.Success(
                                    product = result.product,
                                    source = result.source
                                )
                                // Zapisz do historii skanowania (tylko dla zalogowanych)
                                authViewModel.saveToHistory(barcode, result.product)
                            } else {
                                productUiState = ProductUiState.Error("Brak produktu w bazie Open Food Facts")
                            }
                        } catch (e: Exception) {
                            productUiState = ProductUiState.Error("Brak produktu w bazie Open Food Facts")
                        }
                    }
                }

                when (currentScreen) {
                    AppScreen.SPLASH -> {
                        SplashScreen(
                            onSplashFinished = {
                                currentScreen = AppScreen.HOME
                            }
                        )
                    }
                    AppScreen.HOME -> {
                        HomeScreen(
                            onStartScanClick = {
                                currentScreen = AppScreen.CAMERA
                            },
                            lastScannedBarcode = lastScannedBarcode,
                            productUiState = productUiState,
                            onProductAdded = { barcode ->
                                loadProduct(barcode)
                            },
                            // Kliknięcie karty historii zamyka profil i ładuje produkt
                            onHistoryItemClick = { barcode ->
                                currentScreen = AppScreen.HOME
                                loadProduct(barcode)
                            },
                            authViewModel = authViewModel,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    AppScreen.CAMERA -> {
                        CameraScreen(
                            onClose = {
                                currentScreen = AppScreen.HOME
                            },
                            onBarcodeScanned = { barcode ->
                                currentScreen = AppScreen.HOME
                                loadProduct(barcode)
                            }
                        )
                    }
                }
            }
        }
    }
}