package com.example.data.repository

import com.example.data.local.ContactDao
import com.example.data.local.ContactEntity
import com.example.data.security.KdfAesCrypto
import com.example.model.Contact
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ContactRepository(private val contactDao: ContactDao) {

    val allContacts: Flow<List<Contact>> = contactDao.getAllContacts().map { entities ->
        entities.map { entity ->
            val decryptedNotes = KdfAesCrypto.decrypt(entity.encryptedEngineeringNotes)
            Contact(
                id = entity.id,
                name = entity.name,
                number = entity.number,
                company = entity.company,
                isFavorite = entity.isFavorite,
                vipCategory = entity.vipCategory,
                engineeringNotes = decryptedNotes,
                clearanceLevel = entity.clearanceLevel,
                isNotesEncrypted = true,
                avatarUri = entity.avatarUri,
                ringtone = entity.ringtone
            )
        }
    }

    suspend fun insertContact(contact: Contact) {
        val encryptedNotes = KdfAesCrypto.encrypt(contact.engineeringNotes)
        val entity = ContactEntity(
            id = contact.id,
            name = contact.name,
            number = contact.number,
            company = contact.company,
            isFavorite = contact.isFavorite,
            vipCategory = contact.vipCategory,
            encryptedEngineeringNotes = encryptedNotes,
            clearanceLevel = contact.clearanceLevel,
            avatarUri = contact.avatarUri,
            ringtone = contact.ringtone
        )
        contactDao.insertContact(entity)
    }

    suspend fun updateContactAvatarAndRingtone(id: String, avatarUri: String?, ringtone: String) {
        contactDao.updateAvatarAndRingtone(id, avatarUri, ringtone)
    }

    suspend fun updateEngineeringNotes(id: String, plainNotes: String) {
        val encrypted = KdfAesCrypto.encrypt(plainNotes)
        contactDao.updateEngineeringNotes(id, encrypted)
    }

    suspend fun toggleFavorite(id: String, isFavorite: Boolean) {
        contactDao.updateFavorite(id, isFavorite)
    }

    suspend fun deleteContact(id: String) {
        contactDao.deleteContactById(id)
    }

    /**
     * Descifra todos los contactos con el cifrado anterior, borra la clave anterior de memoria
     * y recifra toda la base de datos Room con el nuevo cifrado.
     */
    suspend fun rotateCipherAndReEncryptAll(
        newPassphrase: String,
        newAlgorithm: com.example.model.KdfCipherAlgorithm
    ): String {
        val currentEntities = contactDao.getAllContactsSnapshot()
        // 1. Descifrar notas actuales con la clave previa antes de borrarla
        val plainNotesById = currentEntities.associate { entity ->
            entity.id to KdfAesCrypto.decrypt(entity.encryptedEngineeringNotes)
        }
        // 2. Borrar clave previa (Zero-Wipe) y activar nuevo cifrado
        val newFingerprint = KdfAesCrypto.replaceCipherAndWipePrevious(newPassphrase, newAlgorithm)
        // 3. Recifrar todos los registros en Room con el nuevo cifrado
        val reEncryptedEntities = currentEntities.map { entity ->
            val plain = plainNotesById[entity.id] ?: ""
            entity.copy(
                encryptedEngineeringNotes = KdfAesCrypto.encrypt(plain),
                updatedAt = System.currentTimeMillis()
            )
        }
        contactDao.insertAll(reEncryptedEntities)
        return newFingerprint
    }

    suspend fun prepopulateIfEmpty() {
        if (contactDao.getCount() == 0) {
            val initial = listOf(
                Contact(
                    id = "1",
                    name = "Lord Alejandro de Silva",
                    number = "+34 689 123 456",
                    company = "KDF Holdings",
                    isFavorite = true,
                    vipCategory = "Consejo KDF",
                    engineeringNotes = "Línea dedicada satelital. Protocolo de cifrado ZRTP forzado a 48kHz. Conmutador de redundancia VoWiFi activo en Suiza.",
                    clearanceLevel = "ALPHA & OMEGA - NIVEL 5 (MÁXIMO)"
                ),
                Contact(
                    id = "2",
                    name = "Dra. Elena Montes",
                    number = "+34 612 987 654",
                    company = "Centro Médico KDF",
                    isFavorite = true,
                    vipCategory = "Salud VIP",
                    engineeringNotes = "Prioridad de ruteo de emergencia clase A. Tolerancia máxima de jitter 1.5ms para telemetría biométrica de audio.",
                    clearanceLevel = "NIVEL 4 - TELEMEDICINA KDF"
                ),
                Contact(
                    id = "3",
                    name = "Carlos Mendoza",
                    number = "+34 654 321 098",
                    company = "Seguridad Alpha & Omega",
                    isFavorite = true,
                    vipCategory = "Seguridad",
                    engineeringNotes = "Canal encriptado SRTP AES-256. Clave pública regenerada cada 24 horas. Dispositivo de respaldo en radio táctica.",
                    clearanceLevel = "NIVEL 5 - SEGURIDAD KDF"
                ),
                Contact(
                    id = "4",
                    name = "Banco Central Privado",
                    number = "+34 910 888 777",
                    company = "Banca Patrimonial",
                    isFavorite = false,
                    vipCategory = "Finanzas",
                    engineeringNotes = "Certificados mTLS instalados en gateway bancario. Grabación obligatoria con aviso legal de 1400Hz activo.",
                    clearanceLevel = "NIVEL 3 - CUMPLIMIENTO BANCARIO"
                ),
                Contact(
                    id = "5",
                    name = "María Fernanda K.",
                    number = "+34 677 554 332",
                    company = "Operaciones Internacionales",
                    isFavorite = false,
                    vipCategory = "Directiva",
                    engineeringNotes = "Preferencia VoWiFi en itinerancia internacional. Desactivar compresión de voz con pérdida.",
                    clearanceLevel = "NIVEL 4 - GESTIÓN KDF"
                ),
                Contact(
                    id = "6",
                    name = "Servicio Técnico KDF",
                    number = "+34 900 100 200",
                    company = "Soporte VoWiFi & Telecom",
                    isFavorite = false,
                    vipCategory = "Telecom",
                    engineeringNotes = "Punto de prueba de bucle de retorno de audio (Audio Loopback). Monitoreo de MOS en tiempo real habilitado.",
                    clearanceLevel = "NIVEL 2 - SOPORTE TÉCNICO"
                )
            )

            val entities = initial.mapIndexed { index, contact ->
                val presetAvatar = when (index) {
                    0 -> "preset:gold_emblem"
                    1 -> "preset:doctor"
                    2 -> "preset:shield"
                    3 -> "preset:executive"
                    4 -> "preset:silver_titan"
                    else -> "preset:engineer"
                }
                val presetRingtone = when (index) {
                    0 -> "Oro Imperial KDF"
                    1 -> "Campana Suave"
                    2 -> "Alerta Encriptada KDF"
                    3 -> "Sinfonía Clásica"
                    4 -> "Plata Diamantina"
                    else -> "Satélite Cuántico"
                }
                ContactEntity(
                    id = contact.id,
                    name = contact.name,
                    number = contact.number,
                    company = contact.company,
                    isFavorite = contact.isFavorite,
                    vipCategory = contact.vipCategory,
                    encryptedEngineeringNotes = KdfAesCrypto.encrypt(contact.engineeringNotes),
                    clearanceLevel = contact.clearanceLevel,
                    avatarUri = presetAvatar,
                    ringtone = presetRingtone
                )
            }
            contactDao.insertAll(entities)
        }
    }
}
