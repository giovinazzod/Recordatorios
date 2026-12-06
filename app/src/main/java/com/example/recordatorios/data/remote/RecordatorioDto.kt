package com.example.recordatorios.data.remote

data class RecordatorioDto(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val prioridad: String,
    val estado: String,
    val fechaVencimiento: String?,
    val latitud: Double?,
    val longitud: Double?,
    val descripcionUbicacion: String?,
    val aviso: String?,
    val sincronizado: Boolean
)