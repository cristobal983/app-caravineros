package com.fabiancg.persistenciaroomsqlite.logic

import java.text.Normalizer
import java.util.Locale

object ValidadorRegistro {

    // Codigos institucionales entregados por Carabineros para autorizar registro
    private const val CODIGO_CARABINEROS_DOCENTE = "ESFOCAR-DOC-2026"
    private const val CODIGO_CARABINEROS_ALUMNO = "ESFOCAR-ALU-2026"

    fun nombreYApellidoValido(nombreCompleto: String): Boolean {
        val partes = nombreCompleto.trim().split(Regex("\\s+")).filter { it.length >= 2 }
        return partes.size >= 2
    }

    fun normalizarRut(rut: String): String {
        return rut.trim().replace(".", "").replace("-", "").uppercase(Locale.getDefault())
    }

    fun correoGoogleValido(email: String): Boolean {
        val limpio = email.trim().lowercase(Locale.getDefault())
        return Regex("^[a-z0-9._%+-]+@gmail\\.com$").matches(limpio)
    }

    fun generarCorreoGoogle(nombreCompleto: String, rol: String): String {
        val limpio = Normalizer.normalize(nombreCompleto.trim().lowercase(Locale.getDefault()), Normalizer.Form.NFD)
            .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
            .replace("[^a-z0-9 ]".toRegex(), "")
            .trim()
        val partes = limpio.split(Regex("\\s+")).filter { it.isNotBlank() }
        val sufijo = if (rol.equals("Docente", ignoreCase = true)) "docente" else "alumno"
        return when {
            partes.size >= 2 -> "${partes[0]}.${partes[1]}@gmail.com"
            partes.size == 1 && partes[0].length >= 3 -> "${partes[0]}.$sufijo@gmail.com"
            else -> "esfocar.$sufijo@gmail.com"
        }
    }

    fun codigoInstitucionalValido(codigo: String, rol: String): Boolean {
        val limpio = codigo.trim().uppercase(Locale.getDefault())
        return if (rol.equals("Docente", ignoreCase = true)) {
            limpio == CODIGO_CARABINEROS_DOCENTE || limpio == "2026-DOC"
        } else {
            limpio == CODIGO_CARABINEROS_ALUMNO || limpio == "2026-ALU"
        }
    }

    fun generarCodigoVerificador6Digitos(): String {
        return (100000..999999).random().toString()
    }
}
