package com.khizana.app.presentation.avatar_editor

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khizana.app.core.designsystem.KhizanaPalette
import com.khizana.app.core.designsystem.KhizanaShapeTokens
import com.khizana.app.core.designsystem.KhizanaTheme
import com.khizana.app.core.designsystem.components.NeoBrutalistButton
import com.khizana.app.core.designsystem.components.NeoBrutalistButtonStyle
import com.khizana.app.core.designsystem.components.NeoBrutalistCard
import com.khizana.app.core.designsystem.components.NeoBrutalistIconButton
import com.khizana.app.core.designsystem.components.NeoBrutalistTag
import com.khizana.app.core.designsystem.components.NeoBrutalistTagTone
import com.khizana.app.core.designsystem.neoBrutalistShadow
import com.khizana.app.domain.model.AvatarMorphWeights
import com.khizana.app.domain.model.BodyBuild
import com.khizana.app.presentation.avatar3d.Avatar3DStage
import com.khizana.app.presentation.avatar3d.Avatar3DState
import com.khizana.app.presentation.avatar3d.AvatarCameraMode
import kotlinx.coroutines.launch

@Composable
fun AvatarEditorRoute(
    onNavigateBack: () -> Unit,
    viewModel: AvatarEditorViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.savedSuccessfully) {
        if (uiState.savedSuccessfully) {
            onNavigateBack()
        }
    }

    AvatarEditorScreen(
        state = uiState,
        onClose = onNavigateBack,
        onSave = viewModel::onSave,
        onUndo = viewModel::onUndo,
        onRedo = viewModel::onRedo,
        onSelectSkinTone = viewModel::onSelectSkinTone,
        onSelectHairStyle = viewModel::onSelectHairStyle,
        onSelectHairColor = viewModel::onSelectHairColor,
        onSelectFacialHair = viewModel::onSelectFacialHair,
        onSelectFacialHairColor = viewModel::onSelectFacialHairColor,
        onSelectFaceSubTab = viewModel::onSelectFaceSubTab,
        onSelectFaceShape = viewModel::onSelectFaceShape,
        onSelectJawShape = viewModel::onSelectJawShape,
        onSelectChinShape = viewModel::onSelectChinShape,
        onSelectEyeShape = viewModel::onSelectEyeShape,
        onSelectEyeColor = viewModel::onSelectEyeColor,
        onSelectEyebrowShape = viewModel::onSelectEyebrowShape,
        onSelectEyebrowColor = viewModel::onSelectEyebrowColor,
        onToggleSyncEyebrowColor = viewModel::onToggleSyncEyebrowColor,
        onSelectNoseShape = viewModel::onSelectNoseShape,
        onSelectMouthShape = viewModel::onSelectMouthShape,
        onSelectLipColor = viewModel::onSelectLipColor,
        onSelectEarShape = viewModel::onSelectEarShape,
        onSelectGlasses = viewModel::onSelectGlasses,
        onSelectBodyBuild = viewModel::onSelectBodyBuild,
        onMorphSliderChange = viewModel::onMorphSliderChange,
        onMorphSliderFinished = viewModel::onMorphSliderFinished,
        onSelfieCaptured = viewModel::onSelfieCaptured,
        onDismissFeedback = viewModel::onDismissFeedback,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AvatarEditorScreen(
    state: AvatarEditorUiState,
    onClose: () -> Unit,
    onSave: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSelectSkinTone: (String) -> Unit,
    onSelectHairStyle: (String) -> Unit,
    onSelectHairColor: (String) -> Unit,
    onSelectFacialHair: (String) -> Unit,
    onSelectFacialHairColor: (String) -> Unit,
    onSelectFaceSubTab: (FaceSculptSubTab) -> Unit,
    onSelectFaceShape: (String) -> Unit,
    onSelectJawShape: (String) -> Unit,
    onSelectChinShape: (String) -> Unit,
    onSelectEyeShape: (String) -> Unit,
    onSelectEyeColor: (String) -> Unit,
    onSelectEyebrowShape: (String) -> Unit,
    onSelectEyebrowColor: (String) -> Unit,
    onToggleSyncEyebrowColor: (Boolean) -> Unit,
    onSelectNoseShape: (String) -> Unit,
    onSelectMouthShape: (String) -> Unit,
    onSelectLipColor: (String) -> Unit,
    onSelectEarShape: (String) -> Unit,
    onSelectGlasses: (String) -> Unit,
    onSelectBodyBuild: (BodyBuild) -> Unit,
    onMorphSliderChange: ((AvatarMorphWeights) -> AvatarMorphWeights) -> Unit,
    onMorphSliderFinished: () -> Unit,
    onSelfieCaptured: (Bitmap) -> Unit,
    onDismissFeedback: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KhizanaTheme.colors
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val categories = state.visibleCategories
    // Default start on Skin Tone (index 1) or Hairstyles so user sees instant options immediately
    val initialPage = remember(categories) {
        categories.indexOf(AvatarEditorCategory.SKIN_TONE).coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { categories.size },
    )
    val tabListState = rememberLazyListState()

    val activeCategory = categories.getOrElse(pagerState.currentPage) { AvatarEditorCategory.SKIN_TONE }

    // Manual camera override resets whenever user switches to a new category
    var manualCameraOverride by remember(activeCategory) { mutableStateOf<AvatarCameraMode?>(null) }
    val activeCameraMode = manualCameraOverride ?: activeCategory.cameraMode

    // Keep horizontal icon tab strip centered around active pager page
    LaunchedEffect(pagerState.currentPage) {
        tabListState.animateScrollToItem(
            index = (pagerState.currentPage - 2).coerceAtLeast(0),
        )
    }

    // Unsaved changes guard dialog
    var showDiscardDialog by remember { mutableStateOf(false) }
    val requestExit: () -> Unit = {
        if (state.hasUnsavedChanges) {
            showDiscardDialog = true
        } else {
            onClose()
        }
    }
    BackHandler(onBack = requestExit)

    // Draggable split ratio: top stage default 48% (sheet 52%), smooth spring snap between 38% and 52%
    var rawStageFraction by remember { mutableFloatStateOf(0.48f) }
    val animatedStageFraction by animateFloatAsState(
        targetValue = rawStageFraction,
        animationSpec = KhizanaTheme.motionScheme.defaultSpatialSpec(),
        label = "editor_stage_fraction",
    )

    // Camera & Gallery Launchers for Selfie-to-Avatar tab
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitmap ->
        if (bitmap != null) {
            onSelfieCaptured(bitmap)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            val loadedBitmap = runCatching {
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
            if (loadedBitmap != null) {
                onSelfieCaptured(loadedBitmap)
            }
        }
    }

    val avatar3DState = remember(state.gender, state.heightCm, state.weightKg, state.currentConfig) {
        Avatar3DState(
            gender = state.gender,
            heightCm = state.heightCm,
            weightKg = state.weightKg,
            avatarConfig = state.currentConfig,
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(KhizanaPalette.MidnightSlate),
    ) {
        val totalHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        Column(modifier = Modifier.fillMaxSize()) {
            // =========================================================================
            // TOP 48%: Interactive 3D Filament Avatar Stage with Floating Studio Actions
            // =========================================================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(animatedStageFraction),
            ) {
                Avatar3DStage(
                    state = avatar3DState,
                    cameraMode = activeCameraMode,
                    onCameraModeChange = { manualCameraOverride = it },
                    showCameraControls = false,
                    showAngleQuickBar = false,
                    interactive = true,
                    targetYawDegrees = activeCategory.suggestedYawDegrees,
                    yawTriggerKey = activeCategory,
                    showDecorativeStars = activeCameraMode == AvatarCameraMode.FULL_BODY,
                    modifier = Modifier.fillMaxSize(),
                    topStartOverlay = {
                        // Top-Start: Close Button (X)
                        NeoBrutalistIconButton(
                            icon = Icons.Rounded.Close,
                            contentDescription = "إغلاق",
                            onClick = requestExit,
                            backgroundColor = KhizanaPalette.CoolBlack.copy(alpha = 0.78f),
                            iconTint = KhizanaPalette.CoolWhite,
                            borderColor = KhizanaPalette.CoolWhite,
                            shadowColor = KhizanaPalette.CoolBlack,
                            size = 44.dp,
                            shadowOffset = 3.dp,
                            modifier = Modifier.statusBarsPadding(),
                        )
                    },
                    topEndOverlay = {
                        // Top-End: Prominent Acid Lime Save Pill
                        NeoBrutalistButton(
                            text = if (state.isSaving) "جاري الحفظ..." else "حفظ",
                            onClick = onSave,
                            style = NeoBrutalistButtonStyle.AccentLime,
                            enabled = !state.isSaving,
                            isPill = true,
                            shadowOffset = 4.dp,
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 10.dp),
                            modifier = Modifier.statusBarsPadding(),
                        )
                    },
                    bottomStartOverlay = {
                        // Bottom-Start: Paired Undo / Redo Circular Neo-Brutalist Buttons
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NeoBrutalistIconButton(
                                icon = Icons.AutoMirrored.Rounded.Undo,
                                contentDescription = "تراجع",
                                onClick = onUndo,
                                enabled = state.canUndo,
                                backgroundColor = KhizanaPalette.CoolBlack.copy(alpha = 0.78f),
                                iconTint = KhizanaPalette.CoolWhite,
                                borderColor = KhizanaPalette.CoolWhite,
                                shadowColor = KhizanaPalette.CoolBlack,
                                size = 40.dp,
                                shadowOffset = 3.dp,
                            )
                            NeoBrutalistIconButton(
                                icon = Icons.AutoMirrored.Rounded.Redo,
                                contentDescription = "إعادة",
                                onClick = onRedo,
                                enabled = state.canRedo,
                                backgroundColor = KhizanaPalette.CoolBlack.copy(alpha = 0.78f),
                                iconTint = KhizanaPalette.CoolWhite,
                                borderColor = KhizanaPalette.CoolWhite,
                                shadowColor = KhizanaPalette.CoolBlack,
                                size = 40.dp,
                                shadowOffset = 3.dp,
                            )
                        }
                    },
                    bottomEndOverlay = {
                        // Bottom-End: Manual Full-Body <-> Head Close-Up Camera Toggle
                        val isCloseUp = activeCameraMode == AvatarCameraMode.HEAD_CLOSE_UP
                        NeoBrutalistIconButton(
                            icon = if (isCloseUp) Icons.Rounded.AccessibilityNew else Icons.Rounded.Face,
                            contentDescription = if (isCloseUp) "عرض الجسم الكامل" else "تقريب الوجه",
                            onClick = {
                                manualCameraOverride = if (isCloseUp) {
                                    AvatarCameraMode.FULL_BODY
                                } else {
                                    AvatarCameraMode.HEAD_CLOSE_UP
                                }
                            },
                            backgroundColor = if (isCloseUp) KhizanaPalette.AcidLime else KhizanaPalette.CoolWhite,
                            iconTint = KhizanaPalette.CoolBlack,
                            borderColor = KhizanaPalette.CoolBlack,
                            shadowColor = KhizanaPalette.CoolBlack,
                            size = 40.dp,
                            shadowOffset = 3.dp,
                        )
                    },
                )

                // Feedback Toast Banner floating neatly above bottom sheet
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.feedbackBannerAr != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 66.dp, vertical = 10.dp),
                ) {
                    NeoBrutalistCard(
                        backgroundColor = KhizanaPalette.ElectricBlueStart,
                        borderColor = KhizanaPalette.CoolBlack,
                        shadowOffset = 3.dp,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        onClick = onDismissFeedback,
                    ) {
                        Text(
                            text = state.feedbackBannerAr.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = KhizanaPalette.PureWhite,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                        )
                    }
                }
            }

            // =========================================================================
            // BOTTOM 52%: Draggable Interactive Sheet with Horizontal Icon Tabs + Grids
            // =========================================================================
            val sheetShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f - animatedStageFraction)
                    .clip(sheetShape)
                    .background(colors.surfaceCard)
                    .border(BorderStroke(KhizanaShapeTokens.HeavyBorderWidth, colors.border), sheetShape)
                    .navigationBarsPadding(),
            ) {
                // Draggable Top Handle Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(totalHeightPx) {
                            detectVerticalDragGestures(
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    val deltaFraction = dragAmount / totalHeightPx
                                    rawStageFraction = (rawStageFraction + deltaFraction).coerceIn(0.34f, 0.54f)
                                },
                                onDragEnd = {
                                    rawStageFraction = if (rawStageFraction < 0.42f) 0.36f else 0.48f
                                },
                            )
                        }
                        .padding(top = 10.dp, bottom = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(46.dp)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(colors.textSecondary.copy(alpha = 0.45f)),
                    )
                }

                // Horizontal Icon Category Strip (synchronized bidirectionally with HorizontalPager)
                LazyRow(
                    state = tabListState,
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    itemsIndexed(
                        items = categories,
                        key = { _, item -> item.name },
                    ) { index, category ->
                        val isSelected = pagerState.currentPage == index
                        val indicatorColor = if (colors.isDark) {
                            KhizanaPalette.AcidLime
                        } else {
                            KhizanaPalette.ElectricBlueStart
                        }
                        val iconTint = if (isSelected) {
                            if (colors.isDark) KhizanaPalette.AcidLime else KhizanaPalette.CoolBlack
                        } else {
                            colors.textSecondary.copy(alpha = 0.72f)
                        }

                        Column(
                            modifier = Modifier
                                .width(52.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    scope.launch { pagerState.animateScrollToPage(index) }
                                }
                                .padding(top = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            CategoryTabIcon(
                                category = category,
                                tint = iconTint,
                                modifier = Modifier.size(25.dp),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.76f)
                                    .height(3.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) indicatorColor else Color.Transparent),
                            )
                        }
                    }
                }

                HorizontalDivider(
                    thickness = 2.dp,
                    color = colors.border.copy(alpha = 0.16f),
                )

                // Active Category Arabic Header Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = activeCategory.titleAr,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                    )
                    if (activeCategory == AvatarEditorCategory.BODY_BUILD) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            NeoBrutalistTag(
                                text = "${state.heightCm.toInt()} cm • ${state.weightKg.toInt()} kg",
                                tone = NeoBrutalistTagTone.AccentLime,
                                shadowOffset = 2.dp,
                            )
                        }
                    }
                }

                // Category Pages (HorizontalPager)
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                ) { pageIndex ->
                    val category = categories[pageIndex]
                    when (category) {
                        AvatarEditorCategory.SELFIE -> SelfieGenerationPage(
                            isAnalyzing = state.isAnalyzingSelfie,
                            previewBitmap = state.selfiePreviewBitmap,
                            onLaunchCamera = { cameraLauncher.launch(null) },
                            onLaunchGallery = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                        )

                        AvatarEditorCategory.SKIN_TONE -> ColorSwatchGridPage(
                            swatches = AvatarEditorCatalog.skinTones,
                            selectedHex = state.currentConfig.skinToneHex,
                            onSelect = onSelectSkinTone,
                        )

                        AvatarEditorCategory.HAIRSTYLE -> NeutralHeadGridPage(
                            options = AvatarEditorCatalog.hairstylesForGender(state.gender),
                            selectedId = state.currentConfig.hairStyleId,
                            accentHex = state.currentConfig.hairColorHex,
                            mode = NeutralHeadPreviewMode.HAIR,
                            onSelect = onSelectHairStyle,
                        )

                        AvatarEditorCategory.HAIR_COLOR -> ColorSwatchGridPage(
                            swatches = AvatarEditorCatalog.hairColors,
                            selectedHex = state.currentConfig.hairColorHex,
                            onSelect = onSelectHairColor,
                        )

                        AvatarEditorCategory.FACIAL_HAIR -> NeutralHeadGridPage(
                            options = AvatarEditorCatalog.facialHairOptions,
                            selectedId = state.currentConfig.facialHairId,
                            accentHex = state.currentConfig.facialHairColorHex,
                            mode = NeutralHeadPreviewMode.FACIAL_HAIR,
                            onSelect = onSelectFacialHair,
                            colorStripTitle = "لون اللحية والشارب",
                            colorStripSwatches = AvatarEditorCatalog.hairColors.take(12),
                            selectedStripHex = state.currentConfig.facialHairColorHex,
                            onSelectStripColor = onSelectFacialHairColor,
                        )

                        AvatarEditorCategory.FACE_JAW_CHIN -> FaceJawChinSculptPage(
                            selectedSubTab = state.selectedFaceSubTab,
                            onSelectSubTab = onSelectFaceSubTab,
                            selectedFaceId = state.currentConfig.faceShapeId,
                            selectedJawId = state.currentConfig.jawShapeId,
                            selectedChinId = state.currentConfig.chinShapeId,
                            morphWeights = state.currentConfig.morphWeights,
                            onSelectFace = onSelectFaceShape,
                            onSelectJaw = onSelectJawShape,
                            onSelectChin = onSelectChinShape,
                            onMorphSliderChange = onMorphSliderChange,
                            onMorphSliderFinished = onMorphSliderFinished,
                        )

                        AvatarEditorCategory.EYES -> AnatomicalFeatureGridPage(
                            category = AvatarEditorCategory.EYES,
                            options = AvatarEditorCatalog.eyeShapes,
                            selectedId = state.currentConfig.eyeShapeId,
                            irisHex = state.currentConfig.eyeColorHex,
                            onSelect = onSelectEyeShape,
                            colorStripTitle = "لون القزحية",
                            colorStripSwatches = AvatarEditorCatalog.eyeColors,
                            selectedStripHex = state.currentConfig.eyeColorHex,
                            onSelectStripColor = onSelectEyeColor,
                            sliders = listOf(
                                MorphSliderSpec(
                                    labelAr = "حجم العين",
                                    value = state.currentConfig.morphWeights.eyeSize,
                                    onChange = { v -> onMorphSliderChange { it.copy(eyeSize = v) } },
                                ),
                                MorphSliderSpec(
                                    labelAr = "المسافة بين العينين",
                                    value = state.currentConfig.morphWeights.eyeSpacing,
                                    onChange = { v -> onMorphSliderChange { it.copy(eyeSpacing = v) } },
                                ),
                            ),
                            onSliderFinished = onMorphSliderFinished,
                        )

                        AvatarEditorCategory.EYEBROWS -> AnatomicalFeatureGridPage(
                            category = AvatarEditorCategory.EYEBROWS,
                            options = AvatarEditorCatalog.eyebrowShapes,
                            selectedId = state.currentConfig.eyebrowShapeId,
                            browHex = state.currentConfig.eyebrowColorHex,
                            onSelect = onSelectEyebrowShape,
                            colorStripTitle = "لون الحواجب",
                            colorStripSwatches = AvatarEditorCatalog.hairColors.take(12),
                            selectedStripHex = state.currentConfig.eyebrowColorHex,
                            onSelectStripColor = onSelectEyebrowColor,
                            extraTopContent = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "مطابقة لون الشعر تلقائياً",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary,
                                    )
                                    NeoBrutalistTag(
                                        text = if (state.syncEyebrowWithHairColor) "متطابق" else "مخصص",
                                        tone = if (state.syncEyebrowWithHairColor) {
                                            NeoBrutalistTagTone.AccentLime
                                        } else {
                                            NeoBrutalistTagTone.Neutral
                                        },
                                        shadowOffset = 2.dp,
                                        onClick = { onToggleSyncEyebrowColor(!state.syncEyebrowWithHairColor) },
                                    )
                                }
                            },
                            sliders = listOf(
                                MorphSliderSpec(
                                    labelAr = "ارتفاع الحاجب",
                                    value = state.currentConfig.morphWeights.eyebrowHeight,
                                    onChange = { v -> onMorphSliderChange { it.copy(eyebrowHeight = v) } },
                                ),
                                MorphSliderSpec(
                                    labelAr = "سماكة الحاجب",
                                    value = state.currentConfig.morphWeights.eyebrowThickness,
                                    onChange = { v -> onMorphSliderChange { it.copy(eyebrowThickness = v) } },
                                ),
                            ),
                            onSliderFinished = onMorphSliderFinished,
                        )

                        AvatarEditorCategory.NOSE -> AnatomicalFeatureGridPage(
                            category = AvatarEditorCategory.NOSE,
                            options = AvatarEditorCatalog.noseShapes,
                            selectedId = state.currentConfig.noseShapeId,
                            onSelect = onSelectNoseShape,
                            sliders = listOf(
                                MorphSliderSpec(
                                    labelAr = "حجم الأنف",
                                    value = state.currentConfig.morphWeights.noseSize,
                                    onChange = { v -> onMorphSliderChange { it.copy(noseSize = v) } },
                                ),
                                MorphSliderSpec(
                                    labelAr = "طول الأنف",
                                    value = state.currentConfig.morphWeights.noseLength,
                                    onChange = { v -> onMorphSliderChange { it.copy(noseLength = v) } },
                                ),
                            ),
                            onSliderFinished = onMorphSliderFinished,
                        )

                        AvatarEditorCategory.MOUTH_LIPS -> AnatomicalFeatureGridPage(
                            category = AvatarEditorCategory.MOUTH_LIPS,
                            options = AvatarEditorCatalog.mouthShapes,
                            selectedId = state.currentConfig.mouthShapeId,
                            lipHex = state.currentConfig.lipColorHex,
                            onSelect = onSelectMouthShape,
                            colorStripTitle = "درجة لون الشفاه",
                            colorStripSwatches = AvatarEditorCatalog.lipColors,
                            selectedStripHex = state.currentConfig.lipColorHex,
                            onSelectStripColor = onSelectLipColor,
                            sliders = listOf(
                                MorphSliderSpec(
                                    labelAr = "عرض الفم",
                                    value = state.currentConfig.morphWeights.mouthWidth,
                                    onChange = { v -> onMorphSliderChange { it.copy(mouthWidth = v) } },
                                ),
                                MorphSliderSpec(
                                    labelAr = "امتلاء الشفاه",
                                    value = state.currentConfig.morphWeights.lipFullness,
                                    onChange = { v -> onMorphSliderChange { it.copy(lipFullness = v) } },
                                ),
                            ),
                            onSliderFinished = onMorphSliderFinished,
                        )

                        AvatarEditorCategory.EARS -> AnatomicalFeatureGridPage(
                            category = AvatarEditorCategory.EARS,
                            options = AvatarEditorCatalog.earShapes,
                            selectedId = state.currentConfig.earShapeId,
                            onSelect = onSelectEarShape,
                            sliders = listOf(
                                MorphSliderSpec(
                                    labelAr = "حجم الأذن",
                                    value = state.currentConfig.morphWeights.earSize,
                                    onChange = { v -> onMorphSliderChange { it.copy(earSize = v) } },
                                ),
                            ),
                            onSliderFinished = onMorphSliderFinished,
                        )

                        AvatarEditorCategory.GLASSES -> NeutralHeadGridPage(
                            options = AvatarEditorCatalog.glassesOptions,
                            selectedId = state.currentConfig.glassesId,
                            accentHex = state.currentConfig.hairColorHex,
                            mode = NeutralHeadPreviewMode.GLASSES,
                            onSelect = onSelectGlasses,
                        )

                        AvatarEditorCategory.BODY_BUILD -> AnatomicalFeatureGridPage(
                            category = AvatarEditorCategory.BODY_BUILD,
                            options = BodyBuild.entries.map { AvatarFeatureOption(it.name, it.labelAr) },
                            selectedId = state.currentConfig.bodyBuild.name,
                            onSelect = { id -> onSelectBodyBuild(BodyBuild.valueOf(id)) },
                        )
                    }
                }
            }
        }
    }

    // Unsaved Changes Neo-Brutalist Confirmation Dialog
    if (showDiscardDialog) {
        Dialog(onDismissRequest = { showDiscardDialog = false }) {
            NeoBrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = colors.surfaceCard,
                borderColor = colors.border,
                shadowColor = colors.shadow,
                cornerRadius = 16.dp,
                shadowOffset = 4.dp,
                contentPadding = PaddingValues(20.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "لديك تعديلات غير محفوظة",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "هل تريد الخروج وتجاهل التغييرات التي أجريتها على شخصيتك؟",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        NeoBrutalistButton(
                            text = "متابعة التعديل",
                            onClick = { showDiscardDialog = false },
                            style = NeoBrutalistButtonStyle.PrimaryGradient,
                            modifier = Modifier.weight(1f),
                            shadowOffset = 3.dp,
                        )
                        NeoBrutalistButton(
                            text = "تجاهل",
                            onClick = {
                                showDiscardDialog = false
                                onClose()
                            },
                            style = NeoBrutalistButtonStyle.Surface,
                            modifier = Modifier.weight(0.75f),
                            shadowOffset = 3.dp,
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// TAB 1: Selfie-to-Avatar Page
// =========================================================================
@Composable
private fun SelfieGenerationPage(
    isAnalyzing: Boolean,
    previewBitmap: Bitmap?,
    onLaunchCamera: () -> Unit,
    onLaunchGallery: () -> Unit,
) {
    val colors = KhizanaTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        NeoBrutalistCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = colors.surfaceMuted,
            shadowOffset = 0.dp,
            contentPadding = PaddingValues(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(KhizanaPalette.ElectricBlueStart)
                        .border(2.dp, KhizanaPalette.CoolBlack, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (previewBitmap != null) {
                        Image(
                            bitmap = previewBitmap.asImageBitmap(),
                            contentDescription = "صورة السيلفي",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = KhizanaPalette.AcidLime,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "استخراج الملامح من صورتك",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "التقط سيلفي واضحة بإضاءة جيدة أو اختر صورة من المعرض لتحديد درجة البشرة والشعر والملامح تلقائياً.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }
            }
        }

        if (isAnalyzing) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(
                    color = KhizanaPalette.ElectricBlueStart,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(26.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "جاري تحليل ملامح الوجه...",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                NeoBrutalistButton(
                    text = "التقاط سيلفي",
                    onClick = onLaunchCamera,
                    style = NeoBrutalistButtonStyle.PrimaryGradient,
                    leadingIcon = Icons.Rounded.CameraAlt,
                    modifier = Modifier.weight(1f),
                )
                NeoBrutalistButton(
                    text = "من المعرض",
                    onClick = onLaunchGallery,
                    style = NeoBrutalistButtonStyle.Surface,
                    leadingIcon = Icons.Rounded.PhotoLibrary,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

// =========================================================================
// 5-COLUMN COLOR GRID (Skin Tones / Hair Colors) — Matching Screenshot #2
// =========================================================================
@Composable
private fun ColorSwatchGridPage(
    swatches: List<AvatarColorSwatch>,
    selectedHex: String,
    onSelect: (String) -> Unit,
) {
    val colors = KhizanaTheme.colors
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(10.dp)

    LazyVerticalGrid(
        columns = GridCells.Fixed(5),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(items = swatches, key = { it.hex }) { swatch ->
            val isSelected = swatch.hex.equals(selectedHex, ignoreCase = true)
            val fill = remember(swatch.hex) { parseSafeColor(swatch.hex, Color.Gray) }
            val checkTint = if (fill.luminance() > 0.55f) KhizanaPalette.CoolBlack else KhizanaPalette.PureWhite

            Box(
                modifier = Modifier
                    .aspectRatio(1f)
                    .then(
                        if (isSelected) {
                            Modifier.neoBrutalistShadow(
                                color = KhizanaPalette.ElectricBlueStart,
                                offsetX = 3.dp,
                                offsetY = 3.dp,
                                cornerRadius = 10.dp,
                            )
                        } else {
                            Modifier
                        },
                    )
                    .clip(shape)
                    .background(fill)
                    .border(
                        width = if (isSelected) 3.dp else 2.dp,
                        color = if (isSelected) KhizanaPalette.AcidLime else colors.border,
                        shape = shape,
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(swatch.hex)
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = swatch.labelAr,
                        tint = checkTint,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

// =========================================================================
// 4-COLUMN NEUTRAL SCULPTED HEAD GRID (Hair / Facial Hair / Glasses) — Screenshot #3
// =========================================================================
private enum class NeutralHeadPreviewMode { HAIR, FACIAL_HAIR, GLASSES }

@Composable
private fun NeutralHeadGridPage(
    options: List<AvatarFeatureOption>,
    selectedId: String,
    accentHex: String,
    mode: NeutralHeadPreviewMode,
    onSelect: (String) -> Unit,
    colorStripTitle: String? = null,
    colorStripSwatches: List<AvatarColorSwatch> = emptyList(),
    selectedStripHex: String = "",
    onSelectStripColor: ((String) -> Unit)? = null,
) {
    val colors = KhizanaTheme.colors
    val haptic = LocalHapticFeedback.current
    val tileShape = RoundedCornerShape(12.dp)
    val tileSurface = if (colors.isDark) KhizanaPalette.MidnightSlate else KhizanaPalette.CoolMist

    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 2.dp, bottom = 22.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        if (colorStripTitle != null && colorStripSwatches.isNotEmpty() && onSelectStripColor != null) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                CompactColorStrip(
                    title = colorStripTitle,
                    swatches = colorStripSwatches,
                    selectedHex = selectedStripHex,
                    onSelect = onSelectStripColor,
                )
            }
        }

        items(items = options, key = { it.id }) { option ->
            val isSelected = option.id == selectedId
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.92f)
                        .then(
                            if (isSelected) {
                                Modifier.neoBrutalistShadow(
                                    color = KhizanaPalette.ElectricBlueStart,
                                    offsetX = 3.dp,
                                    offsetY = 3.dp,
                                    cornerRadius = 12.dp,
                                )
                            } else {
                                Modifier
                            },
                        )
                        .clip(tileShape)
                        .background(tileSurface)
                        .border(
                            width = if (isSelected) 3.dp else 2.dp,
                            color = if (isSelected) KhizanaPalette.AcidLime else colors.border,
                            shape = tileShape,
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(option.id)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    NeutralHeadPreviewCanvas(
                        hairStyleId = if (mode == NeutralHeadPreviewMode.HAIR) option.id else null,
                        facialHairId = if (mode == NeutralHeadPreviewMode.FACIAL_HAIR) option.id else null,
                        glassesId = if (mode == NeutralHeadPreviewMode.GLASSES) option.id else null,
                        accentHex = accentHex,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp),
                    )
                }
                Text(
                    text = option.labelAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) colors.textPrimary else colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

// =========================================================================
// 3-COLUMN ANATOMICAL SCULPTED FEATURE GRID + OPTIONAL SLIDERS — Screenshot #1
// =========================================================================
private data class MorphSliderSpec(
    val labelAr: String,
    val value: Float,
    val onChange: (Float) -> Unit,
)

@Composable
private fun FaceJawChinSculptPage(
    selectedSubTab: FaceSculptSubTab,
    onSelectSubTab: (FaceSculptSubTab) -> Unit,
    selectedFaceId: String,
    selectedJawId: String,
    selectedChinId: String,
    morphWeights: AvatarMorphWeights,
    onSelectFace: (String) -> Unit,
    onSelectJaw: (String) -> Unit,
    onSelectChin: (String) -> Unit,
    onMorphSliderChange: ((AvatarMorphWeights) -> AvatarMorphWeights) -> Unit,
    onMorphSliderFinished: () -> Unit,
) {
    val (options, selectedId, onSelect) = when (selectedSubTab) {
        FaceSculptSubTab.FACE -> Triple(AvatarEditorCatalog.faceShapes, selectedFaceId, onSelectFace)
        FaceSculptSubTab.JAW -> Triple(AvatarEditorCatalog.jawShapes, selectedJawId, onSelectJaw)
        FaceSculptSubTab.CHIN -> Triple(AvatarEditorCatalog.chinShapes, selectedChinId, onSelectChin)
    }

    AnatomicalFeatureGridPage(
        category = AvatarEditorCategory.FACE_JAW_CHIN,
        options = options,
        selectedId = selectedId,
        faceSubTab = selectedSubTab,
        onSelect = onSelect,
        extraTopContent = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FaceSculptSubTab.entries.forEach { tab ->
                    val isSelected = tab == selectedSubTab
                    NeoBrutalistTag(
                        text = tab.labelAr,
                        tone = if (isSelected) NeoBrutalistTagTone.AccentLime else NeoBrutalistTagTone.Neutral,
                        shadowOffset = if (isSelected) 3.dp else 0.dp,
                        onClick = { onSelectSubTab(tab) },
                    )
                }
            }
        },
        sliders = listOf(
            MorphSliderSpec(
                labelAr = "عرض الوجه",
                value = morphWeights.faceWidth,
                onChange = { v -> onMorphSliderChange { it.copy(faceWidth = v) } },
            ),
            MorphSliderSpec(
                labelAr = "حدّة خط الفك",
                value = morphWeights.jawSharpness,
                onChange = { v -> onMorphSliderChange { it.copy(jawSharpness = v) } },
            ),
            MorphSliderSpec(
                labelAr = "طول الذقن",
                value = morphWeights.chinLength,
                onChange = { v -> onMorphSliderChange { it.copy(chinLength = v) } },
            ),
        ),
        onSliderFinished = onMorphSliderFinished,
    )
}

@Composable
private fun AnatomicalFeatureGridPage(
    category: AvatarEditorCategory,
    options: List<AvatarFeatureOption>,
    selectedId: String,
    onSelect: (String) -> Unit,
    faceSubTab: FaceSculptSubTab = FaceSculptSubTab.FACE,
    irisHex: String = "#4B3621",
    browHex: String = "#1C1C1C",
    lipHex: String = "#C98276",
    extraTopContent: (@Composable () -> Unit)? = null,
    colorStripTitle: String? = null,
    colorStripSwatches: List<AvatarColorSwatch> = emptyList(),
    selectedStripHex: String = "",
    onSelectStripColor: ((String) -> Unit)? = null,
    sliders: List<MorphSliderSpec> = emptyList(),
    onSliderFinished: () -> Unit = {},
) {
    val colors = KhizanaTheme.colors
    val haptic = LocalHapticFeedback.current
    val cardShape = RoundedCornerShape(12.dp)

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 2.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        if (extraTopContent != null) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(modifier = Modifier.padding(bottom = 2.dp)) {
                    extraTopContent()
                }
            }
        }

        if (colorStripTitle != null && colorStripSwatches.isNotEmpty() && onSelectStripColor != null) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                CompactColorStrip(
                    title = colorStripTitle,
                    swatches = colorStripSwatches,
                    selectedHex = selectedStripHex,
                    onSelect = onSelectStripColor,
                )
            }
        }

        items(items = options, key = { it.id }) { option ->
            val isSelected = option.id == selectedId
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.38f)
                        .then(
                            if (isSelected) {
                                Modifier.neoBrutalistShadow(
                                    color = KhizanaPalette.ElectricBlueStart,
                                    offsetX = 3.dp,
                                    offsetY = 3.dp,
                                    cornerRadius = 12.dp,
                                )
                            } else {
                                Modifier
                            },
                        )
                        .clip(cardShape)
                        .border(
                            width = if (isSelected) 3.dp else 2.dp,
                            color = if (isSelected) KhizanaPalette.AcidLime else colors.border,
                            shape = cardShape,
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(option.id)
                        },
                ) {
                    AnatomicalFeaturePreviewCanvas(
                        category = category,
                        optionId = option.id,
                        faceSubTab = faceSubTab,
                        irisHex = irisHex,
                        browHex = browHex,
                        lipHex = lipHex,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Text(
                    text = option.labelAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) colors.textPrimary else colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Optional Fine-Tuning Sliders Section below anatomical grid
        if (sliders.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                NeoBrutalistCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    backgroundColor = colors.surfaceMuted,
                    shadowOffset = 0.dp,
                    cornerRadius = 14.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "الضبط الدقيق",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary,
                        )
                        sliders.forEach { spec ->
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = spec.labelAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary,
                                    )
                                    Text(
                                        text = "${(spec.value * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textPrimary,
                                    )
                                }
                                Slider(
                                    value = spec.value,
                                    onValueChange = spec.onChange,
                                    onValueChangeFinished = onSliderFinished,
                                    valueRange = 0f..1f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = KhizanaPalette.AcidLime,
                                        activeTrackColor = KhizanaPalette.ElectricBlueStart,
                                        inactiveTrackColor = colors.border.copy(alpha = 0.22f),
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactColorStrip(
    title: String,
    swatches: List<AvatarColorSwatch>,
    selectedHex: String,
    onSelect: (String) -> Unit,
) {
    val colors = KhizanaTheme.colors
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = colors.textSecondary,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            swatches.forEach { swatch ->
                val isSelected = swatch.hex.equals(selectedHex, ignoreCase = true)
                val fill = remember(swatch.hex) { parseSafeColor(swatch.hex, Color.Gray) }
                val checkTint = if (fill.luminance() > 0.55f) KhizanaPalette.CoolBlack else KhizanaPalette.PureWhite
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(fill)
                        .border(
                            width = if (isSelected) 3.dp else 2.dp,
                            color = if (isSelected) KhizanaPalette.AcidLime else colors.border,
                            shape = RoundedCornerShape(10.dp),
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(swatch.hex)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = swatch.labelAr,
                            tint = checkTint,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Avatar Editor Dark RTL", showSystemUi = true)
@Composable
private fun AvatarEditorDarkPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        KhizanaTheme(darkTheme = true) {
            AvatarEditorScreen(
                state = AvatarEditorUiState(isLoading = false),
                onClose = {},
                onSave = {},
                onUndo = {},
                onRedo = {},
                onSelectSkinTone = {},
                onSelectHairStyle = {},
                onSelectHairColor = {},
                onSelectFacialHair = {},
                onSelectFacialHairColor = {},
                onSelectFaceSubTab = {},
                onSelectFaceShape = {},
                onSelectJawShape = {},
                onSelectChinShape = {},
                onSelectEyeShape = {},
                onSelectEyeColor = {},
                onSelectEyebrowShape = {},
                onSelectEyebrowColor = {},
                onToggleSyncEyebrowColor = {},
                onSelectNoseShape = {},
                onSelectMouthShape = {},
                onSelectLipColor = {},
                onSelectEarShape = {},
                onSelectGlasses = {},
                onSelectBodyBuild = {},
                onMorphSliderChange = {},
                onMorphSliderFinished = {},
                onSelfieCaptured = {},
                onDismissFeedback = {},
            )
        }
    }
}

@Preview(name = "Avatar Editor Light RTL", showSystemUi = true)
@Composable
private fun AvatarEditorLightPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        KhizanaTheme(darkTheme = false) {
            AvatarEditorScreen(
                state = AvatarEditorUiState(isLoading = false),
                onClose = {},
                onSave = {},
                onUndo = {},
                onRedo = {},
                onSelectSkinTone = {},
                onSelectHairStyle = {},
                onSelectHairColor = {},
                onSelectFacialHair = {},
                onSelectFacialHairColor = {},
                onSelectFaceSubTab = {},
                onSelectFaceShape = {},
                onSelectJawShape = {},
                onSelectChinShape = {},
                onSelectEyeShape = {},
                onSelectEyeColor = {},
                onSelectEyebrowShape = {},
                onSelectEyebrowColor = {},
                onToggleSyncEyebrowColor = {},
                onSelectNoseShape = {},
                onSelectMouthShape = {},
                onSelectLipColor = {},
                onSelectEarShape = {},
                onSelectGlasses = {},
                onSelectBodyBuild = {},
                onMorphSliderChange = {},
                onMorphSliderFinished = {},
                onSelfieCaptured = {},
                onDismissFeedback = {},
            )
        }
    }
}
