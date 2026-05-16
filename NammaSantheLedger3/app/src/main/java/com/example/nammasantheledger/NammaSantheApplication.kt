package com.example.nammasantheledger

import android.app.Application
import com.google.firebase.FirebaseApp

class NammaSantheApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}
