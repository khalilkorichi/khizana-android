package com.khizana.app.presentation.travel

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khizana.app.core.designsystem.KhizanaPalette
import com.khizana.app.core.designsystem.KhizanaShapeTokens
import com.khizana.app.core.designsystem.KhizanaTheme
import com.khizana.app.core.designsystem.MeasurementNumberStyle
import com.khizana.app.core.designsystem.components.NeoBrutalistButton
import com.khizana.app.core.designsystem.components.NeoBrutalistButtonStyle
import com.khizana.app.core.designsystem.components.NeoBrutalistCard
import com.khizana.app.core.designsystem.components.NeoBrutalistIconButton
import com.khizana.app.core.designsystem.components.NeoBrutalistTag
import com.khizana.app.core.designsystem.components.NeoBrutalistTagTone
import com.khizana.app.core.designsystem.components.NeoBrutalistTextField
import com.khizana.app.data.weather.WeatherApiService
import com.khizana.app.domain.usecase.PackingSection
import com.khizana.app.domain.usecase.TravelBagPlan
import com.khizana.app.domain.usecase.TravelChecklistItem
import com.khizana.app.domain.usecase.TripPurpose
import kotlin.math.roundToInt

@Composable
fun TravelBagRoute(
    onNavigateBack: () -> Unit,
    viewModel: TravelBagViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TravelBagScreen(
        state = uiState,
        onBack = onNavigateBack,
        onDestinationChange = viewModel::onDestinationChange,
        onSelectDays = viewModel::onSelectDays,
        onSelectPurpose = viewModel::onSelectPurpose,
        onGeneratePlan = viewModel::onGeneratePlan,
        onTogglePacked = viewModel::onTogglePacked,
    )
}

