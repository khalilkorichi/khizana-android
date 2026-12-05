package com.khizana.app.presentation.size_matcher

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.TableChart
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.input.KeyboardType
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
import com.khizana.app.core.designsystem.neoBrutalistShadow
import com.khizana.app.core.ui.rememberSafeCameraLauncher
import com.khizana.app.domain.model.FitPreference
import com.khizana.app.domain.usecase.EvaluatedSizeRow
import com.khizana.app.domain.usecase.FitVerdict
import com.khizana.app.domain.usecase.GarmentSizeMatchReport
import com.khizana.app.domain.usecase.MatcherGarmentType
import com.khizana.app.domain.usecase.MeasurementUnit
import com.khizana.app.domain.usecase.RegionFitResult

@Composable
fun QuickSizeMatcherRoute(
    onNavigateBack: () -> Unit,
    viewModel: QuickSizeMatcherViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    QuickSizeMatcherScreen(
        state = uiState,
        onBack = onNavigateBack,
        onSelectMode = viewModel::onSelectMode,
        onSelectGarmentType = viewModel::onSelectGarmentType,
        onSelectUnit = viewModel::onSelectUnit,
        onSelectFitPreference = viewModel::onSelectFitPreference,
        onUpdateField = viewModel::onUpdateField,
        onStepField = viewModel::onStepField,
        onClearInputs = viewModel::onClearInputs,
        onScanChartImage = viewModel::onScanChartImage,
        onLoadSampleStoreChart = viewModel::onLoadSampleStoreChart,
    )
}

