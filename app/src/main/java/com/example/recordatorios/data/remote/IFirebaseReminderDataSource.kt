package com.example.recordatorios.data.remote

interface IFirebaseReminderDataSource {
    suspend fun obtenerTodos(): List<RecordatorioDto>

    suspend fun guardar(recordatorio: RecordatorioDto)

    suspend fun eliminar(id: Int)
}
