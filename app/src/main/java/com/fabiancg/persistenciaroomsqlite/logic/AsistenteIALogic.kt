package com.fabiancg.persistenciaroomsqlite.logic

import java.text.Normalizer
import java.util.Locale

data class InfoMateria(
    val id: Int,
    val codigo: String,
    val nombre: String,
    val descripcion: String = ""
)

data class InfoMaterial(
    val id: Int,
    val materiaId: Int,
    val materiaNombre: String,
    val titulo: String,
    val tipo: String,
    val contenido: String
)

data class PreguntaAlternativa(
    val id: Int,
    val materia: String,
    val enunciado: String,
    val alternativas: List<String>,
    val indiceCorrecto: Int,
    val explicacion: String
)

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
    val proximoFeriado: String? = null,
    val materias: List<InfoMateria> = emptyList(),
    val materialesEstudio: List<InfoMaterial> = emptyList()
)

// Motor de respuestas y generador de formularios de estudio ESFOCAR
object AsistenteIALogic {

    fun generarRespuesta(consulta: String, ctx: ContextoAsistente): String {
        val texto = normalizar(consulta)
        if (texto.isBlank()) {
            return "Escribe una consulta para poder ayudarte."
        }

        // 1. Buscar si pregunta por una materia especifica cargada por el docente
        val materiaCoincidente = ctx.materias.firstOrNull { mat ->
            val nom = normalizar(mat.nombre)
            val cod = normalizar(mat.codigo)
            (cod.isNotBlank() && texto.contains(cod)) ||
                (nom.isNotBlank() && (texto.contains(nom) || contienePalabrasClave(texto, nom)))
        }
        if (materiaCoincidente != null && !contieneAlguno(texto, "formulario", "quiz", "cuestionario", "alternativa")) {
            val mats = ctx.materialesEstudio.filter { it.materiaId == materiaCoincidente.id }
            val resumenMats = if (mats.isEmpty()) {
                "Aun no tiene material cargado."
            } else {
                mats.take(4).joinToString("\n") { "- [${it.tipo}] ${it.titulo}: ${it.contenido.take(110)}" }
            }
            val desc = if (materiaCoincidente.descripcion.isNotBlank()) " (${materiaCoincidente.descripcion})" else ""
            return "Ramo ${materiaCoincidente.codigo} - ${materiaCoincidente.nombre}$desc.\n" +
                "Material disponible (${mats.size}):\n$resumenMats\n" +
                "Puedes ir a la pestana 'Formulario de Estudio' arriba para practicar preguntas con alternativas sobre este ramo."
        }

        // 2. Buscar coincidencias directas dentro de todo el material de estudio
        val materialesRelacionados = buscarMaterialRelevante(texto, ctx.materialesEstudio)
        if (materialesRelacionados.isNotEmpty() && !contieneAlguno(texto, "alerta", "feriado", "comunicado", "formulario", "quiz")) {
            val principal = materialesRelacionados.first()
            val extras = if (materialesRelacionados.size > 1) {
                "\nOtros apuntes relacionados: " + materialesRelacionados.drop(1).take(2).joinToString(", ") { it.titulo }
            } else ""
            return "Segun el material '${principal.titulo}' del ramo ${principal.materiaNombre} (${principal.tipo}):\n" +
                "${principal.contenido}$extras"
        }

        return when {
            contieneAlguno(texto, "hola", "buenas", "saludos", "buenos dias", "buenas tardes", "buenas noches") -> {
                "Hola ${ctx.nombreUsuario} (${ctx.rolUsuario}). Tengo acceso a ${ctx.materias.size} ramo(s), " +
                    "${ctx.materialesEstudio.size} material(es) de estudio, ${ctx.totalDocumentos} documento(s) " +
                    "y ${ctx.alertasSinLeer} alerta(s) sin leer. Preguntame sobre alertas, materias, rubricas o genera un formulario con alternativas."
            }

            contieneAlguno(texto, "formulario", "quiz", "cuestionario", "alternativa", "practicar", "estudiar") -> {
                val ramosTxt = if (ctx.materias.isNotEmpty()) {
                    " Ramos disponibles: ${ctx.materias.joinToString(", ") { "${it.codigo} ${it.nombre}" }}."
                } else ""
                "Puedes crear un Formulario de Estudio con preguntas de alternativas (A, B, C, D) en la pestana superior " +
                    "'Formulario de Estudio'.$ramosTxt Selecciona un ramo y la cantidad de preguntas para evaluarte."
            }

            contieneAlguno(texto, "materia", "ramo", "asignatura", "curso", "clase", "apunte") -> {
                if (ctx.materias.isEmpty()) {
                    "Aun no hay ramos creados. Un docente puede agregarlos desde la seccion Materias junto con sus apuntes y guias."
                } else {
                    val listado = ctx.materias.take(5).joinToString("\n") { m ->
                        val cant = ctx.materialesEstudio.count { it.materiaId == m.id }
                        "- ${m.codigo}: ${m.nombre} ($cant material/es)"
                    }
                    "Ramos registrados (${ctx.materias.size}):\n$listado\n" +
                        "Preguntame por cualquiera de ellos o genera un formulario de estudio."
                }
            }

            contieneAlguno(texto, "alerta", "aviso", "notificacion", "pendiente") -> {
                if (ctx.alertasSinLeer == 0) {
                    val ref = ctx.ultimaAlerta?.let { " Ultimo aviso: '$it'." } ?: ""
                    "No tienes alertas pendientes por leer.$ref Cada vez que un docente suba material, un documento " +
                        "o publique la retroalimentacion de una prueba, aparecera una alerta automatica."
                } else {
                    val ref = ctx.ultimaAlerta?.let { " Mas reciente: '$it'." } ?: ""
                    "Tienes ${ctx.alertasSinLeer} alerta(s) sin leer en la campana superior.$ref " +
                        "Recuerda que las alertas llegan tanto a docentes como a alumnos."
                }
            }

            contieneAlguno(texto, "documento", "rubrica", "archivo", "pdf", "word") -> {
                val detalleUltimo = ctx.ultimoDocumento?.let { " El ultimo archivo cargado es '$it'." } ?: ""
                val lista = if (ctx.documentosRecientes.size > 1) {
                    " Recientes: ${ctx.documentosRecientes.take(3).joinToString(", ")}."
                } else ""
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
                } else ""
                "La seccion Comunicados Institucionales se conecta al microservicio propio en Spring Boot " +
                    "(endpoint /api/comunicados en Render + PostgreSQL Neon).$detalleCom Permite listar, publicar y eliminar avisos oficiales."
            }

            contieneAlguno(texto, "perfil", "foto", "rut", "clave", "contrasena", "sesion") -> {
                "En la pestana Mi Perfil puedes revisar tu RUT (${ctx.rolUsuario}), actualizar tus datos o cambiar " +
                    "tu foto de perfil local, y cerrar sesion de forma segura."
            }

            contieneAlguno(texto, "mvvm", "room", "sqlite", "retrofit", "compose", "kotlin", "arquitectura", "apk", "unitaria") -> {
                "La app ESFOCAR usa Kotlin + Jetpack Compose (Material 3), Room SQLite offline-first para datos locales, " +
                    "Retrofit para APIs externas y el microservicio Spring Boot en Render + Neon PostgreSQL, ademas de pruebas JUnit 4 y APK release firmado."
            }

            contieneAlguno(texto, "ayuda", "que puedes hacer", "opciones", "menu", "comandos") -> {
                "Puedo ayudarte con:\n" +
                    "- Responder dudas sobre cualquier ramo y material de estudio cargado\n" +
                    "- Generar formularios con preguntas de alternativas (pestana Formulario de Estudio)\n" +
                    "- Resumen de alertas, documentos, notas y retroalimentaciones\n" +
                    "- Proximos feriados nacionales y comunicados Spring Boot"
            }

            else -> {
                val resumenMat = if (ctx.materialesEstudio.isNotEmpty()) {
                    " Tengo acceso a ${ctx.materialesEstudio.size} apunte(s) en ${ctx.materias.size} ramo(s)."
                } else ""
                "Sobre '$consulta': actualmente la app cuenta con ${ctx.totalDocumentos} documento(s), " +
                    "${ctx.totalRetroalimentaciones} retroalimentacion(es) y ${ctx.alertasSinLeer} alerta(s) sin leer.$resumenMat " +
                    "Puedes preguntarme por un ramo especifico, un concepto de estudio o usar la pestana 'Formulario de Estudio' para practicar con alternativas."
            }
        }
    }

    fun generarFormularioEstudio(
        materiaIdSeleccionada: Int?,
        materias: List<InfoMateria>,
        materiales: List<InfoMaterial>,
        cantidad: Int = 5
    ): List<PreguntaAlternativa> {
        val filtrados = if (materiaIdSeleccionada == null) {
            materiales
        } else {
            materiales.filter { it.materiaId == materiaIdSeleccionada }
        }

        val preguntasGeneradas = mutableListOf<PreguntaAlternativa>()
        var idCounter = 1

        // 1. Generar preguntas dinamicas a partir del material real cargado por el docente
        for (mat in filtrados) {
            val preguntaContenido = crearPreguntaDesdeMaterial(idCounter, mat, filtrados)
            if (preguntaContenido != null) {
                preguntasGeneradas.add(preguntaContenido)
                idCounter++
            }
            val preguntaIdentificacion = crearPreguntaIdentificacion(idCounter, mat, materias, filtrados)
            if (preguntaIdentificacion != null) {
                preguntasGeneradas.add(preguntaIdentificacion)
                idCounter++
            }
        }

        // 2. Generar preguntas desde la descripcion de cada materia si corresponde
        val materiasObjetivo = if (materiaIdSeleccionada == null) materias else materias.filter { it.id == materiaIdSeleccionada }
        for (m in materiasObjetivo) {
            if (m.descripcion.isNotBlank()) {
                val distractores = listOf(
                    "Gestion exclusiva de configuracion del sistema operativo Android",
                    "Administracion de servidores fisicos sin conexion a la asignatura",
                    "Evaluacion fisica matinal sin contenido teorico"
                )
                val opciones = (listOf(m.descripcion) + distractores).shuffled()
                preguntasGeneradas.add(
                    PreguntaAlternativa(
                        id = idCounter++,
                        materia = "${m.codigo} - ${m.nombre}",
                        enunciado = "¿Cual es el enfoque principal del ramo ${m.codigo} (${m.nombre})?",
                        alternativas = opciones,
                        indiceCorrecto = opciones.indexOf(m.descripcion),
                        explicacion = "Segun el programa del ramo ${m.nombre}: ${m.descripcion}."
                    )
                )
            }
        }

        // 3. Completar con banco de preguntas academicas ESFOCAR / DSY1105 si faltan para llegar a la cantidad
        val bancoBase = bancoPreguntasEsfocar()
        val mezcladas = (preguntasGeneradas.shuffled() + bancoBase.shuffled())
            .distinctBy { it.enunciado }
            .take(cantidad.coerceIn(1, 10))

        return mezcladas.mapIndexed { idx, p -> p.copy(id = idx + 1) }
    }

    private fun crearPreguntaDesdeMaterial(
        id: Int,
        mat: InfoMaterial,
        todosMateriales: List<InfoMaterial>
    ): PreguntaAlternativa? {
        val oracion = mat.contenido
            .split(Regex("[.\\n]+"))
            .map { it.trim() }
            .firstOrNull { it.length >= 18 }
            ?: mat.contenido.trim()

        if (oracion.isBlank()) return null

        val palabrasLargas = oracion
            .split(Regex("\\s+"))
            .map { it.trim(',', ';', ':', '.', '(', ')', '"') }
            .filter { it.length >= 5 }

        val palabraClave = palabrasLargas.maxByOrNull { it.length }
        if (palabraClave != null && oracion.contains(palabraClave)) {
            val enunciadoOculto = oracion.replaceFirst(palabraClave, "________")
            val distractoresPool = todosMateriales
                .flatMap { it.contenido.split(Regex("\\s+")) }
                .map { it.trim(',', ';', ':', '.', '(', ')', '"') }
                .filter { it.length >= 5 && !it.equals(palabraClave, ignoreCase = true) }
                .distinct()
                .shuffled()
                .take(3)
                .toMutableList()

            val respaldo = listOf("protocolo", "reglamento", "evaluacion", "servicio", "arquitectura")
            for (r in respaldo) {
                if (distractoresPool.size >= 3) break
                if (!r.equals(palabraClave, ignoreCase = true) && !distractoresPool.contains(r)) {
                    distractoresPool.add(r)
                }
            }

            val opciones = (listOf(palabraClave) + distractoresPool.take(3)).shuffled()
            return PreguntaAlternativa(
                id = id,
                materia = mat.materiaNombre,
                enunciado = "Completa el concepto clave de '${mat.titulo}' (${mat.materiaNombre}):\n\"$enunciadoOculto\"",
                alternativas = opciones,
                indiceCorrecto = opciones.indexOf(palabraClave),
                explicacion = "En '${mat.titulo}' se indica exactamente: \"$oracion\"."
            )
        }

        return null
    }

    private fun crearPreguntaIdentificacion(
        id: Int,
        mat: InfoMaterial,
        materias: List<InfoMateria>,
        todosMateriales: List<InfoMaterial>
    ): PreguntaAlternativa? {
        val resumenCorto = mat.contenido.take(90).trim()
        if (resumenCorto.isBlank()) return null

        val distractoresTitulos = todosMateriales
            .filter { it.id != mat.id }
            .map { it.titulo }
            .distinct()
            .shuffled()
            .take(3)
            .toMutableList()

        val nombresMaterias = materias.map { "Introduccion a ${it.nombre}" }
        val respaldo = nombresMaterias + listOf(
            "Guia de Mantenimiento Hardware",
            "Manual de Contabilidad General",
            "Reglamento de Transito Urbano"
        )
        for (r in respaldo) {
            if (distractoresTitulos.size >= 3) break
            if (!r.equals(mat.titulo, ignoreCase = true) && !distractoresTitulos.contains(r)) {
                distractoresTitulos.add(r)
            }
        }

        val opciones = (listOf(mat.titulo) + distractoresTitulos.take(3)).shuffled()
        return PreguntaAlternativa(
            id = id,
            materia = mat.materiaNombre,
            enunciado = "¿A que material del ramo ${mat.materiaNombre} corresponde el siguiente extracto?\n\"$resumenCorto...\"",
            alternativas = opciones,
            indiceCorrecto = opciones.indexOf(mat.titulo),
            explicacion = "El extracto pertenece al material '${mat.titulo}' (${mat.tipo}) de ${mat.materiaNombre}."
        )
    }

    private fun buscarMaterialRelevante(textoNormalizado: String, materiales: List<InfoMaterial>): List<InfoMaterial> {
        val palabras = textoNormalizado
            .split(Regex("\\s+"))
            .map { it.trim('?', '!', ',', '.', ':') }
            .filter { it.length >= 4 && it !in setOf("como", "para", "cual", "sobre", "tengo", "donde", "quiero", "puedes", "explica", "dime") }

        if (palabras.isEmpty()) return emptyList()

        return materiales
            .map { mat ->
                val haystack = normalizar("${mat.materiaNombre} ${mat.titulo} ${mat.contenido}")
                val puntaje = palabras.count { haystack.contains(it) }
                mat to puntaje
            }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }
    }

    private fun contienePalabrasClave(texto: String, objetivo: String): Boolean {
        val palabras = objetivo.split(Regex("\\s+")).filter { it.length >= 4 }
        return palabras.any { texto.contains(it) }
    }

    private fun bancoPreguntasEsfocar(): List<PreguntaAlternativa> = listOf(
        PreguntaAlternativa(
            id = 101,
            materia = "Formacion Academica ESFOCAR",
            enunciado = "En la escala de evaluacion institucional (1.0 a 7.0), ¿cual es la nota minima de aprobacion?",
            alternativas = listOf("4.0", "3.5", "4.5", "5.0"),
            indiceCorrecto = 0,
            explicacion = "La escala chilena evalua de 1.0 a 7.0 con nota minima de aprobacion 4.0."
        ),
        PreguntaAlternativa(
            id = 102,
            materia = "DSY1105 - Arquitectura Movil",
            enunciado = "¿Que biblioteca permite persistir datos localmente en SQLite usando entidades y DAOs en Android?",
            alternativas = listOf("Room", "Retrofit", "Glide", "OkHttp"),
            indiceCorrecto = 0,
            explicacion = "Room es la capa de abstraccion sobre SQLite que utiliza @Entity, @Dao y @Database."
        ),
        PreguntaAlternativa(
            id = 103,
            materia = "DSY1105 - Consumo de APIs",
            enunciado = "¿Cual es el rol de Retrofit dentro de una aplicacion Android conectada a Spring Boot?",
            alternativas = listOf(
                "Convertir endpoints HTTP REST en interfaces Kotlin con corrutinas",
                "Crear tablas locales dentro del archivo personas.db",
                "Firmar digitalmente el archivo APK en modo release",
                "Generar disenos visuales con Material Design 3"
            ),
            indiceCorrecto = 0,
            explicacion = "Retrofit gestiona las peticiones HTTP (@GET, @POST, @DELETE) y convierte JSON con Gson."
        ),
        PreguntaAlternativa(
            id = 104,
            materia = "DSY1105 - Pruebas Unitarias",
            enunciado = "¿Para que se utiliza un Fake DAO en las pruebas unitarias locales de src/test/?",
            alternativas = listOf(
                "Para simular el acceso a datos en memoria sin requerir emulador ni SQLite real",
                "Para desplegar el microservicio Spring Boot en Render",
                "Para solicitar permisos de notificaciones en Android 13",
                "Para compilar el certificado RSA del keystore"
            ),
            indiceCorrecto = 0,
            explicacion = "Un Fake DAO implementa la interfaz del DAO en memoria y aisla la logica usando el patron AAA."
        ),
        PreguntaAlternativa(
            id = 105,
            materia = "Gestion Institucional ESFOCAR",
            enunciado = "¿Cuando se genera una alerta automatica para Docentes y Alumnos dentro de la aplicacion?",
            alternativas = listOf(
                "Al subir un documento/material o publicar la retroalimentacion de una prueba",
                "Unicamente al cambiar la foto de perfil local",
                "Solo al consultar los feriados nacionales en Nager.Date",
                "Exclusivamente al cerrar sesion en Mi Perfil"
            ),
            indiceCorrecto = 0,
            explicacion = "Tanto la subida de archivos/material docente como la publicacion de retroalimentacion disparan alertas."
        )
    )

    private fun normalizar(texto: String): String {
        val sinTildes = Normalizer.normalize(texto.trim().lowercase(Locale.getDefault()), Normalizer.Form.NFD)
        return sinTildes.replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
    }

    private fun contieneAlguno(texto: String, vararg palabras: String): Boolean {
        return palabras.any { texto.contains(it) }
    }
}
