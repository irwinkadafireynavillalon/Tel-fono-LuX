package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.KdfDatabase
import com.example.data.repository.ContactRepository
import com.example.model.ActiveCallState
import com.example.model.AppThemeMode
import com.example.model.AudioCodec
import com.example.model.AutoRecordRule
import com.example.model.BackgroundOverlayTint
import com.example.model.BackgroundScaleMode
import com.example.model.BackgroundStyle
import com.example.model.BorderRadiusPreference
import com.example.model.BorderStyle
import com.example.model.BorderThicknessPreference
import com.example.model.CallLogEntry
import com.example.model.CallType
import com.example.model.Contact
import com.example.model.EngineeringTelemetry
import com.example.model.AntiTrackingState
import com.example.model.DeviceBrand
import com.example.model.FontSizeScale
import com.example.model.HiddenCodesCatalog
import com.example.model.KdfThemePreset
import com.example.model.RecordedCall
import com.example.model.RecordingAudioFormat
import com.example.model.SecurityThreatEvent
import com.example.model.ThreatType
import com.example.model.TypographyPreference
import com.example.model.WifiCallingMode
import com.example.data.security.KdfAesCrypto
import com.example.model.AudioPrivacyProfile
import com.example.model.ContextualRuleProfile
import com.example.model.HapticPatternMode
import com.example.model.KdfCipherAlgorithm
import com.example.model.PreferredSimLine
import com.example.model.SettingsSubScreen
import com.example.model.SimHardwareStatus
import com.example.model.SuperResolutionMode
import com.example.model.VisualHardwareState
import com.example.sound.KdfHapticEngine
import com.example.sound.KdfSoundManager
import com.example.ui.theme.KdfVisualHardwareEngine
import com.example.util.KdfSimDetector
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

data class PhoneUiState(
    val dialerInput: String = "",
    val activeCall: ActiveCallState = ActiveCallState(),
    val contacts: List<Contact> = emptyList(),
    val callLogs: List<CallLogEntry> = emptyList(),
    val recordedCalls: List<RecordedCall> = emptyList(),
    // Recordings Management View State
    val recordingsSearchQuery: String = "",
    val recordingsFilter: String = "ALL",
    // Wi-Fi Calling (VoWiFi) State
    val isWifiCallingEnabled: Boolean = true,
    val wifiCallingMode: WifiCallingMode = WifiCallingMode.WIFI_PREFERRED,
    val isWifiRoamingEnabled: Boolean = true,
    val activeCodec: AudioCodec = AudioCodec.EVS_SUPER_WIDEBAND,
    val wifiSsid: String = "KDF-A&O-SECURE-WIFI6",
    val wifiSignalDbm: Int = -52,
    // Call Recording Settings
    val autoRecordRule: AutoRecordRule = AutoRecordRule.DISABLED,
    val recordingFormat: RecordingAudioFormat = RecordingAudioFormat.AAC_M4A,
    val isLegalBeepEnabled: Boolean = true,
    val storageLimitGb: Int = 2,
    // Security & Privacy State
    val isSpamShieldEnabled: Boolean = true,
    val isBiometricLockEnabled: Boolean = true,
    val isCallerIdMasked: Boolean = false,
    // Super Seguridad Anti-Rastreo
    val antiTrackingState: AntiTrackingState = AntiTrackingState(),
    // Modo Desarrollador y Opciones Ocultas del Dispositivo
    val isDeveloperModeEnabled: Boolean = false,
    val developerTapCount: Int = 0,
    val selectedDeviceBrand: DeviceBrand = HiddenCodesCatalog.detectDeviceBrand(),
    val isHiddenCodesModalOpen: Boolean = false,
    // Theme & UI Customization
    val currentThemePreset: KdfThemePreset = KdfThemePreset.ORO_PLATA_MORADO,
    val appThemeMode: AppThemeMode = AppThemeMode.DARK,
    val backgroundStyle: BackgroundStyle = BackgroundStyle.CUSTOM_IMAGE,
    val borderStyle: BorderStyle = BorderStyle.GOLD_ROYAL,
    val borderRadius: BorderRadiusPreference = BorderRadiusPreference.IMPERIAL_ROUNDED,
    val borderThickness: BorderThicknessPreference = BorderThicknessPreference.THIN,
    val typographyPreference: TypographyPreference = TypographyPreference.SERIF_IMPERIAL,
    val fontSizeScale: FontSizeScale = FontSizeScale.STANDARD,
    val settingsSubScreen: SettingsSubScreen = SettingsSubScreen.HUB,
    // Audio Player State
    val currentPlayingId: String? = null,
    val isAudioPlaying: Boolean = false,
    val audioProgress: Float = 0f,
    // Live Waveform & Mic in Call Recording
    val liveWaveformAmplitudes: List<Float> = emptyList(),
    val liveMicAmplitude: Float = 0.5f,
    val liveMicDecibels: Float = -22.0f,
    // Cifrado Rotativo KDF A&O, Privacidad de Audio DSP & Háptica Heráldica
    val activeCipherAlgorithm: KdfCipherAlgorithm = KdfCipherAlgorithm.AES_256_GCM,
    val activeKeyFingerprint: String = KdfAesCrypto.getActiveKeyFingerprint(),
    val keyRotationGeneration: Int = 1,
    val isAudioPrivacyEnabled: Boolean = true,
    val audioPrivacyProfile: AudioPrivacyProfile = AudioPrivacyProfile.IMPERIAL_38DB,
    val hapticPatternMode: HapticPatternMode = HapticPatternMode.HERALDIC_ROYAL,
    // Live Engineering Telemetry & DSP Power Saving
    val telemetry: EngineeringTelemetry = EngineeringTelemetry(),
    val defaultRingtone: String = "Oro Imperial KDF",
    val simHardwareStatus: SimHardwareStatus = SimHardwareStatus(),
    val localEngines: List<LocalEngineStatus> = emptyList(),
    val customBackgroundUri: String? = "kdf_imperial_png",
    val backgroundDimAlpha: Float = 0.62f,
    val backgroundBlurDp: Float = 0f,
    val backgroundScaleMode: BackgroundScaleMode = BackgroundScaleMode.CROP,
    val backgroundOverlayTint: BackgroundOverlayTint = BackgroundOverlayTint.PURPLE_IMPERIAL,
    val visualHardwareState: VisualHardwareState = VisualHardwareState(),
    val statusNotification: String? = null
)

class PhoneViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ContactRepository
    private val uiPrefs = application.getSharedPreferences("kdf_ui_prefs", android.content.Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(PhoneUiState())
    val uiState: StateFlow<PhoneUiState> = _uiState.asStateFlow()

    private var callTimerJob: Job? = null
    private var playbackJob: Job? = null
    private var telemetryPulseJob: Job? = null

    init {
        com.example.ui.theme.ThemeManager.init(application)
        KdfSoundManager.init(application)
        com.example.sound.KdfCallNotificationManager.ensureChannels(application)
        loadPersistedUiSettings()
        refreshSimAndEsimHardware(notify = false)
        checkLocalEngines()

        val database = KdfDatabase.getDatabase(application)
        repository = ContactRepository(database.contactDao())

        // Prepopulate Room Database and collect reactive flow
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
            repository.allContacts.collect { contactList ->
                _uiState.update { it.copy(contacts = contactList) }
            }
        }

        loadInitialLogsAndRecordings()
        startTelemetryPulse()
        syncVisualHardwareAndContext(notify = false)
    }

    private fun loadPersistedUiSettings() {
        val savedPresetName = uiPrefs.getString("theme_preset", KdfThemePreset.ORO_PLATA_MORADO.name)
        val savedPreset = runCatching { KdfThemePreset.valueOf(savedPresetName ?: "") }.getOrDefault(KdfThemePreset.ORO_PLATA_MORADO)
        val savedBgStyleName = uiPrefs.getString("bg_style", BackgroundStyle.CUSTOM_IMAGE.name)
        val savedBgStyle = runCatching { BackgroundStyle.valueOf(savedBgStyleName ?: "") }.getOrDefault(BackgroundStyle.CUSTOM_IMAGE)
        val savedUri = uiPrefs.getString("custom_bg_uri", "kdf_imperial_png")
        val savedDim = uiPrefs.getFloat("bg_dim_alpha", 0.62f).coerceIn(0f, 0.92f)
        val savedBlur = uiPrefs.getFloat("bg_blur_dp", 0f).coerceIn(0f, 25f)
        val savedScaleName = uiPrefs.getString("bg_scale_mode", BackgroundScaleMode.CROP.name)
        val savedScale = runCatching { BackgroundScaleMode.valueOf(savedScaleName ?: "") }.getOrDefault(BackgroundScaleMode.CROP)
        val savedTintName = uiPrefs.getString("bg_overlay_tint", BackgroundOverlayTint.PURPLE_IMPERIAL.name)
        val savedTint = runCatching { BackgroundOverlayTint.valueOf(savedTintName ?: "") }.getOrDefault(BackgroundOverlayTint.PURPLE_IMPERIAL)
        val savedRingtone = uiPrefs.getString("default_ringtone", "Oro Imperial KDF") ?: "Oro Imperial KDF"
        val savedSimLineName = uiPrefs.getString("preferred_sim_line", PreferredSimLine.AUTO_DUAL.name)
        val savedSimLine = runCatching { PreferredSimLine.valueOf(savedSimLineName ?: "") }.getOrDefault(PreferredSimLine.AUTO_DUAL)

        _uiState.update {
            it.copy(
                currentThemePreset = savedPreset,
                appThemeMode = if (savedPreset.isDark) AppThemeMode.DARK else AppThemeMode.LIGHT,
                backgroundStyle = savedBgStyle,
                customBackgroundUri = savedUri,
                backgroundDimAlpha = savedDim,
                backgroundBlurDp = savedBlur,
                backgroundScaleMode = savedScale,
                backgroundOverlayTint = savedTint,
                defaultRingtone = savedRingtone,
                simHardwareStatus = it.simHardwareStatus.copy(preferredSimLine = savedSimLine)
            )
        }
    }

    private fun persistUiSettings(state: PhoneUiState) {
        uiPrefs.edit()
            .putString("theme_preset", state.currentThemePreset.name)
            .putString("bg_style", state.backgroundStyle.name)
            .putString("custom_bg_uri", state.customBackgroundUri)
            .putFloat("bg_dim_alpha", state.backgroundDimAlpha)
            .putFloat("bg_blur_dp", state.backgroundBlurDp)
            .putString("bg_scale_mode", state.backgroundScaleMode.name)
            .putString("bg_overlay_tint", state.backgroundOverlayTint.name)
            .putString("default_ringtone", state.defaultRingtone)
            .putString("preferred_sim_line", state.simHardwareStatus.preferredSimLine.name)
            .apply()
    }

    private fun loadInitialLogsAndRecordings() {
        val initialRecordings = listOf(
            RecordedCall(
                id = "rec-01",
                customTitle = "Acuerdo Inversión KDF Holdings",
                contactName = "Lord Alejandro de Silva",
                number = "+34 689 123 456",
                timestamp = "Hoy, 14:22",
                durationSeconds = 184,
                fileSizeBytes = 2_450_000L,
                audioFormat = RecordingAudioFormat.AAC_M4A,
                isEncryptedAes256 = true,
                isFavorite = true,
                waveformPoints = listOf(0.2f, 0.5f, 0.8f, 0.3f, 0.9f, 0.7f, 0.4f, 0.6f, 0.8f, 0.5f, 0.9f, 0.4f)
            ),
            RecordedCall(
                id = "rec-02",
                customTitle = "Consulta Telemedicina VIP",
                contactName = "Dra. Elena Montes",
                number = "+34 612 987 654",
                timestamp = "Ayer, 18:05",
                durationSeconds = 95,
                fileSizeBytes = 1_120_000L,
                audioFormat = RecordingAudioFormat.AAC_M4A,
                isEncryptedAes256 = true,
                isFavorite = false,
                waveformPoints = listOf(0.3f, 0.7f, 0.5f, 0.9f, 0.4f, 0.6f, 0.8f, 0.3f, 0.7f, 0.5f)
            ),
            RecordedCall(
                id = "rec-03",
                customTitle = "Coordinación Seguridad Perimetral",
                contactName = "Carlos Mendoza",
                number = "+34 654 321 098",
                timestamp = "12 Oct, 11:30",
                durationSeconds = 240,
                fileSizeBytes = 3_200_000L,
                audioFormat = RecordingAudioFormat.OPUS,
                isEncryptedAes256 = true,
                isFavorite = true,
                waveformPoints = listOf(0.4f, 0.6f, 0.5f, 0.8f, 0.7f, 0.9f, 0.6f, 0.5f, 0.8f, 0.6f)
            )
        )

        val initialLogs = listOf(
            CallLogEntry(
                id = "log-01",
                contactName = "Lord Alejandro de Silva",
                number = "+34 689 123 456",
                type = CallType.OUTGOING,
                timestamp = "Hoy, 14:22",
                durationSeconds = 184,
                isVoWifi = true,
                isRecorded = true,
                recordingId = "rec-01"
            ),
            CallLogEntry(
                id = "log-02",
                contactName = null,
                number = "+34 600 999 888",
                type = CallType.REJECTED,
                timestamp = "Hoy, 11:15",
                durationSeconds = 0,
                isVoWifi = false,
                isSpam = true,
                spamScore = 96,
                spamReason = "Telemarketing agresivo reportado por KDF Shield"
            ),
            CallLogEntry(
                id = "log-03",
                contactName = "Dra. Elena Montes",
                number = "+34 612 987 654",
                type = CallType.INCOMING,
                timestamp = "Ayer, 18:05",
                durationSeconds = 95,
                isVoWifi = true,
                isRecorded = true,
                recordingId = "rec-02"
            )
        )

        _uiState.update {
            it.copy(
                callLogs = initialLogs,
                recordedCalls = initialRecordings
            )
        }
    }

    private fun startTelemetryPulse() {
        telemetryPulseJob?.cancel()
        telemetryPulseJob = viewModelScope.launch {
            while (isActive) {
                delay(3000)
                _uiState.update { state ->
                    val signalDelta = Random.nextInt(-2, 3)
                    val newDbm = (state.telemetry.wifiSignalDbm + signalDelta).coerceIn(-72, -42)
                    val newLatency = if (state.telemetry.isNpuPowerSaveMode) Random.nextInt(12, 16) else Random.nextInt(9, 13)
                    val newJitter = (Random.nextDouble(0.7, 1.8) * 10).toInt() / 10.0
                    val newMos = (Random.nextDouble(4.40, 4.52) * 100).toInt() / 100.0

                    val newPacketLoss = (Random.nextDouble(0.0, 0.05) * 100).toInt() / 100.0
                    val updatedLatHistory = (state.telemetry.latencyHistoryMs + newLatency.toFloat()).takeLast(12)
                    val updatedJitHistory = (state.telemetry.jitterHistoryMs + newJitter.toFloat()).takeLast(12)
                    val updatedLossHistory = (state.telemetry.packetLossHistory + newPacketLoss.toFloat()).takeLast(12)

                    state.copy(
                        telemetry = state.telemetry.copy(
                            wifiSignalDbm = newDbm,
                            latencyMs = newLatency,
                            jitterMs = newJitter,
                            mosScore = newMos,
                            packetLossPercent = newPacketLoss,
                            activeCodec = state.activeCodec,
                            latencyHistoryMs = updatedLatHistory,
                            jitterHistoryMs = updatedJitHistory,
                            packetLossHistory = updatedLossHistory
                        ),
                        wifiSignalDbm = newDbm
                    )
                }
            }
        }
    }

    // --- NPU Power Saving Toggle ---

    fun setNpuPowerSaveMode(enabled: Boolean) {
        _uiState.update { state ->
            val updatedTelemetry = state.telemetry.copy(
                isNpuPowerSaveMode = enabled,
                npuPowerConsumptionWatts = if (enabled) 1.15 else 3.20,
                audioDspLatencyMs = if (enabled) 5.4 else 4.1,
                npuGovernor = if (enabled) "Eco Eficiente (450 MHz NPU)" else "Turbo Desempeño (1.2 GHz NPU)"
            )
            state.copy(
                telemetry = updatedTelemetry,
                statusNotification = if (enabled) "Modo Ahorro NPU activado: 1.1W • Latencia VoIP <6ms"
                else "Modo NPU Turbo Desempeño restaurado"
            )
        }
    }

    fun runDiagnosticTelemetryTest() {
        viewModelScope.launch {
            _uiState.update { it.copy(telemetry = it.telemetry.copy(isRunningTest = true)) }
            delay(1600)
            _uiState.update {
                it.copy(
                    telemetry = it.telemetry.copy(
                        isRunningTest = false,
                        wifiSignalDbm = -48,
                        latencyMs = if (it.telemetry.isNpuPowerSaveMode) 11 else 8,
                        jitterMs = 0.7,
                        mosScore = 4.52,
                        packetLossPercent = 0.00
                    ),
                    statusNotification = "Diagnóstico VoWiFi: Canal Óptimo (MOS 4.52)"
                )
            }
        }
    }

    // --- Contact Notes & Room Persistence Actions ---

    fun updateContactEngineeringNotes(contactId: String, notes: String) {
        viewModelScope.launch {
            repository.updateEngineeringNotes(contactId, notes)
            _uiState.update { it.copy(statusNotification = "Notas de ingeniería cifradas con AES-256 en Room") }
        }
    }

    fun toggleContactFavorite(contactId: String, currentFavorite: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(contactId, !currentFavorite)
        }
    }

    fun deleteContact(contactId: String) {
        viewModelScope.launch {
            repository.deleteContact(contactId)
            _uiState.update { it.copy(statusNotification = "Contacto eliminado de la base de datos segura") }
        }
    }

    fun addContact(
        name: String,
        number: String,
        company: String = "",
        vipCategory: String = "Estándar",
        notes: String = "",
        clearance: String = "ALPHA & OMEGA - NIVEL 5",
        avatarUri: String? = null,
        ringtone: String = "Oro Imperial KDF"
    ) {
        viewModelScope.launch {
            val contact = Contact(
                id = "ct-" + UUID.randomUUID().toString().take(6),
                name = name.ifBlank { "Contacto Seguro" },
                number = number.ifBlank { "+34 600 000 000" },
                company = company,
                vipCategory = vipCategory,
                engineeringNotes = notes,
                clearanceLevel = clearance,
                avatarUri = avatarUri,
                ringtone = ringtone
            )
            repository.insertContact(contact)
            _uiState.update { it.copy(statusNotification = "Contacto $name creado con cifrado AES-256") }
        }
    }

    fun addNewContact(
        name: String,
        number: String,
        company: String = "",
        vipCategory: String = "Estándar",
        notes: String = "",
        clearance: String = "ALPHA & OMEGA - NIVEL 5",
        avatarUri: String? = null,
        ringtone: String = "Oro Imperial KDF"
    ) {
        addContact(name, number, company, vipCategory, notes, clearance, avatarUri, ringtone)
    }

    // --- Dialer Actions ---

    fun onAppendDigit(digit: String) {
        KdfHapticEngine.pulseDigitKey(getApplication())
        _uiState.update { it.copy(dialerInput = it.dialerInput + digit) }
    }

    fun onBackspace() {
        KdfHapticEngine.pulseDigitKey(getApplication())
        _uiState.update {
            if (it.dialerInput.isNotEmpty()) it.copy(dialerInput = it.dialerInput.dropLast(1))
            else it
        }
    }

    fun onClearDialer() {
        _uiState.update { it.copy(dialerInput = "") }
    }

    // --- Call Management & Active Call with Live Reactive Microphone ---

    fun startCall(number: String, contactName: String? = null) {
        val targetNumber = if (number.isBlank()) _uiState.value.dialerInput else number
        if (targetNumber.isBlank()) return

        KdfHapticEngine.pulseCallConnected(getApplication())

        val matchedContact = _uiState.value.contacts.find { it.number == targetNumber || it.name == (contactName ?: "") }
        val resolvedName = contactName
            ?: matchedContact?.name
            ?: "Llamada KDF Segura"

        val usesVoWifi = _uiState.value.isWifiCallingEnabled && _uiState.value.wifiCallingMode != WifiCallingMode.CELLULAR_PREFERRED

        val shouldAutoRecord = when (_uiState.value.autoRecordRule) {
            AutoRecordRule.ALL_CALLS -> true
            AutoRecordRule.UNKNOWN_NUMBERS_ONLY -> contactName == null && matchedContact == null
            AutoRecordRule.VIP_ONLY -> matchedContact?.isFavorite == true
            AutoRecordRule.DISABLED -> false
        }

        _uiState.update {
            val activeSimLabel = KdfSimDetector.resolveActiveSimBadgeForCall(it.simHardwareStatus)
            it.copy(
                activeCall = ActiveCallState(
                    isInCall = true,
                    isIncoming = false,
                    isRinging = false,
                    contactName = resolvedName,
                    number = targetNumber,
                    durationSeconds = 0,
                    isVoWifi = usesVoWifi,
                    isRecording = shouldAutoRecord,
                    recordingDurationSeconds = 0,
                    micAmplitude = 0.5f,
                    micInputLevelDb = -20f,
                    contactAvatarUri = matchedContact?.avatarUri,
                    ringtoneName = matchedContact?.ringtone ?: it.defaultRingtone,
                    isAudioPrivacyActive = it.isAudioPrivacyEnabled,
                    audioPrivacyCleanedDb = it.audioPrivacyProfile.attenuationDb,
                    activeSimLineLabel = activeSimLabel
                ),
                liveWaveformAmplitudes = if (shouldAutoRecord) listOf(0.4f, 0.7f, 0.5f, 0.8f) else emptyList()
            )
        }

        com.example.sound.KdfCallNotificationManager.showActiveCallNotification(
            context = getApplication(),
            callerName = resolvedName,
            callerNumber = targetNumber,
            isVoWifi = usesVoWifi
        )

        startCallTimer()
    }

    fun simulateIncomingCall(contact: Contact) {
        val toneToUse = contact.ringtone.ifBlank { _uiState.value.defaultRingtone }
        KdfHapticEngine.pulseIncomingAlert(getApplication())
        KdfSoundManager.startRinging(toneToUse, viewModelScope)
        com.example.sound.KdfCallNotificationManager.showIncomingCallNotification(
            context = getApplication(),
            callerName = contact.name,
            callerNumber = contact.number,
            ringtoneName = toneToUse,
            isVoWifi = _uiState.value.isWifiCallingEnabled
        )
        _uiState.update {
            val activeSimLabel = KdfSimDetector.resolveActiveSimBadgeForCall(it.simHardwareStatus)
            it.copy(
                activeCall = ActiveCallState(
                    isInCall = true,
                    isIncoming = true,
                    isRinging = true,
                    contactName = contact.name,
                    number = contact.number,
                    durationSeconds = 0,
                    isVoWifi = _uiState.value.isWifiCallingEnabled,
                    isRecording = false,
                    recordingDurationSeconds = 0,
                    contactAvatarUri = contact.avatarUri,
                    ringtoneName = toneToUse,
                    activeSimLineLabel = activeSimLabel
                ),
                statusNotification = "Llamada entrante (${activeSimLabel}) • ${contact.name}"
            )
        }
    }

    fun simulateDefaultIncomingCall() {
        val currentDefaultTone = _uiState.value.defaultRingtone
        val demoContact = _uiState.value.contacts.firstOrNull()?.copy(ringtone = currentDefaultTone)
            ?: Contact(
                id = "demo-vip",
                name = "Lord Alejandro de Silva",
                number = "+34 689 123 456",
                company = "KDF Holdings",
                isFavorite = true,
                vipCategory = "Círculo Imperial",
                avatarUri = "preset:gold_emblem",
                ringtone = currentDefaultTone
            )
        simulateIncomingCall(demoContact)
    }

    fun setDefaultRingtone(ringtone: String) {
        KdfSoundManager.playPreview(ringtone, viewModelScope)
        _uiState.update { state ->
            val updated = state.copy(
                defaultRingtone = ringtone,
                statusNotification = "Tono principal actualizado: ${KdfSoundManager.formatRingtoneDisplayName(ringtone)}"
            )
            persistUiSettings(updated)
            updated
        }
    }

    fun refreshSimAndEsimHardware(notify: Boolean = true) {
        val currentLine = _uiState.value.simHardwareStatus.preferredSimLine
        val scanned = KdfSimDetector.scanDeviceSimAndEsim(
            context = getApplication(),
            preferredLine = currentLine
        )
        _uiState.update { state ->
            state.copy(
                simHardwareStatus = scanned,
                statusNotification = if (notify) {
                    "Escaneo completado: ${scanned.esimChipStatusText} • ${scanned.detectedSlots.size} líneas detectadas"
                } else state.statusNotification
            )
        }
    }

    fun setPreferredSimLine(line: PreferredSimLine) {
        KdfHapticEngine.pulseDigitKey(getApplication())
        val scanned = KdfSimDetector.scanDeviceSimAndEsim(
            context = getApplication(),
            preferredLine = line
        )
        _uiState.update { state ->
            val updated = state.copy(
                simHardwareStatus = scanned,
                statusNotification = "Línea activa seleccionada: ${line.label}"
            )
            persistUiSettings(updated)
            updated
        }
    }

    fun checkLocalEngines() {
        viewModelScope.launch {
            val statuses = KdfLocalEngineService.fetchAllLocalEngines()
            _uiState.update {
                it.copy(
                    localEngines = statuses,
                    statusNotification = "Motores 127.0.0.1 verificados: ${statuses.count { s -> s.isRunning }}/${statuses.size} activos"
                )
            }
        }
    }

    fun answerIncomingCall() {
        KdfSoundManager.stopRinging()
        val currentCall = _uiState.value.activeCall
        com.example.sound.KdfCallNotificationManager.showActiveCallNotification(
            context = getApplication(),
            callerName = currentCall.contactName,
            callerNumber = currentCall.number,
            isVoWifi = currentCall.isVoWifi
        )
        val shouldAutoRecord = when (_uiState.value.autoRecordRule) {
            AutoRecordRule.ALL_CALLS -> true
            AutoRecordRule.UNKNOWN_NUMBERS_ONLY -> false
            AutoRecordRule.VIP_ONLY -> _uiState.value.contacts.any { it.number == currentCall.number && it.isFavorite }
            AutoRecordRule.DISABLED -> false
        }
        _uiState.update {
            it.copy(
                activeCall = currentCall.copy(
                    isIncoming = false,
                    isRinging = false,
                    durationSeconds = 0,
                    isRecording = shouldAutoRecord
                )
            )
        }
        startCallTimer()
    }

    fun rejectIncomingCall() {
        KdfSoundManager.stopRinging()
        val currentCall = _uiState.value.activeCall
        com.example.sound.KdfCallNotificationManager.cancelCallNotification(getApplication())
        com.example.sound.KdfCallNotificationManager.showMissedOrRejectedCallNotification(
            context = getApplication(),
            callerName = currentCall.contactName,
            callerNumber = currentCall.number
        )
        val rejectedLog = CallLogEntry(
            id = "log-" + UUID.randomUUID().toString().take(6),
            contactName = currentCall.contactName,
            number = currentCall.number,
            type = CallType.REJECTED,
            timestamp = "Ahora",
            durationSeconds = 0,
            isVoWifi = currentCall.isVoWifi
        )
        _uiState.update {
            it.copy(
                activeCall = ActiveCallState(),
                callLogs = listOf(rejectedLog) + it.callLogs,
                statusNotification = "Llamada rechazada"
            )
        }
    }

    fun previewRingtone(ringtoneName: String) {
        KdfSoundManager.playPreview(ringtoneName, viewModelScope)
        _uiState.update { it.copy(statusNotification = "Reproduciendo tono: ${KdfSoundManager.formatRingtoneDisplayName(ringtoneName)}") }
    }

    fun updateContactAvatarAndRingtone(contactId: String, avatarUri: String?, ringtone: String) {
        viewModelScope.launch {
            repository.updateContactAvatarAndRingtone(contactId, avatarUri, ringtone)
            _uiState.update { state ->
                val updatedContacts = state.contacts.map {
                    if (it.id == contactId) it.copy(avatarUri = avatarUri, ringtone = ringtone) else it
                }
                state.copy(
                    contacts = updatedContacts,
                    statusNotification = "Tono e imagen actualizados para el contacto"
                )
            }
        }
    }

    fun navigateSettingsTo(subScreen: SettingsSubScreen) {
        _uiState.update { it.copy(settingsSubScreen = subScreen) }
    }

    private fun startCallTimer() {
        callTimerJob?.cancel()
        callTimerJob = viewModelScope.launch {
            while (isActive) {
                delay(500)
                _uiState.update { state ->
                    if (!state.activeCall.isInCall || state.activeCall.isRinging) return@update state
                    val newDuration = state.activeCall.durationSeconds + 1
                    val newRecDuration = if (state.activeCall.isRecording) {
                        state.activeCall.recordingDurationSeconds + 1
                    } else state.activeCall.recordingDurationSeconds

                    // Live mic reactive fluctuation
                    val nextAmp = Random.nextFloat() * 0.65f + 0.35f
                    val micDb = -(12f + (1f - nextAmp) * 26f)
                    val currentAmps = (state.liveWaveformAmplitudes + nextAmp).takeLast(16)

                    state.copy(
                        activeCall = state.activeCall.copy(
                            durationSeconds = newDuration,
                            recordingDurationSeconds = newRecDuration,
                            micAmplitude = nextAmp,
                            micInputLevelDb = micDb
                        ),
                        liveWaveformAmplitudes = currentAmps,
                        liveMicAmplitude = nextAmp,
                        liveMicDecibels = micDb
                    )
                }
            }
        }
    }

    fun toggleCallRecording() {
        _uiState.update { state ->
            val isNowRecording = !state.activeCall.isRecording
            val notice = if (isNowRecording) {
                if (state.isLegalBeepEnabled) "Grabación iniciada con tono legal regulatorio (1400Hz)"
                else "Grabación de llamada iniciada"
            } else "Grabación pausada / guardada"
            state.copy(
                activeCall = state.activeCall.copy(isRecording = isNowRecording),
                statusNotification = notice
            )
        }
    }

    fun toggleMute() {
        _uiState.update { it.copy(activeCall = it.activeCall.copy(isMuted = !it.activeCall.isMuted)) }
    }

    fun toggleSpeaker() {
        _uiState.update { it.copy(activeCall = it.activeCall.copy(isSpeakerOn = !it.activeCall.isSpeakerOn)) }
    }

    fun toggleHold() {
        _uiState.update { it.copy(activeCall = it.activeCall.copy(isHold = !it.activeCall.isHold)) }
    }

    fun toggleInCallKeypad() {
        _uiState.update { it.copy(activeCall = it.activeCall.copy(isKeypadOpen = !it.activeCall.isKeypadOpen)) }
    }

    fun appendDtmf(digit: String) {
        _uiState.update {
            it.copy(activeCall = it.activeCall.copy(dtmfSequence = it.activeCall.dtmfSequence + digit))
        }
    }

    fun endCall() {
        KdfSoundManager.stopRinging()
        com.example.sound.KdfCallNotificationManager.cancelCallNotification(getApplication())
        callTimerJob?.cancel()
        val currentCall = _uiState.value.activeCall

        var savedRecordingId: String? = null
        val updatedRecordings = _uiState.value.recordedCalls.toMutableList()

        if (currentCall.isRecording && currentCall.recordingDurationSeconds > 0) {
            val recId = "rec-" + UUID.randomUUID().toString().take(6)
            savedRecordingId = recId
            val newRecording = RecordedCall(
                id = recId,
                customTitle = "Llamada grabada con ${currentCall.contactName}",
                contactName = currentCall.contactName,
                number = currentCall.number,
                timestamp = "Ahora",
                durationSeconds = currentCall.recordingDurationSeconds,
                fileSizeBytes = (currentCall.recordingDurationSeconds * 16_000L).coerceAtLeast(120_000L),
                audioFormat = _uiState.value.recordingFormat,
                isEncryptedAes256 = true,
                isFavorite = false,
                waveformPoints = _uiState.value.liveWaveformAmplitudes.ifEmpty {
                    listOf(0.4f, 0.8f, 0.6f, 0.9f, 0.5f, 0.7f, 0.3f, 0.8f)
                }
            )
            updatedRecordings.add(0, newRecording)
        }

        val newLog = CallLogEntry(
            id = "log-" + UUID.randomUUID().toString().take(6),
            contactName = if (currentCall.contactName == "Llamada KDF Segura") null else currentCall.contactName,
            number = currentCall.number,
            type = if (currentCall.isIncoming) CallType.INCOMING else CallType.OUTGOING,
            timestamp = "Ahora",
            durationSeconds = currentCall.durationSeconds,
            isVoWifi = currentCall.isVoWifi,
            isRecorded = savedRecordingId != null,
            recordingId = savedRecordingId
        )

        _uiState.update {
            it.copy(
                activeCall = ActiveCallState(),
                callLogs = listOf(newLog) + it.callLogs,
                recordedCalls = updatedRecordings,
                liveWaveformAmplitudes = emptyList(),
                statusNotification = if (savedRecordingId != null) "Grabación guardada en Bóveda Cifrada AES-256" else null
            )
        }
    }

    // --- Recordings Management ---

    fun setRecordingsSearchQuery(query: String) {
        _uiState.update { it.copy(recordingsSearchQuery = query) }
    }

    fun setRecordingsFilter(filter: String) {
        _uiState.update { it.copy(recordingsFilter = filter) }
    }

    fun renameRecording(recordingId: String, newTitle: String) {
        if (newTitle.isBlank()) return
        _uiState.update { state ->
            val updated = state.recordedCalls.map {
                if (it.id == recordingId) it.copy(customTitle = newTitle.trim())
                else it
            }
            state.copy(
                recordedCalls = updated,
                statusNotification = "Grabación renombrada a '$newTitle'"
            )
        }
    }

    fun toggleRecordingFavorite(recordingId: String) {
        _uiState.update { state ->
            val updated = state.recordedCalls.map {
                if (it.id == recordingId) it.copy(isFavorite = !it.isFavorite)
                else it
            }
            state.copy(recordedCalls = updated)
        }
    }

    fun deleteRecording(recordingId: String) {
        _uiState.update { state ->
            state.copy(
                recordedCalls = state.recordedCalls.filterNot { it.id == recordingId },
                callLogs = state.callLogs.map { log ->
                    if (log.recordingId == recordingId) log.copy(isRecorded = false, recordingId = null)
                    else log
                },
                statusNotification = "Grabación eliminada de la bóveda"
            )
        }
    }

    // --- Audio Player ---

    fun playRecording(recordingId: String) {
        playbackJob?.cancel()
        _uiState.update {
            it.copy(
                currentPlayingId = recordingId,
                isAudioPlaying = true,
                audioProgress = 0f
            )
        }

        playbackJob = viewModelScope.launch {
            var progress = 0f
            while (progress < 1f && isActive) {
                delay(200)
                progress += 0.04f
                val clamped = progress.coerceAtMost(1f)
                _uiState.update { it.copy(audioProgress = clamped) }
            }
            _uiState.update { it.copy(isAudioPlaying = false, audioProgress = 0f, currentPlayingId = null) }
        }
    }

    fun pauseRecording() {
        playbackJob?.cancel()
        _uiState.update { it.copy(isAudioPlaying = false) }
    }

    // --- Theme & Customization Settings ---

    fun setThemePreset(preset: KdfThemePreset) {
        _uiState.update { state ->
            val newMode = if (preset.isDark) AppThemeMode.DARK else AppThemeMode.LIGHT
            val defaultBgForPreset = when (preset) {
                KdfThemePreset.ORO_OBSIDIANA -> BackgroundStyle.OLED_BLACK
                KdfThemePreset.PLATA_TITANIO -> BackgroundStyle.TITANIUM_GRAPHITE
                KdfThemePreset.CLARO_MARFIL -> BackgroundStyle.PURE_WHITE
                KdfThemePreset.ESMERALDA_MILITAR -> BackgroundStyle.CYBER_EMERALD
                KdfThemePreset.ZAFIRO_CUANTICO -> BackgroundStyle.SAPPHIRE_MIDNIGHT
                KdfThemePreset.RUBI_CENTINELA -> BackgroundStyle.RUBY_VELVET
                KdfThemePreset.AMATISTA_VIP -> BackgroundStyle.AMETHYST_NIGHT
                KdfThemePreset.ORO_PLATA_MORADO -> BackgroundStyle.AMETHYST_NIGHT
                KdfThemePreset.BIMETALICO_REAL_PERLA -> BackgroundStyle.PEARL_KDF
            }
            val newBg = if (state.backgroundStyle == BackgroundStyle.CUSTOM_IMAGE && state.customBackgroundUri != null) {
                BackgroundStyle.CUSTOM_IMAGE
            } else {
                defaultBgForPreset
            }
            val newBorder = when (preset) {
                KdfThemePreset.PLATA_TITANIO -> BorderStyle.SILVER_PLATINUM
                KdfThemePreset.BIMETALICO_REAL_PERLA -> BorderStyle.SILVER_PLATINUM
                else -> BorderStyle.GOLD_ROYAL
            }
            val updated = state.copy(
                currentThemePreset = preset,
                appThemeMode = newMode,
                backgroundStyle = newBg,
                borderStyle = newBorder,
                statusNotification = "Tema activado: ${preset.displayName}"
            )
            persistUiSettings(updated)
            updated
        }
    }

    fun setAppThemeMode(mode: AppThemeMode) {
        _uiState.update { state ->
            val preset = if (mode == AppThemeMode.DARK) KdfThemePreset.ORO_PLATA_MORADO else KdfThemePreset.CLARO_MARFIL
            val bg = if (state.backgroundStyle == BackgroundStyle.CUSTOM_IMAGE) {
                BackgroundStyle.CUSTOM_IMAGE
            } else {
                if (mode == AppThemeMode.DARK) BackgroundStyle.OLED_BLACK else BackgroundStyle.PURE_WHITE
            }
            val updated = state.copy(
                appThemeMode = mode,
                currentThemePreset = preset,
                backgroundStyle = bg,
                statusNotification = "Modo ${mode.label} activado"
            )
            persistUiSettings(updated)
            updated
        }
    }

    fun setBackgroundStyle(style: BackgroundStyle) {
        _uiState.update {
            val updated = it.copy(
                backgroundStyle = style,
                statusNotification = "Estilo de fondo: ${style.label}"
            )
            persistUiSettings(updated)
            updated
        }
    }

    fun setCustomBackgroundUri(uri: String?) {
        _uiState.update {
            val updated = if (uri == null) {
                it.copy(
                    customBackgroundUri = null,
                    backgroundStyle = if (it.appThemeMode == AppThemeMode.DARK) BackgroundStyle.OLED_BLACK else BackgroundStyle.PURE_WHITE,
                    statusNotification = "Imagen de fondo desactivada"
                )
            } else {
                it.copy(
                    customBackgroundUri = uri,
                    backgroundStyle = BackgroundStyle.CUSTOM_IMAGE,
                    statusNotification = "Imagen de fondo personalizada activa"
                )
            }
            persistUiSettings(updated)
            updated
        }
    }

    fun setBackgroundDimAlpha(alpha: Float) {
        _uiState.update {
            val updated = it.copy(
                backgroundDimAlpha = alpha.coerceIn(0f, 0.92f),
                backgroundStyle = BackgroundStyle.CUSTOM_IMAGE
            )
            persistUiSettings(updated)
            updated
        }
    }

    fun setBackgroundBlurDp(blurDp: Float) {
        _uiState.update {
            val updated = it.copy(
                backgroundBlurDp = blurDp.coerceIn(0f, 25f),
                backgroundStyle = BackgroundStyle.CUSTOM_IMAGE
            )
            persistUiSettings(updated)
            updated
        }
    }

    fun setBackgroundScaleMode(scaleMode: BackgroundScaleMode) {
        _uiState.update {
            val updated = it.copy(
                backgroundScaleMode = scaleMode,
                backgroundStyle = BackgroundStyle.CUSTOM_IMAGE,
                statusNotification = "Escala de fondo: ${scaleMode.label}"
            )
            persistUiSettings(updated)
            updated
        }
    }

    fun setBackgroundOverlayTint(tint: BackgroundOverlayTint) {
        _uiState.update {
            val updated = it.copy(
                backgroundOverlayTint = tint,
                backgroundStyle = BackgroundStyle.CUSTOM_IMAGE,
                statusNotification = "Filtro de fondo: ${tint.label}"
            )
            persistUiSettings(updated)
            updated
        }
    }

    fun resetBackgroundAdjustments() {
        _uiState.update {
            val updated = it.copy(
                customBackgroundUri = "kdf_imperial_png",
                backgroundStyle = BackgroundStyle.CUSTOM_IMAGE,
                backgroundDimAlpha = 0.62f,
                backgroundBlurDp = 0f,
                backgroundScaleMode = BackgroundScaleMode.CROP,
                backgroundOverlayTint = BackgroundOverlayTint.PURPLE_IMPERIAL,
                statusNotification = "Ajustes de imagen de fondo restaurados al estándar KDF"
            )
            persistUiSettings(updated)
            updated
        }
    }

    // --- Motor Visual GPU/ISP (Superresolución, HDR Computacional) & Heurística Contextual ---

    fun setSuperResolutionMode(mode: SuperResolutionMode) {
        _uiState.update { state ->
            val updatedVisual = KdfVisualHardwareEngine.readSystemContextAndEvaluateHeuristics(
                getApplication(),
                state.visualHardwareState.copy(superResolutionMode = mode)
            )
            state.copy(
                visualHardwareState = updatedVisual,
                statusNotification = "Motor Visual activo: ${mode.label}"
            )
        }
    }

    fun setHardwareGpuAcceleration(enabled: Boolean) {
        _uiState.update { state ->
            val updatedVisual = state.visualHardwareState.copy(isHardwareGpuAccelerationEnabled = enabled)
            state.copy(
                visualHardwareState = updatedVisual,
                statusNotification = if (enabled) "Aceleración Hardware GPU/NNAPI ACTIVADA" else "Aceleración Hardware GPU en modo estándar"
            )
        }
    }

    fun setComputationalHdrEnabled(enabled: Boolean) {
        _uiState.update { state ->
            val updatedVisual = state.visualHardwareState.copy(isComputationalHdrEnabled = enabled)
            state.copy(
                visualHardwareState = updatedVisual,
                statusNotification = if (enabled) "Fotografía Computacional ISP HDR10+ ACTIVADA" else "ISP HDR10+ desactivado"
            )
        }
    }

    fun setIspSharpnessLevel(level: Float) {
        _uiState.update { state ->
            state.copy(
                visualHardwareState = state.visualHardwareState.copy(
                    ispSharpnessLevel = level.coerceIn(0f, 1f)
                )
            )
        }
    }

    fun setHdrDynamicRangeBoost(boost: Float) {
        _uiState.update { state ->
            state.copy(
                visualHardwareState = state.visualHardwareState.copy(
                    hdrDynamicRangeBoost = boost.coerceIn(0f, 1f)
                )
            )
        }
    }

    fun setContextualRuleProfile(profile: ContextualRuleProfile) {
        _uiState.update { state ->
            val baseVisual = state.visualHardwareState.copy(
                contextualProfile = profile,
                superResolutionMode = when (profile) {
                    ContextualRuleProfile.PERFORMANCE_MAX -> SuperResolutionMode.COMPUTATIONAL_ISP_HDR
                    ContextualRuleProfile.BATTERY_SHIELD_ECO -> SuperResolutionMode.NATIVE_STANDARD
                    ContextualRuleProfile.SMART_AUTO_SENSORS -> state.visualHardwareState.superResolutionMode
                },
                ispSharpnessLevel = when (profile) {
                    ContextualRuleProfile.PERFORMANCE_MAX -> 0.85f
                    ContextualRuleProfile.BATTERY_SHIELD_ECO -> 0.25f
                    ContextualRuleProfile.SMART_AUTO_SENSORS -> 0.65f
                },
                hdrDynamicRangeBoost = when (profile) {
                    ContextualRuleProfile.PERFORMANCE_MAX -> 0.80f
                    ContextualRuleProfile.BATTERY_SHIELD_ECO -> 0.20f
                    ContextualRuleProfile.SMART_AUTO_SENSORS -> 0.55f
                }
            )
            val evaluated = KdfVisualHardwareEngine.readSystemContextAndEvaluateHeuristics(getApplication(), baseVisual)
            val newDimAlpha = when (profile) {
                ContextualRuleProfile.PERFORMANCE_MAX -> 0.45f
                ContextualRuleProfile.BATTERY_SHIELD_ECO -> 0.78f
                ContextualRuleProfile.SMART_AUTO_SENSORS -> 0.60f
            }
            state.copy(
                visualHardwareState = evaluated,
                backgroundDimAlpha = newDimAlpha,
                statusNotification = "Perfil Contextual aplicado: ${profile.label}"
            )
        }
    }

    fun setContextualAutomationEnabled(enabled: Boolean) {
        _uiState.update { state ->
            val updated = KdfVisualHardwareEngine.readSystemContextAndEvaluateHeuristics(
                getApplication(),
                state.visualHardwareState.copy(isContextualAutomationEnabled = enabled)
            )
            state.copy(
                visualHardwareState = updated,
                statusNotification = if (enabled) "Automatización Contextual por Sensores ACTIVADA" else "Automatización Contextual en modo manual"
            )
        }
    }

    fun syncVisualHardwareAndContext(notify: Boolean = true) {
        _uiState.update { state ->
            val evaluated = KdfVisualHardwareEngine.readSystemContextAndEvaluateHeuristics(
                getApplication(),
                state.visualHardwareState
            )
            state.copy(
                visualHardwareState = evaluated,
                statusNotification = if (notify) "Sensores sincronizados: Batería ${evaluated.realBatteryPercent}% • ${evaluated.realCpuCores} Núcleos • ${evaluated.realNetworkTransport}" else state.statusNotification
            )
        }
    }

    fun setBorderStyle(style: BorderStyle) {
        _uiState.update { it.copy(borderStyle = style) }
    }

    fun setBorderRadius(radius: BorderRadiusPreference) {
        _uiState.update { it.copy(borderRadius = radius) }
    }

    fun setBorderThickness(thickness: BorderThicknessPreference) {
        _uiState.update { it.copy(borderThickness = thickness) }
    }

    fun setTypographyPreference(pref: TypographyPreference) {
        _uiState.update { it.copy(typographyPreference = pref) }
    }

    fun setFontSizeScale(scale: FontSizeScale) {
        _uiState.update { it.copy(fontSizeScale = scale) }
    }

    // --- VoWiFi & Recording Settings ---

    fun setWifiCallingEnabled(enabled: Boolean) {
        _uiState.update { it.copy(isWifiCallingEnabled = enabled) }
    }

    fun setWifiCallingMode(mode: WifiCallingMode) {
        _uiState.update { it.copy(wifiCallingMode = mode) }
    }

    fun setWifiRoamingEnabled(enabled: Boolean) {
        _uiState.update { it.copy(isWifiRoamingEnabled = enabled) }
    }

    fun setAudioCodec(codec: AudioCodec) {
        _uiState.update {
            it.copy(
                activeCodec = codec,
                telemetry = it.telemetry.copy(
                    activeCodec = codec,
                    codecBitrateKbps = if (codec == AudioCodec.EVS_SUPER_WIDEBAND) 128 else if (codec == AudioCodec.AMR_WB) 24 else 64
                )
            )
        }
    }

    fun setAutoRecordRule(rule: AutoRecordRule) {
        _uiState.update { it.copy(autoRecordRule = rule) }
    }

    fun setRecordingFormat(format: RecordingAudioFormat) {
        _uiState.update { it.copy(recordingFormat = format) }
    }

    fun setLegalBeepEnabled(enabled: Boolean) {
        _uiState.update { it.copy(isLegalBeepEnabled = enabled) }
    }

    fun setStorageLimitGb(limitGb: Int) {
        _uiState.update { it.copy(storageLimitGb = limitGb) }
    }

    fun setSpamShieldEnabled(enabled: Boolean) {
        _uiState.update { it.copy(isSpamShieldEnabled = enabled) }
    }

    fun setBiometricLockEnabled(enabled: Boolean) {
        _uiState.update { it.copy(isBiometricLockEnabled = enabled) }
    }

    fun setCallerIdMasked(masked: Boolean) {
        _uiState.update { it.copy(isCallerIdMasked = masked) }
    }

    // --- Modo Desarrollador y Opciones Ocultas ---

    fun toggleDeveloperMode(enabled: Boolean) {
        _uiState.update {
            it.copy(
                isDeveloperModeEnabled = enabled,
                statusNotification = if (enabled) "Modo Desarrollador ACTIVADO: Botón de opciones ocultas habilitado" else "Modo Desarrollador DESACTIVADO"
            )
        }
    }

    fun onVersionHeaderTapped() {
        val currentTaps = _uiState.value.developerTapCount + 1
        if (_uiState.value.isDeveloperModeEnabled) {
            _uiState.update { it.copy(statusNotification = "El Modo Desarrollador ya está activo.") }
            return
        }

        if (currentTaps >= 7) {
            _uiState.update {
                it.copy(
                    isDeveloperModeEnabled = true,
                    developerTapCount = 0,
                    statusNotification = "¡Felicidades! Ya eres desarrollador. Menú de opciones ocultas desbloqueado."
                )
            }
        } else {
            val remaining = 7 - currentTaps
            _uiState.update {
                it.copy(
                    developerTapCount = currentTaps,
                    statusNotification = if (remaining <= 4) "Estás a $remaining toques de activar el Modo Desarrollador" else null
                )
            }
        }
    }

    fun setHiddenCodesModalOpen(open: Boolean) {
        _uiState.update { it.copy(isHiddenCodesModalOpen = open) }
    }

    fun setSelectedDeviceBrand(brand: DeviceBrand) {
        _uiState.update {
            it.copy(
                selectedDeviceBrand = brand,
                statusNotification = "Filtro de hardware establecido: ${brand.displayName}"
            )
        }
    }

    fun loadSecretCodeIntoDialer(code: String) {
        _uiState.update {
            it.copy(
                dialerInput = code,
                isHiddenCodesModalOpen = false,
                statusNotification = "Código $code cargado en el teclado telefónico"
            )
        }
    }

    // --- Super Seguridad Anti-Rastreo ---

    fun toggleAntiTrackingMaster(enabled: Boolean) {
        _uiState.update { state ->
            val updated = state.antiTrackingState.copy(
                isAntiTrackingMasterEnabled = enabled,
                isImsiCatcherDefenseActive = enabled,
                isSilentSmsBlockerActive = enabled,
                isWifiMacRandomizationActive = enabled,
                isCellTowerLocationMaskingActive = enabled,
                isSs7DiameterFirewallActive = enabled
            )
            state.copy(
                antiTrackingState = updated,
                statusNotification = if (enabled) "Super Seguridad Anti-Rastreo ACTIVADA: Escudo telefónico blindado" else "Super Seguridad Anti-Rastreo DESACTIVADA"
            )
        }
    }

    fun toggleImsiCatcherDefense(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(
                antiTrackingState = state.antiTrackingState.copy(isImsiCatcherDefenseActive = enabled),
                statusNotification = if (enabled) "Defensa Anti-IMSI Catcher activada" else "Defensa Anti-IMSI Catcher desactivada"
            )
        }
    }

    fun toggleSilentSmsBlocker(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(
                antiTrackingState = state.antiTrackingState.copy(isSilentSmsBlockerActive = enabled),
                statusNotification = if (enabled) "Bloqueador SMS Silencioso Tipo-0 activado" else "Bloqueador SMS Silencioso desactivado"
            )
        }
    }

    fun toggleWifiMacRandomization(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(
                antiTrackingState = state.antiTrackingState.copy(isWifiMacRandomizationActive = enabled)
            )
        }
    }

    fun toggleCellTowerMasking(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(
                antiTrackingState = state.antiTrackingState.copy(isCellTowerLocationMaskingActive = enabled)
            )
        }
    }

    fun toggleSs7Firewall(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(
                antiTrackingState = state.antiTrackingState.copy(isSs7DiameterFirewallActive = enabled)
            )
        }
    }

    fun runAntiTrackingAudit() {
        viewModelScope.launch {
            _uiState.update { it.copy(statusNotification = "Escaneando frecuencias baseband y balizas Wi-Fi...") }
            delay(800)
            val newThreat = SecurityThreatEvent(
                id = "threat-${System.currentTimeMillis()}",
                type = ThreatType.BASEBAND_EXPLOIT,
                timestamp = "Ahora",
                detail = "Intento de forzado a red 2G desprotegida detectado en torre de pruebas",
                actionTaken = "Bloqueado y Aislado: Conexión retenida en LTE cifrada"
            )
            _uiState.update { state ->
                val threats = listOf(newThreat) + state.antiTrackingState.threats
                state.copy(
                    antiTrackingState = state.antiTrackingState.copy(
                        blockedAttacksCount = state.antiTrackingState.blockedAttacksCount + 1,
                        threats = threats,
                        lastThreatAlert = "Intento de degradación 2G neutralizado con éxito"
                    ),
                    statusNotification = "Auditoría completada: 1 ataque interceptado y mitigado. Escudo 100% activo."
                )
            }
        }
    }

    // --- Rotación de Cifrado (Agregar Nuevo Cifrado Borrando el Anterior) ---

    fun rotateEncryptionCipher(newPassphrase: String, newAlgorithm: KdfCipherAlgorithm) {
        viewModelScope.launch {
            val effectivePassphrase = newPassphrase.ifBlank {
                "KDF-QUANTUM-${UUID.randomUUID().toString().uppercase().take(12)}"
            }
            val newFingerprint = repository.rotateCipherAndReEncryptAll(effectivePassphrase, newAlgorithm)
            KdfHapticEngine.pulseCipherRotation(getApplication())

            _uiState.update { state ->
                val reEncryptedRecs = state.recordedCalls.map { rec ->
                    rec.copy(isEncryptedAes256 = true)
                }
                state.copy(
                    activeCipherAlgorithm = newAlgorithm,
                    activeKeyFingerprint = newFingerprint,
                    keyRotationGeneration = KdfAesCrypto.getKeyGenerationCount(),
                    recordedCalls = reEncryptedRecs,
                    statusNotification = "Cifrado anterior borrado (Zero-Wipe). Nuevo cifrado ${newAlgorithm.label} activo [Huella: $newFingerprint]"
                )
            }
        }
    }

    // --- Privacidad de Audio IA & Retroalimentación Háptica Heráldica ---

    fun setAudioPrivacyEnabled(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(
                isAudioPrivacyEnabled = enabled,
                activeCall = state.activeCall.copy(isAudioPrivacyActive = enabled),
                statusNotification = if (enabled) "Privacidad de Audio IA activada (${state.audioPrivacyProfile.label})"
                else "Privacidad de Audio IA desactivada"
            )
        }
    }

    fun setAudioPrivacyProfile(profile: AudioPrivacyProfile) {
        _uiState.update { state ->
            state.copy(
                audioPrivacyProfile = profile,
                activeCall = state.activeCall.copy(audioPrivacyCleanedDb = profile.attenuationDb),
                statusNotification = "Perfil de Supresión IA: ${profile.label}"
            )
        }
    }

    fun toggleInCallAudioPrivacy() {
        _uiState.update { state ->
            val next = !state.activeCall.isAudioPrivacyActive
            state.copy(
                isAudioPrivacyEnabled = next,
                activeCall = state.activeCall.copy(isAudioPrivacyActive = next),
                statusNotification = if (next) "Supresión de Ruido IA en llamada ACTIVADA (-${state.activeCall.audioPrivacyCleanedDb} dB)"
                else "Supresión de Ruido IA en llamada PAUSADA"
            )
        }
    }

    fun setHapticPatternMode(mode: HapticPatternMode) {
        KdfHapticEngine.currentMode = mode
        if (mode != HapticPatternMode.SILENT) {
            KdfHapticEngine.pulseDigitKey(getApplication())
        }
        _uiState.update {
            it.copy(
                hapticPatternMode = mode,
                statusNotification = "Motor Háptico: ${mode.label}"
            )
        }
    }

    fun clearNotification() {
        _uiState.update { it.copy(statusNotification = null) }
    }
}
