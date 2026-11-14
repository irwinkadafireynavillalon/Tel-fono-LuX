package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppThemeMode
import com.example.model.KdfThemePreset
import com.example.ui.components.KdfHeader
import com.example.ui.theme.kdfTextColor

@Composable
fun MainScreen(
    currentThemePreset: KdfThemePreset,
    isDark: Boolean,
    isVoWifiActive: Boolean = true,
    wifiSsid: String = "KDF-A&O-SECURE-WIFI6",
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    onLogoClick: () -> Unit = {},
    snackbarHostState: SnackbarHostState,
    content: @Composable (Int) -> Unit
) {
    val tabTitles = listOf("Buscador", "Teclado", "Historial", "Bóveda", "Ajustes")
    val tabTags = listOf("tab_contacts", "tab_dialer", "tab_history", "tab_recordings", "tab_settings")
    val tabIcons = listOf(
        Icons.Default.Search,
        Icons.Default.Dialpad,
        Icons.Default.History,
        Icons.Default.Lock,
        Icons.Default.Settings
    )

    val primaryAccent = Color(currentThemePreset.primaryAccentHex)
    val secondaryMetal = Color(currentThemePreset.secondaryHex)
    val surfaceColor = Color(currentThemePreset.surfaceHex)
    val borderColor = Color(currentThemePreset.borderHex)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(currentThemePreset.backgroundHex).copy(alpha = 0.96f))
                    .statusBarsPadding()
            ) {
                KdfHeader(
                    isVoWifiActive = isVoWifiActive,
                    ssid = wifiSsid,
                    appThemeMode = if (isDark) AppThemeMode.DARK else AppThemeMode.LIGHT,
                    onLogoClick = onLogoClick
                )

                // Compact Heraldic Bimetallic Top TabRow
                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = surfaceColor,
                    contentColor = primaryAccent,
                    indicator = { tabPositions ->
                        if (selectedTabIndex in tabPositions.indices) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                                height = 2.5.dp,
                                color = primaryAccent
                            )
                        }
                    },
                    divider = {
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(primaryAccent, secondaryMetal, primaryAccent)
                                    )
                                )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .border(0.8.dp, borderColor.copy(alpha = 0.65f))
                ) {
                    tabTitles.forEachIndexed { index, title ->
                        val isSelected = selectedTabIndex == index
                        Tab(
                            selected = isSelected,
                            onClick = { onTabSelected(index) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag(tabTags[index]),
                            icon = {
                                Icon(
                                    imageVector = tabIcons[index],
                                    contentDescription = title,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (isSelected) primaryAccent else secondaryMetal.copy(alpha = 0.65f)
                                )
                            },
                            text = {
                                Text(
                                    text = title,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) primaryAccent else kdfTextColor(isDark).copy(alpha = 0.8f)
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            content(selectedTabIndex)
        }
    }
}
