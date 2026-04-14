package com.ur.econect.firebase

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.ur.econect.models.User
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Clase para manejar todas las operaciones con Firebase Realtime Database
 * Proporciona métodos para CRUD básicos
 */
class FirebaseRealtimeDB {
    
    companion object {
        private const val TAG = "FirebaseDB"
        private const val USERS_REF = "users"
    }
    
    private val database = FirebaseDatabase.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    // ==================== CRUD: CREATE ====================
    
    /**
     * Crear o actualizar un usuario en Firebase
     * @param user El objeto User a guardar
     * @param onSuccess Callback cuando se completa exitosamente
     * @param onError Callback cuando ocurre un error
     */
    fun createOrUpdateUser(
        user: User,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val usersRef = database.getReference(USERS_REF)
        val userId = user.id.ifEmpty { usersRef.push().key ?: return }
        
        val updatedUser = user.copy(
            id = userId,
            updatedAt = System.currentTimeMillis()
        )
        
        usersRef.child(userId).setValue(updatedUser)
            .addOnSuccessListener {
                Log.d(TAG, "Usuario creado/actualizado: $userId")
                onSuccess(userId)
            }
            .addOnFailureListener { error ->
                Log.e(TAG, "Error al crear/actualizar usuario", error)
                onError(error.message ?: "Error desconocido")
            }
    }
    
    // ==================== CRUD: READ ====================
    
