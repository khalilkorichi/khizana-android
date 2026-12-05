package com.khizana.app.presentation.wardrobe

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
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
import com.khizana.app.domain.model.WashStatus
import com.khizana.app.presentation.home_closet.GarmentIllustrationCanvas

private val QuickDamagePresets = listOf(
    "بهتان طفيف في اللون",
    "زر مفقود",
    "تنسيل بسيط في الخيط",
    "بقعة تحتاج معالجة",
)

@Composable
fun GarmentDetailRoute(
    onNavigateBack: () -> Unit,
    viewModel: GarmentDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.deletedSuccessfully) {
        if (uiState.deletedSuccessfully) {
            onNavigateBack()
        }
    }

    GarmentDetailScreen(
        state = uiState,
        onBack = onNavigateBack,
        onRecordWearToday = viewModel::onRecordWearToday,
        onMarkInLaundry = viewModel::onMarkInLaundry,
        onMarkWashedClean = viewModel::onMarkWashedClean,
        onAddDamageNote = viewModel::onAddDamageNote,
        onRemoveDamageNote = viewModel::onRemoveDamageNote,
        onRescanCareLabel = viewModel::onRescanCareLabel,
        onDeleteGarment = viewModel::onDeleteGarment,
        onDismissFeedback = viewModel::onDismissFeedback,
    )
}

