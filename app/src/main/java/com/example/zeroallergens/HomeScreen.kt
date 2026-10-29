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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    authViewModel: AuthViewModel = remember { AuthViewModel() },
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val currentUser by authViewModel.currentUser.collectAsState()
    var showAddProductSheet by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }
    var showAdminPanel by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = Color(0xFF2E7D32),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(10.dp)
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
                            color = Color(0xFF2E7D32),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_logo),
                                    contentDescription = "Logo ZeroAllergens",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color(0xFF2E7D32))) {
                                    append("Zero")
                                }
                                withStyle(SpanStyle(color = Color(0xFFD84315))) {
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
                                tint = Color(0xFF1A237E),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    // Przycisk Profilu
                    IconButton(
                        onClick = { showProfileSheet = true },
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        if (!currentUser?.photoUrl?.toString().isNullOrBlank()) {
                            AsyncImage(
                                model = currentUser?.photoUrl,
                                contentDescription = "Profil użytkownika",
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Profil użytkownika",
                                tint = Color(0xFF1E6F5C),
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
                            color = Color(0xFF1E6F5C),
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

            // Stan sukcesu z animacją
            AnimatedVisibility(
                visible = productUiState is ProductUiState.Success,
                enter = fadeIn(animationSpec = tween(500)) + expandVertically(animationSpec = tween(500)),
                exit = fadeOut(animationSpec = tween(200)) + shrinkVertically(animationSpec = tween(200))
            ) {
                if (productUiState is ProductUiState.Success) {
                    val product = productUiState.product
                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            // --- 1. Karta nagłówkowa ze zdjęciem i podstawowymi danymi produktu ---
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Zdjęcie produktu po lewej stronie w zaokrąglonym kontenerze Surface (100.dp, 16.dp)
                                Surface(
                                    modifier = Modifier.size(100.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                ) {
                                    AsyncImage(
                                        model = product.imageUrl ?: product.effectiveImageUrl,
                                        contentDescription = product.productName ?: product.product_name,
                                        contentScale = ContentScale.Crop,
                                        placeholder = rememberVectorPainter(Icons.Default.Restaurant),
                                        error = rememberVectorPainter(Icons.Default.Restaurant),
                                        fallback = rememberVectorPainter(Icons.Default.Restaurant),
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                // Obok zdjęcia: Nazwa produktu (bold, duża czcionka), Marka (podtytuł) oraz plakietka ✓ Zweryfikowany (AssistChip)
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = product.productName ?: product.product_name ?: "Brak nazwy",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (!product.brands.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = product.brands,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                    }
                                    if (product.isVerified) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        AssistChip(
                                            onClick = { },
                                            label = {
                                                Text(
                                                    text = "✓ Zweryfikowany",
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF1E6F5C)
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Zweryfikowany",
                                                    tint = Color(0xFF1E6F5C),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            },
                                            colors = AssistChipDefaults.assistChipColors(
                                                containerColor = Color(0xFFE8F5E9)
                                            ),
                                            border = BorderStroke(1.dp, Color(0xFFA5D6A7)),
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                    } else if (product.isUserPending) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        AssistChip(
                                            onClick = { },
                                            label = {
                                                Text(
                                                    text = "⏳ Oczekuje na weryfikację",
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFFE65100)
                                                )
                                            },
                                            colors = AssistChipDefaults.assistChipColors(
                                                containerColor = Color(0xFFFFF3E0)
                                            ),
                                            border = BorderStroke(1.dp, Color(0xFFFFB74D)),
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // --- 2. Duży Baner Statusu Glutenu (SAFE, MAY_CONTAIN, DANGEROUS) ---
                            val glutenStatus = AllergenChecker.checkGluten(product)
                            GlutenBanner(status = glutenStatus)

                            Spacer(modifier = Modifier.height(18.dp))

                            // --- 3. Sekcja Alergenów & Sekcja Składu z wyróżnieniami słów kluczowych ---
                            val rawIngredients = product.ingredientsText ?: product.ingredients_text
                            IngredientsSection(
                                ingredientsText = rawIngredients,
                                glutenStatus = glutenStatus
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            // --- 4. Stopka: Dyskretna informacja o źródle danych i kodzie kreskowym ---
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (lastScannedBarcode != null) {
                                    Text(
                                        text = "Kod: $lastScannedBarcode",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                        fontWeight = FontWeight.Medium
                                    )
                                } else {
                                    Spacer(modifier = Modifier.width(1.dp))
                                }

                                if (productUiState.source != null) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                    ) {
                                        Text(
                                            text = "Źródło: ${productUiState.source}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Stan błędu z animacją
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
                                color = Color(0xFFFFEBEE),
                                modifier = Modifier.size(52.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Color(0xFFC62828),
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
                                Spacer(modifier = Modifier.height(16.dp))
                                OutlinedButton(
                                    onClick = {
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
                                    },
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = Color(0xFF1E6F5C)
                                    ),
                                    border = BorderStroke(1.5.dp, Color(0xFF1E6F5C)),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "+ Dodaj ten produkt",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "+ Dodaj ten produkt",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        }
                    }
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
                    containerColor = Color(0xFF1E6F5C),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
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
            color = Color(0xFF42474E),
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Brak informacji o składzie",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF9E9E9E)
        )
        return
    }

    // Wykrywanie składników do kafelków ostrzeżeń (czerwone i pomarańczowe)
    val detectedWarningIngredients = remember(ingredientsText, glutenStatus) {
        // Dzielimy tekst po przecinkach, średnikach, dwukropkach oraz nawiasach jako separatorach,
        // usuwając przedrostki (np. "Kluski (81%):"), nawiasy procentowe oraz interpunkcję.
        val rawTokens = ingredientsText
            .split(Regex("[,;:()\\[\\]{}]"))
            .map { token ->
                token.trim().trim { it in " :,.;%()[]{}\"'-–—" }
            }
            .filter { it.isNotBlank() }

        val warningItems = mutableListOf<WarningIngredient>()
        val seen = mutableSetOf<String>()

        rawTokens.forEach { token ->
            val hasRed = AllergenChecker.findGlutenKeyword(token) != null
            val hasOrange = AllergenChecker.findUncertainKeyword(token) != null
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

    // 1. Sekcja Ostrzeżeń (na górze) – tylko gdy wykryto groźne lub niepewne składniki
    if (detectedWarningIngredients.isNotEmpty()) {
        Text(
            text = "Wykryte alergeny i potencjalne źródła:",
            style = MaterialTheme.typography.labelMedium,
            color = if (detectedWarningIngredients.any { it.isDangerous }) Color(0xFFC62828) else Color(0xFFE65100),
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
                    Quad(Color(0xFFFFEBEE), Color(0xFFEF9A9A), Color(0xFFB71C1C), Color(0xFFC62828))
                } else {
                    Quad(Color(0xFFFFE0B2), Color(0xFFFFB74D), Color(0xFFE65100), Color(0xFFE65100))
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
        color = Color(0xFF42474E),
        fontWeight = FontWeight.Medium
    )
    Spacer(modifier = Modifier.height(6.dp))

    val annotatedIngredients = remember(ingredientsText) {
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
                        // Sprawdzamy czy zakres nie pokrywa się z żadnym zablokowanym zakresem
                        val overlaps = highlightedRanges.any { existing ->
                            maxOf(range.first, existing.first) <= minOf(range.last, existing.last)
                        }
                        if (!overlaps) {
                            highlightedRanges.add(range)
                            addStyle(
                                style = SpanStyle(
                                    color = Color(0xFFE65100),
                                    fontWeight = FontWeight.Bold,
                                    background = Color(0xFFFFE0B2)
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
                        // Sprawdzamy czy zakres nie pokrywa się z żadnym zablokowanym zakresem
                        val overlaps = highlightedRanges.any { existing ->
                            maxOf(range.first, existing.first) <= minOf(range.last, existing.last)
                        }
                        if (!overlaps) {
                            highlightedRanges.add(range)
                            addStyle(
                                style = SpanStyle(
                                    color = Color(0xFFC62828),
                                    fontWeight = FontWeight.Bold,
                                    background = Color(0xFFFFEBEE)
                                ),
                                start = range.first,
                                end = range.last + 1
                            )
                        }
                    }
                }
        }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = annotatedIngredients,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(14.dp)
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
            val (iconBgColor, iconTint, iconVector) = when {
                isDangerous -> Triple(Color(0xFFFFEBEE), Color(0xFFC62828), Icons.Default.Warning)
                isUncertain -> Triple(Color(0xFFFFE0B2), Color(0xFFE65100), Icons.Default.Warning)
                else        -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), Icons.Default.CheckCircleOutline)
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
                isDangerous -> Quad(Color(0xFFFFEBEE), "⚠️  Zawiera gluten", Color(0xFFEF9A9A), Color(0xFFB71C1C))
                isUncertain -> Quad(Color(0xFFFFE0B2), "⚠️  Może zawierać gluten", Color(0xFFFFB74D), Color(0xFFE65100))
                else        -> Quad(Color(0xFFE8F5E9), "✅  Brak wykrytych alergenów", Color(0xFFA5D6A7), Color(0xFF1B5E20))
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

// ---------------------------------------------------------------------------
// Baner statusu glutenu
// ---------------------------------------------------------------------------

@Composable
private fun GlutenBanner(status: GlutenStatus) {
    val (backgroundColor, borderColor, icon, title, subtitle) = when (status) {
        is GlutenStatus.Safe -> BannerParams(
            backgroundColor = Color(0xFFE8F5E9),
            borderColor     = Color(0xFF2E7D32),
            icon            = Icons.Default.Shield,
            title           = "PRODUKT BEZGLUTENOWY",
            subtitle        = null
        )
        is GlutenStatus.Dangerous -> BannerParams(
            backgroundColor = Color(0xFFFFEBEE),
            borderColor     = Color(0xFFC62828),
            icon            = Icons.Default.Warning,
            title           = "ZAWIERA GLUTEN!",
            subtitle        = "W podanym produkcie wykryto gluten"
        )
        is GlutenStatus.MayContain -> BannerParams(
            backgroundColor = Color(0xFFFFF3E0),
            borderColor     = Color(0xFFE65100),
            icon            = Icons.Default.Warning,
            title           = "MOŻE ZAWIERAĆ GLUTEN",
            subtitle        = "Wykryto składniki, które mogą posiadać w sobie gluten"
        )
        is GlutenStatus.Unknown -> BannerParams(
            backgroundColor = Color(0xFFF5F5F5),
            borderColor     = Color(0xFF9E9E9E),
            icon            = Icons.AutoMirrored.Filled.Help,
            title           = "BRAK DANYCH O SKŁADZIE",
            subtitle        = null
        )
    }

    val iconTint = when (status) {
        is GlutenStatus.Safe       -> Color(0xFF2E7D32)
        is GlutenStatus.Dangerous  -> Color(0xFFC62828)
        is GlutenStatus.MayContain  -> Color(0xFFE65100)
        is GlutenStatus.Unknown    -> Color(0xFF757575)
    }
    val titleColor = when (status) {
        is GlutenStatus.Safe       -> Color(0xFF1B5E20)
        is GlutenStatus.Dangerous  -> Color(0xFFB71C1C)
        is GlutenStatus.MayContain  -> Color(0xFFBF360C)
        is GlutenStatus.Unknown    -> Color(0xFF424242)
    }

    Surface(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(12.dp),
        color     = backgroundColor,
        border    = BorderStroke(2.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment    = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector     = icon,
                contentDescription = title,
                tint            = iconTint,
                modifier        = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text       = title,
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color      = titleColor,
                    letterSpacing = 0.5.sp
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text  = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = titleColor.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

/** Pomocnicza klasa do destrukturyzacji parametrów banera. */
private data class BannerParams(
    val backgroundColor: Color,
    val borderColor: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val title: String,
    val subtitle: String?
)

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    ZeroAllergensTheme {
        HomeScreen(onStartScanClick = {})
    }
}
