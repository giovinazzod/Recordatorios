package com.example.recordatorios.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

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
    indices = [Index(value = ["remote_id"], unique = true)]
)
data class RecordatorioEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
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
    val syncStatus: SyncStatus = SyncStatus.PENDING
)
