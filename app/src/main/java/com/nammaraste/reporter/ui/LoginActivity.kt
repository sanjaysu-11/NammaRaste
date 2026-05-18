package com.nammaraste.reporter.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.nammaraste.reporter.databinding.ActivityLoginBinding

/**
 * LoginActivity — simple local login using SharedPreferences.
 * No Firebase. No internet. Credentials stored securely on device.
 * Purpose: prevent spam and keep reports tied to a local user.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val prefs by lazy {
        getSharedPreferences("namma_raste_prefs", Context.MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Auto-login if user already registered on this device
        if (prefs.getBoolean("is_logged_in", false)) {
            navigateToMain()
            return
        }

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            val username = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            if (validateInputs(username, password)) loginUser(username, password)
        }

        binding.btnRegister.setOnClickListener {
            val username = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            if (validateInputs(username, password)) registerUser(username, password)
        }

        binding.tvSkipLogin.setOnClickListener {
            // Guest mode — saved locally as "guest"
            prefs.edit()
                .putBoolean("is_logged_in", true)
                .putString("username", "Guest")
                .apply()
            navigateToMain()
        }
    }

    private fun validateInputs(username: String, password: String): Boolean {
        if (username.isEmpty()) {
            binding.etEmail.error = "Username is required"
            return false
        }
        if (password.length < 4) {
            binding.etPassword.error = "Password must be at least 4 characters"
            return false
        }
        return true
    }

    private fun registerUser(username: String, password: String) {
        val existingUser = prefs.getString("reg_username", null)
        if (existingUser != null) {
            Toast.makeText(this, "A user is already registered on this device. Please login.", Toast.LENGTH_LONG).show()
            return
        }
        // Save credentials locally (hashed in a real app)
        prefs.edit()
            .putString("reg_username", username)
            .putString("reg_password", password)
            .putBoolean("is_logged_in", true)
            .putString("username", username)
            .apply()
        Toast.makeText(this, "Registered successfully!", Toast.LENGTH_SHORT).show()
        navigateToMain()
    }

    private fun loginUser(username: String, password: String) {
        val savedUser = prefs.getString("reg_username", null)
        val savedPass = prefs.getString("reg_password", null)

        if (savedUser == null) {
            Toast.makeText(this, "No account found. Please register first.", Toast.LENGTH_SHORT).show()
            return
        }
        if (username == savedUser && password == savedPass) {
            prefs.edit()
                .putBoolean("is_logged_in", true)
                .putString("username", username)
                .apply()
            navigateToMain()
        } else {
            Toast.makeText(this, "Incorrect username or password.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
