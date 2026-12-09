package com.example.zeroallergens

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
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
    CAMERA,
    ALLERGEN_PREFERENCES,
    ARTICLE_DETAIL
}

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        UserSubmissionsCache.init(applicationContext)
        AllergenPreferences.init(applicationContext)

        // Inicjalizacja Room Database i repozytorium z cache + sprawdzaniem sieci
        val database = AppDatabase.getInstance(applicationContext)
        val productRepository = ProductRepository(
            productDao = database.productDao(),
            context = applicationContext
        )

        setContent {
            val themeViewModel = remember { ThemeViewModel(application) }
            val isDarkTheme by themeViewModel.isDarkTheme.collectAsState()

            ZeroAllergensTheme(darkTheme = isDarkTheme) {
                var currentScreen by remember { mutableStateOf(AppScreen.SPLASH) }
                var selectedTab by remember { mutableStateOf(MainNavigationTab.HOME) }
                var selectedArticle by remember { mutableStateOf<NewsArticle?>(null) }
                var lastScannedBarcode by remember { mutableStateOf<String?>(null) }
                var productUiState by remember { mutableStateOf<ProductUiState>(ProductUiState.Idle) }
                val authViewModel = remember { AuthViewModel() }
                val homeViewModel = remember { HomeViewModel(productRepository) }

                fun loadProduct(barcode: String) {
                    lastScannedBarcode = barcode
                    productUiState = ProductUiState.Loading

                    lifecycleScope.launch {
                        productUiState = try {
                            when (val result = productRepository.getProduct(barcode)) {
                                is FetchResult.Found -> {
                                    // Zapisz do historii skanowania (tylko dla zalogowanych)
                                    authViewModel.saveToHistory(barcode, result.product)
                                    ProductUiState.Success(
                                        product = result.product,
                                        source = result.source
                                    )
                                }
                                is FetchResult.NotFound -> {
                                    // Online, ale produktu brak w żadnej bazie → pozwól zgłosić
                                    ProductUiState.ProductNotFound(barcode)
                                }
                                is FetchResult.Offline -> {
                                    // Offline i brak cache → zablokuj zgłaszanie
                                    ProductUiState.OfflineNotFound(barcode)
                                }
                                is FetchResult.NetworkError -> {
                                    ProductUiState.Error(result.message)
                                }
                            }
                        } catch (e: Exception) {
                            ProductUiState.Error("Wystąpił nieoczekiwany błąd. Spróbuj ponownie.")
                        }
                    }
                }

                fun searchProducts(query: String) {
                    productUiState = ProductUiState.SearchResults(
                        query = query,
                        products = emptyList(),
                        isSearching = true
                    )
                    lifecycleScope.launch {
                        try {
                            val results = productRepository.searchProductsByName(query)
                            productUiState = ProductUiState.SearchResults(
                                query = query,
                                products = results,
                                isSearching = false
                            )
                        } catch (e: Exception) {
                            productUiState = ProductUiState.SearchResults(
                                query = query,
                                products = emptyList(),
                                isSearching = false
                            )
                        }
                    }
                }

                fun displayProduct(product: Product) {
                    val barcode = product.code ?: product.effectiveImageUrl.hashCode().toString()
                    lastScannedBarcode = product.code
                    productUiState = ProductUiState.Success(
                        product = product,
                        source = if (product.isVerified) "Firebase" else "Wyszukiwanie produktu"
                    )
                    authViewModel.saveToHistory(barcode, product)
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
                            selectedTab = selectedTab,
                            onTabSelected = { selectedTab = it },
                            onArticleClick = { article ->
                                selectedArticle = article
                                currentScreen = AppScreen.ARTICLE_DETAIL
                            },
                            onStartScanClick = {
                                currentScreen = AppScreen.CAMERA
                            },
                            lastScannedBarcode = lastScannedBarcode,
                            productUiState = productUiState,
                            onProductAdded = { barcode ->
                                selectedTab = MainNavigationTab.SCANNER
                                loadProduct(barcode)
                            },
                            onHistoryItemClick = { barcode ->
                                currentScreen = AppScreen.HOME
                                selectedTab = MainNavigationTab.SCANNER
                                loadProduct(barcode)
                            },
                            onSearchQuerySubmit = { query ->
                                searchProducts(query)
                            },
                            onProductSelected = { product ->
                                displayProduct(product)
                            },
                            homeViewModel = homeViewModel,
                            authViewModel = authViewModel,
                            themeViewModel = themeViewModel,
                            onNavigateToAllergenPreferences = {
                                currentScreen = AppScreen.ALLERGEN_PREFERENCES
                            },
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
                                selectedTab = MainNavigationTab.SCANNER
                                loadProduct(barcode)
                            }
                        )
                    }
                    AppScreen.ALLERGEN_PREFERENCES -> {
                        AllergenPreferencesScreen(
                            onBack = {
                                currentScreen = AppScreen.HOME
                            }
                        )
                    }
                    AppScreen.ARTICLE_DETAIL -> {
                        val article = selectedArticle
                        if (article != null) {
                            ArticleDetailScreen(
                                article = article,
                                onBack = {
                                    currentScreen = AppScreen.HOME
                                },
                                onProductClick = { ean ->
                                    currentScreen = AppScreen.HOME
                                    selectedTab = MainNavigationTab.SCANNER
                                    loadProduct(ean)
                                }
                            )
                        } else {
                            currentScreen = AppScreen.HOME
                        }
                    }
                }
            }
        }
    }
}
