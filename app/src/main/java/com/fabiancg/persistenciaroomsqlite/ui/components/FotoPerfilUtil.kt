package com.fabiancg.persistenciaroomsqlite.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Limpia la entrada de RUT dejando solo dígitos en el cuerpo y dígito verificador (0-9 o K),
 * hasta un máximo de 9 caracteres.
 */
fun limpiarRutEntrada(entrada: String): String {
    val soloValidos = entrada.filter { it.isDigit() || it.equals('k', ignoreCase = true) }.take(9)
    if (soloValidos.length <= 1) return soloValidos.uppercase()
    val cuerpo = soloValidos.dropLast(1).filter { it.isDigit() }
    val dv = soloValidos.last().uppercaseChar()
    return "$cuerpo$dv"
}

/**
 * Función que formatea automáticamente el RUT chileno con puntos de miles
 * y guion antes del dígito verificador a medida que el usuario escribe.
 * Ej: 214561470 -> 21.456.147-0
 */
fun formatearRutAutomatico(entrada: String): String {
    val limpio = limpiarRutEntrada(entrada)
    if (limpio.length <= 1) return limpio

    val cuerpo = limpio.dropLast(1)
    val dv = limpio.last()
    if (cuerpo.isEmpty()) return dv.toString()

    // Agrupa el cuerpo de derecha a izquierda de 3 en 3 para insertar los puntos
    val cuerpoConPuntos = cuerpo
        .reversed()
        .chunked(3)
        .joinToString(".")
        .reversed()

    return "$cuerpoConPuntos-$dv"
}

/**
 * VisualTransformation de Jetpack Compose para mostrar el RUT con puntos y guion
 * automáticamente mientras el usuario escribe de corrido sin alterar ni perder teclas.
 */
class RutVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val formatted = formatearRutAutomatico(raw)

        val origToTrans = IntArray(raw.length + 1)
        val transToOrig = IntArray(formatted.length + 1)

        var origIdx = 0
        origToTrans[0] = 0
        for (j in formatted.indices) {
            transToOrig[j] = origIdx.coerceAtMost(raw.length)
            if (formatted[j] != '.' && formatted[j] != '-') {
                if (origIdx < raw.length) {
                    origIdx++
                    origToTrans[origIdx] = j + 1
                }
            }
        }
        while (origIdx < raw.length) {
            origIdx++
            origToTrans[origIdx] = formatted.length
        }
        transToOrig[formatted.length] = raw.length

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return origToTrans[offset.coerceIn(0, raw.length)]
            }

            override fun transformedToOriginal(offset: Int): Int {
                return transToOrig[offset.coerceIn(0, formatted.length)]
            }
        }
        return TransformedText(AnnotatedString(formatted), mapping)
    }
}

/**
 * Guarda de forma segura una imagen de perfil en el almacenamiento privado de la app.
 */
suspend fun guardarFotoEnAlmacenamiento(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
    try {
        val carpeta = File(context.filesDir, "fotos_perfil").apply { mkdirs() }
        val archivo = File(carpeta, "perfil_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { entrada ->
            FileOutputStream(archivo).use { salida ->
                entrada.copyTo(salida)
            }
        }
        archivo.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

/**
 * Componente visual para mostrar la foto de perfil en forma circular.
 * Si el usuario no tiene foto, muestra un avatar con icono por defecto.
 */
@Composable
fun FotoPerfilAvatar(
    rutaFoto: String?,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp
) {
    val bitmap = remember(rutaFoto) {
        if (!rutaFoto.isNullOrBlank()) {
            val f = File(rutaFoto)
            if (f.exists()) {
                try {
                    BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap()
                } catch (e: Exception) {
                    null
                }
            } else null
        } else null
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = "Foto de Perfil",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
        )
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = "Sin Foto",
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(size * 0.75f)
            )
        }
    }
}
