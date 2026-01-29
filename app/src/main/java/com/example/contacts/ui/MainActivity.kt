package com.example.contacts.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.SimpleItemAnimator
import com.example.contacts.databinding.ActivityMainBinding
import com.example.contacts.viewmodel.ContactViewModel
import com.example.contacts.viewmodel.ContactViewModelFactory

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var contactViewModel: ContactViewModel
    private lateinit var adapter: ContactAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val viewModelFactory = ContactViewModelFactory(application)
        contactViewModel = ViewModelProvider(this, viewModelFactory)[ContactViewModel::class.java]

        adapter = ContactAdapter { contact ->
            val intent = Intent(this, AddEditContactActivity::class.java)
            intent.putExtra("CONTACT_ID", contact.id)
            startActivity(intent)
        }

        binding.recyclerViewContacts.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewContacts.adapter = adapter
        (binding.recyclerViewContacts.itemAnimator as? SimpleItemAnimator)?.supportsChangeAnimations = false

        contactViewModel.contacts.observe(this) { contacts ->
            contacts?.let { adapter.submitList(it) }
        }

        binding.searchViewContacts.setOnQueryTextListener(object :
            androidx.appcompat.widget.SearchView.OnQueryTextListener {

            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                contactViewModel.setSearchQuery(newText)
                return true
            }
        })

        binding.fabAddContact.setOnClickListener {
            startActivity(Intent(this, AddEditContactActivity::class.java))
        }
    }
}
