package com.example.model

data class HiddenDeviceCode(
    val code: String,
    val title: String,
    val description: String,
    val targetBrand: DeviceBrand,
    val category: String = "Diagnóstico",
    val riskLevel: String = "SEGURO"
)

enum class DeviceBrand(val displayName: String, val systemKeys: List<String>) {
    UNIVERSAL("Universal (Todos los dispositivos)", listOf("*")),
    MOTOROLA("Motorola", listOf("motorola", "moto", "lenovo")),
    SAMSUNG("Samsung", listOf("samsung", "sec")),
    XIAOMI("Xiaomi / Redmi / POCO", listOf("xiaomi", "redmi", "poco")),
    GOOGLE("Google Pixel", listOf("google", "pixel")),
    HUAWEI("Huawei / Honor", listOf("huawei", "honor"));

    val brandName: String get() = displayName
}

object HiddenCodesCatalog {

    val ALL_CODES = listOf(
        // --- UNIVERSAL CODES (Visibles en TODOS los dispositivos) ---
        HiddenDeviceCode(
            code = "*#06#",
            title = "Visualizador de IMEI / MEID / SN",
            description = "Consulta universal del identificador único del terminal y número de serie hardware.",
            targetBrand = DeviceBrand.UNIVERSAL,
            category = "Identidad Universal",
            riskLevel = "SEGURO"
        ),
        HiddenDeviceCode(
            code = "*#07#",
            title = "Cumplimiento SAR & Radiación RF",
            description = "Muestra la tasa de absorción específica (SAR) de radiofrecuencia certificada por la FCC/CE.",
            targetBrand = DeviceBrand.UNIVERSAL,
            category = "Regulatorio",
            riskLevel = "SEGURO"
        ),
        HiddenDeviceCode(
            code = "*#*#4636#*#*",
            title = "Menú de Pruebas Android Testing",
            description = "Telemetría completa de radio celular, potencia en dBm, estadísticas de uso y estado Wi-Fi.",
            targetBrand = DeviceBrand.UNIVERSAL,
            category = "Ingeniería Radio",
            riskLevel = "AVANZADO"
        ),
        HiddenDeviceCode(
            code = "*#*#225#*#*",
            title = "Diagnóstico de Calendario & Citas",
            description = "Depuración de sincronización de eventos de cuentas en el sistema.",
            targetBrand = DeviceBrand.UNIVERSAL,
            category = "Diagnóstico",
            riskLevel = "SEGURO"
        ),
        HiddenDeviceCode(
            code = "*#*#426#*#*",
            title = "Diagnóstico de Conectividad Google Play Services (FCM)",
            description = "Muestra el estado de conexión del socket con los servidores de notificación push.",
            targetBrand = DeviceBrand.UNIVERSAL,
            category = "Servicios Google",
            riskLevel = "SEGURO"
        ),

        // --- MOTOROLA EXCLUSIVE CODES (Exclusivos para terminales Motorola) ---
        HiddenDeviceCode(
            code = "*#*#2486#*#*",
            title = "Motorola CQA Test (Certified Quality Assurance)",
            description = "Menú oculto de fábrica de Motorola para calibración de transceptores, altavoces, giroscopio y cámaras.",
            targetBrand = DeviceBrand.MOTOROLA,
            category = "Fábrica Motorola",
            riskLevel = "AVANZADO"
        ),
        HiddenDeviceCode(
            code = "*#*#0#*#*",
            title = "Diagnóstico de Hardware Motorola",
            description = "Comprobación directa de pantalla, digitalizador táctil, micrófonos duales y vibración haptic.",
            targetBrand = DeviceBrand.MOTOROLA,
            category = "Sensores Moto",
            riskLevel = "SEGURO"
        ),
        HiddenDeviceCode(
            code = "##7764726",
            title = "Menú de Programación Oculta Motorola (Field Test)",
            description = "Ajuste de parámetros de portadora CDMA/LTE, frecuencias de banda y modo módem de fábrica.",
            targetBrand = DeviceBrand.MOTOROLA,
            category = "Programación",
            riskLevel = "SOLO_INGENIERIA"
        ),

        // --- SAMSUNG EXCLUSIVE CODES (Exclusivos para terminales Samsung) ---
        HiddenDeviceCode(
            code = "*#0*#",
            title = "Menú de Prueba General de Sensores Samsung",
            description = "Herramienta de diagnóstico de matriz OLED, acelerómetro, barómetro, sensor hall y cámaras Samsung.",
            targetBrand = DeviceBrand.SAMSUNG,
            category = "Hardware Samsung",
            riskLevel = "SEGURO"
        ),
        HiddenDeviceCode(
            code = "*#*#9090#*#*",
            title = "Menú de Diagnóstico y Servicio RF Samsung (ServiceMode)",
            description = "Configuración avanzada del módem de radiofrecuencia, UART/USB y modo diagnóstico Qualcomm/Exynos.",
            targetBrand = DeviceBrand.SAMSUNG,
            category = "ServiceMode",
            riskLevel = "SOLO_INGENIERIA"
        ),
        HiddenDeviceCode(
            code = "*#0228#",
            title = "Estado y Calibración ADC de Batería Samsung",
            description = "Lectura de voltaje en milivoltios, temperatura exacta y recalibración de indicador de carga.",
            targetBrand = DeviceBrand.SAMSUNG,
            category = "Batería Samsung",
            riskLevel = "AVANZADO"
        ),
        HiddenDeviceCode(
            code = "*#0808#",
            title = "Configuración de Servicios USB Samsung",
            description = "Conmutación de perfiles MTP, ADB, RNDIS, DM+MODEM+ADB para depuración profunda.",
            targetBrand = DeviceBrand.SAMSUNG,
            category = "USB Módem",
            riskLevel = "AVANZADO"
        ),

        // --- XIAOMI / REDMI / POCO EXCLUSIVE CODES ---
        HiddenDeviceCode(
            code = "*#*#6484#*#*",
            title = "Menú Secreto de Hardware CIT Xiaomi",
            description = "Conjunto de 32 pruebas automatizadas de hardware integrado en MIUI / HyperOS.",
            targetBrand = DeviceBrand.XIAOMI,
            category = "CIT Xiaomi",
            riskLevel = "SEGURO"
        ),
        HiddenDeviceCode(
            code = "*#*#86583#*#*",
            title = "Activación Forzada VoLTE Carrier Check Xiaomi",
            description = "Habilita llamadas sobre LTE aunque el operador local no lo homologue por defecto.",
            targetBrand = DeviceBrand.XIAOMI,
            category = "VoLTE Xiaomi",
            riskLevel = "AVANZADO"
        ),
        HiddenDeviceCode(
            code = "*#*#86943#*#*",
            title = "Activación Forzada VoWiFi Carrier Check Xiaomi",
            description = "Fuerza la activación de llamadas por Wi-Fi eliminando restricciones de SIM en Xiaomi.",
            targetBrand = DeviceBrand.XIAOMI,
            category = "VoWiFi Xiaomi",
            riskLevel = "AVANZADO"
        ),

        // --- GOOGLE PIXEL EXCLUSIVE CODES ---
        HiddenDeviceCode(
            code = "*#*#7287#*#*",
            title = "Menú de Diagnóstico de Módem PASTA Pixel",
            description = "Captura de logs de banda base y rastreo de tramas de radio en terminales Google Pixel.",
            targetBrand = DeviceBrand.GOOGLE,
            category = "Módem Pixel",
            riskLevel = "AVANZADO"
        )
    )

