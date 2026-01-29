package com.example.contacts.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn

class ContactRepository(private val contactDao: ContactDao) {

    // Ensure database queries run on the I/O dispatcher
    val allContacts: Flow<List<Contact>> = contactDao.getAllContacts().flowOn(Dispatchers.IO)

    fun getContactById(id: Int): Flow<Contact?> {
        return contactDao.getContactById(id).flowOn(Dispatchers.IO)
    }

    suspend fun insert(contact: Contact) {
        contactDao.insertContact(contact)
    }

    suspend fun update(contact: Contact) {
        contactDao.updateContact(contact)
    }

    suspend fun delete(contact: Contact) {
        contactDao.deleteContact(contact)
    }

    fun searchContacts(query: String): Flow<List<Contact>> {
        return contactDao.searchContacts(query).flowOn(Dispatchers.IO)
    }
}
