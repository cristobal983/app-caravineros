package com.fabiancg.persistenciaroomsqlite

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(usuario: Usuario): Long

    @Update
    suspend fun actualizar(usuario: Usuario): Int

    @Query(
        "SELECT * FROM usuarios " +
            "WHERE (LOWER(email) = LOWER(:login) " +
            "OR rut = :login " +
            "OR UPPER(REPLACE(REPLACE(rut, '.', ''), '-', '')) = UPPER(REPLACE(REPLACE(:login, '.', ''), '-', ''))) " +
            "AND contrasena = :clave LIMIT 1"
    )
    suspend fun iniciarSesion(login: String, clave: String): Usuario?

    @Query(
        "SELECT * FROM usuarios " +
            "WHERE UPPER(REPLACE(REPLACE(rut, '.', ''), '-', '')) = UPPER(REPLACE(REPLACE(:rut, '.', ''), '-', '')) " +
            "LIMIT 1"
    )
    suspend fun buscarPorRutNormalizado(rut: String): Usuario?

    @Query("SELECT * FROM usuarios WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun buscarPorEmail(email: String): Usuario?

    @Query("SELECT * FROM usuarios WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Int): Usuario?

    @Query("DELETE FROM usuarios WHERE id = :id")
    suspend fun eliminarPorId(id: Int): Int

    @Query("SELECT COUNT(*) FROM usuarios")
    suspend fun contarUsuarios(): Int

    @Query("SELECT * FROM usuarios ORDER BY id DESC")
    fun obtenerTodosLosUsuarios(): Flow<List<Usuario>>

    @Query("SELECT * FROM usuarios WHERE rol = :rol ORDER BY id DESC")
    fun obtenerUsuariosPorRol(rol: String): Flow<List<Usuario>>
}
