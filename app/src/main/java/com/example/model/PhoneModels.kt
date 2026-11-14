package com.example.model

enum class CallType {
    OUTGOING,
    INCOMING,
    MISSED,
    REJECTED
}

data class Contact(
    val id: String,
    val name: String,
    val number: String,
    val company: String = "",
    val isFavorite: Boolean = false,
    val vipCategory: String = "Estándar",
    val engineeringNotes: String = "",
    val clearanceLevel: String = "ALPHA & OMEGA - NIVEL 5",
    val isNotesEncrypted: Boolean = true,
    val avatarUri: String? = null,
    val ringtone: String = "Oro Imperial KDF"
)

val KDF_RINGTONE_OPTIONS = listOf(
    "Oro Imperial KDF",
    "Plata Diamantina",
    "Satélite Cuántico A&O",
    "Sinfonía Clásica Telecom",
    "Alerta Encriptada KDF",
    "Campana Suave de Zafiro",
    "Frecuencia Resonante 432Hz",
    "Pulso DSP Cuántico",
    "Arpegio de Cristal Imperial",
    "Campanas de San Petersburgo",
    "Onda de Radio Espectral",
    "Titán de Platino",
    "Melodía de Seda y Oro",
    "Campanilla Zen Minimalista",
    "Señal Criptográfica Alfa",
    "Eco Cósmico KDF",
    "Timbre Vintage de Cobre",
    "Chime Ejecutivo VIP",
    "Vórtice Electrónico 5G",
    "Armonía Celeste",
    "Pulso Táctico Militar",
    "Sinfonía Marconi 1901",
    "Brisa Nocturna Platino",
    "Sonata de Oro Fino",
    "Alarma Cifrada Nivel 5",
    "Campana de Catedral Imperial",
    "Onda Cuántica Subespacial",
    "Chime de Salón Aristocrático",
    "Beep Radar de Alta Precisión",
    "Himno KDF Alpha & Omega"
)

val KDF_PRESET_AVATARS = listOf(
    "preset:gold_emblem" to "Emblema KDF Oro",
    "preset:silver_titan" to "Titán Plata",
    "preset:executive" to "Ejecutivo KDF",
    "preset:engineer" to "Ingeniero Telecom",
    "preset:doctor" to "Doctor / Salud",
    "preset:shield" to "Escudo Alfa & Omega"
)

data class CallLogEntry(
    val id: String,
    val contactName: String?,
    val number: String,
    val type: CallType,
    val timestamp: String,
    val durationSeconds: Int,
    val isVoWifi: Boolean = true,
    val isRecorded: Boolean = false,
    val recordingId: String? = null,
    val isSpam: Boolean = false,
    val spamScore: Int = 0,
    val spamReason: String? = null
)

data class RecordedCall(
    val id: String,
    val customTitle: String? = null,
    val contactName: String?,
    val number: String,
    val timestamp: String,
    val durationSeconds: Int,
    val fileSizeBytes: Long,
    val audioFormat: RecordingAudioFormat = RecordingAudioFormat.AAC_M4A,
    val isEncryptedAes256: Boolean = true,
    val isFavorite: Boolean = false,
    val waveformPoints: List<Float> = listOf(0.3f, 0.6f, 0.9f, 0.4f, 0.7f, 0.8f, 0.5f, 0.9f, 0.3f, 0.6f)
) {
    val displayTitle: String
        get() = customTitle?.takeIf { it.isNotBlank() } ?: (contactName ?: number)
}

enum class WifiCallingMode(val label: String, val description: String) {
    WIFI_PREFERRED("Wi-Fi preferido", "Rutea llamadas por VoWiFi si hay señal Wi-Fi de calidad"),
    CELLULAR_PREFERRED("Red móvil preferida", "Usa red móvil LTE/5G y conmuta a Wi-Fi en baja cobertura"),
    WIFI_ONLY("Solo Wi-Fi", "Opera exclusivamente en redes Wi-Fi (ideal en modo avión)")
}

