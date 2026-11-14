package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallMissed
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WifiCalling3
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppThemeMode
import com.example.model.CallLogEntry
import com.example.model.CallType
import com.example.ui.theme.KdfBlack
import com.example.ui.theme.KdfBorder
import com.example.ui.theme.KdfBorderGold
import com.example.ui.theme.KdfGold
import com.example.ui.theme.KdfGoldLight
import com.example.ui.theme.KdfGreen
import com.example.ui.theme.KdfRed
import com.example.ui.theme.KdfSilver
import com.example.ui.theme.KdfSilverDark
import com.example.ui.theme.KdfSurfaceElevated
import com.example.ui.theme.KdfWifiBlue

@Composable
fun CallLogScreen(
    callLogs: List<CallLogEntry>,
    currentPlayingId: String?,
    isAudioPlaying: Boolean,
    audioProgress: Float,
    appThemeMode: AppThemeMode = AppThemeMode.DARK,
    onCallClick: (String, String?) -> Unit,
    onPlayRecording: (String) -> Unit,
    onPauseRecording: () -> Unit
) {
    val isDark = appThemeMode == AppThemeMode.DARK
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabTitles = listOf("Todas", "Perdidas", "Grabadas", "Spam")

    val filteredLogs = remember(selectedTab, callLogs) {
        when (selectedTab) {
            0 -> callLogs
            1 -> callLogs.filter { it.type == CallType.MISSED }
            2 -> callLogs.filter { it.isRecorded && it.recordingId != null }
            3 -> callLogs.filter { it.isSpam }
            else -> callLogs
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        // --- Tabs ---
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = if (isDark) Color(0xFF0F0F12) else Color(0xFFF3F3F7),
            contentColor = if (isDark) KdfGold else Color(0xFF9E7008),
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = if (isDark) KdfGold else Color(0xFF9E7008)
                )
            }
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            color = if (selectedTab == index) KdfGoldLight else KdfSilverDark,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    }
                )
            }
        }

        // --- List of call logs ---
        if (filteredLogs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay registros en esta categoría",
                    color = KdfSilverDark,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredLogs, key = { it.id }) { log ->
                    CallLogCard(
                        entry = log,
                        isPlayingThis = currentPlayingId == log.recordingId && isAudioPlaying,
                        audioProgress = if (currentPlayingId == log.recordingId) audioProgress else 0f,
                        isDark = isDark,
                        onCall = { onCallClick(log.number, log.contactName) },
                        onPlay = { log.recordingId?.let { onPlayRecording(it) } },
                        onPause = onPauseRecording
                    )
                }
            }
        }
    }
}

@Composable
fun CallLogCard(
    entry: CallLogEntry,
    isPlayingThis: Boolean,
    audioProgress: Float,
    isDark: Boolean = true,
    onCall: () -> Unit,
    onPlay: () -> Unit,
    onPause: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF141419) else Color(0xFFFFFFFF)
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (entry.isSpam) KdfRed else (if (isDark) KdfGold else Color(0xFFD4AF37))
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("call_log_${entry.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Direction icon + Info
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    entry.isSpam -> KdfRed.copy(alpha = 0.15f)
                                    entry.type == CallType.MISSED -> KdfRed.copy(alpha = 0.15f)
                                    else -> if (isDark) Color(0xFF1F1F24) else Color(0xFFEDEBF2)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                entry.isSpam -> Icons.Default.Warning
                                entry.type == CallType.OUTGOING -> Icons.AutoMirrored.Filled.CallMade
                                entry.type == CallType.INCOMING -> Icons.AutoMirrored.Filled.CallReceived
                                entry.type == CallType.MISSED -> Icons.AutoMirrored.Filled.CallMissed
                                else -> Icons.AutoMirrored.Filled.CallMissed
                            },
                            contentDescription = null,
                            tint = when {
                                entry.isSpam -> KdfRed
                                entry.type == CallType.MISSED -> KdfRed
                                entry.type == CallType.OUTGOING -> KdfGreen
                                else -> if (isDark) KdfGold else Color(0xFF9E7008)
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = entry.contactName ?: entry.number,
                                color = if (entry.isSpam) KdfRed else (if (isDark) KdfSilver else Color(0xFF1C1C24)),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.SansSerif,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Text(
                                text = "${entry.timestamp} • ${formatDuration(entry.durationSeconds)}",
                                color = if (isDark) KdfSilverDark else Color(0xFF656574),
                                fontSize = 11.sp
                            )

                            if (entry.isVoWifi) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.WifiCalling3,
                                        contentDescription = "VoWiFi",
                                        tint = KdfWifiBlue,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "VoWiFi",
                                        color = KdfWifiBlue,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Call action button
                IconButton(
                    onClick = onCall,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = "Llamar",
                        tint = KdfGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Spam warning banner
            if (entry.isSpam && entry.spamReason != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(KdfRed.copy(alpha = 0.12f))
                        .border(1.dp, KdfRed.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Escudo KDF: ${entry.spamReason} (Riesgo: ${entry.spamScore}%)",
                        color = KdfRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Recording player widget if recorded
            if (entry.isRecorded && entry.recordingId != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF1E1C16))
                        .border(1.dp, KdfBorderGold.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Play/Pause button
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(KdfGold)
                                .clickable {
                                    if (isPlayingThis) onPause() else onPlay()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlayingThis) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlayingThis) "Pausar" else "Reproducir",
                                tint = KdfBlack,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = null,
                                        tint = KdfGoldLight,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "GRABACIÓN VOZ KDF",
                                        color = KdfGoldLight,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = KdfSilverDark,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "AES-256",
                                        color = KdfSilverDark,
                                        fontSize = 9.sp
                                    )
                                }
                            }

                            if (isPlayingThis) {
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { audioProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = KdfGold,
                                    trackColor = Color(0xFF333333)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatDuration(seconds: Int): String {
    if (seconds <= 0) return "0 s"
    val mins = seconds / 60
    val secs = seconds % 60
    return if (mins > 0) "${mins}m ${secs}s" else "${secs}s"
}
