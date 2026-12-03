package com.example.recordatorios.data

import com.example.recordatorios.data.local.RecordatorioEntity
import com.example.recordatorios.data.local.SyncStatus
import com.example.recordatorios.model.Categoria
import com.example.recordatorios.model.EstadoRecordatorio
import com.example.recordatorios.model.Prioridad
import com.example.recordatorios.model.Recordatorio

private fun String.aCategoria(): Categoria {
    val partes = split(":", limit = 2)
    val id = partes.firstOrNull()?.toIntOrNull()
    val nombre = partes.getOrNull(1) ?: this

    return if (id != null) {
        Categoria.todas.firstOrNull { it.id == id } ?: Categoria(id, nombre)
    } else {
        Categoria.todas.firstOrNull {
            it.nombre.equals(nombre, ignoreCase = true)
        } ?: Categoria(0, nombre)
    }
}

private fun String.aPrioridad(): Prioridad =
    Prioridad.todas.firstOrNull {
        it.etiqueta.equals(this, ignoreCase = true)
    } ?: Prioridad.Media

private fun String.aEstado(): EstadoRecordatorio =
    if (equals("Completado", ignoreCase = true)) {
        EstadoRecordatorio.Completado
    } else {
        EstadoRecordatorio.Pendiente
    }

fun RecordatorioEntity.aDominio(): Recordatorio = Recordatorio(
    id = id,
    titulo = titulo,
    categoria = categoria.aCategoria(),
    prioridad = prioridad.aPrioridad(),
    estado = estado.aEstado(),
    descripcion = descripcion
)

fun Recordatorio.aEntity(
    syncStatus: SyncStatus = SyncStatus.PENDING,
    remoteId: String? = null
): RecordatorioEntity = RecordatorioEntity(
    id = id,
    remoteId = remoteId,
    titulo = titulo,
    descripcion = descripcion,
    categoria = "${categoria.id}:${categoria.nombre}",
    prioridad = prioridad.etiqueta,
    estado = estado.etiqueta,
    syncStatus = syncStatus
)
