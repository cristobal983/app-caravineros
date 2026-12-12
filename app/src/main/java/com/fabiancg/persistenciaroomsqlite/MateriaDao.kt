package com.fabiancg.persistenciaroomsqlite

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MateriaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(materia: MateriaItem): Long

    @Query("SELECT * FROM materias ORDER BY id DESC")
    fun obtenerTodas(): Flow<List<MateriaItem>>

    @Query("DELETE FROM materias WHERE id = :id")
    suspend fun eliminarPorId(id: Int)
}
