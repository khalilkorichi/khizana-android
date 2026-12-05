package com.khizana.app.presentation.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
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
import com.khizana.app.core.designsystem.components.NeoBrutalistTag
import com.khizana.app.core.designsystem.components.NeoBrutalistTagTone
import com.khizana.app.core.designsystem.components.NeoBrutalistTextField
import com.khizana.app.domain.model.BodyBuild
import com.khizana.app.domain.model.FitPreference
import com.khizana.app.domain.model.Gender
import com.khizana.app.presentation.avatar3d.Avatar3DStage
import com.khizana.app.presentation.avatar3d.Avatar3DState
import com.khizana.app.presentation.avatar3d.AvatarCameraMode

private val SkinToneSwatches = listOf(
    "#F8D9C6",
    "#F1C27D",
    "#E0AC69",
    "#C68642",
    "#8D5524",
    "#5C381F",
)

private val HairColorSwatches = listOf(
    "#1C1C1C",
    "#3B2416",
    "#6B3F22",
    "#B88642",
    "#252943",
    "#DEE0ED",
)

private data class StyleOption(val id: String, val labelAr: String)

private val MaleHairOptions = listOf(
    StyleOption("hair_short_01", "قصير كلاسيكي"),
    StyleOption("hair_curly_02", "مجعد عصري"),
    StyleOption("hair_fade_03", "تدرج أنيق"),
)

private val FemaleHairOptions = listOf(
    StyleOption("hair_long_wavy_01", "طويل مموج"),
    StyleOption("hair_bob_02", "قصير ناعم"),
    StyleOption("hair_hijab_03", "حجاب أنيق"),
)

private val FacialHairOptions = listOf(
    StyleOption("none", "بدون لحية"),
    StyleOption("beard_trimmed_01", "لحية مهذبة"),
    StyleOption("beard_full_02", "لحية كاملة"),
)

private val GlassesOptions = listOf(
    StyleOption("none", "بدون نظارة"),
    StyleOption("glasses_rect_black", "نظارة طبية"),
    StyleOption("sunglasses_lime", "شمسية عصرية"),
)

@Composable
fun ProfileSetupRoute(
    onSetupCompleted: () -> Unit,
    viewModel: ProfileSetupViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.completedSuccessfully) {
        if (uiState.completedSuccessfully) {
            onSetupCompleted()
        }
    }

    ProfileSetupScreen(
        state = uiState,
        onDisplayNameChange = viewModel::onDisplayNameChange,
        onGenderSelect = viewModel::onGenderSelect,
        onFitSelect = viewModel::onFitSelect,
        onHeightChange = viewModel::onHeightChange,
        onWeightChange = viewModel::onWeightChange,
        onRecalculateEstimate = viewModel::onRecalculateEstimate,
        onMeasurementChange = viewModel::onMeasurementFieldChange,
        onSkinToneSelect = viewModel::onSkinToneSelect,
        onHairStyleSelect = viewModel::onHairStyleSelect,
        onHairColorSelect = viewModel::onHairColorSelect,
        onFacialHairSelect = viewModel::onFacialHairSelect,
        onGlassesSelect = viewModel::onGlassesSelect,
        onBodyBuildSelect = viewModel::onBodyBuildSelect,
        onNextStep = viewModel::onNextStep,
        onPreviousStep = viewModel::onPreviousStep,
        onFinish = viewModel::onCompleteOnboarding,
    )
}