enum class AudioCodec(val label: String, val bitRate: String, val frequency: String) {
    EVS_SUPER_WIDEBAND("EVS Super-Wideband", "128 kbps", "50Hz - 14kHz (48kHz sample)"),
    AMR_WB("AMR-WB HD Voice", "23.85 kbps", "50Hz - 7kHz (16kHz sample)"),
    OPUS_HD("Opus Telecom HD", "64 kbps", "20Hz - 20kHz (48kHz sample)")
}

enum class RecordingAudioFormat(val extension: String, val label: String) {
    AAC_M4A(".m4a", "AAC-LC Alta Fidelidad"),
    OPUS(".opus", "Opus Voice Cifrado"),
    WAV_RAW(".wav", "WAV PCM Sin Pérdida")
}

enum class AutoRecordRule(val label: String) {
    DISABLED("Desactivada (Manual)"),
    ALL_CALLS("Todas las llamadas"),
    UNKNOWN_NUMBERS_ONLY("Solo números no guardados"),
    VIP_ONLY("Solo contactos VIP (KDF Circle)")
}

// --- Theme Customization Models ---

enum class KdfThemePreset(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val isDark: Boolean,
    val primaryAccentHex: Long,
    val secondaryHex: Long,
    val backgroundHex: Long,
    val surfaceHex: Long,
    val borderHex: Long,
    val tagColorHex: Long,
    val description: String,
    val isPremium: Boolean = false
) {
    ORO_OBSIDIANA(
        id = "oro_obsidiana",
        displayName = "Oro Imperial & Obsidiana",
        subtitle = "KDF Clásico Alpha & Omega",
        isDark = true,
        primaryAccentHex = 0xFFD4AF37,
        secondaryHex = 0xFFE5E4E2,
        backgroundHex = 0xFF070709,
        surfaceHex = 0xFF121216,
        borderHex = 0xFF6B531F,
        tagColorHex = 0xFFD4AF37,
        description = "Estilo icónico de alta alcurnia: oro puro de 24K sobre obsidiana profunda con letras en plata esterlina.",
        isPremium = false
    ),
    PLATA_TITANIO(
        id = "plata_titanio",
        displayName = "Plata Diamantina & Titanio",
        subtitle = "Aeroespacial & Criogénico",
        isDark = true,
        primaryAccentHex = 0xFFE0E6ED,
        secondaryHex = 0xFFFFFFFF,
        backgroundHex = 0xFF0D0F14,
        surfaceHex = 0xFF171B24,
        borderHex = 0xFF4A5568,
        tagColorHex = 0xFFA0AEC0,
        description = "Bordes de platino pulido con destello diamantino sobre chasis de titanio espacial oscuro.",
        isPremium = false
    ),
    CLARO_MARFIL(
        id = "claro_marfil",
        displayName = "Marfil Platino & Oro Real",
        subtitle = "Modo Claro Puro",
        isDark = false,
        primaryAccentHex = 0xFF946A00,
        secondaryHex = 0xFF18181E,
        backgroundHex = 0xFFFFFFFF,
        surfaceHex = 0xFFF7F7FA,
        borderHex = 0xFFC59E38,
        tagColorHex = 0xFFB8860B,
        description = "Fondo inmaculado marfil y blanco puro con molduras en oro satinado y tipografía nítida.",
        isPremium = false
    ),
    ESMERALDA_MILITAR(
        id = "esmeralda_militar",
        displayName = "Esmeralda Criptográfica",
        subtitle = "Blindaje Táctico Alpha & Omega",
        isDark = true,
        primaryAccentHex = 0xFF00E676,
        secondaryHex = 0xFFD4AF37,
        backgroundHex = 0xFF051108,
        surfaceHex = 0xFF0B1F11,
        borderHex = 0xFF1B5E20,
        tagColorHex = 0xFF00E676,
        description = "Blindaje de ciberseguridad militar con verde esmeralda matriz, acentos dorados y sigilo absoluto.",
        isPremium = false
    ),
    ZAFIRO_CUANTICO(
        id = "zafiro_cuantico",
        displayName = "Zafiro Cuántico Subespacial",
        subtitle = "VoWiFi 6G & Enlace Satelital",
        isDark = true,
        primaryAccentHex = 0xFF00B0FF,
        secondaryHex = 0xFFE5E4E2,
        backgroundHex = 0xFF040B16,
        surfaceHex = 0xFF0A162B,
        borderHex = 0xFF0277BD,
        tagColorHex = 0xFF00B0FF,
        description = "Inspirado en satélites y telemetría cuántica en tiempo real con zafiro y cian luminoso.",
        isPremium = false
    ),
    RUBI_CENTINELA(
        id = "rubi_centinela",
        displayName = "Rubí Centinela Imperial",
        subtitle = "Nivel 5 de Alerta Máxima",
        isDark = true,
        primaryAccentHex = 0xFFFF2A4B,
        secondaryHex = 0xFFFFD700,
        backgroundHex = 0xFF120407,
        surfaceHex = 0xFF220A10,
        borderHex = 0xFF8A1024,
        tagColorHex = 0xFFFF2A4B,
        description = "Defensa activa y detección de espionaje en rojo rubí escarlata profundo con detalles en oro.",
        isPremium = false
    ),
    AMATISTA_VIP(
        id = "amatista_vip",
        displayName = "Amatista Real Ultravioleta",
        subtitle = "Edición Salón Aristocrático VIP",
        isDark = true,
        primaryAccentHex = 0xFFB388FF,
        secondaryHex = 0xFFFFDF73,
        backgroundHex = 0xFF0B0414,
        surfaceHex = 0xFF190C2B,
        borderHex = 0xFF651FFF,
        tagColorHex = 0xFFB388FF,
        description = "Lujo soberano en violeta ultravioleta con ribetes de oro imperial y letras en plata astral.",
        isPremium = false
    ),
    ORO_PLATA_MORADO(
        id = "oro_plata_morado",
        displayName = "Oro, Plata, Negro & Morado",
        subtitle = "Edición Elegancia Suprema",
        isDark = true,
        primaryAccentHex = 0xFFD4AF37,
        secondaryHex = 0xFFE5E4E2,
        backgroundHex = 0xFF07050A,
        surfaceHex = 0xFF170B26,
        borderHex = 0xFF9C27B0,
        tagColorHex = 0xFFD4AF37,
        description = "La combinación definitiva de poder: Oro real, plata esterlina, negro obsidiana y morado imperial.",
        isPremium = false
    ),
    BIMETALICO_REAL_PERLA(
        id = "bimetalico_real_perla",
        displayName = "Bimetálico Real Perla",
        subtitle = "Edición Exclusiva Premium",
        isDark = true,
        primaryAccentHex = 0xFFF5F5F5,
        secondaryHex = 0xFFD4AF37,
        backgroundHex = 0xFF0D0D0E,
        surfaceHex = 0xFF1A1A1E,
        borderHex = 0xFFE5E4E2,
        tagColorHex = 0xFFD4AF37,
        description = "Perla refinada con oro imperial, exclusiva para miembros Premium.",
        isPremium = true
    );

    fun isPremiumTheme(): Boolean = isPremium
}