    /**
     * Obtener un usuario por su ID
     * @param userId ID del usuario
     * @param onSuccess Callback con el usuario encontrado
     * @param onError Callback cuando ocurre un error
     */
    fun getUserById(
        userId: String,
        onSuccess: (User?) -> Unit,
        onError: (String) -> Unit
    ) {
        database.getReference(USERS_REF).child(userId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    try {
                        val user = snapshot.getValue(User::class.java)
                        Log.d(TAG, "Usuario obtenido: ${user?.name ?: "null"}")
                        onSuccess(user)
                    } catch (e: Exception) {
                        Log.e(TAG, "Error al parsear usuario", e)
                        onError(e.message ?: "Error desconocido")
                    }
                }
                
                override fun onCancelled(error: DatabaseError) {
                    Log.e(TAG, "Error al obtener usuario", error.toException())
                    onError(error.message)
                }
            })
    }
    
    /**
     * Obtener todos los usuarios
     * @param onSuccess Callback con lista de usuarios
     * @param onError Callback cuando ocurre un error
     */
    fun getAllUsers(
        onSuccess: (List<User>) -> Unit,
        onError: (String) -> Unit
    ) {
        database.getReference(USERS_REF)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    try {
                        val users = mutableListOf<User>()
                        snapshot.children.forEach { userSnapshot ->
                            userSnapshot.getValue(User::class.java)?.let { user ->
                                users.add(user)
                            }
                        }
                        Log.d(TAG, "Usuarios obtenidos: ${users.size}")
                        onSuccess(users)
                    } catch (e: Exception) {
                        Log.e(TAG, "Error al parsear usuarios", e)
                        onError(e.message ?: "Error desconocido")
                    }
                }
                
                override fun onCancelled(error: DatabaseError) {
                    Log.e(TAG, "Error al obtener usuarios", error.toException())
                    onError(error.message)
                }
            })
    }
    
    /**
     * Escuchar cambios en tiempo real de todos los usuarios
     * @param onDataChange Callback cuando hay cambios en los datos
     * @param onError Callback cuando ocurre un error
     * @return El ValueEventListener para poder removerlo después
     */
    fun listenAllUsers(
        onDataChange: (List<User>) -> Unit,
        onError: (String) -> Unit
    ): ValueEventListener {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    val users = mutableListOf<User>()
                    snapshot.children.forEach { userSnapshot ->
                        userSnapshot.getValue(User::class.java)?.let { user ->
                            users.add(user)
                        }
                    }
                    Log.d(TAG, "Usuarios actualizados en tiempo real: ${users.size}")
                    onDataChange(users)
                } catch (e: Exception) {
                    Log.e(TAG, "Error al parsear usuarios en tiempo real", e)
                    onError(e.message ?: "Error desconocido")
                }
            }
            
            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Error escuchando usuarios", error.toException())
                onError(error.message)
            }
        }
        
        database.getReference(USERS_REF).addValueEventListener(listener)
        return listener
    }
    
    // ==================== CRUD: UPDATE ====================
    
    /**
     * Actualizar campos específicos de un usuario (actualización parcial)
     * @param userId ID del usuario
     * @param updates Map con los campos a actualizar
     * @param onSuccess Callback cuando se completa exitosamente
     * @param onError Callback cuando ocurre un error
     */
    fun updateUserFields(
        userId: String,
        updates: Map<String, Any>,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val updatesWithTimestamp = updates.toMutableMap()
        updatesWithTimestamp["updatedAt"] = System.currentTimeMillis()
        
        database.getReference(USERS_REF).child(userId)
            .updateChildren(updatesWithTimestamp)
            .addOnSuccessListener {
                Log.d(TAG, "Usuario actualizado: $userId")
                onSuccess()
            }
            .addOnFailureListener { error ->
                Log.e(TAG, "Error al actualizar usuario", error)
                onError(error.message ?: "Error desconocido")
            }
    }
    
    // ==================== CRUD: DELETE ====================
    
    /**
     * Eliminar un usuario
     * @param userId ID del usuario a eliminar
     * @param onSuccess Callback cuando se completa exitosamente
     * @param onError Callback cuando ocurre un error
     */
    fun deleteUser(
        userId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        database.getReference(USERS_REF).child(userId)
            .removeValue()
            .addOnSuccessListener {
                Log.d(TAG, "Usuario eliminado: $userId")
                onSuccess()
            }
            .addOnFailureListener { error ->
                Log.e(TAG, "Error al eliminar usuario", error)
                onError(error.message ?: "Error desconocido")
            }
    }
    
    // ==================== AUTENTICACIÓN ====================
    
    /**
     * Registrar un nuevo usuario con email y contraseña
     * @param email Email del usuario
     * @param password Contraseña
     * @param onSuccess Callback con el UID del usuario creado
     * @param onError Callback cuando ocurre un error
     */
    fun registerUser(
        email: String,
        password: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { authResult ->
                val uid = authResult.user?.uid ?: return@addOnSuccessListener
                Log.d(TAG, "Usuario registrado: $email")
                onSuccess(uid)
            }
            .addOnFailureListener { error ->
                Log.e(TAG, "Error al registrar usuario", error)
                onError(error.message ?: "Error desconocido")
            }
    }
    
    /**
     * Iniciar sesión con email y contraseña
     * @param email Email del usuario
     * @param password Contraseña
     * @param onSuccess Callback con el UID del usuario autenticado
     * @param onError Callback cuando ocurre un error
     */
    fun loginUser(
        email: String,
        password: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { authResult ->
                val uid = authResult.user?.uid ?: return@addOnSuccessListener
                Log.d(TAG, "Usuario autenticado: $email")
                onSuccess(uid)
            }
            .addOnFailureListener { error ->
                Log.e(TAG, "Error al autenticar usuario", error)
                onError(error.message ?: "Error desconocido")
            }
    }
    
    /**
     * Cerrar sesión
     */
    fun signOut() {
        auth.signOut()
        Log.d(TAG, "Sesión cerrada")
    }
    
    /**
     * Obtener el usuario autenticado actual
     * @return El usuario de Firebase autenticado o null
     */
    fun getCurrentUser() = auth.currentUser
    
    /**
     * Remover un listener de cambios en tiempo real
     * @param listener El ValueEventListener a remover
     */
    fun removeListener(listener: ValueEventListener) {
        database.getReference(USERS_REF).removeEventListener(listener)
    }
}
