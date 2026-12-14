package com.fabiancg.persistenciaroomsqlite

import com.fabiancg.persistenciaroomsqlite.logic.ValidadorRegistro
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

// DAO simulado en memoria para pruebas unitarias sin base de datos
class FakeUsuarioDao : UsuarioDao {

    val usuarios = mutableListOf<Usuario>()
    var llamadasInsertar = 0
    var llamadasLogin = 0

    override suspend fun insertar(usuario: Usuario): Long {
        if (buscarPorRutNormalizado(usuario.rut) != null) {
            throw IllegalStateException("Este RUT ya está utilizado.")
        }
        if (buscarPorEmail(usuario.email) != null) {
            throw IllegalStateException("Este correo ya está utilizado.")
        }
        llamadasInsertar++
        val nuevoId = (usuarios.maxOfOrNull { it.id } ?: 0) + 1
        val usuarioConId = usuario.copy(id = nuevoId)
        usuarios.add(usuarioConId)
        return nuevoId.toLong()
    }

    override suspend fun actualizar(usuario: Usuario): Int {
        val indice = usuarios.indexOfFirst { it.id == usuario.id }
        return if (indice >= 0) {
            usuarios[indice] = usuario
            1
        } else 0
    }

    override suspend fun iniciarSesion(login: String, clave: String): Usuario? {
        llamadasLogin++
        val normLogin = ValidadorRegistro.normalizarRut(login)
        return usuarios.firstOrNull {
            (it.email.equals(login, ignoreCase = true) ||
                it.rut == login ||
                ValidadorRegistro.normalizarRut(it.rut) == normLogin) &&
                it.contrasena == clave
        }
    }

    override suspend fun buscarPorRutNormalizado(rut: String): Usuario? {
        val norm = ValidadorRegistro.normalizarRut(rut)
        return usuarios.firstOrNull { ValidadorRegistro.normalizarRut(it.rut) == norm }
    }

    override suspend fun buscarPorEmail(email: String): Usuario? {
        return usuarios.firstOrNull { it.email.equals(email, ignoreCase = true) }
    }

    override suspend fun obtenerPorId(id: Int): Usuario? {
        return usuarios.firstOrNull { it.id == id }
    }

    override suspend fun eliminarPorId(id: Int): Int {
        val antes = usuarios.size
        usuarios.removeAll { it.id == id }
        return antes - usuarios.size
    }

    override suspend fun contarUsuarios(): Int = usuarios.size

    override fun obtenerTodosLosUsuarios(): Flow<List<Usuario>> = flowOf(usuarios.toList())

    override fun obtenerUsuariosPorRol(rol: String): Flow<List<Usuario>> =
        flowOf(usuarios.filter { it.rol == rol })
}
