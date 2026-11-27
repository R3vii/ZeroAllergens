package com.example.zeroallergens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

/**
 * Karta prezentująca szczegółowe wyniki skanowania produktu wraz ze statusem alergenów.
 * Posiada sprężystą animację wchodzenia (AnimatedVisibility z slideInVertically + fadeIn + scaleIn).
 */
@Composable
fun ResultCard(
    product: Product?,
    lastScannedBarcode: String?,
    source: String?,
    modifier: Modifier = Modifier,
    ingredientsContent: @Composable (Product, GlutenStatus) -> Unit = { _, _ -> }
) {
    AnimatedVisibility(
        visible = product != null,
        enter = slideInVertically(
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            initialOffsetY = { it / 3 }
        ) + fadeIn(animationSpec = tween(400)) + scaleIn(
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
        ),
        exit = fadeOut(animationSpec = tween(200)) + shrinkVertically(animationSpec = tween(200)),
        modifier = modifier
    ) {
        if (product != null) {
            val selectedAllergens by AllergenPreferences.selectedAllergens.collectAsState()
            val glutenStatus = remember(product, selectedAllergens) {
                AllergenChecker.checkAllergens(product, selectedAllergens)
            }

            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .bounceClick(minScale = 0.985f),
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

                        Column(modifier = Modifier.weight(1f)) {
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

                    // --- 2. Duży Baner Statusu Alergenów z pulsującą ikoną ostrzegawczą ---
                    GlutenBanner(status = glutenStatus)

                    // Kafelki wykrytych alergenów
                    if (glutenStatus is GlutenStatus.Dangerous && glutenStatus.detectedAllergens.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            glutenStatus.detectedAllergens.forEach { allergen ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFFFEBEE),
                                    border = BorderStroke(1.dp, Color(0xFFEF9A9A))
                                ) {
                                    Text(
                                        text = "${allergen.emoji} Wykryto: ${allergen.displayName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFC62828),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    } else if (glutenStatus is GlutenStatus.MayContain && glutenStatus.mayContainAllergens.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            glutenStatus.mayContainAllergens.forEach { allergen ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFFFF3E0),
                                    border = BorderStroke(1.dp, Color(0xFFFFCC80))
                                ) {
                                    Text(
                                        text = "${allergen.emoji} Może zawierać: ${allergen.displayName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFE65100),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // --- 3. Sekcja Alergenów & Składu ---
                    ingredientsContent(product, glutenStatus)

                    Spacer(modifier = Modifier.height(18.dp))

                    // --- 4. Stopka: Kod kreskowy i źródło danych ---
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

                        if (source != null) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                            ) {
                                Text(
                                    text = "Źródło: $source",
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
}

/**
 * Baner statusu glutenu. Po wykryciu glutenu ikona ostrzegawcza delikatnie pulsuje.
 */
@Composable
fun GlutenBanner(status: GlutenStatus) {
    val (backgroundColor, borderColor, icon, title, subtitle) = when (status) {
        is GlutenStatus.Safe -> BannerParams(
            backgroundColor = Color(0xFFE8F5E9),
            borderColor     = Color(0xFF2E7D32),
            icon            = Icons.Default.Shield,
            title           = "BEZPIECZNY DLA CIEBIE",
            subtitle        = "Brak wykrytych alergenów z Twojej listy"
        )
        is GlutenStatus.Dangerous -> {
            val allergenNames = status.detectedAllergens.joinToString { it.displayName }
            val bannerTitle = if (status.detectedAllergens.size == 1 && status.detectedAllergens.first() == AllergenType.GLUTEN) {
                "ZAWIERA GLUTEN!"
            } else {
                "ZAWIERA WYBRANE ALERGENY!"
            }
            BannerParams(
                backgroundColor = Color(0xFFFFEBEE),
                borderColor     = Color(0xFFC62828),
                icon            = Icons.Default.Warning,
                title           = bannerTitle,
                subtitle        = "Wykryto: $allergenNames"
            )
        }
        is GlutenStatus.MayContain -> {
            val allergenNames = status.mayContainAllergens.joinToString { it.displayName }
            val bannerTitle = if (status.mayContainAllergens.size == 1 && status.mayContainAllergens.first() == AllergenType.GLUTEN) {
                "MOŻE ZAWIERAĆ GLUTEN"
            } else {
                "RYZYKO ŚLADOWYCH ILOŚCI"
            }
            BannerParams(
                backgroundColor = Color(0xFFFFF3E0),
                borderColor     = Color(0xFFE65100),
                icon            = Icons.Default.Warning,
                title           = bannerTitle,
                subtitle        = "Może zawierać: $allergenNames"
            )
        }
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
        is GlutenStatus.MayContain -> Color(0xFFE65100)
        is GlutenStatus.Unknown    -> Color(0xFF757575)
    }
    val titleColor = when (status) {
        is GlutenStatus.Safe       -> Color(0xFF1B5E20)
        is GlutenStatus.Dangerous  -> Color(0xFFB71C1C)
        is GlutenStatus.MayContain -> Color(0xFFBF360C)
        is GlutenStatus.Unknown    -> Color(0xFF424242)
    }

    // Delikatne pulsowanie czerwonej ikony ostrzegawczej po wykryciu glutenu
    val isGlutenDetected = status is GlutenStatus.Dangerous
    val pulseTransition = rememberInfiniteTransition(label = "GlutenWarningPulse")
    val pulseScale by if (isGlutenDetected) {
        pulseTransition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.25f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "WarningIconPulse"
        )
    } else {
        remember { mutableStateOf(1.0f) }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor,
        border = BorderStroke(2.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier
                    .size(36.dp)
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                    }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = titleColor
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = titleColor.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

private data class BannerParams(
    val backgroundColor: Color,
    val borderColor: Color,
    val icon: ImageVector,
    val title: String,
    val subtitle: String?
)

