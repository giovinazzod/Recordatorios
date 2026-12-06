package com.example.recordatorios.data.remote

import java.io.IOException
import retrofit2.HttpException

class RetrofitRecordatorioRemoteDataSource(
    private val api: RecordatorioApiService
) : RecordatorioRemoteDataSource {

    override suspend fun sincronizar(
        recordatorio: RecordatorioDto
    ): RecordatorioDto {
        val respuesta = api.sincronizar(
            id = recordatorio.id,
            recordatorio = recordatorio
        )

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }

        return respuesta.body()
            ?: throw IOException("El servicio respondió sin un recordatorio.")
    }

    override suspend fun eliminar(id: Int) {
        val respuesta = api.eliminar(id)

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }
    }
}