    /**
     * Filtra estrictamente los códigos permitidos según la marca del dispositivo.
     * Si la marca es Motorola, NUNCA aparecerán códigos exclusivos de Samsung como *#*#9090#*#*.
     * Los códigos UNIVERSALES siempre son incluidos (ej: *#06# para ver el IMEI).
     */
    fun getFilteredCodes(brand: DeviceBrand): List<HiddenDeviceCode> {
        return when (brand) {
            DeviceBrand.UNIVERSAL -> ALL_CODES.filter { it.targetBrand == DeviceBrand.UNIVERSAL }
            else -> ALL_CODES.filter { it.targetBrand == DeviceBrand.UNIVERSAL || it.targetBrand == brand }
        }
    }

    /**
     * Detecta la marca real del hardware del dispositivo utilizando Build.MANUFACTURER y Build.BRAND.
     */
    fun detectDeviceBrand(): DeviceBrand {
        val mfg = android.os.Build.MANUFACTURER.lowercase()
        val brand = android.os.Build.BRAND.lowercase()
        return when {
            mfg.contains("moto") || brand.contains("moto") || mfg.contains("lenovo") -> DeviceBrand.MOTOROLA
            mfg.contains("samsung") || brand.contains("samsung") -> DeviceBrand.SAMSUNG
            mfg.contains("xiaomi") || mfg.contains("redmi") || mfg.contains("poco") -> DeviceBrand.XIAOMI
            mfg.contains("google") || brand.contains("pixel") -> DeviceBrand.GOOGLE
            mfg.contains("huawei") || mfg.contains("honor") -> DeviceBrand.HUAWEI
            else -> DeviceBrand.MOTOROLA // Por defecto para pruebas de usuario
        }
    }
}
