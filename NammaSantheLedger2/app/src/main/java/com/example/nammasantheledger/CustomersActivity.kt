package com.example.nammasantheledger

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class CustomersActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customers)

        val btnBack = findViewById<TextView>(R.id.btnBack)
        val btnAddNewCustomer = findViewById<Button>(R.id.btnAddNewCustomer)

        btnBack.setOnClickListener {
            finish()
        }

        btnAddNewCustomer.setOnClickListener {
            startActivity(Intent(this, AddCustomerActivity::class.java))
        }
    }
}