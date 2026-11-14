package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WifiCalling3
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.ActiveCallState
import com.example.ui.theme.KdfGold
import com.example.ui.theme.KdfGoldLight
import com.example.ui.theme.KdfGreen
import com.example.ui.theme.KdfRed
import com.example.ui.theme.KdfSilver
import com.example.ui.theme.KdfSilverDark
import com.example.ui.theme.KdfWifiBlue
import com.example.ui.theme.kdfAccentGold
import com.example.ui.theme.kdfSubtitleColor
import com.example.ui.theme.kdfTextColor
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun ActiveCallOverlay(
    activeCall: ActiveCallState,
    liveWaveforms: List<Float>,
    isDark: Boolean = true,
    onAnswerCall: () -> Unit = {},
    onRejectCall: () -> Unit = {},
    onToggleRecording: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleHold: () -> Unit,
    onToggleKeypad: () -> Unit,
    onToggleAudioPrivacy: () -> Unit = {},
    onAppendDtmf: (String) -> Unit,
    onEndCall: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave_motion")

    // Smooth horizontal phase for fluid continuous wave animation
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase_motion"
    )

    // Pulsing recording indicator
    val recPulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rec_pulse"
    )

    // Pulsing ring for incoming call
    val ringingPulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_pulse"
    )

    val backgroundBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF070709),
                Color(0xFF141419),
                Color(0xFF070709)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFFFFF),
                Color(0xFFF6F6FA),
                Color(0xFFFFFFFF)
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .padding(horizontal = 22.dp, vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // --- Incoming Call Heads-Up Notification Banner (Vista de Notificación Entrante) ---
            if (activeCall.isRinging || activeCall.isIncoming) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isDark) Color(0xFF170B26) else Color(0xFFFFF8E7),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, kdfAccentGold(isDark)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .testTag("incoming_call_headsup_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(KdfGreen.copy(alpha = 0.2f))
                                    .border(1.dp, KdfGreen, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Call,
                                    contentDescription = null,
                                    tint = KdfGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "NOTIFICACIÓN DE LLAMADA ENTRANTE",
                                    color = kdfAccentGold(isDark),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                )
                                Text(
                                    text = "${activeCall.contactName} • ${activeCall.number}",
                                    color = kdfTextColor(isDark),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${activeCall.activeSimLineLabel} • Tono: ${com.example.sound.KdfSoundManager.formatRingtoneDisplayName(activeCall.ringtoneName)}",
                                    color = kdfSubtitleColor(isDark),
                                    fontSize = 10.sp
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(KdfRed)
                                    .clickable(onClick = onRejectCall),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CallEnd,
                                    contentDescription = "Rechazar desde notificación",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(KdfGreen)
                                    .clickable(onClick = onAnswerCall),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Call,
                                    contentDescription = "Contestar desde notificación",
                                    tint = Color.Black,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // --- Top Header: VoWiFi, SIM/eSIM & Security Badge ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // VoWiFi + SIM/eSIM Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color(0xFF0B1B26) else Color(0xFFE3F4FC))
                        .border(1.dp, kdfAccentGold(isDark), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.WifiCalling3,
                            contentDescription = "VoWiFi",
                            tint = KdfWifiBlue,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${activeCall.activeSimLineLabel} • ${if (activeCall.isVoWifi) "VoWiFi" else "5G"}",
                            color = kdfTextColor(isDark),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Security Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color(0xFF1F1A0F) else Color(0xFFFFF9ED))
                        .border(1.dp, kdfAccentGold(isDark), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = kdfAccentGold(isDark),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "KDF Cifrado AES-256",
                            color = kdfTextColor(isDark),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // --- Contact Identity & Selected Avatar / Photo ---
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 12.dp)
            ) {
                // Large Avatar with Gold / Silver Pulsing Frame
                Box(
                    modifier = Modifier
                        .size(118.dp)
                        .scale(if (activeCall.isRinging) ringingPulse else 1f)
                        .clip(CircleShape)
                        .border(3.dp, kdfAccentGold(isDark), CircleShape)
                        .background(if (isDark) Color(0xFF111116) else Color(0xFFF7F4EA)),
                    contentAlignment = Alignment.Center
                ) {
                    val avatarUri = activeCall.contactAvatarUri
                    if (!avatarUri.isNullOrBlank()) {
                        if (avatarUri.startsWith("preset:")) {
                            when (avatarUri) {
                                "preset:doctor" -> Icon(Icons.Default.MedicalServices, contentDescription = null, tint = kdfAccentGold(isDark), modifier = Modifier.size(60.dp))
                                "preset:engineer" -> Icon(Icons.Default.Engineering, contentDescription = null, tint = kdfAccentGold(isDark), modifier = Modifier.size(60.dp))
                                "preset:shield" -> Icon(Icons.Default.Security, contentDescription = null, tint = kdfAccentGold(isDark), modifier = Modifier.size(60.dp))
                                "preset:executive" -> Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = kdfAccentGold(isDark), modifier = Modifier.size(60.dp))
                                "preset:silver_titan" -> Icon(Icons.Default.Person, contentDescription = null, tint = KdfSilver, modifier = Modifier.size(60.dp))
                                else -> Icon(Icons.Default.Star, contentDescription = null, tint = kdfAccentGold(isDark), modifier = Modifier.size(60.dp))
                            }
                        } else {
                            // User selected photo from Gallery
                            AsyncImage(
                                model = avatarUri,
                                contentDescription = "Foto de ${activeCall.contactName}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        // Fallback emblem or initial
                        Image(
                            painter = painterResource(id = R.drawable.img_kdf_logo_1792028651784),
                            contentDescription = "Emblema KDF",
                            modifier = Modifier.size(118.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Name in Silver / Dark with Gold font
                Text(
                    text = activeCall.contactName,
                    color = kdfTextColor(isDark),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = activeCall.number,
                    color = kdfSubtitleColor(isDark),
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                // Call State: Either Incoming / Ringing OR Active Call Duration
                if (activeCall.isRinging || activeCall.isIncoming) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isDark) Color(0xFF2E240D) else Color(0xFFFFF4D8))
                            .border(1.dp, kdfAccentGold(isDark), RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = kdfAccentGold(isDark),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Tono: ${com.example.sound.KdfSoundManager.formatRingtoneDisplayName(activeCall.ringtoneName)} (Sonando)",
                                color = kdfAccentGold(isDark),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    // Call Duration Counter
                    Text(
                        text = "%02d:%02d".format(activeCall.durationSeconds / 60, activeCall.durationSeconds % 60),
                        color = kdfTextColor(isDark),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                }
            }

            // --- FLUID MICROPHONE-REACTIVE WAVE ANIMATION (During Recording or Call) ---
            if (!activeCall.isRinging && activeCall.isRecording) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isDark) Color(0xFF141012) else Color(0xFFFFF0F2))
                        .border(1.dp, KdfRed.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .scale(recPulse)
                                        .clip(CircleShape)
                                        .background(KdfRed)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "GRABANDO LLAMADA (AES-256)",
                                    color = KdfRed,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                            }
                            Text(
                                text = "Nivel Mic: %+.1f dB".format(activeCall.micInputLevelDb),
                                color = kdfSubtitleColor(isDark),
                                fontSize = 10.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Wave canvas
                        val waveColor = KdfRed
                        val waveAlpha = 0.85f
                        val currentAmp = activeCall.micAmplitude

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            val w = size.width
                            val h = size.height
                            val midY = h / 2f

                            val path = Path()
                            val points = 60
                            val dx = w / points.toFloat()

                            val effectiveAmplitude = (currentAmp * (h * 0.42f)).coerceAtLeast(6f)

                            for (i in 0..points) {
                                val x = i * dx
                                val normalizedX = (i.toFloat() / points) * 2f * PI.toFloat()
                                val y = midY + sin(normalizedX * 2.2f + wavePhase).toFloat() * effectiveAmplitude *
                                        sin(normalizedX * 0.9f).toFloat()

                                if (i == 0) path.moveTo(x, y)
                                else path.lineTo(x, y)
                            }

                            drawPath(
                                path = path,
                                color = waveColor.copy(alpha = waveAlpha),
                                style = Stroke(width = 3.dp.toPx())
                            )
                        }
                    }
                }
            } else if (!activeCall.isRinging) {
                // Codec & encryption info badge
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color(0xFF131318) else Color(0xFFF2F2F7))
                        .border(1.dp, kdfAccentGold(isDark).copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.GraphicEq, contentDescription = null, tint = kdfAccentGold(isDark), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Códec EVS Super-Wideband (48 kHz)",
                                color = kdfTextColor(isDark),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "MOS 4.52",
                            color = KdfGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // --- Interactive Audio Privacy DSP Noise Suppression Pill ---
            if (!activeCall.isRinging) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (activeCall.isAudioPrivacyActive) {
                                if (isDark) Color(0xFF0A2115) else Color(0xFFE8F8EE)
                            } else {
                                if (isDark) Color(0xFF1A1A20) else Color(0xFFF0F0F5)
                            }
                        )
                        .border(
                            1.dp,
                            if (activeCall.isAudioPrivacyActive) KdfGreen else kdfAccentGold(isDark).copy(alpha = 0.4f),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onToggleAudioPrivacy() }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("btn_toggle_audio_privacy_call")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = "Filtro Acústico DSP",
                                tint = if (activeCall.isAudioPrivacyActive) KdfGreen else kdfSubtitleColor(isDark),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (activeCall.isAudioPrivacyActive)
                                    "Filtro Acústico DSP: Supresión -${activeCall.audioPrivacyCleanedDb} dB"
                                else "Filtro Acústico DSP: En Pausa (Tocar para activar)",
                                color = if (activeCall.isAudioPrivacyActive) KdfGreen else kdfSubtitleColor(isDark),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (activeCall.isAudioPrivacyActive) "VOZ AISLADA" else "OFF",
                            color = if (activeCall.isAudioPrivacyActive) KdfGreen else kdfSubtitleColor(isDark),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // In-Call DTMF Pad (when open)
            if (activeCall.isKeypadOpen && !activeCall.isRinging) {
                Surface(
                    color = if (isDark) Color(0xFF0F0E13) else Color(0xFFF7F7FB),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, kdfAccentGold(isDark)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = activeCall.dtmfSequence.ifBlank { "Teclado DTMF Activo" },
                            color = kdfTextColor(isDark),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        val keys = listOf(
                            listOf("1", "2", "3"),
                            listOf("4", "5", "6"),
                            listOf("7", "8", "9"),
                            listOf("*", "0", "#")
                        )
                        keys.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                row.forEach { digit ->
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(if (isDark) Color(0xFF1E1E26) else Color(0xFFECECF0))
                                            .clickable { onAppendDtmf(digit) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(digit, color = kdfTextColor(isDark), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }

            // --- BOTTOM CONTROLS: INCOMING CALL BUTTONS vs ACTIVE CALL CONTROLS ---
            if (activeCall.isRinging || activeCall.isIncoming) {
                // Incoming Call: Rechazar (Red), Silenciar Tono (Gold/Silver), Contestar (Green)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 28.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Reject Button
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(KdfRed)
                                .clickable(onClick = onRejectCall)
                                .testTag("btn_reject_call"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CallEnd,
                                contentDescription = "Rechazar Llamada",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Rechazar",
                            color = KdfRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Silence Ringtone Button
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, kdfAccentGold(isDark), CircleShape)
                                .background(if (isDark) Color(0xFF1E190E) else Color(0xFFFAF3E0))
                                .clickable { com.example.sound.KdfSoundManager.stopRinging() }
                                .testTag("btn_silence_ringtone"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MicOff,
                                contentDescription = "Silenciar Tono",
                                tint = kdfAccentGold(isDark),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Silenciar Tono",
                            color = kdfAccentGold(isDark),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Answer Button
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .scale(ringingPulse)
                                .clip(CircleShape)
                                .background(KdfGreen)
                                .clickable(onClick = onAnswerCall)
                                .testTag("btn_answer_call"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Contestar Llamada",
                                tint = Color.Black,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Contestar",
                            color = KdfGreen,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                // Active In-Call Controls
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Grid of Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CallActionButton(
                            icon = if (activeCall.isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                            label = if (activeCall.isMuted) "Silenciado" else "Mudo",
                            isActive = activeCall.isMuted,
                            isDark = isDark,
                            onClick = onToggleMute,
                            testTag = "btn_mute"
                        )
                        CallActionButton(
                            icon = Icons.Default.VolumeUp,
                            label = if (activeCall.isSpeakerOn) "Altavoz ON" else "Altavoz",
                            isActive = activeCall.isSpeakerOn,
                            isDark = isDark,
                            onClick = onToggleSpeaker,
                            testTag = "btn_speaker"
                        )
                        CallActionButton(
                            icon = if (activeCall.isRecording) Icons.Default.FiberManualRecord else Icons.Default.FiberManualRecord,
                            label = if (activeCall.isRecording) "Grabando" else "Grabar",
                            isActive = activeCall.isRecording,
                            activeBorder = KdfRed,
                            isDark = isDark,
                            onClick = onToggleRecording,
                            testTag = "btn_record_call"
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CallActionButton(
                            icon = if (activeCall.isHold) Icons.Default.PlayArrow else Icons.Default.Pause,
                            label = if (activeCall.isHold) "En Espera" else "Pausar",
                            isActive = activeCall.isHold,
                            isDark = isDark,
                            onClick = onToggleHold,
                            testTag = "btn_hold"
                        )
                        CallActionButton(
                            icon = Icons.Default.Dialpad,
                            label = "Teclado",
                            isActive = activeCall.isKeypadOpen,
                            isDark = isDark,
                            onClick = onToggleKeypad,
                            testTag = "btn_keypad"
                        )
                        // End Call Red Button
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(KdfRed)
                                .clickable(onClick = onEndCall)
                                .testTag("btn_end_call"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CallEnd,
                                contentDescription = "Colgar",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CallActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isActive: Boolean,
    activeBorder: Color = KdfGold,
    isDark: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .border(
                    width = if (isActive) 2.dp else 1.dp,
                    color = if (isActive) activeBorder else kdfAccentGold(isDark).copy(alpha = 0.5f),
                    shape = CircleShape
                )
                .background(
                    if (isActive) activeBorder.copy(alpha = 0.25f)
                    else (if (isDark) Color(0xFF16161B) else Color(0xFFEBEBF0))
                )
                .testTag(testTag),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) activeBorder else kdfTextColor(isDark),
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (isActive) activeBorder else kdfSubtitleColor(isDark),
            fontSize = 11.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
        )
    }
}
