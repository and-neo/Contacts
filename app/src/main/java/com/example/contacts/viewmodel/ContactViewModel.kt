package com.example.contacts.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asFlow
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.contacts.data.Contact
import com.example.contacts.data.ContactDatabase
import com.example.contacts.data.ContactRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class ContactViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ContactRepository

    private val searchQuery = MutableLiveData<String?>("")

    private val _contacts = MutableLiveData<List<Contact>>()
    val contacts: LiveData<List<Contact>> = _contacts

    init {
        val contactDao = ContactDatabase.getDatabase(application).contactDao()
        repository = ContactRepository(contactDao)

        viewModelScope.launch {
            searchQuery.asFlow().flatMapLatest { query ->
                if (query.isNullOrEmpty()) {
                    repository.allContacts
                } else {
                    repository.searchContacts(query)
                }
            }.collect { contactList ->
                _contacts.value = contactList
            }
        }
    }

    fun setSearchQuery(query: String?) {
        searchQuery.value = query
    }

    fun getContactById(id: Int): LiveData<Contact?> {
        return repository.getContactById(id).asLiveData()
    }

    fun insert(contact: Contact) = viewModelScope.launch {
        repository.insert(contact)
    }

    fun update(contact: Contact) = viewModelScope.launch {
        repository.update(contact)
    }

    fun delete(contact: Contact): Job = viewModelScope.launch {
        repository.delete(contact)
    }
}
