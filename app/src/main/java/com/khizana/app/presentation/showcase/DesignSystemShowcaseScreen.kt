package com.khizana.app.presentation.showcase

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.khizana.app.BuildConfig
import com.khizana.app.core.designsystem.KhizanaPalette
import com.khizana.app.core.designsystem.KhizanaShapeTokens
import com.khizana.app.core.designsystem.KhizanaTheme
import com.khizana.app.core.designsystem.LatinBrandStyle
import com.khizana.app.core.designsystem.MeasurementNumberStyle
import com.khizana.app.core.designsystem.components.DecorativeStarsLayer
import com.khizana.app.core.designsystem.components.NeoBrutalistButton
import com.khizana.app.core.designsystem.components.NeoBrutalistButtonStyle
import com.khizana.app.core.designsystem.components.NeoBrutalistCard
import com.khizana.app.core.designsystem.components.NeoBrutalistIconButton
import com.khizana.app.core.designsystem.components.NeoBrutalistTag
import com.khizana.app.core.designsystem.components.NeoBrutalistTagTone
import com.khizana.app.core.designsystem.components.NeoBrutalistTextField

private data class SampleGarment(
    val id: Int,
    val title: String,
    val size: String,
    val statusLabel: String,
    val tone: NeoBrutalistTagTone,
    val swatchColor: Color,
)

private val ShowcaseGarments = listOf(
    SampleGarment(
        id = 0,
        title = "قميص أكسفورد",
        size = "M • 94cm",
        statusLabel = "نظيف 96%",
        tone = NeoBrutalistTagTone.Clean,
        swatchColor = KhizanaPalette.ElectricBlueEnd,
    ),
    SampleGarment(
        id = 1,
        title = "جاكيت كحلي",
        size = "M • 102cm",
        statusLabel = "يحتاج غسيل",
        tone = NeoBrutalistTagTone.NeedsWash,
        swatchColor = KhizanaPalette.MidnightSlate,
    ),
    SampleGarment(
        id = 2,
        title = "تيشيرت رياضي",
        size = "S • 90cm",
        statusLabel = "ضيق قليلاً",
        tone = NeoBrutalistTagTone.Worn,
        swatchColor = KhizanaPalette.StatusWornCoral,
    ),
)

/**
 * Phase 1 Live Design System Showcase Screen.
 * Verifies every Neo Brutalism + Material 3 Expressive token, shadow, spring press,
 * RTL Arabic typography, focus shift, and Avatar Stage preview live on the emulator.
 */
