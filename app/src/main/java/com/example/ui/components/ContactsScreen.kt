package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallReceived
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.AppThemeMode
import com.example.model.Contact
import com.example.model.KDF_PRESET_AVATARS
import com.example.model.KDF_RINGTONE_OPTIONS
import com.example.ui.theme.KdfGold
import com.example.ui.theme.KdfGoldLight
import com.example.ui.theme.KdfGreen
import com.example.ui.theme.KdfSilver
import com.example.ui.theme.KdfSilverDark
import com.example.ui.theme.kdfAccentGold
import com.example.ui.theme.kdfAccentSilver
import com.example.ui.theme.kdfCardBackground
import com.example.ui.theme.kdfCardBorder
import com.example.ui.theme.kdfInputBackground
import com.example.ui.theme.kdfSubtitleColor
import com.example.ui.theme.kdfTextColor

@Composable
fun ContactsScreen(
    contacts: List<Contact>,
    appThemeMode: AppThemeMode,
    onContactCall: (String, String) -> Unit,
    onSimulateIncomingCall: (Contact) -> Unit = {},
    onSaveEngineeringNotes: (String, String) -> Unit = { _, _ -> },
    onToggleFavorite: (String, Boolean) -> Unit = { _, _ -> },
    onUpdateAvatarAndRingtone: (String, String?, String) -> Unit = { _, _, _ -> },
    onPreviewRingtone: (String) -> Unit = {},
    onAddNewContact: (String, String, String, String, String, String, String?, String) -> Unit = { _, _, _, _, _, _, _, _ -> }
) {
    val isDark = appThemeMode == AppThemeMode.DARK
    var searchQuery by remember { mutableStateOf("") }
    var selectedContactForNotes by remember { mutableStateOf<Contact?>(null) }
    var selectedContactForEditMedia by remember { mutableStateOf<Contact?>(null) }
    var showCreateContactDialog by remember { mutableStateOf(false) }

    // Dialog: Editar Foto de Contacto y Tono de Llamada
    if (selectedContactForEditMedia != null) {
        val contact = selectedContactForEditMedia!!
        ContactMediaEditDialog(
            contact = contact,
            isDark = isDark,
            onDismiss = { selectedContactForEditMedia = null },
            onSave = { avatarUri, ringtone ->
                onUpdateAvatarAndRingtone(contact.id, avatarUri, ringtone)
                selectedContactForEditMedia = null
            },
            onPreviewRingtone = onPreviewRingtone
        )
    }

    // Dialog: Crear Nuevo Contacto con Foto y Tono
    if (showCreateContactDialog) {
        CreateContactDialog(
            isDark = isDark,
            onDismiss = { showCreateContactDialog = false },
            onSave = { name, number, company, vip, notes, clearance, avatar, ringtone ->
                onAddNewContact(name, number, company, vip, notes, clearance, avatar, ringtone)
                showCreateContactDialog = false
            },
            onPreviewRingtone = onPreviewRingtone
        )
    }

    // Dialog: Notas de Ingeniería Cifradas AES-256
    if (selectedContactForNotes != null) {
        val contact = selectedContactForNotes!!
        var notesInputText by remember(contact) { mutableStateOf(contact.engineeringNotes) }
        AlertDialog(
            onDismissRequest = { selectedContactForNotes = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = kdfAccentGold(isDark),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Notas de Ingeniería (AES-256)",
                        color = kdfTextColor(isDark),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )
                }
            },
            text = {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, kdfCardBorder(isDark), RoundedCornerShape(8.dp))
                            .background(if (isDark) Color(0xFF1B1710) else Color(0xFFF9F5EB))
                            .padding(8.dp)
                    ) {
                        Column {
                            Text(
                                text = "Nivel: ${contact.clearanceLevel}",
                                color = kdfTextColor(isDark),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Cifrado: AES-256-GCM en Base de Datos Room",
                                color = kdfAccentGold(isDark),
                                fontSize = 10.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Notas confidenciales para ${contact.name}:",
                        color = kdfSubtitleColor(isDark),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    OutlinedTextField(
                        value = notesInputText,
                        onValueChange = { notesInputText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .testTag("engineering_notes_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = kdfAccentGold(isDark),
                            unfocusedBorderColor = kdfCardBorder(isDark),
                            focusedTextColor = kdfTextColor(isDark),
                            unfocusedTextColor = kdfTextColor(isDark),
                            focusedContainerColor = kdfInputBackground(isDark),
                            unfocusedContainerColor = kdfInputBackground(isDark)
                        ),
                        placeholder = { Text("Escriba notas privadas de telecomunicación...", color = kdfSubtitleColor(isDark), fontSize = 12.sp) }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveEngineeringNotes(contact.id, notesInputText)
                        selectedContactForNotes = null
                    },
                    border = androidx.compose.foundation.BorderStroke(1.dp, kdfAccentGold(isDark)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) Color(0xFF2B220C) else Color(0xFF9E7008),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("save_notes_button")
                ) {
                    Text("Guardar Cifrado", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedContactForNotes = null }) {
                    Text("Cerrar", color = kdfSubtitleColor(isDark))
                }
            },
            containerColor = kdfCardBackground(isDark)
        )
    }

    val filteredContacts = remember(searchQuery, contacts) {
        if (searchQuery.isBlank()) contacts
        else {
            contacts.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                        it.number.contains(searchQuery) ||
                        it.company.contains(searchQuery, ignoreCase = true) ||
                        it.engineeringNotes.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    val favorites = remember(contacts) { contacts.filter { it.isFavorite } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // --- Top Row: Search Bar & Add Button ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar contacto, tono o nota...", color = kdfSubtitleColor(isDark), fontSize = 13.sp) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Buscar", tint = kdfAccentGold(isDark))
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = kdfInputBackground(isDark),
                    unfocusedContainerColor = kdfInputBackground(isDark),
                    focusedBorderColor = kdfAccentGold(isDark),
                    unfocusedBorderColor = kdfCardBorder(isDark),
                    focusedTextColor = kdfTextColor(isDark),
                    unfocusedTextColor = kdfTextColor(isDark)
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("contacts_search_input")
            )

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = { showCreateContactDialog = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) Color(0xFF261E0A) else Color(0xFF9E7008),
                    contentColor = Color.White
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, kdfAccentGold(isDark)),
                modifier = Modifier.testTag("add_contact_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Añadir Contacto", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Nuevo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // --- Círculo VIP KDF (Favorites) ---
        if (searchQuery.isBlank() && favorites.isNotEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = kdfAccentGold(isDark),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "CÍRCULO VIP KDF (CIFRADO PRIORITARIO)",
                    color = kdfAccentGold(isDark),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(favorites, key = { it.id }) { vip ->
                    VipContactPill(
                        contact = vip,
                        isDark = isDark,
                        onClick = { onContactCall(vip.number, vip.name) }
                    )
                }
            }

            HorizontalDivider(
                color = kdfCardBorder(isDark).copy(alpha = 0.5f),
                modifier = Modifier.padding(vertical = 6.dp)
            )
        }

        // --- Contact List Header ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DIRECTORIO TELEFÓNICO (${filteredContacts.size})",
                color = kdfSubtitleColor(isDark),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Text(
                text = "Base de datos Room Cifrada",
                color = kdfAccentGold(isDark),
                fontSize = 10.sp
            )
        }

        // --- Contact Cards ---
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredContacts, key = { it.id }) { contact ->
                ContactCardItem(
                    contact = contact,
                    isDark = isDark,
                    onCallClick = { onContactCall(contact.number, contact.name) },
                    onSimulateIncomingCall = { onSimulateIncomingCall(contact) },
                    onEditMediaClick = { selectedContactForEditMedia = contact },
                    onNotesClick = { selectedContactForNotes = contact },
                    onToggleFavorite = { onToggleFavorite(contact.id, contact.isFavorite) },
                    onPreviewRingtone = { onPreviewRingtone(contact.ringtone) }
                )
            }
        }
    }
}

