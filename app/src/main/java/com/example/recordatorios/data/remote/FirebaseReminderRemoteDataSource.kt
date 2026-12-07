package com.example.recordatorios.data.remote

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class FirebaseReminderRemoteDataSource(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : IFirebaseReminderDataSource {

    private fun obtenerUid(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("No hay un usuario autenticado.")
    }

    private fun coleccionRecordatorios() =
        firestore.collection("users")
            .document(obtenerUid())
            .collection("reminders")

    override suspend fun obtenerTodos(): List<RecordatorioDto> {
        val resultado = coleccionRecordatorios()
            .get()
            .awaitResult()

        return resultado.documents.map {
            it.toRecordatorioDto()
        }
    }

    override suspend fun guardar(recordatorio: RecordatorioDto) {
        coleccionRecordatorios()
            .document(recordatorio.id.toString())
            .set(recordatorio.toFirestoreMap())
            .awaitResult()
    }

    override suspend fun eliminar(id: Int) {
        coleccionRecordatorios()
            .document(id.toString())
            .delete()
            .awaitResult()
    }

    private fun RecordatorioDto.toFirestoreMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "titulo" to titulo,
            "descripcion" to descripcion,
            "categoria" to categoria,
            "prioridad" to prioridad,
            "estado" to estado,
            "fechaVencimiento" to fechaVencimiento,
            "latitud" to latitud,
            "longitud" to longitud,
            "descripcionUbicacion" to descripcionUbicacion,
            "aviso" to aviso,
            "sincronizado" to sincronizado
        )
    }

    private fun DocumentSnapshot.toRecordatorioDto(): RecordatorioDto {
        val datos = data ?: emptyMap()

        return RecordatorioDto(
            id = (datos["id"] as? Number)?.toInt()
                ?: id.toIntOrNull()
                ?: 0,
            titulo = datos["titulo"] as? String ?: "",
            descripcion = datos["descripcion"] as? String ?: "",
            categoria = datos["categoria"] as? String ?: "",
            prioridad = datos["prioridad"] as? String ?: "",
            estado = datos["estado"] as? String ?: "",
            fechaVencimiento = datos["fechaVencimiento"] as? String,
            latitud = (datos["latitud"] as? Number)?.toDouble(),
            longitud = (datos["longitud"] as? Number)?.toDouble(),
            descripcionUbicacion = datos["descripcionUbicacion"] as? String,
            aviso = datos["aviso"] as? String,
            sincronizado = datos["sincronizado"] as? Boolean ?: true
        )
    }
}

private suspend fun <T> Task<T>.awaitResult(): T =
    suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { resultado ->
            if (continuation.isActive) {
                continuation.resume(resultado)
            }
        }

        addOnFailureListener { error ->
            if (continuation.isActive) {
                continuation.resumeWithException(error)
            }
        }

        addOnCanceledListener {
            continuation.cancel()
        }
    }
