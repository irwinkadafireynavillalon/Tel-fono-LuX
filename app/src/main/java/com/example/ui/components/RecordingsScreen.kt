package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppThemeMode
import com.example.model.RecordedCall
import com.example.model.RecordingAudioFormat
import com.example.ui.theme.KdfBlack
import com.example.ui.theme.KdfBorder
import com.example.ui.theme.KdfBorderGold
import com.example.ui.theme.KdfGold
import com.example.ui.theme.KdfGoldLight
import com.example.ui.theme.KdfRed
import com.example.ui.theme.KdfSilver
import com.example.ui.theme.KdfSilverDark
import com.example.ui.theme.KdfSurfaceElevated

@Composable
fun RecordingsScreen(
    recordings: List<RecordedCall>,
    searchQuery: String,
    currentFilter: String,
    currentPlayingId: String?,
    isAudioPlaying: Boolean,
    audioProgress: Float,
    storageLimitGb: Int,
    appThemeMode: AppThemeMode = AppThemeMode.DARK,
    onSearchChange: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onPlay: (String) -> Unit,
    onPause: () -> Unit,
    onRename: (String, String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    val isDark = appThemeMode == AppThemeMode.DARK
    var renamingRecording by remember { mutableStateOf<RecordedCall?>(null) }
    var renameInputText by remember { mutableStateOf("") }
    var deletingRecordingId by remember { mutableStateOf<String?>(null) }

    // Dialog for renaming recording
    if (renamingRecording != null) {
        AlertDialog(
            onDismissRequest = { renamingRecording = null },
            title = {
                Text(
                    text = "Renombrar Grabación",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
            },
            text = {
                Column {
                    Text(
                        text = "Ingrese un nuevo nombre identificativo para este archivo de audio:",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    OutlinedTextField(
                        value = renameInputText,
                        onValueChange = { renameInputText = it },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rename_input_field")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        renamingRecording?.id?.let { onRename(it, renameInputText) }
                        renamingRecording = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("confirm_rename_button")
                ) {
                    Text("Guardar", color = MaterialTheme.colorScheme.onPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { renamingRecording = null }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }

    // Dialog for deleting recording
    if (deletingRecordingId != null) {
        AlertDialog(
            onDismissRequest = { deletingRecordingId = null },
            title = {
                Text(
                    text = "Eliminar Grabación",
                    color = KdfRed,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "¿Está seguro de eliminar definitivamente esta grabación de la bóveda encriptada? Esta acción no se puede deshacer.",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        deletingRecordingId?.let { onDelete(it) }
                        deletingRecordingId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KdfRed),
                    modifier = Modifier.testTag("confirm_delete_button")
                ) {
                    Text("Eliminar", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingRecordingId = null }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }

    // Filter and search logic
    val filteredRecordings = remember(recordings, searchQuery, currentFilter) {
        var list = recordings

        if (searchQuery.isNotBlank()) {
            list = list.filter {
                it.displayTitle.contains(searchQuery, ignoreCase = true) ||
                        (it.contactName?.contains(searchQuery, ignoreCase = true) == true) ||
                        it.number.contains(searchQuery)
            }
        }

        when (currentFilter) {
            "FAVORITES" -> list.filter { it.isFavorite }
            "AAC" -> list.filter { it.audioFormat == RecordingAudioFormat.AAC_M4A }
            "OPUS" -> list.filter { it.audioFormat == RecordingAudioFormat.OPUS }
            "WAV" -> list.filter { it.audioFormat == RecordingAudioFormat.WAV_RAW }
            "DURATION" -> list.sortedByDescending { it.durationSeconds }
            "RECENT" -> list
            else -> list
        }
    }

    val totalBytes = recordings.sumOf { it.fileSizeBytes }
    val totalMb = totalBytes / (1024.0 * 1024.0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // --- Search bar ---
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Buscar en grabaciones KDF...", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp) },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Buscar", tint = MaterialTheme.colorScheme.primary)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Limpiar", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                .testTag("recordings_search_bar")
        )

        // --- Filter Chips Row ---
        val filterOptions = listOf(
            "ALL" to "Todas",
            "FAVORITES" to "★ Favoritas",
            "AAC" to "AAC (.m4a)",
            "OPUS" to "Opus (.opus)",
            "WAV" to "WAV (.wav)",
            "DURATION" to "Mayor duración"
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
        ) {
            items(filterOptions) { (key, label) ->
                val isSelected = currentFilter == key
                FilterChip(
                    selected = isSelected,
                    onClick = { onFilterChange(key) },
                    label = { Text(label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = MaterialTheme.colorScheme.outline,
                        selectedBorderColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("filter_chip_$key")
                )
            }
        }

        // --- Vault Status Banner ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "BÓVEDA KDF CIFRADA (AES-256 GCM)",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                    }

                    Text(
                        text = "%.1f MB / %d GB".format(totalMb, storageLimitGb),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                val progressFrac = (totalMb / (storageLimitGb * 1024.0)).toFloat().coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { progressFrac },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- Recordings List ---
        if (filteredRecordings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (searchQuery.isNotEmpty()) "No se encontraron grabaciones con '$searchQuery'"
                        else "No hay grabaciones en este filtro",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredRecordings, key = { it.id }) { rec ->
                    ManageableRecordingCard(
                        recording = rec,
                        isPlaying = currentPlayingId == rec.id && isAudioPlaying,
                        audioProgress = if (currentPlayingId == rec.id) audioProgress else 0f,
                        isDark = isDark,
                        onPlay = { onPlay(rec.id) },
                        onPause = onPause,
                        onRenameClick = {
                            renamingRecording = rec
                            renameInputText = rec.displayTitle
                        },
                        onToggleFavorite = { onToggleFavorite(rec.id) },
                        onDeleteClick = { deletingRecordingId = rec.id }
                    )
                }
            }
        }
    }
}

@Composable
fun ManageableRecordingCard(
    recording: RecordedCall,
    isPlaying: Boolean,
    audioProgress: Float,
    isDark: Boolean = true,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onRenameClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF131317) else Color(0xFFFFFFFF)),
        border = androidx.compose.foundation.BorderStroke(1.2.dp, if (isDark) KdfGold else Color(0xFFD4AF37)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("recording_${recording.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Title, Fav Star, Rename, Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recording.displayTitle,
                        color = if (isDark) KdfSilver else Color(0xFF181822),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${recording.timestamp} • ${recording.number}",
                        color = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF656574),
                        fontSize = 11.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Favorite toggle
                    IconButton(onClick = onToggleFavorite, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = if (recording.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Favorito",
                            tint = if (recording.isFavorite) KdfGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    // Rename button
                    IconButton(onClick = onRenameClick, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Renombrar",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Delete button
                    IconButton(onClick = onDeleteClick, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = KdfRed.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sound Waveform Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                val primaryColor = MaterialTheme.colorScheme.primary
                val mutedColor = MaterialTheme.colorScheme.outline
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val count = recording.waveformPoints.size
                    val barWidth = 6.dp.toPx()
                    val spacing = (size.width - (count * barWidth)) / (count - 1).coerceAtLeast(1)

                    recording.waveformPoints.forEachIndexed { i, amp ->
                        val barHeight = (size.height * amp).coerceAtLeast(4.dp.toPx())
                        val x = i * (barWidth + spacing)
                        val y = (size.height - barHeight) / 2
                        val isPassed = (i.toFloat() / count) <= audioProgress

                        drawRoundRect(
                            color = if (isPlaying && isPassed) primaryColor else mutedColor,
                            topLeft = Offset(x, y),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(2.dp.toPx())
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom Bar: Play/Pause, Duration, Size & Codec Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable {
                                if (isPlaying) onPause() else onPlay()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "%02d:%02d".format(recording.durationSeconds / 60, recording.durationSeconds % 60),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "%.1f MB".format(recording.fileSizeBytes / (1024.0 * 1024.0)),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(end = 6.dp)
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${recording.audioFormat.extension.uppercase()} 48kHz",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (isPlaying) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { audioProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surface
                )
            }
        }
    }
}