@Composable
fun DesignSystemShowcaseScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KhizanaTheme.colors
    var selectedGarmentId by rememberSaveable { mutableIntStateOf(0) }
    var chestCm by rememberSaveable { mutableStateOf("94.0") }
    var shoulderCm by rememberSaveable { mutableStateOf("44.5") }
    var savedOutfitCount by rememberSaveable { mutableIntStateOf(1) }

    val selectedGarment = remember(selectedGarmentId) {
        ShowcaseGarments.first { it.id == selectedGarmentId }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // 1. Header Bar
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
                        text = "Phase 1",
                        tone = NeoBrutalistTagTone.AccentLime,
                        shadowOffset = 2.dp,
                    )
                }
                Text(
                    text = "khizana • neo brutalism + m3 expressive",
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

        // 2. Hero Avatar Stage Preview with DecorativeStarsLayer & Floating Pills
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
                    .height(216.dp),
            ) {
                DecorativeStarsLayer(modifier = Modifier.matchParentSize())

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NeoBrutalistTag(
                            text = "تعديل الشخصية",
                            tone = NeoBrutalistTagTone.Neutral,
                            leadingIcon = Icons.Rounded.FaceRetouchingNatural,
                            shadowOffset = 3.dp,
                            onClick = {},
                        )
                        NeoBrutalistTag(
                            text = "24°C كاجوال",
                            tone = NeoBrutalistTagTone.ElectricBlue,
                            leadingIcon = Icons.Rounded.WbSunny,
                            shadowOffset = 3.dp,
                        )
                    }

                    // Active garment feedback on Avatar Stage
                    AnimatedContent(
                        targetState = selectedGarment,
                        label = "stage_garment_preview",
                    ) { garment ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(garment.swatchColor)
                                    .border(BorderStroke(2.dp, KhizanaPalette.AcidLime), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Checkroom,
                                    contentDescription = garment.title,
                                    tint = KhizanaPalette.PureWhite,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = garment.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = KhizanaPalette.CoolWhite,
                                )
                                Text(
                                    text = "المقاس النشط: ${garment.size}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KhizanaPalette.AcidLime,
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "الإطلالات المحفوظة: $savedOutfitCount",
                            style = MaterialTheme.typography.labelMedium,
                            color = KhizanaPalette.CoolMist,
                        )
                        NeoBrutalistButton(
                            text = "حفظ الإطلالة",
                            onClick = { savedOutfitCount += 1 },
                            style = NeoBrutalistButtonStyle.AccentLime,
                            leadingIcon = Icons.Rounded.AutoAwesome,
                            isPill = true,
                            shadowOffset = 3.dp,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }

        // 3. Interactive Wardrobe Cards (Selection Highlight: #E3FF3B border + #3A4EFB shadow)
        SectionHeading(
            title = "بطاقات الخزانة والتفاعل النابضي",
            subtitle = "انقر على أي قطعة لاختبار التحديد الليموني والظل الأزرق",
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ShowcaseGarments.forEach { garment ->
                val isSelected = garment.id == selectedGarmentId
                NeoBrutalistCard(
                    modifier = Modifier.weight(1f),
                    backgroundColor = if (isSelected) colors.surfaceCard else colors.surfaceMuted,
                    borderColor = if (isSelected) KhizanaPalette.AcidLime else colors.border,
                    shadowColor = if (isSelected) KhizanaPalette.ElectricBlueStart else colors.shadow,
                    borderWidth = if (isSelected) 3.dp else KhizanaShapeTokens.BorderWidth,
                    shadowOffset = if (isSelected) 4.dp else 3.dp,
                    contentPadding = PaddingValues(10.dp),
                    onClick = { selectedGarmentId = garment.id },
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(garment.swatchColor)
                                .border(2.dp, KhizanaPalette.CoolBlack, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Checkroom,
                                contentDescription = garment.title,
                                tint = KhizanaPalette.PureWhite,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Text(
                            text = garment.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textPrimary,
                            maxLines = 1,
                        )
                        NeoBrutalistTag(
                            text = garment.statusLabel,
                            tone = garment.tone,
                            shadowOffset = 0.dp,
                        )
                    }
                }
            }
        }

        // 4. Tactile Buttons Showcase
        SectionHeading(
            title = "الأزرار التفاعلية والشارات",
            subtitle = "اضغط مطولاً لملاحظة الانضغاط الميكانيكي بفيزياء M3 Expressive",
        )
        NeoBrutalistButton(
            text = "مقارنة مقاس قطعة أثناء التسوق",
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
            style = NeoBrutalistButtonStyle.PrimaryGradient,
            leadingIcon = Icons.Rounded.Straighten,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NeoBrutalistButton(
                text = "تطابق مثالي",
                onClick = {},
                modifier = Modifier.weight(1f),
                style = NeoBrutalistButtonStyle.AccentLime,
                leadingIcon = Icons.Rounded.CheckCircle,
            )
            NeoBrutalistButton(
                text = "سلة الغسيل",
                onClick = {},
                modifier = Modifier.weight(1f),
                style = NeoBrutalistButtonStyle.Surface,
                leadingIcon = Icons.Rounded.LocalLaundryService,
            )
        }

        // 5. Smart Measurement TextFields (cm + focus shadow shift)
        SectionHeading(
            title = "حقول المقاسات بالسنتيمتر (cm)",
            subtitle = "يتغير لون الظل الصلب تلقائياً عند التركيز على الحقل",
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NeoBrutalistTextField(
                value = chestCm,
                onValueChange = { chestCm = it },
                modifier = Modifier.weight(1f),
                label = "محيط الصدر",
                placeholder = "94.0",
                unitSuffix = "cm",
                numericEmphasis = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            NeoBrutalistTextField(
                value = shoulderCm,
                onValueChange = { shoulderCm = it },
                modifier = Modifier.weight(1f),
                label = "عرض الأكتاف",
                placeholder = "44.5",
                unitSuffix = "cm",
                numericEmphasis = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
        }

        // 6. Brand Palette Swatch Strip & Environment Info Card (Shadowless secondary info card)
        SectionHeading(
            title = "لوحة الألوان وحالة التأسيس",
            subtitle = "تباين بصري مريح عبر البطاقات الثانوية بدون ظل",
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PaletteChip("#3A4EFB", KhizanaPalette.ElectricBlueStart, KhizanaPalette.PureWhite, Modifier.weight(1f))
            PaletteChip("#33A4FA", KhizanaPalette.ElectricBlueEnd, KhizanaPalette.CoolBlack, Modifier.weight(1f))
            PaletteChip("#E3FF3B", KhizanaPalette.AcidLime, KhizanaPalette.CoolBlack, Modifier.weight(1f))
            PaletteChip("#252943", KhizanaPalette.MidnightSlate, KhizanaPalette.CoolWhite, Modifier.weight(1f))
        }

        NeoBrutalistCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = colors.surfaceMuted,
            shadowOffset = 0.dp, // Selective shadow rule: secondary info cards rely on crisp 2.dp border only
            contentPadding = PaddingValues(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "جاهزية البنية التحتية",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MeasurementNumberStyle.copy(fontSize = MaterialTheme.typography.labelLarge.fontSize),
                        color = KhizanaPalette.ElectricBlueStart,
                    )
                }
                Text(
                    text = "GitHub Updater: ${BuildConfig.GITHUB_OWNER}/${BuildConfig.GITHUB_REPO}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                Text(
                    text = "Firestore Offline Cache: 100 MB • M3 Expressive 1.5.0 • HotSwan Ready",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun SectionHeading(
    title: String,
    subtitle: String,
) {
    val colors = KhizanaTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
    }
}

@Composable
private fun PaletteChip(
    hex: String,
    fillColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    val shape = remember { RoundedCornerShape(12.dp) }
    Box(
        modifier = modifier
            .height(46.dp)
            .clip(shape)
            .background(fillColor)
            .border(BorderStroke(KhizanaShapeTokens.BorderWidth, KhizanaTheme.colors.border), shape),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = hex,
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
            )
        }
    }
}

@Preview(name = "Showcase Light RTL", showSystemUi = true)
@Composable
private fun DesignSystemShowcaseLightPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        KhizanaTheme(darkTheme = false) {
            DesignSystemShowcaseScreen(isDarkTheme = false, onToggleTheme = {})
        }
    }
}

@Preview(name = "Showcase Dark RTL", showSystemUi = true)
@Composable
private fun DesignSystemShowcaseDarkPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        KhizanaTheme(darkTheme = true) {
            DesignSystemShowcaseScreen(isDarkTheme = true, onToggleTheme = {})
        }
    }
}