enum class AppThemeMode(val label: String) {
    DARK("Modo Oscuro (Oro, Plata y Negro)"),
    LIGHT("Modo Claro (Plata, Oro y Blanco)")
}

enum class BackgroundStyle(val label: String) {
    OLED_BLACK("Negro Puro OLED (#000000)"),
    OBSIDIAN_KDF("Obsidiana Profunda (#09090D)"),
    IMPERIAL_GRADIENT("Degradado Imperial Oro & Plata"),
    TITANIUM_GRAPHITE("Titanio Grafito Espacial (#0D0F14)"),
    CYBER_EMERALD("Esmeralda Oscuro Sigilo (#051108)"),
    SAPPHIRE_MIDNIGHT("Zafiro Espacial Profundo (#040B16)"),
    RUBY_VELVET("Rubí Terciopelo Escarlata (#120407)"),
    AMETHYST_NIGHT("Amatista Cósmico Real (#0B0414)"),
    PURE_WHITE("Blanco Puro (#FFFFFF)"),
    PLATINUM_IVORY("Marfil Platino (#F7F7FA)"),
    PEARL_KDF("Perla KDF Oro Suave"),
    CUSTOM_IMAGE("Imagen de Fondo Personalizada (A&O)")
}

enum class BorderStyle(val label: String) {
    GOLD_ROYAL("Borde Oro Imperial"),
    SILVER_PLATINUM("Borde Plata Esterlina"),
    SUBTLE_MINIMAL("Borde Minimalista")
}

