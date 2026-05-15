package com.example.vidyavahini.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.vidyavahini.databinding.ActivitySettingsBinding
import com.example.vidyavahini.utils.SharedPrefsHelper

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Back button
        binding.btnBack.setOnClickListener { finish() }

        // Load saved data
        val routeName = SharedPrefsHelper.getSelectedRouteName(this)
        val parentContact = SharedPrefsHelper.getParentContact(this)
        val userStop = SharedPrefsHelper.getUserStop(this)

        binding.tvCurrentRoute.text = routeName
        if (parentContact.isNotEmpty()) {
            binding.etParentContact.setText(parentContact)
        }

        // Save parent contact
        binding.btnSaveContact.setOnClickListener {
            val number = binding.etParentContact.text.toString().trim()
            if (number.length >= 10) {
                SharedPrefsHelper.saveParentContact(this, number)
                Toast.makeText(this, "Contact saved!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Please enter a valid phone number", Toast.LENGTH_SHORT).show()
            }
        }

        // Change route
        binding.btnChangeRoute.setOnClickListener {
            SharedPrefsHelper.clearRoute(this)
            val intent = Intent(this, RouteSelectionActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        // Bottom nav
        binding.navDashboard.setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
        }
        binding.navRoutes.setOnClickListener {
            startActivity(Intent(this, RouteSelectionActivity::class.java))
        }
    }
}