@Composable
fun VipContactPill(
    contact: Contact,
    isDark: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isDark) Color(0xFF1E1B15) else Color(0xFFFBF8F0))
            .border(1.dp, kdfAccentGold(isDark), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ContactAvatarView(
                avatarUri = contact.avatarUri,
                name = contact.name,
                size = 24,
                isDark = isDark
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = contact.name.split(" ").firstOrNull() ?: contact.name,
                    color = kdfTextColor(isDark),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "VIP • ${com.example.sound.KdfSoundManager.formatRingtoneDisplayName(contact.ringtone)}",
                    color = kdfAccentGold(isDark),
                    fontSize = 9.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun ContactCardItem(
    contact: Contact,
    isDark: Boolean,
    onCallClick: () -> Unit,
    onSimulateIncomingCall: () -> Unit,
    onEditMediaClick: () -> Unit,
    onNotesClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPreviewRingtone: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = kdfCardBackground(isDark)
        ),
        border = androidx.compose.foundation.BorderStroke(1.2.dp, kdfCardBorder(isDark)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("contact_card_${contact.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header Row: Avatar, Name, Favorite Star
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ContactAvatarView(
                    avatarUri = contact.avatarUri,
                    name = contact.name,
                    size = 50,
                    isDark = isDark
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = contact.name,
                            color = kdfTextColor(isDark),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (contact.isFavorite) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "VIP",
                                tint = kdfAccentGold(isDark),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Text(
                        text = contact.number,
                        color = kdfSubtitleColor(isDark),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )

                    if (contact.company.isNotBlank()) {
                        Text(
                            text = "${contact.company} • ${contact.vipCategory}",
                            color = kdfAccentGold(isDark),
                            fontSize = 11.sp
                        )
                    }
                }

                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (contact.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "Favorito",
                        tint = if (contact.isFavorite) kdfAccentGold(isDark) else kdfSubtitleColor(isDark)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Ringtone Badge Row with Play Preview
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isDark) Color(0xFF1A1820) else Color(0xFFF3F3F7))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = "Tono",
                        tint = kdfAccentGold(isDark),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tono asignado: ${com.example.sound.KdfSoundManager.formatRingtoneDisplayName(contact.ringtone)}",
                        color = kdfTextColor(isDark),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPreviewRingtone,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Probar Tono",
                            tint = kdfAccentGold(isDark),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons Row: Call, Simulate Incoming, Edit Media, Notes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Call Button
                Button(
                    onClick = onCallClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KdfGreen,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Call, contentDescription = "Llamar", modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Llamar", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Simulate Incoming Call Button (Tests contact photo + ringtone!)
                OutlinedButton(
                    onClick = onSimulateIncomingCall,
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, kdfAccentGold(isDark)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = kdfAccentGold(isDark)
                    ),
                    modifier = Modifier.weight(1.1f)
                ) {
                    Icon(Icons.Default.CallReceived, contentDescription = "Probar Entrante", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Entrante", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Edit Media Button (Avatar + Ringtone)
                OutlinedButton(
                    onClick = onEditMediaClick,
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, kdfCardBorder(isDark)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = kdfTextColor(isDark)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Image, contentDescription = "Foto & Tono", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tono/Foto", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                // Notes Button
                OutlinedButton(
                    onClick = onNotesClick,
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, kdfCardBorder(isDark)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = kdfTextColor(isDark)
                    ),
                    modifier = Modifier.weight(0.9f)
                ) {
                    Icon(Icons.Default.Lock, contentDescription = "Notas AES-256", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Notas", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ContactAvatarView(
    avatarUri: String?,
    name: String,
    size: Int,
    isDark: Boolean
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .border(1.5.dp, kdfAccentGold(isDark), CircleShape)
            .background(if (isDark) Color(0xFF1C1A14) else Color(0xFFFAF6EC)),
        contentAlignment = Alignment.Center
    ) {
        if (!avatarUri.isNullOrBlank()) {
            if (avatarUri.startsWith("preset:")) {
                when (avatarUri) {
                    "preset:doctor" -> Icon(Icons.Default.MedicalServices, contentDescription = null, tint = kdfAccentGold(isDark), modifier = Modifier.size((size * 0.55).dp))
                    "preset:engineer" -> Icon(Icons.Default.Engineering, contentDescription = null, tint = kdfAccentGold(isDark), modifier = Modifier.size((size * 0.55).dp))
                    "preset:shield" -> Icon(Icons.Default.Security, contentDescription = null, tint = kdfAccentGold(isDark), modifier = Modifier.size((size * 0.55).dp))
                    "preset:executive" -> Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = kdfAccentGold(isDark), modifier = Modifier.size((size * 0.55).dp))
                    "preset:silver_titan" -> Icon(Icons.Default.Person, contentDescription = null, tint = kdfAccentSilver(isDark), modifier = Modifier.size((size * 0.55).dp))
                    else -> Icon(Icons.Default.Star, contentDescription = null, tint = kdfAccentGold(isDark), modifier = Modifier.size((size * 0.55).dp))
                }
            } else {
                // Uri / File path selected via Photo Picker
                AsyncImage(
                    model = avatarUri,
                    contentDescription = "Foto de $name",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            // Monogram initial
            val initial = name.firstOrNull()?.toString()?.uppercase() ?: "K"
            Text(
                text = initial,
                color = kdfAccentGold(isDark),
                fontSize = (size * 0.42).sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
        }
    }
}

@Composable
fun ContactMediaEditDialog(
    contact: Contact,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onSave: (String?, String) -> Unit,
    onPreviewRingtone: (String) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var currentAvatarUri by remember { mutableStateOf(contact.avatarUri) }
    var currentRingtone by remember { mutableStateOf(contact.ringtone) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            currentAvatarUri = uri.toString()
        }
    }

    val customAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val title = com.example.sound.KdfSoundManager.resolveAudioTitle(context, uri)
            val encoded = com.example.sound.KdfSoundManager.encodeCustomRingtone(title, uri)
            currentRingtone = encoded
            onPreviewRingtone(encoded)
        }
    }

    val systemRingtoneLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri: Uri? = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            result.data?.getParcelableExtra(android.media.RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            result.data?.getParcelableExtra(android.media.RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
        }
        if (uri != null) {
            val title = com.example.sound.KdfSoundManager.resolveAudioTitle(context, uri)
            val encoded = com.example.sound.KdfSoundManager.encodeCustomRingtone(title, uri)
            currentRingtone = encoded
            onPreviewRingtone(encoded)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Image, contentDescription = null, tint = kdfAccentGold(isDark))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Personalizar Foto & Tono",
                    color = kdfTextColor(isDark),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())
            ) {
                Text(
                    text = "Contacto: ${contact.name}",
                    color = kdfSubtitleColor(isDark),
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Current Avatar Preview + Pick photo button
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ContactAvatarView(
                        avatarUri = currentAvatarUri,
                        name = contact.name,
                        size = 64,
                        isDark = isDark
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Button(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, kdfAccentGold(isDark)),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDark) Color(0xFF28200C) else Color(0xFFFAF6EC),
                                contentColor = kdfAccentGold(isDark)
                            )
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Elegir de Galería", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        if (currentAvatarUri != null) {
                            TextButton(onClick = { currentAvatarUri = null }) {
                                Text("Restablecer Inicial", color = kdfSubtitleColor(isDark), fontSize = 10.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "O elija un avatar predeterminado:",
                    color = kdfSubtitleColor(isDark),
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(KDF_PRESET_AVATARS) { (presetKey, label) ->
                        val isSelected = currentAvatarUri == presetKey
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    if (isSelected) 2.dp else 1.dp,
                                    if (isSelected) kdfAccentGold(isDark) else kdfCardBorder(isDark),
                                    RoundedCornerShape(12.dp)
                                )
                                .background(if (isSelected) (if (isDark) Color(0xFF2E240D) else Color(0xFFFFF3D0)) else kdfCardBackground(isDark))
                                .clickable { currentAvatarUri = presetKey }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ContactAvatarView(avatarUri = presetKey, name = label, size = 22, isDark = isDark)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    color = if (isSelected) kdfAccentGold(isDark) else kdfTextColor(isDark),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = kdfCardBorder(isDark).copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(12.dp))

                // Custom User Ringtone Section
                Text(
                    text = "Usar Mi Propio Tono Personalizado:",
                    color = kdfAccentGold(isDark),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = { customAudioLauncher.launch(arrayOf("audio/*")) },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = kdfAccentGold(isDark),
                            contentColor = if (isDark) Color.Black else Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_contact_pick_custom_audio")
                    ) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Archivo Audio (MP3)", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            val intent = android.content.Intent(android.media.RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_TYPE, android.media.RingtoneManager.TYPE_RINGTONE)
                                putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_TITLE, "Seleccionar Tono del Dispositivo")
                                putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                                putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                            }
                            runCatching { systemRingtoneLauncher.launch(intent) }
                        },
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, kdfAccentGold(isDark)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_contact_pick_system_ringtone")
                    ) {
                        Text("Tono del Teléfono", color = kdfAccentGold(isDark), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (currentRingtone.startsWith("custom|") || currentRingtone.startsWith("content://")) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.5.dp, KdfGreen, RoundedCornerShape(8.dp))
                            .background(if (isDark) Color(0xFF0A2115) else Color(0xFFE8F8EE))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Activo: ${com.example.sound.KdfSoundManager.formatRingtoneDisplayName(currentRingtone)}",
                            color = KdfGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onPreviewRingtone(currentRingtone) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Reproducir mi tono", tint = KdfGreen, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Ringtone selection
                Text(
                    text = "O seleccione un Tono Imperial KDF:",
                    color = kdfTextColor(isDark),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    KDF_RINGTONE_OPTIONS.forEach { toneName ->
                        val isSelected = currentRingtone == toneName
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    if (isSelected) 1.5.dp else 1.dp,
                                    if (isSelected) kdfAccentGold(isDark) else kdfCardBorder(isDark).copy(alpha = 0.5f),
                                    RoundedCornerShape(8.dp)
                                )
                                .background(if (isSelected) (if (isDark) Color(0xFF261E0A) else Color(0xFFFAF4E6)) else kdfInputBackground(isDark))
                                .clickable { currentRingtone = toneName }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.MusicNote,
                                    contentDescription = null,
                                    tint = if (isSelected) kdfAccentGold(isDark) else kdfSubtitleColor(isDark),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = toneName,
                                    color = if (isSelected) kdfAccentGold(isDark) else kdfTextColor(isDark),
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }

                            IconButton(
                                onClick = { onPreviewRingtone(toneName) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Probar",
                                    tint = kdfAccentGold(isDark),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(currentAvatarUri, currentRingtone) },
                border = androidx.compose.foundation.BorderStroke(1.dp, kdfAccentGold(isDark)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) Color(0xFF2B220C) else Color(0xFF9E7008),
                    contentColor = Color.White
                )
            ) {
                Text("Guardar Cambios", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = kdfSubtitleColor(isDark))
            }
        },
        containerColor = kdfCardBackground(isDark)
    )
}

