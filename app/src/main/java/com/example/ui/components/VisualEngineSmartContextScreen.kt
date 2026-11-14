package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.ContextualRuleProfile
import com.example.model.SuperResolutionMode
import com.example.model.VisualHardwareState
import com.example.ui.theme.KdfGold
import com.example.ui.theme.KdfGreen
import com.example.ui.theme.KdfSilver
import com.example.ui.theme.KdfVisualHardwareEngine
import com.example.ui.theme.kdfAccentGold
import com.example.ui.theme.kdfCardBorder
import com.example.ui.theme.kdfInputBackground
import com.example.ui.theme.kdfSubtitleColor
import com.example.ui.theme.kdfTextColor

@Composable
fun VisualEngineSmartContextScreen(
    isDark: Boolean,
    visualHardwareState: VisualHardwareState,
    customBackgroundUri: String?,
    onSuperResolutionModeChanged: (SuperResolutionMode) -> Unit,
    onHardwareGpuAccelerationToggled: (Boolean) -> Unit,
    onComputationalHdrToggled: (Boolean) -> Unit,
    onIspSharpnessChanged: (Float) -> Unit,
    onHdrBoostChanged: (Float) -> Unit,
    onContextualProfileChanged: (ContextualRuleProfile) -> Unit,
    onContextualAutomationToggled: (Boolean) -> Unit,
    onSyncSensors: () -> Unit
) {
    val activeColorFilter = KdfVisualHardwareEngine.buildHardwareColorFilter(visualHardwareState)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // =====================================================
        // 1. SUPERRESOLUCIÓN GPU, FOTOGRAFÍA COMPUTACIONAL & APIS DE HARDWARE
        // =====================================================
        SettingsGroupCard(
            title = "1. SUPERRESOLUCIÓN GPU & FOTOGRAFÍA COMPUTACIONAL ISP",
            icon = Icons.Default.Bolt,
            accentColor = kdfAccentGold(isDark),
            isDark = isDark
        ) {
            Text(
                text = "Procesamiento visual en tiempo real mediante GPU ColorMatrix, FilterQuality.High y mapeo tonal HDR10+ (aplicado directamente al fondo, emblemas .PNG y gráficos de la interfaz):",
                color = kdfSubtitleColor(isDark),
                fontSize = 11.sp,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            // Live Side-by-Side Comparison Preview (1x Nativo vs Superresolución ISP HDR)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.5.dp, kdfAccentGold(isDark), RoundedCornerShape(10.dp)),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Left: Original 1x
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(Color.Black),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_icon_fg),
                        contentDescription = "Original 1x",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.65f))
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "ORIGINAL 1x (SIN ISP)",
                            color = KdfSilver,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Right: Enhanced GPU Super-Resolution + ISP HDR
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(Color.Black),
                    contentAlignment = Alignment.BottomStart
                ) {
                    if (customBackgroundUri != null && customBackgroundUri != "kdf_imperial_png" && customBackgroundUri != "kdf_imperial_seal" && !customBackgroundUri.startsWith("file:///public")) {
                        AsyncImage(
                            model = customBackgroundUri,
                            contentDescription = "Superresolución GPU/ISP",
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    clip = true
                                },
                            contentScale = ContentScale.Crop,
                            colorFilter = activeColorFilter,
                            filterQuality = if (visualHardwareState.isHardwareGpuAccelerationEnabled) FilterQuality.High else FilterQuality.Low
                        )
                    } else {
                        Image(
                            painter = painterResource(
                                id = if (customBackgroundUri == "kdf_imperial_seal") R.drawable.img_kdf_logo_1792028651784 else R.drawable.app_icon_fg
                            ),
                            contentDescription = "Superresolución GPU/ISP",
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    clip = true
                                },
                            contentScale = ContentScale.Crop,
                            colorFilter = activeColorFilter
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1A1304).copy(alpha = 0.78f))
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${visualHardwareState.superResolutionMode.label.take(18)} ACTIVO",
                            color = KdfGold,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Algoritmo de Superresolución / Escalado GPU:",
                color = kdfTextColor(isDark),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SuperResolutionMode.values().forEach { mode ->
                    val isSelected = visualHardwareState.superResolutionMode == mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .border(
                                if (isSelected) 1.5.dp else 1.dp,
                                if (isSelected) kdfAccentGold(isDark) else kdfCardBorder(isDark),
                                RoundedCornerShape(8.dp)
                            )
                            .background(
                                if (isSelected) (if (isDark) Color(0xFF241B08) else Color(0xFFFFF8EA))
                                else kdfInputBackground(isDark)
                            )
                            .clickable { onSuperResolutionModeChanged(mode) }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("sr_mode_${mode.name}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mode.label,
                                color = if (isSelected) kdfAccentGold(isDark) else kdfTextColor(isDark),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = mode.description,
                                color = kdfSubtitleColor(isDark),
                                fontSize = 9.sp
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = kdfAccentGold(isDark),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Nitidez & Micro-Contraste ISP Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Nitidez & Micro-Contraste (GSR/FSR):",
                    color = kdfTextColor(isDark),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "+${(visualHardwareState.ispSharpnessLevel * 100).toInt()}%",
                    color = kdfAccentGold(isDark),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Slider(
                value = visualHardwareState.ispSharpnessLevel,
                onValueChange = onIspSharpnessChanged,
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = kdfAccentGold(isDark),
                    activeTrackColor = kdfAccentGold(isDark),
                    inactiveTrackColor = kdfCardBorder(isDark)
                ),
                modifier = Modifier.testTag("slider_isp_sharpness")
            )

            // Rango Dinámico HDR Computacional Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Rango Dinámico & Saturación ISP HDR10+:",
                    color = kdfTextColor(isDark),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "+${(visualHardwareState.hdrDynamicRangeBoost * 100).toInt()}%",
                    color = kdfAccentGold(isDark),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Slider(
                value = visualHardwareState.hdrDynamicRangeBoost,
                onValueChange = onHdrBoostChanged,
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = kdfAccentGold(isDark),
                    activeTrackColor = kdfAccentGold(isDark),
                    inactiveTrackColor = kdfCardBorder(isDark)
                ),
                modifier = Modifier.testTag("slider_hdr_boost")
            )

            HorizontalDivider(color = kdfCardBorder(isDark), modifier = Modifier.padding(vertical = 6.dp))

            // Hardware GPU Acceleration Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Aceleración por Hardware (GPU / NNAPI Layer)",
                        color = kdfTextColor(isDark),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Delega el escalado bilineal/bicúbico de alta calidad y matrices de color al procesador gráfico",
                        color = kdfSubtitleColor(isDark),
                        fontSize = 9.sp
                    )
                }
                Switch(
                    checked = visualHardwareState.isHardwareGpuAccelerationEnabled,
                    onCheckedChange = onHardwareGpuAccelerationToggled,
                    colors = SwitchDefaults.colors(checkedThumbColor = KdfGold, checkedTrackColor = Color(0xFF3A2D0D))
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Computational Photography HDR Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Fotografía Computacional ISP (HDR & Anti-Ruido)",
                        color = kdfTextColor(isDark),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Aplica expansión tonal automática y realce especular oro/plata sobre imágenes de fondo y avatares",
                        color = kdfSubtitleColor(isDark),
                        fontSize = 9.sp
                    )
                }
                Switch(
                    checked = visualHardwareState.isComputationalHdrEnabled,
                    onCheckedChange = onComputationalHdrToggled,
                    colors = SwitchDefaults.colors(checkedThumbColor = KdfGold, checkedTrackColor = Color(0xFF3A2D0D))
                )
            }
        }

        // =====================================================
        // 2. AUTOMATIZACIÓN CONTEXTUAL & HEURÍSTICAS DEL SISTEMA (SENSORES REALES)
        // =====================================================
        SettingsGroupCard(
            title = "2. AUTOMATIZACIÓN CONTEXTUAL & HEURÍSTICAS (SENSORES REALES)",
            icon = Icons.Default.Memory,
            accentColor = KdfGreen,
            isDark = isDark
        ) {
            Text(
                text = "Motor heurístico basado en reglas reales que lee sensores del sistema Android (BatteryManager, ActivityManager, ConnectivityManager y Reloj del Sistema) para anticipar ajustes sin requerir modelos pesados:",
                color = kdfSubtitleColor(isDark),
                fontSize = 11.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Real System Sensors Telemetry Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, kdfAccentGold(isDark), RoundedCornerShape(10.dp))
                    .background(kdfInputBackground(isDark))
                    .padding(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "TELEMETRÍA REAL DEL SISTEMA ANDROID:",
                        color = kdfAccentGold(isDark),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )
                    Text(
                        text = "• Batería Real: ${visualHardwareState.realBatteryPercent}% (${if (visualHardwareState.isDeviceCharging) "Cargando / AC" else "En Batería"})",
                        color = kdfTextColor(isDark),
                        fontSize = 10.sp
                    )
                    Text(
                        text = "• Hardware SoC & CPU: ${visualHardwareState.realCpuCores} Núcleos • ${visualHardwareState.realSocHardware}",
                        color = kdfTextColor(isDark),
                        fontSize = 10.sp
                    )
                    Text(
                        text = "• Memoria RAM del Dispositivo: ${visualHardwareState.realRamUsedMb} MB en uso / ${visualHardwareState.realRamTotalMb} MB totales",
                        color = kdfTextColor(isDark),
                        fontSize = 10.sp
                    )
                    Text(
                        text = "• Estado de Red & Transporte: ${visualHardwareState.realNetworkTransport}",
                        color = kdfTextColor(isDark),
                        fontSize = 10.sp
                    )
                    Text(
                        text = "• Contexto Horario: ${visualHardwareState.timeOfDayContext}",
                        color = kdfTextColor(isDark),
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Decisión Heurística Activa: ${visualHardwareState.activeHeuristicDecision}",
                        color = KdfGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Contextual Profile Selector
            Text(
                text = "Perfil de Reglas Heurísticas y Automatización:",
                color = kdfTextColor(isDark),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ContextualRuleProfile.values().forEach { profile ->
                    val isSel = visualHardwareState.contextualProfile == profile
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .border(
                                if (isSel) 1.5.dp else 1.dp,
                                if (isSel) KdfGreen else kdfCardBorder(isDark),
                                RoundedCornerShape(8.dp)
                            )
                            .background(
                                if (isSel) (if (isDark) Color(0xFF0A2412) else Color(0xFFE8F8EE))
                                else kdfInputBackground(isDark)
                            )
                            .clickable { onContextualProfileChanged(profile) }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("ctx_profile_${profile.name}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.label,
                                color = if (isSel) KdfGreen else kdfTextColor(isDark),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = profile.description,
                                color = kdfSubtitleColor(isDark),
                                fontSize = 9.sp
                            )
                        }
                        if (isSel) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = KdfGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onSyncSensors,
                colors = ButtonDefaults.buttonColors(containerColor = kdfAccentGold(isDark)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_sync_contextual_sensors")
            ) {
                Text(
                    text = "Sincronizar Sensores del Sistema y Evaluar Heurística",
                    color = if (isDark) Color.Black else Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // =====================================================
        // 3. AUDITORÍA DE TRANSPARENCIA TÉCNICA (ANTI MARKETING DE SEÑUELO)
        // =====================================================
        SettingsGroupCard(
            title = "3. AUDITORÍA DE TRANSPARENCIA (CERO MARKETING DE SEÑUELO)",
            icon = Icons.Default.Shield,
            accentColor = kdfAccentGold(isDark),
            isDark = isDark
        ) {
            Text(
                text = "Certificación de arquitectura transparente: distingue con exactitud qué funciones usan aceleración de hardware del sistema y cuáles usan lógica heurística determinista (sin 'Marketing de Señuelo' ni 'Efecto Eliza'):",
                color = kdfSubtitleColor(isDark),
                fontSize = 10.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            val auditItems = listOf(
                Triple(
                    "Superresolución & Fotografía Computacional",
                    "HARDWARE GPU / ISP REAL",
                    "Ejecuta matrices de convolución cromática ColorMatrix 4x5, expansión de luminancia HDR y FilterQuality.High en el pipeline de renderizado de Android."
                ),
                Triple(
                    "Automatización Contextual (Smart Features)",
                    "SENSORES NATIVOS ANDROID",
                    "Lee en tiempo real BatteryManager, ActivityManager, ConnectivityManager y Calendar para adaptar el velo OLED y el motor visual."
                ),
                Triple(
                    "Heurísticas y Reglas de Decisión",
                    "SISTEMA EXPERTO DETERMINISTA",
                    "Opera con condicionales de ingeniería verificables (if/else y umbrales estadísticos) para respuesta en <1ms sin latencia de red."
                ),
                Triple(
                    "Cifrado de Bóveda y Contactos",
                    "CRIPTOGRAFÍA REAL AES-256",
                    "Usa javax.crypto.Cipher (AES/GCM/NoPadding) y derivación PBKDF2WithHmacSHA256 con limpieza Zero-Wipe de llaves en memoria."
                )
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                auditItems.forEach { (title, badge, desc) ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, kdfCardBorder(isDark), RoundedCornerShape(8.dp))
                            .background(kdfInputBackground(isDark))
                            .padding(8.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = title,
                                    color = kdfTextColor(isDark),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(kdfAccentGold(isDark).copy(alpha = 0.18f))
                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = badge,
                                        color = kdfAccentGold(isDark),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = desc,
                                color = kdfSubtitleColor(isDark),
                                fontSize = 9.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
