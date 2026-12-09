package com.example.zeroallergens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.zeroallergens.ui.theme.AllergenTheme

/**
 * Karta prezentująca szczegółowe wyniki skanowania produktu wraz ze statusem alergenów.
 * Posiada płynną, szybką animację pojawiania się (200-250 ms) oraz animację zmiany treści.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultCard(
    product: Product?,
    lastScannedBarcode: String?,
    source: String?,
    modifier: Modifier = Modifier,
    isFavorite: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null,
    ingredientsContent: @Composable (Product, GlutenStatus) -> Unit = { _, _ -> }
) {
    AnimatedVisibility(
        visible = product != null,
        enter = slideInVertically(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            ),
            initialOffsetY = { it / 4 }
        ) + fadeIn(animationSpec = tween(durationMillis = 220)) + scaleIn(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            ),
            initialScale = 0.95f
        ),
        exit = fadeOut(animationSpec = tween(durationMillis = 180)) + shrinkVertically(animationSpec = tween(durationMillis = 180)),
        modifier = modifier
    ) {
        if (product != null) {
            val selectedAllergens by AllergenPreferences.selectedAllergens.collectAsState()
            val glutenStatus = remember(product, selectedAllergens) {
                AllergenChecker.checkAllergens(product, selectedAllergens)
            }
            val statusColors = AllergenTheme.statusColors

            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                    .bounceClick(minScale = 0.985f),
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
                    horizontalAlignment = Alignment.Start
                ) {
                    // --- 1. Karta nagłówkowa ze zdjęciem i podstawowymi danymi produktu ---
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(88.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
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
                                text = product.productName ?: product.product_name ?: stringResource(R.string.product_no_name),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (!product.brands.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = product.brands,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (product.isVerified) {
                                Spacer(modifier = Modifier.height(8.dp))
                                AssistChip(
                                    onClick = { },
                                    label = {
                                        Text(
                                            text = stringResource(R.string.product_verified),
                                            fontWeight = FontWeight.SemiBold,
                                            color = statusColors.safeText
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = stringResource(R.string.product_verified),
                                            tint = statusColors.safeIcon,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = statusColors.safeBg
                                    ),
                                    border = null,
                                    shape = RoundedCornerShape(20.dp)
                                )
                            } else if (product.isUserPending) {
                                Spacer(modifier = Modifier.height(8.dp))
                                AssistChip(
                                    onClick = { },
                                    label = {
                                        Text(
                                            text = stringResource(R.string.product_pending),
                                            fontWeight = FontWeight.SemiBold,
                                            color = statusColors.warningText
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = statusColors.warningBg
                                    ),
                                    border = null,
                                    shape = RoundedCornerShape(20.dp)
                                )
                            }
                        }
                    }

                    // Wyraźny przycisk akcji Ulubione (Material 3 FilledTonalButton)
                    if (onToggleFavorite != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        FilledTonalButton(
                            onClick = onToggleFavorite,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = if (isFavorite) {
                                    statusColors.dangerBg
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                },
                                contentColor = if (isFavorite) {
                                    statusColors.favoriteActive
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                }
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(
                                    if (isFavorite) R.string.product_in_favorites else R.string.product_add_favorite
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(16.dp))

                    // --- 2. Duży Baner Statusu Alergenów z płynną zmianą i pulsującą ikoną ---
                    AnimatedContent(
                        targetState = glutenStatus,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(150))
                        },
                        label = "GlutenBannerTransition"
                    ) { targetStatus ->
                        GlutenBanner(status = targetStatus)
                    }

                    // Kafelki wykrytych alergenów (FlowRow dla poprawnego zawijania)
                    if (glutenStatus is GlutenStatus.Dangerous && glutenStatus.detectedAllergens.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            glutenStatus.detectedAllergens.forEach { allergen ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = statusColors.dangerBg,
                                    border = BorderStroke(1.dp, statusColors.dangerBorder)
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.chip_detected_format,
                                            allergen.emoji,
                                            stringResource(allergen.displayNameRes)
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = statusColors.dangerText,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    } else if (glutenStatus is GlutenStatus.MayContain && glutenStatus.mayContainAllergens.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            glutenStatus.mayContainAllergens.forEach { allergen ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = statusColors.warningBg,
                                    border = BorderStroke(1.dp, statusColors.warningBorder)
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.chip_may_contain_format,
                                            allergen.emoji,
                                            stringResource(allergen.displayNameRes)
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = statusColors.warningText,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(16.dp))

                    // --- 3. Sekcja Alergenów & Składu ---
                    ingredientsContent(product, glutenStatus)

                    Spacer(modifier = Modifier.height(16.dp))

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
                                text = stringResource(R.string.home_code_format, lastScannedBarcode),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        if (source != null) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            ) {
                                Text(
                                    text = stringResource(R.string.product_source_format, source),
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
 * Baner statusu glutenu/alergenów. Przy wykryciu alergenu ikona delikatnie i responsywnie pulsuje.
 */
