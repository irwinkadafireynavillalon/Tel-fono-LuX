package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppThemeMode
import com.example.model.BackgroundStyle
import com.example.ui.MainScreen
import com.example.ui.components.ActiveCallOverlay
import com.example.ui.components.CallLogScreen
import com.example.ui.components.ContactsScreen
import com.example.ui.components.DialerScreen
import com.example.ui.components.HiddenCodesModal
import com.example.ui.components.RecordingsScreen
import com.example.ui.components.SettingsScreen
import androidx.compose.ui.draw.blur
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.BackgroundScaleMode
import com.example.ui.theme.KdfBlack
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.PhoneViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: PhoneViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MyApplicationTheme(
                themePreset = uiState.currentThemePreset,
                themeMode = uiState.appThemeMode,
                borderStyle = uiState.borderStyle,
                borderRadius = uiState.borderRadius,
                borderThickness = uiState.borderThickness,
                typographyPreference = uiState.typographyPreference,
                fontSizeScale = uiState.fontSizeScale
            ) {
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(uiState.statusNotification) {
                    uiState.statusNotification?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                        viewModel.clearNotification()
                    }
                }

                // Default to Teclado (index 1), with full access to Buscador/Contactos (0), Historial (2), Bóveda (3), Ajustes (4)
                var currentTab by remember { mutableIntStateOf(1) }

                BackHandler(enabled = currentTab != 1 && !uiState.activeCall.isInCall) {
                    currentTab = 1
                }

                val mainBackgroundModifier = Modifier
                    .fillMaxSize()
                    .then(
                        when (uiState.backgroundStyle) {
                            BackgroundStyle.OLED_BLACK -> Modifier.background(KdfBlack)
                            BackgroundStyle.OBSIDIAN_KDF -> Modifier.background(Color(0xFF09090D))
                            BackgroundStyle.IMPERIAL_GRADIENT -> Modifier.background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF0B0B0E), Color(0xFF1B170E), Color(0xFF0B0B0E))
                                )
                            )
                            BackgroundStyle.TITANIUM_GRAPHITE -> Modifier.background(Color(0xFF0D0F14))
                            BackgroundStyle.CYBER_EMERALD -> Modifier.background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF030D06), Color(0xFF07190C), Color(0xFF030D06))
                                )
                            )
                            BackgroundStyle.SAPPHIRE_MIDNIGHT -> Modifier.background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF030812), Color(0xFF071426), Color(0xFF030812))
                                )
                            )
                            BackgroundStyle.RUBY_VELVET -> Modifier.background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF100306), Color(0xFF1F070C), Color(0xFF100306))
                                )
                            )
                            BackgroundStyle.AMETHYST_NIGHT -> Modifier.background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF0A0312), Color(0xFF160924), Color(0xFF0A0312))
                                )
                            )
                            BackgroundStyle.PURE_WHITE -> Modifier.background(Color.White)
                            BackgroundStyle.PLATINUM_IVORY -> Modifier.background(Color(0xFFF8F9FA))
                            BackgroundStyle.PEARL_KDF -> Modifier.background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFFFFFFFF), Color(0xFFFAF6ED), Color(0xFFFFFFFF))
                                )
                            )
                            BackgroundStyle.CUSTOM_IMAGE -> Modifier.background(KdfBlack)
                        }
                    )

                Box(modifier = Modifier.fillMaxSize()) {
                    if (uiState.backgroundStyle == BackgroundStyle.CUSTOM_IMAGE) {
                        val customUri = uiState.customBackgroundUri
                        val contentScale = when (uiState.backgroundScaleMode) {
                            BackgroundScaleMode.CROP -> ContentScale.Crop
                            BackgroundScaleMode.FIT -> ContentScale.Fit
                            BackgroundScaleMode.INSIDE -> ContentScale.Inside
                            BackgroundScaleMode.FILL_BOUNDS -> ContentScale.FillBounds
                        }
                        val imageModifier = Modifier
                            .fillMaxSize()
                            .background(KdfBlack)
                            .then(
                                if (uiState.backgroundBlurDp > 0f) {
                                    Modifier.blur(uiState.backgroundBlurDp.dp)
                                } else {
                                    Modifier
                                }
                            )

                        val hwColorFilter = com.example.ui.theme.KdfVisualHardwareEngine.buildHardwareColorFilter(uiState.visualHardwareState)

                        if (customUri == null || customUri == "kdf_imperial_png" || customUri.startsWith("file:///public")) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(id = R.drawable.app_icon_fg),
                                contentDescription = null,
                                modifier = imageModifier,
                                contentScale = contentScale,
                                colorFilter = hwColorFilter
                            )
                        } else if (customUri == "kdf_imperial_seal") {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(id = R.drawable.img_kdf_logo_1792028651784),
                                contentDescription = null,
                                modifier = imageModifier,
                                contentScale = contentScale,
                                colorFilter = hwColorFilter
                            )
                        } else {
                            AsyncImage(
                                model = customUri,
                                contentDescription = null,
                                modifier = imageModifier,
                                contentScale = contentScale,
                                colorFilter = hwColorFilter
                            )
                        }
                        // Configurable tint & opacity veil for legibility and style
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Color(uiState.backgroundOverlayTint.colorHex)
                                        .copy(alpha = uiState.backgroundDimAlpha)
                                )
                        )
                    } else {
                        Box(modifier = mainBackgroundModifier)
                    }

                    val isDark = uiState.appThemeMode == AppThemeMode.DARK

                    MainScreen(
                        currentThemePreset = uiState.currentThemePreset,
                        isDark = isDark,
                        isVoWifiActive = uiState.isWifiCallingEnabled,
                        wifiSsid = uiState.wifiSsid,
                        selectedTabIndex = currentTab,
                        onTabSelected = { currentTab = it },
                        onLogoClick = {
                            currentTab = 4
                            viewModel.navigateSettingsTo(com.example.model.SettingsSubScreen.BACKGROUND_IMAGE_ADJUST)
                        },
                        snackbarHostState = snackbarHostState
                    ) { selectedTab ->
                        Box(modifier = Modifier.fillMaxSize()) {
                            when (selectedTab) {
                                0 -> ContactsScreen(
                                    contacts = uiState.contacts,
                                    appThemeMode = uiState.appThemeMode,
                                    onContactCall = { num, name -> viewModel.startCall(num, name) },
                                    onSimulateIncomingCall = viewModel::simulateIncomingCall,
                                    onSaveEngineeringNotes = viewModel::updateContactEngineeringNotes,
                                    onToggleFavorite = viewModel::toggleContactFavorite,
                                    onUpdateAvatarAndRingtone = viewModel::updateContactAvatarAndRingtone,
                                    onPreviewRingtone = viewModel::previewRingtone,
                                    onAddNewContact = viewModel::addNewContact
                                )

                                1 -> DialerScreen(
                                    dialerInput = uiState.dialerInput,
                                    contacts = uiState.contacts,
                                    isVoWifiEnabled = uiState.isWifiCallingEnabled,
                                    wifiCallingMode = uiState.wifiCallingMode,
                                    appThemeMode = uiState.appThemeMode,
                                    defaultRingtone = uiState.defaultRingtone,
                                    simHardwareStatus = uiState.simHardwareStatus,
                                    onDefaultRingtoneChanged = viewModel::setDefaultRingtone,
                                    onPreviewRingtone = viewModel::previewRingtone,
                                    onSimulateIncomingCall = viewModel::simulateDefaultIncomingCall,
                                    onSelectSimLine = viewModel::setPreferredSimLine,
                                    onRescanSimHardware = { viewModel.refreshSimAndEsimHardware(notify = true) },
                                    onAppendDigit = viewModel::onAppendDigit,
                                    onBackspace = viewModel::onBackspace,
                                    onClearDialer = viewModel::onClearDialer,
                                    onStartCall = viewModel::startCall
                                )

                                2 -> CallLogScreen(
                                    callLogs = uiState.callLogs,
                                    currentPlayingId = uiState.currentPlayingId,
                                    isAudioPlaying = uiState.isAudioPlaying,
                                    audioProgress = uiState.audioProgress,
                                    appThemeMode = uiState.appThemeMode,
                                    onCallClick = { num, name -> viewModel.startCall(num, name) },
                                    onPlayRecording = viewModel::playRecording,
                                    onPauseRecording = viewModel::pauseRecording
                                )

                                3 -> RecordingsScreen(
                                    recordings = uiState.recordedCalls,
                                    searchQuery = uiState.recordingsSearchQuery,
                                    currentFilter = uiState.recordingsFilter,
                                    currentPlayingId = uiState.currentPlayingId,
                                    isAudioPlaying = uiState.isAudioPlaying,
                                    audioProgress = uiState.audioProgress,
                                    storageLimitGb = uiState.storageLimitGb,
                                    appThemeMode = uiState.appThemeMode,
                                    onSearchChange = viewModel::setRecordingsSearchQuery,
                                    onFilterChange = viewModel::setRecordingsFilter,
                                    onPlay = viewModel::playRecording,
                                    onPause = viewModel::pauseRecording,
                                    onRename = viewModel::renameRecording,
                                    onToggleFavorite = viewModel::toggleRecordingFavorite,
                                    onDelete = viewModel::deleteRecording
                                )

                                4 -> SettingsScreen(
                                    currentSubScreen = uiState.settingsSubScreen,
                                    onNavigateSubScreen = viewModel::navigateSettingsTo,
                                    currentThemePreset = uiState.currentThemePreset,
                                    appThemeMode = uiState.appThemeMode,
                                    backgroundStyle = uiState.backgroundStyle,
                                    borderStyle = uiState.borderStyle,
                                    borderRadius = uiState.borderRadius,
                                    borderThickness = uiState.borderThickness,
                                    typographyPreference = uiState.typographyPreference,
                                    fontSizeScale = uiState.fontSizeScale,
                                    isWifiCallingEnabled = uiState.isWifiCallingEnabled,
                                    wifiCallingMode = uiState.wifiCallingMode,
                                    isWifiRoamingEnabled = uiState.isWifiRoamingEnabled,
                                    activeCodec = uiState.activeCodec,
                                    autoRecordRule = uiState.autoRecordRule,
                                    recordingFormat = uiState.recordingFormat,
                                    isLegalBeepEnabled = uiState.isLegalBeepEnabled,
                                    storageLimitGb = uiState.storageLimitGb,
                                    isSpamShieldEnabled = uiState.isSpamShieldEnabled,
                                    isBiometricLockEnabled = uiState.isBiometricLockEnabled,
                                    isCallerIdMasked = uiState.isCallerIdMasked,
                                    isNpuPowerSaveMode = uiState.telemetry.isNpuPowerSaveMode,
                                    telemetry = uiState.telemetry,
                                    // Super Seguridad Anti-Rastreo
                                    antiTrackingState = uiState.antiTrackingState,
                                    onAntiTrackingMasterToggled = viewModel::toggleAntiTrackingMaster,
                                    onImsiCatcherDefenseToggled = viewModel::toggleImsiCatcherDefense,
                                    onSilentSmsBlockerToggled = viewModel::toggleSilentSmsBlocker,
                                    onWifiMacRandomizationToggled = viewModel::toggleWifiMacRandomization,
                                    onCellTowerMaskingToggled = viewModel::toggleCellTowerMasking,
                                    onSs7FirewallToggled = viewModel::toggleSs7Firewall,
                                    onRunAntiTrackingAudit = viewModel::runAntiTrackingAudit,
                                    // Modo Desarrollador y Opciones Ocultas
                                    isDeveloperModeEnabled = uiState.isDeveloperModeEnabled,
                                    selectedDeviceBrand = uiState.selectedDeviceBrand,
                                    onDeveloperModeToggled = viewModel::toggleDeveloperMode,
                                    onVersionHeaderTapped = viewModel::onVersionHeaderTapped,
                                    onOpenHiddenCodes = { viewModel.setHiddenCodesModalOpen(true) },
                                    onThemePresetChanged = viewModel::setThemePreset,
                                    onThemeModeChanged = viewModel::setAppThemeMode,
                                    onBackgroundStyleChanged = viewModel::setBackgroundStyle,
                                    onBorderStyleChanged = viewModel::setBorderStyle,
                                    onBorderRadiusChanged = viewModel::setBorderRadius,
                                    onBorderThicknessChanged = viewModel::setBorderThickness,
                                    onTypographyChanged = viewModel::setTypographyPreference,
                                    onFontSizeChanged = viewModel::setFontSizeScale,
                                    onWifiCallingToggled = viewModel::setWifiCallingEnabled,
                                    onWifiCallingModeChanged = viewModel::setWifiCallingMode,
                                    onWifiRoamingToggled = viewModel::setWifiRoamingEnabled,
                                    onCodecChanged = viewModel::setAudioCodec,
                                    onAutoRecordRuleChanged = viewModel::setAutoRecordRule,
                                    onRecordingFormatChanged = viewModel::setRecordingFormat,
                                    onLegalBeepToggled = viewModel::setLegalBeepEnabled,
                                    onStorageLimitChanged = viewModel::setStorageLimitGb,
                                    onSpamShieldToggled = viewModel::setSpamShieldEnabled,
                                    onBiometricLockToggled = viewModel::setBiometricLockEnabled,
                                    onCallerIdMaskedToggled = viewModel::setCallerIdMasked,
                                    onNpuPowerSaveToggled = viewModel::setNpuPowerSaveMode,
                                    onRunTelemetryTest = viewModel::runDiagnosticTelemetryTest,
                                    // Rotación de Cifrado, Privacidad de Audio IA & Háptica Heráldica
                                    activeCipherAlgorithm = uiState.activeCipherAlgorithm,
                                    activeKeyFingerprint = uiState.activeKeyFingerprint,
                                    keyRotationGeneration = uiState.keyRotationGeneration,
                                    onRotateEncryptionCipher = viewModel::rotateEncryptionCipher,
                                    isAudioPrivacyEnabled = uiState.isAudioPrivacyEnabled,
                                    audioPrivacyProfile = uiState.audioPrivacyProfile,
                                    onAudioPrivacyToggled = viewModel::setAudioPrivacyEnabled,
                                    onAudioPrivacyProfileChanged = viewModel::setAudioPrivacyProfile,
                                    hapticPatternMode = uiState.hapticPatternMode,
                                    onHapticPatternModeChanged = viewModel::setHapticPatternMode,
                                    customBackgroundUri = uiState.customBackgroundUri,
                                    backgroundDimAlpha = uiState.backgroundDimAlpha,
                                    backgroundBlurDp = uiState.backgroundBlurDp,
                                    backgroundScaleMode = uiState.backgroundScaleMode,
                                    backgroundOverlayTint = uiState.backgroundOverlayTint,
                                    onCustomBackgroundUriChanged = viewModel::setCustomBackgroundUri,
                                    onBackgroundDimAlphaChanged = viewModel::setBackgroundDimAlpha,
                                    onBackgroundBlurDpChanged = viewModel::setBackgroundBlurDp,
                                    onBackgroundScaleModeChanged = viewModel::setBackgroundScaleMode,
                                    onBackgroundOverlayTintChanged = viewModel::setBackgroundOverlayTint,
                                    onResetBackgroundAdjustments = viewModel::resetBackgroundAdjustments,
                                    visualHardwareState = uiState.visualHardwareState,
                                    onSuperResolutionModeChanged = viewModel::setSuperResolutionMode,
                                    onHardwareGpuAccelerationToggled = viewModel::setHardwareGpuAcceleration,
                                    onComputationalHdrToggled = viewModel::setComputationalHdrEnabled,
                                    onIspSharpnessChanged = viewModel::setIspSharpnessLevel,
                                    onHdrBoostChanged = viewModel::setHdrDynamicRangeBoost,
                                    onContextualProfileChanged = viewModel::setContextualRuleProfile,
                                    onContextualAutomationToggled = viewModel::setContextualAutomationEnabled,
                                    onSyncContextualSensors = { viewModel.syncVisualHardwareAndContext(notify = true) },
                                    defaultRingtone = uiState.defaultRingtone,
                                    onDefaultRingtoneChanged = viewModel::setDefaultRingtone,
                                    onPreviewRingtone = viewModel::previewRingtone,
                                    onSimulateIncomingCall = viewModel::simulateDefaultIncomingCall,
                                    simHardwareStatus = uiState.simHardwareStatus,
                                    onSelectSimLine = viewModel::setPreferredSimLine,
                                    onRescanSimHardware = { viewModel.refreshSimAndEsimHardware(notify = true) }
                                )
                            }
                        }
                    }

                    // --- Hidden Codes Modal (Hardware OEM / Developer Mode) ---
                    if (uiState.isHiddenCodesModalOpen) {
                        HiddenCodesModal(
                            selectedBrand = uiState.selectedDeviceBrand,
                            onBrandChanged = viewModel::setSelectedDeviceBrand,
                            onSelectCodeForDialer = { code ->
                                viewModel.loadSecretCodeIntoDialer(code)
                                currentTab = 1 // Navigate directly to Teclado (dialer) tab
                            },
                            appThemeMode = uiState.appThemeMode,
                            onDismiss = { viewModel.setHiddenCodesModalOpen(false) }
                        )
                    }

                    // --- Fullscreen Active Call Overlay ---
                    AnimatedVisibility(
                        visible = uiState.activeCall.isInCall,
                        enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
                        exit = fadeOut() + slideOutVertically(targetOffsetY = { it })
                    ) {
                        ActiveCallOverlay(
                            activeCall = uiState.activeCall,
                            liveWaveforms = uiState.liveWaveformAmplitudes,
                            isDark = isDark,
                            onAnswerCall = viewModel::answerIncomingCall,
                            onRejectCall = viewModel::rejectIncomingCall,
                            onToggleRecording = viewModel::toggleCallRecording,
                            onToggleMute = viewModel::toggleMute,
                            onToggleSpeaker = viewModel::toggleSpeaker,
                            onToggleHold = viewModel::toggleHold,
                            onToggleKeypad = viewModel::toggleInCallKeypad,
                            onToggleAudioPrivacy = viewModel::toggleInCallAudioPrivacy,
                            onAppendDtmf = viewModel::appendDtmf,
                            onEndCall = viewModel::endCall
                        )
                    }
                }
            }
        }
    }
}
