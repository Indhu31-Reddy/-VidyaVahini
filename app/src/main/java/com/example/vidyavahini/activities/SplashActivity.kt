package com.example.vidyavahini.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.vidyavahini.R
import com.example.vidyavahini.utils.SharedPrefsHelper

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            val routeId = SharedPrefsHelper.getSelectedRouteId(this)
            val intent = if (routeId == null) {
                Intent(this, RouteSelectionActivity::class.java)
            } else {
                Intent(this, DashboardActivity::class.java)
            }
            startActivity(intent)
            finish()
        }, 1500)
    }
}
