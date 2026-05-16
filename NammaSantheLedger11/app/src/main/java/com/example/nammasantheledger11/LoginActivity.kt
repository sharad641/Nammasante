package com.example.nammasantheledger11

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.nammasantheledger11.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // If already logged in, go to MainActivity
        if (auth.currentUser != null) {
            startMainActivity()
            return
        }

        binding.btnLogin.setOnClickListener {
            handleLoginOrSignUp()
        }
    }

    private fun handleLoginOrSignUp() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (email.isEmpty()) {
            binding.tilEmail.error = "Email required"
            return
        }
        if (password.isEmpty() || password.length < 6) {
            binding.tilPassword.error = "Password must be at least 6 characters"
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnLogin.isEnabled = false

        // Attempt login first, if fails, attempt signup
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    binding.progressBar.visibility = View.GONE
                    startMainActivity()
                } else {
                    // Try to sign up if login failed
                    auth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener { signupTask ->
                            binding.progressBar.visibility = View.GONE
                            binding.btnLogin.isEnabled = true
                            if (signupTask.isSuccessful) {
                                startMainActivity()
                            } else {
                                Toast.makeText(this, "Authentication failed: ${signupTask.exception?.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                }
            }
    }

    private fun startMainActivity() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
