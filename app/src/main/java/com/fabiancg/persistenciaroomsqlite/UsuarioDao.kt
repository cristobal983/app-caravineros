package com.fabiancg.persistenciaroomsqlite

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO para la tabla "usuarios" en SQLite.
 * Permite:
 * 1. Registrar usuarios (Insert)
 * 2. Iniciar sesión (Select con email/RUT y contraseña)
 * 3. Editar datos de usuario (Update)
 * 4. Eliminar usuarios (Delete) en Modo Admin
 */
@Dao
interface UsuarioDao {

    // Registrar nuevo usuario
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(usuario: Usuario): Long

    // Editar / Actualizar datos del usuario existente
    @Update
    suspend fun actualizar(usuario: Usuario): Int

    // Iniciar sesión (acepta correo o RUT con/sin puntos y guion)
    @Query(
        "SELECT * FROM usuarios " +
            "WHERE (email = :login " +
            "OR rut = :login " +
            "OR UPPER(REPLACE(REPLACE(rut, '.', ''), '-', '')) = UPPER(REPLACE(REPLACE(:login, '.', ''), '-', ''))) " +
            "AND contrasena = :clave LIMIT 1"
    )
    suspend fun iniciarSesion(login: String, clave: String): Usuario?

    // Buscar por ID
    @Query("SELECT * FROM usuarios WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Int): Usuario?

    // Eliminar usuario por ID (exclusivo para Modo Admin)
    @Query("DELETE FROM usuarios WHERE id = :id")
    suspend fun eliminarPorId(id: Int): Int

    // Contar usuarios registrados
    @Query("SELECT COUNT(*) FROM usuarios")
    suspend fun contarUsuarios(): Int

    // Obtener todos los usuarios registrados en SQLite
    @Query("SELECT * FROM usuarios ORDER BY id DESC")
    fun obtenerTodosLosUsuarios(): Flow<List<Usuario>>

    // Obtener usuarios filtrados por rol ("Docente" o "Alumno")
    @Query("SELECT * FROM usuarios WHERE rol = :rol ORDER BY id DESC")
    fun obtenerUsuariosPorRol(rol: String): Flow<List<Usuario>>
}
