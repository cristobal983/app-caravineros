package com.fabiancg.persistenciaroomsqlite.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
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
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.fabiancg.persistenciaroomsqlite.AlertaItem
import com.fabiancg.persistenciaroomsqlite.AppDatabase
import com.fabiancg.persistenciaroomsqlite.MateriaItem
import com.fabiancg.persistenciaroomsqlite.MaterialEstudioItem
import com.fabiancg.persistenciaroomsqlite.NotificacionHelper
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
    val alertaDao = remember { db.alertaDao() }
    val scope = rememberCoroutineScope()

    val esDocente = remember(usuarioActivo) {
        usuarioActivo?.rol.equals("Docente", ignoreCase = true) ||
            usuarioActivo?.rol.equals("Admin", ignoreCase = true)
    }

    if (!esDocente) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Acceso exclusivo para Docentes",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Solo los docentes pueden crear ramos y subir material de estudio. Puedes estudiar todo el contenido desde el Asistente IA.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
        return
    }

    val materias by materiaDao.obtenerTodas().collectAsState(initial = emptyList())
    val todosMateriales by materialDao.obtenerTodos().collectAsState(initial = emptyList())

    var materiaSeleccionada by remember { mutableStateOf<MateriaItem?>(null) }
    var mostrarDialogoNuevaMateria by remember { mutableStateOf(false) }
    var mostrarDialogoNuevoMaterial by remember { mutableStateOf(false) }
    var materiaAEliminar by remember { mutableStateOf<MateriaItem?>(null) }
    var materialAEliminar by remember { mutableStateOf<MaterialEstudioItem?>(null) }

    val materiaActual = remember(materiaSeleccionada, materias) {
        materiaSeleccionada?.let { sel -> materias.firstOrNull { it.id == sel.id } }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (materiaActual == null) {
                        mostrarDialogoNuevaMateria = true
                    } else {
                        mostrarDialogoNuevoMaterial = true
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = if (materiaActual == null) "Agregar ramo" else "Agregar material",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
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
                            text = "Gestion de ramos y material de estudio (Solo Docente)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { mostrarDialogoNuevaMateria = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Agregar Ramo / Materia")
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (materias.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Aun no hay ramos creados.\nPresiona 'Agregar Ramo / Materia' para comenzar.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 84.dp)
                    ) {
                        items(materias, key = { it.id }) { materia ->
                            val cantidadMaterial = todosMateriales.count { it.materiaId == materia.id }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { materiaSeleccionada = materia },
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${materia.codigo} - ${materia.nombre}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (materia.descripcion.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = materia.descripcion,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "$cantidadMaterial material(es) de estudio • Toca para abrir",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(onClick = { materiaAEliminar = materia }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Eliminar ramo",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                val materialesDelRamo = remember(todosMateriales, materiaActual.id) {
                    todosMateriales.filter { it.materiaId == materiaActual.id }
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
                            text = "Material de clases y estudio",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = { mostrarDialogoNuevoMaterial = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Agregar Material a ${materiaActual.codigo}")
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (materialesDelRamo.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Este ramo aun no tiene material cargado.\nAgrega apuntes o guias para clases y para que la IA genere cuestionarios.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 84.dp)
                    ) {
                        items(materialesDelRamo, key = { it.id }) { mat ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                                                text = "${mat.tipo} • ${mat.fechaCarga}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(onClick = { materialAEliminar = mat }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Eliminar material",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = mat.contenido,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    if (!mat.nombreArchivo.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Adjunto: ${mat.nombreArchivo}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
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
            onGuardar = { codigo, nombre, descripcion ->
                scope.launch {
                    val fechaActual = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                    materiaDao.insertar(
                        MateriaItem(
                            codigo = codigo.uppercase(),
                            nombre = nombre,
                            descripcion = descripcion,
                            docenteAutor = usuarioActivo?.nombre ?: "Docente ESFOCAR",
                            fechaCreacion = fechaActual
                        )
                    )
                    mostrarDialogoNuevaMateria = false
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

                    val tituloAlerta = "Nuevo material en ${materiaActual.nombre}"
                    val msgAlerta = "El docente $nombreDocente subio '$titulo' ($tipo) para estudio en clase."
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
    onGuardar: (codigo: String, nombre: String, descripcion: String) -> Unit
) {
    var codigo by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar Ramo / Materia", fontWeight = FontWeight.Bold) },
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
                    else -> onGuardar(codigo.trim(), nombre.trim(), descripcion.trim())
                }
            }) { Text("Guardar Ramo") }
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