@Composable
fun ProfileSetupScreen(
    state: ProfileSetupUiState,
    onDisplayNameChange: (String) -> Unit,
    onGenderSelect: (Gender) -> Unit,
    onFitSelect: (FitPreference) -> Unit,
    onHeightChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onRecalculateEstimate: () -> Unit,
    onMeasurementChange: (MeasurementField, String) -> Unit,
    onSkinToneSelect: (String) -> Unit,
    onHairStyleSelect: (String) -> Unit,
    onHairColorSelect: (String) -> Unit,
    onFacialHairSelect: (String) -> Unit,
    onGlassesSelect: (String) -> Unit,
    onBodyBuildSelect: (BodyBuild) -> Unit,
    onNextStep: () -> Unit,
    onPreviousStep: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KhizanaTheme.colors
    val stepTitle = when (state.currentStep) {
        0 -> "الهوية والجنس"
        1 -> "المقاسات الدقيقة بالسنتيمتر"
        else -> "شخصيتك الأولية"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Header + Neo-Brutalist 3-Step Progress Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stepTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary,
                )
                NeoBrutalistTag(
                    text = "خطوة ${state.currentStep + 1} / ${ProfileSetupViewModel.TOTAL_STEPS}",
                    tone = NeoBrutalistTagTone.AccentLime,
                    shadowOffset = 2.dp,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                repeat(ProfileSetupViewModel.TOTAL_STEPS) { step ->
                    val fill = when {
                        step < state.currentStep -> KhizanaPalette.ElectricBlueStart
                        step == state.currentStep -> KhizanaPalette.AcidLime
                        else -> colors.surfaceMuted
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(fill)
                            .border(BorderStroke(2.dp, colors.border), CircleShape),
                    )
                }
            }
        }

        // Scrollable Step Content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AnimatedVisibility(visible = state.errorMessage != null) {
                NeoBrutalistCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = KhizanaPalette.StatusWornCoral,
                    borderColor = KhizanaPalette.CoolBlack,
                    shadowOffset = 3.dp,
                    contentPadding = PaddingValues(12.dp),
                ) {
                    Text(
                        text = state.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = KhizanaPalette.PureWhite,
                    )
                }
            }

            AnimatedContent(
                targetState = state.currentStep,
                transitionSpec = {
                    val direction = if (targetState > initialState) -1 else 1
                    (slideInHorizontally { it / 3 * direction } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it / 3 * direction } + fadeOut())
                },
                label = "onboarding_step_content",
            ) { step ->
                when (step) {
                    0 -> StepIdentityAndGender(
                        displayName = state.displayName,
                        selectedGender = state.gender,
                        selectedFit = state.preferredFit,
                        onDisplayNameChange = onDisplayNameChange,
                        onGenderSelect = onGenderSelect,
                        onFitSelect = onFitSelect,
                    )
                    1 -> StepMeasurementsCm(
                        state = state,
                        onHeightChange = onHeightChange,
                        onWeightChange = onWeightChange,
                        onRecalculateEstimate = onRecalculateEstimate,
                        onMeasurementChange = onMeasurementChange,
                    )
                    else -> StepAvatarStarter(
                        state = state,
                        onSkinToneSelect = onSkinToneSelect,
                        onHairStyleSelect = onHairStyleSelect,
                        onHairColorSelect = onHairColorSelect,
                        onFacialHairSelect = onFacialHairSelect,
                        onGlassesSelect = onGlassesSelect,
                        onBodyBuildSelect = onBodyBuildSelect,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        // Bottom Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.canvas)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.currentStep > 0) {
                NeoBrutalistButton(
                    text = "السابق",
                    onClick = onPreviousStep,
                    modifier = Modifier.weight(0.42f),
                    style = NeoBrutalistButtonStyle.Surface,
                    leadingIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                    enabled = !state.isSaving,
                )
            }

            if (state.currentStep < ProfileSetupViewModel.TOTAL_STEPS - 1) {
                NeoBrutalistButton(
                    text = "التالي",
                    onClick = onNextStep,
                    modifier = Modifier.weight(1f),
                    style = NeoBrutalistButtonStyle.PrimaryGradient,
                    leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                )
            } else {
                NeoBrutalistButton(
                    text = if (state.isSaving) "جاري الحفظ..." else "حفظ والانطلاق إلى خزانتي",
                    onClick = onFinish,
                    modifier = Modifier.weight(1f),
                    style = NeoBrutalistButtonStyle.AccentLime,
                    leadingIcon = Icons.Rounded.AutoAwesome,
                    enabled = !state.isSaving,
                )
            }
        }
    }
}

