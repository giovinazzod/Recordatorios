package com.example.recordatorios.ui.viewmodel

data class EstadoSincronizacion(
    val enCurso: Boolean = false,
    val mensaje: String? = null,
    val esError: Boolean = false
)
