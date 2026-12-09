package com.example.zeroallergens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource

enum class MainNavigationTab {
    HOME,
    SCANNER,
    SETTINGS
}

@Composable
fun MainScreen(
    selectedTab: MainNavigationTab,
    onTabSelected: (MainNavigationTab) -> Unit,
    onArticleClick: (NewsArticle) -> Unit,
    onStartScanClick: () -> Unit,
    lastScannedBarcode: String?,
    productUiState: ProductUiState,
    onProductAdded: (String) -> Unit,
    onHistoryItemClick: (String) -> Unit,
    onSearchQuerySubmit: (String) -> Unit = {},
    onProductSelected: (Product) -> Unit = {},
    homeViewModel: HomeViewModel? = null,
    authViewModel: AuthViewModel,
    themeViewModel: ThemeViewModel,
    onNavigateToAllergenPreferences: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val navItemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                NavigationBarItem(
                    selected = selectedTab == MainNavigationTab.HOME,
                    onClick = { onTabSelected(MainNavigationTab.HOME) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = stringResource(R.string.nav_home)
                        )
                    },
                    label = {
                        Text(stringResource(R.string.nav_home))
                    },
                    colors = navItemColors
                )

                NavigationBarItem(
                    selected = selectedTab == MainNavigationTab.SCANNER,
                    onClick = { onTabSelected(MainNavigationTab.SCANNER) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = stringResource(R.string.nav_scanner)
                        )
                    },
                    label = {
                        Text(stringResource(R.string.nav_scanner))
                    },
                    colors = navItemColors
                )

                NavigationBarItem(
                    selected = selectedTab == MainNavigationTab.SETTINGS,
                    onClick = { onTabSelected(MainNavigationTab.SETTINGS) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.nav_settings)
                        )
                    },
                    label = {
                        Text(stringResource(R.string.nav_settings))
                    },
                    colors = navItemColors
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        Crossfade(
            targetState = selectedTab,
            animationSpec = tween(durationMillis = 250),
            label = "BottomNavCrossfade",
            modifier = Modifier.fillMaxSize()
        ) { currentTab ->
            when (currentTab) {
                MainNavigationTab.HOME -> {
                    HomeFeedScreen(
                        onArticleClick = onArticleClick,
                        authViewModel = authViewModel,
                        onHistoryItemClick = onHistoryItemClick,
                        onProductSelected = { product ->
                            onProductSelected(product)
                            onTabSelected(MainNavigationTab.SCANNER)
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                    )
                }
                MainNavigationTab.SCANNER -> {
                    HomeScreen(
                        onStartScanClick = onStartScanClick,
                        lastScannedBarcode = lastScannedBarcode,
                        productUiState = productUiState,
                        onProductAdded = onProductAdded,
                        onHistoryItemClick = onHistoryItemClick,
                        onSearchQuerySubmit = onSearchQuerySubmit,
                        onProductSelected = onProductSelected,
                        homeViewModel = homeViewModel,
                        authViewModel = authViewModel,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                    )
                }
                MainNavigationTab.SETTINGS -> {
                    SettingsScreen(
                        themeViewModel = themeViewModel,
                        onNavigateToAllergenPreferences = onNavigateToAllergenPreferences,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                    )
                }
            }
        }
    }
}
