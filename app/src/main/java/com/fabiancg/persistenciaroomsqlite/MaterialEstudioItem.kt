package com.fabiancg.persistenciaroomsqlite

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "material_estudio")
data class MaterialEstudioItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val materiaId: Int,
    val materiaNombre: String,
    val titulo: String,
    val tipo: String, // "Clase", "Apuntes", "Guia", "Resumen"
    val contenido: String,
    val rutaArchivo: String? = null,
    val nombreArchivo: String? = null,
    val docenteAutor: String,
    val fechaCarga: String
)
