package com.example.recordatorios.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface RecordatorioApiService {

    @GET("recordatorios")
    suspend fun obtenerRecordatorios(): Response<List<RecordatorioDto>>

    @PUT("recordatorios/{id}")
    suspend fun sincronizar(
        @Path("id") id: Int,
        @Body recordatorio: RecordatorioDto
    ): Response<RecordatorioDto>

    @DELETE("recordatorios/{id}")
    suspend fun eliminar(
        @Path("id") id: Int
    ): Response<Unit>
}