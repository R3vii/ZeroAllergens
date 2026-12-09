package com.example.zeroallergens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.zeroallergens.ui.theme.AllergenTheme
import com.example.zeroallergens.ui.theme.PoppinsFont
import kotlinx.coroutines.launch

private data class FeedCategoryOption(
    val key: String,
    val labelRes: Int
)

private val FEED_CATEGORIES = listOf(
    FeedCategoryOption("Wszystkie", R.string.feed_cat_all),
    FeedCategoryOption("Poradnik zakupowy", R.string.feed_cat_guide),
    FeedCategoryOption("Ostrzeżenia", R.string.feed_cat_warnings),
    FeedCategoryOption("Nowości", R.string.feed_cat_news)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeFeedScreen(
    onArticleClick: (NewsArticle) -> Unit,
    authViewModel: AuthViewModel = remember { AuthViewModel() },
    onHistoryItemClick: (String) -> Unit = {},
    onProductSelected: (Product) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember(context) { NewsFeedRepository(context.applicationContext) }
    val scope = rememberCoroutineScope()
    val currentUser by authViewModel.currentUser.collectAsState()

    var articles by remember { mutableStateOf<List<NewsArticle>>(emptyList()) }
    var isRefreshing by remember { mutableStateOf(false) }
    var isOffline by remember { mutableStateOf(false) }
    var selectedCategory by rememberSaveable { mutableStateOf("Wszystkie") }
    var showProfileSheet by remember { mutableStateOf(false) }
    var showAdminPanel by remember { mutableStateOf(false) }

    // Natychmiastowy odczyt cache + odświeżenie w tle jeśli minęło > 15 minut
    LaunchedEffect(Unit) {
        val initialCached = repository.getCachedOrFallbackArticles()
        if (articles.isEmpty()) {
            articles = initialCached
        }
        val result = repository.loadArticles(forceRefresh = false)
        articles = result.articles
        isOffline = result.isOffline
    }

    val filteredArticles by remember {
        derivedStateOf {
            if (selectedCategory == "Wszystkie") {
                articles
            } else {
                articles.filter { it.category.equals(selectedCategory, ignoreCase = true) }
            }
        }
    }

    Scaffold(
        topBar = {
            ZeroAllergensTopBar(
                subtitle = stringResource(R.string.subtitle_feed),
                currentUser = currentUser,
                onAccountClick = { showProfileSheet = true },
                onAdminClick = { showAdminPanel = true }
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

        // Dyskretna informacja o trybie offline
        AnimatedVisibility(
            visible = isOffline,
            enter = fadeIn(tween(200)) + expandVertically(tween(200)),
            exit = fadeOut(tween(150)) + shrinkVertically(tween(150))
        ) {
            val statusColors = AllergenTheme.statusColors
            Surface(
                color = statusColors.warningBg,
                border = BorderStroke(1.dp, statusColors.warningBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WifiOff,
                        contentDescription = null,
                        tint = statusColors.warningIcon,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.offline_feed_banner),
                        style = MaterialTheme.typography.labelMedium,
                        color = statusColors.warningText,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Pasek filtrowania po kategorii
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
        ) {
            items(
                items = FEED_CATEGORIES,
                key = { it.key },
                contentType = { "category_chip" }
            ) { category ->
                val isSelected = selectedCategory == category.key
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedCategory = category.key },
                    label = {
                        Text(
                            text = stringResource(category.labelRes),
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
            }
        }

        // Lista artykułów z Pull-to-Refresh (Material 3 PullToRefreshBox)
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                scope.launch {
                    isRefreshing = true
                    val result = repository.loadArticles(forceRefresh = true)
                    articles = result.articles
                    isOffline = result.isOffline
                    isRefreshing = false
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            if (filteredArticles.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Newspaper,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.feed_empty_category),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = filteredArticles,
                        key = { it.id.ifBlank { it.title } },
                        contentType = { "news_article" }
                    ) { article ->
                        NewsArticleCard(
                            article = article,
                            onClick = { onArticleClick(article) }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
    }

    if (showProfileSheet) {
        ProfileBottomSheet(
            authViewModel = authViewModel,
            onDismiss = { showProfileSheet = false },
            onHistoryItemClick = { barcode ->
                showProfileSheet = false
                onHistoryItemClick(barcode)
            },
            onFavoriteProductClick = { product ->
                showProfileSheet = false
                onProductSelected(product)
            }
        )
    }

    if (showAdminPanel && currentUser.isAdmin) {
        AdminPanelBottomSheet(
            onDismiss = { showAdminPanel = false }
        )
    }
}

@Composable
private fun NewsArticleCard(
    article: NewsArticle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusColors = AllergenTheme.statusColors
    val isWarningCategory = article.category.equals("Ostrzeżenia", ignoreCase = true)

    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(220))
            .clickable { onClick() }
            .bounceClick(minScale = 0.985f),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Szerokie zdjęcie na górze karty
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(184.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                AsyncImage(
                    model = article.imageUrl.takeIf { it.isNotBlank() },
                    contentDescription = article.title,
                    contentScale = ContentScale.Crop,
                    placeholder = rememberVectorPainter(Icons.Default.Newspaper),
                    error = rememberVectorPainter(Icons.Default.Newspaper),
                    fallback = rememberVectorPainter(Icons.Default.Newspaper),
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Kategoria (AssistChip) + data publikacji
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AssistChip(
                        onClick = onClick,
                        label = {
                            Text(
                                text = article.category.ifBlank { "Aktualności" },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isWarningCategory) statusColors.warningText else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (isWarningCategory) {
                                statusColors.warningBg
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            }
                        ),
                        border = null,
                        shape = RoundedCornerShape(20.dp)
                    )

                    if (article.publishedAt.isNotBlank()) {
                        Text(
                            text = article.publishedAt,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Wyraźny, pogrubiony tytuł
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Krótki opis (summary)
                Text(
                    text = article.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                // Sekcja powiązanych produktów
                if (article.relatedProducts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = pluralStringResource(
                                        R.plurals.related_products_check,
                                        article.relatedProducts.size,
                                        article.relatedProducts.size
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatRelatedProductsLabel(count: Int): String {
    val noun = when {
        count == 1 -> "produkt"
        count % 10 in 2..4 && count % 100 !in 12..14 -> "produkty"
        else -> "produktów"
    }
    return "Sprawdź $count $noun"
}
