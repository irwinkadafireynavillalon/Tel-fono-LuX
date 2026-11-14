package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TextFormat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AntiTrackingState
import com.example.model.AppThemeMode
import com.example.model.KdfThemePreset
import com.example.model.AudioCodec
import com.example.model.AutoRecordRule
import com.example.model.BackgroundStyle
import com.example.model.BorderRadiusPreference
import com.example.model.BorderStyle
import com.example.model.BorderThicknessPreference
import com.example.model.DeviceBrand
import com.example.model.EngineeringTelemetry
import com.example.model.FontSizeScale
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.ui.draw.blur
import coil.compose.AsyncImage
import com.example.model.AudioPrivacyProfile
import com.example.model.BackgroundOverlayTint
import com.example.model.BackgroundScaleMode
import com.example.model.ContextualRuleProfile
import com.example.model.HapticPatternMode
import com.example.model.KdfCipherAlgorithm
import com.example.model.RecordingAudioFormat
import com.example.model.SettingsSubScreen
import com.example.model.SuperResolutionMode
import com.example.model.TypographyPreference
import com.example.model.VisualHardwareState
import com.example.model.WifiCallingMode
import com.example.ui.theme.KdfGold
import com.example.ui.theme.KdfGoldLight
import com.example.ui.theme.KdfGreen
import com.example.ui.theme.KdfSilver
import com.example.ui.theme.KdfSilverDark
import com.example.ui.theme.kdfAccentGold
import com.example.ui.theme.kdfAccentSilver
import com.example.ui.theme.kdfCardBackground
import com.example.ui.theme.kdfCardBorder
import com.example.ui.theme.kdfInputBackground
import com.example.ui.theme.kdfSubtitleColor
import com.example.ui.theme.kdfTextColor

@Composable
fun SettingsScreen(
    currentSubScreen: SettingsSubScreen = SettingsSubScreen.HUB,
    onNavigateSubScreen: (SettingsSubScreen) -> Unit = {},
    currentThemePreset: KdfThemePreset = KdfThemePreset.ORO_OBSIDIANA,
    appThemeMode: AppThemeMode,
    backgroundStyle: BackgroundStyle,
    borderStyle: BorderStyle,
    borderRadius: BorderRadiusPreference,
    borderThickness: BorderThicknessPreference,
    typographyPreference: TypographyPreference,
    fontSizeScale: FontSizeScale,
    isWifiCallingEnabled: Boolean,
    wifiCallingMode: WifiCallingMode,
    isWifiRoamingEnabled: Boolean,
    activeCodec: AudioCodec,
    autoRecordRule: AutoRecordRule,
    recordingFormat: RecordingAudioFormat,
    isLegalBeepEnabled: Boolean,
    storageLimitGb: Int,
    isSpamShieldEnabled: Boolean,
    isBiometricLockEnabled: Boolean,
    isCallerIdMasked: Boolean,
    isNpuPowerSaveMode: Boolean,
    telemetry: EngineeringTelemetry,
    antiTrackingState: AntiTrackingState = AntiTrackingState(),
    onAntiTrackingMasterToggled: (Boolean) -> Unit = {},
    onImsiCatcherDefenseToggled: (Boolean) -> Unit = {},
    onSilentSmsBlockerToggled: (Boolean) -> Unit = {},
    onWifiMacRandomizationToggled: (Boolean) -> Unit = {},
    onCellTowerMaskingToggled: (Boolean) -> Unit = {},
    onSs7FirewallToggled: (Boolean) -> Unit = {},
    onRunAntiTrackingAudit: () -> Unit = {},
    isDeveloperModeEnabled: Boolean = false,
    selectedDeviceBrand: DeviceBrand = DeviceBrand.MOTOROLA,
    onDeveloperModeToggled: (Boolean) -> Unit = {},
    onOpenHiddenCodes: () -> Unit = {},
    onVersionHeaderTapped: () -> Unit = {},
    onThemePresetChanged: (KdfThemePreset) -> Unit = {},
    onThemeModeChanged: (AppThemeMode) -> Unit,
    onBackgroundStyleChanged: (BackgroundStyle) -> Unit,
    onBorderStyleChanged: (BorderStyle) -> Unit,
    onBorderRadiusChanged: (BorderRadiusPreference) -> Unit,
    onBorderThicknessChanged: (BorderThicknessPreference) -> Unit,
    onTypographyChanged: (TypographyPreference) -> Unit,
    onFontSizeChanged: (FontSizeScale) -> Unit,
    onWifiCallingToggled: (Boolean) -> Unit,
    onWifiCallingModeChanged: (WifiCallingMode) -> Unit,
    onWifiRoamingToggled: (Boolean) -> Unit,
    onCodecChanged: (AudioCodec) -> Unit,
    onAutoRecordRuleChanged: (AutoRecordRule) -> Unit,
    onRecordingFormatChanged: (RecordingAudioFormat) -> Unit,
    onLegalBeepToggled: (Boolean) -> Unit,
    onStorageLimitChanged: (Int) -> Unit,
    onSpamShieldToggled: (Boolean) -> Unit,
    onBiometricLockToggled: (Boolean) -> Unit,
    onCallerIdMaskedToggled: (Boolean) -> Unit,
    onNpuPowerSaveToggled: (Boolean) -> Unit,
    onRunTelemetryTest: () -> Unit,
    // Rotación de Cifrado, Privacidad de Audio IA & Háptica Heráldica
    activeCipherAlgorithm: KdfCipherAlgorithm = KdfCipherAlgorithm.AES_256_GCM,
    activeKeyFingerprint: String = "A0:F4:9C:2E:7B:11",
    keyRotationGeneration: Int = 1,
    onRotateEncryptionCipher: (String, KdfCipherAlgorithm) -> Unit = { _, _ -> },
    isAudioPrivacyEnabled: Boolean = true,
    audioPrivacyProfile: AudioPrivacyProfile = AudioPrivacyProfile.IMPERIAL_38DB,
    onAudioPrivacyToggled: (Boolean) -> Unit = {},
    onAudioPrivacyProfileChanged: (AudioPrivacyProfile) -> Unit = {},
    hapticPatternMode: HapticPatternMode = HapticPatternMode.HERALDIC_ROYAL,
    onHapticPatternModeChanged: (HapticPatternMode) -> Unit = {},
    customBackgroundUri: String? = "kdf_imperial_png",
    backgroundDimAlpha: Float = 0.62f,
    backgroundBlurDp: Float = 0f,
    backgroundScaleMode: BackgroundScaleMode = BackgroundScaleMode.CROP,
    backgroundOverlayTint: BackgroundOverlayTint = BackgroundOverlayTint.OBSIDIAN_DARK,
    onCustomBackgroundUriChanged: (String?) -> Unit = {},
    onBackgroundDimAlphaChanged: (Float) -> Unit = {},
    onBackgroundBlurDpChanged: (Float) -> Unit = {},
    onBackgroundScaleModeChanged: (BackgroundScaleMode) -> Unit = {},
    onBackgroundOverlayTintChanged: (BackgroundOverlayTint) -> Unit = {},
    onResetBackgroundAdjustments: () -> Unit = {},
    visualHardwareState: VisualHardwareState = VisualHardwareState(),
    onSuperResolutionModeChanged: (SuperResolutionMode) -> Unit = {},
    onHardwareGpuAccelerationToggled: (Boolean) -> Unit = {},
    onComputationalHdrToggled: (Boolean) -> Unit = {},
    onIspSharpnessChanged: (Float) -> Unit = {},
    onHdrBoostChanged: (Float) -> Unit = {},
    onContextualProfileChanged: (ContextualRuleProfile) -> Unit = {},
    onContextualAutomationToggled: (Boolean) -> Unit = {},
    onSyncContextualSensors: () -> Unit = {},
    defaultRingtone: String = "Oro Imperial KDF",
    onDefaultRingtoneChanged: (String) -> Unit = {},
    onPreviewRingtone: (String) -> Unit = {},
    onSimulateIncomingCall: () -> Unit = {},
    simHardwareStatus: com.example.model.SimHardwareStatus = com.example.model.SimHardwareStatus(),
    onSelectSimLine: (com.example.model.PreferredSimLine) -> Unit = {},
    onRescanSimHardware: () -> Unit = {},
    localEngines: List<com.example.util.LocalEngineStatus> = emptyList(),
    onCheckLocalEngines: () -> Unit = {}
) {
    val isDark = appThemeMode == AppThemeMode.DARK
    var showTechSpecModal by remember { mutableStateOf(false) }

    if (showTechSpecModal) {
        TechSpecModal(
            telemetry = telemetry,
            onDismiss = { showTechSpecModal = false },
            onRunDiagnostic = onRunTelemetryTest
        )
    }

    // Handle Back Press inside Settings sub-screens
    BackHandler(enabled = currentSubScreen != SettingsSubScreen.HUB) {
        onNavigateSubScreen(SettingsSubScreen.HUB)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        // Top Navigation Header if in sub-screen
        if (currentSubScreen != SettingsSubScreen.HUB) {
            SubScreenTopHeader(
                title = currentSubScreen.title,
                isDark = isDark,
                onBack = { onNavigateSubScreen(SettingsSubScreen.HUB) }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            when (currentSubScreen) {
                SettingsSubScreen.HUB -> {
                    SettingsHubView(
                        isDark = isDark,
                        appThemeMode = appThemeMode,
                        currentThemePreset = currentThemePreset,
                        backgroundStyle = backgroundStyle,
                        isDeveloperModeEnabled = isDeveloperModeEnabled,
                        selectedDeviceBrand = selectedDeviceBrand,
                        isAntiTrackingActive = antiTrackingState.isAntiTrackingMasterEnabled,
                        isNpuPowerSave = isNpuPowerSaveMode,
                        defaultRingtone = defaultRingtone,
                        onDefaultRingtoneChanged = onDefaultRingtoneChanged,
                        onPreviewRingtone = onPreviewRingtone,
                        onSimulateIncomingCall = onSimulateIncomingCall,
                        simHardwareStatus = simHardwareStatus,
                        onSelectSimLine = onSelectSimLine,
                        onRescanSimHardware = onRescanSimHardware,
                        localEngines = localEngines,
                        onCheckLocalEngines = onCheckLocalEngines,
                        onNavigate = onNavigateSubScreen,
                        onOpenTechSpec = { showTechSpecModal = true },
                        onVersionTapped = onVersionHeaderTapped
                    )
                }

                SettingsSubScreen.BACKGROUND_IMAGE_ADJUST -> {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        BackgroundImageAdjustmentPanel(
                            isDark = isDark,
                            backgroundStyle = backgroundStyle,
                            customBackgroundUri = customBackgroundUri,
                            backgroundDimAlpha = backgroundDimAlpha,
                            backgroundBlurDp = backgroundBlurDp,
                            backgroundScaleMode = backgroundScaleMode,
                            backgroundOverlayTint = backgroundOverlayTint,
                            onBackgroundStyleChanged = onBackgroundStyleChanged,
                            onCustomBackgroundUriChanged = onCustomBackgroundUriChanged,
                            onBackgroundDimAlphaChanged = onBackgroundDimAlphaChanged,
                            onBackgroundBlurDpChanged = onBackgroundBlurDpChanged,
                            onBackgroundScaleModeChanged = onBackgroundScaleModeChanged,
                            onBackgroundOverlayTintChanged = onBackgroundOverlayTintChanged,
                            onResetBackgroundAdjustments = onResetBackgroundAdjustments
                        )
                        VisualEngineSmartContextScreen(
                            isDark = isDark,
                            visualHardwareState = visualHardwareState,
                            customBackgroundUri = customBackgroundUri,
                            onSuperResolutionModeChanged = onSuperResolutionModeChanged,
                            onHardwareGpuAccelerationToggled = onHardwareGpuAccelerationToggled,
                            onComputationalHdrToggled = onComputationalHdrToggled,
                            onIspSharpnessChanged = onIspSharpnessChanged,
                            onHdrBoostChanged = onHdrBoostChanged,
                            onContextualProfileChanged = onContextualProfileChanged,
                            onContextualAutomationToggled = onContextualAutomationToggled,
                            onSyncSensors = onSyncContextualSensors
                        )
                    }
                }

                SettingsSubScreen.VISUAL_ENGINE_SMART_CONTEXT -> {
                    VisualEngineSmartContextScreen(
                        isDark = isDark,
                        visualHardwareState = visualHardwareState,
                        customBackgroundUri = customBackgroundUri,
                        onSuperResolutionModeChanged = onSuperResolutionModeChanged,
                        onHardwareGpuAccelerationToggled = onHardwareGpuAccelerationToggled,
                        onComputationalHdrToggled = onComputationalHdrToggled,
                        onIspSharpnessChanged = onIspSharpnessChanged,
                        onHdrBoostChanged = onHdrBoostChanged,
                        onContextualProfileChanged = onContextualProfileChanged,
                        onContextualAutomationToggled = onContextualAutomationToggled,
                        onSyncSensors = onSyncContextualSensors
                    )
                }

                SettingsSubScreen.THEME_APPEARANCE -> {
                    ThemeAppearanceSubScreen(
                        isDark = isDark,
                        appThemeMode = appThemeMode,
                        currentThemePreset = currentThemePreset,
                        backgroundStyle = backgroundStyle,
                        borderStyle = borderStyle,
                        borderRadius = borderRadius,
                        borderThickness = borderThickness,
                        typographyPreference = typographyPreference,
                        fontSizeScale = fontSizeScale,
                        customBackgroundUri = customBackgroundUri,
                        backgroundDimAlpha = backgroundDimAlpha,
                        backgroundBlurDp = backgroundBlurDp,
                        backgroundScaleMode = backgroundScaleMode,
                        backgroundOverlayTint = backgroundOverlayTint,
                        onThemePresetChanged = onThemePresetChanged,
                        onThemeModeChanged = onThemeModeChanged,
                        onBackgroundStyleChanged = onBackgroundStyleChanged,
                        onBorderStyleChanged = onBorderStyleChanged,
                        onBorderRadiusChanged = onBorderRadiusChanged,
                        onBorderThicknessChanged = onBorderThicknessChanged,
                        onTypographyChanged = onTypographyChanged,
                        onFontSizeChanged = onFontSizeChanged,
                        onCustomBackgroundUriChanged = onCustomBackgroundUriChanged,
                        onBackgroundDimAlphaChanged = onBackgroundDimAlphaChanged,
                        onBackgroundBlurDpChanged = onBackgroundBlurDpChanged,
                        onBackgroundScaleModeChanged = onBackgroundScaleModeChanged,
                        onBackgroundOverlayTintChanged = onBackgroundOverlayTintChanged,
                        onResetBackgroundAdjustments = onResetBackgroundAdjustments
                    )
                }

                SettingsSubScreen.ANTI_TRACKING -> {
                    AntiTrackingSubScreen(
                        isDark = isDark,
                        antiTrackingState = antiTrackingState,
                        onAntiTrackingMasterToggled = onAntiTrackingMasterToggled,
                        onImsiCatcherDefenseToggled = onImsiCatcherDefenseToggled,
                        onSilentSmsBlockerToggled = onSilentSmsBlockerToggled,
                        onWifiMacRandomizationToggled = onWifiMacRandomizationToggled,
                        onCellTowerMaskingToggled = onCellTowerMaskingToggled,
                        onSs7FirewallToggled = onSs7FirewallToggled,
                        onRunAntiTrackingAudit = onRunAntiTrackingAudit
                    )
                }

                SettingsSubScreen.DEVELOPER_HARDWARE -> {
                    DeveloperHardwareSubScreen(
                        isDark = isDark,
                        isDeveloperModeEnabled = isDeveloperModeEnabled,
                        selectedDeviceBrand = selectedDeviceBrand,
                        onDeveloperModeToggled = onDeveloperModeToggled,
                        onOpenHiddenCodes = onOpenHiddenCodes,
                        onVersionTapped = onVersionHeaderTapped
                    )
                }

                SettingsSubScreen.TELEPHONY_VOIP_NPU -> {
                    TelephonyVoipSubScreen(
                        isDark = isDark,
                        isNpuPowerSaveMode = isNpuPowerSaveMode,
                        onNpuPowerSaveToggled = onNpuPowerSaveToggled,
                        isWifiCallingEnabled = isWifiCallingEnabled,
                        onWifiCallingToggled = onWifiCallingToggled,
                        wifiCallingMode = wifiCallingMode,
                        onWifiCallingModeChanged = onWifiCallingModeChanged,
                        isWifiRoamingEnabled = isWifiRoamingEnabled,
                        onWifiRoamingToggled = onWifiRoamingToggled,
                        activeCodec = activeCodec,
                        onCodecChanged = onCodecChanged,
                        isCallerIdMasked = isCallerIdMasked,
                        onCallerIdMaskedToggled = onCallerIdMaskedToggled,
                        isAudioPrivacyEnabled = isAudioPrivacyEnabled,
                        audioPrivacyProfile = audioPrivacyProfile,
                        onAudioPrivacyToggled = onAudioPrivacyToggled,
                        onAudioPrivacyProfileChanged = onAudioPrivacyProfileChanged,
                        hapticPatternMode = hapticPatternMode,
                        onHapticPatternModeChanged = onHapticPatternModeChanged
                    )
                }

                SettingsSubScreen.RECORDINGS_CRYPTO -> {
                    RecordingsCryptoSubScreen(
                        isDark = isDark,
                        autoRecordRule = autoRecordRule,
                        onAutoRecordRuleChanged = onAutoRecordRuleChanged,
                        recordingFormat = recordingFormat,
                        onRecordingFormatChanged = onRecordingFormatChanged,
                        isLegalBeepEnabled = isLegalBeepEnabled,
                        onLegalBeepToggled = onLegalBeepToggled,
                        storageLimitGb = storageLimitGb,
                        onStorageLimitChanged = onStorageLimitChanged,
                        activeCipherAlgorithm = activeCipherAlgorithm,
                        activeKeyFingerprint = activeKeyFingerprint,
                        keyRotationGeneration = keyRotationGeneration,
                        onRotateEncryptionCipher = onRotateEncryptionCipher
                    )
                }

                SettingsSubScreen.PRIVACY_SPAM_BIOMETRIC -> {
                    PrivacySubScreen(
                        isDark = isDark,
                        isSpamShieldEnabled = isSpamShieldEnabled,
                        onSpamShieldToggled = onSpamShieldToggled,
                        isBiometricLockEnabled = isBiometricLockEnabled,
                        onBiometricLockToggled = onBiometricLockToggled,
                        activeCipherAlgorithm = activeCipherAlgorithm,
                        activeKeyFingerprint = activeKeyFingerprint,
                        keyRotationGeneration = keyRotationGeneration,
                        onRotateEncryptionCipher = onRotateEncryptionCipher
                    )
                }

                SettingsSubScreen.TECH_SPEC_ENGINEERING -> {
                    TechSpecOverviewSubScreen(
                        isDark = isDark,
                        telemetry = telemetry,
                        onRunDiagnostic = onRunTelemetryTest,
                        onOpenModal = { showTechSpecModal = true }
                    )
                }
            }
        }
    }
}

