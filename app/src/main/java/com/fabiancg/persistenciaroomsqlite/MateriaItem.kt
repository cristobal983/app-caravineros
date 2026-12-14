package com.fabiancg.persistenciaroomsqlite

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "materias")
data class MateriaItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val codigo: String,
    val nombre: String,
    val seccion: String = "Sección 004D",
    val fechasEvaluacion: String = "Por definir",
    val descripcion: String,
    val docenteId: Int = 0,
    val docenteAutor: String,
    val fechaCreacion: String
)