@Composable
private fun StepIdentityAndGender(
    displayName: String,
    selectedGender: Gender,
    selectedFit: FitPreference,
    onDisplayNameChange: (String) -> Unit,
    onGenderSelect: (Gender) -> Unit,
    onFitSelect: (FitPreference) -> Unit,
) {
    val colors = KhizanaTheme.colors

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        NeoBrutalistTextField(
            value = displayName,
            onValueChange = onDisplayNameChange,
            label = "الاسم الشخصي",
            placeholder = "مثال: خليل",
            leadingIcon = Icons.Rounded.Person,
            supportingText = "يظهر في ترحيب الخزانة وتوصيات التنسيق اليومي",
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "اختر الفئة لتخصيص خزانتك ومقاساتك",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Gender.entries.forEach { gender ->
                    val isSelected = gender == selectedGender
                    NeoBrutalistCard(
                        modifier = Modifier.weight(1f),
                        backgroundColor = if (isSelected) colors.surfaceCard else colors.surfaceMuted,
                        borderColor = if (isSelected) KhizanaPalette.AcidLime else colors.border,
                        shadowColor = if (isSelected) KhizanaPalette.ElectricBlueStart else colors.shadow,
                        borderWidth = if (isSelected) 3.dp else KhizanaShapeTokens.BorderWidth,
                        shadowOffset = if (isSelected) 4.dp else 3.dp,
                        contentPadding = PaddingValues(14.dp),
                        onClick = { onGenderSelect(gender) },
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.Start,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) KhizanaPalette.ElectricBlueStart else colors.canvas,
                                        )
                                        .border(2.dp, KhizanaPalette.CoolBlack, RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (gender == Gender.MALE) Icons.Rounded.Male else Icons.Rounded.Female,
                                        contentDescription = gender.labelAr,
                                        tint = if (isSelected) KhizanaPalette.PureWhite else colors.textPrimary,
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "مختار",
                                        tint = KhizanaPalette.ElectricBlueStart,
                                    )
                                }
                            }
                            Text(
                                text = gender.labelAr,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = gender.subtitleAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "تفضيل قصة الملابس",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FitPreference.entries.forEach { fit ->
                    val isSelected = fit == selectedFit
                    NeoBrutalistCard(
                        modifier = Modifier.weight(1f),
                        backgroundColor = if (isSelected) KhizanaPalette.AcidLime else colors.surfaceCard,
                        borderColor = KhizanaPalette.CoolBlack,
                        shadowColor = if (isSelected) KhizanaPalette.ElectricBlueStart else colors.shadow,
                        shadowOffset = if (isSelected) 4.dp else 2.dp,
                        contentPadding = PaddingValues(10.dp),
                        onClick = { onFitSelect(fit) },
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = fit.labelAr.substringBefore(" "),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isSelected) KhizanaPalette.CoolBlack else colors.textPrimary,
                            )
                            Text(
                                text = fit.descriptionAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSelected) KhizanaPalette.CoolBlack else colors.textSecondary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepMeasurementsCm(
    state: ProfileSetupUiState,
    onHeightChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onRecalculateEstimate: () -> Unit,
    onMeasurementChange: (MeasurementField, String) -> Unit,
) {
    val colors = KhizanaTheme.colors
    val est = state.estimatedMeasurements

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Height & Weight Primary Inputs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NeoBrutalistTextField(
                value = state.heightCmText,
                onValueChange = onHeightChange,
                modifier = Modifier.weight(1f),
                label = "الطول",
                placeholder = "165",
                unitSuffix = "cm",
                leadingIcon = Icons.Rounded.Height,
                numericEmphasis = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            NeoBrutalistTextField(
                value = state.weightKgText,
                onValueChange = onWeightChange,
                modifier = Modifier.weight(1f),
                label = "الوزن",
                placeholder = "62",
                unitSuffix = "kg",
                leadingIcon = Icons.Rounded.MonitorWeight,
                numericEmphasis = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
        }

        // Smart Estimated Summary Banner
        NeoBrutalistCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundBrush = KhizanaPalette.HeroBlueGradient,
            borderColor = colors.border,
            shadowColor = colors.shadow,
            contentPadding = PaddingValues(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "التقدير الذكي لمقاساتك",
                        style = MaterialTheme.typography.titleMedium,
                        color = KhizanaPalette.PureWhite,
                    )
                    NeoBrutalistTag(
                        text = "إعادة التقدير",
                        tone = NeoBrutalistTagTone.AccentLime,
                        leadingIcon = Icons.Rounded.Refresh,
                        shadowOffset = 2.dp,
                        onClick = onRecalculateEstimate,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    EstimatedMetricPill("العلوي", est.standardTopSize, Modifier.weight(1f))
                    EstimatedMetricPill("السفلي", est.standardBottomSize, Modifier.weight(1f))
                    EstimatedMetricPill("الحذاء", "EU ${est.shoeSizeEu.toInt()}", Modifier.weight(1f))
                }
            }
        }

        Text(
            text = "قياسات الجسم الدقيقة بالسنتيمتر (قابلة للتعديل)",
            style = MaterialTheme.typography.titleSmall,
            color = colors.textPrimary,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NeoBrutalistTextField(
                value = state.shoulderCmText,
                onValueChange = { onMeasurementChange(MeasurementField.SHOULDER, it) },
                modifier = Modifier.weight(1f),
                label = "عرض الأكتاف",
                unitSuffix = "cm",
                numericEmphasis = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            NeoBrutalistTextField(
                value = state.chestCmText,
                onValueChange = { onMeasurementChange(MeasurementField.CHEST, it) },
                modifier = Modifier.weight(1f),
                label = "محيط الصدر",
                unitSuffix = "cm",
                numericEmphasis = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NeoBrutalistTextField(
                value = state.waistCmText,
                onValueChange = { onMeasurementChange(MeasurementField.WAIST, it) },
                modifier = Modifier.weight(1f),
                label = "محيط الخصر",
                unitSuffix = "cm",
                numericEmphasis = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            NeoBrutalistTextField(
                value = state.hipsCmText,
                onValueChange = { onMeasurementChange(MeasurementField.HIPS, it) },
                modifier = Modifier.weight(1f),
                label = "محيط الأرداف",
                unitSuffix = "cm",
                numericEmphasis = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NeoBrutalistTextField(
                value = state.sleeveCmText,
                onValueChange = { onMeasurementChange(MeasurementField.SLEEVE, it) },
                modifier = Modifier.weight(1f),
                label = "طول الكم",
                unitSuffix = "cm",
                numericEmphasis = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            NeoBrutalistTextField(
                value = state.inseamCmText,
                onValueChange = { onMeasurementChange(MeasurementField.INSEAM, it) },
                modifier = Modifier.weight(1f),
                label = "الساق الداخلي",
                unitSuffix = "cm",
                numericEmphasis = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
        }

        NeoBrutalistTextField(
            value = state.footCmText,
            onValueChange = { onMeasurementChange(MeasurementField.FOOT, it) },
            modifier = Modifier.fillMaxWidth(),
            label = "طول القدم",
            unitSuffix = "cm",
            numericEmphasis = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            supportingText = "تُحفظ محلياً للمقارنة الفورية داخل المتاجر بدون إنترنت",
        )
    }
}

@Composable
private fun EstimatedMetricPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(KhizanaPalette.CoolBlack.copy(alpha = 0.25f))
            .border(BorderStroke(1.5.dp, KhizanaPalette.PureWhite.copy(alpha = 0.7f)), RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = KhizanaPalette.CoolMist,
        )
        Text(
            text = value,
            style = MeasurementNumberStyle,
            color = KhizanaPalette.AcidLime,
        )
    }
}

@Composable
private fun StepAvatarStarter(
    state: ProfileSetupUiState,
    onSkinToneSelect: (String) -> Unit,
    onHairStyleSelect: (String) -> Unit,
    onHairColorSelect: (String) -> Unit,
    onFacialHairSelect: (String) -> Unit,
    onGlassesSelect: (String) -> Unit,
    onBodyBuildSelect: (BodyBuild) -> Unit,
) {
    val colors = KhizanaTheme.colors
    val hairOptions = if (state.gender == Gender.MALE) MaleHairOptions else FemaleHairOptions
    var cameraMode by remember { mutableStateOf(AvatarCameraMode.FULL_BODY) }

    val heightCm = state.heightCmText.toFloatOrNull() ?: if (state.gender == Gender.MALE) 175f else 163f
    val weightKg = state.weightKgText.toFloatOrNull() ?: if (state.gender == Gender.MALE) 72f else 58f
    val avatarState = remember(state.gender, heightCm, weightKg, state.avatarConfig) {
        Avatar3DState(
            gender = state.gender,
            heightCm = heightCm,
            weightKg = weightKg,
            avatarConfig = state.avatarConfig,
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Live 360° 3D Avatar Studio Stage with Dual Camera & 4-Angle Turnaround Bar
        NeoBrutalistCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundBrush = KhizanaPalette.AvatarStageGradient,
            borderColor = colors.border,
            shadowColor = colors.shadow,
            borderWidth = KhizanaShapeTokens.HeavyBorderWidth,
            cornerRadius = 20.dp,
            contentPadding = PaddingValues(0.dp),
        ) {
            Avatar3DStage(
                state = avatarState,
                cameraMode = cameraMode,
                onCameraModeChange = { cameraMode = it },
                showCameraControls = true,
                showAngleQuickBar = true,
                interactive = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(316.dp),
                topStartOverlay = {
                    NeoBrutalistTag(
                        text = state.avatarConfig.bodyBuild.labelAr,
                        tone = NeoBrutalistTagTone.AccentLime,
                        shadowOffset = 2.dp,
                    )
                },
            )
        }

        // Skin Tone Swatches (auto-frames Head Close-Up)
        SwatchSelectorRow(
            title = "درجة لون البشرة",
            hexOptions = SkinToneSwatches,
            selectedHex = state.avatarConfig.skinToneHex,
            onSelect = {
                cameraMode = AvatarCameraMode.HEAD_CLOSE_UP
                onSkinToneSelect(it)
            },
        )

        // Hair Style Chips (auto-frames Head Close-Up)
        OptionChipRow(
            title = if (state.gender == Gender.MALE) "تسريحة الشعر" else "الشعر / الحجاب",
            options = hairOptions,
            selectedId = state.avatarConfig.hairStyleId,
            onSelect = {
                cameraMode = AvatarCameraMode.HEAD_CLOSE_UP
                onHairStyleSelect(it)
            },
        )

        // Hair / Hijab Color Swatches (auto-frames Head Close-Up)
        SwatchSelectorRow(
            title = if (state.avatarConfig.hairStyleId == "hair_hijab_03") "لون الحجاب" else "لون الشعر",
            hexOptions = HairColorSwatches,
            selectedHex = state.avatarConfig.hairColorHex,
            onSelect = {
                cameraMode = AvatarCameraMode.HEAD_CLOSE_UP
                onHairColorSelect(it)
            },
        )

        // Facial Hair (Male only — auto-frames Head Close-Up)
        if (state.gender == Gender.MALE) {
            OptionChipRow(
                title = "اللحية",
                options = FacialHairOptions,
                selectedId = state.avatarConfig.facialHairId,
                onSelect = {
                    cameraMode = AvatarCameraMode.HEAD_CLOSE_UP
                    onFacialHairSelect(it)
                },
            )
        }

        // Glasses (auto-frames Head Close-Up)
        OptionChipRow(
            title = "النظارات",
            options = GlassesOptions,
            selectedId = state.avatarConfig.glassesId,
            onSelect = {
                cameraMode = AvatarCameraMode.HEAD_CLOSE_UP
                onGlassesSelect(it)
            },
        )

        // Body Build fine-tuning (auto-frames Full Body)
        OptionChipRow(
            title = "بنية الجسم",
            options = BodyBuild.entries.map { StyleOption(it.name, it.labelAr) },
            selectedId = state.avatarConfig.bodyBuild.name,
            onSelect = { name ->
                cameraMode = AvatarCameraMode.FULL_BODY
                onBodyBuildSelect(BodyBuild.valueOf(name))
            },
        )
    }
}

@Composable
private fun SwatchSelectorRow(
    title: String,
    hexOptions: List<String>,
    selectedHex: String,
    onSelect: (String) -> Unit,
) {
    val colors = KhizanaTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = colors.textPrimary,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            hexOptions.forEach { hex ->
                val isSelected = hex.equals(selectedHex, ignoreCase = true)
                val fill = remember(hex) { Color(android.graphics.Color.parseColor(hex)) }
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(fill)
                        .border(
                            width = if (isSelected) 3.dp else 2.dp,
                            color = if (isSelected) KhizanaPalette.AcidLime else colors.border,
                            shape = CircleShape,
                        )
                        .clickable { onSelect(hex) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "مختار",
                            tint = KhizanaPalette.ElectricBlueStart,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionChipRow(
    title: String,
    options: List<StyleOption>,
    selectedId: String,
    onSelect: (String) -> Unit,
) {
    val colors = KhizanaTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = colors.textPrimary,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            options.forEach { option ->
                val isSelected = option.id == selectedId
                NeoBrutalistTag(
                    text = option.labelAr,
                    tone = if (isSelected) NeoBrutalistTagTone.AccentLime else NeoBrutalistTagTone.Neutral,
                    shadowOffset = if (isSelected) 3.dp else 0.dp,
                    onClick = { onSelect(option.id) },
                )
            }
        }
    }
}

@Preview(name = "Profile Setup Step 1 Light", showSystemUi = true)
@Composable
private fun ProfileSetupStep1Preview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        KhizanaTheme(darkTheme = false) {
            ProfileSetupScreen(
                state = ProfileSetupUiState(currentStep = 0, displayName = "خليل"),
                onDisplayNameChange = {},
                onGenderSelect = {},
                onFitSelect = {},
                onHeightChange = {},
                onWeightChange = {},
                onRecalculateEstimate = {},
                onMeasurementChange = { _, _ -> },
                onSkinToneSelect = {},
                onHairStyleSelect = {},
                onHairColorSelect = {},
                onFacialHairSelect = {},
                onGlassesSelect = {},
                onBodyBuildSelect = {},
                onNextStep = {},
                onPreviousStep = {},
                onFinish = {},
            )
        }
    }
}

@Preview(name = "Profile Setup Step 3 Dark", showSystemUi = true)
@Composable
private fun ProfileSetupStep3Preview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        KhizanaTheme(darkTheme = true) {
            ProfileSetupScreen(
                state = ProfileSetupUiState(currentStep = 2, displayName = "خليل"),
                onDisplayNameChange = {},
                onGenderSelect = {},
                onFitSelect = {},
                onHeightChange = {},
                onWeightChange = {},
                onRecalculateEstimate = {},
                onMeasurementChange = { _, _ -> },
                onSkinToneSelect = {},
                onHairStyleSelect = {},
                onHairColorSelect = {},
                onFacialHairSelect = {},
                onGlassesSelect = {},
                onBodyBuildSelect = {},
                onNextStep = {},
                onPreviousStep = {},
                onFinish = {},
            )
        }
    }
}