@Composable
fun SubScreenTopHeader(
    title: String,
    isDark: Boolean,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(kdfCardBackground(isDark))
            .border(width = 0.5.dp, color = kdfCardBorder(isDark))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Volver",
                tint = kdfAccentGold(isDark)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            color = kdfTextColor(isDark),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif
        )
    }
}

@Composable
fun SettingsHubView(
    isDark: Boolean,
    appThemeMode: AppThemeMode,
    currentThemePreset: KdfThemePreset = KdfThemePreset.ORO_OBSIDIANA,
    backgroundStyle: BackgroundStyle = BackgroundStyle.OLED_BLACK,
    isDeveloperModeEnabled: Boolean,
    selectedDeviceBrand: DeviceBrand,
    isAntiTrackingActive: Boolean,
    isNpuPowerSave: Boolean,
    defaultRingtone: String = "Oro Imperial KDF",
    onDefaultRingtoneChanged: (String) -> Unit = {},
    onPreviewRingtone: (String) -> Unit = {},
    onSimulateIncomingCall: () -> Unit = {},
    simHardwareStatus: com.example.model.SimHardwareStatus = com.example.model.SimHardwareStatus(),
    onSelectSimLine: (com.example.model.PreferredSimLine) -> Unit = {},
    onRescanSimHardware: () -> Unit = {},
    localEngines: List<com.example.util.LocalEngineStatus> = emptyList(),
    onCheckLocalEngines: () -> Unit = {},
    onNavigate: (SettingsSubScreen) -> Unit,
    onOpenTechSpec: () -> Unit,
    onVersionTapped: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    val simPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        onRescanSimHardware()
    }

    // Custom Audio File Picker (.mp3, .wav, .m4a, .ogg) for Global Default Ringtone
    val customAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Best-effort persistable URI permission
            }
            val title = com.example.sound.KdfSoundManager.resolveAudioTitle(context, uri)
            val encoded = com.example.sound.KdfSoundManager.encodeCustomRingtone(title, uri)
            onDefaultRingtoneChanged(encoded)
            onPreviewRingtone(encoded)
        }
    }

    // Android System Ringtone Picker
    val systemRingtoneLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val uri: android.net.Uri? = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                result.data?.getParcelableExtra(
                    android.media.RingtoneManager.EXTRA_RINGTONE_PICKED_URI,
                    android.net.Uri::class.java
                )
            } else {
                @Suppress("DEPRECATION")
                result.data?.getParcelableExtra(android.media.RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            }
            if (uri != null) {
                val ringtoneTitle = try {
                    android.media.RingtoneManager.getRingtone(context, uri)?.getTitle(context) ?: "Tono del Sistema"
                } catch (_: Exception) {
                    "Tono del Sistema"
                }
                val encoded = com.example.sound.KdfSoundManager.encodeCustomRingtone(ringtoneTitle, uri)
                onDefaultRingtoneChanged(encoded)
                onPreviewRingtone(encoded)
            }
        }
    }

    // Android 13+ POST_NOTIFICATIONS runtime permission launcher
    var notificationsGranted by remember {
        mutableStateOf(
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                androidx.core.content.ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsGranted = granted
        if (granted) {
            onSimulateIncomingCall()
        }
    }

    // Top Hero Card with Version & Brand
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = kdfCardBackground(isDark)),
        border = androidx.compose.foundation.BorderStroke(1.2.dp, kdfAccentGold(isDark)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onVersionTapped)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, kdfAccentGold(isDark), RoundedCornerShape(10.dp))
                    .background(if (isDark) Color(0xFF261E0A) else Color(0xFFFAF3E0)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = com.example.R.drawable.app_icon_fg),
                    contentDescription = "Logo KDF Studio A&O",
                    modifier = Modifier.size(46.dp),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "KDF SECURE TELECOM PRO",
                    color = kdfTextColor(isDark),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
                Text(
                    text = "Dispositivo: ${selectedDeviceBrand.brandName} • Build 2.4.0",
                    color = kdfAccentGold(isDark),
                    fontSize = 11.sp
                )
            }
            if (isDeveloperModeEnabled) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(KdfGreen.copy(alpha = 0.2f))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text("DEV ON", color = KdfGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // --- Interactive Panel: Notificaciones, Llamada Entrante y Mis Tonos ---
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = kdfCardBackground(isDark)),
        border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFF9C27B0)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_incoming_call_and_ringtones")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        tint = kdfAccentGold(isDark),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "NOTIFICACIONES Y MIS TONOS DE LLAMADA",
                            color = kdfTextColor(isDark),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = "Tono activo: ${com.example.sound.KdfSoundManager.formatRingtoneDisplayName(defaultRingtone)}",
                            color = kdfAccentGold(isDark),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                IconButton(
                    onClick = { onPreviewRingtone(defaultRingtone) },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(kdfAccentGold(isDark).copy(alpha = 0.16f))
                        .testTag("btn_preview_global_ringtone")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Escuchar tono activo",
                        tint = kdfAccentGold(isDark),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Buttons to load user custom audio file or system ringtone
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { customAudioLauncher.launch(arrayOf("audio/*")) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = kdfAccentGold(isDark),
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_hub_pick_custom_audio")
                ) {
                    Text(
                        text = "Usar Mi Audio (.MP3/WAV)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                OutlinedButton(
                    onClick = {
                        val intent = android.content.Intent(android.media.RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                            putExtra(
                                android.media.RingtoneManager.EXTRA_RINGTONE_TYPE,
                                android.media.RingtoneManager.TYPE_RINGTONE
                            )
                            putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                            putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                            putExtra(
                                android.media.RingtoneManager.EXTRA_RINGTONE_TITLE,
                                "Seleccionar Tono del Dispositivo"
                            )
                        }
                        systemRingtoneLauncher.launch(intent)
                    },
                    border = androidx.compose.foundation.BorderStroke(1.dp, kdfAccentSilver(isDark)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_hub_pick_system_ringtone")
                ) {
                    Text(
                        text = "Tono del Sistema",
                        color = kdfTextColor(isDark),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Preset Selector (Oro Imperial, Pulso Cifrado, Alerta Táctica, Campana Platino)
            val quickTones = listOf(
                "Oro Imperial KDF",
                "Pulso Cifrado 256",
                "Alerta Táctica V2",
                "Campana Platino"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickTones.forEach { tone ->
                    val isSelected = defaultRingtone == tone
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isSelected) kdfAccentGold(isDark).copy(alpha = 0.22f)
                                else kdfInputBackground(isDark)
                            )
                            .border(
                                width = if (isSelected) 1.dp else 0.5.dp,
                                color = if (isSelected) kdfAccentGold(isDark) else kdfCardBorder(isDark),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable {
                                onDefaultRingtoneChanged(tone)
                                onPreviewRingtone(tone)
                            }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tone.replace(" KDF", "").replace(" 256", ""),
                            color = if (isSelected) kdfAccentGold(isDark) else kdfSubtitleColor(isDark),
                            fontSize = 9.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Simulate Incoming Call + Notification Test Button
            Button(
                onClick = {
                    if (!notificationsGranted && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                        notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        onSimulateIncomingCall()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6A1B9A),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_test_incoming_call_notification")
            ) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "PROBAR LLAMADA ENTRANTE Y NOTIFICACIÓN AHORA",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // --- Interactive Panel: Detector de SIM Normal (Física) y eSIM (Chip eUICC) ---
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = kdfCardBackground(isDark)),
        border = androidx.compose.foundation.BorderStroke(1.2.dp, kdfAccentGold(isDark)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_sim_esim_detector")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.Memory,
                        contentDescription = null,
                        tint = kdfAccentGold(isDark),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "DETECTOR DE SIM FÍSICA Y eSIM (eUICC)",
                            color = kdfTextColor(isDark),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = simHardwareStatus.esimChipStatusText,
                            color = if (simHardwareStatus.isEsimHardwareSupported) KdfGreen else kdfAccentGold(isDark),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (simHardwareStatus.isEsimHardwareSupported) KdfGreen.copy(alpha = 0.18f)
                            else kdfAccentGold(isDark).copy(alpha = 0.18f)
                        )
                        .border(
                            0.8.dp,
                            if (simHardwareStatus.isEsimHardwareSupported) KdfGreen else kdfAccentGold(isDark),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (simHardwareStatus.isEsimHardwareSupported) "eSIM + SIM" else "SIM FÍSICA",
                        color = if (simHardwareStatus.isEsimHardwareSupported) KdfGreen else kdfAccentGold(isDark),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Detected SIM & eSIM Slots List
            simHardwareStatus.detectedSlots.forEach { slot ->
                val isEsim = slot.isEmbeddedEsim
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(kdfInputBackground(isDark))
                        .border(
                            0.8.dp,
                            if (isEsim) Color(0xFF9C27B0) else kdfCardBorder(isDark),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            if (isEsim) Color(0xFF6A1B9A)
                                            else kdfAccentGold(isDark).copy(alpha = 0.25f)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = slot.simType.shortBadge,
                                        color = if (isEsim) Color.White else kdfAccentGold(isDark),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = slot.displayName,
                                    color = kdfTextColor(isDark),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${slot.carrierName} • País: ${slot.countryIso} • ${slot.mccMnc}",
                                color = kdfSubtitleColor(isDark),
                                fontSize = 10.sp
                            )
                            Text(
                                text = slot.stateDescription,
                                color = if (slot.isReady) KdfGreen else kdfAccentGold(isDark),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "LÍNEA PREFERIDA PARA LLAMADAS:",
                color = kdfSubtitleColor(isDark),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                com.example.model.PreferredSimLine.entries.forEach { mode ->
                    val isSelected = simHardwareStatus.preferredSimLine == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isSelected) kdfAccentGold(isDark).copy(alpha = 0.24f)
                                else kdfInputBackground(isDark)
                            )
                            .border(
                                width = if (isSelected) 1.dp else 0.5.dp,
                                color = if (isSelected) kdfAccentGold(isDark) else kdfCardBorder(isDark),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { onSelectSimLine(mode) }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.shortTag,
                            color = if (isSelected) kdfAccentGold(isDark) else kdfSubtitleColor(isDark),
                            fontSize = 8.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (!simHardwareStatus.hasPhoneStatePermission) {
                            simPermissionLauncher.launch(android.Manifest.permission.READ_PHONE_STATE)
                        } else {
                            onRescanSimHardware()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = kdfAccentGold(isDark),
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_hub_rescan_sim_esim")
                ) {
                    Text(
                        text = "Escanear SIM y eSIM",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                OutlinedButton(
                    onClick = {
                        com.example.util.KdfSimDetector.openSystemEsimOrSimSettings(context)
                    },
                    border = androidx.compose.foundation.BorderStroke(1.dp, kdfAccentSilver(isDark)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_hub_open_system_esim")
                ) {
                    Text(
                        text = "Gestor SIM/eSIM Android",
                        color = kdfTextColor(isDark),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // --- Interactive Panel: Motores Locales en 127.0.0.1 ---
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = kdfCardBackground(isDark)),
        border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFF00E676)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_local_engines_127")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.Memory,
                        contentDescription = null,
                        tint = Color(0xFF00E676),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "MOTORES LOCALES (127.0.0.1)",
                            color = kdfTextColor(isDark),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Servicios VoIP, SIP y DSP locales en bucle cerrado",
                            color = kdfSubtitleColor(isDark),
                            fontSize = 10.sp
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF00E676).copy(alpha = 0.18f))
                        .border(0.8.dp, Color(0xFF00E676), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "LOOPBACK",
                        color = Color(0xFF00E676),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (localEngines.isEmpty()) {
                Text(
                    text = "Verificando motores locales en 127.0.0.1...",
                    color = kdfSubtitleColor(isDark),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            } else {
                localEngines.forEach { engine ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(kdfInputBackground(isDark))
                            .border(0.5.dp, if (engine.isRunning) Color(0xFF00E676).copy(alpha = 0.4f) else kdfCardBorder(isDark), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = engine.engineName,
                                    color = kdfTextColor(isDark),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${engine.endpointUrl} • ${engine.statusMessage}",
                                    color = kdfSubtitleColor(isDark),
                                    fontSize = 9.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (engine.isRunning) Color(0xFF00E676).copy(alpha = 0.2f) else Color(0xFFFF5252).copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (engine.isRunning) "${engine.latencyMs}ms" else "OFF",
                                    color = if (engine.isRunning) Color(0xFF00E676) else Color(0xFFFF5252),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onCheckLocalEngines,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00E676),
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_hub_check_local_engines")
            ) {
                Text(
                    text = "DIAGNOSTICAR MOTORES EN 127.0.0.1",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    Text(
        text = "CATEGORÍAS DE AJUSTES",
        color = kdfSubtitleColor(isDark),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )

    // Category 0: Direct Background Image Adjustment
    CategoryNavigationCard(
        title = "Ajuste de Imagen de Fondo",
        subtitle = "Emblema .PNG KDF, Galería, Opacidad, Escala y Desenfoque",
        icon = Icons.Default.ColorLens,
        accentColor = kdfAccentGold(isDark),
        badgeText = if (backgroundStyle == BackgroundStyle.CUSTOM_IMAGE) "ACTIVA" else "CONFIGURAR",
        badgeColor = if (backgroundStyle == BackgroundStyle.CUSTOM_IMAGE) KdfGreen else kdfAccentGold(isDark),
        isDark = isDark,
        onClick = { onNavigate(SettingsSubScreen.BACKGROUND_IMAGE_ADJUST) },
        testTag = "nav_settings_background_image"
    )

    Spacer(modifier = Modifier.height(10.dp))

    // Category 0B: Super-Resolution GPU/ISP & Contextual Heuristics
    CategoryNavigationCard(
        title = "Superresolución GPU/ISP & Heurística Contextual",
        subtitle = "Escalado GSR/FSR, Fotografía Computacional HDR10+ y Sensores Reales",
        icon = Icons.Default.Bolt,
        accentColor = KdfGreen,
        badgeText = "GPU / ISP",
        badgeColor = KdfGreen,
        isDark = isDark,
        onClick = { onNavigate(SettingsSubScreen.VISUAL_ENGINE_SMART_CONTEXT) },
        testTag = "nav_settings_visual_engine"
    )

    Spacer(modifier = Modifier.height(10.dp))

    // Category 1: Themes & Appearance
    CategoryNavigationCard(
        title = "Temas, Fondos y Personalización",
        subtitle = "Tema: ${currentThemePreset.displayName} • ${if (isDark) "Oscuro" else "Claro"}",
        icon = Icons.Default.ColorLens,
        accentColor = kdfAccentGold(isDark),
        isDark = isDark,
        onClick = { onNavigate(SettingsSubScreen.THEME_APPEARANCE) },
        testTag = "nav_settings_theme"
    )

    Spacer(modifier = Modifier.height(10.dp))

    // Category Premium Unlock / Status
    val hubContext = androidx.compose.ui.platform.LocalContext.current
    val isPremiumActive = com.example.ui.theme.ThemeManager.isPremium
    CategoryNavigationCard(
        title = if (isPremiumActive) "Modo Premium KDF Activo" else "Desbloquear Modo Premium",
        subtitle = if (isPremiumActive) "Temas exclusivos (Bimetálico Real Perla) y funciones VIP desbloqueadas" else "Toque para activar temas exclusivos, funciones de grabación avanzadas y más",
        icon = Icons.Default.Star,
        accentColor = if (isPremiumActive) KdfGreen else Color(0xFFFFD700),
        badgeText = if (isPremiumActive) "PREMIUM VIP" else "DESBLOQUEAR",
        badgeColor = if (isPremiumActive) KdfGreen else Color(0xFFFFD700),
        isDark = isDark,
        onClick = { com.example.ui.theme.ThemeManager.updatePremium(hubContext, !isPremiumActive) },
        testTag = "nav_settings_premium_unlock"
    )
    Spacer(modifier = Modifier.height(10.dp))

    // Category 2: Super Anti-Tracking
    CategoryNavigationCard(
        title = "Super Seguridad Anti-Rastreo",
        subtitle = if (isAntiTrackingActive) "KDF Shield: Blindaje IMSI & SS7 Activo" else "Protección desactivada",
        icon = Icons.Default.Radar,
        accentColor = if (isAntiTrackingActive) KdfGreen else kdfAccentGold(isDark),
        badgeText = if (isAntiTrackingActive) "PROTEGIDO" else "INACTIVO",
        badgeColor = if (isAntiTrackingActive) KdfGreen else Color(0xFFFF5252),
        isDark = isDark,
        onClick = { onNavigate(SettingsSubScreen.ANTI_TRACKING) },
        testTag = "nav_settings_antitracking"
    )

    Spacer(modifier = Modifier.height(10.dp))

    // Category 3: Developer & Hidden Codes
    CategoryNavigationCard(
        title = "Opciones Ocultas & Modo Desarrollador",
        subtitle = "Códigos secretos OEM para ${selectedDeviceBrand.brandName}",
        icon = Icons.Default.DeveloperMode,
        accentColor = kdfAccentGold(isDark),
        badgeText = if (isDeveloperModeEnabled) "HABILITADO" else "BLOQUEADO",
        badgeColor = if (isDeveloperModeEnabled) KdfGreen else kdfSubtitleColor(isDark),
        isDark = isDark,
        onClick = { onNavigate(SettingsSubScreen.DEVELOPER_HARDWARE) },
        testTag = "nav_settings_developer"
    )

    Spacer(modifier = Modifier.height(10.dp))

    // Category 4: Telephony, VoIP & NPU
    CategoryNavigationCard(
        title = "Telefonía VoIP, NPU & Wi-Fi Calling",
        subtitle = if (isNpuPowerSave) "NPU Eco Ahorro (1.15W) • VoWiFi HD" else "NPU Turbo (3.2W) • VoWiFi HD",
        icon = Icons.Default.Phone,
        accentColor = kdfAccentGold(isDark),
        isDark = isDark,
        onClick = { onNavigate(SettingsSubScreen.TELEPHONY_VOIP_NPU) },
        testTag = "nav_settings_telephony"
    )

    Spacer(modifier = Modifier.height(10.dp))

    // Category 5: Recordings & Crypto
    CategoryNavigationCard(
        title = "Bóveda de Grabaciones & Criptografía",
        subtitle = "Cifrado AES-256-GCM • Formatos y Beep Legal",
        icon = Icons.Default.Mic,
        accentColor = kdfAccentGold(isDark),
        isDark = isDark,
        onClick = { onNavigate(SettingsSubScreen.RECORDINGS_CRYPTO) },
        testTag = "nav_settings_recordings"
    )

    Spacer(modifier = Modifier.height(10.dp))

    // Category 6: Privacy & Spam
    CategoryNavigationCard(
        title = "Privacidad, Anti-Spam & Biometría",
        subtitle = "Escudo de llamadas y bloqueo biométrico",
        icon = Icons.Default.Lock,
        accentColor = kdfAccentGold(isDark),
        isDark = isDark,
        onClick = { onNavigate(SettingsSubScreen.PRIVACY_SPAM_BIOMETRIC) },
        testTag = "nav_settings_privacy"
    )

    Spacer(modifier = Modifier.height(10.dp))

    // Category 7: Engineering Spec
    CategoryNavigationCard(
        title = "Panel de Especificación Técnica (SRS)",
        subtitle = "Telemetría en vivo y Arquitectura Óptica Pro",
        icon = Icons.Default.Description,
        accentColor = kdfAccentGold(isDark),
        isDark = isDark,
        onClick = onOpenTechSpec,
        testTag = "nav_settings_tech_spec"
    )
}

@Composable
fun CategoryNavigationCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    badgeText: String? = null,
    badgeColor: Color = Color.Gray,
    isDark: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = kdfCardBackground(isDark)),
        border = androidx.compose.foundation.BorderStroke(1.dp, kdfCardBorder(isDark)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        color = kdfTextColor(isDark),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )
                    if (badgeText != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(badgeColor.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(badgeText, color = badgeColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = kdfSubtitleColor(isDark),
                    fontSize = 11.sp
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Abrir",
                tint = kdfSubtitleColor(isDark),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

// ==========================================
// SUB-SCREENS IMPLEMENTATIONS
// ==========================================

@Composable
fun BackgroundImageAdjustmentPanel(
    isDark: Boolean,
    backgroundStyle: BackgroundStyle,
    customBackgroundUri: String?,
    backgroundDimAlpha: Float,
    backgroundBlurDp: Float,
    backgroundScaleMode: BackgroundScaleMode,
    backgroundOverlayTint: BackgroundOverlayTint,
    onBackgroundStyleChanged: (BackgroundStyle) -> Unit,
    onCustomBackgroundUriChanged: (String?) -> Unit,
    onBackgroundDimAlphaChanged: (Float) -> Unit,
    onBackgroundBlurDpChanged: (Float) -> Unit,
    onBackgroundScaleModeChanged: (BackgroundScaleMode) -> Unit,
    onBackgroundOverlayTintChanged: (BackgroundOverlayTint) -> Unit,
    onResetBackgroundAdjustments: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onCustomBackgroundUriChanged(uri.toString())
            onBackgroundStyleChanged(BackgroundStyle.CUSTOM_IMAGE)
        }
    }

    SettingsGroupCard(
        title = "AJUSTE DE IMAGEN DE FONDO (A&O)",
        icon = Icons.Default.ColorLens,
        accentColor = kdfAccentGold(isDark),
        isDark = isDark
    ) {
        Text(
            text = "Personalice la imagen de fondo de toda la aplicación con emblemas oficiales KDF (.PNG) o fotografías de su galería, ajustando opacidad, encuadre, desenfoque y tinte metálico en tiempo real:",
            color = kdfSubtitleColor(isDark),
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        // --- Live Interactive Preview Box ---
        val previewScale = when (backgroundScaleMode) {
            BackgroundScaleMode.CROP -> ContentScale.Crop
            BackgroundScaleMode.FIT -> ContentScale.Fit
            BackgroundScaleMode.INSIDE -> ContentScale.Inside
            BackgroundScaleMode.FILL_BOUNDS -> ContentScale.FillBounds
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.5.dp, kdfAccentGold(isDark), RoundedCornerShape(12.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            val imgMod = Modifier
                .fillMaxSize()
                .then(if (backgroundBlurDp > 0f) Modifier.blur(backgroundBlurDp.dp) else Modifier)

            if (customBackgroundUri == null || customBackgroundUri == "kdf_imperial_png" || customBackgroundUri.startsWith("file:///public")) {
                Image(
                    painter = painterResource(id = com.example.R.drawable.app_icon_fg),
                    contentDescription = "Vista previa Fondo KDF PNG",
                    modifier = imgMod,
                    contentScale = previewScale
                )
            } else if (customBackgroundUri == "kdf_imperial_seal") {
                Image(
                    painter = painterResource(id = com.example.R.drawable.img_kdf_logo_1792028651784),
                    contentDescription = "Vista previa Sello KDF",
                    modifier = imgMod,
                    contentScale = previewScale
                )
            } else {
                AsyncImage(
                    model = customBackgroundUri,
                    contentDescription = "Vista previa Imagen Personalizada",
                    modifier = imgMod,
                    contentScale = previewScale
                )
            }

            // Live Tint & Dimming Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(backgroundOverlayTint.colorHex).copy(alpha = backgroundDimAlpha))
            )

            // Status Overlay Badge inside Preview
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(8.dp)
            ) {
                Text(
                    text = if (backgroundStyle == BackgroundStyle.CUSTOM_IMAGE) "VISTA PREVIA ACTIVA EN APP" else "VISTA PREVIA (FONDO SÓLIDO ACTIVO)",
                    color = KdfGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
                Text(
                    text = "${backgroundScaleMode.label} • Velo ${(backgroundDimAlpha * 100).toInt()}% • Blur ${backgroundBlurDp.toInt()}dp",
                    color = KdfSilver,
                    fontSize = 10.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- 1. Selección de Origen de Imagen ---
        Text(
            text = "1. Seleccionar Imagen de Fondo:",
            color = kdfTextColor(isDark),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onCustomBackgroundUriChanged("kdf_imperial_png") },
                colors = ButtonDefaults.buttonColors(containerColor = kdfAccentGold(isDark)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_bg_kdf_png")
            ) {
                Text(
                    "Logo KDF (.PNG)",
                    color = if (isDark) Color.Black else Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = { onCustomBackgroundUriChanged("kdf_imperial_seal") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) Color(0xFF2B2413) else Color(0xFFEAD9B5)
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_bg_kdf_seal")
            ) {
                Text(
                    "Sello Imperial",
                    color = kdfAccentGold(isDark),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, kdfAccentGold(isDark)),
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_bg_gallery")
            ) {
                Text(
                    "Elegir de Galería",
                    color = kdfAccentGold(isDark),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = {
                    onBackgroundStyleChanged(
                        if (isDark) BackgroundStyle.OLED_BLACK else BackgroundStyle.PURE_WHITE
                    )
                },
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, kdfCardBorder(isDark)),
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_bg_disable_image")
            ) {
                Text(
                    "Usar Fondo Sólido",
                    color = kdfSubtitleColor(isDark),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- 2. Opacidad del Velo / Oscurecimiento ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "2. Opacidad del Velo Protector:",
                color = kdfTextColor(isDark),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${(backgroundDimAlpha * 100).toInt()}%",
                color = kdfAccentGold(isDark),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Slider(
            value = backgroundDimAlpha,
            onValueChange = onBackgroundDimAlphaChanged,
            valueRange = 0.0f..0.90f,
            colors = SliderDefaults.colors(
                thumbColor = kdfAccentGold(isDark),
                activeTrackColor = kdfAccentGold(isDark),
                inactiveTrackColor = kdfCardBorder(isDark)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("slider_bg_dim_alpha")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(0.20f to "20% Claro", 0.45f to "45% Medio", 0.62f to "62% Ideal", 0.80f to "80% Oscuro").forEach { (alphaVal, label) ->
                val isSel = kotlin.math.abs(backgroundDimAlpha - alphaVal) < 0.04f
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .border(1.dp, if (isSel) kdfAccentGold(isDark) else kdfCardBorder(isDark), RoundedCornerShape(6.dp))
                        .background(if (isSel) (if (isDark) Color(0xFF28200C) else Color(0xFFFFF3D0)) else kdfInputBackground(isDark))
                        .clickable { onBackgroundDimAlphaChanged(alphaVal) }
                        .padding(vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, fontSize = 9.sp, color = if (isSel) kdfAccentGold(isDark) else kdfTextColor(isDark), fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- 3. Desenfoque Óptico (Blur) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "3. Desenfoque de Fondo (Blur):",
                color = kdfTextColor(isDark),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${backgroundBlurDp.toInt()} dp",
                color = kdfAccentGold(isDark),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Slider(
            value = backgroundBlurDp,
            onValueChange = onBackgroundBlurDpChanged,
            valueRange = 0f..24f,
            colors = SliderDefaults.colors(
                thumbColor = kdfAccentGold(isDark),
                activeTrackColor = kdfAccentGold(isDark),
                inactiveTrackColor = kdfCardBorder(isDark)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("slider_bg_blur")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(0f to "0dp Nítido", 4f to "4dp Suave", 10f to "10dp Cristal", 18f to "18dp Bokeh").forEach { (blurVal, label) ->
                val isSel = kotlin.math.abs(backgroundBlurDp - blurVal) < 1.5f
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .border(1.dp, if (isSel) kdfAccentGold(isDark) else kdfCardBorder(isDark), RoundedCornerShape(6.dp))
                        .background(if (isSel) (if (isDark) Color(0xFF28200C) else Color(0xFFFFF3D0)) else kdfInputBackground(isDark))
                        .clickable { onBackgroundBlurDpChanged(blurVal) }
                        .padding(vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, fontSize = 9.sp, color = if (isSel) kdfAccentGold(isDark) else kdfTextColor(isDark), fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- 4. Modo de Encuadre y Escala ---
        Text(
            text = "4. Modo de Encuadre / Escala:",
            color = kdfTextColor(isDark),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            BackgroundScaleMode.values().toList().chunked(2).forEach { rowModes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowModes.forEach { mode ->
                        val isSel = backgroundScaleMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, if (isSel) kdfAccentGold(isDark) else kdfCardBorder(isDark), RoundedCornerShape(8.dp))
                                .background(if (isSel) (if (isDark) Color(0xFF28200C) else Color(0xFFFFF3D0)) else kdfInputBackground(isDark))
                                .clickable { onBackgroundScaleModeChanged(mode) }
                                .padding(vertical = 8.dp, horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.label,
                                fontSize = 10.sp,
                                color = if (isSel) kdfAccentGold(isDark) else kdfTextColor(isDark),
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- 5. Tinte Metálico del Velo ---
        Text(
            text = "5. Tinte Metálico sobre la Imagen:",
            color = kdfTextColor(isDark),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            BackgroundOverlayTint.values().forEach { tint ->
                val isSel = backgroundOverlayTint == tint
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, if (isSel) kdfAccentGold(isDark) else kdfCardBorder(isDark), RoundedCornerShape(8.dp))
                        .background(if (isSel) (if (isDark) Color(0xFF241B08) else Color(0xFFFFF8EA)) else kdfInputBackground(isDark))
                        .clickable { onBackgroundOverlayTintChanged(tint) }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Color(tint.colorHex))
                                .border(1.dp, kdfAccentGold(isDark), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = tint.label,
                            fontSize = 11.sp,
                            color = if (isSel) kdfAccentGold(isDark) else kdfTextColor(isDark),
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                    if (isSel) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = kdfAccentGold(isDark), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onResetBackgroundAdjustments,
            shape = RoundedCornerShape(8.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, kdfAccentGold(isDark)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("btn_bg_reset")
        ) {
            Text(
                "Restaurar Ajuste Imperial Predeterminado",
                color = kdfAccentGold(isDark),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ThemeAppearanceSubScreen(
    isDark: Boolean,
    appThemeMode: AppThemeMode,
    currentThemePreset: KdfThemePreset = KdfThemePreset.ORO_OBSIDIANA,
    backgroundStyle: BackgroundStyle,
    borderStyle: BorderStyle,
    borderRadius: BorderRadiusPreference,
    borderThickness: BorderThicknessPreference,
    typographyPreference: TypographyPreference,
    fontSizeScale: FontSizeScale,
    customBackgroundUri: String? = "kdf_imperial_png",
    backgroundDimAlpha: Float = 0.62f,
    backgroundBlurDp: Float = 0f,
    backgroundScaleMode: BackgroundScaleMode = BackgroundScaleMode.CROP,
    backgroundOverlayTint: BackgroundOverlayTint = BackgroundOverlayTint.OBSIDIAN_DARK,
    onThemePresetChanged: (KdfThemePreset) -> Unit = {},
    onThemeModeChanged: (AppThemeMode) -> Unit,
    onBackgroundStyleChanged: (BackgroundStyle) -> Unit,
    onBorderStyleChanged: (BorderStyle) -> Unit,
    onBorderRadiusChanged: (BorderRadiusPreference) -> Unit,
    onBorderThicknessChanged: (BorderThicknessPreference) -> Unit,
    onTypographyChanged: (TypographyPreference) -> Unit,
    onFontSizeChanged: (FontSizeScale) -> Unit,
    onCustomBackgroundUriChanged: (String?) -> Unit = {},
    onBackgroundDimAlphaChanged: (Float) -> Unit = {},
    onBackgroundBlurDpChanged: (Float) -> Unit = {},
    onBackgroundScaleModeChanged: (BackgroundScaleMode) -> Unit = {},
    onBackgroundOverlayTintChanged: (BackgroundOverlayTint) -> Unit = {},
    onResetBackgroundAdjustments: () -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // --- AJUSTE DE IMAGEN DE FONDO DIRECTO ---
        BackgroundImageAdjustmentPanel(
            isDark = isDark,
            backgroundStyle = backgroundStyle,
            customBackgroundUri = customBackgroundUri,
            backgroundDimAlpha = backgroundDimAlpha,
            backgroundBlurDp = backgroundBlurDp,
            backgroundScaleMode = backgroundScaleMode,
            backgroundOverlayTint = backgroundOverlayTint,
            onBackgroundStyleChanged = onBackgroundStyleChanged,
            onCustomBackgroundUriChanged = onCustomBackgroundUriChanged,
            onBackgroundDimAlphaChanged = onBackgroundDimAlphaChanged,
            onBackgroundBlurDpChanged = onBackgroundBlurDpChanged,
            onBackgroundScaleModeChanged = onBackgroundScaleModeChanged,
            onBackgroundOverlayTintChanged = onBackgroundOverlayTintChanged,
            onResetBackgroundAdjustments = onResetBackgroundAdjustments
        )
        // --- SELECCIÓN DE TEMAS (7 TEMAS EXCLUSIVOS) ---
        SettingsGroupCard(
            title = "SELECCIÓN DE TEMAS (7 TEMAS EXCLUSIVOS)",
            icon = Icons.Default.ColorLens,
            accentColor = kdfAccentGold(isDark),
            isDark = isDark
        ) {
            Text(
                text = "Seleccione uno de los 7 temas exclusivos diseñados para alta seguridad, privacidad y distinción aristocrática:",
                color = kdfSubtitleColor(isDark),
                fontSize = 11.sp,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            val themeContext = androidx.compose.ui.platform.LocalContext.current
            if (!com.example.ui.theme.ThemeManager.isPremium) {
                Button(
                    onClick = { com.example.ui.theme.ThemeManager.updatePremium(themeContext, true) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .testTag("btn_unlock_premium_themes")
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Desbloquear Modo Premium (Activar Temas Exclusivos)",
                        color = Color.Black,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                KdfThemePreset.values().forEach { preset ->
                    val isSelected = currentThemePreset == preset
                    val themeAccent = Color(preset.primaryAccentHex)
                    val themeSecondary = Color(preset.secondaryHex)
                    val themeBg = Color(preset.backgroundHex)
                    val themeBorder = Color(preset.borderHex)

                    val isPremiumLocked = preset.isPremium && !com.example.ui.theme.ThemeManager.isPremium

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) (if (isDark) Color(0xFF1E190E) else Color(0xFFFFF9ED)) else kdfInputBackground(isDark)
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) themeAccent else kdfCardBorder(isDark)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (!isPremiumLocked) Modifier.clickable { onThemePresetChanged(preset) } else Modifier)
                            .testTag("theme_preset_${preset.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = preset.displayName + if (isPremiumLocked) " (Bloqueado)" else "",
                                            color = if (isSelected) themeAccent else kdfTextColor(isDark),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Serif
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(preset.tagColorHex).copy(alpha = 0.2f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (preset.isDark) "OSCURO" else "CLARO",
                                                color = Color(preset.tagColorHex),
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Text(
                                        text = preset.subtitle,
                                        color = kdfSubtitleColor(isDark),
                                        fontSize = 10.sp
                                    )
                                }

                                if (isPremiumLocked) {
                                     Icon(
                                         imageVector = Icons.Default.Lock,
                                         contentDescription = "Premium bloqueado",
                                         tint = kdfSubtitleColor(isDark),
                                         modifier = Modifier.size(20.dp)
                                     )
                                } else if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(themeAccent.copy(alpha = 0.2f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = themeAccent,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = "ACTIVO",
                                                color = themeAccent,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                } else {
                                    Text(
                                        text = "Activar",
                                        color = kdfSubtitleColor(isDark),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = preset.description,
                                color = kdfSubtitleColor(isDark),
                                fontSize = 10.sp,
                                lineHeight = 14.sp
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Palette dots preview
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Muestras:", color = kdfSubtitleColor(isDark), fontSize = 10.sp)
                                Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(themeAccent).border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape))
                                Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(themeSecondary).border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape))
                                Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(themeBg).border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape))
                                Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(themeBorder).border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape))
                            }
                        }
                    }
                }
            }
        }

        // Theme Mode Selector
        SettingsGroupCard(title = "MODO DE COLOR", icon = Icons.Default.ColorLens, accentColor = kdfAccentGold(isDark), isDark = isDark) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Dark Mode Button
                val isDarkSelected = appThemeMode == AppThemeMode.DARK
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            if (isDarkSelected) 2.dp else 1.dp,
                            if (isDarkSelected) kdfAccentGold(isDark) else kdfCardBorder(isDark),
                            RoundedCornerShape(12.dp)
                        )
                        .background(if (isDarkSelected) Color(0xFF221A0C) else kdfInputBackground(isDark))
                        .clickable { onThemeModeChanged(AppThemeMode.DARK) }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.DarkMode, contentDescription = null, tint = KdfGold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Modo Oscuro", color = if (isDarkSelected) KdfGold else kdfTextColor(isDark), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Oro, Plata & Negro", color = kdfSubtitleColor(isDark), fontSize = 10.sp)
                    }
                }

                // Light Mode Button
                val isLightSelected = appThemeMode == AppThemeMode.LIGHT
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            if (isLightSelected) 2.dp else 1.dp,
                            if (isLightSelected) kdfAccentGold(isDark) else kdfCardBorder(isDark),
                            RoundedCornerShape(12.dp)
                        )
                        .background(if (isLightSelected) (if (isDark) Color(0xFF221A0C) else Color(0xFFFFF8E7)) else kdfInputBackground(isDark))
                        .clickable { onThemeModeChanged(AppThemeMode.LIGHT) }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.LightMode, contentDescription = null, tint = Color(0xFFC59218))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Modo Claro", color = if (isLightSelected) Color(0xFFC59218) else kdfTextColor(isDark), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Plata, Oro & Blanco", color = kdfSubtitleColor(isDark), fontSize = 10.sp)
                    }
                }
            }
        }

        // Interface Background Selector
        SettingsGroupCard(title = "FONDO DE LA INTERFAZ", icon = Icons.Default.ColorLens, accentColor = kdfAccentGold(isDark), isDark = isDark) {
            Text(
                text = "Seleccione el estilo de fondo para la aplicación:",
                color = kdfSubtitleColor(isDark),
                fontSize = 11.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            val availableBackgrounds = if (isDark) {
                listOf(
                    BackgroundStyle.OLED_BLACK,
                    BackgroundStyle.OBSIDIAN_KDF,
                    BackgroundStyle.IMPERIAL_GRADIENT,
                    BackgroundStyle.TITANIUM_GRAPHITE,
                    BackgroundStyle.CYBER_EMERALD,
                    BackgroundStyle.SAPPHIRE_MIDNIGHT,
                    BackgroundStyle.RUBY_VELVET,
                    BackgroundStyle.AMETHYST_NIGHT,
                    BackgroundStyle.CUSTOM_IMAGE
                )
            } else {
                listOf(
                    BackgroundStyle.PURE_WHITE,
                    BackgroundStyle.PLATINUM_IVORY,
                    BackgroundStyle.PEARL_KDF,
                    BackgroundStyle.CUSTOM_IMAGE
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                availableBackgrounds.forEach { bg ->
                    val isSelected = backgroundStyle == bg
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                if (isSelected) 1.5.dp else 1.dp,
                                if (isSelected) kdfAccentGold(isDark) else kdfCardBorder(isDark),
                                RoundedCornerShape(10.dp)
                            )
                            .background(if (isSelected) (if (isDark) Color(0xFF241B08) else Color(0xFFFFF8EA)) else kdfInputBackground(isDark))
                            .clickable { onBackgroundStyleChanged(bg) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = bg.label,
                            color = if (isSelected) kdfAccentGold(isDark) else kdfTextColor(isDark),
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                        if (isSelected) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = kdfAccentGold(isDark), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            val photoPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                if (uri != null) {
                    onCustomBackgroundUriChanged(uri.toString())
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        onCustomBackgroundUriChanged("kdf_imperial_png")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = kdfAccentGold(isDark)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        "Fondo KDF (.PNG)",
                        color = if (isDark) Color.Black else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, kdfAccentGold(isDark)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        "Elegir de Galería",
                        color = kdfAccentGold(isDark),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Border Settings: Style, Thickness, Radius
        SettingsGroupCard(title = "AJUSTES DE BORDES", icon = Icons.Default.Shield, accentColor = kdfAccentGold(isDark), isDark = isDark) {
            Text("Estilo de borde:", color = kdfSubtitleColor(isDark), fontSize = 11.sp)
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BorderStyle.values().forEach { style ->
                    val isSel = borderStyle == style
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, if (isSel) kdfAccentGold(isDark) else kdfCardBorder(isDark), RoundedCornerShape(8.dp))
                            .background(if (isSel) (if (isDark) Color(0xFF28200C) else Color(0xFFFFF3D0)) else kdfInputBackground(isDark))
                            .clickable { onBorderStyleChanged(style) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(style.label.replace("Borde ", ""), fontSize = 10.sp, color = if (isSel) kdfAccentGold(isDark) else kdfTextColor(isDark), fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("Grosor de borde:", color = kdfSubtitleColor(isDark), fontSize = 11.sp)
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BorderThicknessPreference.values().forEach { thickness ->
                    val isSel = borderThickness == thickness
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, if (isSel) kdfAccentGold(isDark) else kdfCardBorder(isDark), RoundedCornerShape(8.dp))
                            .background(if (isSel) (if (isDark) Color(0xFF28200C) else Color(0xFFFFF3D0)) else kdfInputBackground(isDark))
                            .clickable { onBorderThicknessChanged(thickness) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(thickness.label, fontSize = 10.sp, color = if (isSel) kdfAccentGold(isDark) else kdfTextColor(isDark), fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("Redondez de esquinas:", color = kdfSubtitleColor(isDark), fontSize = 11.sp)
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BorderRadiusPreference.values().forEach { rad ->
                    val isSel = borderRadius == rad
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, if (isSel) kdfAccentGold(isDark) else kdfCardBorder(isDark), RoundedCornerShape(8.dp))
                            .background(if (isSel) (if (isDark) Color(0xFF28200C) else Color(0xFFFFF3D0)) else kdfInputBackground(isDark))
                            .clickable { onBorderRadiusChanged(rad) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(rad.label.split(" ").first(), fontSize = 10.sp, color = if (isSel) kdfAccentGold(isDark) else kdfTextColor(isDark), fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }

        // Letter & Typography Settings
        SettingsGroupCard(title = "AJUSTES DE LETRAS & TIPOGRAFÍA", icon = Icons.Default.TextFormat, accentColor = kdfAccentGold(isDark), isDark = isDark) {
            Text("Estilo de fuente:", color = kdfSubtitleColor(isDark), fontSize = 11.sp)
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TypographyPreference.values().forEach { typo ->
                    val isSel = typographyPreference == typo
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, if (isSel) kdfAccentGold(isDark) else kdfCardBorder(isDark), RoundedCornerShape(8.dp))
                            .background(if (isSel) (if (isDark) Color(0xFF28200C) else Color(0xFFFFF3D0)) else kdfInputBackground(isDark))
                            .clickable { onTypographyChanged(typo) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(typo.label.split(" ").first(), fontSize = 10.sp, color = if (isSel) kdfAccentGold(isDark) else kdfTextColor(isDark), fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("Tamaño de letras:", color = kdfSubtitleColor(isDark), fontSize = 11.sp)
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FontSizeScale.values().forEach { scale ->
                    val isSel = fontSizeScale == scale
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, if (isSel) kdfAccentGold(isDark) else kdfCardBorder(isDark), RoundedCornerShape(8.dp))
                            .background(if (isSel) (if (isDark) Color(0xFF28200C) else Color(0xFFFFF3D0)) else kdfInputBackground(isDark))
                            .clickable { onFontSizeChanged(scale) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(scale.label.split(" ").first(), fontSize = 10.sp, color = if (isSel) kdfAccentGold(isDark) else kdfTextColor(isDark), fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }
    }
}

@Composable
fun AntiTrackingSubScreen(
    isDark: Boolean,
    antiTrackingState: AntiTrackingState,
    onAntiTrackingMasterToggled: (Boolean) -> Unit,
    onImsiCatcherDefenseToggled: (Boolean) -> Unit,
    onSilentSmsBlockerToggled: (Boolean) -> Unit,
    onWifiMacRandomizationToggled: (Boolean) -> Unit,
    onCellTowerMaskingToggled: (Boolean) -> Unit,
    onSs7FirewallToggled: (Boolean) -> Unit,
    onRunAntiTrackingAudit: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Master Shield Card
        SettingsGroupCard(
            title = "ESCUDO MAESTRO ANTI-RASTREO",
            icon = Icons.Default.Radar,
            accentColor = if (antiTrackingState.isAntiTrackingMasterEnabled) KdfGreen else kdfAccentGold(isDark),
            isDark = isDark
        ) {
            SettingSwitchRow(
                label = "Activar Blindaje Completo (KDF Shield)",
                sublabel = "Bloquea IMSI-Catchers (Stingrays), SMS silenciosos Tipo-0 y rastreo por triangulación celular",
                checked = antiTrackingState.isAntiTrackingMasterEnabled,
                onCheckedChange = onAntiTrackingMasterToggled,
                testTag = "switch_antitracking_master",
                isDark = isDark
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onRunAntiTrackingAudit,
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, kdfAccentGold(isDark)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) Color(0xFF261E0A) else Color(0xFF9E7008),
                    contentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth().testTag("btn_run_antitracking_audit")
            ) {
                Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Ejecutar Auditoría Anti-Rastreo en Vivo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Sub-layers
        SettingsGroupCard(
            title = "DEFENSAS INDIVIDUALES DE TELEMETRÍA",
            icon = Icons.Default.Shield,
            accentColor = kdfAccentGold(isDark),
            isDark = isDark
        ) {
            SettingSwitchRow(
                label = "Defensa contra IMSI-Catcher (Stingray)",
                sublabel = "Detecta torres celulares falsas 2G/LTE con cifrado nulo",
                checked = antiTrackingState.isImsiCatcherDefenseActive,
                onCheckedChange = onImsiCatcherDefenseToggled,
                testTag = "switch_imsi_defense",
                isDark = isDark
            )

            HorizontalDivider(color = kdfCardBorder(isDark).copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 8.dp))

            SettingSwitchRow(
                label = "Bloqueador de SMS Silenciosos (Tipo-0)",
                sublabel = "Impide la geolocalización por ping silencioso de operadoras",
                checked = antiTrackingState.isSilentSmsBlockerActive,
                onCheckedChange = onSilentSmsBlockerToggled,
                testTag = "switch_silent_sms",
                isDark = isDark
            )

            HorizontalDivider(color = kdfCardBorder(isDark).copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 8.dp))

            SettingSwitchRow(
                label = "Randomización MAC Wi-Fi y Probe Request",
                sublabel = "Evita seguimiento físico por balizas comerciales Wi-Fi",
                checked = antiTrackingState.isWifiMacRandomizationActive,
                onCheckedChange = onWifiMacRandomizationToggled,
                testTag = "switch_mac_random",
                isDark = isDark
            )

            HorizontalDivider(color = kdfCardBorder(isDark).copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 8.dp))

            SettingSwitchRow(
                label = "Cortafuegos SS7 / Diameter",
                sublabel = "Filtra ataques a nivel de señalización de red móvil internacional",
                checked = antiTrackingState.isSs7DiameterFirewallActive,
                onCheckedChange = onSs7FirewallToggled,
                testTag = "switch_ss7_firewall",
                isDark = isDark
            )
        }
    }
}

@Composable
fun DeveloperHardwareSubScreen(
    isDark: Boolean,
    isDeveloperModeEnabled: Boolean,
    selectedDeviceBrand: DeviceBrand,
    onDeveloperModeToggled: (Boolean) -> Unit,
    onOpenHiddenCodes: () -> Unit,
    onVersionTapped: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsGroupCard(
            title = "MODO DESARROLLADOR TELECOM",
            icon = Icons.Default.DeveloperMode,
            accentColor = kdfAccentGold(isDark),
            isDark = isDark
        ) {
            SettingSwitchRow(
                label = "Habilitar Modo Desarrollador",
                sublabel = "Permite acceso a herramientas de diagnóstico y códigos secretos",
                checked = isDeveloperModeEnabled,
                onCheckedChange = onDeveloperModeToggled,
                testTag = "switch_dev_mode",
                isDark = isDark
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isDark) Color(0xFF1B1B22) else Color(0xFFF2F2F7))
                    .padding(10.dp)
            ) {
                Text(
                    text = "Marca detectada: ${selectedDeviceBrand.brandName} (${android.os.Build.MANUFACTURER.uppercase()})",
                    color = kdfTextColor(isDark),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        SettingsGroupCard(
            title = "OPCIONES OCULTAS DEL HARDWARE",
            icon = Icons.Default.SettingsSuggest,
            accentColor = kdfAccentGold(isDark),
            isDark = isDark
        ) {
            if (isDeveloperModeEnabled) {
                Text(
                    text = "El catálogo muestra ÚNICAMENTE los códigos compatibles con tu modelo ${selectedDeviceBrand.brandName} y códigos universales.",
                    color = kdfSubtitleColor(isDark),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                Button(
                    onClick = onOpenHiddenCodes,
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, kdfAccentGold(isDark)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) Color(0xFF261E0A) else Color(0xFF9E7008),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("open_hidden_codes_button")
                ) {
                    Icon(Icons.Default.SettingsSuggest, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ver Códigos Ocultos (${selectedDeviceBrand.brandName})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isDark) Color(0xFF2B1616) else Color(0xFFFFECEC))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFFFF5252), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "El botón de códigos ocultos solo aparece cuando el Modo Desarrollador está activado.",
                        color = Color(0xFFFF5252),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun TelephonyVoipSubScreen(
    isDark: Boolean,
    isNpuPowerSaveMode: Boolean,
    onNpuPowerSaveToggled: (Boolean) -> Unit,
    isWifiCallingEnabled: Boolean,
    onWifiCallingToggled: (Boolean) -> Unit,
    wifiCallingMode: WifiCallingMode,
    onWifiCallingModeChanged: (WifiCallingMode) -> Unit,
    isWifiRoamingEnabled: Boolean,
    onWifiRoamingToggled: (Boolean) -> Unit,
    activeCodec: AudioCodec,
    onCodecChanged: (AudioCodec) -> Unit,
    isCallerIdMasked: Boolean,
    onCallerIdMaskedToggled: (Boolean) -> Unit,
    isAudioPrivacyEnabled: Boolean = true,
    audioPrivacyProfile: AudioPrivacyProfile = AudioPrivacyProfile.IMPERIAL_38DB,
    onAudioPrivacyToggled: (Boolean) -> Unit = {},
    onAudioPrivacyProfileChanged: (AudioPrivacyProfile) -> Unit = {},
    hapticPatternMode: HapticPatternMode = HapticPatternMode.HERALDIC_ROYAL,
    onHapticPatternModeChanged: (HapticPatternMode) -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // NPU VoIP Optimization
        SettingsGroupCard(
            title = "PROCESADOR NPU EN LLAMADAS VoIP",
            icon = Icons.Default.Memory,
            accentColor = kdfAccentGold(isDark),
            isDark = isDark
        ) {
            SettingSwitchRow(
                label = "Modo Ahorro de Energía NPU en VoIP",
                sublabel = "Reduce el consumo a 1.15W (-64%) y mantiene latencia de DSP <6ms con cuantización INT8",
                checked = isNpuPowerSaveMode,
                onCheckedChange = onNpuPowerSaveToggled,
                testTag = "switch_npu_power_save",
                isDark = isDark
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isNpuPowerSaveMode) (if (isDark) Color(0xFF142B1A) else Color(0xFFE8F8EE)) else (if (isDark) Color(0xFF261D10) else Color(0xFFFFF3E0)))
                    .padding(8.dp)
            ) {
                Text(
                    text = if (isNpuPowerSaveMode) "Estado: Eco Eficiente (450 MHz • 1.15 W • Latencia 5.4 ms)" else "Estado: Turbo Desempeño (1.2 GHz • 3.20 W • Latencia 4.1 ms)",
                    color = if (isNpuPowerSaveMode) KdfGreen else kdfAccentGold(isDark),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // VoWiFi
        SettingsGroupCard(
            title = "LLAMADAS WI-FI (VoWiFi)",
            icon = Icons.Default.Wifi,
            accentColor = kdfAccentGold(isDark),
            isDark = isDark
        ) {
            SettingSwitchRow(
                label = "Activar Llamadas Wi-Fi (VoWiFi)",
                sublabel = "Permite voz HD sobre redes Wi-Fi sin cobertura celular",
                checked = isWifiCallingEnabled,
                onCheckedChange = onWifiCallingToggled,
                testTag = "switch_vowifi",
                isDark = isDark
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text("Preferencia de llamada:", color = kdfSubtitleColor(isDark), fontSize = 11.sp)
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                WifiCallingMode.values().forEach { mode ->
                    val isSel = wifiCallingMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, if (isSel) kdfAccentGold(isDark) else kdfCardBorder(isDark), RoundedCornerShape(8.dp))
                            .background(if (isSel) (if (isDark) Color(0xFF28200C) else Color(0xFFFFF3D0)) else kdfInputBackground(isDark))
                            .clickable { onWifiCallingModeChanged(mode) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(mode.label.split(" ").first(), fontSize = 10.sp, color = if (isSel) kdfAccentGold(isDark) else kdfTextColor(isDark), fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }

            HorizontalDivider(color = kdfCardBorder(isDark).copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 8.dp))

            SettingSwitchRow(
                label = "Roaming Wi-Fi Inteligente sin corte",
                sublabel = "Traspaso fluido 802.11k/r entre puntos de acceso",
                checked = isWifiRoamingEnabled,
                onCheckedChange = onWifiRoamingToggled,
                testTag = "switch_roaming",
                isDark = isDark
            )
        }

        // Codecs & Privacy
        SettingsGroupCard(
            title = "CÓDECS DE AUDIO & PRIVACIDAD",
            icon = Icons.Default.Phone,
            accentColor = kdfAccentGold(isDark),
            isDark = isDark
        ) {
            Text("Códec de voz activo:", color = kdfSubtitleColor(isDark), fontSize = 11.sp)
            AudioCodec.values().forEach { codec ->
                val isSel = activeCodec == codec
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, if (isSel) kdfAccentGold(isDark) else kdfCardBorder(isDark), RoundedCornerShape(8.dp))
                        .background(if (isSel) (if (isDark) Color(0xFF28200C) else Color(0xFFFFF3D0)) else kdfInputBackground(isDark))
                        .clickable { onCodecChanged(codec) }
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(codec.label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSel) kdfAccentGold(isDark) else kdfTextColor(isDark))
                        Text("${codec.bitRate} • ${codec.frequency}", fontSize = 10.sp, color = kdfSubtitleColor(isDark))
                    }
                    if (isSel) Icon(Icons.Default.Check, contentDescription = null, tint = kdfAccentGold(isDark), modifier = Modifier.size(16.dp))
                }
            }

            HorizontalDivider(color = kdfCardBorder(isDark).copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 8.dp))

            SettingSwitchRow(
                label = "Ocultar número (Caller ID Privado)",
                sublabel = "Envía prefijo CLIR #31# en llamadas salientes",
                checked = isCallerIdMasked,
                onCheckedChange = onCallerIdMaskedToggled,
                testTag = "switch_caller_id",
                isDark = isDark
            )
        }

        // Privacidad de Audio IA (Supresión Neural de Ruido en Tiempo Real)
        SettingsGroupCard(
            title = "SERVICIO DE PRIVACIDAD DE AUDIO IA",
            icon = Icons.Default.Security,
            accentColor = kdfAccentGold(isDark),
            isDark = isDark
        ) {
            SettingSwitchRow(
                label = "Supresión de Ruido Ambiental por IA",
                sublabel = "Filtra el flujo de voz en tiempo real para transmitir solo la voz del usuario",
                checked = isAudioPrivacyEnabled,
                onCheckedChange = onAudioPrivacyToggled,
                testTag = "switch_audio_privacy_ai",
                isDark = isDark
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text("Nivel de aislamiento neural:", color = kdfSubtitleColor(isDark), fontSize = 11.sp)
            AudioPrivacyProfile.values().forEach { profile ->
                val isSel = audioPrivacyProfile == profile
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, if (isSel) kdfAccentGold(isDark) else kdfCardBorder(isDark), RoundedCornerShape(8.dp))
                        .background(if (isSel) (if (isDark) Color(0xFF28200C) else Color(0xFFFFF3D0)) else kdfInputBackground(isDark))
                        .clickable { onAudioPrivacyProfileChanged(profile) }
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSel) kdfAccentGold(isDark) else kdfTextColor(isDark))
                        Text(profile.description, fontSize = 10.sp, color = kdfSubtitleColor(isDark))
                    }
                    if (isSel) Icon(Icons.Default.Check, contentDescription = null, tint = kdfAccentGold(isDark), modifier = Modifier.size(16.dp))
                }
            }
        }

        // Motor de Retroalimentación Háptica Heráldica
        SettingsGroupCard(
            title = "MOTOR HÁPTICO HERÁLDICO (ALTA RELOJERÍA)",
            icon = Icons.Default.Bolt,
            accentColor = kdfAccentGold(isDark),
            isDark = isDark
        ) {
            Text("Patrón de vibración táctil en llamadas y teclado:", color = kdfSubtitleColor(isDark), fontSize = 11.sp)
            HapticPatternMode.values().forEach { mode ->
                val isSel = hapticPatternMode == mode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, if (isSel) kdfAccentGold(isDark) else kdfCardBorder(isDark), RoundedCornerShape(8.dp))
                        .background(if (isSel) (if (isDark) Color(0xFF28200C) else Color(0xFFFFF3D0)) else kdfInputBackground(isDark))
                        .clickable { onHapticPatternModeChanged(mode) }
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mode.label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSel) kdfAccentGold(isDark) else kdfTextColor(isDark))
                        Text(mode.description, fontSize = 10.sp, color = kdfSubtitleColor(isDark))
                    }
                    if (isSel) Icon(Icons.Default.Check, contentDescription = null, tint = kdfAccentGold(isDark), modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun RecordingsCryptoSubScreen(
    isDark: Boolean,
    autoRecordRule: AutoRecordRule,
    onAutoRecordRuleChanged: (AutoRecordRule) -> Unit,
    recordingFormat: RecordingAudioFormat,
    onRecordingFormatChanged: (RecordingAudioFormat) -> Unit,
    isLegalBeepEnabled: Boolean,
    onLegalBeepToggled: (Boolean) -> Unit,
    storageLimitGb: Int,
    onStorageLimitChanged: (Int) -> Unit,
    activeCipherAlgorithm: KdfCipherAlgorithm = KdfCipherAlgorithm.AES_256_GCM,
    activeKeyFingerprint: String = "A0:F4:9C:2E:7B:11",
    keyRotationGeneration: Int = 1,
    onRotateEncryptionCipher: (String, KdfCipherAlgorithm) -> Unit = { _, _ -> }
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Card para rotar el cifrado borrando el anterior
        RotateCipherSectionCard(
            isDark = isDark,
            activeCipherAlgorithm = activeCipherAlgorithm,
            activeKeyFingerprint = activeKeyFingerprint,
            keyRotationGeneration = keyRotationGeneration,
            onRotateEncryptionCipher = onRotateEncryptionCipher
        )

        SettingsGroupCard(
            title = "BÓVEDA DE AUDIO CIFRADO",
            icon = Icons.Default.Mic,
            accentColor = kdfAccentGold(isDark),
            isDark = isDark
        ) {
            Text("Regla de grabación automática:", color = kdfSubtitleColor(isDark), fontSize = 11.sp)
            AutoRecordRule.values().forEach { rule ->
                val isSel = autoRecordRule == rule
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, if (isSel) kdfAccentGold(isDark) else kdfCardBorder(isDark), RoundedCornerShape(8.dp))
                        .background(if (isSel) (if (isDark) Color(0xFF28200C) else Color(0xFFFFF3D0)) else kdfInputBackground(isDark))
                        .clickable { onAutoRecordRuleChanged(rule) }
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(rule.label, fontSize = 11.sp, color = if (isSel) kdfAccentGold(isDark) else kdfTextColor(isDark), fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal)
                    if (isSel) Icon(Icons.Default.Check, contentDescription = null, tint = kdfAccentGold(isDark), modifier = Modifier.size(16.dp))
                }
            }

            HorizontalDivider(color = kdfCardBorder(isDark).copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 8.dp))

            Text("Formato de audio:", color = kdfSubtitleColor(isDark), fontSize = 11.sp)
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                RecordingAudioFormat.values().forEach { fmt ->
                    val isSel = recordingFormat == fmt
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, if (isSel) kdfAccentGold(isDark) else kdfCardBorder(isDark), RoundedCornerShape(8.dp))
                            .background(if (isSel) (if (isDark) Color(0xFF28200C) else Color(0xFFFFF3D0)) else kdfInputBackground(isDark))
                            .clickable { onRecordingFormatChanged(fmt) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(fmt.extension.uppercase(), fontSize = 10.sp, color = if (isSel) kdfAccentGold(isDark) else kdfTextColor(isDark), fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }

            HorizontalDivider(color = kdfCardBorder(isDark).copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 8.dp))

            SettingSwitchRow(
                label = "Beep legal de advertencia (1400 Hz)",
                sublabel = "Emite tono regulatorio cada 15s para cumplir normativa de grabación de llamadas",
                checked = isLegalBeepEnabled,
                onCheckedChange = onLegalBeepToggled,
                testTag = "switch_legal_beep",
                isDark = isDark
            )
        }
    }
}

@Composable
fun RotateCipherSectionCard(
    isDark: Boolean,
    activeCipherAlgorithm: KdfCipherAlgorithm,
    activeKeyFingerprint: String,
    keyRotationGeneration: Int,
    onRotateEncryptionCipher: (String, KdfCipherAlgorithm) -> Unit
) {
    var selectedAlgorithm by remember(activeCipherAlgorithm) { mutableStateOf(activeCipherAlgorithm) }
    var customPassphrase by remember { mutableStateOf("") }

    SettingsGroupCard(
        title = "ROTACIÓN DE CIFRADO (BORRADO SEGURO ZERO-WIPE)",
        icon = Icons.Default.Security,
        accentColor = kdfAccentGold(isDark),
        isDark = isDark
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (isDark) Color(0xFF0E2115) else Color(0xFFEAF8EE))
                .border(1.dp, KdfGreen.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                .padding(10.dp)
        ) {
            Column {
                Text(
                    text = "CIFRADO ACTIVO (GEN #$keyRotationGeneration): ${activeCipherAlgorithm.label}",
                    color = KdfGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Huella SHA-256 Activa: $activeKeyFingerprint • Clave anterior purgada",
                    color = kdfTextColor(isDark),
                    fontSize = 10.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Selecciona un nuevo algoritmo criptográfico y/o clave para recifrar toda la base de datos Room y la bóveda borrando el cifrado anterior sin perder tus datos:",
            color = kdfSubtitleColor(isDark),
            fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        KdfCipherAlgorithm.values().forEach { alg ->
            val isSel = selectedAlgorithm == alg
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, if (isSel) kdfAccentGold(isDark) else kdfCardBorder(isDark), RoundedCornerShape(8.dp))
                    .background(if (isSel) (if (isDark) Color(0xFF28200C) else Color(0xFFFFF3D0)) else kdfInputBackground(isDark))
                    .clickable { selectedAlgorithm = alg }
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(alg.label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSel) kdfAccentGold(isDark) else kdfTextColor(isDark))
                    Text(alg.description, fontSize = 9.sp, color = kdfSubtitleColor(isDark))
                }
                if (isSel) Icon(Icons.Default.Check, contentDescription = null, tint = kdfAccentGold(isDark), modifier = Modifier.size(16.dp))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = customPassphrase,
            onValueChange = { customPassphrase = it },
            label = { Text("Nueva clave maestra (o vacío para autogenerar)", fontSize = 11.sp) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = kdfAccentGold(isDark),
                unfocusedBorderColor = kdfCardBorder(isDark),
                focusedTextColor = kdfTextColor(isDark),
                unfocusedTextColor = kdfTextColor(isDark)
            ),
            modifier = Modifier.fillMaxWidth().testTag("input_new_cipher_key")
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                onRotateEncryptionCipher(customPassphrase, selectedAlgorithm)
                customPassphrase = ""
            },
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, kdfAccentGold(isDark)),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isDark) Color(0xFF261E0A) else Color(0xFF9E7008),
                contentColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth().testTag("btn_rotate_cipher_wipe")
        ) {
            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Aplicar Nuevo Cifrado y Borrar Anterior", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PrivacySubScreen(
    isDark: Boolean,
    isSpamShieldEnabled: Boolean,
    onSpamShieldToggled: (Boolean) -> Unit,
    isBiometricLockEnabled: Boolean,
    onBiometricLockToggled: (Boolean) -> Unit,
    activeCipherAlgorithm: KdfCipherAlgorithm = KdfCipherAlgorithm.AES_256_GCM,
    activeKeyFingerprint: String = "A0:F4:9C:2E:7B:11",
    keyRotationGeneration: Int = 1,
    onRotateEncryptionCipher: (String, KdfCipherAlgorithm) -> Unit = { _, _ -> }
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsGroupCard(
            title = "SEGURIDAD DE CONTACTOS Y ACCESO",
            icon = Icons.Default.Lock,
            accentColor = kdfAccentGold(isDark),
            isDark = isDark
        ) {
            SettingSwitchRow(
                label = "Escudo Anti-Spam Inteligente",
                sublabel = "Bloquea números catalogados como spam o telemarketing con score >70%",
                checked = isSpamShieldEnabled,
                onCheckedChange = onSpamShieldToggled,
                testTag = "switch_spam_shield",
                isDark = isDark
            )

            HorizontalDivider(color = kdfCardBorder(isDark).copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 8.dp))

            SettingSwitchRow(
                label = "Bloqueo Biométrico para Notas Privadas",
                sublabel = "Exige huella dactilar para desencriptar notas de ingeniería de contactos",
                checked = isBiometricLockEnabled,
                onCheckedChange = onBiometricLockToggled,
                testTag = "switch_biometric",
                isDark = isDark
            )
        }

        RotateCipherSectionCard(
            isDark = isDark,
            activeCipherAlgorithm = activeCipherAlgorithm,
            activeKeyFingerprint = activeKeyFingerprint,
            keyRotationGeneration = keyRotationGeneration,
            onRotateEncryptionCipher = onRotateEncryptionCipher
        )
    }
}

@Composable
fun TechSpecOverviewSubScreen(
    isDark: Boolean,
    telemetry: EngineeringTelemetry,
    onRunDiagnostic: () -> Unit = {},
    onOpenModal: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsGroupCard(
            title = "ESPECIFICACIÓN TÉCNICA (SRS)",
            icon = Icons.Default.Description,
            accentColor = kdfAccentGold(isDark),
            isDark = isDark
        ) {
            Text(
                text = "ID: KDF-OPT-ULTRA-001 & KDF TELECOM",
                color = kdfTextColor(isDark),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Accede a la especificación de alto nivel que describe la arquitectura de microservicios, motor de IA local y telemetría de red VoWiFi en tiempo real.",
                color = kdfSubtitleColor(isDark),
                fontSize = 11.sp,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Button(
                onClick = onOpenModal,
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, kdfAccentGold(isDark)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) Color(0xFF261E0A) else Color(0xFF9E7008),
                    contentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth().testTag("btn_open_tech_modal")
            ) {
                Text("Abrir Panel Completo de Especificación", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        EngineeringTelephonyHud(
            telemetry = telemetry,
            onRunDiagnostic = onRunDiagnostic
        )
    }
}

@Composable
fun SettingsGroupCard(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    isDark: Boolean,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = kdfCardBackground(isDark)),
        border = androidx.compose.foundation.BorderStroke(1.dp, kdfCardBorder(isDark)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    color = accentColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    letterSpacing = 0.5.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
fun SettingSwitchRow(
    label: String,
    sublabel: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    isDark: Boolean = true
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = label,
                color = kdfTextColor(isDark),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = sublabel,
                color = kdfSubtitleColor(isDark),
                fontSize = 10.sp,
                lineHeight = 13.sp
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = if (isDark) Color(0xFF33260A) else Color(0xFFC59218),
                uncheckedThumbColor = kdfSubtitleColor(isDark),
                uncheckedTrackColor = if (isDark) Color(0xFF1E1E24) else Color(0xFFE2E2E6)
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
