package com.example.nammasantheledger.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.nammasantheledger.databinding.ActivityMoreBinding

class MoreActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMoreBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMoreBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupListeners() {
        binding.llBackup.setOnClickListener {
            Toast.makeText(this, "Backup feature coming soon", Toast.LENGTH_SHORT).show()
        }

        binding.llLanguage.setOnClickListener {
            Toast.makeText(this, "Language settings coming soon", Toast.LENGTH_SHORT).show()
        }

        binding.llAbout.setOnClickListener {
            Toast.makeText(this, "Namma Santhe Ledger v1.0.0", Toast.LENGTH_SHORT).show()
        }

        binding.llShare.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND)
            shareIntent.type = "text/plain"
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Namma Santhe Ledger")
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Manage your dairy business with Namma Santhe Ledger app!")
            startActivity(Intent.createChooser(shareIntent, "Share via"))
        }
    }
}
