package com.khizana.app.presentation.home_closet

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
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
import com.khizana.app.core.designsystem.neoBrutalistShadow
import com.khizana.app.domain.model.BodyMeasurements
import com.khizana.app.domain.model.Garment
import com.khizana.app.domain.model.GarmentCategory
import com.khizana.app.domain.model.Gender
import com.khizana.app.domain.model.OccasionTag
import com.khizana.app.domain.model.Outfit
import com.khizana.app.domain.model.UserProfile
import com.khizana.app.domain.model.WashStatus
import com.khizana.app.presentation.avatar3d.Avatar3DStage
import com.khizana.app.presentation.avatar3d.Avatar3DState
import com.khizana.app.presentation.avatar3d.AvatarCameraMode

private val QuickGarmentColors = listOf(
    "#F7F9FC",
    "#1A1D26",
    "#252943",
    "#3A4EFB",
    "#33A4FA",
    "#2D6A5B",
    "#C9B08F",
    "#6B4226",
    "#8B2E3C",
    "#E3FF3B",
)

@Composable
fun HomeClosetRoute(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenAvatarEditor: () -> Unit,
    onEditMeasurements: () -> Unit,
    onSignOut: () -> Unit,
    viewModel: HomeClosetViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeClosetScreen(
        state = uiState,
        isDarkTheme = isDarkTheme,
        onToggleTheme = onToggleTheme,
        onOpenAvatarEditor = onOpenAvatarEditor,
        onEditMeasurements = onEditMeasurements,
        onSignOut = onSignOut,
        onSelectBottomTab = viewModel::onSelectBottomTab,
        onSelectClosetSubTab = viewModel::onSelectClosetSubTab,
        onToggleEquipGarment = viewModel::onToggleEquipGarment,
        onApplyOutfit = viewModel::onApplyOutfit,
        onDeleteOutfit = viewModel::onDeleteOutfit,
        onUndoOutfit = viewModel::onUndoOutfit,
        onRedoOutfit = viewModel::onRedoOutfit,
        onSaveCurrentOutfit = viewModel::onSaveCurrentOutfit,
        onQuickAddGarment = viewModel::onQuickAddGarment,
        onDismissBanner = viewModel::onDismissBanner,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeClosetScreen(
    state: HomeClosetUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenAvatarEditor: () -> Unit,
    onEditMeasurements: () -> Unit,
    onSignOut: () -> Unit,
    onSelectBottomTab: (HomeBottomTab) -> Unit,
    onSelectClosetSubTab: (ClosetSubTab) -> Unit,
    onToggleEquipGarment: (Garment) -> Unit,
    onApplyOutfit: (Outfit) -> Unit,
    onDeleteOutfit: (String) -> Unit,
    onUndoOutfit: () -> Unit,
    onRedoOutfit: () -> Unit,
    onSaveCurrentOutfit: (String, OccasionTag) -> Unit,
    onQuickAddGarment: (String, GarmentCategory, String, String, String) -> Unit,
    onDismissBanner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KhizanaTheme.colors
    val haptic = LocalHapticFeedback.current

    var cameraMode by remember { mutableStateOf(AvatarCameraMode.FULL_BODY) }
    var showSaveOutfitDialog by remember { mutableStateOf(false) }
    var showQuickAddDialog by remember { mutableStateOf(false) }
    var showQuickSettingsDialog by remember { mutableStateOf(false) }

    // Draggable split screen ratio: default 52% top 3D stage / 48% interactive bottom sheet
    var rawStageFraction by remember { mutableFloatStateOf(0.52f) }
    val animatedStageFraction by animateFloatAsState(
        targetValue = rawStageFraction,
        animationSpec = KhizanaTheme.motionScheme.defaultSpatialSpec(),
        label = "home_closet_stage_fraction",
    )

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

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(KhizanaPalette.MidnightSlate),
    ) {
        val totalHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        Column(modifier = Modifier.fillMaxSize()) {
            // =========================================================================
            // TOP HALF (52%): Interactive 3D Full-Body Avatar Stage + Floating Controls
            // =========================================================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(animatedStageFraction),
            ) {
                Avatar3DStage(
                    state = avatar3DState,
                    cameraMode = cameraMode,
                    onCameraModeChange = { cameraMode = it },
                    showCameraControls = false,
                    showAngleQuickBar = false,
                    interactive = true,
                    showDecorativeStars = cameraMode == AvatarCameraMode.FULL_BODY,
                    modifier = Modifier.fillMaxSize(),
                    topStartOverlay = {
                        // Top-Start: Floating Edit Avatar Pill
                        NeoBrutalistTag(
                            text = "تعديل الشخصية",
                            tone = NeoBrutalistTagTone.Neutral,
                            leadingIcon = Icons.Rounded.FaceRetouchingNatural,
                            shadowOffset = 3.dp,
                            onClick = onOpenAvatarEditor,
                            modifier = Modifier.statusBarsPadding(),
                        )
                    },
                    topEndOverlay = {
                        // Top-End: Prominent Acid Lime Save Outfit Pill
                        NeoBrutalistButton(
                            text = "حفظ الإطلالة",
                            onClick = { showSaveOutfitDialog = true },
                            style = NeoBrutalistButtonStyle.AccentLime,
                            isPill = true,
                            shadowOffset = 4.dp,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp),
                            modifier = Modifier.statusBarsPadding(),
                        )
                    },
                    bottomStartOverlay = {
                        // Bottom-Start: Outfit Dressing Undo / Redo
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NeoBrutalistIconButton(
                                icon = Icons.AutoMirrored.Rounded.Undo,
                                contentDescription = "تراجع",
                                onClick = onUndoOutfit,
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
                                onClick = onRedoOutfit,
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
                        // Bottom-End: Add Garment (+), Camera Toggle, Settings
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val isCloseUp = cameraMode == AvatarCameraMode.HEAD_CLOSE_UP
                            NeoBrutalistIconButton(
                                icon = if (isCloseUp) Icons.Rounded.AccessibilityNew else Icons.Rounded.Face,
                                contentDescription = if (isCloseUp) "الجسم الكامل" else "تقريب الرأس",
                                onClick = {
                                    cameraMode = if (isCloseUp) {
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
                            NeoBrutalistIconButton(
                                icon = Icons.Rounded.Settings,
                                contentDescription = "الإعدادات",
                                onClick = { showQuickSettingsDialog = true },
                                backgroundColor = KhizanaPalette.CoolBlack.copy(alpha = 0.78f),
                                iconTint = KhizanaPalette.CoolWhite,
                                borderColor = KhizanaPalette.CoolWhite,
                                shadowColor = KhizanaPalette.CoolBlack,
                                size = 40.dp,
                                shadowOffset = 3.dp,
                            )
                            NeoBrutalistIconButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "إضافة قطعة",
                                onClick = { showQuickAddDialog = true },
                                backgroundBrush = KhizanaPalette.HeroBlueGradient,
                                iconTint = KhizanaPalette.PureWhite,
                                borderColor = KhizanaPalette.CoolBlack,
                                shadowColor = KhizanaPalette.CoolBlack,
                                size = 44.dp,
                                shadowOffset = 3.dp,
                            )
                        }
                    },
                )

                // Feedback Toast Banner floating cleanly above bottom controls
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.bannerMessageAr != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 62.dp, start = 24.dp, end = 24.dp),
                ) {
                    NeoBrutalistCard(
                        backgroundColor = KhizanaPalette.ElectricBlueStart,
                        borderColor = KhizanaPalette.CoolBlack,
                        shadowOffset = 3.dp,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        onClick = onDismissBanner,
                    ) {
                        Text(
                            text = state.bannerMessageAr.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = KhizanaPalette.PureWhite,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                        )
                    }
                }
            }

            // =========================================================================
            // BOTTOM HALF (48%): Draggable Neo-Brutalist Sheet (Closet & Sizes ONLY)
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
                                    val delta = dragAmount / totalHeightPx
                                    rawStageFraction = (rawStageFraction + delta).coerceIn(0.36f, 0.58f)
                                },
                                onDragEnd = {
                                    rawStageFraction = if (rawStageFraction < 0.44f) 0.38f else 0.52f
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

                // Active Sheet Tab Content (Closet vs Sizes)
                AnimatedContent(
                    targetState = state.selectedBottomTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "home_sheet_tab_content",
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                ) { activeTab ->
                    when (activeTab) {
                        HomeBottomTab.CLOSET -> ClosetSheetContent(
                            state = state,
                            onSelectSubTab = onSelectClosetSubTab,
                            onToggleEquipGarment = onToggleEquipGarment,
                            onApplyOutfit = onApplyOutfit,
                            onDeleteOutfit = onDeleteOutfit,
                            onOpenAddGarment = { showQuickAddDialog = true },
                        )

                        HomeBottomTab.SIZES -> SizesSheetContent(
                            profile = state.profile,
                            measurements = state.measurements,
                            isGuest = state.isGuest,
                            onEditMeasurements = onEditMeasurements,
                        )
                    }
                }

                // Pinned Two-Tab Bottom Switcher (EXACTLY 2 Tabs: الخزانة | المقاسات)
                HorizontalDivider(
                    thickness = 2.dp,
                    color = colors.border.copy(alpha = 0.18f),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surfaceCard)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    HomeBottomTab.entries.forEach { tab ->
                        val isSelected = state.selectedBottomTab == tab
                        val icon = when (tab) {
                            HomeBottomTab.CLOSET -> Icons.Rounded.Checkroom
                            HomeBottomTab.SIZES -> Icons.Rounded.Straighten
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .then(
                                    if (isSelected) {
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
                                .background(if (isSelected) KhizanaPalette.AcidLime else colors.surfaceMuted)
                                .border(
                                    width = 2.dp,
                                    color = if (isSelected) KhizanaPalette.CoolBlack else colors.border,
                                    shape = CircleShape,
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectBottomTab(tab)
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.labelAr,
                                    tint = if (isSelected) KhizanaPalette.CoolBlack else colors.textPrimary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = tab.labelAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isSelected) KhizanaPalette.CoolBlack else colors.textPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog 1: Save Current Outfit
    if (showSaveOutfitDialog) {
        SaveOutfitDialog(
            equippedCount = state.equippedGarments.size,
            isSaving = state.isSavingAction,
            onDismiss = { showSaveOutfitDialog = false },
            onConfirmSave = { name, occasion ->
                showSaveOutfitDialog = false
                onSaveCurrentOutfit(name, occasion)
            },
        )
    }

    // Dialog 2: Quick Add Garment
    if (showQuickAddDialog) {
        QuickAddGarmentDialog(
            gender = state.profile.gender,
            defaultCategory = (state.selectedClosetSubTab as? ClosetSubTab.Category)?.category
                ?: GarmentCategory.TOPS,
            onDismiss = { showQuickAddDialog = false },
            onAdd = { name, category, brand, size, colorHex ->
                showQuickAddDialog = false
                onQuickAddGarment(name, category, brand, size, colorHex)
            },
        )
    }

    // Dialog 3: Quick Settings & Account Sheet
    if (showQuickSettingsDialog) {
        QuickSettingsDialog(
            profile = state.profile,
            isGuest = state.isGuest,
            isDarkTheme = isDarkTheme,
            onDismiss = { showQuickSettingsDialog = false },
            onToggleTheme = onToggleTheme,
            onOpenAvatarEditor = {
                showQuickSettingsDialog = false
                onOpenAvatarEditor()
            },
            onEditMeasurements = {
                showQuickSettingsDialog = false
                onEditMeasurements()
            },
            onSignOut = {
                showQuickSettingsDialog = false
                onSignOut()
            },
        )
    }
}

// =========================================================================
// TAB 1: CLOSET SHEET CONTENT (Gender-Adaptive Sub-Tabs + 3-Col Garment Grid)
// =========================================================================
@Composable
private fun ClosetSheetContent(
    state: HomeClosetUiState,
    onSelectSubTab: (ClosetSubTab) -> Unit,
    onToggleEquipGarment: (Garment) -> Unit,
    onApplyOutfit: (Outfit) -> Unit,
    onDeleteOutfit: (String) -> Unit,
    onOpenAddGarment: () -> Unit,
) {
    val colors = KhizanaTheme.colors

    Column(modifier = Modifier.fillMaxSize()) {
        // Horizontal Gender-Adaptive Sub-Category Strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(
                items = state.genderClosetTabs,
                key = {
                    when (it) {
                        ClosetSubTab.Outfits -> "outfits"
                        is ClosetSubTab.Category -> it.category.name
                    }
                },
            ) { subTab ->
                val isSelected = state.selectedClosetSubTab == subTab
                val label = when (subTab) {
                    ClosetSubTab.Outfits -> "إطلالات"
                    is ClosetSubTab.Category -> subTab.category.labelFor(state.profile.gender)
                }
                val count = when (subTab) {
                    ClosetSubTab.Outfits -> state.outfits.size
                    is ClosetSubTab.Category -> state.garments.count { it.category == subTab.category }
                }

                NeoBrutalistTag(
                    text = "$label ($count)",
                    tone = if (isSelected) NeoBrutalistTagTone.AccentLime else NeoBrutalistTagTone.Neutral,
                    leadingIcon = if (subTab == ClosetSubTab.Outfits) Icons.Rounded.AutoAwesome else null,
                    shadowOffset = if (isSelected) 3.dp else 0.dp,
                    onClick = { onSelectSubTab(subTab) },
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        when (val activeSub = state.selectedClosetSubTab) {
            ClosetSubTab.Outfits -> {
                if (state.outfits.isEmpty()) {
                    EmptyClosetPlaceholder(
                        title = "لا توجد إطلالات محفوظة بعد",
                        subtitle = "اختر قطعاً من خزانتك ثم اضغط «حفظ الإطلالة» للرجوع إليها في أي وقت.",
                        buttonText = "إضافة قطعة جديدة",
                        onAction = onOpenAddGarment,
                    )
                } else {
                    val garmentsById = remember(state.garments) { state.garments.associateBy { it.id } }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(items = state.outfits, key = { it.id }) { outfit ->
                            SavedOutfitCard(
                                outfit = outfit,
                                items = outfit.garmentIds.mapNotNull { garmentsById[it] },
                                onApply = { onApplyOutfit(outfit) },
                                onDelete = { onDeleteOutfit(outfit.id) },
                            )
                        }
                    }
                }
            }

            is ClosetSubTab.Category -> {
                val filtered = remember(state.garments, activeSub.category) {
                    state.garments.filter { it.category == activeSub.category }
                }
                if (filtered.isEmpty()) {
                    EmptyClosetPlaceholder(
                        title = "لا توجد قطع في ${activeSub.category.labelFor(state.profile.gender)}",
                        subtitle = "أضف أول قطعة في هذه الفئة لتجربتها مباشرة على شخصيتك.",
                        buttonText = "إضافة قطعة",
                        onAction = onOpenAddGarment,
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(items = filtered, key = { it.id }) { garment ->
                            val isEquipped = state.equippedByCategory[garment.category] == garment.id
                            GarmentGridCard(
                                garment = garment,
                                isEquipped = isEquipped,
                                onClick = { onToggleEquipGarment(garment) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GarmentGridCard(
    garment: Garment,
    isEquipped: Boolean,
    onClick: () -> Unit,
) {
    val colors = KhizanaTheme.colors
    val haptic = LocalHapticFeedback.current
    val cardShape = RoundedCornerShape(12.dp)
    val tileSurface = if (colors.isDark) KhizanaPalette.MidnightSlate else KhizanaPalette.CoolMist
    val statusDotColor = when (garment.lifecycleState.washStatus) {
        WashStatus.CLEAN -> KhizanaPalette.StatusCleanMint
        WashStatus.NEEDS_WASH -> KhizanaPalette.StatusNeedsWashAmber
        WashStatus.IN_LAUNDRY -> KhizanaPalette.ElectricBlueEnd
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.92f)
                .then(
                    if (isEquipped) {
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
                .background(tileSurface)
                .border(
                    width = if (isEquipped) 3.dp else 2.dp,
                    color = if (isEquipped) KhizanaPalette.AcidLime else colors.border,
                    shape = cardShape,
                )
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
        ) {
            if (!garment.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = garment.imageUrl,
                    contentDescription = garment.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                )
            } else {
                GarmentIllustrationCanvas(
                    category = garment.category,
                    subCategory = garment.subCategory,
                    primaryColorHex = garment.primaryColorHex,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                )
            }

            // Wash Status Dot (Top-Start)
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(statusDotColor)
                    .border(1.5.dp, KhizanaPalette.CoolBlack, CircleShape),
            )

            // Equipped Checkmark (Top-End)
            if (isEquipped) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(KhizanaPalette.AcidLime)
                        .border(1.5.dp, KhizanaPalette.CoolBlack, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "مختارة",
                        tint = KhizanaPalette.CoolBlack,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }

            // Size Pill (Bottom-End)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(5.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(KhizanaPalette.CoolBlack.copy(alpha = 0.78f))
                    .padding(horizontal = 5.dp, vertical = 2.dp),
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = garment.sizeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = KhizanaPalette.AcidLime,
                        maxLines = 1,
                    )
                }
            }
        }

        Text(
            text = garment.name,
            style = MaterialTheme.typography.labelSmall,
            color = if (isEquipped) colors.textPrimary else colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SavedOutfitCard(
    outfit: Outfit,
    items: List<Garment>,
    onApply: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = KhizanaTheme.colors

    NeoBrutalistCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = colors.surfaceMuted,
        shadowOffset = 3.dp,
        cornerRadius = 14.dp,
        contentPadding = PaddingValues(12.dp),
        onClick = onApply,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    items.take(4).forEach { item ->
                        val swatch = remember(item.primaryColorHex) {
                            runCatching { Color(android.graphics.Color.parseColor(item.primaryColorHex)) }
                                .getOrDefault(KhizanaPalette.ElectricBlueStart)
                        }
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .border(1.5.dp, KhizanaPalette.CoolBlack, CircleShape),
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "حذف الإطلالة",
                    tint = colors.textSecondary,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onDelete() },
                )
            }

            Text(
                text = outfit.name,
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${outfit.occasion.labelAr} • ${items.size} قطع",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                Text(
                    text = "ارتداء",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (colors.isDark) KhizanaPalette.AcidLime else KhizanaPalette.ElectricBlueStart,
                )
            }
        }
    }
}

// =========================================================================
// TAB 2: SIZES SHEET CONTENT (Offline-First cm Sizing Hub)
// =========================================================================
@Composable
private fun SizesSheetContent(
    profile: UserProfile,
    measurements: BodyMeasurements,
    isGuest: Boolean,
    onEditMeasurements: () -> Unit,
) {
    val colors = KhizanaTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header Status Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "مقاسات ${profile.displayName.ifBlank { "خزانتك" }}",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
            )
            NeoBrutalistTag(
                text = if (isGuest) "متاح بدون إنترنت" else "متزامن ومحفوظ محلياً",
                tone = if (isGuest) NeoBrutalistTagTone.Neutral else NeoBrutalistTagTone.Clean,
                leadingIcon = if (isGuest) Icons.Rounded.CloudOff else Icons.Rounded.CloudDone,
                shadowOffset = 0.dp,
            )
        }

        // Standard Sizes Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CompactSizeMetricCard("العلوي", measurements.standardTopSize, Modifier.weight(1f))
            CompactSizeMetricCard("السفلي", measurements.standardBottomSize, Modifier.weight(1f))
            CompactSizeMetricCard("الحذاء", "EU ${measurements.shoeSizeEu.toInt()}", Modifier.weight(1f))
        }

        // Detailed cm Measurements Card (shadowless info hierarchy)
        NeoBrutalistCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = colors.surfaceMuted,
            shadowOffset = 0.dp,
            cornerRadius = 14.dp,
            contentPadding = PaddingValues(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "قياسات الجسم بالسنتيمتر (cm)",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary,
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = "${profile.heightCm.toInt()} cm • ${profile.weightKg.toInt()} kg",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (colors.isDark) KhizanaPalette.AcidLime else KhizanaPalette.ElectricBlueStart,
                        )
                    }
                }
                SizeMeasureRow("عرض الأكتاف", "${measurements.shoulderWidthCm} cm", "محيط الصدر", "${measurements.chestCm} cm")
                SizeMeasureRow("محيط الخصر", "${measurements.waistCm} cm", "محيط الأرداف", "${measurements.hipsCm} cm")
                SizeMeasureRow("طول الكم", "${measurements.sleeveLengthCm} cm", "الساق الداخلي", "${measurements.inseamCm} cm")
                SizeMeasureRow("طول القدم", "${measurements.footLengthCm} cm", "القصة المفضلة", profile.preferredFit.labelAr.substringBefore(" "))
            }
        }

        NeoBrutalistButton(
            text = "تعديل القياسات والمعايرة",
            onClick = onEditMeasurements,
            style = NeoBrutalistButtonStyle.PrimaryGradient,
            leadingIcon = Icons.Rounded.Edit,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun CompactSizeMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val colors = KhizanaTheme.colors
    NeoBrutalistCard(
        modifier = modifier,
        backgroundColor = colors.surfaceMuted,
        shadowOffset = 3.dp,
        cornerRadius = 12.dp,
        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 6.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = value,
                    style = MeasurementNumberStyle,
                    color = if (colors.isDark) KhizanaPalette.AcidLime else KhizanaPalette.ElectricBlueStart,
                )
            }
        }
    }
}

