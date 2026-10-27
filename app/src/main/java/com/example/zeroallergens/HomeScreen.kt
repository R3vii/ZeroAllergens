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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusWeak
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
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
    modifier: Modifier = Modifier
) {
    Scaffold(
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF1F8F5)
                )
            )
        },
        containerColor = Color(0xFFF8F9FA),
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
                color = Color(0xFF1A1C1E)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Zeskanuj kod kreskowy i dowiedz się więcej o składnikach",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = Color(0xFF42474E),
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
                        containerColor = Color.White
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
                            color = Color(0xFF1A1C1E),
                            textAlign = TextAlign.Center
                        )
                        if (lastScannedBarcode != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Kod: $lastScannedBarcode",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF42474E)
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
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            // --- Baner statusu glutenu ---
                            val glutenStatus = AllergenChecker.checkGluten(product)
                            GlutenBanner(status = glutenStatus)
                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (lastScannedBarcode != null) {
                                    Text(
                                        text = "Kod: $lastScannedBarcode",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF1E6F5C),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (productUiState.source != null) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFE8F5E9)
                                    ) {
                                        Text(
                                            text = "Źródło: ${productUiState.source}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF1E6F5C),
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Nazwa produktu
                            Text(
                                text = "Nazwa produktu:",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF42474E),
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = product.productName ?: product.product_name ?: "Brak nazwy",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1A1C1E)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Marka
                            Text(
                                text = "Marka:",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF42474E),
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = product.brands ?: "Brak danych o marce",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF42474E)
                            )

                            // Plakietka "Produkt zweryfikowany" jako AssistChip
                            if (product.isVerified) {
                                Spacer(modifier = Modifier.height(12.dp))
                                AssistChip(
                                    onClick = { },
                                    label = {
                                        Text(
                                            text = "Produkt zweryfikowany",
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF1E6F5C)
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Zweryfikowany",
                                            tint = Color(0xFF1E6F5C),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = Color(0xFFE8F5E9)
                                    ),
                                    border = BorderStroke(1.dp, Color(0xFFA5D6A7)),
                                    shape = RoundedCornerShape(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Interaktywna lista składników
                            val rawIngredients = product.ingredientsText ?: product.ingredients_text
                            Text(
                                text = "Skład:",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF42474E),
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            if (rawIngredients.isNullOrBlank()) {
                                Text(
                                    text = "Brak informacji o składzie",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF9E9E9E)
                                )
                            } else {
                                IngredientsFlowRow(ingredientsText = rawIngredients)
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
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = productUiState.message,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                textAlign = TextAlign.Center
                            )
                            if (lastScannedBarcode != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Kod: $lastScannedBarcode",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                                )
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
                        containerColor = Color.White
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
                            color = Color(0xFF42474E)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = lastScannedBarcode,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1C1E)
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
}

// ---------------------------------------------------------------------------
// Interaktywne kafelki składników
// ---------------------------------------------------------------------------

/**
 * Parsuje tekst składu po przecinkach i wyświetla każdy składnik jako chip.
 * Składniki zawierające słowa kluczowe glutenu mają czerwone/pomarańczowe tło.
 * Kliknięcie otwiera ModalBottomSheet ze szczegółami.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun IngredientsFlowRow(ingredientsText: String) {
    // Parsowanie: rozbij po przecinku, oczyść, odfiltruj puste
    val ingredients = remember(ingredientsText) {
        ingredientsText
            .split(",")
            .map { it.trim().trimEnd('.') }
            .filter { it.isNotBlank() }
    }

    var selectedIngredient by remember { mutableStateOf<String?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ingredients.forEach { ingredient ->
            val matchedKeyword = AllergenChecker.findGlutenKeyword(ingredient)
            val isDangerous = matchedKeyword != null

            if (isDangerous) {
                // Kafelek niebezpieczny – czerwono-pomarańczowy
                SuggestionChip(
                    onClick = {
                        selectedIngredient = ingredient
                        scope.launch { sheetState.show() }
                    },
                    label = {
                        Text(
                            text = ingredient,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFB71C1C)
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Zawiera gluten",
                            tint = Color(0xFFE53935),
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = Color(0xFFFFEBEE)
                    ),
                    border = SuggestionChipDefaults.suggestionChipBorder(
                        enabled = true,
                        borderColor = Color(0xFFEF9A9A),
                        borderWidth = 1.dp
                    )
                )
            } else {
                // Kafelek bezpieczny – neutralny zielonkawy
                SuggestionChip(
                    onClick = {
                        selectedIngredient = ingredient
                        scope.launch { sheetState.show() }
                    },
                    label = {
                        Text(
                            text = ingredient,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF2E7D32)
                        )
                    },
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = Color(0xFFF1F8E9)
                    ),
                    border = SuggestionChipDefaults.suggestionChipBorder(
                        enabled = true,
                        borderColor = Color(0xFFA5D6A7),
                        borderWidth = 1.dp
                    )
                )
            }
        }
    }

    // ModalBottomSheet ze szczegółami klikniętego składnika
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
 * Dolny panel z nazwą składnika, plakietką statusu i opisem.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IngredientDetailSheet(
    ingredientName: String,
    sheetState: androidx.compose.material3.SheetState,
    onDismiss: () -> Unit
) {
    val matchedKeyword = AllergenChecker.findGlutenKeyword(ingredientName)
    val isDangerous = matchedKeyword != null
    val explanation = matchedKeyword?.let { AllergenChecker.GLUTEN_EXPLANATIONS[it] }
        ?: "Nie wykryto alergenów glutenowych w tym składniku. Składnik wydaje się bezpieczny dla osób z nietolerancją glutenu."

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 32.dp)
        ) {
            // Nagłówek: ikona + nazwa
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isDangerous) Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isDangerous) Icons.Default.Warning else Icons.Default.CheckCircleOutline,
                            contentDescription = null,
                            tint = if (isDangerous) Color(0xFFC62828) else Color(0xFF2E7D32),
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
                        color = Color(0xFF1A1C1E)
                    )
                    Text(
                        text = "Szczegóły składnika",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF757575)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Divider(color = Color(0xFFE0E0E0))
            Spacer(modifier = Modifier.height(18.dp))

            // Plakietka statusu
            val (badgeColor, badgeText, badgeBorder) = if (isDangerous) {
                Triple(Color(0xFFFFEBEE), "⚠️  Zawiera gluten", Color(0xFFEF9A9A))
            } else {
                Triple(Color(0xFFE8F5E9), "✅  Brak wykrytych alergenów", Color(0xFFA5D6A7))
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = badgeColor,
                border = BorderStroke(1.dp, badgeBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isDangerous) Color(0xFFB71C1C) else Color(0xFF1B5E20),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Opis/wyjaśnienie
            Text(
                text = explanation,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF424242),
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
            subtitle        = "Wykryto: ${status.foundGlutenSources.joinToString(", ")}"
        )
        is GlutenStatus.Unknown -> BannerParams(
            backgroundColor = Color(0xFFF5F5F5),
            borderColor     = Color(0xFF9E9E9E),
            icon            = Icons.Default.Help,
            title           = "BRAK DANYCH O SKŁADZIE",
            subtitle        = null
        )
    }

    val iconTint = when (status) {
        is GlutenStatus.Safe      -> Color(0xFF2E7D32)
        is GlutenStatus.Dangerous -> Color(0xFFC62828)
        is GlutenStatus.Unknown   -> Color(0xFF757575)
    }
    val titleColor = when (status) {
        is GlutenStatus.Safe      -> Color(0xFF1B5E20)
        is GlutenStatus.Dangerous -> Color(0xFFB71C1C)
        is GlutenStatus.Unknown   -> Color(0xFF424242)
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
