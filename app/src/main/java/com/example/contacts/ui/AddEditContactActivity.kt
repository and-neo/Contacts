package com.example.contacts.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.contacts.data.Contact
import com.example.contacts.databinding.ActivityAddEditContactBinding
import com.example.contacts.viewmodel.ContactViewModel
import com.example.contacts.viewmodel.ContactViewModelFactory
import kotlinx.coroutines.launch

class AddEditContactActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditContactBinding
    private lateinit var contactViewModel: ContactViewModel

    private var contact: Contact? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddEditContactBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val viewModelFactory = ContactViewModelFactory(application)
        contactViewModel = ViewModelProvider(this, viewModelFactory)[ContactViewModel::class.java]

        val contactId = intent.getIntExtra("CONTACT_ID", -1).takeIf { it != -1 }

        if (contactId != null) {
            title = "Edit Contact"
            binding.btnDelete.visibility = View.VISIBLE
            loadContact(contactId)
        } else {
            title = "Add Contact"
            binding.btnDelete.visibility = View.GONE
        }

        binding.btnSave.setOnClickListener {
            saveContact()
        }

        binding.btnDelete.setOnClickListener {
            showDeleteConfirmationDialog()
        }
    }

    private fun loadContact(id: Int) {
        contactViewModel.getContactById(id).observe(this) { contact ->
            if (contact == null) {
                // Contact was deleted → close safely
                finish()
                return@observe
            }

            this.contact = contact
            binding.etName.setText(contact.name)
            binding.etSurname.setText(contact.surname)
            binding.etEmail.setText(contact.email)
            binding.etPhone.setText(contact.phone)
        }
    }

    private fun saveContact() {
        val name = binding.etName.text.toString().trim()
        val surname = binding.etSurname.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()

        if (name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Name and phone are required", Toast.LENGTH_SHORT).show()
            return
        }

        val contactToSave = contact?.copy(
            name = name,
            surname = surname,
            email = email,
            phone = phone
        ) ?: Contact(
            name = name,
            surname = surname,
            email = email,
            phone = phone
        )

        if (contact == null) {
            contactViewModel.insert(contactToSave)
        } else {
            contactViewModel.update(contactToSave)
        }

        finish()
    }

    private fun showDeleteConfirmationDialog() {
        contact?.let { contactToDelete ->
            AlertDialog.Builder(this)
                .setTitle("Delete Contact")
                .setMessage("Are you sure you want to delete this contact?")
                .setPositiveButton("Yes") { _, _ ->
                    lifecycleScope.launch {
                        contactViewModel.delete(contactToDelete).join()
                        finish()
                    }
                }
                .setNegativeButton("No", null)
                .show()
        }
    }
}
