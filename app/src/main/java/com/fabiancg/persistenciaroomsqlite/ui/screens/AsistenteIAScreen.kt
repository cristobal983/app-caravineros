package com.fabiancg.persistenciaroomsqlite.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fabiancg.persistenciaroomsqlite.AppDatabase
import com.fabiancg.persistenciaroomsqlite.Usuario
import com.fabiancg.persistenciaroomsqlite.api.BackendClient
import com.fabiancg.persistenciaroomsqlite.api.Comunicado
import com.fabiancg.persistenciaroomsqlite.api.RetrofitClient
import com.fabiancg.persistenciaroomsqlite.logic.AsistenteIALogic
import com.fabiancg.persistenciaroomsqlite.logic.ContextoAsistente
import com.fabiancg.persistenciaroomsqlite.logic.InfoMateria
import com.fabiancg.persistenciaroomsqlite.logic.InfoMaterial
import com.fabiancg.persistenciaroomsqlite.logic.PreguntaAlternativa
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class MensajeChat(
    val id: Long,
    val texto: String,
    val esUsuario: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsistenteIAScreen(usuarioActivo: Usuario?) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context) }

    val documentos by db.documentoDao().obtenerTodos().collectAsState(initial = emptyList())
    val alertas by db.alertaDao().obtenerTodas().collectAsState(initial = emptyList())
    val alertasNoLeidas by db.alertaDao().contarNoLeidas().collectAsState(initial = 0)
    val retroalimentaciones by db.retroalimentacionDao().obtenerTodas().collectAsState(initial = emptyList())
    val materias by db.materiaDao().obtenerTodas().collectAsState(initial = emptyList())
    val materialesEstudio by db.materialEstudioDao().obtenerTodos().collectAsState(initial = emptyList())

    var comunicadosNube by remember { mutableStateOf<List<Comunicado>>(emptyList()) }
    var proximoFeriado by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            comunicadosNube = BackendClient.crearServicio().listar()
        } catch (_: Exception) {
        }
        try {
            val anio = Calendar.getInstance().get(Calendar.YEAR)
            val hoy = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val feriados = RetrofitClient.feriadosApi.obtenerFeriados(anio)
            val siguiente = feriados.firstOrNull { it.fechaSegura >= hoy } ?: feriados.firstOrNull()
            if (siguiente != null) {
                proximoFeriado = "${siguiente.nombreSeguro} (${siguiente.fechaSegura})"
            }
        } catch (_: Exception) {
        }
    }

    val infoMaterias = remember(materias) {
        materias.map { InfoMateria(it.id, it.codigo, it.nombre, it.descripcion) }
    }
    val infoMateriales = remember(materialesEstudio) {
        materialesEstudio.map { InfoMaterial(it.id, it.materiaId, it.materiaNombre, it.titulo, it.tipo, it.contenido) }
    }

    val promedioNotas = remember(retroalimentaciones) {
        val notas = retroalimentaciones.mapNotNull {
            it.nota.replace(',', '.').toDoubleOrNull()
        }
        if (notas.isNotEmpty()) notas.average() else null
    }

    val contextoActual = remember(
        usuarioActivo,
        documentos,
        alertas,
        alertasNoLeidas,
        retroalimentaciones,
        promedioNotas,
        comunicadosNube,
        proximoFeriado,
        infoMaterias,
        infoMateriales
    ) {
        ContextoAsistente(
            nombreUsuario = usuarioActivo?.nombre ?: "Usuario",
            rolUsuario = usuarioActivo?.rol ?: "Alumno",
            totalDocumentos = documentos.size,
            alertasSinLeer = alertasNoLeidas,
            totalRetroalimentaciones = retroalimentaciones.size,
            ultimoDocumento = documentos.firstOrNull()?.nombre,
            ultimaEvaluacion = retroalimentaciones.firstOrNull()?.let { "${it.asignatura} - ${it.evaluacion}" },
            ultimaAlerta = alertas.firstOrNull()?.titulo,
            documentosRecientes = documentos.map { it.nombre },
            promedioNotas = promedioNotas,
            totalComunicados = comunicadosNube.size,
            ultimoComunicado = comunicadosNube.firstOrNull()?.titulo,
            proximoFeriado = proximoFeriado,
            materias = infoMaterias,
            materialesEstudio = infoMateriales
        )
    }

    var tabSeleccionado by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Asistente IA ESFOCAR",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${infoMaterias.size} ramo(s) • ${infoMateriales.size} material(es) de estudio",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        PrimaryTabRow(selectedTabIndex = tabSeleccionado) {
            Tab(
                selected = tabSeleccionado == 0,
                onClick = { tabSeleccionado = 0 },
                text = { Text("Chat IA") }
            )
            Tab(
                selected = tabSeleccionado == 1,
                onClick = { tabSeleccionado = 1 },
                text = { Text("Formulario Estudio") }
            )
        }

        if (tabSeleccionado == 0) {
            ChatIASeccion(
                usuarioActivo = usuarioActivo,
                contextoActual = contextoActual,
                onIrAFormulario = { tabSeleccionado = 1 }
            )
        } else {
            FormularioEstudioSeccion(
                materias = infoMaterias,
                materiales = infoMateriales
            )
        }
    }
}

