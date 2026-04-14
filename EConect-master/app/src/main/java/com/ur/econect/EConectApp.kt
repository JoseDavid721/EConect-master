package com.ur.econect

import android.app.Application
import com.google.firebase.FirebaseApp

/**
 * Clase Application para inicializar Firebase y otras configuraciones globales
 */
class EConectApp : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Inicializar Firebase
        FirebaseApp.initializeApp(this)
    }
}
