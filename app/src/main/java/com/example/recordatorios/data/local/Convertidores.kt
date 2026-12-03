package com.example.recordatorios.data.local

import androidx.room.TypeConverter
import com.example.recordatorios.model.Categoria
import com.example.recordatorios.model.EstadoRecordatorio
import com.example.recordatorios.model.Prioridad

// Convertidores de tipos para que Room pueda almacenar enums y objetos en SQLite
class Convertidores {

    @TypeConverter
    fun syncStatusATexto(estado: SyncStatus): String = estado.name

    @TypeConverter
    fun textoASyncStatus(valor: String): SyncStatus =
        SyncStatus.entries.find { it.name == valor } ?: SyncStatus.PENDING
}
