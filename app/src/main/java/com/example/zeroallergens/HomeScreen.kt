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
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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

                            // Skład
                            Text(
                                text = "Skład:",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF42474E),
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = product.ingredientsText ?: product.ingredients_text ?: "Brak informacji o składzie",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF1A1C1E)
                            )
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
