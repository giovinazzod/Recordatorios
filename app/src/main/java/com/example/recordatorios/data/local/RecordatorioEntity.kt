package com.example.recordatorios.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity

// Estado de sincronización de cada registro para la estrategia local-first
enum class SyncStatus {
    SYNCED,
    PENDING,
    PENDING_DELETE,
    ERROR
}

// Representa la tabla de recordatorios en la base de datos local SQLite
@Entity(
    tableName = "recordatorios",
    primaryKeys = ["id", "usuarioUid"]
)
data class RecordatorioEntity(
    val id: Int,
    @ColumnInfo(name = "remote_id")
    val remoteId: String? = null,
    val titulo: String,
    val descripcion: String? = null,
    val categoria: String,
    val prioridad: String,
    val estado: String = "Pendiente",
    @ColumnInfo(name = "fecha_creacion")
    val fechaCreacion: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "sync_status")
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val usuarioUid: String = "",
    val eliminado: Boolean = false
)
