package com.khizana.app.presentation.stylist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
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
import com.khizana.app.data.weather.WeatherCondition
import com.khizana.app.data.weather.WeatherSnapshot
import com.khizana.app.domain.model.OccasionTag
import com.khizana.app.presentation.avatar3d.Avatar3DStage
import com.khizana.app.presentation.avatar3d.Avatar3DState
import com.khizana.app.presentation.avatar3d.AvatarCameraMode
import kotlin.math.roundToInt

@Composable
fun DailyStylistRoute(
    onNavigateBack: () -> Unit,
    viewModel: DailyStylistViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DailyStylistScreen(
        state = uiState,
        onBack = onNavigateBack,
        onCityQueryChange = viewModel::onCityQueryChange,
        onRefreshWeather = viewModel::refreshWeather,
        onSelectOccasion = viewModel::onSelectOccasion,
        onSelectOption = viewModel::onSelectOption,
        onWearSelectedOutfitToday = viewModel::onWearSelectedOutfitToday,
        onSaveSelectedOutfit = viewModel::onSaveSelectedOutfit,
        onDismissFeedback = viewModel::onDismissFeedback,
    )
}

@Composable
fun DailyStylistScreen(
    state: DailyStylistUiState,
    onBack: () -> Unit,
    onCityQueryChange: (String) -> Unit,
    onRefreshWeather: (String) -> Unit,
    onSelectOccasion: (OccasionTag) -> Unit,
    onSelectOption: (Int) -> Unit,
    onWearSelectedOutfitToday: () -> Unit,
    onSaveSelectedOutfit: () -> Unit,
    onDismissFeedback: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KhizanaTheme.colors

    val avatar3DState = remember(
        state.profile,
        state.activeLayerNodes,
        state.activeMaterialColorOverrides,
    ) {
        Avatar3DState(
            gender = state.profile.gender,
            heightCm = state.profile.heightCm,
            weightKg = state.profile.weightKg,
            avatarConfig = state.profile.avatarConfig,
            activeLayerNodes = state.activeLayerNodes,
            materialColorOverrides = state.activeMaterialColorOverrides,
        )
    }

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
                    text = "منسق الإطلالات اليومي",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.textPrimary,
                )
                Text(
                    text = "تنسيقات ذكية من خزانتك النظيفة حسب الطقس والمناسبة",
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
            AnimatedVisibility(visible = state.feedbackAr != null) {
                NeoBrutalistCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = KhizanaPalette.ElectricBlueStart,
                    borderColor = KhizanaPalette.CoolBlack,
                    shadowOffset = 3.dp,
                    contentPadding = PaddingValues(12.dp),
                    onClick = onDismissFeedback,
                ) {
                    Text(
                        text = state.feedbackAr.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = KhizanaPalette.PureWhite,
                    )
                }
            }

            // 1. Live Weather & City Selector Card
            WeatherSummaryCard(
                cityQuery = state.cityQuery,
                weather = state.weather,
                isLoading = state.isLoadingWeather,
                onCityQueryChange = onCityQueryChange,
                onRefreshCity = onRefreshWeather,
            )

            // 2. Occasion Selector Row
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "مناسبة اليوم",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OccasionTag.entries.forEach { occ ->
                        val active = state.selectedOccasion == occ
                        NeoBrutalistTag(
                            text = occ.labelAr,
                            tone = if (active) NeoBrutalistTagTone.AccentLime else NeoBrutalistTagTone.Neutral,
                            shadowOffset = if (active) 2.dp else 0.dp,
                            onClick = { onSelectOccasion(occ) },
                        )
                    }
                }
            }

            // 3. 3D Avatar Preview Wearing Active Recommendation
            if (state.recommendations.isEmpty()) {
                NeoBrutalistCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = colors.surfaceMuted,
                    shadowOffset = 0.dp,
                    contentPadding = PaddingValues(18.dp),
                ) {
                    Text(
                        text = "لا توجد قطع نظيفة كافية لتكوين إطلالة الآن. تحقق من سلة الغسيل أو أضف قطعاً جديدة.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                // 3-Option Switcher Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.recommendations.forEachIndexed { idx, rec ->
                        val selected = idx == state.selectedOptionIndex
                        NeoBrutalistTag(
                            text = "خيار ${idx + 1} (${rec.harmonyScore}%)",
                            tone = if (selected) NeoBrutalistTagTone.AccentLime else NeoBrutalistTagTone.Neutral,
                            leadingIcon = if (selected) Icons.Rounded.AutoAwesome else null,
                            shadowOffset = if (selected) 3.dp else 0.dp,
                            onClick = { onSelectOption(idx) },
                        )
                    }
                }

                // 3D Live Stage Preview
                NeoBrutalistCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp),
                    backgroundColor = KhizanaPalette.MidnightSlate,
                    borderWidth = KhizanaShapeTokens.HeavyBorderWidth,
                    cornerRadius = 20.dp,
                    shadowOffset = 4.dp,
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Avatar3DStage(
                        state = avatar3DState,
                        cameraMode = AvatarCameraMode.FULL_BODY,
                        showCameraControls = false,
                        showAngleQuickBar = false,
                        interactive = true,
                        showDecorativeStars = true,
                        modifier = Modifier.fillMaxSize(),
                        topEndOverlay = {
                            state.activeRecommendation?.let { rec ->
                                NeoBrutalistTag(
                                    text = rec.harmonyBadgeAr,
                                    tone = NeoBrutalistTagTone.AccentLime,
                                    shadowOffset = 2.dp,
                                )
                            }
                        },
                    )
                }

                // Active Recommendation Detail Card
                state.activeRecommendation?.let { rec ->
                    NeoBrutalistCard(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = colors.surfaceCard,
                        shadowOffset = 3.dp,
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = rec.titleAr,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.textPrimary,
                                )
                                NeoBrutalistTag(
                                    text = "تناسق ${rec.harmonyScore}%",
                                    tone = NeoBrutalistTagTone.Clean,
                                    shadowOffset = 0.dp,
                                )
                            }

                            Text(
                                text = rec.reasonAr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textPrimary,
                            )

                            Text(
                                text = rec.weatherAdviceAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )

                            // Garment Pieces Chips with Color Swatches
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                rec.garments.forEach { garment ->
                                    val swatch = remember(garment.primaryColorHex) {
                                        runCatching { Color(android.graphics.Color.parseColor(garment.primaryColorHex)) }
                                            .getOrDefault(KhizanaPalette.ElectricBlueStart)
                                    }
                                    Row(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(colors.surfaceMuted)
                                            .border(1.5.dp, colors.border, CircleShape)
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(swatch)
                                                .border(1.dp, KhizanaPalette.CoolBlack, CircleShape),
                                        )
                                        Text(
                                            text = garment.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.textPrimary,
                                        )
                                    }
                                }
                            }

                            if (state.excludedCount > 0) {
                                Text(
                                    text = "تم استبعاد ${state.excludedCount} قطع تلقائياً لأنها تحتاج غسيل أو عناية.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                NeoBrutalistButton(
                                    text = "ارتديت هذه الإطلالة اليوم",
                                    onClick = onWearSelectedOutfitToday,
                                    style = NeoBrutalistButtonStyle.AccentLime,
                                    leadingIcon = Icons.Rounded.CheckCircle,
                                    enabled = !state.isApplyingAction,
                                    modifier = Modifier.weight(1f),
                                )
                                NeoBrutalistIconButton(
                                    icon = Icons.Rounded.BookmarkAdd,
                                    contentDescription = "حفظ الإطلالة",
                                    onClick = onSaveSelectedOutfit,
                                    enabled = !state.isApplyingAction,
                                    backgroundBrush = KhizanaPalette.HeroBlueGradient,
                                    iconTint = KhizanaPalette.PureWhite,
                                    size = 50.dp,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun WeatherSummaryCard(
    cityQuery: String,
    weather: WeatherSnapshot?,
    isLoading: Boolean,
    onCityQueryChange: (String) -> Unit,
    onRefreshCity: (String) -> Unit,
) {
    NeoBrutalistCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundBrush = KhizanaPalette.HeroBlueGradient,
        borderColor = KhizanaPalette.CoolBlack,
        shadowOffset = 4.dp,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isLoading && weather == null) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            color = KhizanaPalette.AcidLime,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = "جاري تحديث حالة الطقس...",
                            style = MaterialTheme.typography.titleSmall,
                            color = KhizanaPalette.PureWhite,
                        )
                    }
                } else if (weather != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${weather.cityNameAr} • ${weather.condition.labelAr}",
                            style = MaterialTheme.typography.titleMedium,
                            color = KhizanaPalette.PureWhite,
                        )
                        Text(
                            text = "العظمى \u2066${weather.highTempC.roundToInt()}°C\u2069 • الصغرى \u2066${weather.lowTempC.roundToInt()}°C\u2069 • الرطوبة ${weather.humidityPct}% • مطر ${weather.rainProbabilityPct}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = KhizanaPalette.CoolWhite.copy(alpha = 0.9f),
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = weatherIcon(weather.condition),
                            contentDescription = null,
                            tint = KhizanaPalette.AcidLime,
                            modifier = Modifier.size(30.dp),
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = "${weather.currentTempC.roundToInt()}°C",
                                style = MeasurementNumberStyle,
                                color = KhizanaPalette.AcidLime,
                            )
                        }
                    }
                }
            }

            // Quick City Presets
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                WeatherApiService.PopularCitiesAr.forEach { city ->
                    val active = weather?.cityNameAr == city
                    NeoBrutalistTag(
                        text = city,
                        tone = if (active) NeoBrutalistTagTone.AccentLime else NeoBrutalistTagTone.Neutral,
                        shadowOffset = 0.dp,
                        onClick = { onRefreshCity(city) },
                    )
                }
            }

            // Custom City Search
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NeoBrutalistTextField(
                    value = cityQuery,
                    onValueChange = onCityQueryChange,
                    placeholder = "ابحث عن مدينتك...",
                    modifier = Modifier.weight(1f),
                )
                NeoBrutalistIconButton(
                    icon = Icons.Rounded.Search,
                    contentDescription = "تحديث الطقس",
                    onClick = { onRefreshCity(cityQuery) },
                    backgroundColor = KhizanaPalette.AcidLime,
                    iconTint = KhizanaPalette.CoolBlack,
                    size = 46.dp,
                    shadowOffset = 2.dp,
                )
            }
        }
    }
}

private fun weatherIcon(condition: WeatherCondition): ImageVector = when (condition) {
    WeatherCondition.SUNNY -> Icons.Rounded.WbSunny
    WeatherCondition.PARTLY_CLOUDY -> Icons.Rounded.WbCloudy
    WeatherCondition.CLOUDY -> Icons.Rounded.Cloud
    WeatherCondition.RAINY -> Icons.Rounded.WaterDrop
    WeatherCondition.STORMY -> Icons.Rounded.Thunderstorm
    WeatherCondition.SNOWY -> Icons.Rounded.AcUnit
}