@Composable
fun QuickSizeMatcherScreen(
    state: QuickSizeMatcherUiState,
    onBack: () -> Unit,
    onSelectMode: (SizeMatcherMode) -> Unit,
    onSelectGarmentType: (MatcherGarmentType) -> Unit,
    onSelectUnit: (MeasurementUnit) -> Unit,
    onSelectFitPreference: (FitPreference) -> Unit,
    onUpdateField: (String, String) -> Unit,
    onStepField: (String, Float) -> Unit,
    onClearInputs: () -> Unit,
    onScanChartImage: (Bitmap) -> Unit,
    onLoadSampleStoreChart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KhizanaTheme.colors
    val context = LocalContext.current

    val launchChartCamera = rememberSafeCameraLauncher(
        onBitmapCaptured = onScanChartImage,
    )

    val chartGalleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            val bmp = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                        decoder.isMutableRequired = false
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    }
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
            }.getOrNull()
            if (bmp != null) onScanChartImage(bmp)
        }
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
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
                        text = "مقارنة المقاس للتسوق",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "قارن مقاس القطعة بقياسات جسمك فوراً داخل المتجر",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }
            }
            if (state.mode == SizeMatcherMode.MANUAL) {
                NeoBrutalistIconButton(
                    icon = Icons.Rounded.Refresh,
                    contentDescription = "مسح الأرقام",
                    onClick = onClearInputs,
                    size = 40.dp,
                )
            }
        }

        // Dual Mode Switcher (Manual Numeric Input | Camera Chart Scanner)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SizeMatcherMode.entries.forEach { mode ->
                val selected = state.mode == mode
                val icon = if (mode == SizeMatcherMode.MANUAL) {
                    Icons.Rounded.Straighten
                } else {
                    Icons.Rounded.DocumentScanner
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (selected) {
                                Modifier.neoBrutalistShadow(
                                    color = KhizanaPalette.ElectricBlueStart,
                                    offsetX = 3.dp,
                                    offsetY = 3.dp,
                                    cornerRadius = 999.dp,
                                )
                            } else {
                                Modifier
                            },
                        )
                        .clip(CircleShape)
                        .background(if (selected) KhizanaPalette.AcidLime else colors.surfaceMuted)
                        .border(2.dp, if (selected) KhizanaPalette.CoolBlack else colors.border, CircleShape)
                        .clickable { onSelectMode(mode) }
                        .padding(vertical = 10.dp, horizontal = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected) KhizanaPalette.CoolBlack else colors.textPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = mode.labelAr,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) KhizanaPalette.CoolBlack else colors.textPrimary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Shared Category & Fit Selectors
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Garment Type Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.visibleGarmentTypes.forEach { type ->
                    val active = state.garmentType == type
                    NeoBrutalistTag(
                        text = type.labelAr,
                        tone = if (active) NeoBrutalistTagTone.AccentLime else NeoBrutalistTagTone.Neutral,
                        shadowOffset = if (active) 2.dp else 0.dp,
                        onClick = { onSelectGarmentType(type) },
                    )
                }
            }

            // Fit Preference + Unit Toggle Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FitPreference.entries.forEach { fit ->
                        val active = state.fitPreference == fit
                        NeoBrutalistTag(
                            text = fit.labelAr.substringBefore(" "),
                            tone = if (active) NeoBrutalistTagTone.ElectricBlue else NeoBrutalistTagTone.Neutral,
                            shadowOffset = if (active) 2.dp else 0.dp,
                            onClick = { onSelectFitPreference(fit) },
                        )
                    }
                }

                if (state.mode == SizeMatcherMode.MANUAL && state.garmentType != MatcherGarmentType.SHOES) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MeasurementUnit.entries.forEach { unit ->
                            val active = state.unit == unit
                            NeoBrutalistTag(
                                text = unit.labelAr,
                                tone = if (active) NeoBrutalistTagTone.AccentLime else NeoBrutalistTagTone.Neutral,
                                shadowOffset = 0.dp,
                                onClick = { onSelectUnit(unit) },
                            )
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = state.mode,
                label = "size_matcher_mode_body",
            ) { mode ->
                when (mode) {
                    SizeMatcherMode.MANUAL -> ManualMatcherBody(
                        state = state,
                        onUpdateField = onUpdateField,
                        onStepField = onStepField,
                    )

                    SizeMatcherMode.CAMERA_CHART -> CameraChartMatcherBody(
                        state = state,
                        onLaunchCamera = launchChartCamera,
                        onLaunchGallery = {
                            chartGalleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        onLoadSampleChart = onLoadSampleStoreChart,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun ManualMatcherBody(
    state: QuickSizeMatcherUiState,
    onUpdateField: (String, String) -> Unit,
    onStepField: (String, Float) -> Unit,
) {
    val unitLabel = state.unit.symbol

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Live Verdict Card
        state.manualReport?.let { report ->
            VerdictBannerCard(report = report)
        }

        // One-Hand Large Numeric Input Controls by Category
        when (state.garmentType) {
            MatcherGarmentType.TOPS, MatcherGarmentType.OUTERWEAR -> {
                QuickMeasureInputRow(
                    label = "محيط الصدر في القطعة ($unitLabel)",
                    myMeasureHint = "قياس جسمك: ${state.body.chestCm} سم",
                    value = state.chestInput,
                    onValueChange = { onUpdateField("chest", it) },
                    onStep = { onStepField("chest", it) },
                )
                QuickMeasureInputRow(
                    label = "طول القطعة ($unitLabel)",
                    myMeasureHint = "الطول المناسب لك: ${state.body.torsoLengthCm} سم",
                    value = state.topLengthInput,
                    onValueChange = { onUpdateField("topLength", it) },
                    onStep = { onStepField("topLength", it) },
                )
                QuickMeasureInputRow(
                    label = "عرض الأكتاف ($unitLabel) - اختياري",
                    myMeasureHint = "أكتافك: ${state.body.shoulderWidthCm} سم",
                    value = state.shoulderInput,
                    onValueChange = { onUpdateField("shoulder", it) },
                    onStep = { onStepField("shoulder", it) },
                )
                QuickMeasureInputRow(
                    label = "طول الكم ($unitLabel) - اختياري",
                    myMeasureHint = "كمّك: ${state.body.sleeveLengthCm} سم",
                    value = state.sleeveInput,
                    onValueChange = { onUpdateField("sleeve", it) },
                    onStep = { onStepField("sleeve", it) },
                )
            }

            MatcherGarmentType.DRESSES -> {
                QuickMeasureInputRow(
                    label = "محيط الصدر ($unitLabel)",
                    myMeasureHint = "جسمك: ${state.body.chestCm} سم",
                    value = state.chestInput,
                    onValueChange = { onUpdateField("chest", it) },
                    onStep = { onStepField("chest", it) },
                )
                QuickMeasureInputRow(
                    label = "محيط الخصر ($unitLabel)",
                    myMeasureHint = "جسمك: ${state.body.waistCm} سم",
                    value = state.waistInput,
                    onValueChange = { onUpdateField("waist", it) },
                    onStep = { onStepField("waist", it) },
                )
                QuickMeasureInputRow(
                    label = "محيط الأرداف ($unitLabel)",
                    myMeasureHint = "جسمك: ${state.body.hipsCm} سم",
                    value = state.hipsInput,
                    onValueChange = { onUpdateField("hips", it) },
                    onStep = { onStepField("hips", it) },
                )
                QuickMeasureInputRow(
                    label = "طول الفستان ($unitLabel) - اختياري",
                    myMeasureHint = "المرجعي: ${(state.body.torsoLengthCm + 28f).toInt()} سم",
                    value = state.topLengthInput,
                    onValueChange = { onUpdateField("topLength", it) },
                    onStep = { onStepField("topLength", it) },
                )
            }

            MatcherGarmentType.BOTTOMS -> {
                QuickMeasureInputRow(
                    label = "محيط الخصر في القطعة ($unitLabel)",
                    myMeasureHint = "خصرك: ${state.body.waistCm} سم",
                    value = state.waistInput,
                    onValueChange = { onUpdateField("waist", it) },
                    onStep = { onStepField("waist", it) },
                )
                QuickMeasureInputRow(
                    label = "الطول الكلي للسروال ($unitLabel)",
                    myMeasureHint = "الطول الخارجي لك: ${state.body.outseamCm} سم",
                    value = state.outseamInput,
                    onValueChange = { onUpdateField("outseam", it) },
                    onStep = { onStepField("outseam", it) },
                )
                QuickMeasureInputRow(
                    label = "محيط الأرداف ($unitLabel) - اختياري",
                    myMeasureHint = "أردافك: ${state.body.hipsCm} سم",
                    value = state.hipsInput,
                    onValueChange = { onUpdateField("hips", it) },
                    onStep = { onStepField("hips", it) },
                )
                QuickMeasureInputRow(
                    label = "طول الساق الداخلي ($unitLabel) - اختياري",
                    myMeasureHint = "الساق الداخلي لك: ${state.body.inseamCm} سم",
                    value = state.inseamInput,
                    onValueChange = { onUpdateField("inseam", it) },
                    onStep = { onStepField("inseam", it) },
                )
            }

            MatcherGarmentType.SHOES -> {
                QuickMeasureInputRow(
                    label = "مقاس الحذاء الأوروبي (EU)",
                    myMeasureHint = "مقاسك المعتاد: EU ${state.body.shoeSizeEu.toInt()}",
                    value = state.shoeEuInput,
                    onValueChange = { onUpdateField("shoeEu", it) },
                    onStep = { onStepField("shoeEu", it) },
                )
                QuickMeasureInputRow(
                    label = "أو طول النعل الداخلي (cm)",
                    myMeasureHint = "طول قدمك: ${state.body.footLengthCm} سم",
                    value = state.footLengthInput,
                    onValueChange = { onUpdateField("footLength", it) },
                    onStep = { onStepField("footLength", it) },
                )
            }
        }

        // Per-Region Detailed Breakdown
        val regions = state.manualReport?.regions.orEmpty()
        if (regions.isNotEmpty()) {
            RegionBreakdownCard(regions = regions)
        }
    }
}

@Composable
private fun CameraChartMatcherBody(
    state: QuickSizeMatcherUiState,
    onLaunchCamera: () -> Unit,
    onLaunchGallery: () -> Unit,
    onLoadSampleChart: () -> Unit,
) {
    val colors = KhizanaTheme.colors

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        NeoBrutalistCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundBrush = KhizanaPalette.AvatarStageGradient,
            borderWidth = KhizanaShapeTokens.HeavyBorderWidth,
            cornerRadius = 18.dp,
            contentPadding = PaddingValues(16.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Rounded.DocumentScanner,
                    contentDescription = null,
                    tint = KhizanaPalette.AcidLime,
                    modifier = Modifier.size(40.dp),
                )
                Text(
                    text = "صوّر جدول المقاسات أو بطاقة القطعة",
                    style = MaterialTheme.typography.titleMedium,
                    color = KhizanaPalette.CoolWhite,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "يقرأ التطبيق صفوف الجدول (S, M, L, XL) ويحوّل البوصة إلى سنتيمتر تلقائياً ليبرز المقاس الأنسب لجسمك.",
                    style = MaterialTheme.typography.bodySmall,
                    color = KhizanaPalette.CoolMist,
                    textAlign = TextAlign.Center,
                )

                if (state.isScanningChart) {
                    CircularProgressIndicator(color = KhizanaPalette.AcidLime, strokeWidth = 3.dp)
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        NeoBrutalistButton(
                            text = "تصوير الجدول",
                            onClick = onLaunchCamera,
                            style = NeoBrutalistButtonStyle.AccentLime,
                            leadingIcon = Icons.Rounded.CameraAlt,
                            modifier = Modifier.weight(1f),
                        )
                        NeoBrutalistButton(
                            text = "من المعرض",
                            onClick = onLaunchGallery,
                            style = NeoBrutalistButtonStyle.Surface,
                            leadingIcon = Icons.Rounded.PhotoLibrary,
                            modifier = Modifier.weight(0.85f),
                        )
                    }
                    NeoBrutalistButton(
                        text = "تجربة جدول متجر نموذجي الآن",
                        onClick = onLoadSampleChart,
                        style = NeoBrutalistButtonStyle.PrimaryGradient,
                        leadingIcon = Icons.Rounded.TableChart,
                        modifier = Modifier.fillMaxWidth(),
                        shadowOffset = 3.dp,
                    )
                }
            }
        }

        if (!state.scannerNoticeAr.isNullOrBlank()) {
            NeoBrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = colors.surfaceMuted,
                shadowOffset = 0.dp,
                contentPadding = PaddingValues(12.dp),
            ) {
                Text(
                    text = state.scannerNoticeAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textPrimary,
                )
            }
        }

        val chartReport = state.chartReport
        if (chartReport != null && chartReport.rows.isNotEmpty()) {
            chartReport.bestRow?.let { best ->
                NeoBrutalistCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = KhizanaPalette.AcidLime,
                    borderColor = KhizanaPalette.CoolBlack,
                    shadowOffset = 4.dp,
                    cornerRadius = 16.dp,
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "المقاس الأنسب لك في هذا الجدول",
                                style = MaterialTheme.typography.labelMedium,
                                color = KhizanaPalette.CoolBlack,
                            )
                            Text(
                                text = "${best.sizeLabel} • ${best.report.headlineAr}",
                                style = MaterialTheme.typography.titleLarge,
                                color = KhizanaPalette.CoolBlack,
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = KhizanaPalette.CoolBlack,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
            }

            chartReport.rows.forEach { row ->
                EvaluatedChartRowCard(row = row)
            }
        }
    }
}

