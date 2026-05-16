package com.example.nammasantheledger

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Quick Action Buttons
        val btnAddCustomer = findViewById<LinearLayout>(R.id.btnAddCustomer)
        val btnViewCustomers = findViewById<LinearLayout>(R.id.btnViewCustomers)
        val btnReports = findViewById<LinearLayout>(R.id.btnReports)

        // Bottom Nav Buttons
        val navHome = findViewById<LinearLayout>(R.id.navHome)
        val navCustomers = findViewById<LinearLayout>(R.id.navCustomers)
        val navReports = findViewById<LinearLayout>(R.id.navReports)
        val navSettings = findViewById<LinearLayout>(R.id.navSettings)

        // Quick Actions
        btnAddCustomer.setOnClickListener {
            startActivity(Intent(this, AddCustomerActivity::class.java))
        }

        btnViewCustomers.setOnClickListener {
            startActivity(Intent(this, CustomersActivity::class.java))
        }

        btnReports.setOnClickListener {
            Toast.makeText(this, "Coming Soon: Reports", Toast.LENGTH_SHORT).show()
        }

        // Bottom Nav
        navHome.setOnClickListener {
            // Already on home
        }

        navCustomers.setOnClickListener {
            startActivity(Intent(this, CustomersActivity::class.java))
        }

        navReports.setOnClickListener {
            Toast.makeText(this, "Coming Soon: Reports", Toast.LENGTH_SHORT).show()
        }

        navSettings.setOnClickListener {
            Toast.makeText(this, "Coming Soon: Settings", Toast.LENGTH_SHORT).show()
        }
    }
}