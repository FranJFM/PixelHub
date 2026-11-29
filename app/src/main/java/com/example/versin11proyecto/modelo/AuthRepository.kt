package com.example.versin11proyecto.modelo

import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.auth

object AuthRepository {

    private val auth = Firebase.auth

    fun haySesion(): Boolean {
        return auth.currentUser != null
    }

    fun correoActual(): String {
        return auth.currentUser?.email ?: ""
    }

    fun registrar(
        correo: String,
        contrasena: String,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(correo, contrasena)
            .addOnCompleteListener { tarea ->
                if (tarea.isSuccessful) {
                    onExito()
                } else {
                    onError(mensajeDeError(tarea.exception))
                }
            }
    }

    fun iniciarSesion(
        correo: String,
        contrasena: String,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(correo, contrasena)
            .addOnCompleteListener { tarea ->
                if (tarea.isSuccessful) {
                    onExito()
                } else {
                    onError(mensajeDeError(tarea.exception))
                }
            }
    }

    fun recuperarContrasena(
        correo: String,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        auth.setLanguageCode("es")
        auth.sendPasswordResetEmail(correo)
            .addOnCompleteListener { tarea ->
                if (tarea.isSuccessful) {
                    onExito()
                } else {
                    onError(mensajeDeError(tarea.exception))
                }
            }
    }

    fun cerrarSesion() {
        auth.signOut()
    }

    private fun mensajeDeError(error: Exception?): String {
        return when (error) {
            is FirebaseAuthWeakPasswordException -> "La contraseña debe tener al menos 6 caracteres"
            is FirebaseAuthUserCollisionException -> "Ya existe una cuenta con ese correo"
            is FirebaseAuthInvalidUserException -> "No existe ninguna cuenta con ese correo"
            is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos"
            is FirebaseNetworkException -> "No hay conexión a Internet"
            is FirebaseTooManyRequestsException -> "Demasiados intentos. Espera un poco y vuelve a probar"
            else -> "Ha ocurrido un error. Inténtalo de nuevo"
        }
    }
}