package com.example.recordatorios.data

import com.example.recordatorios.data.local.RecordatorioDao
import com.example.recordatorios.data.local.SyncStatus
import com.example.recordatorios.data.preferencias.RepositorioPreferencias
import com.example.recordatorios.data.remote.FirebaseServices
import com.example.recordatorios.data.remote.IFirebaseReminderDataSource
import com.example.recordatorios.data.remote.toDomain
import com.example.recordatorios.data.remote.toDto
import com.example.recordatorios.model.Recordatorio
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class RepositorioRoom(
    private val dao: RecordatorioDao,
    private val repositorioPreferencias: RepositorioPreferencias
) : RecordatoriosRepository {

    private var fuenteFirebase: IFirebaseReminderDataSource? = null
    private val mutexSincronizacion = Mutex()

    fun configurarFuenteFirebase(fuente: IFirebaseReminderDataSource) {
        fuenteFirebase = fuente
    }

    private fun obtenerUid(): String =
        FirebaseServices.auth.currentUser?.uid
            ?: throw IllegalStateException("Debés iniciar sesión para acceder a tus recordatorios.")

    private fun obtenerFuenteFirebase(): IFirebaseReminderDataSource =
        fuenteFirebase
            ?: throw IllegalStateException("Firebase no está inicializado.")

    override fun observarRecordatorios(): Flow<List<Recordatorio>> {
        val uid = FirebaseServices.auth.currentUser?.uid
            ?: return flowOf(emptyList<Recordatorio>())

        return dao.observarTodos(uid).map { lista ->
            lista.map { it.aDominio() }
        }
    }

    override suspend fun obtenerPorId(id: Int): Recordatorio? {
        val uid = FirebaseServices.auth.currentUser?.uid ?: return null
        return dao.obtenerPorId(id, uid)?.aDominio()
    }

    override suspend fun guardar(recordatorio: Recordatorio) {
        val uid = obtenerUid()
        val id = if (recordatorio.id > 0) {
            recordatorio.id
        } else {
            (dao.obtenerMaximoId(uid) ?: 0) + 1
        }

        val existente = dao.obtenerPorId(id, uid)
        val entidad = recordatorio.copy(id = id).aEntity(
            syncStatus = SyncStatus.PENDING,
            remoteId = existente?.remoteId
        ).copy(
            usuarioUid = uid,
            eliminado = false
        )

        // Room conserva primero el cambio local. Firestore se actualiza después.
        dao.insertar(entidad)
    }

    override suspend fun eliminar(recordatorio: Recordatorio) {
        val uid = FirebaseServices.auth.currentUser?.uid ?: return
        val existente = dao.obtenerPorId(recordatorio.id, uid) ?: return

        // Se oculta localmente y queda pendiente de eliminarse en Firestore.
        dao.marcarEliminado(existente.id, uid)
    }

    override suspend fun obtenerRecordatoriosCloud(): List<Recordatorio> =
        obtenerFuenteFirebase().obtenerTodos().map { it.toDomain() }

    override suspend fun guardarRecordatorioCloud(recordatorio: Recordatorio) {
        obtenerFuenteFirebase().guardar(recordatorio.toDto())
    }

    override suspend fun eliminarRecordatorioCloud(id: Int) {
        obtenerFuenteFirebase().eliminar(id)
    }

    override suspend fun sincronizarPendientes(forzar: Boolean) {
        mutexSincronizacion.withLock {
            if (!forzar) {
                val preferencias = repositorioPreferencias.preferencias.first()
                if (!preferencias.sincronizacionAutomatica) return@withLock
            }

            val uid = FirebaseServices.auth.currentUser?.uid ?: return@withLock
            val remoto = obtenerFuenteFirebase()

            // Los registros anteriores a Firebase todavía no tenían propietario.
            dao.asignarRegistrosAnteriores(uid)

            // Primero enviamos las operaciones locales pendientes.
            for (entidad in dao.pendientes(uid)) {
                if (entidad.eliminado ||
                    entidad.syncStatus == SyncStatus.PENDING_DELETE
                ) {
                    remoto.eliminar(entidad.id)
                    dao.eliminarDefinitivamente(entidad.id, uid)
                } else {
                    remoto.guardar(entidad.aDominio().toDto())
                    dao.actualizarEstadoSincronizacion(
                        id = entidad.id,
                        uid = uid,
                        nuevoEstado = SyncStatus.SYNCED
                    )
                }
            }

            // Descargamos los datos remotos de esta cuenta.
            val recordatoriosRemotos = remoto.obtenerTodos()
            val idsRemotos = recordatoriosRemotos.map { it.id }.toSet()

// Quitamos de Room los registros sincronizados que ya no existen en Firestore.
// Los cambios locales pendientes se conservan.
            for (local in dao.obtenerTodosParaSincronizacion(uid)) {
                if (
                    local.syncStatus == SyncStatus.SYNCED &&
                    !local.eliminado &&
                    local.id !in idsRemotos
                ) {
                    dao.eliminarDefinitivamente(local.id, uid)
                }
            }

            // Incorporamos o actualizamos los registros recibidos.
            for (dto in recordatoriosRemotos) {
                val local = dao.obtenerPorId(dto.id, uid)

                // No pisamos una modificación local que todavía esté pendiente.
                if (
                    local == null ||
                    (local.syncStatus == SyncStatus.SYNCED && !local.eliminado)
                ) {
                    val entidad = dto.toDomain().aEntity(
                        syncStatus = SyncStatus.SYNCED,
                        remoteId = local?.remoteId
                    ).copy(
                        usuarioUid = uid,
                        eliminado = false
                    )

                    dao.insertar(entidad)
                }
            }
        }
    }
}