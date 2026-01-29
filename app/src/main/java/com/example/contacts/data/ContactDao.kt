package com.example.contacts.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {

    @Query("SELECT * FROM contacts ORDER BY name ASC")
    fun getAllContacts(): Flow<List<Contact>>

    @Query("SELECT * FROM contacts WHERE id = :id")
    fun getContactById(id: Int): Flow<Contact?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: Contact)

    @Update
    suspend fun updateContact(contact: Contact)

    @Delete
    suspend fun deleteContact(contact: Contact)

    @Query("""
    SELECT * FROM contacts
    WHERE name LIKE '%' || :query || '%'
    OR phone LIKE '%' || :query || '%'
    ORDER BY name ASC
    """)
    fun searchContacts(query: String): Flow<List<Contact>>
}