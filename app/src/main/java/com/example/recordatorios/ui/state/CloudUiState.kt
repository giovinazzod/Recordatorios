package com.example.recordatorios.ui.state

sealed interface CloudUiState<out T> {
    data object Cargando : CloudUiState<Nothing>

    data class Exito<T>(
        val datos: T
    ) : CloudUiState<T>

    data class Error(
        val mensaje: String
    ) : CloudUiState<Nothing>
}