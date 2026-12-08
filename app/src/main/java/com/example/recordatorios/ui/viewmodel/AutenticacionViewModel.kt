package com.example.recordatorios.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.recordatorios.data.remote.FirebaseServices
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AutenticacionUiState(
    val email: String = "",
    val clave: String = "",
    val crearCuenta: Boolean = false,
    val cargando: Boolean = false,
    val error: String? = null,
    val sesionActiva: Boolean = false,
    val sesionVerificada: Boolean = false
)

class AutenticacionViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseServices.auth

    private val _uiState = MutableStateFlow(AutenticacionUiState())
    val uiState = _uiState.asStateFlow()

    private val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        _uiState.value = _uiState.value.copy(
            sesionActiva = firebaseAuth.currentUser != null,
            sesionVerificada = true
        )
    }

    init {
        auth.addAuthStateListener(listener)
    }

    fun cambiarEmail(valor: String) {
        _uiState.value = _uiState.value.copy(email = valor, error = null)
    }

    fun cambiarClave(valor: String) {
        _uiState.value = _uiState.value.copy(clave = valor, error = null)
    }

    fun cambiarModo() {
        _uiState.value = _uiState.value.copy(
            crearCuenta = !_uiState.value.crearCuenta,
            error = null
        )
    }

    fun autenticar() {
        val estado = _uiState.value
        val email = estado.email.trim()

        if (estado.cargando) return

        if (email.isBlank() || estado.clave.isBlank()) {
            _uiState.value = estado.copy(error = "Completá el correo y la contraseña.")
            return
        }

        if (estado.crearCuenta && estado.clave.length < 6) {
            _uiState.value = estado.copy(
                error = "La contraseña debe tener al menos 6 caracteres."
            )
            return
        }

        _uiState.value = estado.copy(cargando = true, error = null)

        val operacion = if (estado.crearCuenta) {
            auth.createUserWithEmailAndPassword(email, estado.clave)
        } else {
            auth.signInWithEmailAndPassword(email, estado.clave)
        }

        operacion.addOnCompleteListener { resultado ->
            _uiState.value = _uiState.value.copy(
                cargando = false,
                clave = if (resultado.isSuccessful) "" else _uiState.value.clave,
                error = if (resultado.isSuccessful) {
                    null
                } else {
                    "No se pudo completar el acceso. Revisá los datos e intentá otra vez."
                }
            )
        }
    }

    fun cerrarSesion() {
        auth.signOut()
    }

    override fun onCleared() {
        auth.removeAuthStateListener(listener)
        super.onCleared()
    }
}