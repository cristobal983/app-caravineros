package com.fabiancg.persistenciaroomsqlite.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.fabiancg.persistenciaroomsqlite.AlertaItem
import com.fabiancg.persistenciaroomsqlite.AppDatabase
import com.fabiancg.persistenciaroomsqlite.MateriaItem
import com.fabiancg.persistenciaroomsqlite.MaterialEstudioItem
import com.fabiancg.persistenciaroomsqlite.NotificacionHelper
import com.fabiancg.persistenciaroomsqlite.RetroalimentacionItem
import com.fabiancg.persistenciaroomsqlite.Usuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MateriasScreen(usuarioActivo: Usuario?) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context) }
    val materiaDao = remember { db.materiaDao() }
    val materialDao = remember { db.materialEstudioDao() }
    val retroDao = remember { db.retroalimentacionDao() }
    val alertaDao = remember { db.alertaDao() }
    val scope = rememberCoroutineScope()

    val esDocente = remember(usuarioActivo) {
        usuarioActivo?.rol.equals("Docente", ignoreCase = true) ||
            usuarioActivo?.rol.equals("Admin", ignoreCase = true)
    }

    val materias by materiaDao.obtenerTodas().collectAsState(initial = emptyList())
    val todosMateriales by materialDao.obtenerTodos().collectAsState(initial = emptyList())
    val todasRetro by retroDao.obtenerTodas().collectAsState(initial = emptyList())

    var soloMisRamos by remember { mutableStateOf(false) }
    var materiaSeleccionada by remember { mutableStateOf<MateriaItem?>(null) }
    var mostrarDialogoNuevaMateria by remember { mutableStateOf(false) }
    var mostrarDialogoNuevoMaterial by remember { mutableStateOf(false) }
    var mostrarDialogoEditarFechas by remember { mutableStateOf(false) }
    var mostrarDialogoEntregarNota by remember { mutableStateOf(false) }
    var materiaAEliminar by remember { mutableStateOf<MateriaItem?>(null) }
    var materialAEliminar by remember { mutableStateOf<MaterialEstudioItem?>(null) }

    val materiaActual = remember(materiaSeleccionada, materias) {
        materiaSeleccionada?.let { sel -> materias.firstOrNull { it.id == sel.id } }
    }

    // Cada docente administra los ramos que creo (si docenteId == 0 por compatibilidad, cualquiera docente)
    val esDuenoDelRamo = remember(esDocente, materiaActual, usuarioActivo) {
        if (!esDocente || materiaActual == null) false
        else materiaActual.docenteId == 0 ||
            materiaActual.docenteId == (usuarioActivo?.id ?: -1) ||
            materiaActual.docenteAutor.equals(usuarioActivo?.nombre ?: "", ignoreCase = true)
    }

    val materiasVisibles = remember(materias, soloMisRamos, esDocente, usuarioActivo) {
        if (esDocente && soloMisRamos) {
            materias.filter {
                it.docenteId == (usuarioActivo?.id ?: -1) ||
                    it.docenteAutor.equals(usuarioActivo?.nombre ?: "", ignoreCase = true)
            }
        } else {
            materias
        }
    }

    Scaffold(
        floatingActionButton = {
            if (esDocente && materiaActual == null) {
                FloatingActionButton(
                    onClick = { mostrarDialogoNuevaMateria = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Agregar ramo",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            } else if (esDuenoDelRamo) {
                FloatingActionButton(
                    onClick = { mostrarDialogoNuevoMaterial = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Agregar material",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            if (materiaActual == null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Materias y Ramos",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (esDocente)
                                "Crea tus ramos, sube material, fechas y evalua"
                            else
                                "Consulta tus ramos, docente, fechas, material y notas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (esDocente) {
                    Button(
                        onClick = { mostrarDialogoNuevaMateria = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Crear Nuevo Ramo")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !soloMisRamos,
                            onClick = { soloMisRamos = false },
                            label = { Text("Todos los ramos (${materias.size})") }
                        )
                        FilterChip(
                            selected = soloMisRamos,
                            onClick = { soloMisRamos = true },
                            label = { Text("Mis ramos") }
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                if (materiasVisibles.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (esDocente)
                                "Aun no hay ramos en esta vista.\nPresiona 'Crear Nuevo Ramo' para comenzar."
                            else
                                "Aun no hay ramos publicados por los docentes.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 84.dp)
                    ) {
                        items(materiasVisibles, key = { it.id }) { materia ->
                            val cantMaterial = todosMateriales.count { it.materiaId == materia.id }
                            val cantNotas = todasRetro.count {
                                it.materiaId == materia.id ||
                                    it.asignatura.equals(materia.codigo, ignoreCase = true) ||
                                    it.asignatura.equals(materia.nombre, ignoreCase = true)
                            }
                            val puedeGestionar = esDocente && (
                                materia.docenteId == 0 ||
                                    materia.docenteId == (usuarioActivo?.id ?: -1) ||
                                    materia.docenteAutor.equals(usuarioActivo?.nombre ?: "", ignoreCase = true)
                                )

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { materiaSeleccionada = materia },
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${materia.codigo} - ${materia.nombre}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Seccion: ${materia.seccion}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        if (puedeGestionar) {
                                            IconButton(onClick = { materiaAEliminar = materia }) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Eliminar ramo",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Docente: ${materia.docenteAutor}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Fechas evaluaciones: ${materia.fechasEvaluacion}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (materia.descripcion.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = materia.descripcion,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "$cantMaterial material(es) • $cantNotas evaluacion(es) • Toca para ver",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                val materialesDelRamo = remember(todosMateriales, materiaActual.id) {
                    todosMateriales.filter { it.materiaId == materiaActual.id }
                }
                val retroDelRamo = remember(todasRetro, materiaActual) {
                    todasRetro.filter {
                        it.materiaId == materiaActual.id ||
                            it.asignatura.equals(materiaActual.codigo, ignoreCase = true) ||
                            it.asignatura.equals(materiaActual.nombre, ignoreCase = true)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { materiaSeleccionada = null }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver a materias"
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${materiaActual.codigo} - ${materiaActual.nombre}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Seccion: ${materiaActual.seccion} • Docente: ${materiaActual.docenteAutor}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (esDuenoDelRamo) {
                        IconButton(onClick = { mostrarDialogoEditarFechas = true }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar fechas y seccion"
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Docente encargado: ${materiaActual.docenteAutor} (${materiaActual.seccion})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Evaluaciones: ${materiaActual.fechasEvaluacion}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (esDuenoDelRamo) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { mostrarDialogoNuevoMaterial = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Subir Material")
                        }
                        OutlinedButton(
                            onClick = { mostrarDialogoEntregarNota = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.AssignmentTurnedIn, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Entregar Nota")
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    item {
                        Text(
                            text = "Material de Clases y Estudio (${materialesDelRamo.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (materialesDelRamo.isEmpty()) {
                        item {
                            Text(
                                text = "El docente aun no sube material en este ramo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(materialesDelRamo, key = { "mat_${it.id}" }) { mat ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = mat.titulo,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${mat.tipo} • Subido el ${mat.fechaCarga}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        if (esDuenoDelRamo) {
                                            IconButton(onClick = { materialAEliminar = mat }) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Eliminar material",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(text = mat.contenido, style = MaterialTheme.typography.bodySmall)
                                    if (!mat.rutaArchivo.isNullOrBlank() && !mat.nombreArchivo.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = { abrirArchivoMaterial(context, mat.rutaArchivo) }
                                        ) {
                                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Abrir ${mat.nombreArchivo}")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Notas y Retroalimentacion Inmediata (${retroDelRamo.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (retroDelRamo.isEmpty()) {
                        item {
                            Text(
                                text = "Aun no hay notas ni retroalimentaciones publicadas en este ramo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(retroDelRamo, key = { "retro_${it.id}" }) { r ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = r.evaluacion,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Alumno / Seccion: ${r.alumnoObjetivo}",
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                                        ) {
                                            Text(
                                                text = "Nota: ${r.nota}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(text = r.comentario, style = MaterialTheme.typography.bodySmall)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Entregada por ${r.docenteAutor} • ${r.fecha}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogoNuevaMateria) {
        DialogoNuevaMateria(
            onDismiss = { mostrarDialogoNuevaMateria = false },
            onGuardar = { codigo, nombre, seccion, fechas, descripcion ->
                scope.launch {
                    val fechaActual = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                    materiaDao.insertar(
                        MateriaItem(
                            codigo = codigo.uppercase(),
                            nombre = nombre,
                            seccion = seccion,
                            fechasEvaluacion = fechas,
                            descripcion = descripcion,
                            docenteId = usuarioActivo?.id ?: 0,
                            docenteAutor = usuarioActivo?.nombre ?: "Docente ESFOCAR",
                            fechaCreacion = fechaActual
                        )
                    )
                    mostrarDialogoNuevaMateria = false
                }
            }
        )
    }

    if (mostrarDialogoEditarFechas && materiaActual != null) {
        DialogoEditarRamo(
            materia = materiaActual,
            onDismiss = { mostrarDialogoEditarFechas = false },
            onGuardar = { nuevaSeccion, nuevasFechas, nuevaDesc ->
                scope.launch {
                    materiaDao.actualizar(
                        materiaActual.copy(
                            seccion = nuevaSeccion,
                            fechasEvaluacion = nuevasFechas,
                            descripcion = nuevaDesc
                        )
                    )
                    mostrarDialogoEditarFechas = false
                }
            }
        )
    }

    if (mostrarDialogoEntregarNota && materiaActual != null) {
        DialogoNotaInmediataRamo(
            nombreRamo = "${materiaActual.codigo} - ${materiaActual.nombre}",
            seccionPorDefecto = materiaActual.seccion,
            onDismiss = { mostrarDialogoEntregarNota = false },
            onGuardar = { evaluacion, alumnoObjetivo, nota, comentario ->
                scope.launch {
                    val fechaActual = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
                    val nombreDocente = usuarioActivo?.nombre ?: "Docente ESFOCAR"

                    retroDao.insertar(
                        RetroalimentacionItem(
                            materiaId = materiaActual.id,
                            asignatura = "${materiaActual.codigo} - ${materiaActual.nombre}",
                            evaluacion = evaluacion,
                            alumnoObjetivo = alumnoObjetivo,
                            nota = nota,
                            comentario = comentario,
                            docenteAutor = nombreDocente,
                            fecha = fechaActual
                        )
                    )

                    val tituloAlerta = "Nota y retroalimentacion en ${materiaActual.codigo}"
                    val msgAlerta = "Prof. $nombreDocente entrego nota ($nota) y retroalimentacion en $evaluacion para $alumnoObjetivo."
                    alertaDao.insertar(
                        AlertaItem(
                            titulo = tituloAlerta,
                            mensaje = msgAlerta,
                            tipo = "RETROALIMENTACION",
                            autor = nombreDocente,
                            destinatario = "Docentes y Alumnos",
                            fecha = fechaActual,
                            leida = false
                        )
                    )
                    NotificacionHelper.mostrarNotificacion(context, tituloAlerta, msgAlerta)
                    mostrarDialogoEntregarNota = false
                }
            }
        )
    }

    if (mostrarDialogoNuevoMaterial && materiaActual != null) {
        DialogoNuevoMaterial(
            context = context,
            nombreMateria = materiaActual.nombre,
            onDismiss = { mostrarDialogoNuevoMaterial = false },
            onGuardar = { titulo, tipo, contenido, rutaArchivo, nombreArchivo ->
                scope.launch {
                    val fechaActual = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
                    val nombreDocente = usuarioActivo?.nombre ?: "Docente ESFOCAR"

                    materialDao.insertar(
                        MaterialEstudioItem(
                            materiaId = materiaActual.id,
                            materiaNombre = materiaActual.nombre,
                            titulo = titulo,
                            tipo = tipo,
                            contenido = contenido,
                            rutaArchivo = rutaArchivo,
                            nombreArchivo = nombreArchivo,
                            docenteAutor = nombreDocente,
                            fechaCarga = fechaActual
                        )
                    )

                    val tituloAlerta = "Nuevo material en ${materiaActual.nombre} (${materiaActual.seccion})"
                    val msgAlerta = "El docente $nombreDocente subio '$titulo' ($tipo) para estudio de los alumnos."
                    alertaDao.insertar(
                        AlertaItem(
                            titulo = tituloAlerta,
                            mensaje = msgAlerta,
                            tipo = "DOCUMENTO",
                            autor = nombreDocente,
                            destinatario = "Docentes y Alumnos",
                            fecha = fechaActual,
                            leida = false
                        )
                    )
                    NotificacionHelper.mostrarNotificacion(context, tituloAlerta, msgAlerta)
                    mostrarDialogoNuevoMaterial = false
                }
            }
        )
    }

    materiaAEliminar?.let { mat ->
        AlertDialog(
            onDismissRequest = { materiaAEliminar = null },
            title = { Text("Eliminar Ramo") },
            text = { Text("¿Eliminar '${mat.nombre}' y todo su material de estudio?") },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        materialDao.eliminarPorMateria(mat.id)
                        materiaDao.eliminarPorId(mat.id)
                        if (materiaSeleccionada?.id == mat.id) materiaSeleccionada = null
                        materiaAEliminar = null
                    }
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { materiaAEliminar = null }) { Text("Cancelar") }
            }
        )
    }

    materialAEliminar?.let { item ->
        AlertDialog(
            onDismissRequest = { materialAEliminar = null },
            title = { Text("Eliminar Material") },
            text = { Text("¿Eliminar '${item.titulo}'?") },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        materialDao.eliminarPorId(item.id)
                        materialAEliminar = null
                    }
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { materialAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun DialogoNuevaMateria(
    onDismiss: () -> Unit,
    onGuardar: (codigo: String, nombre: String, seccion: String, fechas: String, descripcion: String) -> Unit
) {
    var codigo by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var seccion by remember { mutableStateOf("Sección 004D") }
    var fechas by remember { mutableStateOf("Prueba 1: 20/12/2026") }
    var descripcion by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Crear Ramo", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = codigo,
                    onValueChange = { codigo = it; error = null },
                    label = { Text("Codigo (ej: DSY1105)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it; error = null },
                    label = { Text("Nombre del ramo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = seccion,
                    onValueChange = { seccion = it; error = null },
                    label = { Text("Seccion (ej: Sección 004D)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fechas,
                    onValueChange = { fechas = it; error = null },
                    label = { Text("Fechas de evaluaciones") },
                    placeholder = { Text("Ej: Prueba 1: 18/12 - Examen: 28/12") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripcion breve") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                when {
                    codigo.isBlank() -> error = "Ingresa el codigo del ramo"
                    nombre.isBlank() -> error = "Ingresa el nombre del ramo"
                    seccion.isBlank() -> error = "Ingresa la seccion"
                    fechas.isBlank() -> error = "Ingresa las fechas de evaluacion"
                    else -> onGuardar(codigo.trim(), nombre.trim(), seccion.trim(), fechas.trim(), descripcion.trim())
                }
            }) { Text("Guardar Ramo") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun DialogoEditarRamo(
    materia: MateriaItem,
    onDismiss: () -> Unit,
    onGuardar: (seccion: String, fechas: String, descripcion: String) -> Unit
) {
    var seccion by remember { mutableStateOf(materia.seccion) }
    var fechas by remember { mutableStateOf(materia.fechasEvaluacion) }
    var descripcion by remember { mutableStateOf(materia.descripcion) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Seccion y Fechas", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = seccion,
                    onValueChange = { seccion = it },
                    label = { Text("Seccion") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fechas,
                    onValueChange = { fechas = it },
                    label = { Text("Fechas de evaluaciones") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripcion") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onGuardar(
                    seccion.ifBlank { materia.seccion }.trim(),
                    fechas.ifBlank { materia.fechasEvaluacion }.trim(),
                    descripcion.trim()
                )
            }) { Text("Actualizar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun DialogoNotaInmediataRamo(
    nombreRamo: String,
    seccionPorDefecto: String,
    onDismiss: () -> Unit,
    onGuardar: (evaluacion: String, alumnoObjetivo: String, nota: String, comentario: String) -> Unit
) {
    var evaluacion by remember { mutableStateOf("") }
    var alumnoObjetivo by remember { mutableStateOf(seccionPorDefecto) }
    var nota by remember { mutableStateOf("") }
    var comentario by remember { mutableStateOf("") }
    var errorForm by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Entregar Nota ($nombreRamo)", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = evaluacion,
                    onValueChange = { evaluacion = it; errorForm = null },
                    label = { Text("Evaluacion (ej: Prueba 1)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = alumnoObjetivo,
                    onValueChange = { alumnoObjetivo = it },
                    label = { Text("Alumno o Seccion") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nota,
                    onValueChange = { nota = it; errorForm = null },
                    label = { Text("Nota (1.0 a 7.0)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = comentario,
                    onValueChange = { comentario = it; errorForm = null },
                    label = { Text("Retroalimentacion inmediata") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                errorForm?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val notaNum = nota.replace(',', '.').toDoubleOrNull()
                when {
                    evaluacion.isBlank() -> errorForm = "Ingresa la evaluacion"
                    notaNum == null || notaNum < 1.0 || notaNum > 7.0 ->
                        errorForm = "Ingresa una nota valida entre 1.0 y 7.0"
                    comentario.isBlank() -> errorForm = "Ingresa la retroalimentacion"
                    else -> onGuardar(
                        evaluacion.trim(),
                        alumnoObjetivo.ifBlank { seccionPorDefecto }.trim(),
                        nota.trim(),
                        comentario.trim()
                    )
                }
            }) { Text("Entregar Nota y Alertar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun DialogoNuevoMaterial(
    context: Context,
    nombreMateria: String,
    onDismiss: () -> Unit,
    onGuardar: (titulo: String, tipo: String, contenido: String, rutaArchivo: String?, nombreArchivo: String?) -> Unit
) {
    val scope = rememberCoroutineScope()
    var titulo by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("Apuntes") }
    var contenido by remember { mutableStateOf("") }
    var rutaArchivo by remember { mutableStateOf<String?>(null) }
    var nombreArchivo by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    val tipos = listOf("Apuntes", "Clase", "Guia", "Resumen")

    val selectorArchivo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val copia = copiarArchivoMaterial(context, uri)
                if (copia != null) {
                    rutaArchivo = copia.first
                    nombreArchivo = copia.second
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Material para $nombreMateria", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it; error = null },
                    label = { Text("Titulo del material") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    tipos.forEachIndexed { index, opcion ->
                        SegmentedButton(
                            selected = tipo == opcion,
                            onClick = { tipo = opcion },
                            shape = SegmentedButtonDefaults.itemShape(index, tipos.size)
                        ) {
                            Text(opcion, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                OutlinedTextField(
                    value = contenido,
                    onValueChange = { contenido = it; error = null },
                    label = { Text("Contenido / Apuntes para estudiar") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        selectorArchivo.launch(
                            arrayOf(
                                "application/pdf",
                                "application/msword",
                                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AttachFile, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(nombreArchivo ?: "Adjuntar PDF o Word (opcional)")
                }
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                when {
                    titulo.isBlank() -> error = "Ingresa un titulo"
                    contenido.isBlank() -> error = "Ingresa el contenido o apuntes de estudio"
                    else -> onGuardar(titulo.trim(), tipo, contenido.trim(), rutaArchivo, nombreArchivo)
                }
            }) { Text("Guardar Material") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

private suspend fun copiarArchivoMaterial(context: Context, uri: Uri): Pair<String, String>? {
    return withContext(Dispatchers.IO) {
        try {
            var nombre = "material_${System.currentTimeMillis()}.pdf"
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && idx != -1) {
                    nombre = cursor.getString(idx)
                }
            }
            val carpeta = File(context.filesDir, "materiales_estudio")
            if (!carpeta.exists()) carpeta.mkdirs()
            val destino = File(carpeta, "${System.currentTimeMillis()}_$nombre")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destino).use { output ->
                    input.copyTo(output)
                }
            }
            destino.absolutePath to nombre
        } catch (_: Exception) {
            null
        }
    }
}

private fun abrirArchivoMaterial(context: Context, rutaArchivo: String) {
    try {
        val archivo = File(rutaArchivo)
        if (!archivo.exists()) {
            Toast.makeText(context, "Archivo no encontrado", Toast.LENGTH_SHORT).show()
            return
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            archivo
        )
        val mime = when {
            rutaArchivo.endsWith(".pdf", ignoreCase = true) -> "application/pdf"
            rutaArchivo.endsWith(".docx", ignoreCase = true) -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            rutaArchivo.endsWith(".doc", ignoreCase = true) -> "application/msword"
            else -> "*/*"
        }
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Abrir material de estudio"))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "Instala un visor PDF o Word para abrir este archivo", Toast.LENGTH_SHORT).show()
    }
}
