package com.khizana.app.presentation.wardrobe

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.khizana.app.core.designsystem.KhizanaPalette
import com.khizana.app.core.designsystem.KhizanaShapeTokens
import com.khizana.app.core.designsystem.KhizanaTheme
import com.khizana.app.core.designsystem.components.NeoBrutalistButton
import com.khizana.app.core.designsystem.components.NeoBrutalistButtonStyle
import com.khizana.app.core.designsystem.components.NeoBrutalistCard
import com.khizana.app.core.designsystem.components.NeoBrutalistIconButton
import com.khizana.app.core.designsystem.components.NeoBrutalistTag
import com.khizana.app.core.designsystem.components.NeoBrutalistTagTone
import com.khizana.app.core.designsystem.components.NeoBrutalistTextField
import com.khizana.app.domain.model.CareProfile
import com.khizana.app.domain.model.GarmentCategory
import com.khizana.app.domain.model.OccasionTag
import com.khizana.app.domain.model.SeasonTag
import com.khizana.app.presentation.home_closet.GarmentIllustrationCanvas

private val GarmentPaletteOptions = listOf(
    "#F7F9FC" to "WHITE",
    "#1A1D26" to "BLACK",
    "#252943" to "NAVY",
    "#3A4EFB" to "BLUE",
    "#5EA6E8" to "BLUE",
    "#2D6A5B" to "GREEN",
    "#C9B08F" to "BEIGE",
    "#6B4226" to "BROWN",
    "#8B2E3C" to "RED",
    "#E3FF3B" to "YELLOW",
    "#7A7E8C" to "GRAY",
)

@Composable
fun SmartAddGarmentRoute(
    onNavigateBack: () -> Unit,
    viewModel: SmartAddGarmentViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.savedSuccessfully) {
        if (uiState.savedSuccessfully) {
            onNavigateBack()
        }
    }

    SmartAddGarmentScreen(
        state = uiState,
        onBack = onNavigateBack,
        onGarmentPhotoCaptured = viewModel::onGarmentPhotoCaptured,
        onToggleUseSegmentedPhoto = viewModel::onToggleUseSegmentedPhoto,
        onSelectProductCandidate = viewModel::onSelectProductCandidate,
        onNameChange = viewModel::onNameChange,
        onBrandChange = viewModel::onBrandChange,
        onSizeChange = viewModel::onSizeChange,
        onSelectCategory = viewModel::onSelectCategory,
        onSelectColor = viewModel::onSelectColor,
        onToggleSeason = viewModel::onToggleSeason,
        onToggleOccasion = viewModel::onToggleOccasion,
        onCareLabelPhotoCaptured = viewModel::onCareLabelPhotoCaptured,
        onUpdateCareProfile = viewModel::onUpdateCareProfile,
        onDismissNotice = viewModel::onDismissNotice,
        onSave = viewModel::onSaveGarment,
    )
}

