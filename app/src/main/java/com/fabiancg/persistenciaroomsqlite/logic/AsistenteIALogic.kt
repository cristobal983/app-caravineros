package com.fabiancg.persistenciaroomsqlite.logic

import java.text.Normalizer
import java.util.Locale

data class ContextoAsistente(
    val nombreUsuario: String = "Usuario",
    val rolUsuario: String = "Alumno",
    val totalDocumentos: Int = 0,
    val alertasSinLeer: Int = 0,
    val totalRetroalimentaciones: Int = 0,
    val ultimoDocumento: String? = null,
    val ultimaEvaluacion: String? = null,
    val ultimaAlerta: String? = null,
    val documentosRecientes: List<String> = emptyList(),
    val promedioNotas: Double? = null,
    val totalComunicados: Int = 0,
    val ultimoComunicado: String? = null,
    val proximoFeriado: String? = null
)

// Motor de respuestas del asistente academico ESFOCAR
object AsistenteIALogic {

    fun generarRespuesta(consulta: String, ctx: ContextoAsistente): String {
        val texto = normalizar(consulta)
        if (texto.isBlank()) {
            return "Escribe una consulta para poder ayudarte."
        }

        return when {
            contieneAlguno(texto, "hola", "buenas", "saludos", "buenos dias", "buenas tardes", "buenas noches") -> {
                "Hola ${ctx.nombreUsuario} (${ctx.rolUsuario}). Soy el asistente virtual de ESFOCAR. " +
                    "Tienes ${ctx.alertasSinLeer} alerta(s) sin leer y ${ctx.totalDocumentos} documento(s) disponibles. " +
                    "Puedes consultarme sobre rubricas, alertas, retroalimentaciones, notas, feriados o comunicados."
            }

            contieneAlguno(texto, "alerta", "aviso", "notificacion", "pendiente") -> {
                if (ctx.alertasSinLeer == 0) {
                    val ref = ctx.ultimaAlerta?.let { " El ultimo aviso registrado fue: '$it'." } ?: ""
                    "No tienes alertas pendientes por leer.$ref Cada vez que un docente suba un documento " +
                        "o publique la retroalimentacion de una prueba, aparecera una alerta automatica."
                } else {
                    val ref = ctx.ultimaAlerta?.let { " Mas reciente: '$it'." } ?: ""
                    "Tienes ${ctx.alertasSinLeer} alerta(s) sin leer en la campana superior.$ref " +
                        "Recuerda que las alertas llegan tanto a docentes como a alumnos."
                }
            }

            contieneAlguno(texto, "documento", "rubrica", "archivo", "pdf", "word", "material") -> {
                val detalleUltimo = ctx.ultimoDocumento?.let { " El ultimo archivo cargado es '$it'." } ?: ""
                val lista = if (ctx.documentosRecientes.size > 1) {
                    " Recientes: ${ctx.documentosRecientes.take(3).joinToString(", ")}."
                } else {
                    ""
                }
                val permiso = if (ctx.rolUsuario.equals("Docente", ignoreCase = true)) {
                    "Como Docente puedes subir y eliminar documentos desde la pestana Rubricas."
                } else {
                    "Como Alumno puedes abrir y revisar todos los PDF o Word publicados."
                }
                "Hay ${ctx.totalDocumentos} documento(s) guardados en la base de datos local.$detalleUltimo$lista $permiso"
            }

            contieneAlguno(texto, "retroalimentacion", "prueba", "nota", "evaluacion", "calificacion", "promedio", "aprobar") -> {
                val detalleEval = ctx.ultimaEvaluacion?.let { " La mas reciente corresponde a '$it'." } ?: ""
                val detallePromedio = ctx.promedioNotas?.let {
                    val promFormateado = String.format(Locale.US, "%.1f", it)
                    " Promedio registrado: $promFormateado."
                } ?: ""
                "Existen ${ctx.totalRetroalimentaciones} retroalimentacion(es) registradas.$detalleEval$detallePromedio " +
                    "En la escala chilena de 1.0 a 7.0, la nota minima de aprobacion en ESFOCAR es 4.0."
            }

            contieneAlguno(texto, "feriado", "calendario", "festivo") -> {
                val detalleFeriado = ctx.proximoFeriado?.let { " Proximo feriado en Chile: $it." } ?: ""
                "Puedes revisar el calendario oficial de feriados nacionales de Chile en la pestana Feriados, " +
                    "el cual consulta en tiempo real la API publica Nager.Date.$detalleFeriado"
            }

            contieneAlguno(texto, "comunicado", "spring", "servidor", "backend", "render", "neon") -> {
                val detalleCom = if (ctx.totalComunicados > 0) {
                    val ultimo = ctx.ultimoComunicado?.let { " El mas reciente es '$it'." } ?: ""
                    " Actualmente hay ${ctx.totalComunicados} comunicado(s) activos en la nube.$ultimo"
                } else {
                    ""
                }
                "La seccion Comunicados Institucionales se conecta al microservicio propio en Spring Boot " +
                    "(endpoint /api/comunicados en Render + PostgreSQL Neon).$detalleCom Permite listar, publicar y eliminar avisos oficiales."
            }

            contieneAlguno(texto, "perfil", "foto", "rut", "clave", "contrasena", "sesion") -> {
                "En la pestana Mi Perfil puedes revisar tu RUT (${ctx.rolUsuario}), actualizar tus datos o cambiar " +
                    "tu foto de perfil local, y cerrar sesion de forma segura."
            }

            contieneAlguno(texto, "esfocar", "carabinero", "asignatura", "dsy1105", "offline", "room", "sqlite") -> {
                "La app ESFOCAR (DSY1105) funciona con arquitectura Offline-first usando Room SQLite para usuarios, " +
                    "documentos, alertas y retroalimentacion, ademas de conectarse a APIs externas y al microservicio Spring Boot."
            }

            contieneAlguno(texto, "ayuda", "que puedes hacer", "opciones", "menu", "comandos") -> {
                "Puedo ayudarte con:\n" +
                    "- Resumen de alertas y documentos cargados\n" +
                    "- Estado de retroalimentaciones, promedio y escala de notas\n" +
                    "- Guia de permisos entre Docente y Alumno\n" +
                    "- Proximos feriados nacionales y comunicados Spring Boot"
            }

            else -> {
                "Entendi tu consulta sobre '$consulta'. En este momento la app cuenta con " +
                    "${ctx.totalDocumentos} documento(s), ${ctx.totalRetroalimentaciones} retroalimentacion(es) " +
                    "y ${ctx.alertasSinLeer} alerta(s) sin leer. Si buscas algo especifico, prueba preguntando por " +
                    "'documentos', 'alertas', 'retroalimentacion', 'feriados', 'comunicados' o 'perfil'."
            }
        }
    }

    private fun normalizar(texto: String): String {
        val sinTildes = Normalizer.normalize(texto.trim().lowercase(Locale.getDefault()), Normalizer.Form.NFD)
        return sinTildes.replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
    }

    private fun contieneAlguno(texto: String, vararg palabras: String): Boolean {
        return palabras.any { texto.contains(it) }
    }
}
