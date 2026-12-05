package com.khizana.app.presentation.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khizana.app.core.designsystem.KhizanaPalette
import com.khizana.app.core.designsystem.KhizanaShapeTokens
import com.khizana.app.core.designsystem.KhizanaTheme
import com.khizana.app.core.designsystem.LatinBrandStyle
import com.khizana.app.core.designsystem.components.DecorativeStarsLayer
import com.khizana.app.core.designsystem.components.NeoBrutalistButton
import com.khizana.app.core.designsystem.components.NeoBrutalistButtonStyle
import com.khizana.app.core.designsystem.components.NeoBrutalistCard
import com.khizana.app.core.designsystem.components.NeoBrutalistIconButton
import com.khizana.app.core.designsystem.components.NeoBrutalistTag
import com.khizana.app.core.designsystem.components.NeoBrutalistTagTone
import com.khizana.app.domain.model.AvatarConfig
import com.khizana.app.domain.model.BodyBuild
import com.khizana.app.domain.model.Gender
import com.khizana.app.presentation.onboarding.components.StarterAvatarPreview

@Composable
fun LoginRoute(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LoginScreen(
        state = uiState,
        isDarkTheme = isDarkTheme,
        onToggleTheme = onToggleTheme,
        onGoogleSignInClick = { viewModel.onGoogleSignInClick(context) },
        onContinueAsGuestClick = viewModel::onContinueAsGuestClick,
        onDismissError = viewModel::onDismissError,
    )
}

@Composable
fun LoginScreen(
    state: LoginUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onGoogleSignInClick: () -> Unit,
    onContinueAsGuestClick: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KhizanaTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "خزانة",
                        style = MaterialTheme.typography.displayMedium,
                        color = colors.textPrimary,
                    )
                    NeoBrutalistTag(
                        text = "AI Fit",
                        tone = NeoBrutalistTagTone.AccentLime,
                        shadowOffset = 2.dp,
                    )
                }
                Text(
                    text = "khizana • smart wardrobe & fit",
                    style = LatinBrandStyle,
                    color = colors.textSecondary,
                )
            }

            NeoBrutalistIconButton(
                icon = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = if (isDarkTheme) "الوضع الفاتح" else "الوضع الداكن",
                onClick = onToggleTheme,
                backgroundColor = if (isDarkTheme) KhizanaPalette.AcidLime else KhizanaPalette.MidnightSlate,
                iconTint = if (isDarkTheme) KhizanaPalette.CoolBlack else KhizanaPalette.AcidLime,
            )
        }

        // Hero Midnight Stage with Stylized Avatar + Decorative Stars
        NeoBrutalistCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundBrush = KhizanaPalette.AvatarStageGradient,
            borderColor = colors.border,
            shadowColor = colors.shadow,
            borderWidth = KhizanaShapeTokens.HeavyBorderWidth,
            cornerRadius = 20.dp,
            contentPadding = PaddingValues(0.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
            ) {
                DecorativeStarsLayer(modifier = Modifier.matchParentSize())

                StarterAvatarPreview(
                    gender = Gender.MALE,
                    avatarConfig = AvatarConfig(
                        skinToneHex = "#E0AC69",
                        hairStyleId = "hair_short_01",
                        facialHairId = "beard_trimmed_01",
                        glassesId = "sunglasses_lime",
                        bodyBuild = BodyBuild.ATHLETIC,
                    ),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .height(242.dp),
                )

                NeoBrutalistTag(
                    text = "مقاسات cm دقيقة",
                    tone = NeoBrutalistTagTone.AccentLime,
                    leadingIcon = Icons.Rounded.Straighten,
                    shadowOffset = 3.dp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp),
                )

                NeoBrutalistTag(
                    text = "تنسيق ذكي",
                    tone = NeoBrutalistTagTone.ElectricBlue,
                    leadingIcon = Icons.Rounded.AutoAwesome,
                    shadowOffset = 3.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(14.dp),
                )
            }
        }

        // Welcome Copy
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "خزانتك ومقاساتك الذكية في جيبك",
                style = MaterialTheme.typography.headlineLarge,
                color = colors.textPrimary,
            )
            Text(
                text = "ابنِ شخصيتك التفاعلية، احفظ قياسات جسمك بالسنتيمتر، وقارن مقاس أي قطعة داخل المتاجر حتى بدون إنترنت.",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textSecondary,
            )
        }

        // Error Banner (if Google Sign-In failed / no account on device)
        AnimatedVisibility(visible = state.errorMessage != null) {
            NeoBrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = KhizanaPalette.StatusWornCoral,
                borderColor = KhizanaPalette.CoolBlack,
                shadowOffset = 3.dp,
                contentPadding = PaddingValues(14.dp),
                onClick = onDismissError,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = KhizanaPalette.PureWhite,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = state.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = KhizanaPalette.PureWhite,
                    )
                }
            }
        }

        // Primary Actions
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NeoBrutalistButton(
                text = if (state.isSigningInWithGoogle) "جاري الاتصال بحساب جوجل..." else "تسجيل الدخول بحساب جوجل",
                onClick = onGoogleSignInClick,
                modifier = Modifier.fillMaxWidth(),
                style = NeoBrutalistButtonStyle.PrimaryGradient,
                leadingIcon = Icons.Rounded.AccountCircle,
                enabled = !state.isBusy,
            )

            NeoBrutalistButton(
                text = if (state.isEnteringGuest) "جاري تهيئة الجلسة المحلية..." else "الدخول كضيف محلي (بدون حساب)",
                onClick = onContinueAsGuestClick,
                modifier = Modifier.fillMaxWidth(),
                style = NeoBrutalistButtonStyle.Surface,
                leadingIcon = Icons.Rounded.PersonOutline,
                enabled = !state.isBusy,
            )
        }

        // Offline-First Assurance Secondary Card (no shadow per Neo-Brutalist hierarchy)
        NeoBrutalistCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = colors.surfaceMuted,
            shadowOffset = 0.dp,
            contentPadding = PaddingValues(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudOff,
                    contentDescription = null,
                    tint = KhizanaPalette.ElectricBlueStart,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "يعمل بدون إنترنت أولاً: تُحفظ مقاساتك وخزانتك محلياً وتتم المزامنة تلقائياً مع سحابة Firebase فور توفر الشبكة.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Preview(name = "Login Light RTL", showSystemUi = true)
@Composable
private fun LoginScreenLightPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        KhizanaTheme(darkTheme = false) {
            LoginScreen(
                state = LoginUiState(),
                isDarkTheme = false,
                onToggleTheme = {},
                onGoogleSignInClick = {},
                onContinueAsGuestClick = {},
                onDismissError = {},
            )
        }
    }
}

@Preview(name = "Login Dark RTL", showSystemUi = true)
@Composable
private fun LoginScreenDarkPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        KhizanaTheme(darkTheme = true) {
            LoginScreen(
                state = LoginUiState(),
                isDarkTheme = true,
                onToggleTheme = {},
                onGoogleSignInClick = {},
                onContinueAsGuestClick = {},
                onDismissError = {},
            )
        }
    }
}
