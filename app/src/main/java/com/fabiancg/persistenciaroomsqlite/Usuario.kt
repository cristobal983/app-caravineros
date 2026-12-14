package com.fabiancg.persistenciaroomsqlite

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "usuarios",
    indices = [
        Index(value = ["email"], unique = true),
        Index(value = ["rut"], unique = true)
    ]
)
data class Usuario(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val rut: String,
    val nombre: String,
    val email: String,
    val contrasena: String,
    val rol: String = "Alumno", // "Docente" o "Alumno"
    val escalafon: String = "Aspirante a Carabinero",
    val fechaRegistro: String,
    val fotoPerfil: String? = null,
    val codigoVerificador: String = ""
)
