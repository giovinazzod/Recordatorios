package com.example.recordatorios.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordatorioDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(recordatorio: RecordatorioEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(recordatorios: List<RecordatorioEntity>)

    @Query("""
        SELECT * FROM recordatorios
        WHERE usuarioUid = :uid AND eliminado = 0
        ORDER BY id DESC
    """)
    fun observarTodos(uid: String): Flow<List<RecordatorioEntity>>

    @Query("""
        SELECT * FROM recordatorios
        WHERE usuarioUid = :uid
    """)
    suspend fun obtenerTodosParaSincronizacion(
        uid: String
    ): List<RecordatorioEntity>

    @Query("""
        SELECT * FROM recordatorios
        WHERE id = :id AND usuarioUid = :uid AND eliminado = 0
    """)
    fun observarPorId(id: Int, uid: String): Flow<RecordatorioEntity?>

    @Query("""
        SELECT * FROM recordatorios
        WHERE id = :id AND usuarioUid = :uid
    """)
    suspend fun obtenerPorId(id: Int, uid: String): RecordatorioEntity?

    @Query("""
        SELECT * FROM recordatorios
        WHERE estado = :estado
          AND usuarioUid = :uid
          AND eliminado = 0
        ORDER BY id DESC
    """)
    fun observarPorEstado(
        estado: String,
        uid: String
    ): Flow<List<RecordatorioEntity>>

    @Query("""
        SELECT * FROM recordatorios
        WHERE usuarioUid = :uid AND sync_status != 'SYNCED'
        ORDER BY fecha_creacion ASC
    """)
    suspend fun pendientes(uid: String): List<RecordatorioEntity>

    @Query("""
        UPDATE recordatorios
        SET sync_status = :nuevoEstado
        WHERE id = :id AND usuarioUid = :uid
    """)
    suspend fun actualizarEstadoSincronizacion(
        id: Int,
        uid: String,
        nuevoEstado: SyncStatus
    ): Int

    @Query("""
        SELECT * FROM recordatorios
        WHERE remote_id = :remoteId AND usuarioUid = :uid
    """)
    suspend fun buscarPorRemoteId(
        remoteId: String,
        uid: String
    ): RecordatorioEntity?

    @Query("""
        UPDATE recordatorios
        SET eliminado = 1, sync_status = 'PENDING_DELETE'
        WHERE id = :id AND usuarioUid = :uid
    """)
    suspend fun marcarEliminado(id: Int, uid: String)

    @Query("""
        DELETE FROM recordatorios
        WHERE id = :id AND usuarioUid = :uid
    """)
    suspend fun eliminarDefinitivamente(id: Int, uid: String)

    @Query("""
        DELETE FROM recordatorios
        WHERE usuarioUid = :uid
    """)
    suspend fun eliminarTodos(uid: String)

    @Query("""
        SELECT MAX(id) FROM recordatorios
        WHERE usuarioUid = :uid
    """)
    suspend fun obtenerMaximoId(uid: String): Int?


    @Query("""
        UPDATE recordatorios
        SET usuarioUid = :uid, sync_status = 'PENDING'
        WHERE usuarioUid = ''
    """)
    suspend fun asignarRegistrosAnteriores(uid: String)

    @Update
    suspend fun actualizar(recordatorio: RecordatorioEntity): Int

    @Delete
    suspend fun eliminar(recordatorio: RecordatorioEntity)
}