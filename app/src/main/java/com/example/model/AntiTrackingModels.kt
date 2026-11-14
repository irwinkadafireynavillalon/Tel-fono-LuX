package com.example.model

data class SecurityThreatEvent(
    val id: String,
    val type: ThreatType,
    val timestamp: String,
    val detail: String,
    val severity: String = "ALTO_RIESGO",
    val actionTaken: String = "Bloqueado y Aislado"
)

enum class ThreatType(val label: String) {
    IMSI_CATCHER("Antena Falsa (Stingray / IMSI-Catcher)"),
    SILENT_SMS("SMS Silencioso Tipo-0 de Rastreo"),
    SS7_TRACKING("Consulta Remota SS7 / SendRoutingInfo"),
    WIFI_PROBE_LEAK("Rastreo por Baliza Wi-Fi Probe Request"),
    BASEBAND_EXPLOIT("Ataque de Degradación Forzada a 2G")
}

data class AntiTrackingState(
    val isAntiTrackingMasterEnabled: Boolean = true,
    val isImsiCatcherDefenseActive: Boolean = true,
    val isSilentSmsBlockerActive: Boolean = true,
    val isWifiMacRandomizationActive: Boolean = true,
    val isCellTowerLocationMaskingActive: Boolean = true,
    val isSs7DiameterFirewallActive: Boolean = true,
    val blockedAttacksCount: Int = 3,
    val lastThreatAlert: String? = "SMS Silencioso Tipo-0 interceptado y bloqueado (Red Celular)",
    val threats: List<SecurityThreatEvent> = listOf(
        SecurityThreatEvent(
            id = "threat-01",
            type = ThreatType.SILENT_SMS,
            timestamp = "Hoy, 15:42",
            detail = "Intento de geolocalización mediante ping silencioso MTI 00 (Type-0 Ping)",
            actionTaken = "Paquete descartado sin acuse de recibo"
        ),
        SecurityThreatEvent(
            id = "threat-02",
            type = ThreatType.IMSI_CATCHER,
            timestamp = "Ayer, 21:10",
            detail = "Detección de torre celular anómala intentando forzar cifrado nulo A5/0 en banda 900MHz",
            actionTaken = "Conexión rechazada, terminal anclado a celda legítima LTE B20"
        ),
        SecurityThreatEvent(
            id = "threat-03",
            type = ThreatType.SS7_TRACKING,
            timestamp = "12 Oct, 08:15",
            detail = "Consulta internacional SRI-SM hacia el HLR solicitando Cell-ID del terminal",
            actionTaken = "Respuesta ofuscada con coordenadas de nodo central KDF"
        )
    )
)
