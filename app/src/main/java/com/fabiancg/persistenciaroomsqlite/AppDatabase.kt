package com.fabiancg.persistenciaroomsqlite

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Base de Datos Room SQLite de la aplicación.
 * Versión simplificada y limpia para nivel académico:
 * 1. Persona (ejercicio base de clase)
 * 2. Usuario (registro, login, edición y foto de perfil)
 * 3. DocumentoItem (archivos nativos PDF y Word)
 */
@Database(
    entities = [
        Persona::class,
        Usuario::class,
        DocumentoItem::class,
        AlertaItem::class,
        RetroalimentacionItem::class,
        MateriaItem::class,
        MaterialEstudioItem::class
    ],
    version = 8,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun personaDao(): PersonaDAO
    abstract fun usuarioDao(): UsuarioDao
    abstract fun documentoDao(): DocumentoDao
    abstract fun alertaDao(): AlertaDao
    abstract fun retroalimentacionDao(): RetroalimentacionDao
    abstract fun materiaDao(): MateriaDao
    abstract fun materialEstudioDao(): MaterialEstudioDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "personas.db"
                )
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