enum class BorderRadiusPreference(val label: String, val dpValue: Int) {
    CLASSIC_SHARP("Recto Clásico (6dp)", 6),
    IMPERIAL_ROUNDED("Equilibrado Imperial (14dp)", 14),
    ULTRA_ROUNDED("Ultra Redondeado (22dp)", 22)
}

enum class BorderThicknessPreference(val label: String, val dpValue: Int) {
    THIN("Borde Fino (1dp)", 1),
    MEDIUM("Borde Marcado (2dp)", 2)
}

enum class TypographyPreference(val label: String) {
    SERIF_IMPERIAL("Serif Imperial (A&O Clásico)"),
    SANS_MODERN("Sans-Serif Telecom Moderno")
}

enum class FontSizeScale(val label: String, val scaleFactor: Float) {
    STANDARD("Estándar (100%)", 1.0f),
    MEDIUM("Mediana (115%)", 1.15f),
    LARGE("Grande Accesibilidad (130%)", 1.30f)
}

// --- Criptografía Rotativa, Filtro Acústico DSP & Háptica Heráldica ---

enum class KdfCipherAlgorithm(val label: String, val description: String) {
    AES_256_GCM(
        "AES-256-GCM Estándar A&O",
        "Cifrado autenticado Galois/Counter de 256 bits con etiqueta de integridad"
    ),
    AES_256_CBC_SHA512(
        "AES-256-CBC + HMAC-SHA512",
        "Cifrado simétrico en bloque CBC con derivación SHA-512 de doble pase"
    ),
    PBKDF2_QUANTUM_512(
        "PBKDF2-SHA512 Bóveda Cuántica",
        "Derivación multi-ronda resistente a fuerza bruta con sal criptográfica dinámica"
    )
}

enum class AudioPrivacyProfile(val label: String, val description: String, val attenuationDb: Int) {
    SUAVE_18DB("Filtro Suave (-18 dB)", "Elimina brisa y ruido estático ligero", 18),
    IMPERIAL_38DB("Filtro Acústico Imperial (-38 dB)", "Supresión acústica profunda de tráfico, eco y frecuencias secundarias", 38),
    BUNKER_60DB("Búnker Aislamiento Total (-60 dB)", "Solo transmite la frecuencia fundamental de tu voz", 60)
}

enum class HapticPatternMode(val label: String, val description: String) {
    HERALDIC_ROYAL("Pulso Heráldico Real", "Cadencia bimetálica de alta relojería al marcar y conectar"),
    TACTICAL_CRISP("Táctico Preciso", "Respuesta corta de precisión militar"),
    SILENT("Silencioso (Off)", "Sin vibración táctil")
}

// --- Live Engineering Telemetry Model ---

data class EngineeringTelemetry(
    val wifiSsid: String = "KDF-A&O-SECURE-WIFI6",
    val wifiBssid: String = "74:83:C2:5E:A9:10",
    val wifiFrequencyGhz: Double = 5.8,
    val wifiSignalDbm: Int = -52,
    val wifiLinkSpeedMbps: Int = 866,
    val packetLossPercent: Double = 0.02,
    val latencyMs: Int = 12,
    val activeCodec: AudioCodec = AudioCodec.EVS_SUPER_WIDEBAND,
    val sampleRateHz: Int = 48000,
    val codecBitrateKbps: Int = 128,
    val mosScore: Double = 4.45,
    val jitterMs: Double = 1.4,
    val imsRegistered: Boolean = true,
    val handoverState: String = "VoWiFi Estable (Sin Handover)",
    val isTlsZrtpSecure: Boolean = true,
    val isRunningTest: Boolean = false,
    // DSP Power-Saving VoIP Telemetry
    val isNpuPowerSaveMode: Boolean = false,
    val npuPowerConsumptionWatts: Double = 3.2,
    val audioDspLatencyMs: Double = 4.2,
    val npuGovernor: String = "Desempeño DSP (1.2 GHz)",
    // Real-time time-series for charts
    val latencyHistoryMs: List<Float> = listOf(14f, 12f, 13f, 11f, 12f, 10f, 12f, 11f, 12f, 12f),
    val jitterHistoryMs: List<Float> = listOf(1.6f, 1.4f, 1.5f, 1.2f, 1.3f, 1.1f, 1.4f, 1.2f, 1.3f, 1.4f),
    val packetLossHistory: List<Float> = listOf(0.05f, 0.02f, 0.03f, 0.01f, 0.02f, 0.00f, 0.02f, 0.01f, 0.02f, 0.02f)
)

