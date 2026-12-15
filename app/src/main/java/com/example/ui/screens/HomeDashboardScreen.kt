package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.i18n.LocalStrings
import com.example.core.preferences.AppLanguage
import com.example.core.preferences.UserPreferencesState
import com.example.ui.DashboardSummary
import com.example.ui.components.PinkoraCard
import com.example.ui.navigation.PinkoraFeatureMeta
import com.example.ui.navigation.PinkoraRoutes
import com.example.ui.navigation.buildFeatureMetas
import com.example.ui.theme.PinkoraBorder
import com.example.ui.theme.PinkoraDarkText
import com.example.ui.theme.PinkoraLavender
import com.example.ui.theme.PinkoraLavenderSoft
import com.example.ui.theme.PinkoraLightPink
import com.example.ui.theme.PinkoraMutedText
import com.example.ui.theme.PinkoraPrimary
import com.example.ui.theme.PinkoraPrimaryDeep
import com.example.ui.theme.PinkoraRoseTint
import com.example.ui.theme.PinkoraSuccess
import com.example.ui.theme.PinkoraWhite
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun HomeDashboardScreen(
    preferences: UserPreferencesState,
    summary: DashboardSummary,
    onNavigate: (String) -> Unit,
    onToggleLanguage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val features = remember(strings) { buildFeatureMetas(strings) }
    val locale = if (preferences.language == AppLanguage.URDU) Locale("ur") else Locale.ENGLISH
    val todayFormatted = remember(preferences.language) {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", locale))
    }
    val welcomeText = if (preferences.userName.isBlank()) {
        strings.welcomeDefault
    } else {
        strings.welcomeNamed(preferences.userName)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PinkoraLightPink),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Editorial Hero Header with PINKORA branding, language switcher, settings, welcome & date
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(PinkoraWhite)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    PinkoraWhite.copy(alpha = 0.72f),
                                    PinkoraLightPink.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.pinkora_app_icon),
                                contentDescription = strings.appName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = strings.appName,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = PinkoraDarkText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.zeroPermissionBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PinkoraPrimaryDeep
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                onClick = onToggleLanguage,
                                shape = RoundedCornerShape(50),
                                color = PinkoraWhite.copy(alpha = 0.94f),
                                border = BorderStroke(1.dp, PinkoraBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("language_switcher_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Translate,
                                        contentDescription = strings.languageSection,
                                        tint = PinkoraLavender,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (preferences.language == AppLanguage.ENGLISH) {
                                            strings.languageUrdu
                                        } else {
                                            strings.languageEnglish
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PinkoraDarkText
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = CircleShape,
                                color = PinkoraWhite.copy(alpha = 0.94f),
                                border = BorderStroke(1.dp, PinkoraBorder)
                            ) {
                                IconButton(
                                    onClick = { onNavigate(PinkoraRoutes.SETTINGS) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("home_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = strings.settingsTitle,
                                        tint = PinkoraDarkText
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = welcomeText,
                        style = MaterialTheme.typography.headlineLarge,
                        color = PinkoraDarkText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = todayFormatted,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PinkoraMutedText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = PinkoraPrimaryDeep
                    )
                }
            }
        }

        // Daily Progress Summary
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = strings.todayOverview,
                    style = MaterialTheme.typography.titleMedium,
                    color = PinkoraDarkText,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                PinkoraCard {
                    val waterProgress = (summary.todayWaterGlasses.toFloat() / summary.waterGoal.coerceAtLeast(1))
                        .coerceIn(0f, 1f)
                    val habitProgress = if (summary.totalHabits > 0) {
                        summary.habitsDoneToday.toFloat() / summary.totalHabits
                    } else 0f
                    val skinProgress = if (summary.totalSkincareSteps > 0) {
                        summary.skincareDoneToday.toFloat() / summary.totalSkincareSteps
                    } else 0f

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SummaryStatColumn(
                            label = strings.statWater,
                            value = "${summary.todayWaterGlasses}/${summary.waterGoal}",
                            progress = waterProgress,
                            tint = PinkoraLavender,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onNavigate(PinkoraRoutes.WELLNESS) }
                        )
                        SummaryStatColumn(
                            label = strings.statHabits,
                            value = "${summary.habitsDoneToday}/${summary.totalHabits}",
                            progress = habitProgress,
                            tint = PinkoraSuccess,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onNavigate(PinkoraRoutes.HABITS) }
                        )
                        SummaryStatColumn(
                            label = strings.statSkincare,
                            value = "${summary.skincareDoneToday}/${summary.totalSkincareSteps}",
                            progress = skinProgress,
                            tint = PinkoraPrimary,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onNavigate(PinkoraRoutes.SKINCARE) }
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = PinkoraLightPink,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate(PinkoraRoutes.BUDGET) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.statSavings,
                                style = MaterialTheme.typography.labelLarge,
                                color = PinkoraMutedText
                            )
                            Text(
                                text = "${summary.currencySymbol}${summary.monthlySavings.roundToInt()}",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (summary.monthlySavings >= 0) PinkoraSuccess else PinkoraPrimaryDeep
                            )
                        }
                    }
                }
            }
        }

        // Quick Access Strip
        item {
            Column {
                Text(
                    text = strings.quickAccess,
                    style = MaterialTheme.typography.titleMedium,
                    color = PinkoraDarkText,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                val quickItems = listOf(
                    Triple(strings.featWellness, Icons.Rounded.WaterDrop, PinkoraRoutes.WELLNESS),
                    Triple(strings.featBudget, Icons.Rounded.AddCircleOutline, PinkoraRoutes.BUDGET),
                    Triple(strings.featSkincare, Icons.Rounded.AutoAwesome, PinkoraRoutes.SKINCARE),
                    Triple(strings.featDiary, Icons.Rounded.Lock, PinkoraRoutes.DIARY)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(quickItems) { (label, icon, route) ->
                        QuickAccessChip(
                            label = label,
                            icon = icon,
                            onClick = { onNavigate(route) }
                        )
                    }
                }
            }
        }

        // Eight Feature Cards (Responsive grid using BoxWithConstraints)
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = strings.allTools,
                    style = MaterialTheme.typography.titleMedium,
                    color = PinkoraDarkText,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columns = if (maxWidth >= 600.dp) 4 else 2
                    val rows = features.chunked(columns)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEach { meta ->
                                    FeatureGridCard(
                                        meta = meta,
                                        onClick = { onNavigate(meta.route) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(columns - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatColumn(
    label: String,
    value: String,
    progress: Float,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = PinkoraDarkText,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = PinkoraMutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = tint,
            trackColor = PinkoraRoseTint
        )
    }
}

@Composable
private fun QuickAccessChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = PinkoraWhite,
        border = BorderStroke(1.dp, PinkoraBorder),
        shadowElevation = 2.dp,
        modifier = Modifier.minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PinkoraPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = PinkoraDarkText
            )
        }
    }
}

@Composable
fun FeatureGridCard(
    meta: PinkoraFeatureMeta,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 450f),
        label = "card_scale"
    )

    Card(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .testTag(meta.testTag),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PinkoraWhite),
        border = BorderStroke(1.dp, PinkoraBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(meta.badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = meta.icon,
                    contentDescription = meta.title,
                    tint = meta.accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = meta.title,
                style = MaterialTheme.typography.titleMedium,
                color = PinkoraDarkText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = meta.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = PinkoraMutedText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
