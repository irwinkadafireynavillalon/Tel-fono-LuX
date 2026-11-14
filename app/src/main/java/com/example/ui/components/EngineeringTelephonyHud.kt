package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EngineeringTelemetry
import com.example.ui.theme.KdfGold
import com.example.ui.theme.KdfGreen
import com.example.ui.theme.KdfSilver
import com.example.ui.theme.KdfSilverDark
import com.example.ui.theme.KdfWifiBlue

@Composable
fun EngineeringTelephonyHud(
    telemetry: EngineeringTelemetry,
    onRunDiagnostic: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "hud_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // --- Header Card: Border Gold, Letters Silver ---
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131317)),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, KdfGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(KdfGreen)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "TELEMETRÍA EN VIVO (VoWiFi / IMS)",
                            color = KdfSilver,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            letterSpacing = 0.5.sp
                        )
                    }

                    // Diagnostic Test Button: Border Gold, Text Silver
                    Button(
                        onClick = onRunDiagnostic,
                        enabled = !telemetry.isRunningTest,
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, KdfGold),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF261E0E),
                            contentColor = KdfSilver
                        ),
                        modifier = Modifier.testTag("run_diagnostic_button")
                    ) {
                        if (telemetry.isRunningTest) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = KdfGold,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Analizando...", fontSize = 11.sp, color = KdfSilver)
                        } else {
                            Icon(Icons.Default.NetworkCheck, contentDescription = null, tint = KdfGold, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Diagnosticar", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = KdfSilver)
                        }
                    }
                }
            }
        }

        // --- Panel 1: Estado de Conexión Wi-Fi & Nivel de Señal (Border Gold, Letters Silver) ---
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131317)),
            border = androidx.compose.foundation.BorderStroke(1.dp, KdfGold),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("wifi_telemetry_card")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Wifi,
                        contentDescription = "Wi-Fi Telemetría",
                        tint = KdfWifiBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CONECTIVIDAD WI-FI & NIVEL DE SEÑAL",
                        color = KdfSilver,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Nivel de Señal RSSI:",
                        color = KdfSilver,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SignalCellularAlt,
                            contentDescription = null,
                            tint = when {
                                telemetry.wifiSignalDbm > -60 -> KdfGreen
                                telemetry.wifiSignalDbm > -75 -> KdfGold
                                else -> MaterialTheme.colorScheme.error
                            },
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${telemetry.wifiSignalDbm} dBm (Excelente)",
                            color = KdfSilver,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                val signalRatio = ((telemetry.wifiSignalDbm + 90) / 60f).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { signalRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = when {
                        telemetry.wifiSignalDbm > -60 -> KdfGreen
                        telemetry.wifiSignalDbm > -75 -> KdfGold
                        else -> MaterialTheme.colorScheme.error
                    },
                    trackColor = Color(0xFF222228)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricMiniBoxSilverGold(label = "SSID Activo", value = telemetry.wifiSsid)
                    MetricMiniBoxSilverGold(label = "Banda", value = "${telemetry.wifiFrequencyGhz} GHz (Wi-Fi 6)")
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricMiniBoxSilverGold(label = "Velocidad de Enlace", value = "${telemetry.wifiLinkSpeedMbps} Mbps")
                    MetricMiniBoxSilverGold(label = "Latencia RTT", value = "${telemetry.latencyMs} ms")
                    MetricMiniBoxSilverGold(label = "Pérdida Paquetes", value = "%.2f%%".format(telemetry.packetLossPercent))
                }
            }
        }

        // --- Panel 2: NPU Power Saving & Latency Optimization (Border Gold, Letters Silver) ---
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131317)),
            border = androidx.compose.foundation.BorderStroke(1.dp, KdfGold),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("npu_telemetry_card")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Memory,
                            contentDescription = null,
                            tint = KdfGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ESTADO DEL NPU & OPTIMIZACIÓN VoIP",
                            color = KdfSilver,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }

                    // Mode Badge: Border Gold, Letters Silver
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, KdfGold, RoundedCornerShape(8.dp))
                            .background(if (telemetry.isNpuPowerSaveMode) Color(0xFF112918) else Color(0xFF2E1C0A))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (telemetry.isNpuPowerSaveMode) "MODO ECO ACTIVO" else "TURBO DESEMPEÑO",
                            color = KdfSilver,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricMiniBoxSilverGold(
                        label = "Consumo NPU",
                        value = "%.2f W (%s)".format(
                            telemetry.npuPowerConsumptionWatts,
                            if (telemetry.isNpuPowerSaveMode) "-64% Ahorro" else "Estándar"
                        )
                    )
                    MetricMiniBoxSilverGold(
                        label = "Latencia DSP Audio",
                        value = "%.1f ms (<6ms Óptimo)".format(telemetry.audioDspLatencyMs)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricMiniBoxSilverGold(
                        label = "Gobernador NPU",
                        value = telemetry.npuGovernor
                    )
                    MetricMiniBoxSilverGold(
                        label = "Cancelación Eco IA",
                        value = "AEC Cuantizado INT8"
                    )
                }
            }
        }

        // --- Panel 3: Códecs de Audio Utilizados en la Llamada (Border Gold, Letters Silver) ---
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131317)),
            border = androidx.compose.foundation.BorderStroke(1.dp, KdfGold),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("codec_telemetry_card")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = "Códecs de Audio",
                        tint = KdfGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CÓDECS DE AUDIO EN LLAMADA (TIEMPO REAL)",
                        color = KdfSilver,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = telemetry.activeCodec.label,
                            color = KdfSilver,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            text = "${telemetry.codecBitrateKbps} kbps • Muestreo: ${telemetry.sampleRateHz} Hz",
                            color = KdfSilverDark,
                            fontSize = 11.sp
                        )
                    }

                    // MOS Score Pill: Border Gold, Letters Silver
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1B1B22))
                            .border(1.dp, KdfGold, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "MOS %.2f / 5.0".format(telemetry.mosScore),
                            color = KdfSilver,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricMiniBoxSilverGold(label = "Ancho de Banda", value = telemetry.activeCodec.frequency)
                    MetricMiniBoxSilverGold(label = "Jitter de Voz", value = "${telemetry.jitterMs} ms")
                    MetricMiniBoxSilverGold(label = "Frame Size", value = "20 ms")
                }
            }
        }

        // --- Panel 4: Gráfica en Tiempo Real de Latencia, Jitter y Pérdida de Paquetes ---
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131317)),
            border = androidx.compose.foundation.BorderStroke(1.dp, KdfGold),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("realtime_telemetry_chart_card")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = "Gráfica Telemetría",
                            tint = KdfGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "OSCILOSCOPIO VoWiFi: LATENCIA, JITTER & PACKET LOSS",
                            color = KdfSilver,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp
                        )
                    }
                }

                // Legend row
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(KdfGold))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Latencia (${telemetry.latencyMs}ms)", color = KdfSilver, fontSize = 10.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(KdfWifiBlue))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Jitter (${telemetry.jitterMs}ms)", color = KdfSilver, fontSize = 10.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(KdfGreen))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Loss (${"%.2f".format(telemetry.packetLossPercent)}%)", color = KdfSilver, fontSize = 10.sp)
                    }
                }

                // Canvas Line Chart
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF09090C))
                        .border(1.dp, KdfGold.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    val latSeries = telemetry.latencyHistoryMs
                    val jitSeries = telemetry.jitterHistoryMs
                    val lossSeries = telemetry.packetLossHistory

                    Canvas(modifier = Modifier.fillMaxWidth().height(90.dp)) {
                        val w = size.width
                        val h = size.height

                        // Horizontal reference grid lines
                        for (row in 1..3) {
                            val yGrid = h * (row / 4f)
                            drawLine(
                                color = Color(0xFF23232C),
                                start = Offset(0f, yGrid),
                                end = Offset(w, yGrid),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        fun drawSeries(values: List<Float>, minVal: Float, maxVal: Float, strokeColor: Color) {
                            if (values.size < 2) return
                            val path = Path()
                            val stepX = w / (values.size - 1).coerceAtLeast(1)
                            values.forEachIndexed { idx, v ->
                                val norm = ((v - minVal) / (maxVal - minVal).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
                                val x = idx * stepX
                                val y = h - (norm * (h * 0.82f) + h * 0.08f)
                                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                drawCircle(color = strokeColor, radius = 2.5.dp.toPx(), center = Offset(x, y))
                            }
                            drawPath(path = path, color = strokeColor, style = Stroke(width = 2.dp.toPx()))
                        }

                        drawSeries(latSeries, 5f, 25f, KdfGold)
                        drawSeries(jitSeries, 0.2f, 3.0f, KdfWifiBlue)
                        drawSeries(lossSeries, 0.0f, 0.20f, KdfGreen)
                    }
                }
            }
        }
    }
}

@Composable
fun MetricMiniBoxSilverGold(label: String, value: String) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF0C0C0F))
            .border(1.dp, KdfGold.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Text(text = label, color = KdfSilverDark, fontSize = 9.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, color = KdfSilver, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
