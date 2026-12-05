package com.khizana.app.presentation.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsRoute(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onNavigateBack: () -> Unit,
    onOpenAvatarEditor: () -> Unit,
    onEditMeasurements: () -> Unit,
    onSignOut: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsScreen(
        state = uiState,
        isDarkTheme = isDarkTheme,
        onToggleTheme = onToggleTheme,
        onBack = onNavigateBack,
        onOpenAvatarEditor = onOpenAvatarEditor,
        onEditMeasurements = onEditMeasurements,
        onToggleLaundryNotifications = viewModel::onToggleLaundryNotifications,
        onToggleAutoUpdateCheck = viewModel::onToggleAutoUpdateCheck,
        onExportBackup = viewModel::onExportBackup,
        onImportBackup = viewModel::onImportBackup,
        onCheckForUpdates = viewModel::onCheckForUpdates,
        onDownloadAndInstallUpdate = viewModel::onDownloadAndInstallUpdate,
        onDismissFeedback = viewModel::onDismissFeedback,
        onSignOut = onSignOut,
    )
}

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onBack: () -> Unit,
    onOpenAvatarEditor: () -> Unit,
    onEditMeasurements: () -> Unit,
    onToggleLaundryNotifications: (Boolean) -> Unit,
    onToggleAutoUpdateCheck: (Boolean) -> Unit,
    onExportBackup: (android.net.Uri) -> Unit,
    onImportBackup: (android.net.Uri) -> Unit,
    onCheckForUpdates: () -> Unit,
    onDownloadAndInstallUpdate: () -> Unit,
    onDismissFeedback: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KhizanaTheme.colors
    var showSignOutConfirm by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri -> if (uri != null) onExportBackup(uri) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri -> if (uri != null) onImportBackup(uri) }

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
                    text = "الإعدادات والنسخ الاحتياطي",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.textPrimary,
                )
                Text(
                    text = "إدارة حسابك ومظهر التطبيق والنسخ الاحتياطية والتحديثات",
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

            // 1. Account & Identity Card
            NeoBrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundBrush = KhizanaPalette.AvatarStageGradient,
                borderWidth = KhizanaShapeTokens.HeavyBorderWidth,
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.profile.displayName.ifBlank { "صاحب الخزانة" },
                                style = MaterialTheme.typography.titleLarge,
                                color = KhizanaPalette.CoolWhite,
                            )
                            Text(
                                text = if (state.isGuest) "حساب محلي على الجهاز" else state.profile.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = KhizanaPalette.CoolMist,
                            )
                        }
                        NeoBrutalistTag(
                            text = if (state.isGuest) "محلي" else "متزامن سحابياً",
                            tone = if (state.isGuest) NeoBrutalistTagTone.Neutral else NeoBrutalistTagTone.Clean,
                            leadingIcon = if (state.isGuest) Icons.Rounded.CloudOff else Icons.Rounded.CloudDone,
                            shadowOffset = 0.dp,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        NeoBrutalistButton(
                            text = "تخصيص الشخصية",
                            onClick = onOpenAvatarEditor,
                            style = NeoBrutalistButtonStyle.AccentLime,
                            leadingIcon = Icons.Rounded.FaceRetouchingNatural,
                            modifier = Modifier.weight(1f),
                            shadowOffset = 3.dp,
                        )
                        NeoBrutalistButton(
                            text = "تعديل المقاسات",
                            onClick = onEditMeasurements,
                            style = NeoBrutalistButtonStyle.Surface,
                            leadingIcon = Icons.Rounded.Edit,
                            modifier = Modifier.weight(1f),
                            shadowOffset = 3.dp,
                        )
                    }
                }
            }

            // 2. Appearance & Notifications Card
            NeoBrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = colors.surfaceCard,
                shadowOffset = 3.dp,
                cornerRadius = 16.dp,
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "المظهر والتنبيهات",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                    )

                    SettingsToggleRow(
                        title = if (isDarkTheme) "الوضع الداكن مفعل" else "الوضع الفاتح مفعل",
                        subtitle = "تبديل مظهر الألوان في كامل التطبيق",
                        checked = isDarkTheme,
                        onCheckedChange = { onToggleTheme() },
                        leadingIcon = if (isDarkTheme) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                    )

                    SettingsToggleRow(
                        title = "تنبيهات الغسيل الذكي",
                        subtitle = "إشعار تلقائي عند تجمع 3 قطع متوافقة للغسيل",
                        checked = state.laundryNotificationsEnabled,
                        onCheckedChange = onToggleLaundryNotifications,
                    )

                    SettingsToggleRow(
                        title = "الفحص التلقائي للتحديثات",
                        subtitle = "التحقق الصامت يومياً من توفر إصدار أحدث",
                        checked = state.autoUpdateCheckEnabled,
                        onCheckedChange = onToggleAutoUpdateCheck,
                    )
                }
            }

            // 3. Backup & Restore Card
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "النسخ الاحتياطي والاستعادة",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "خزانتك الحالية: ${state.garmentsCount} قطعة • ${state.outfitsCount} إطلالة محفوظة",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                        if (state.isBackupBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                        }
                    }

                    Text(
                        text = "احفظ نسخة كاملة من ملفك ومقاساتك وملابسك وإطلالاتك على جهازك أو في حسابك السحابي لاستعادتها في أي وقت.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        NeoBrutalistButton(
                            text = "تصدير نسخة",
                            onClick = {
                                val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                                exportLauncher.launch("khizana_backup_$stamp.json")
                            },
                            style = NeoBrutalistButtonStyle.PrimaryGradient,
                            leadingIcon = Icons.Rounded.Backup,
                            enabled = !state.isBackupBusy,
                            modifier = Modifier.weight(1f),
                            shadowOffset = 3.dp,
                        )
                        NeoBrutalistButton(
                            text = "استعادة نسخة",
                            onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                            style = NeoBrutalistButtonStyle.Surface,
                            leadingIcon = Icons.Rounded.Restore,
                            enabled = !state.isBackupBusy,
                            modifier = Modifier.weight(1f),
                            shadowOffset = 3.dp,
                        )
                    }
                }
            }

            // 4. App Updates Section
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
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = null,
                                tint = KhizanaPalette.ElectricBlueStart,
                            )
                            Text(
                                text = "تحديثات التطبيق",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            NeoBrutalistTag(
                                text = "v${state.currentVersionName} (${state.currentVersionCode})",
                                tone = NeoBrutalistTagTone.Neutral,
                                shadowOffset = 0.dp,
                            )
                        }
                    }

                    // Prominent Acid Lime Card whenever a newer release is available
                    state.availableUpdate?.let { update ->
                        NeoBrutalistCard(
                            modifier = Modifier.fillMaxWidth(),
                            backgroundColor = KhizanaPalette.AcidLime,
                            borderColor = KhizanaPalette.CoolBlack,
                            shadowOffset = 4.dp,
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
                                        text = "إصدار جديد متوفر: ${update.versionName}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = KhizanaPalette.CoolBlack,
                                    )
                                    if (update.publishedAt.isNotBlank()) {
                                        Text(
                                            text = update.publishedAt,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = KhizanaPalette.CoolBlack.copy(alpha = 0.8f),
                                        )
                                    }
                                }

                                Text(
                                    text = update.changelog,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KhizanaPalette.CoolBlack,
                                )

                                state.downloadProgressPct?.let { pct ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(12.dp)
                                                .clip(CircleShape)
                                                .background(KhizanaPalette.PureWhite)
                                                .border(2.dp, KhizanaPalette.CoolBlack, CircleShape),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .fillMaxWidth((pct / 100f).coerceIn(0.05f, 1f))
                                                    .clip(CircleShape)
                                                    .background(KhizanaPalette.ElectricBlueStart),
                                            )
                                        }
                                        Text(
                                            text = "جاري تحميل التحديث... $pct%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = KhizanaPalette.CoolBlack,
                                        )
                                    }
                                }

                                NeoBrutalistButton(
                                    text = if (state.downloadProgressPct != null) {
                                        "جاري التحميل..."
                                    } else {
                                        "تحميل وتثبيت التحديث الآن"
                                    },
                                    onClick = onDownloadAndInstallUpdate,
                                    style = NeoBrutalistButtonStyle.PrimaryGradient,
                                    leadingIcon = Icons.Rounded.Download,
                                    enabled = state.downloadProgressPct == null,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }

                    if (!state.updateStatusMessageAr.isNullOrBlank()) {
                        Text(
                            text = state.updateStatusMessageAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }

                    NeoBrutalistButton(
                        text = if (state.isCheckingUpdate) "جاري التحقق من التحديثات..." else "التحقق من وجود تحديثات",
                        onClick = onCheckForUpdates,
                        style = NeoBrutalistButtonStyle.Surface,
                        leadingIcon = Icons.Rounded.SystemUpdate,
                        enabled = !state.isCheckingUpdate && state.downloadProgressPct == null,
                        modifier = Modifier.fillMaxWidth(),
                        shadowOffset = 3.dp,
                    )
                }
            }

            // 5. Sign Out Button
            NeoBrutalistButton(
                text = "تسجيل الخروج",
                onClick = { showSignOutConfirm = true },
                style = NeoBrutalistButtonStyle.Surface,
                leadingIcon = Icons.AutoMirrored.Rounded.Logout,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    if (showSignOutConfirm) {
        Dialog(onDismissRequest = { showSignOutConfirm = false }) {
            NeoBrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = colors.surfaceCard,
                shadowOffset = 4.dp,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(18.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "تسجيل الخروج من خزانة؟",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = if (state.isGuest) {
                            "بياناتك المحلية ستبقى محفوظة على الجهاز، ويمكنك العودة في أي وقت."
                        } else {
                            "بيانات خزانتك ومقاساتك متزامنة وآمنة، ويمكنك تسجيل الدخول مجدداً متى شئت."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        NeoBrutalistButton(
                            text = "تأكيد الخروج",
                            onClick = {
                                showSignOutConfirm = false
                                onSignOut()
                            },
                            style = NeoBrutalistButtonStyle.AccentLime,
                            modifier = Modifier.weight(1f),
                        )
                        NeoBrutalistButton(
                            text = "إلغاء",
                            onClick = { showSignOutConfirm = false },
                            style = NeoBrutalistButtonStyle.Surface,
                            modifier = Modifier.weight(0.75f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    val colors = KhizanaTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column {
                Text(text = title, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = KhizanaPalette.CoolBlack,
                checkedTrackColor = KhizanaPalette.AcidLime,
                checkedBorderColor = KhizanaPalette.CoolBlack,
                uncheckedThumbColor = colors.textPrimary,
                uncheckedTrackColor = colors.surfaceMuted,
                uncheckedBorderColor = colors.border,
            ),
        )
    }
}