@Composable
fun GlutenBanner(status: GlutenStatus) {
    val statusColors = AllergenTheme.statusColors

    val (backgroundColor, borderColor, icon, title, subtitle, iconTint, titleColor) = when (status) {
        is GlutenStatus.Safe -> BannerVisuals(
            backgroundColor = statusColors.safeBg,
            borderColor     = statusColors.safeBorder,
            icon            = Icons.Default.Shield,
            title           = stringResource(R.string.banner_safe_title),
            subtitle        = stringResource(R.string.banner_safe_subtitle),
            iconTint        = statusColors.safeIcon,
            titleColor      = statusColors.safeText
        )
        is GlutenStatus.Dangerous -> {
            val allergenNames = status.detectedAllergens.map { stringResource(it.displayNameRes) }.joinToString(", ")
            val bannerTitle = if (status.detectedAllergens.size == 1 && status.detectedAllergens.first() == AllergenType.GLUTEN) {
                stringResource(R.string.banner_danger_gluten_title)
            } else {
                stringResource(R.string.banner_danger_allergens_title)
            }
            BannerVisuals(
                backgroundColor = statusColors.dangerBg,
                borderColor     = statusColors.dangerBorder,
                icon            = Icons.Default.Warning,
                title           = bannerTitle,
                subtitle        = stringResource(R.string.banner_danger_subtitle, allergenNames),
                iconTint        = statusColors.dangerIcon,
                titleColor      = statusColors.dangerText
            )
        }
        is GlutenStatus.MayContain -> {
            val allergenNames = status.mayContainAllergens.map { stringResource(it.displayNameRes) }.joinToString(", ")
            val bannerTitle = if (status.mayContainAllergens.size == 1 && status.mayContainAllergens.first() == AllergenType.GLUTEN) {
                stringResource(R.string.banner_warning_gluten_title)
            } else {
                stringResource(R.string.banner_warning_traces_title)
            }
            BannerVisuals(
                backgroundColor = statusColors.warningBg,
                borderColor     = statusColors.warningBorder,
                icon            = Icons.Default.Warning,
                title           = bannerTitle,
                subtitle        = stringResource(R.string.banner_warning_subtitle, allergenNames),
                iconTint        = statusColors.warningIcon,
                titleColor      = statusColors.warningText
            )
        }
        is GlutenStatus.Unknown -> BannerVisuals(
            backgroundColor = statusColors.unknownBg,
            borderColor     = statusColors.unknownBorder,
            icon            = Icons.AutoMirrored.Filled.Help,
            title           = stringResource(R.string.banner_unknown_title),
            subtitle        = null,
            iconTint        = statusColors.unknownIcon,
            titleColor      = statusColors.unknownText
        )
    }

    // Delikatne, nienachalne pulsowanie ikony ostrzegawczej
    val isGlutenDetected = status is GlutenStatus.Dangerous
    val pulseTransition = rememberInfiniteTransition(label = "GlutenWarningPulse")
    val pulseScale by if (isGlutenDetected) {
        pulseTransition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.18f,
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
        border = BorderStroke(1.5.dp, borderColor)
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
                    .size(34.dp)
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
                        color = titleColor.copy(alpha = 0.9f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

private data class BannerVisuals(
    val backgroundColor: Color,
    val borderColor: Color,
    val icon: ImageVector,
    val title: String,
    val subtitle: String?,
    val iconTint: Color,
    val titleColor: Color
)
