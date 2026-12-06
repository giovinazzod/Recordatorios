package com.example.recordatorios.data.remote

interface RecordatorioRemoteDataSource {

    suspend fun sincronizar(
        recordatorio: RecordatorioDto
    ): RecordatorioDto

    suspend fun eliminar(id: Int)
}