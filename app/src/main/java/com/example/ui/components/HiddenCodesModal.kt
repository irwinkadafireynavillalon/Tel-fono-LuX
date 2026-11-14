package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AppThemeMode
import com.example.model.DeviceBrand
import com.example.model.HiddenCodesCatalog
import com.example.model.HiddenDeviceCode
import com.example.ui.theme.KdfBlack
import com.example.ui.theme.KdfBorderGold
import com.example.ui.theme.KdfGold
import com.example.ui.theme.KdfGoldLight
import com.example.ui.theme.KdfGreen
import com.example.ui.theme.KdfSilver
import com.example.ui.theme.KdfSilverDark
import com.example.ui.theme.KdfWifiBlue

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HiddenCodesModal(
    selectedBrand: DeviceBrand,
    onBrandChanged: (DeviceBrand) -> Unit,
    onSelectCodeForDialer: (String) -> Unit,
    appThemeMode: AppThemeMode = AppThemeMode.DARK,
    onDismiss: () -> Unit
) {
    val isDark = appThemeMode == AppThemeMode.DARK
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }

    val rawFilteredCodes = remember(selectedBrand) {
        HiddenCodesCatalog.getFilteredCodes(selectedBrand)
    }

    val displayCodes = remember(rawFilteredCodes, searchQuery) {
        if (searchQuery.isBlank()) rawFilteredCodes
        else rawFilteredCodes.filter {
            it.code.contains(searchQuery, ignoreCase = true) ||
                    it.title.contains(searchQuery, ignoreCase = true) ||
                    it.description.contains(searchQuery, ignoreCase = true)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (isDark) Color(0xFF09090D) else Color(0xFFF7F7FA))
                .padding(12.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {

                // --- Modal Header ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SettingsSuggest,
                            contentDescription = null,
                            tint = KdfGold,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "OPCIONES OCULTAS DEL DISPOSITIVO",
                                color = KdfGold,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            )
                            Text(
                                text = "Menú secreto de ingeniería por hardware",
                                color = KdfSilverDark,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("btn_close_hidden_codes")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = KdfSilver
                        )
                    }
                }

                HorizontalDivider(color = KdfBorderGold, modifier = Modifier.padding(bottom = 8.dp))

                // --- Notice Banner: Strict Brand Filtering Rule ---
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF16151B)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, KdfBorderGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = KdfGoldLight,
                            modifier = Modifier
                                .size(18.dp)
                                .padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Filtro de Seguridad por Modelo Activo",
                                color = KdfGoldLight,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Si su dispositivo es Motorola, combinaciones propietarias de Samsung como *#*#9090#*#* permanecen ocultas y bloqueadas. Solo se muestran combinaciones universales (ej: *#06* IMEI) y códigos específicos de Motorola.",
                                color = KdfSilver,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }

                // --- Device Brand Selector Chips ---
                Text(
                    text = "DISPOSITIVO SELECCIONADO (HARDWARE OEM):",
                    color = KdfGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val brands = listOf(
                        DeviceBrand.MOTOROLA,
                        DeviceBrand.SAMSUNG,
                        DeviceBrand.XIAOMI,
                        DeviceBrand.GOOGLE,
                        DeviceBrand.UNIVERSAL
                    )
                    brands.forEach { brand ->
                        val isSelected = selectedBrand == brand
                        FilterChip(
                            selected = isSelected,
                            onClick = { onBrandChanged(brand) },
                            label = {
                                Text(
                                    text = brand.displayName,
                                    fontSize = 11.sp,
                                    color = if (isSelected) KdfGoldLight else KdfSilver
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF2E240D),
                                selectedLabelColor = KdfGoldLight,
                                containerColor = Color(0xFF141418),
                                labelColor = KdfSilverDark
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) KdfGold else KdfSilverDark.copy(alpha = 0.3f),
                                borderWidth = 1.dp
                            ),
                            modifier = Modifier.testTag("chip_brand_${brand.name}")
                        )
                    }
                }

                // --- Search Bar ---
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar código (ej: *#06*, IMEI, CQA, Hardware)...", color = KdfSilverDark, fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = KdfGold, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar", tint = KdfSilver, modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KdfGold,
                        unfocusedBorderColor = KdfSilverDark.copy(alpha = 0.5f),
                        focusedTextColor = KdfSilver,
                        unfocusedTextColor = KdfSilver,
                        cursorColor = KdfGold
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                )

                // --- Codes Count Summary ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Códigos compatibles encontrados: ${displayCodes.size}",
                        color = KdfSilverDark,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "Modo: ${selectedBrand.displayName}",
                        color = KdfGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // --- List of Secret Codes ---
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(displayCodes, key = { it.code + it.targetBrand.name }) { item ->
                        HiddenCodeCard(
                            item = item,
                            isDark = isDark,
                            onExecute = { onSelectCodeForDialer(item.code) },
                            onCopy = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Código Secreto", item.code)
                                clipboard.setPrimaryClip(clip)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HiddenCodeCard(
    item: HiddenDeviceCode,
    isDark: Boolean = true,
    onExecute: () -> Unit,
    onCopy: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF131318) else Color(0xFFFFFFFF)),
        border = androidx.compose.foundation.BorderStroke(1.2.dp, if (isDark) KdfGold else Color(0xFFD4AF37)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Top Row: Code in Monospace & Brand Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.code,
                    color = KdfGoldLight,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )

                // Brand Pill
                val (badgeBg, badgeText, badgeLabel) = when (item.targetBrand) {
                    DeviceBrand.UNIVERSAL -> Triple(Color(0xFF10283F), KdfWifiBlue, "UNIVERSAL (TODOS)")
                    DeviceBrand.MOTOROLA -> Triple(Color(0xFF2D230A), KdfGoldLight, "EXCLUSIVO MOTOROLA")
                    DeviceBrand.SAMSUNG -> Triple(Color(0xFF2A1435), Color(0xFFCE93D8), "EXCLUSIVO SAMSUNG")
                    DeviceBrand.XIAOMI -> Triple(Color(0xFF2E1C0F), Color(0xFFFFAB91), "XIAOMI CIT")
                    DeviceBrand.GOOGLE -> Triple(Color(0xFF152A20), Color(0xFFA5D6A7), "GOOGLE PIXEL")
                    DeviceBrand.HUAWEI -> Triple(Color(0xFF2D1217), Color(0xFFEF9A9A), "HUAWEI EMUI")
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeBg)
                        .border(0.8.dp, badgeText.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badgeLabel,
                        color = badgeText,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Title
            Text(
                text = item.title,
                color = if (isDark) KdfSilver else Color(0xFF181822),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )

            // Description
            Text(
                text = item.description,
                color = if (isDark) KdfSilverDark else Color(0xFF656574),
                fontSize = 11.sp,
                lineHeight = 15.sp,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            // Category & Risk Level
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Categoría: ${item.category}",
                    color = if (isDark) KdfSilverDark else Color(0xFF656574),
                    fontSize = 10.sp
                )

                val riskColor = when (item.riskLevel) {
                    "SEGURO" -> KdfGreen
                    "AVANZADO" -> if (isDark) KdfGold else Color(0xFFB8860B)
                    else -> Color(0xFFFF5252)
                }

                Text(
                    text = "Nivel: ${item.riskLevel}",
                    color = riskColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            HorizontalDivider(
                color = (if (isDark) KdfBorderGold else Color(0xFFD4AF37)).copy(alpha = 0.3f),
                modifier = Modifier.padding(vertical = 8.dp)
            )

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onExecute,
                    colors = ButtonDefaults.buttonColors(containerColor = if (isDark) Color(0xFF2A2209) else Color(0xFFFFF3D0)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isDark) KdfGold else Color(0xFFD4AF37)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_dial_code_${item.code}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Dialpad,
                        contentDescription = null,
                        tint = if (isDark) KdfGoldLight else Color(0xFF8C6400),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Cargar en Teclado",
                        color = if (isDark) KdfGoldLight else Color(0xFF8C6400),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = onCopy,
                    colors = ButtonDefaults.buttonColors(containerColor = if (isDark) Color(0xFF1E1E26) else Color(0xFFF0F0F6)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isDark) KdfSilverDark.copy(alpha = 0.5f) else Color(0xFFD5D5E0)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("btn_copy_code_${item.code}")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = null,
                        tint = if (isDark) KdfSilver else Color(0xFF333340),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Copiar",
                        color = if (isDark) KdfSilver else Color(0xFF333340),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
