package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kdf_contacts")
data class ContactEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val number: String,
    val company: String,
    val isFavorite: Boolean,
    val vipCategory: String,
    val encryptedEngineeringNotes: String, // Cifrado AES-256-GCM
    val clearanceLevel: String,
    val avatarUri: String? = null,
    val ringtone: String = "Oro Imperial KDF",
    val updatedAt: Long = System.currentTimeMillis()
)
