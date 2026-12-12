package com.fabiancg.persistenciaroomsqlite

import com.fabiancg.persistenciaroomsqlite.logic.AsistenteIALogic
import com.fabiancg.persistenciaroomsqlite.logic.ContextoAsistente
import com.fabiancg.persistenciaroomsqlite.logic.InfoMateria
import com.fabiancg.persistenciaroomsqlite.logic.InfoMaterial
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Pruebas unitarias de respuestas del asistente
class AsistenteIALogicTest {

    private val contextoDocente = ContextoAsistente(
        nombreUsuario = "Carlos Gomez",
        rolUsuario = "Docente",
        totalDocumentos = 5,
        alertasSinLeer = 2,
        totalRetroalimentaciones = 3,
        ultimoDocumento = "Rubrica Tiro Policial 2026.pdf",
        ultimaEvaluacion = "Instruccion Policial"
    )

    private val contextoAlumno = ContextoAsistente(
        nombreUsuario = "Juan Perez",
        rolUsuario = "Alumno",
        totalDocumentos = 3,
        alertasSinLeer = 0,
        totalRetroalimentaciones = 1,
        ultimoDocumento = "Manual de Procedimientos.docx",
        ultimaEvaluacion = "Tiro Policial"
    )

    @Test
    fun consultaVacia_retornaMensajeDeAyuda() {
        val respuesta = AsistenteIALogic.generarRespuesta("", contextoAlumno)
        assertEquals("Escribe una consulta para poder ayudarte.", respuesta)

        val respuestaEspacios = AsistenteIALogic.generarRespuesta("    ", contextoAlumno)
        assertEquals("Escribe una consulta para poder ayudarte.", respuestaEspacios)
    }

    @Test
    fun saludo_incluyeNombreYRolDelUsuario() {
        val respuesta = AsistenteIALogic.generarRespuesta("hola buenas tardes", contextoDocente)
        assertTrue(respuesta.contains("Carlos Gomez"))
        assertTrue(respuesta.contains("Docente"))
        assertTrue(respuesta.contains("alertas"))
    }

    @Test
    fun consultaAlertas_conAlertasPendientes_informaCantidad() {
        val respuesta = AsistenteIALogic.generarRespuesta("tengo alguna alerta pendiente?", contextoDocente)
        assertTrue(respuesta.contains("2 alerta(s) sin leer"))
    }

    @Test
    fun consultaAlertas_sinAlertas_informaQueNoHayPendientes() {
        val respuesta = AsistenteIALogic.generarRespuesta("revisar mis alertas", contextoAlumno)
        assertTrue(respuesta.contains("No tienes alertas pendientes por leer"))
    }

    @Test
    fun consultaDocumentos_docenteTienePermisosDeGestion() {
        val respuesta = AsistenteIALogic.generarRespuesta("como puedo subir una rubrica en pdf?", contextoDocente)
        assertTrue(respuesta.contains("Como Docente puedes subir y eliminar documentos"))
        assertTrue(respuesta.contains("Rubrica Tiro Policial 2026.pdf"))
    }

    @Test
    fun consultaDocumentos_alumnoSoloLectura() {
        val respuesta = AsistenteIALogic.generarRespuesta("como veo los documentos?", contextoAlumno)
        assertTrue(respuesta.contains("Como Alumno puedes abrir y revisar todos los PDF o Word"))
        assertTrue(respuesta.contains("Manual de Procedimientos.docx"))
    }

    @Test
    fun consultaEvaluacionesYRetroalimentacion_muestraContextoCorrecto() {
        val respuesta = AsistenteIALogic.generarRespuesta("que notas o retroalimentacion tengo?", contextoAlumno)
        assertTrue(respuesta.contains("Tiro Policial"))
        assertTrue(respuesta.contains("retroalimentacion"))
        assertTrue(respuesta.contains("4.0"))
    }

    @Test
    fun consultaConTildes_reconoceRubricasYComunicados() {
        val ctx = contextoDocente.copy(
            totalComunicados = 3,
            ultimoComunicado = "Formacion matinal",
            proximoFeriado = "Navidad (2026-12-25)"
        )
        val respRubrica = AsistenteIALogic.generarRespuesta("¿Dónde están las rúbricas?", ctx)
        assertTrue(respRubrica.contains("Rubrica Tiro Policial 2026.pdf"))

        val respComunicado = AsistenteIALogic.generarRespuesta("¿Qué comunicados hay en el servidor?", ctx)
        assertTrue(respComunicado.contains("3 comunicado(s)"))
        assertTrue(respComunicado.contains("Formacion matinal"))

        val respFeriado = AsistenteIALogic.generarRespuesta("¿Cuál es el próximo feriado?", ctx)
        assertTrue(respFeriado.contains("Navidad (2026-12-25)"))
    }

    @Test
    fun modeloUsuario_valoresPorDefectoCorrectos() {
        val usuario = Usuario(
            rut = "12345678-9",
            nombre = "Aspirante Prueba",
            email = "aspirante@esfocar.cl",
            contrasena = "clave123",
            fechaRegistro = "2026-11-27"
        )

        assertEquals("Alumno", usuario.rol)
        assertEquals("Aspirante a Carabinero", usuario.escalafon)
        assertNotNull(usuario.email)
        assertEquals("12345678-9", usuario.rut)
    }

    @Test
    fun consultaMateriaYMaterial_respondeConApuntesReales() {
        val materias = listOf(InfoMateria(1, "DER201", "Derecho Penal", "Normas y delitos"))
        val materiales = listOf(
            InfoMaterial(1, 1, "Derecho Penal", "Principio de Legalidad", "Apuntes", "Nadie puede ser sancionado sin ley previa vigente.")
        )
        val ctx = contextoAlumno.copy(materias = materias, materialesEstudio = materiales)

        val resp = AsistenteIALogic.generarRespuesta("Explicame Derecho Penal", ctx)
        assertTrue(resp.contains("DER201"))
        assertTrue(resp.contains("Principio de Legalidad"))
    }

    @Test
    fun generarFormularioEstudio_creaPreguntasConCuatroAlternativas() {
        val materias = listOf(InfoMateria(1, "DSY1105", "Desarrollo Movil", "Apps Android en Kotlin"))
        val materiales = listOf(
            InfoMaterial(1, 1, "Desarrollo Movil", "Persistencia Room", "Clase", "Room utiliza entidades y DAOs sobre SQLite local.")
        )
        val preguntas = AsistenteIALogic.generarFormularioEstudio(1, materias, materiales, cantidad = 4)

        assertEquals(4, preguntas.size)
        preguntas.forEach { p ->
            assertEquals(4, p.alternativas.size)
            assertTrue(p.indiceCorrecto in 0..3)
        }
    }
}