data class ActiveCallState(
    val isInCall: Boolean = false,
    val isIncoming: Boolean = false,
    val isRinging: Boolean = false,
    val contactName: String = "",
    val number: String = "",
    val durationSeconds: Int = 0,
    val isVoWifi: Boolean = true,
    val isRecording: Boolean = false,
    val recordingDurationSeconds: Int = 0,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val isHold: Boolean = false,
    val isKeypadOpen: Boolean = false,
    val dtmfSequence: String = "",
    val micInputLevelDb: Float = -24.0f,
    val micAmplitude: Float = 0.45f,
    val contactAvatarUri: String? = null,
    val ringtoneName: String = "Oro Imperial KDF",
    val isAudioPrivacyActive: Boolean = true,
    val audioPrivacyCleanedDb: Int = 38,
    val activeSimLineLabel: String = "SIM 1 Física / eSIM"
)

enum class SimCardType(val label: String, val shortBadge: String) {
    PHYSICAL_SIM("SIM Física (Nano-SIM)", "SIM FÍSICA"),
    ESIM_EMBEDDED("eSIM Digital (eUICC)", "eSIM")
}

enum class PreferredSimLine(val label: String, val shortTag: String, val description: String) {
    AUTO_DUAL("Automático (SIM Física + eSIM)", "DUAL AUTO", "Selecciona inteligentemente entre SIM Física y perfil eSIM según señal"),
    PHYSICAL_SIM("SIM 1 Normal (Nano-SIM)", "SIM 1 FÍSICA", "Usa prioritariamente la bandeja física Nano-SIM del dispositivo"),
    ESIM_DIGITAL("eSIM Embebida (Chip eUICC)", "eSIM DIGITAL", "Enruta llamadas a través del perfil digital eSIM (eUICC) integrado"),
    PHYSICAL_SIM_2("SIM 2 Ranura Secundaria", "SIM 2 FÍSICA", "Usa la segunda ranura física en dispositivos Dual-SIM (DSDS)")
}

data class DetectedSimSlot(
    val slotIndex: Int,
    val subscriptionId: Int,
    val simType: SimCardType,
    val displayName: String,
    val carrierName: String,
    val countryIso: String,
    val mccMnc: String,
    val stateDescription: String,
    val isReady: Boolean,
    val isEmbeddedEsim: Boolean
)

data class SimHardwareStatus(
    val isEsimHardwareSupported: Boolean = false,
    val esimHardwareFeaturePresent: Boolean = false,
    val esimChipStatusText: String = "Verificando chip eUICC...",
    val modemSlotCount: Int = 2,
    val dualSimSupported: Boolean = true,
    val hasPhoneStatePermission: Boolean = false,
    val physicalSimPresent: Boolean = false,
    val activeEsimProfilePresent: Boolean = false,
    val detectedSlots: List<DetectedSimSlot> = emptyList(),
    val preferredSimLine: PreferredSimLine = PreferredSimLine.AUTO_DUAL,
    val lastScanTime: String = "Recién escaneado"
)

enum class BackgroundScaleMode(val label: String) {
    CROP("Cubrir Pantalla (Crop)"),
    FIT("Ajustar Completo (Fit)"),
    INSIDE("Centrado Original (Inside)"),
    FILL_BOUNDS("Estirar (Fill)")
}