@Composable
fun GarmentDetailScreen(
    state: GarmentDetailUiState,
    onBack: () -> Unit,
    onRecordWearToday: () -> Unit,
    onMarkInLaundry: () -> Unit,
    onMarkWashedClean: () -> Unit,
    onAddDamageNote: (String) -> Unit,
    onRemoveDamageNote: (String) -> Unit,
    onRescanCareLabel: (Bitmap) -> Unit,
    onDeleteGarment: () -> Unit,
    onDismissFeedback: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KhizanaTheme.colors
    var customDamageNote by remember { mutableStateOf("") }

    val labelCameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview(),
    ) { bmp -> if (bmp != null) onRescanCareLabel(bmp) }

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
                Text(
                    text = "تفاصيل القطعة والعناية",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.textPrimary,
                )
            }
            NeoBrutalistIconButton(
                icon = Icons.Rounded.DeleteOutline,
                contentDescription = "حذف القطعة",
                onClick = onDeleteGarment,
                backgroundColor = KhizanaPalette.StatusWornCoral,
                iconTint = KhizanaPalette.PureWhite,
                size = 40.dp,
            )
        }

        val garment = state.garment
        if (state.isLoading || garment == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (state.isLoading) {
                    CircularProgressIndicator(color = KhizanaPalette.ElectricBlueStart)
                } else {
                    Text("لم يتم العثور على القطعة", color = colors.textSecondary)
                }
            }
            return
        }

        val life = garment.lifecycleState
        val care = garment.careProfile
        val conditionColor = when {
            life.conditionScore >= 70 -> KhizanaPalette.StatusCleanMint
            life.conditionScore >= 40 -> KhizanaPalette.StatusNeedsWashAmber
            else -> KhizanaPalette.StatusWornCoral
        }
        val washTone = when (life.washStatus) {
            WashStatus.CLEAN -> NeoBrutalistTagTone.Clean
            WashStatus.NEEDS_WASH -> NeoBrutalistTagTone.NeedsWash
            WashStatus.IN_LAUNDRY -> NeoBrutalistTagTone.ElectricBlue
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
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

            // Garment Hero Card
            NeoBrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundBrush = KhizanaPalette.AvatarStageGradient,
                borderColor = colors.border,
                shadowColor = colors.shadow,
                borderWidth = KhizanaShapeTokens.HeavyBorderWidth,
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NeoBrutalistTag(
                            text = life.washStatus.labelAr,
                            tone = washTone,
                            shadowOffset = 2.dp,
                        )
                        NeoBrutalistTag(
                            text = garment.sizeLabel,
                            tone = NeoBrutalistTagTone.AccentLime,
                            shadowOffset = 2.dp,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!garment.imageUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = garment.imageUrl,
                                contentDescription = garment.name,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            GarmentIllustrationCanvas(
                                category = garment.category,
                                subCategory = garment.subCategory,
                                primaryColorHex = garment.primaryColorHex,
                                modifier = Modifier.size(144.dp),
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = garment.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = KhizanaPalette.CoolWhite,
                        )
                        if (garment.brand.isNotBlank()) {
                            Text(
                                text = garment.brand,
                                style = MaterialTheme.typography.bodyMedium,
                                color = KhizanaPalette.CoolMist,
                            )
                        }
                    }
                }
            }

            // Quick Wear & Wash Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                NeoBrutalistButton(
                    text = "ارتديتها اليوم",
                    onClick = onRecordWearToday,
                    style = NeoBrutalistButtonStyle.AccentLime,
                    leadingIcon = Icons.Rounded.CheckCircle,
                    modifier = Modifier.weight(1f),
                    shadowOffset = 3.dp,
                )
                if (life.washStatus == WashStatus.CLEAN) {
                    NeoBrutalistButton(
                        text = "للغسيل",
                        onClick = onMarkInLaundry,
                        style = NeoBrutalistButtonStyle.Surface,
                        leadingIcon = Icons.Rounded.LocalLaundryService,
                        modifier = Modifier.weight(0.75f),
                        shadowOffset = 3.dp,
                    )
                } else {
                    NeoBrutalistButton(
                        text = "تم الغسيل",
                        onClick = onMarkWashedClean,
                        style = NeoBrutalistButtonStyle.PrimaryGradient,
                        leadingIcon = Icons.Rounded.LocalLaundryService,
                        modifier = Modifier.weight(0.85f),
                        shadowOffset = 3.dp,
                    )
                }
            }

            // Condition & Lifespan Card (0..100%)
            NeoBrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = colors.surfaceCard,
                shadowOffset = 3.dp,
                cornerRadius = 16.dp,
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "حالة القطعة والعمر الافتراضي",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "${life.conditionScore}%",
                            style = MeasurementNumberStyle,
                            color = conditionColor,
                        )
                    }

                    // Neo-Brutalist Progress Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceMuted)
                            .border(2.dp, colors.border, CircleShape),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((life.conditionScore / 100f).coerceIn(0.05f, 1f))
                                .clip(CircleShape)
                                .background(conditionColor),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        LifecycleStatPill("اللبسات منذ الغسيل", "${life.wearsSinceLastWash} / ${care.maxWearsBeforeWash}")
                        LifecycleStatPill("إجمالي الارتداء", "${life.totalWearsCount}")
                        LifecycleStatPill("عدد الغسلات", "${life.totalWashCount}")
                    }

                    if (life.conditionScore <= 35) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = KhizanaPalette.StatusWornCoral,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "اقتربت القطعة من نهاية عمرها الافتراضي، يُنصح بتفقدها أو استبدالها قريباً.",
                                style = MaterialTheme.typography.bodySmall,
                                color = KhizanaPalette.StatusWornCoral,
                            )
                        }
                    }
                }
            }

            // Care Label Instructions Card
            NeoBrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = colors.surfaceMuted,
                shadowOffset = 0.dp,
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
                            text = "تعليمات الغسيل والعناية",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                        )
                        NeoBrutalistTag(
                            text = if (state.isScanningLabel) "جاري المسح..." else "مسح الملصق",
                            tone = NeoBrutalistTagTone.ElectricBlue,
                            leadingIcon = Icons.Rounded.DocumentScanner,
                            shadowOffset = 2.dp,
                            onClick = { if (!state.isScanningLabel) labelCameraLauncher.launch(null) },
                        )
                    }

                    Text(
                        text = "القماش: ${care.fabricComposition}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary,
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        NeoBrutalistTag(
                            text = if (care.dryCleanOnly) "تنظيف جاف فقط" else "غسيل \u2066${care.washTempCelsius}°C\u2069",
                            tone = NeoBrutalistTagTone.AccentLime,
                            shadowOffset = 0.dp,
                        )
                        NeoBrutalistTag(
                            text = if (care.allowBleach) "يسمح بالمبيض" else "ممنوع المبيض",
                            tone = NeoBrutalistTagTone.Neutral,
                            shadowOffset = 0.dp,
                        )
                        NeoBrutalistTag(
                            text = if (care.tumbleDry) "نشافة حرارية" else "تجفيف هوائي",
                            tone = NeoBrutalistTagTone.Neutral,
                            shadowOffset = 0.dp,
                        )
                        NeoBrutalistTag(
                            text = "غسيل كل ${care.maxWearsBeforeWash} لبسات",
                            tone = NeoBrutalistTagTone.Clean,
                            shadowOffset = 0.dp,
                        )
                    }
                }
            }

            // Damage Notes Log Card
            NeoBrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = colors.surfaceCard,
                shadowOffset = 0.dp,
                cornerRadius = 16.dp,
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "ملاحظات التلف والصيانة",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                    )

                    // Quick Preset Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        QuickDamagePresets.forEach { preset ->
                            NeoBrutalistTag(
                                text = "+ $preset",
                                tone = NeoBrutalistTagTone.Neutral,
                                shadowOffset = 0.dp,
                                onClick = { onAddDamageNote(preset) },
                            )
                        }
                    }

                    // Active Logged Notes
                    if (life.damageNotes.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            life.damageNotes.forEach { note ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(KhizanaPalette.StatusWornCoral.copy(alpha = 0.14f))
                                        .border(1.5.dp, KhizanaPalette.StatusWornCoral, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textPrimary,
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "إزالة الملاحظة",
                                        tint = KhizanaPalette.StatusWornCoral,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable { onRemoveDamageNote(note) },
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        NeoBrutalistTextField(
                            value = customDamageNote,
                            onValueChange = { customDamageNote = it },
                            placeholder = "أضف ملاحظة صيانة...",
                            modifier = Modifier.weight(1f),
                        )
                        NeoBrutalistIconButton(
                            icon = Icons.Rounded.Add,
                            contentDescription = "إضافة ملاحظة",
                            onClick = {
                                if (customDamageNote.isNotBlank()) {
                                    onAddDamageNote(customDamageNote)
                                    customDamageNote = ""
                                }
                            },
                            backgroundColor = KhizanaPalette.AcidLime,
                            iconTint = KhizanaPalette.CoolBlack,
                            size = 48.dp,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun LifecycleStatPill(label: String, value: String) {
    val colors = KhizanaTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
        Text(text = value, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
    }
}
