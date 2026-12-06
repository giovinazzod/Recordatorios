package com.example.recordatorios.data.remote

import com.example.recordatorios.model.Categoria
import com.example.recordatorios.model.EstadoRecordatorio
import com.example.recordatorios.model.Prioridad
import com.example.recordatorios.model.Recordatorio

fun Recordatorio.toDto(sincronizado: Boolean = false): RecordatorioDto =
    RecordatorioDto(
        id = id,
        titulo = titulo,
        descripcion = descripcion.orEmpty(),
        categoria = categoria.nombre,
        prioridad = prioridad.etiqueta,
        estado = estado.etiqueta,
        fechaVencimiento = null,
        latitud = null,
        longitud = null,
        descripcionUbicacion = null,
        aviso = null,
        sincronizado = sincronizado
    )

fun RecordatorioDto.toDomain(): Recordatorio =
    Recordatorio(
        id = id,
        titulo = titulo,
        descripcion = descripcion.takeIf { it.isNotBlank() },
        categoria = categoria.toCategoria(),
        prioridad = prioridad.toPrioridad(),
        estado = estado.toEstado()
    )

private fun String.toCategoria(): Categoria =
    Categoria.todas.firstOrNull {
        it.nombre.equals(this, ignoreCase = true)
    } ?: Categoria(0, this)

private fun String.toPrioridad(): Prioridad =
    Prioridad.todas.firstOrNull {
        it.etiqueta.equals(this, ignoreCase = true)
    } ?: throw IllegalArgumentException("Prioridad remota no reconocida: $this")

private fun String.toEstado(): EstadoRecordatorio =
    when {
        equals("Pendiente", ignoreCase = true) -> EstadoRecordatorio.Pendiente
        equals("Completado", ignoreCase = true) -> EstadoRecordatorio.Completado
        else -> throw IllegalArgumentException("Estado remoto no compatible: $this")
    }