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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiCalling3
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.KdfBorderGold
import com.example.ui.theme.KdfGold
import com.example.ui.theme.KdfGoldLight
import com.example.ui.theme.KdfSilver
import com.example.ui.theme.KdfSilverDark
import com.example.ui.theme.KdfWifiBlue

import com.example.model.AppThemeMode
import com.example.ui.theme.kdfAccentGold
import com.example.ui.theme.kdfSubtitleColor
import com.example.ui.theme.kdfTextColor

@Composable
fun KdfHeader(
    isVoWifiActive: Boolean = true,
    ssid: String = "KDF-A&O-5G",
    appThemeMode: AppThemeMode = AppThemeMode.DARK,
    onLogoClick: () -> Unit = {}
) {
    val isDark = appThemeMode == AppThemeMode.DARK
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Logo and Title
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.5.dp, kdfAccentGold(isDark), RoundedCornerShape(10.dp))
                        .background(if (isDark) Color.Black else Color(0xFFF0F0F5))
                        .clickable(onClick = onLogoClick),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = com.example.R.drawable.app_icon_fg),
                        contentDescription = "Logo KDF A&O Teléfono",
                        modifier = Modifier.size(44.dp),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "TELÉFONO KDF",
                            color = kdfAccentGold(isDark),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "A&O",
                            color = kdfTextColor(isDark),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Serif
                        )
                    }
                    Text(
                        text = "IMPERIAL TELECOM • BÓVEDA SEGURA",
                        color = kdfSubtitleColor(isDark),
                        fontSize = 9.sp,
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Wi-Fi Calling VoWiFi Pill Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                        1.dp,
                        if (isVoWifiActive) KdfWifiBlue.copy(alpha = 0.5f) else kdfAccentGold(isDark),
                        RoundedCornerShape(12.dp)
                    )
                    .background(
                        if (isVoWifiActive) {
                            if (isDark) Color(0xFF041E2F) else Color(0xFFE1F1FD)
                        } else {
                            if (isDark) Color(0xFF1A1A1E) else Color(0xFFF2F2F8)
                        }
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isVoWifiActive) Icons.Default.WifiCalling3 else Icons.Default.Security,
                        contentDescription = "Estado de Red VoWiFi",
                        tint = if (isVoWifiActive) KdfWifiBlue else kdfAccentGold(isDark),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isVoWifiActive) "VoWiFi HD" else "5G KDF",
                        color = if (isVoWifiActive) (if (isDark) KdfWifiBlue else Color(0xFF0277BD)) else kdfAccentGold(isDark),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