@Composable
private fun ChatIASeccion(
    usuarioActivo: Usuario?,
    contextoActual: ContextoAsistente,
    onIrAFormulario: () -> Unit
) {
    val mensajeBienvenida = remember(usuarioActivo) {
        "Hola ${usuarioActivo?.nombre ?: "Usuario"}, soy el Asistente IA de ESFOCAR. " +
            "Tengo acceso a todas las materias, material de estudio, documentos, alertas, feriados y comunicados. " +
            "Preguntame lo que quieras o abre 'Formulario Estudio' para practicar con alternativas."
    }

    val mensajes = remember {
        mutableStateListOf(
            MensajeChat(
                id = 1L,
                texto = mensajeBienvenida,
                esUsuario = false
            )
        )
    }

    var textoConsulta by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val sugerencias = listOf(
        "¿Que materias hay?",
        "¿Que alertas tengo?",
        "Resumen de documentos",
        "Ver retroalimentacion",
        "Proximos feriados",
        "Comunicados Spring Boot"
    )

    fun enviarConsulta(consulta: String) {
        val limpia = consulta.trim()
        if (limpia.isBlank()) return
        val baseId = System.currentTimeMillis()
        mensajes.add(MensajeChat(id = baseId, texto = limpia, esUsuario = true))
        val respuesta = AsistenteIALogic.generarRespuesta(limpia, contextoActual)
        mensajes.add(MensajeChat(id = baseId + 1, texto = respuesta, esUsuario = false))
        textoConsulta = ""
    }

    LaunchedEffect(mensajes.size) {
        if (mensajes.isNotEmpty()) {
            listState.animateScrollToItem(mensajes.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 8.dp, bottom = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(onClick = onIrAFormulario) {
                Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Hacer formulario con alternativas")
            }
            IconButton(
                onClick = {
                    mensajes.clear()
                    mensajes.add(
                        MensajeChat(
                            id = System.currentTimeMillis(),
                            texto = mensajeBienvenida,
                            esUsuario = false
                        )
                    )
                }
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = "Limpiar chat"
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sugerencias.forEach { sugerencia ->
                AssistChip(
                    onClick = { enviarConsulta(sugerencia) },
                    label = { Text(sugerencia) }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(mensajes, key = { it.id }) { msg ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (msg.esUsuario) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (msg.esUsuario)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        Text(
                            text = msg.texto,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (msg.esUsuario)
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = textoConsulta,
                onValueChange = { textoConsulta = it },
                placeholder = { Text("Pregunta lo que sea...") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            FilledIconButton(
                onClick = { enviarConsulta(textoConsulta) },
                enabled = textoConsulta.isNotBlank()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Enviar consulta"
                )
            }
        }
    }
}

@Composable
private fun FormularioEstudioSeccion(
    materias: List<InfoMateria>,
    materiales: List<InfoMaterial>
) {
    var materiaIdSeleccionada by remember { mutableStateOf<Int?>(null) }
    var cantidadPreguntas by remember { mutableIntStateOf(5) }
    var preguntas by remember { mutableStateOf<List<PreguntaAlternativa>>(emptyList()) }
    val respuestasUsuario = remember { mutableStateMapOf<Int, Int>() }
    var revisado by remember { mutableStateOf(false) }

    fun generarNuevo() {
        preguntas = AsistenteIALogic.generarFormularioEstudio(
            materiaIdSeleccionada = materiaIdSeleccionada,
            materias = materias,
            materiales = materiales,
            cantidad = cantidadPreguntas
        )
        respuestasUsuario.clear()
        revisado = false
    }

    LaunchedEffect(Unit) {
        if (preguntas.isEmpty()) {
            generarNuevo()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Configurar Formulario de Estudio",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Ramo:",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = materiaIdSeleccionada == null,
                            onClick = { materiaIdSeleccionada = null },
                            label = { Text("Todas las materias") }
                        )
                        materias.forEach { m ->
                            FilterChip(
                                selected = materiaIdSeleccionada == m.id,
                                onClick = { materiaIdSeleccionada = m.id },
                                label = { Text("${m.codigo} - ${m.nombre}") }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Cantidad de preguntas:",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3, 5, 8).forEach { cant ->
                            FilterChip(
                                selected = cantidadPreguntas == cant,
                                onClick = { cantidadPreguntas = cant },
                                label = { Text("$cant preguntas") }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { generarNuevo() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Generar Formulario con IA")
                    }
                }
            }
        }

        if (revisado && preguntas.isNotEmpty()) {
            item {
                val correctas = preguntas.count { respuestasUsuario[it.id] == it.indiceCorrecto }
                val total = preguntas.size
                val nota = 1.0 + (6.0 * correctas / total)
                val notaTexto = String.format(Locale.US, "%.1f", nota)
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (nota >= 4.0) Color(0xFFD7F3DC) else MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (nota >= 4.0) Color(0xFF1B5E20) else MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Resultado: $correctas / $total correctas (Nota: $notaTexto)",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = if (nota >= 4.0) "Aprobado. Sigue practicando con un nuevo formulario."
                                else "Repasa el material de estudio e intenta nuevamente.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        items(preguntas, key = { it.id }) { preg ->
            val marcada = respuestasUsuario[preg.id]
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Pregunta ${preg.id} • ${preg.materia}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = preg.enunciado,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val letras = listOf("A", "B", "C", "D")
                    preg.alternativas.forEachIndexed { idx, opcion ->
                        val seleccionada = marcada == idx
                        val esCorrecta = idx == preg.indiceCorrecto
                        val colorFondo = when {
                            revisado && esCorrecta -> Color(0xFFD7F3DC)
                            revisado && seleccionada && !esCorrecta -> MaterialTheme.colorScheme.errorContainer
                            else -> Color.Transparent
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colorFondo, RoundedCornerShape(8.dp))
                                .clickable(enabled = !revisado) {
                                    respuestasUsuario[preg.id] = idx
                                }
                                .padding(vertical = 4.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = seleccionada,
                                onClick = { if (!revisado) respuestasUsuario[preg.id] = idx }
                            )
                            Text(
                                text = "${letras.getOrElse(idx) { "" }}) $opcion",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    if (revisado) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Explicacion: ${preg.explicacion}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (preguntas.isNotEmpty()) {
            item {
                if (!revisado) {
                    Button(
                        onClick = { revisado = true },
                        enabled = respuestasUsuario.size == preguntas.size,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (respuestasUsuario.size == preguntas.size)
                                "Revisar y Calificar Formulario"
                            else
                                "Responde todas (${respuestasUsuario.size}/${preguntas.size})"
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = { generarNuevo() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Generar Nuevo Formulario")
                    }
                }
            }
        }
    }
}
