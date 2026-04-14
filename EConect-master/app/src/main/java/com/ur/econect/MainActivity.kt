package com.ur.econect

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.ur.econect.firebase.FirebaseRealtimeDB
import com.ur.econect.models.User

class MainActivity : AppCompatActivity() {
    
    private lateinit var firebaseDB: FirebaseRealtimeDB
    private val TAG = "MainActivity"
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        // Inicializar Firebase
        firebaseDB = FirebaseRealtimeDB()
        
        // Ejemplo: Crear un usuario
        crearUsuarioEjemplo()
        
        // Ejemplo: Obtener todos los usuarios
        obtenerTodosLosUsuarios()
    }
    
    /**
     * Ejemplo: Crear un nuevo usuario en Firebase
     */
    private fun crearUsuarioEjemplo() {
        val nuevoUsuario = User(
            name = "Juan Pérez",
            email = "juan@example.com",
            phone = "+57 3001234567"
        )
        
        firebaseDB.createOrUpdateUser(
            nuevoUsuario,
            onSuccess = { userId ->
                Log.d(TAG, "Usuario creado exitosamente con ID: $userId")
            },
            onError = { error ->
                Log.e(TAG, "Error al crear usuario: $error")
            }
        )
    }
    
    /**
     * Ejemplo: Obtener todos los usuarios
     */
    private fun obtenerTodosLosUsuarios() {
        firebaseDB.getAllUsers(
            onSuccess = { usuarios ->
                Log.d(TAG, "Total de usuarios: ${usuarios.size}")
                usuarios.forEach { usuario ->
                    Log.d(TAG, "Usuario: ${usuario.name} - ${usuario.email}")
                }
            },
            onError = { error ->
                Log.e(TAG, "Error al obtener usuarios: $error")
            }
        )
    }
    
    /**
     * Ejemplo: Escuchar cambios en tiempo real
     */
    private fun escucharCambiosEnTiempoReal() {
        val listener = firebaseDB.listenAllUsers(
            onDataChange = { usuarios ->
                Log.d(TAG, "Cambios detectados! Total de usuarios: ${usuarios.size}")
            },
            onError = { error ->
                Log.e(TAG, "Error en escucha en tiempo real: $error")
            }
        )
        
        // Para remover el listener cuando no lo necesites:
        // firebaseDB.removeListener(listener)
    }
}