@Composable
fun CreateContactDialog(
    isDark: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String?, String) -> Unit,
    onPreviewRingtone: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var vipCategory by remember { mutableStateOf("Estándar") }
    var notes by remember { mutableStateOf("") }
    var avatarUri by remember { mutableStateOf<String?>("preset:gold_emblem") }
    var ringtone by remember { mutableStateOf("Oro Imperial KDF") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            avatarUri = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Add, contentDescription = null, tint = kdfAccentGold(isDark))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Nuevo Contacto KDF",
                    color = kdfTextColor(isDark),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ContactAvatarView(avatarUri = avatarUri, name = name.ifBlank { "N" }, size = 52, isDark = isDark)
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDark) Color(0xFF28200C) else Color(0xFFFAF6EC),
                            contentColor = kdfAccentGold(isDark)
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, kdfAccentGold(isDark))
                    ) {
                        Text("Elegir Foto", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre Completo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = kdfTextColor(isDark),
                        unfocusedTextColor = kdfTextColor(isDark)
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = number,
                    onValueChange = { number = it },
                    label = { Text("Número Telefónico") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = kdfTextColor(isDark),
                        unfocusedTextColor = kdfTextColor(isDark)
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = company,
                    onValueChange = { company = it },
                    label = { Text("Organización / Empresa") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = kdfTextColor(isDark),
                        unfocusedTextColor = kdfTextColor(isDark)
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                val createContext = androidx.compose.ui.platform.LocalContext.current
                val createCustomAudioLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.OpenDocument()
                ) { uri: Uri? ->
                    if (uri != null) {
                        runCatching {
                            createContext.contentResolver.takePersistableUriPermission(
                                uri,
                                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        }
                        val title = com.example.sound.KdfSoundManager.resolveAudioTitle(createContext, uri)
                        val encoded = com.example.sound.KdfSoundManager.encodeCustomRingtone(title, uri)
                        ringtone = encoded
                        onPreviewRingtone(encoded)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Tono: ${com.example.sound.KdfSoundManager.formatRingtoneDisplayName(ringtone)}",
                        color = kdfSubtitleColor(isDark),
                        fontSize = 11.sp,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { createCustomAudioLauncher.launch(arrayOf("audio/*")) }) {
                        Text("+ Usar Mi Audio (MP3)", color = kdfAccentGold(isDark), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                LazyRow(
                    modifier = Modifier.padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(KDF_RINGTONE_OPTIONS) { tone ->
                        val isSel = ringtone == tone
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, if (isSel) kdfAccentGold(isDark) else kdfCardBorder(isDark), RoundedCornerShape(8.dp))
                                .background(if (isSel) (if (isDark) Color(0xFF28200C) else Color(0xFFFFF3D0)) else kdfInputBackground(isDark))
                                .clickable {
                                    ringtone = tone
                                    onPreviewRingtone(tone)
                                }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Text(tone, fontSize = 10.sp, color = if (isSel) kdfAccentGold(isDark) else kdfTextColor(isDark), fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name, number, company, vipCategory, notes, "ALPHA & OMEGA - NIVEL 5", avatarUri, ringtone)
                    }
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) Color(0xFF2B220C) else Color(0xFF9E7008),
                    contentColor = Color.White
                )
            ) {
                Text("Crear Contacto", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = kdfSubtitleColor(isDark))
            }
        },
        containerColor = kdfCardBackground(isDark)
    )
}