@Composable
fun TravelBagScreen(
    state: TravelBagUiState,
    onBack: () -> Unit,
    onDestinationChange: (String) -> Unit,
    onSelectDays: (Int) -> Unit,
    onSelectPurpose: (TripPurpose) -> Unit,
    onGeneratePlan: (String?) -> Unit,
    onTogglePacked: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KhizanaTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NeoBrutalistIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "رجوع",
                onClick = onBack,
                size = 42.dp,
            )
            Column {
                Text(
                    text = "مساعد حقيبة السفر",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.textPrimary,
                )
                Text(
                    text = "خزانة كبسولية ذكية بأقل وزن وأكبر عدد إطلالات",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Trip Setup Card
            NeoBrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = colors.surfaceCard,
                borderWidth = KhizanaShapeTokens.HeavyBorderWidth,
                shadowOffset = 4.dp,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    NeoBrutalistTextField(
                        value = state.destination,
                        onValueChange = onDestinationChange,
                        label = "مدينة الوجهة",
                        placeholder = "مثال: دبي، إسطنبول، لندن",
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        WeatherApiService.PopularCitiesAr.forEach { city ->
                            val selected = state.destination.trim() == city
                            NeoBrutalistTag(
                                text = city,
                                tone = if (selected) NeoBrutalistTagTone.AccentLime else NeoBrutalistTagTone.Neutral,
                                shadowOffset = 0.dp,
                                onClick = {
                                    onDestinationChange(city)
                                    onGeneratePlan(city)
                                },
                            )
                        }
                    }

                    // Duration Stepper (1..21 days)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "مدة الرحلة",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = if (state.tripDays <= 3) "تنقل سريع (1–3 أيام)" else "سفر طويل (4–21 يوماً)",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NeoBrutalistIconButton(
                                icon = Icons.Rounded.Remove,
                                contentDescription = "تقليل الأيام",
                                onClick = { onSelectDays(state.tripDays - 1) },
                                enabled = state.tripDays > 1,
                                size = 38.dp,
                                shadowOffset = 2.dp,
                            )
                            Text(
                                text = "${state.tripDays} يوم",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                            )
                            NeoBrutalistIconButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "زيادة الأيام",
                                onClick = { onSelectDays(state.tripDays + 1) },
                                enabled = state.tripDays < 21,
                                backgroundColor = KhizanaPalette.AcidLime,
                                iconTint = KhizanaPalette.CoolBlack,
                                size = 38.dp,
                                shadowOffset = 2.dp,
                            )
                        }
                    }

                    // Trip Purpose Pills
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "طبيعة الرحلة",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TripPurpose.entries.forEach { purpose ->
                                val active = state.purpose == purpose
                                NeoBrutalistTag(
                                    text = purpose.labelAr,
                                    tone = if (active) NeoBrutalistTagTone.ElectricBlue else NeoBrutalistTagTone.Neutral,
                                    shadowOffset = if (active) 2.dp else 0.dp,
                                    onClick = { onSelectPurpose(purpose) },
                                )
                            }
                        }
                    }

                    NeoBrutalistButton(
                        text = if (state.isGenerating) "جاري جلب طقس الوجهة وتجهيز الحقيبة..." else "تجهيز الحقيبة الذكية",
                        onClick = { onGeneratePlan(null) },
                        style = NeoBrutalistButtonStyle.PrimaryGradient,
                        leadingIcon = Icons.Rounded.Luggage,
                        enabled = !state.isGenerating,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            if (state.isGenerating && state.plan == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = KhizanaPalette.ElectricBlueStart)
                }
            }

            // 2. Generated Travel Bag Plan + Interactive Checklist
            state.plan?.let { plan ->
                TravelPlanSummaryCard(plan = plan)

                PackingSection.entries.forEach { section ->
                    val sectionItems = plan.items.filter { it.section == section }
                    if (sectionItems.isNotEmpty()) {
                        PackingSectionCard(
                            section = section,
                            items = sectionItems,
                            onTogglePacked = onTogglePacked,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun TravelPlanSummaryCard(plan: TravelBagPlan) {
    val pct = (plan.progressFraction * 100f).roundToInt()

    NeoBrutalistCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundBrush = KhizanaPalette.AvatarStageGradient,
        borderColor = KhizanaPalette.CoolBlack,
        shadowOffset = 4.dp,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "حقيبة ${plan.destinationAr} • ${plan.tripTypeLabelAr}",
                        style = MaterialTheme.typography.titleMedium,
                        color = KhizanaPalette.CoolWhite,
                    )
                    Text(
                        text = "الطقس المتوقع: ${plan.weather.condition.labelAr} (\u2066${plan.weather.lowTempC.roundToInt()}°..${plan.weather.highTempC.roundToInt()}°C\u2069 • مطر ${plan.weather.rainProbabilityPct}%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = KhizanaPalette.CoolMist,
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = "$pct%",
                        style = MeasurementNumberStyle,
                        color = KhizanaPalette.AcidLime,
                    )
                }
            }

            // Neo-Brutalist Packing Progress Gauge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(CircleShape)
                    .background(KhizanaPalette.CoolBlack)
                    .border(2.dp, KhizanaPalette.CoolWhite, CircleShape),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(plan.progressFraction.coerceIn(0f, 1f))
                        .clip(CircleShape)
                        .background(KhizanaPalette.AcidLime),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "تم تجهيز ${plan.packedCount} من ${plan.items.size} عناصر",
                    style = MaterialTheme.typography.labelMedium,
                    color = KhizanaPalette.AcidLime,
                )
                NeoBrutalistTag(
                    text = "${plan.mixAndMatchOutfitsCount} إطلالة متبادلة",
                    tone = NeoBrutalistTagTone.Clean,
                    shadowOffset = 0.dp,
                )
            }

            Text(
                text = plan.summaryNoteAr,
                style = MaterialTheme.typography.bodySmall,
                color = KhizanaPalette.CoolMist,
            )
        }
    }
}

@Composable
private fun PackingSectionCard(
    section: PackingSection,
    items: List<TravelChecklistItem>,
    onTogglePacked: (String) -> Unit,
) {
    val colors = KhizanaTheme.colors
    val haptic = LocalHapticFeedback.current

    NeoBrutalistCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = colors.surfaceMuted,
        shadowOffset = 0.dp,
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = section.labelAr,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Text(
                    text = "${items.count { it.isPacked }} / ${items.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary,
                )
            }

            items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (item.isPacked) {
                                KhizanaPalette.AcidLime.copy(alpha = 0.18f)
                            } else {
                                colors.surfaceCard
                            },
                        )
                        .border(
                            width = if (item.isPacked) 2.5.dp else 1.5.dp,
                            color = if (item.isPacked) KhizanaPalette.AcidLime else colors.border,
                            shape = RoundedCornerShape(12.dp),
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTogglePacked(item.id)
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (item.isPacked) KhizanaPalette.AcidLime else colors.surfaceMuted)
                            .border(2.dp, KhizanaPalette.CoolBlack, RoundedCornerShape(7.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (item.isPacked) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "تم التجهيز",
                                tint = KhizanaPalette.CoolBlack,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.titleAr,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary,
                            textDecoration = if (item.isPacked) TextDecoration.LineThrough else TextDecoration.None,
                        )
                        Text(
                            text = item.subtitleAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }

                    if (item.isMissingFromCloset) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = "قطعة مقترحة",
                            tint = KhizanaPalette.StatusNeedsWashAmber,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}
