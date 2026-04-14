package com.ur.econect.models

/**
 * Modelo de datos para usuarios en Firebase
 * Este modelo se sincroniza automáticamente con Firebase Realtime Database
 */
data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
