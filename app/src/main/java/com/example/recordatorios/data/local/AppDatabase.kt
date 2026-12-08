package com.example.recordatorios.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Base de datos principal de la aplicacion construida con Room
@Database(
    entities = [RecordatorioEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Convertidores::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recordatorioDao(): RecordatorioDao
}

private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE recordatorios_nueva (
                id INTEGER NOT NULL,
                remote_id TEXT,
                titulo TEXT NOT NULL,
                descripcion TEXT,
                categoria TEXT NOT NULL,
                prioridad TEXT NOT NULL,
                estado TEXT NOT NULL,
                fecha_creacion INTEGER NOT NULL,
                sync_status TEXT NOT NULL,
                usuarioUid TEXT NOT NULL,
                eliminado INTEGER NOT NULL,
                PRIMARY KEY(id, usuarioUid)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO recordatorios_nueva (
                id, remote_id, titulo, descripcion, categoria, prioridad,
                estado, fecha_creacion, sync_status, usuarioUid, eliminado
            )
            SELECT
                id, remote_id, titulo, descripcion, categoria, prioridad,
                estado, fecha_creacion, sync_status, '',
                CASE WHEN sync_status = 'PENDING_DELETE' THEN 1 ELSE 0 END
            FROM recordatorios
            """.trimIndent()
        )

        db.execSQL("DROP TABLE recordatorios")
        db.execSQL(
            "ALTER TABLE recordatorios_nueva RENAME TO recordatorios"
        )
    }
}

// Fabrica singleton para crear y reutilizar la base de datos
fun crearBase(context: Context): AppDatabase =
    Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "recordatorios.db"
    )
        .addMigrations(MIGRATION_1_2)
        .build()
