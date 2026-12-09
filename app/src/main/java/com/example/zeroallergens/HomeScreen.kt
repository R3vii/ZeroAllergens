package com.example.zeroallergens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.CenterFocusWeak
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.zeroallergens.ui.theme.AllergenTheme
import com.example.zeroallergens.ui.theme.PoppinsFont
import com.example.zeroallergens.ui.theme.ZeroAllergensTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onStartScanClick: () -> Unit,
    lastScannedBarcode: String? = null,
    productUiState: ProductUiState = ProductUiState.Idle,
    onProductAdded: (String) -> Unit = {},
    onHistoryItemClick: (String) -> Unit = {},
    onSearchQuerySubmit: (String) -> Unit = {},
    onProductSelected: (Product) -> Unit = {},
    homeViewModel: HomeViewModel? = null,
    authViewModel: AuthViewModel = remember { AuthViewModel() },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val currentUser by authViewModel.currentUser.collectAsState()
    val photoSearchState by homeViewModel?.photoSearchState?.collectAsState()
        ?: remember { mutableStateOf<PhotoSearchState>(PhotoSearchState.Idle) }
    var showAddProductSheet by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }
    var showAdminPanel by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val statusColors = AllergenTheme.statusColors

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_logo),
                                    contentDescription = "Logo ZeroAllergens",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) {
                                    append("Zero")
                                }
                                withStyle(SpanStyle(color = statusColors.brandAccent)) {
                                    append("Allergens")
                                }
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            fontFamily = PoppinsFont,
                            letterSpacing = 1.sp
                        )
                    }
                },
                actions = {
                    // Przycisk Panelu Admina (widoczny tylko dla revi.pingwin23@gmail.com)
                    if (currentUser.isAdmin) {
                        IconButton(
                            onClick = { showAdminPanel = true },
                            modifier = Modifier.padding(start = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Panel Administratora",
                                tint = statusColors.adminAccent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    // Przycisk Profilu
                    IconButton(
                        onClick = { showProfileSheet = true },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        if (!currentUser?.photoUrl?.toString().isNullOrBlank()) {
                            AsyncImage(
                                model = currentUser?.photoUrl,
                                contentDescription = "Profil użytkownika",
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Profil użytkownika",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Sprawdź bezpieczeństwo produktu",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Zeskanuj kod kreskowy i dowiedz się więcej o składnikach",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(24.dp))

            // Stan: Wyniki wyszukiwania ze zdjęcia produktu (PhotoSearchState)
            if (photoSearchState !is PhotoSearchState.Idle) {
                PhotoSearchResultsCard(
                    state = photoSearchState,
                    onQuerySubmit = { query -> homeViewModel?.searchByQuery(query) },
                    onProductClick = onProductSelected,
                    onDismiss = { homeViewModel?.dismissPhotoSearch() },
                    onScanBarcodeClick = onStartScanClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                )
            }

            // Stan: Wyniki wyszukiwania ze zdjęcia przodu produktu lub po nazwie
            if (productUiState is ProductUiState.SearchResults) {
                SearchResultsSection(
                    searchState = productUiState,
                    onQuerySubmit = onSearchQuerySubmit,
                    onProductClick = onProductSelected,
                    onScanAgainClick = onStartScanClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                )
            }

            // Stan ładowania z animacją
            AnimatedVisibility(
                visible = productUiState is ProductUiState.Loading,
                enter = fadeIn(animationSpec = tween(400)) + expandVertically(animationSpec = tween(400)),
                exit = fadeOut(animationSpec = tween(200)) + shrinkVertically(animationSpec = tween(200))
            ) {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(44.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 4.dp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Pobieranie danych z internetu...",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        if (lastScannedBarcode != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Kod: $lastScannedBarcode",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            // Stan sukcesu z animacją (ResultCard z AnimatedVisibility: slideInVertically + fadeIn + scaleIn)
            val successProduct = (productUiState as? ProductUiState.Success)?.product
            val successSource = (productUiState as? ProductUiState.Success)?.source
            val favoritesRepository = remember(context) { FavoritesRepository(context.applicationContext) }
            val effectiveSuccessEan = remember(successProduct, lastScannedBarcode) {
                if (successProduct != null) {
                    FavoritesRepository.resolveEan(successProduct, lastScannedBarcode)
                } else {
                    ""
                }
            }
            val isSuccessFavorite by favoritesRepository
                .isFavorite(effectiveSuccessEan)
                .collectAsState(initial = false)

            ResultCard(
                product = successProduct,
                lastScannedBarcode = lastScannedBarcode,
                source = successSource,
                isFavorite = isSuccessFavorite,
                onToggleFavorite = {
                    val prod = successProduct ?: return@ResultCard
                    scope.launch {
                        val added = favoritesRepository.toggleFavorite(prod, lastScannedBarcode)
                        snackbarHostState.showSnackbar(
                            message = if (added) "Dodano do ulubionych" else "Usunięto z ulubionych"
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                ingredientsContent = { prod, gStatus ->
                    val rawIngredients = prod.ingredientsText ?: prod.ingredients_text
                    IngredientsSection(
                        ingredientsText = rawIngredients,
                        glutenStatus = gStatus
                    )
                }
            )

            // Sekcja „Podobne produkty” dla aktualnie wyświetlanego wyniku
            var similarProductsForCurrent by remember(successProduct) { mutableStateOf<List<SimilarProduct>>(emptyList()) }
            LaunchedEffect(successProduct, lastScannedBarcode) {
                if (successProduct != null) {
                    similarProductsForCurrent = SimilarProductsFinder.findSimilarByProduct(
                        context = context,
                        product = successProduct,
                        currentBarcode = lastScannedBarcode
                    )
                } else {
                    similarProductsForCurrent = emptyList()
                }
            }

            if (successProduct != null && similarProductsForCurrent.isNotEmpty()) {
                SimilarProductsSection(
                    similarProducts = similarProductsForCurrent,
                    onProductClick = { item ->
                        onProductAdded(item.barcode)
                    },
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }

            // ── Stan: Błąd ogólny ──────────────────────────────────────────────────
            AnimatedVisibility(
                visible = productUiState is ProductUiState.Error,
                enter = fadeIn(animationSpec = tween(400)) + expandVertically(animationSpec = tween(400)),
                exit = fadeOut(animationSpec = tween(200)) + shrinkVertically(animationSpec = tween(200))
            ) {
                if (productUiState is ProductUiState.Error) {
                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = statusColors.dangerBg,
                                modifier = Modifier.size(52.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = statusColors.dangerIcon,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = productUiState.message,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            if (lastScannedBarcode != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Kod: $lastScannedBarcode",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }

            // ── Stan: Produkt nie znaleziony (ONLINE) — przycisk zgłaszania aktywny ──
            AnimatedVisibility(
                visible = productUiState is ProductUiState.ProductNotFound,
                enter = fadeIn(animationSpec = tween(400)) + expandVertically(animationSpec = tween(400)),
                exit = fadeOut(animationSpec = tween(200)) + shrinkVertically(animationSpec = tween(200))
            ) {
                if (productUiState is ProductUiState.ProductNotFound) {
                    ProductNotFoundCard(
                        barcode = productUiState.barcode,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        onAddProductClick = {
                            if (currentUser == null) {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = "Zaloguj się przez Google, aby zgłosić nowy produkt."
                                    )
                                }
                                showProfileSheet = true
                            } else {
                                showAddProductSheet = true
                            }
                        }
                    )
                }
            }

            // ── Stan: Produkt nie znaleziony (OFFLINE) — BRAK przycisku zgłaszania ──
            AnimatedVisibility(
                visible = productUiState is ProductUiState.OfflineNotFound,
                enter = fadeIn(animationSpec = tween(400)) + expandVertically(animationSpec = tween(400)),
                exit = fadeOut(animationSpec = tween(200)) + shrinkVertically(animationSpec = tween(200))
            ) {
                if (productUiState is ProductUiState.OfflineNotFound) {
                    OfflineWarningCard(
                        barcode = productUiState.barcode,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp)
                    )
                }
            }

            // Stan początkowy z poprzednim kodem kreskowym
            if (productUiState is ProductUiState.Idle && lastScannedBarcode != null) {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Ostatnio zeskanowany produkt:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = lastScannedBarcode,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Button(
                onClick = onStartScanClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .bounceClick()
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.barcode_scanner_24),
                    contentDescription = "Skanuj kod kreskowy",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (lastScannedBarcode == null && productUiState is ProductUiState.Idle) "Skanuj produkt" else "Skanuj kolejny produkt",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // ModalBottomSheet profilu użytkownika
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

    // Panel Administratora (wyłącznie dla revi.pingwin23@gmail.com)
    if (showAdminPanel && currentUser.isAdmin) {
        AdminPanelBottomSheet(
            onDismiss = { showAdminPanel = false }
        )
    }

    // ModalBottomSheet z formularzem zgłaszania produktu
    if (showAddProductSheet && lastScannedBarcode != null) {
        AddProductBottomSheet(
            barcode = lastScannedBarcode,
            userId = currentUser?.uid ?: "",
            onDismiss = { showAddProductSheet = false },
            onSubmitSuccess = {
                showAddProductSheet = false
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = "Dziękujemy! Zgłoszenie zostało przesłane i czeka na sprawdzenie przez administratora."
                    )
                }
                onProductAdded(lastScannedBarcode)
            },
            onError = { errorMsg ->
                scope.launch {
                    snackbarHostState.showSnackbar(errorMsg)
                }
            }
        )
    }
}

// ---------------------------------------------------------------------------
// Sekcja składników: Wykryte alergeny (chipy) + Pełny skład z wyróżnieniami
// ---------------------------------------------------------------------------

/**
 * Sekcja składników:
 * 1. Sekcja Ostrzeżeń (na górze) – wyświetla podetykietę "Wykryte alergeny:" oraz wyłącznie
 *    groźne składniki jako czerwone kafelki AssistChip z ikoną ostrzeżenia. Kliknięcie otwiera ModalBottomSheet.
 * 2. Sekcja Pełnego Składu (poniżej) – elegancki akapit w czystej karcie z automatycznym wyróżnieniem
 *    słów glutenowych za pomocą buildAnnotatedString (kolor czerwony, pogrubienie, tło).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun IngredientsSection(
    ingredientsText: String?,
    glutenStatus: GlutenStatus
) {
    var selectedIngredient by remember { mutableStateOf<String?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    if (ingredientsText.isNullOrBlank()) {
        Text(
            text = "Skład:",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Brak informacji o składzie",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
        return
    }

    // Wykrywanie składników do kafelków ostrzeżeń poza wątkiem głównym (Dispatchers.Default)
    val detectedWarningIngredients by produceState(
        initialValue = emptyList<WarningIngredient>(),
        key1 = ingredientsText,
        key2 = glutenStatus
    ) {
        value = withContext(Dispatchers.Default) {
            val rawTokens = ingredientsText
                .split(Regex("[,;:()\\[\\]{}]"))
                .map { token ->
                    token.trim().trim { it in " :,.;%()[]{}\"'-–—" }
                }
                .filter { it.isNotBlank() }

            val warningItems = mutableListOf<WarningIngredient>()
            val seen = mutableSetOf<String>()

            rawTokens.forEach { token ->
                val hasRed = AllergenChecker.findMatchingDirectAllergen(token) != null || AllergenChecker.findGlutenKeyword(token) != null
                val hasOrange = AllergenChecker.findMatchingMayContainAllergen(token) != null || AllergenChecker.findUncertainKeyword(token) != null
                val lower = token.lowercase()
                if (hasRed && seen.add(lower)) {
                    warningItems.add(WarningIngredient(token, isDangerous = true))
                } else if (hasOrange && seen.add(lower)) {
                    warningItems.add(WarningIngredient(token, isDangerous = false))
                }
            }

            if (warningItems.isNotEmpty()) {
                warningItems
            } else when (glutenStatus) {
                is GlutenStatus.Dangerous -> glutenStatus.foundGlutenSources.map {
                    WarningIngredient(it, isDangerous = true)
                }
                is GlutenStatus.MayContain -> glutenStatus.uncertainIngredients.map {
                    WarningIngredient(it, isDangerous = false)
                }
                else -> emptyList()
            }
        }
    }

    // 1. Sekcja Ostrzeżeń (na górze) – tylko gdy wykryto groźne lub niepewne składniki
    val statusColors = AllergenTheme.statusColors
    if (detectedWarningIngredients.isNotEmpty()) {
        Text(
            text = "Wykryte alergeny i potencjalne źródła:",
            style = MaterialTheme.typography.labelMedium,
            color = if (detectedWarningIngredients.any { it.isDangerous }) statusColors.dangerText else statusColors.warningText,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            detectedWarningIngredients.forEach { item ->
                val (chipBg, chipBorder, chipText, iconTint) = if (item.isDangerous) {
                    Quad(statusColors.dangerBg, statusColors.dangerBorder, statusColors.dangerText, statusColors.dangerIcon)
                } else {
                    Quad(statusColors.warningBg, statusColors.warningBorder, statusColors.warningText, statusColors.warningIcon)
                }

                AssistChip(
                    onClick = {
                        selectedIngredient = item.name
                        scope.launch { sheetState.show() }
                    },
                    label = {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = chipText
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = if (item.isDangerous) "Zawiera gluten" else "Może zawierać gluten",
                            tint = iconTint,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = chipBg
                    ),
                    border = BorderStroke(1.dp, chipBorder),
                    shape = RoundedCornerShape(10.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
    }

    // 2. Sekcja Pełnego Składu (poniżej) – elegancki akapit w czystej karcie
    Text(
        text = "Pełny skład:",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Medium
    )
    Spacer(modifier = Modifier.height(8.dp))

    val annotatedIngredients by produceState(
        initialValue = buildAnnotatedString { append(ingredientsText) },
        key1 = ingredientsText
    ) {
        value = withContext(Dispatchers.Default) {
            buildAnnotatedString {
                append(ingredientsText)

                // Lista zablokowanych zakresów znaków, aby dłuższe frazy nie były nadpisywane
                val highlightedRanges = mutableListOf<IntRange>()

                // 1. Podświetlenie słów z pomarańczowej listy (najpierw najdłuższe frazy, np. "może zawierać gluten")
                AllergenChecker.ORANGE_KEYWORDS
                    .sortedByDescending { it.length }
                    .forEach { keyword ->
                        val regex = AllergenChecker.createWordRegex(keyword)
                        regex.findAll(ingredientsText).forEach { matchResult ->
                            val range = matchResult.range
                            val overlaps = highlightedRanges.any { existing ->
                                maxOf(range.first, existing.first) <= minOf(range.last, existing.last)
                            }
                            if (!overlaps) {
                                highlightedRanges.add(range)
                                addStyle(
                                    style = SpanStyle(
                                        color = statusColors.warningText,
                                        fontWeight = FontWeight.Bold,
                                        background = statusColors.warningBg
                                    ),
                                    start = range.first,
                                    end = range.last + 1
                                )
                            }
                        }
                    }

                // 2. Podświetlenie słów z czerwonej listy (pewny gluten - tylko poza zablokowanymi zakresami)
                AllergenChecker.RED_KEYWORDS
                    .sortedByDescending { it.length }
                    .forEach { keyword ->
                        val regex = AllergenChecker.createWordRegex(keyword)
                        regex.findAll(ingredientsText).forEach { matchResult ->
                            val range = matchResult.range
                            val overlaps = highlightedRanges.any { existing ->
                                maxOf(range.first, existing.first) <= minOf(range.last, existing.last)
                            }
                            if (!overlaps) {
                                highlightedRanges.add(range)
                                addStyle(
                                    style = SpanStyle(
                                        color = statusColors.dangerText,
                                        fontWeight = FontWeight.Bold,
                                        background = statusColors.dangerBg
                                    ),
                                    start = range.first,
                                    end = range.last + 1
                                )
                            }
                        }
                    }
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = annotatedIngredients,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(16.dp)
        )
    }

    // ModalBottomSheet ze szczegółami klikniętego alergenu
    if (selectedIngredient != null) {
        IngredientDetailSheet(
            ingredientName = selectedIngredient!!,
            sheetState = sheetState,
            onDismiss = {
                scope.launch { sheetState.hide() }
                selectedIngredient = null
            }
        )
    }
}

/**
 * Model pomocniczy dla kafelków ostrzeżeń.
 */
private data class WarningIngredient(
    val name: String,
    val isDangerous: Boolean // true: czerwony (pewny gluten), false: pomarańczowy (może zawierać gluten)
)

/**
 * Pomocnicza czwórka wartości.
 */
private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

/**
 * Dolny panel z nazwą składnika, plakietką statusu i opisem.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IngredientDetailSheet(
    ingredientName: String,
    sheetState: androidx.compose.material3.SheetState,
    onDismiss: () -> Unit
) {
    val redKeyword = AllergenChecker.findGlutenKeyword(ingredientName)
    val orangeKeyword = AllergenChecker.findUncertainKeyword(ingredientName)
    val isDangerous = redKeyword != null
    val isUncertain = !isDangerous && (orangeKeyword != null || ingredientName.contains("może zawierać", ignoreCase = true))

    val explanation = when {
        isDangerous -> redKeyword?.let { AllergenChecker.GLUTEN_EXPLANATIONS[it] }
            ?: "Składnik zawiera gluten lub jego bezpośrednie pochodne."
        isUncertain -> orangeKeyword?.let { AllergenChecker.UNCERTAIN_EXPLANATIONS[it] }
            ?: "Ten składnik może potencjalnie zawierać gluten lub pochodzić ze zbóż glutenowych. Zaleca się ostrożność."
        else -> "Nie wykryto alergenów glutenowych w tym składniku. Składnik wydaje się bezpieczny dla osób z nietolerancją glutenu."
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        scrimColor = BottomSheetDefaults.ScrimColor,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 32.dp)
        ) {
            val statusColors = AllergenTheme.statusColors
            val (iconBgColor, iconTint, iconVector) = when {
                isDangerous -> Triple(statusColors.dangerBg, statusColors.dangerIcon, Icons.Default.Warning)
                isUncertain -> Triple(statusColors.warningBg, statusColors.warningIcon, Icons.Default.Warning)
                else        -> Triple(statusColors.safeBg, statusColors.safeIcon, Icons.Default.CheckCircleOutline)
            }

            // Nagłówek: ikona + nazwa
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = CircleShape,
                    color = iconBgColor,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = iconVector,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = ingredientName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Szczegóły składnika",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(18.dp))

            // Plakietka statusu
            val (badgeBgColor, badgeText, badgeBorder, badgeTextColor) = when {
                isDangerous -> Quad(statusColors.dangerBg, "⚠️  Zawiera gluten", statusColors.dangerBorder, statusColors.dangerText)
                isUncertain -> Quad(statusColors.warningBg, "⚠️  Może zawierać gluten", statusColors.warningBorder, statusColors.warningText)
                else        -> Quad(statusColors.safeBg, "✅  Brak wykrytych alergenów", statusColors.safeBorder, statusColors.safeText)
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = badgeBgColor,
                border = BorderStroke(1.dp, badgeBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = badgeTextColor,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Opis/wyjaśnienie
            Text(
                text = explanation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
fun ProductNotFoundCard(
    barcode: String,
    onAddProductClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusColors = AllergenTheme.statusColors
    ElevatedCard(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = statusColors.dangerBg,
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = statusColors.dangerIcon,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Nie znaleziono produktu w bazie",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Kod: $barcode",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = onAddProductClick,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Dodaj ten produkt",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
fun OfflineWarningCard(
    barcode: String,
    modifier: Modifier = Modifier
) {
    val statusColors = AllergenTheme.statusColors
    ElevatedCard(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = statusColors.warningBg
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = statusColors.warningIcon.copy(alpha = 0.16f),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.WifiOff,
                        contentDescription = null,
                        tint = statusColors.warningIcon,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Brak połączenia z siecią",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = statusColors.warningText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tego produktu nie ma w pamięci telefonu. Połącz się z internetem, aby sprawdzić skład lub wysłać zgłoszenie.",
                style = MaterialTheme.typography.bodyMedium,
                color = statusColors.warningText.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Kod: $barcode",
                style = MaterialTheme.typography.labelMedium,
                color = statusColors.warningText.copy(alpha = 0.75f)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    ZeroAllergensTheme {
        HomeScreen(onStartScanClick = {})
    }
}
