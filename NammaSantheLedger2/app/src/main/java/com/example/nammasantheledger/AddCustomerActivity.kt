package com.example.nammasantheledger

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AddCustomerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_customer)

        val etName = findViewById<EditText>(R.id.etCustomerName)
        val etMobile = findViewById<EditText>(R.id.etMobileNumber)
        val btnSave = findViewById<Button>(R.id.btnSaveCustomer)

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val mobile = etMobile.text.toString().trim()

            if (name.isEmpty() || mobile.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Customer Saved: $name", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}