@Composable
private fun VerdictBannerCard(report: GarmentSizeMatchReport) {
    val bgColor = verdictColor(report.overallVerdict)
    val contentColor = when (report.overallVerdict) {
        FitVerdict.PERFECT_MATCH, FitVerdict.SLIGHTLY_TIGHT, FitVerdict.TOO_LOOSE -> KhizanaPalette.CoolBlack
        FitVerdict.SLIGHTLY_LOOSE, FitVerdict.TOO_TIGHT -> KhizanaPalette.PureWhite
    }
    val icon = when (report.overallVerdict) {
        FitVerdict.PERFECT_MATCH -> Icons.Rounded.CheckCircle
        else -> Icons.Rounded.WarningAmber
    }

    NeoBrutalistCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = bgColor,
        borderColor = KhizanaPalette.CoolBlack,
        shadowOffset = 4.dp,
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(24.dp))
                    Text(
                        text = report.headlineAr,
                        style = MaterialTheme.typography.titleMedium,
                        color = contentColor,
                    )
                }
                if (report.fitScore > 0) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = "${report.fitScore}%",
                            style = MeasurementNumberStyle,
                            color = contentColor,
                        )
                    }
                }
            }
            Text(
                text = report.summaryAr,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.9f),
            )
        }
    }
}