enum class BackgroundOverlayTint(val label: String, val colorHex: Long) {
    OBSIDIAN_DARK("Velo Obsidiana", 0xFF000000),
    PURPLE_IMPERIAL("Velo Morado Imperial", 0xFF140524),
    IMPERIAL_GOLD("Velo Oro 24K", 0xFF241903),
    CHROME_SILVER("Velo Plata Titanio", 0xFF0D131C),
    EMERALD_MATRIX("Velo Esmeralda", 0xFF041A0B),
    SAPPHIRE_DEEP("Velo Zafiro", 0xFF040F21)
}

enum class SuperResolutionMode(val label: String, val description: String) {
    NATIVE_STANDARD(
        "Estándar Nativo (1x)",
        "Renderizado original sin escalado ni matriz de post-procesamiento"
    ),
    SNAPDRAGON_GSR(
        "Superresolución GPU (GSR / FSR)",
        "Escalado espacial con filtro de alta precisión y realce de micro-contraste"
    ),
    COMPUTATIONAL_ISP_HDR(
        "Fotografía Computacional ISP HDR10+",
        "Expansión de rango dinámico, saturación metálica 24K y nitidez adaptativa"
    ),
    HARDWARE_DSP_CHROMA(
        "Filtrado Hardware DSP Pro",
        "Limpieza de ruido cromático, balance de luminancia y realce de bordes acelerado"
    )
}

enum class ContextualRuleProfile(val label: String, val description: String) {
    SMART_AUTO_SENSORS(
        "Automatización de Sensores Nativos",
        "Ajusta imagen, brillo de velo, DSP y red según batería, hora, RAM y conectividad real"
    ),
    PERFORMANCE_MAX(
        "Máxima Fidelidad Visual (GPU/ISP)",
        "Fuerza Superresolución máxima, HDR10+ y audio EVS sin límite energético"
    ),
    BATTERY_SHIELD_ECO(
        "Heurística Eco-Batería OLED",
        "Oscurece el velo OLED y reduce la carga del DSP/GPU para máxima autonomía"
    )
}

data class VisualHardwareState(
    val superResolutionMode: SuperResolutionMode = SuperResolutionMode.COMPUTATIONAL_ISP_HDR,
    val isHardwareGpuAccelerationEnabled: Boolean = true,
    val isComputationalHdrEnabled: Boolean = true,
    val ispSharpnessLevel: Float = 0.65f,
    val hdrDynamicRangeBoost: Float = 0.55f,
    val contextualProfile: ContextualRuleProfile = ContextualRuleProfile.SMART_AUTO_SENSORS,
    val isContextualAutomationEnabled: Boolean = true,
    val isZeroAiWashingAuditVisible: Boolean = true,
    // Telemetría Real del Sistema Operativo Android
    val realBatteryPercent: Int = 100,
    val isDeviceCharging: Boolean = true,
    val realCpuCores: Int = 8,
    val realRamUsedMb: Long = 2048,
    val realRamTotalMb: Long = 8192,
    val realSocHardware: String = "ARM64 Hardware SoC",
    val realNetworkTransport: String = "Wi-Fi / Red Activa",
    val timeOfDayContext: String = "Diurno",
    val activeHeuristicDecision: String = "ISP HDR10+ Activo • Batería y RAM óptimas"
)

enum class SettingsSubScreen(val title: String) {
    HUB("Panel de Ajustes"),
    BACKGROUND_IMAGE_ADJUST("Ajuste de Imagen de Fondo"),
    VISUAL_ENGINE_SMART_CONTEXT("Superresolución GPU & Optimización Hardware"),
    THEME_APPEARANCE("Temas, Fondos y Personalización"),
    ANTI_TRACKING("Super Seguridad Anti-Rastreo (KDF Shield)"),
    DEVELOPER_HARDWARE("Opciones Ocultas de Hardware & Desarrollador"),
    TELEPHONY_VOIP_NPU("Telefonía VoIP, DSP & Wi-Fi Calling"),
    RECORDINGS_CRYPTO("Bóveda de Grabaciones & Criptografía"),
    PRIVACY_SPAM_BIOMETRIC("Privacidad, Anti-Spam & Biometría"),
    TECH_SPEC_ENGINEERING("Especificación Técnica e Ingeniería")
}


