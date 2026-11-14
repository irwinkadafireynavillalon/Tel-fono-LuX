package com.example.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WifiCalling3
import androidx.compose.material3.ripple
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppThemeMode
import com.example.model.Contact
import com.example.model.WifiCallingMode
import com.example.ui.theme.KdfBlack
import com.example.ui.theme.KdfBorder
import com.example.ui.theme.KdfBorderGold
import com.example.ui.theme.KdfGold
import com.example.ui.theme.KdfGoldDark
import com.example.ui.theme.KdfGoldLight
import com.example.ui.theme.KdfGreen
import com.example.ui.theme.KdfSilver
import com.example.ui.theme.KdfSilverDark
import com.example.ui.theme.KdfSurface
import com.example.ui.theme.KdfWifiBlue

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DialerScreen(
    dialerInput: String,
    contacts: List<Contact>,
    isVoWifiEnabled: Boolean,
    wifiCallingMode: WifiCallingMode,
    appThemeMode: AppThemeMode = AppThemeMode.DARK,
    defaultRingtone: String = "Oro Imperial KDF",
    simHardwareStatus: com.example.model.SimHardwareStatus = com.example.model.SimHardwareStatus(),
    onDefaultRingtoneChanged: (String) -> Unit = {},
    onPreviewRingtone: (String) -> Unit = {},
    onSimulateIncomingCall: () -> Unit = {},
    onSelectSimLine: (com.example.model.PreferredSimLine) -> Unit = {},
    onRescanSimHardware: () -> Unit = {},
    onAppendDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onClearDialer: () -> Unit,
    onStartCall: (String, String?) -> Unit
) {
    val isDark = appThemeMode == AppThemeMode.DARK
    val view = LocalView.current
    val context = androidx.compose.ui.platform.LocalContext.current

    val customRingtoneLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            val title = com.example.sound.KdfSoundManager.resolveAudioTitle(context, uri)
            val encoded = com.example.sound.KdfSoundManager.encodeCustomRingtone(title, uri)
            onDefaultRingtoneChanged(encoded)
            onPreviewRingtone(encoded)
        }
    }

    val phoneStatePermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { _ ->
        onRescanSimHardware()
    }

    // Quick match contact lookup
    val matchedContact = remember(dialerInput, contacts) {
        if (dialerInput.length >= 3) {
            val clean = dialerInput.filter { it.isDigit() }
            contacts.firstOrNull { it.number.filter { c -> c.isDigit() }.contains(clean) }
        } else null
    }

    // Parent Column to fix call & secondary controls at bottom
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        // Scrollable controls section (padding 8dp, vertical spacing 12dp)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // --- Quick Action Bar: Simular Llamada Entrante & Mi Tono Personalizado ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isDark) Color(0xFF231130) else Color(0xFFF3E5F5),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF9C27B0)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dialer_simulate_incoming_btn")
                        .clickable {
                            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                            onSimulateIncomingCall()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Probar Llamada Entrante",
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Recibir Llamada",
                            color = if (isDark) Color(0xFFFFD700) else Color(0xFF4A148C),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isDark) Color(0xFF1A1914) else Color(0xFFFAF6EB),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isDark) KdfBorderGold else Color(0xFFD4AF37)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dialer_pick_custom_ringtone_btn")
                        .clickable {
                            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                            customRingtoneLauncher.launch(arrayOf("audio/*"))
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "🎵 ${com.example.sound.KdfSoundManager.formatRingtoneDisplayName(defaultRingtone).removePrefix("🎵 ")}",
                            color = if (isDark) KdfSilver else Color(0xFF1C1C24),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // --- SIM Física (Nano-SIM) & eSIM (eUICC) Detector + Active Line Selector ---
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isDark) Color(0xFF13111A) else Color(0xFFF4F1FA),
                border = androidx.compose.foundation.BorderStroke(
                    0.8.dp,
                    if (isDark) Color(0xFF7B1FA2) else Color(0xFF9C27B0)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dialer_sim_esim_bar")
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (simHardwareStatus.isEsimHardwareSupported) {
                                "📡 Hardware: SIM Física + Chip eSIM (eUICC) Activo"
                            } else {
                                "📡 Hardware: SIM Física (${simHardwareStatus.modemSlotCount} Ranuras)"
                            },
                            color = if (isDark) KdfGoldLight else Color(0xFF6A1B9A),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Escanear SIM/eSIM",
                            color = if (isDark) Color(0xFF00E676) else Color(0xFF1B5E20),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    if (!simHardwareStatus.hasPhoneStatePermission) {
                                        phoneStatePermissionLauncher.launch(android.Manifest.permission.READ_PHONE_STATE)
                                    } else {
                                        onRescanSimHardware()
                                    }
                                }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .testTag("btn_dialer_scan_sim_esim")
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    val simOptions = listOf(
                        com.example.model.PreferredSimLine.PHYSICAL_SIM to "SIM 1 Física",
                        com.example.model.PreferredSimLine.ESIM_DIGITAL to "eSIM Digital",
                        com.example.model.PreferredSimLine.AUTO_DUAL to "Dual Auto"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        simOptions.forEach { (lineMode, label) ->
                            val isSelected = simHardwareStatus.preferredSimLine == lineMode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) {
                                            if (lineMode == com.example.model.PreferredSimLine.ESIM_DIGITAL) Color(0xFF6A1B9A)
                                            else KdfGold.copy(alpha = 0.25f)
                                        } else {
                                            if (isDark) Color(0xFF1D1B26) else Color(0xFFEAE6F2)
                                        }
                                    )
                                    .border(
                                        width = if (isSelected) 1.dp else 0.5.dp,
                                        color = if (isSelected) KdfGold else Color(0xFF5E5A6E),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        onSelectSimLine(lineMode)
                                    }
                                    .padding(vertical = 4.dp, horizontal = 4.dp)
                                    .testTag("sim_mode_${lineMode.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) {
                                        if (lineMode == com.example.model.PreferredSimLine.ESIM_DIGITAL) Color.White else KdfGoldLight
                                    } else {
                                        if (isDark) KdfSilver else Color(0xFF333344)
                                    },
                                    fontSize = 9.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // --- Quick match badge ---
            if (matchedContact != null) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isDark) Color(0xFF1B1B22) else Color(0xFFF2F2F8),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isDark) KdfBorderGold else Color(0xFFD4AF37)
                    ),
                    modifier = Modifier.clickable {
                        onStartCall(matchedContact.number, matchedContact.name)
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = if (isDark) KdfGold else Color(0xFF9E7008),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${matchedContact.name} (${matchedContact.number})",
                            color = if (isDark) KdfGoldLight else Color(0xFF8C6400),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // --- Digits Display ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (dialerInput.isEmpty()) "" else dialerInput,
                        color = if (isDark) KdfSilver else Color(0xFF14141C),
                        fontSize = when {
                            dialerInput.length > 14 -> 20.sp
                            dialerInput.length > 10 -> 24.sp
                            else -> 30.sp
                        },
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dialer_display")
                    )

                    if (dialerInput.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                onBackspace()
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("dialer_backspace")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                contentDescription = "Borrar dígito",
                                tint = if (isDark) KdfGold else Color(0xFF9E7008),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                val activeSimTag = com.example.util.KdfSimDetector.resolveActiveSimBadgeForCall(simHardwareStatus)
                if (dialerInput.isNotEmpty()) {
                    Text(
                        text = "$activeSimTag • ${if (isVoWifiEnabled) "VoWiFi HD" else "Red 5G"}",
                        color = if (isDark) (if (isVoWifiEnabled) KdfWifiBlue else KdfSilverDark) else (if (isVoWifiEnabled) Color(0xFF0277BD) else Color(0xFF5A5A66)),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                } else {
                    Text(
                        text = "Línea activa: $activeSimTag • Códigos (*#06#)",
                        color = if (isDark) KdfSilverDark.copy(alpha = 0.7f) else Color(0xFF808090),
                        fontSize = 10.sp
                    )
                }
            }

            // --- 3x4 Dialpad (vertical spacing 12dp) ---
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val rows = listOf(
                    listOf("1", "Buzón"), listOf("2", "ABC"), listOf("3", "DEF"),
                    listOf("4", "GHI"), listOf("5", "JKL"), listOf("6", "MNO"),
                    listOf("7", "PQRS"), listOf("8", "TUV"), listOf("9", "WXYZ"),
                    listOf("*", "MMI"), listOf("0", "+"), listOf("#", "SEC")
                )

                rows.chunked(3).forEach { rowKeys ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        rowKeys.forEach { key ->
                            DialerKey(
                                digit = key[0],
                                letters = key[1],
                                isDark = isDark,
                                onKeyClick = {
                                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                    onAppendDigit(key[0])
                                },
                                onLongClick = if (key[0] == "0") {
                                    {
                                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                        onAppendDigit("+")
                                    }
                                } else null
                            )
                        }
                    }
                }
            }
        }

        // --- Fixed Bottom Bar: Clean Horizontal Row of Secondary Controls + Call Action Button ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Secondary Control Left: Quick VoWiFi / Security Prefix (+)
            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        onAppendDigit("+")
                    },
                shape = CircleShape,
                color = if (isDark) Color(0xFF1A1A22) else Color(0xFFF0F0F5),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (isDark) KdfBorderGold else Color(0xFFD4AF37))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.WifiCalling3,
                        contentDescription = "Prefijo Internacional VoWiFi",
                        tint = if (isVoWifiEnabled) KdfWifiBlue else KdfGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Primary Action: Compact Call Button Fixed at Bottom Center
            Surface(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .testTag("dialer_call_button")
                    .clickable {
                        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                        if (dialerInput.isNotEmpty()) {
                            onStartCall(dialerInput, matchedContact?.name)
                        } else {
                            val fallback = contacts.firstOrNull { it.isFavorite } ?: contacts.firstOrNull()
                            if (fallback != null) {
                                onStartCall(fallback.number, fallback.name)
                            } else {
                                onStartCall("+52 55 8890 2140", "Central KDF Segura")
                            }
                        }
                    },
                shape = CircleShape,
                color = Color.Transparent,
                border = androidx.compose.foundation.BorderStroke(2.dp, if (isDark) KdfGold else Color(0xFFD4AF37))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF00C853), Color(0xFF1B5E20))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = "Iniciar Llamada",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            // Secondary Control Right: Clear / Backspace
            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .combinedClickable(
                        onClick = {
                            if (dialerInput.isNotEmpty()) {
                                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                onBackspace()
                            }
                        },
                        onLongClick = {
                            if (dialerInput.isNotEmpty()) {
                                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                onClearDialer()
                            }
                        }
                    ),
                shape = CircleShape,
                color = if (isDark) Color(0xFF1A1A22) else Color(0xFFF0F0F5),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (isDark) KdfBorderGold else Color(0xFFD4AF37))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = "Borrar o Limpiar",
                        tint = if (isDark) KdfSilver else Color(0xFF333344),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DialerKey(
    digit: String,
    letters: String,
    isDark: Boolean = true,
    onKeyClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    val outerColor = if (isDark) KdfGold else Color(0xFFD4AF37)
    val innerColor = if (isDark) KdfSilver else Color(0xFFBCCCDC)

    Box(
        modifier = Modifier
            .size(62.dp)
            .padding(1.5.dp)
            .clip(CircleShape)
            // Outer Metallic Frame (Gold)
            .border(2.dp, Brush.sweepGradient(listOf(outerColor, innerColor, outerColor)), CircleShape)
            .padding(2.dp)
            // Inner Metallic Frame (Silver/Chrome)
            .border(1.2.dp, Brush.verticalGradient(listOf(innerColor, outerColor.copy(alpha = 0.5f), innerColor)), CircleShape)
            .background(
                Brush.radialGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF25252B), Color(0xFF101014))
                    } else {
                        listOf(Color(0xFFFFFFFF), Color(0xFFF0F0F5))
                    }
                )
            )
            .combinedClickable(
                onClick = onKeyClick,
                onLongClick = onLongClick,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = outerColor.copy(alpha = 0.3f))
            )
            .testTag("key_$digit"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = digit,
                color = if (isDark) KdfSilver else Color(0xFF181822),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
            if (letters.isNotEmpty()) {
                Text(
                    text = letters,
                    color = if (isDark) KdfSilverDark else Color(0xFF656575),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp
                )
            }
        }
    }
}
