package com.example.recordatorios.data

import com.example.recordatorios.data.local.RecordatorioDao
import com.example.recordatorios.data.local.SyncStatus
import com.example.recordatorios.model.Recordatorio
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.example.recordatorios.data.remote.RecordatorioRemoteDataSource
import com.example.recordatorios.data.remote.toDto
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import com.example.recordatorios.data.preferencias.RepositorioPreferencias
import kotlinx.coroutines.flow.first
import com.example.recordatorios.data.remote.IFirebaseReminderDataSource
import com.example.recordatorios.data.remote.toDomain

// Implementación del repositorio con persistencia en SQLite mediante Room
class RepositorioRoom(
    private val dao: RecordatorioDao,
    private val repositorioPreferencias: RepositorioPreferencias
) : RecordatoriosRepository {

    private var fuenteRemota: RecordatorioRemoteDataSource? = null

    private var fuenteFirebase: IFirebaseReminderDataSource? = null

    fun configurarFuenteFirebase(fuente: IFirebaseReminderDataSource) {
        fuenteFirebase = fuente
    }

    //El Mutex evita que dos llamadas procesen la misma lista de pendientes al mismo tiempo
    private val mutexSincronizacion = Mutex()

    fun configurarFuenteRemota(fuente: RecordatorioRemoteDataSource) {
        fuenteRemota = fuente
    }

    // Emite reactivamente la lista de recordatorios transformados a modelo de dominio
    override fun observarRecordatorios(): Flow<List<Recordatorio>> =
        dao.observarTodos().map { lista ->
            lista.map { it.aDominio() }
        }

    override suspend fun obtenerPorId(id: Int): Recordatorio? {
        return dao.obtenerPorId(id)?.aDominio()
    }

    override suspend fun guardar(recordatorio: Recordatorio) {
        val existente = if (recordatorio.id > 0) {
            dao.obtenerPorId(recordatorio.id)
        } else {
            null
        }

        val entidad = recordatorio.aEntity(
            syncStatus = SyncStatus.PENDING,
            remoteId = existente?.remoteId
        )

        if (recordatorio.id == 0) {
            dao.insertar(entidad)
        } else {
            dao.actualizar(entidad)
        }
    }

    override suspend fun eliminar(recordatorio: Recordatorio) {
        val existente = dao.obtenerPorId(recordatorio.id) ?: return

        if (existente.remoteId == null) {
            dao.eliminarPorId(existente.id)
        } else {
            dao.actualizar(
                existente.copy(syncStatus = SyncStatus.PENDING_DELETE)
            )
        }
    }

    override suspend fun obtenerRecordatoriosCloud(): List<Recordatorio> {
        val remoto = fuenteFirebase
            ?: throw IllegalStateException("Firebase no está inicializado.")

        return remoto.obtenerTodos().map { it.toDomain() }
    }

    override suspend fun guardarRecordatorioCloud(recordatorio: Recordatorio) {
        val remoto = fuenteFirebase
            ?: throw IllegalStateException("Firebase no está inicializado.")

        remoto.guardar(recordatorio.toDto())
    }

    override suspend fun eliminarRecordatorioCloud(id: Int) {
        val remoto = fuenteFirebase
            ?: throw IllegalStateException("Firebase no está inicializado.")

        remoto.eliminar(id)
    }

    override suspend fun sincronizarPendientes(forzar: Boolean) {
        mutexSincronizacion.withLock {
            if (!forzar) {
                val preferencias = repositorioPreferencias.preferencias.first()

                if (!preferencias.sincronizacionAutomatica) {
                    return@withLock
                }
            }

            val remoto = fuenteRemota ?: return@withLock

            for (entidad in dao.pendientes()) {
                when (entidad.syncStatus) {
                    SyncStatus.PENDING_DELETE -> {
                        val idRemoto = entidad.remoteId?.toIntOrNull()

                        if (idRemoto == null) {
                            dao.eliminarPorId(entidad.id)
                        } else {
                            remoto.eliminar(idRemoto)
                            dao.eliminarPorId(entidad.id)
                        }
                    }

                    SyncStatus.PENDING,
                    SyncStatus.ERROR -> {
                        val dtoEnviado = entidad.aDominio().toDto()
                        val respuesta = remoto.sincronizar(dtoEnviado)

                        check(respuesta.id == dtoEnviado.id) {
                            "El servidor devolvió un ID distinto al del recordatorio."
                        }

                        dao.actualizar(
                            entidad.copy(
                                remoteId = respuesta.id.toString(),
                                syncStatus = SyncStatus.SYNCED
                            )
                        )
                    }

                    SyncStatus.SYNCED -> Unit
                }
            }
        }
    }
}
