package com.example.zeroallergens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.zeroallergens.db.AppDatabase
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

        // Inicjalizacja Room Database i repozytorium z cache
        val database = AppDatabase.getInstance(applicationContext)
        val productRepository = ProductRepository(database.productDao())

        setContent {
            val themeViewModel = remember { ThemeViewModel(application) }
            val isDarkTheme by themeViewModel.isDarkTheme.collectAsState()

            ZeroAllergensTheme(darkTheme = isDarkTheme) {
                var currentScreen by remember { mutableStateOf(AppScreen.SPLASH) }
                var lastScannedBarcode by remember { mutableStateOf<String?>(null) }
                var productUiState by remember { mutableStateOf<ProductUiState>(ProductUiState.Idle) }
                val authViewModel = remember { AuthViewModel() }

                fun loadProduct(barcode: String) {
                    lastScannedBarcode = barcode
                    productUiState = ProductUiState.Loading

                    lifecycleScope.launch {
                        try {
                            val result = productRepository.getProduct(barcode)
                            when {
                                result.product != null -> {
                                    productUiState = ProductUiState.Success(
                                        product = result.product,
                                        source = result.source
                                    )
                                    // Zapisz do historii skanowania (tylko dla zalogowanych)
                                    authViewModel.saveToHistory(barcode, result.product)
                                }
                                result.errorMessage != null -> {
                                    // Tryb offline — czytelny komunikat po polsku
                                    productUiState = ProductUiState.Error(result.errorMessage)
                                }
                                else -> {
                                    productUiState = ProductUiState.Error("Brak produktu w bazie Open Food Facts")
                                }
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
                        MainScreen(
                            onStartScanClick = {
                                currentScreen = AppScreen.CAMERA
                            },
                            lastScannedBarcode = lastScannedBarcode,
                            productUiState = productUiState,
                            onProductAdded = { barcode ->
                                loadProduct(barcode)
                            },
                            onHistoryItemClick = { barcode ->
                                currentScreen = AppScreen.HOME
                                loadProduct(barcode)
                            },
                            authViewModel = authViewModel,
                            themeViewModel = themeViewModel,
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
