package com.fabiancg.persistenciaroomsqlite

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MaterialEstudioDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(material: MaterialEstudioItem): Long

    @Query("SELECT * FROM material_estudio WHERE materiaId = :materiaId ORDER BY id DESC")
    fun obtenerPorMateria(materiaId: Int): Flow<List<MaterialEstudioItem>>

    @Query("SELECT * FROM material_estudio ORDER BY id DESC")
    fun obtenerTodos(): Flow<List<MaterialEstudioItem>>

    @Query("DELETE FROM material_estudio WHERE id = :id")
    suspend fun eliminarPorId(id: Int)

    @Query("DELETE FROM material_estudio WHERE materiaId = :materiaId")
    suspend fun eliminarPorMateria(materiaId: Int)
}
