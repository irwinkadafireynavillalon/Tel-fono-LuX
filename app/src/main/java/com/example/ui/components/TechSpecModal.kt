package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.EngineeringTelemetry
import com.example.ui.theme.KdfWifiBlue

@Composable
fun TechSpecModal(
    telemetry: EngineeringTelemetry,
    onRunDiagnostic: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        var selectedSection by remember { mutableIntStateOf(0) }
        val sections = listOf(
            "Telemetría en Vivo",
            "Teléfono KDF Spec",
            "Optic-Pro Spec (SRS)"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(14.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "ESPECIFICACIÓN TÉCNICA PARA INGENIEROS",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            )
                            Text(
                                text = "Telemetría en Tiempo Real & Documentos de Arquitectura",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.sp
                            )
                        }
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_spec_dialog")) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Section Tabs
                ScrollableTabRow(
                    selectedTabIndex = selectedSection,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                    edgePadding = 8.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedSection]),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                ) {
                    sections.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedSection == idx,
                            onClick = { selectedSection = idx },
                            text = {
                                Text(
                                    text = title,
                                    color = if (selectedSection == idx) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedSection == idx) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Scrollable Content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 20.dp)
                ) {
                    when (selectedSection) {
                        0 -> {
                            // Real-time Wi-Fi, audio codecs, and network signal HUD
                            EngineeringTelephonyHud(
                                telemetry = telemetry,
                                onRunDiagnostic = onRunDiagnostic
                            )
                        }
                        1 -> {
                            // Telephony Telecom spec
                            SpecSectionTelecom()
                        }
                        2 -> {
                            // Optic-Pro Advanced SRS spec
                            SpecSectionAiCameraPro()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SpecSectionTelecom() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SpecCard(title = "1. Arquitectura de Interfaz UI/UX (Dialer, In-Call, Haptics)") {
            SpecItem("Teclado Telefónico (Dialer)", "Matriz táctil 3x4 en diseño concéntrico heráldico con dígitos 0-9, *, # y caracteres T9. Pulsación larga en '0' inserta '+'; pulsación larga en '1' conecta con buzón de voz; teclas 2-9 para marcación rápida. Búsqueda T9 en tiempo real sobre directorio.")
            SpecItem("Pantalla de Llamada Activa", "Interfaz optimizada para una mano. Controles: Silenciar (Mute), Teclado en llamada (Keypad DTMF), Altavoz/Bluetooth, Espera (Hold), y botón prioritario 'Grabar Llamada' con animación de pulso y forma de onda en tiempo real.")
            SpecItem("Gestor de Grabaciones con Búsqueda y Filtros", "Buscador de grabaciones en tiempo real por contacto, título o número. Filtros rápidos (Todas, Favoritas, Formatos AAC/Opus/WAV, Mayor duración). Reproductor integrado, renombrado en 1 toque y borrado seguro.")
            SpecItem("Háptica y Accesibilidad", "Respuesta háptica táctil en cada pulsación. Targets mínimos de 48dp x 48dp (WCAG AAA) y textos con contraste > 7:1 en modo oscuro y claro.")
        }

        SpecCard(title = "2. Seguridad y Privacidad (KDF Shield, Cifrado, Biometría)") {
            SpecItem("Escudo Anti-Spam KDF", "Base de datos local en SQLite/Room para verificación offline de prefijos fraudulentos y robocallers conocidos. Puntuación de riesgo (0-100%) y bloqueo proactivo.")
            SpecItem("Cifrado de Llamadas de Transporte", "Señalización mediante SIP sobre TLS 1.3 con suites criptográficas ECDHE-RSA-AES256-GCM. Flujo de voz asegurado con SRTP (Secure Real-time Transport Protocol) y llaves efímeras ZRTP (RFC 6189).")
            SpecItem("Bóveda Cifrada para Grabaciones", "Los archivos grabados (.m4a/.opus/.wav) se encriptan al vuelo en reposo con AES-256-GCM mediante AndroidX Security Crypto y llaves maestras en hardware respaldadas por Android Keystore.")
            SpecItem("Autenticación Biométrica", "El acceso a la bóveda de grabaciones de llamadas y al historial confidencial requiere autenticación biométrica de Clase 3 (huella dactilar o reconocimiento facial FIDO2).")
        }

        SpecCard(title = "3. Wi-Fi Calling (VoWiFi) y Grabación de Audio") {
            SpecItem("Estándar 3GPP VoWiFi", "Implementación sobre 3GPP TS 23.402 / TS 24.322 conectando túnel IPSec seguro hacia el ePDG del operador móvil con handover transparente hacia LTE/5G.")
            SpecItem("Códecs de Alta Definición (HD Voice)", "Soporte para EVS (Enhanced Voice Services) con ancho de banda completo de 20Hz-20kHz a 128 kbps, y AMR-WB para máxima claridad acústica.")
            SpecItem("Cumplimiento Legal y Consentimiento", "Generador de tonos inyecta tono suave de 1400 Hz cada 15 segundos ('Legal Beep') o locución automática de advertencia.")
        }
    }
}

@Composable
fun SpecSectionAiCameraPro() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SpecCard(title = "PROYECTO: SISTEMA DE CAPTURA ÓPTICA (OPTICAL SYSTEM PRO)\nID: OPTIC-SYS-ULTRA-001") {
            SpecItem("Arquitectura", "Basada en Microservicios de Procesamiento de Imagen y Motor de DSP Local (On-Device DSP).")
            SpecItem("Objetivo del Sistema", "Crear una aplicación de cámara que no solo capture luz, sino que comprenda el entorno, se autogestione y mejore su rendimiento mediante procesamiento DSP avanzado.")
        }

        SpecCard(title = "1. ARQUITECTURA DE INTERFAZ (UI/UX) CON INTELI HUD") {
            SpecItem("Pantalla Inteligente (Visor con IA)", "HUD frontal adaptativo. Detección de Escenas en Tiempo Real con etiquetas flotantes sobre objetos detectados (Paisaje, Comida, Retrato, Cielo). Indicador de Enfoque Semántico que resalta con un cuadro suave el objeto de interés (ojos en personas, flores en naturaleza) antes de disparar.")
            SpecItem("Selector de Estilos Generativos", "Modelos de Transferencia de Estilo Neuronal que transforman la imagen en tiempo real (Estilo Cyberpunk, Óleo Clásico, Cine Noir).")
            SpecItem("Filtros de Realidad Aumentada (AR)", "Capas de efectos tridimensionales que interactúan con la profundidad de la escena (lluvia digital cayendo detrás de los objetos).")
            SpecItem("Control de Capas (Layer Control)", "Deslizador para modular la intensidad del procesamiento DSP aplicado (de 'Natural' a 'Ultra-Procesado').")
        }

        SpecCard(title = "2. NÚCLEO DE PROCESAMIENTO DIGITAL DE SEÑALES (NÚCLEO DE DSP)") {
            SpecItem("Motor NPU On-Device", "Motor de Procesamiento Digital de Señales acelerado en el NPU del dispositivo para latencia mínima y privacidad total.")
            SpecItem("Segmentación Semántica", "Capacidad de separar el sujeto del fondo a nivel de píxel para aplicar desenfoque (bokeh progresivo) perfecto o cambiar el fondo en tiempo real.")
            SpecItem("Superresolución mediante DSP (Escalado por Hardware)", "Al hacer zoom digital, el hardware reconstruye los píxeles faltantes basándose en algoritmos estadísticos para evitar la pixelación.")
            SpecItem("Modo Noche mediante DSP", "Multi-frame DSP stacking: combina las partes más limpias y con mayor relación señal-ruido de múltiples tomas para eliminar el ruido electrónico.")
            SpecItem("Optimización de Piel (DSP Skin Engine)", "Detección de micro-rasgos faciales para corregir iluminación, textura y tono de piel de forma natural sin efecto máscara.")
        }

        SpecCard(title = "3. AUTO-MEJORA Y AUTOCORRECCIÓN (SELF-HEALING & OPTIMIZATION)") {
            SpecItem("Aprendizaje de Hábitos", "Analiza las horas y lugares donde el usuario toma fotos; pre-carga los parámetros del 'Modo Noche' para reducir la latencia de disparo.")
            SpecItem("Ajuste Predictivo de Parámetros", "Aprende qué configuración de ISO y exposición prefiere el usuario y sugiere cambios automáticos en entornos nuevos.")
            SpecItem("Monitor de Salud del Sensor (BDS)", "Background Diagnostic Service: verifica en segundo plano que el driver del sensor óptico responda; reinicia el driver sin cerrar la app ante errores.")
            SpecItem("Gestión de Errores de Memoria", "Monitorea picos de RAM; si se acerca a OOM, libera automáticamente la caché de fotos procesadas ya guardadas.")
            SpecItem("Auto-Limpieza de Logs", "Elimina automáticamente los registros viejos para evitar que la app crezca innecesariamente en el almacenamiento.")
        }

        SpecCard(title = "4. SEGURIDAD Y PRIVACIDAD DE DATOS") {
            SpecItem("Encriptación de Imágenes en Reposo", "Cada foto capturada se encripta automáticamente mediante hardware con algoritmo AES-256.")
            SpecItem("Scrubbing de Metadatos", "Opción de 'Privacidad Total' que elimina automáticamente la ubicación GPS y datos del dispositivo antes de compartir.")
            SpecItem("Sandboxing de Procesamiento", "El motor de IA procesa la imagen en un entorno aislado; ningún píxel se filtra a otros procesos del sistema.")
        }

        SpecCard(title = "5. CONFIGURACIÓN DEL SISTEMA") {
            SpecItem("Nivel de Inteligencia", "Selector entre IA Básica y Total de IA (procesamiento generativo completo).")
            SpecItem("Modo de Consumo de Energía", "Ajuste de uso del NPU para ahorrar batería sacrificando algo de velocidad de procesamiento.")
            SpecItem("Gestión Inteligente de Almacenamiento", "Compresión inteligente HEIF/AVIF con preservación de 10 bits de rango dinámico.")
        }

        SpecCard(title = "6. MATRIZ DE PERMISOS (PERMISSIONS MATRIX)") {
            SpecItem("CÁMARA (android.permission.CAMERA)", "Acceso al sensor óptico. Función principal de visor y captura.")
            SpecItem("GRABAR_AUDIO (android.permission.RECORD_AUDIO)", "Acceso al micrófono. Para video y comandos de voz.")
            SpecItem("UBICACIÓN_DE_LA_MULTA (ACCESS_FINE_LOCATION)", "Acceso a GPS. Para etiquetado de fotos y contexto solar de escena.")
            SpecItem("USO_BIOMÉTRICO (USE_BIOMETRIC)", "Acceso a huella/rostro. Para abrir el Álbum Privado cifrado.")
            SpecItem("GESTIONAR_ALMACENAMIENTO_EXTERNO", "Acceso completo a archivos. Para gestión de archivos y limpieza inteligente.")
            SpecItem("SENSORES DE ACCESO (BODY_SENSORS / GYRO)", "Acceso a acelerómetro/giroscopio. Para estabilización de imagen y corrección de horizonte.")
            SpecItem("EJECUTAR EN SEGUNDO PLANO (FOREGROUND_SERVICE)", "Ejecución en segundo plano. Para auto-curación (BDS) y auto-mejora.")
        }
    }
}

@Composable
fun SpecCard(title: String, content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outline
            )
            content()
        }
    }
}

@Composable
fun SpecItem(label: String, detail: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = "• $label",
            color = MaterialTheme.colorScheme.primary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = detail,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            modifier = Modifier.padding(start = 10.dp, top = 2.dp)
        )
    }
}