@Composable
private fun SizeMeasureRow(
    leftLabel: String,
    leftValue: String,
    rightLabel: String,
    rightValue: String,
) {
    val colors = KhizanaTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(leftLabel, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(leftValue, style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
            }
        }
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(rightLabel, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(rightValue, style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
            }
        }
    }
}

@Composable
private fun EmptyClosetPlaceholder(
    title: String,
    subtitle: String,
    buttonText: String,
    onAction: () -> Unit,
) {
    val colors = KhizanaTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(14.dp))
        NeoBrutalistButton(
            text = buttonText,
            onClick = onAction,
            style = NeoBrutalistButtonStyle.PrimaryGradient,
            leadingIcon = Icons.Rounded.Add,
        )
    }
}

// =========================================================================
// DIALOGS: Save Outfit, Quick Add Garment, Quick Settings
// =========================================================================
@Composable
private fun SaveOutfitDialog(
    equippedCount: Int,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onConfirmSave: (String, OccasionTag) -> Unit,
) {
    val colors = KhizanaTheme.colors
    var outfitName by remember { mutableStateOf("") }
    var selectedOccasion by remember { mutableStateOf(OccasionTag.CASUAL) }

    Dialog(onDismissRequest = onDismiss) {
        NeoBrutalistCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = colors.surfaceCard,
            borderColor = colors.border,
            shadowColor = colors.shadow,
            cornerRadius = 18.dp,
            shadowOffset = 4.dp,
            contentPadding = PaddingValues(18.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "حفظ الإطلالة الحالية ($equippedCount قطع)",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                )

                NeoBrutalistTextField(
                    value = outfitName,
                    onValueChange = { outfitName = it },
                    label = "اسم الإطلالة",
                    placeholder = "مثال: إطلالة العمل الصباحية",
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "المناسبة",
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
                            NeoBrutalistTag(
                                text = occ.labelAr,
                                tone = if (occ == selectedOccasion) {
                                    NeoBrutalistTagTone.AccentLime
                                } else {
                                    NeoBrutalistTagTone.Neutral
                                },
                                shadowOffset = if (occ == selectedOccasion) 2.dp else 0.dp,
                                onClick = { selectedOccasion = occ },
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    NeoBrutalistButton(
                        text = "حفظ",
                        onClick = { onConfirmSave(outfitName, selectedOccasion) },
                        style = NeoBrutalistButtonStyle.AccentLime,
                        enabled = !isSaving && equippedCount > 0,
                        modifier = Modifier.weight(1f),
                    )
                    NeoBrutalistButton(
                        text = "إلغاء",
                        onClick = onDismiss,
                        style = NeoBrutalistButtonStyle.Surface,
                        modifier = Modifier.weight(0.75f),
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickAddGarmentDialog(
    gender: Gender,
    defaultCategory: GarmentCategory,
    onDismiss: () -> Unit,
    onAdd: (String, GarmentCategory, String, String, String) -> Unit,
) {
    val colors = KhizanaTheme.colors
    var name by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var size by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(defaultCategory) }
    var selectedColor by remember { mutableStateOf(QuickGarmentColors[3]) }
    val allowedCategories = remember(gender) { GarmentCategory.closetTabsFor(gender) }

    Dialog(onDismissRequest = onDismiss) {
        NeoBrutalistCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = colors.surfaceCard,
            borderColor = colors.border,
            shadowColor = colors.shadow,
            cornerRadius = 18.dp,
            shadowOffset = 4.dp,
            contentPadding = PaddingValues(18.dp),
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "إضافة قطعة إلى خزانتك",
                    style = MaterialTheme.typography.titleLarge,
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
                            text = cat.labelFor(gender),
                            tone = if (cat == category) NeoBrutalistTagTone.AccentLime else NeoBrutalistTagTone.Neutral,
                            shadowOffset = if (cat == category) 2.dp else 0.dp,
                            onClick = { category = cat },
                        )
                    }
                }

                NeoBrutalistTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "اسم القطعة",
                    placeholder = "مثال: قميص كتان أبيض",
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    NeoBrutalistTextField(
                        value = brand,
                        onValueChange = { brand = it },
                        label = "العلامة (اختياري)",
                        placeholder = "Zara",
                        modifier = Modifier.weight(1f),
                    )
                    NeoBrutalistTextField(
                        value = size,
                        onValueChange = { size = it },
                        label = "المقاس",
                        placeholder = "M",
                        modifier = Modifier.weight(0.75f),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "لون القطعة",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        QuickGarmentColors.forEach { hex ->
                            val isSelected = hex == selectedColor
                            val fill = remember(hex) { Color(android.graphics.Color.parseColor(hex)) }
                            val checkTint = if (fill.luminance() > 0.55f) KhizanaPalette.CoolBlack else KhizanaPalette.PureWhite
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(fill)
                                    .border(
                                        width = if (isSelected) 3.dp else 2.dp,
                                        color = if (isSelected) KhizanaPalette.AcidLime else colors.border,
                                        shape = RoundedCornerShape(10.dp),
                                    )
                                    .clickable { selectedColor = hex },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isSelected) {
                                    Icon(Icons.Rounded.Check, null, tint = checkTint, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    NeoBrutalistButton(
                        text = "إضافة",
                        onClick = { onAdd(name, category, brand, size, selectedColor) },
                        style = NeoBrutalistButtonStyle.PrimaryGradient,
                        leadingIcon = Icons.Rounded.Add,
                        modifier = Modifier.weight(1f),
                    )
                    NeoBrutalistButton(
                        text = "إلغاء",
                        onClick = onDismiss,
                        style = NeoBrutalistButtonStyle.Surface,
                        modifier = Modifier.weight(0.7f),
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickSettingsDialog(
    profile: UserProfile,
    isGuest: Boolean,
    isDarkTheme: Boolean,
    onDismiss: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenAvatarEditor: () -> Unit,
    onEditMeasurements: () -> Unit,
    onSignOut: () -> Unit,
) {
    val colors = KhizanaTheme.colors

    Dialog(onDismissRequest = onDismiss) {
        NeoBrutalistCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = colors.surfaceCard,
            borderColor = colors.border,
            shadowColor = colors.shadow,
            cornerRadius = 18.dp,
            shadowOffset = 4.dp,
            contentPadding = PaddingValues(18.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = profile.displayName.ifBlank { "خزانتي" },
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = if (isGuest) "حساب محلي على الجهاز" else profile.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                    NeoBrutalistIconButton(
                        icon = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = if (isDarkTheme) "الوضع الفاتح" else "الوضع الداكن",
                        onClick = onToggleTheme,
                        backgroundColor = if (isDarkTheme) KhizanaPalette.AcidLime else KhizanaPalette.MidnightSlate,
                        iconTint = if (isDarkTheme) KhizanaPalette.CoolBlack else KhizanaPalette.AcidLime,
                        size = 42.dp,
                    )
                }

                NeoBrutalistButton(
                    text = "تخصيص وتعديل الشخصية",
                    onClick = onOpenAvatarEditor,
                    style = NeoBrutalistButtonStyle.AccentLime,
                    leadingIcon = Icons.Rounded.FaceRetouchingNatural,
                    modifier = Modifier.fillMaxWidth(),
                )

                NeoBrutalistButton(
                    text = "تعديل الهوية والمقاسات",
                    onClick = onEditMeasurements,
                    style = NeoBrutalistButtonStyle.PrimaryGradient,
                    leadingIcon = Icons.Rounded.Edit,
                    modifier = Modifier.fillMaxWidth(),
                )

                NeoBrutalistButton(
                    text = "تسجيل الخروج",
                    onClick = onSignOut,
                    style = NeoBrutalistButtonStyle.Surface,
                    leadingIcon = Icons.AutoMirrored.Rounded.Logout,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Preview(name = "Home Closet Dark RTL", showSystemUi = true)
@Composable
private fun HomeClosetDarkPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        KhizanaTheme(darkTheme = true) {
            HomeClosetScreen(
                state = HomeClosetUiState(
                    isLoading = false,
                    profile = UserProfile(displayName = "خليل", gender = Gender.MALE),
                    measurements = BodyMeasurements(),
                ),
                isDarkTheme = true,
                onToggleTheme = {},
                onOpenAvatarEditor = {},
                onEditMeasurements = {},
                onSignOut = {},
                onSelectBottomTab = {},
                onSelectClosetSubTab = {},
                onToggleEquipGarment = {},
                onApplyOutfit = {},
                onDeleteOutfit = {},
                onUndoOutfit = {},
                onRedoOutfit = {},
                onSaveCurrentOutfit = { _, _ -> },
                onQuickAddGarment = { _, _, _, _, _ -> },
                onDismissBanner = {},
            )
        }
    }
}
