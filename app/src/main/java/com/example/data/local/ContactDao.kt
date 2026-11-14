package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {

    @Query("SELECT * FROM kdf_contacts ORDER BY isFavorite DESC, name ASC")
    fun getAllContacts(): Flow<List<ContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: ContactEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(contacts: List<ContactEntity>)

    @Update
    suspend fun updateContact(contact: ContactEntity)

    @Query("UPDATE kdf_contacts SET encryptedEngineeringNotes = :encryptedNotes, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateEngineeringNotes(id: String, encryptedNotes: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE kdf_contacts SET isFavorite = :isFav WHERE id = :id")
    suspend fun updateFavorite(id: String, isFav: Boolean)

    @Query("UPDATE kdf_contacts SET avatarUri = :avatarUri, ringtone = :ringtone, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateAvatarAndRingtone(id: String, avatarUri: String?, ringtone: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM kdf_contacts WHERE id = :id")
    suspend fun deleteContactById(id: String)

    @Query("SELECT * FROM kdf_contacts ORDER BY isFavorite DESC, name ASC")
    suspend fun getAllContactsSnapshot(): List<ContactEntity>

    @Query("SELECT COUNT(*) FROM kdf_contacts")
    suspend fun getCount(): Int
}