@Composable
private fun QuickMeasureInputRow(
    label: String,
    myMeasureHint: String,
    value: String,
    onValueChange: (String) -> Unit,
    onStep: (Float) -> Unit,
) {
    val colors = KhizanaTheme.colors
    NeoBrutalistCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = colors.surfaceCard,
        shadowOffset = 2.dp,
        cornerRadius = 14.dp,
        contentPadding = PaddingValues(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(label, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                Text(myMeasureHint, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NeoBrutalistIconButton(
                    icon = Icons.Rounded.Remove,
                    contentDescription = "تقليل",
                    onClick = { onStep(-1f) },
                    size = 44.dp,
                    shadowOffset = 2.dp,
                )
                NeoBrutalistTextField(
                    value = value,
                    onValueChange = onValueChange,
                    placeholder = "0",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                )
                NeoBrutalistIconButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = "زيادة",
                    onClick = { onStep(1f) },
                    backgroundColor = KhizanaPalette.AcidLime,
                    iconTint = KhizanaPalette.CoolBlack,
                    size = 44.dp,
                    shadowOffset = 2.dp,
                )
            }
        }
    }
}

@Composable
private fun RegionBreakdownCard(regions: List<RegionFitResult>) {
    val colors = KhizanaTheme.colors
    NeoBrutalistCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = colors.surfaceMuted,
        shadowOffset = 0.dp,
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "تفصيل المطابقة حسب مناطق الجسم",
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
            )
            regions.forEach { region ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceCard)
                        .border(1.5.dp, colors.border, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = region.regionLabelAr,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = region.adviceAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(verdictColor(region.verdict))
                            .border(1.5.dp, KhizanaPalette.CoolBlack, CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = "${region.garmentCm} cm",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (region.verdict == FitVerdict.TOO_TIGHT || region.verdict == FitVerdict.SLIGHTLY_LOOSE) {
                                    KhizanaPalette.PureWhite
                                } else {
                                    KhizanaPalette.CoolBlack
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EvaluatedChartRowCard(row: EvaluatedSizeRow) {
    val colors = KhizanaTheme.colors
    NeoBrutalistCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = if (row.isBestMatch) colors.surfaceCard else colors.surfaceMuted,
        borderColor = if (row.isBestMatch) KhizanaPalette.AcidLime else colors.border,
        borderWidth = if (row.isBestMatch) 3.dp else 2.dp,
        shadowOffset = if (row.isBestMatch) 3.dp else 0.dp,
        cornerRadius = 14.dp,
        contentPadding = PaddingValues(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    NeoBrutalistTag(
                        text = row.sizeLabel,
                        tone = if (row.isBestMatch) NeoBrutalistTagTone.AccentLime else NeoBrutalistTagTone.Neutral,
                        shadowOffset = 0.dp,
                    )
                    Text(
                        text = row.report.overallVerdict.labelAr,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary,
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = "${row.report.fitScore}%",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (row.isBestMatch) KhizanaPalette.ElectricBlueStart else colors.textSecondary,
                    )
                }
            }
            if (row.report.regions.isNotEmpty()) {
                Text(
                    text = row.report.regions.joinToString(" • ") { "${it.regionLabelAr}: ${it.adviceAr}" },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }
        }
    }
}

private fun verdictColor(verdict: FitVerdict): Color = when (verdict) {
    FitVerdict.PERFECT_MATCH -> KhizanaPalette.AcidLime
    FitVerdict.SLIGHTLY_LOOSE -> KhizanaPalette.ElectricBlueEnd
    FitVerdict.TOO_LOOSE -> KhizanaPalette.StatusNeedsWashAmber
    FitVerdict.SLIGHTLY_TIGHT -> KhizanaPalette.StatusNeedsWashAmber
    FitVerdict.TOO_TIGHT -> KhizanaPalette.StatusWornCoral
}