@Composable
fun SmartAddGarmentScreen(
    state: SmartAddGarmentUiState,
    onBack: () -> Unit,
    onGarmentPhotoCaptured: (Bitmap) -> Unit,
    onToggleUseSegmentedPhoto: (Boolean) -> Unit,
    onSelectProductCandidate: (String?) -> Unit,
    onNameChange: (String) -> Unit,
    onBrandChange: (String) -> Unit,
    onSizeChange: (String) -> Unit,
    onSelectCategory: (GarmentCategory) -> Unit,
    onSelectColor: (String, String) -> Unit,
    onToggleSeason: (SeasonTag) -> Unit,
    onToggleOccasion: (OccasionTag) -> Unit,
    onCareLabelPhotoCaptured: (Bitmap) -> Unit,
    onUpdateCareProfile: ((CareProfile) -> CareProfile) -> Unit,
    onDismissNotice: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KhizanaTheme.colors
    val context = LocalContext.current
    val allowedCategories = remember(state.gender) { GarmentCategory.closetTabsFor(state.gender) }

    fun decodeUriBitmap(uri: android.net.Uri): Bitmap? = runCatching {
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

    val garmentCameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview(),
    ) { bmp -> if (bmp != null) onGarmentPhotoCaptured(bmp) }

    val garmentGalleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri -> uri?.let(::decodeUriBitmap)?.let(onGarmentPhotoCaptured) }

    val careLabelCameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview(),
    ) { bmp -> if (bmp != null) onCareLabelPhotoCaptured(bmp) }

    val careLabelGalleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri -> uri?.let(::decodeUriBitmap)?.let(onCareLabelPhotoCaptured) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Top Header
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
                        text = "إضافة قطعة ذكية",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "صوّر القطعة وملصق الغسيل لإضافتها بدقة",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }
            }
        }

        // Scrollable Body
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AnimatedVisibility(visible = state.statusNoticeAr != null) {
                NeoBrutalistCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = KhizanaPalette.ElectricBlueStart,
                    borderColor = KhizanaPalette.CoolBlack,
                    shadowOffset = 3.dp,
                    contentPadding = PaddingValues(12.dp),
                    onClick = onDismissNotice,
                ) {
                    Text(
                        text = state.statusNoticeAr.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = KhizanaPalette.PureWhite,
                    )
                }
            }

            // 1. Garment Photo Studio & Background Removal Preview
            NeoBrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundBrush = KhizanaPalette.AvatarStageGradient,
                borderColor = colors.border,
                shadowColor = colors.shadow,
                borderWidth = KhizanaShapeTokens.HeavyBorderWidth,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(206.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(KhizanaPalette.CoolWhite.copy(alpha = 0.08f))
                            .border(1.5.dp, KhizanaPalette.CoolMist.copy(alpha = 0.25f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        val activeBitmap = if (state.useSegmentedPhoto) {
                            state.segmentedPhoto ?: state.originalPhoto
                        } else {
                            state.originalPhoto
                        }

                        when {
                            state.isProcessingPhoto -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    CircularProgressIndicator(
                                        color = KhizanaPalette.AcidLime,
                                        strokeWidth = 3.dp,
                                    )
                                    Text(
                                        text = "جاري عزل الخلفية وتحليل القطعة...",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = KhizanaPalette.CoolWhite,
                                    )
                                }
                            }

                            !state.selectedProductCandidateUrl.isNullOrBlank() -> {
                                AsyncImage(
                                    model = state.selectedProductCandidateUrl,
                                    contentDescription = state.name,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp),
                                )
                            }

                            activeBitmap != null -> {
                                Image(
                                    bitmap = activeBitmap.asImageBitmap(),
                                    contentDescription = state.name,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp),
                                )
                            }

                            else -> {
                                GarmentIllustrationCanvas(
                                    category = state.category,
                                    subCategory = state.subCategory,
                                    primaryColorHex = state.primaryColorHex,
                                    modifier = Modifier.size(132.dp),
                                )
                            }
                        }

                        // Toggle Isolated Background vs Original Photo
                        if (state.segmentedPhoto != null && state.originalPhoto != null) {
                            NeoBrutalistTag(
                                text = if (state.useSegmentedPhoto) "خلفية معزولة" else "الصورة الأصلية",
                                tone = if (state.useSegmentedPhoto) {
                                    NeoBrutalistTagTone.AccentLime
                                } else {
                                    NeoBrutalistTagTone.Neutral
                                },
                                shadowOffset = 2.dp,
                                onClick = { onToggleUseSegmentedPhoto(!state.useSegmentedPhoto) },
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp),
                            )
                        }
                    }

                    // Camera & Gallery Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        NeoBrutalistButton(
                            text = "تصوير القطعة",
                            onClick = { garmentCameraLauncher.launch(null) },
                            style = NeoBrutalistButtonStyle.AccentLime,
                            leadingIcon = Icons.Rounded.CameraAlt,
                            enabled = !state.isProcessingPhoto,
                            modifier = Modifier.weight(1f),
                        )
                        NeoBrutalistButton(
                            text = "من المعرض",
                            onClick = {
                                garmentGalleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                            style = NeoBrutalistButtonStyle.Surface,
                            leadingIcon = Icons.Rounded.PhotoLibrary,
                            enabled = !state.isProcessingPhoto,
                            modifier = Modifier.weight(0.9f),
                        )
                    }

                    // Visual Product Image Matches (Top 3 clean studio matches when available)
                    if (state.productCandidates.isNotEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "صور منتجات مطابقة (اختر واحدة أو استخدم صورتك المعزولة)",
                                style = MaterialTheme.typography.labelMedium,
                                color = KhizanaPalette.CoolMist,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                state.productCandidates.forEach { candidate ->
                                    val selected = state.selectedProductCandidateUrl == candidate.imageUrl
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(KhizanaPalette.PureWhite)
                                            .border(
                                                width = if (selected) 3.dp else 2.dp,
                                                color = if (selected) KhizanaPalette.AcidLime else KhizanaPalette.CoolBlack,
                                                shape = RoundedCornerShape(12.dp),
                                            )
                                            .clickable {
                                                onSelectProductCandidate(if (selected) null else candidate.imageUrl)
                                            },
                                    ) {
                                        AsyncImage(
                                            model = candidate.thumbnailUrl,
                                            contentDescription = candidate.title,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(6.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Category Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "فئة القطعة",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    allowedCategories.forEach { cat ->
                        NeoBrutalistTag(
                            text = cat.labelFor(state.gender),
                            tone = if (cat == state.category) {
                                NeoBrutalistTagTone.AccentLime
                            } else {
                                NeoBrutalistTagTone.Neutral
                            },
                            shadowOffset = if (cat == state.category) 3.dp else 0.dp,
                            onClick = { onSelectCategory(cat) },
                        )
                    }
                }
            }

            // 3. Name, Brand, Size
            NeoBrutalistTextField(
                value = state.name,
                onValueChange = onNameChange,
                label = "اسم القطعة",
                placeholder = "مثال: قميص كتان سماوي",
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                NeoBrutalistTextField(
                    value = state.brand,
                    onValueChange = onBrandChange,
                    label = "العلامة التجارية",
                    placeholder = "Zara",
                    modifier = Modifier.weight(1f),
                )
                NeoBrutalistTextField(
                    value = state.sizeLabel,
                    onValueChange = onSizeChange,
                    label = "المقاس",
                    placeholder = "M",
                    modifier = Modifier.weight(0.75f),
                )
            }

            // 4. Color Swatches
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "اللون الأساسي",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GarmentPaletteOptions.forEach { (hex, family) ->
                        val selected = state.primaryColorHex.equals(hex, ignoreCase = true)
                        val fill = remember(hex) { Color(android.graphics.Color.parseColor(hex)) }
                        val checkTint = if (fill.luminance() > 0.55f) KhizanaPalette.CoolBlack else KhizanaPalette.PureWhite
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(fill)
                                .border(
                                    width = if (selected) 3.dp else 2.dp,
                                    color = if (selected) KhizanaPalette.AcidLime else colors.border,
                                    shape = RoundedCornerShape(10.dp),
                                )
                                .clickable { onSelectColor(hex, family) },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Icon(Icons.Rounded.Check, null, tint = checkTint, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // 5. Seasons & Occasions
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("المواسم المناسبة", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SeasonTag.entries.forEach { season ->
                        val active = season in state.selectedSeasons
                        NeoBrutalistTag(
                            text = season.labelAr,
                            tone = if (active) NeoBrutalistTagTone.ElectricBlue else NeoBrutalistTagTone.Neutral,
                            shadowOffset = if (active) 2.dp else 0.dp,
                            onClick = { onToggleSeason(season) },
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("المناسبات", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OccasionTag.entries.forEach { occ ->
                        val active = occ in state.selectedOccasions
                        NeoBrutalistTag(
                            text = occ.labelAr,
                            tone = if (active) NeoBrutalistTagTone.AccentLime else NeoBrutalistTagTone.Neutral,
                            shadowOffset = if (active) 2.dp else 0.dp,
                            onClick = { onToggleOccasion(occ) },
                        )
                    }
                }
            }

            // 6. Care Label Scanner & Laundry Rules Card
            NeoBrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = colors.surfaceMuted,
                shadowOffset = 0.dp,
                cornerRadius = 16.dp,
                contentPadding = PaddingValues(14.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalLaundryService,
                                contentDescription = null,
                                tint = KhizanaPalette.ElectricBlueStart,
                            )
                            Text(
                                text = "ملصق الغسيل والعناية",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                            )
                        }
                        if (state.isParsingCareLabel) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        NeoBrutalistButton(
                            text = "مسح الملصق بالكاميرا",
                            onClick = { careLabelCameraLauncher.launch(null) },
                            style = NeoBrutalistButtonStyle.PrimaryGradient,
                            leadingIcon = Icons.Rounded.DocumentScanner,
                            enabled = !state.isParsingCareLabel,
                            modifier = Modifier.weight(1f),
                            shadowOffset = 3.dp,
                        )
                        NeoBrutalistButton(
                            text = "صورة ملصق",
                            onClick = {
                                careLabelGalleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                            style = NeoBrutalistButtonStyle.Surface,
                            enabled = !state.isParsingCareLabel,
                            modifier = Modifier.weight(0.65f),
                            shadowOffset = 3.dp,
                        )
                    }

                    NeoBrutalistTextField(
                        value = state.careProfile.fabricComposition,
                        onValueChange = { fabric -> onUpdateCareProfile { it.copy(fabricComposition = fabric) } },
                        label = "نوع القماش",
                        placeholder = "قطن 100%",
                    )

                    // Wash Temperature & Care Toggles
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(30, 40, 60).forEach { temp ->
                            val selected = !state.careProfile.dryCleanOnly && state.careProfile.washTempCelsius == temp
                            NeoBrutalistTag(
                                text = "${temp}°C",
                                tone = if (selected) NeoBrutalistTagTone.AccentLime else NeoBrutalistTagTone.Neutral,
                                shadowOffset = if (selected) 2.dp else 0.dp,
                                onClick = {
                                    onUpdateCareProfile { it.copy(dryCleanOnly = false, washTempCelsius = temp) }
                                },
                            )
                        }
                        NeoBrutalistTag(
                            text = "تنظيف جاف",
                            tone = if (state.careProfile.dryCleanOnly) {
                                NeoBrutalistTagTone.AccentLime
                            } else {
                                NeoBrutalistTagTone.Neutral
                            },
                            shadowOffset = if (state.careProfile.dryCleanOnly) 2.dp else 0.dp,
                            onClick = {
                                onUpdateCareProfile {
                                    val next = !it.dryCleanOnly
                                    it.copy(dryCleanOnly = next, washTempCelsius = if (next) 0 else 30)
                                }
                            },
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        NeoBrutalistTag(
                            text = if (state.careProfile.allowBleach) "يسمح بالمبيض" else "بدون مبيض",
                            tone = if (state.careProfile.allowBleach) {
                                NeoBrutalistTagTone.ElectricBlue
                            } else {
                                NeoBrutalistTagTone.Neutral
                            },
                            onClick = { onUpdateCareProfile { it.copy(allowBleach = !it.allowBleach) } },
                        )
                        NeoBrutalistTag(
                            text = if (state.careProfile.tumbleDry) "نشافة مسموحة" else "تجفيف هوائي",
                            tone = if (state.careProfile.tumbleDry) {
                                NeoBrutalistTagTone.ElectricBlue
                            } else {
                                NeoBrutalistTagTone.Neutral
                            },
                            onClick = { onUpdateCareProfile { it.copy(tumbleDry = !it.tumbleDry) } },
                        )
                        NeoBrutalistTag(
                            text = "الغسيل بعد ${state.careProfile.maxWearsBeforeWash} لبسات",
                            tone = NeoBrutalistTagTone.Clean,
                            onClick = {
                                onUpdateCareProfile {
                                    val next = if (it.maxWearsBeforeWash >= 8) 1 else it.maxWearsBeforeWash + 1
                                    it.copy(maxWearsBeforeWash = next)
                                }
                            },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        // Bottom Save Action Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.canvas)
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            NeoBrutalistButton(
                text = if (state.isSaving) "جاري الحفظ في خزانتك..." else "حفظ القطعة في خزانتي",
                onClick = onSave,
                style = NeoBrutalistButtonStyle.AccentLime,
                leadingIcon = Icons.Rounded.AutoAwesome,
                enabled = !state.isSaving && !state.isProcessingPhoto,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
