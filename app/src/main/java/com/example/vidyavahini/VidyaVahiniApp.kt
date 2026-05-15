package com.example.vidyavahini

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class VidyaVahiniApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        // Enable offline persistence
        FirebaseDatabase.getInstance().setPersistenceEnabled(true)
        // Sign in anonymously for Firebase auth
        FirebaseAuth.getInstance().signInAnonymously()
    }
}
