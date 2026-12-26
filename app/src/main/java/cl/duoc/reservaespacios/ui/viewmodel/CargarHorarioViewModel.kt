package cl.duoc.reservaespacios.ui.viewmodel

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import cl.duoc.reservaespacios.utils.ClaseHorario
import cl.duoc.reservaespacios.utils.PESO_MAXIMO_CSV
import cl.duoc.reservaespacios.utils.fechaDesdeHoy
import cl.duoc.reservaespacios.utils.leerHorarioCsv
import cl.duoc.reservaespacios.utils.textoDeCsv
import cl.duoc.reservaespacios.utils.textoPeso

// Modelo de datos para representar un archivo subido
data class ArchivoCargado(
    val nombre: String,
    val peso: String,
    val fecha: String,
    val estado: String,
    val detalle: String = ""
)

class CargarHorarioViewModel : ViewModel() {

    var ultimaCarga by mutableStateOf<ArchivoCargado?>(null)
        private set

    var mostrarDialogoConfirmacion by mutableStateOf(false)
        private set

    var uriArchivoPendiente by mutableStateOf<Uri?>(null)
        private set

    var nombreArchivoPendiente by mutableStateOf("")
        private set

    fun archivoSeleccionadoDesdeDispositivo(uri: Uri?, nombre: String) {
        if (uri != null) {
            uriArchivoPendiente = uri
            nombreArchivoPendiente = nombre
            mostrarDialogoConfirmacion = true
        }
    }

    fun cancelarCarga() {
        mostrarDialogoConfirmacion = false
        uriArchivoPendiente = null
        nombreArchivoPendiente = ""
    }

    fun confirmarCarga(contenido: ByteArray?): List<ClaseHorario>? {
        val nombre = nombreArchivoPendiente.ifEmpty { "horario.csv" }
        cancelarCarga()

        val archivo = ArchivoCargado(nombre, textoPeso(contenido?.size ?: 0), fechaDesdeHoy(0), "Procesando")
        val esExcel = nombre.endsWith(".xls", ignoreCase = true) || nombre.endsWith(".xlsx", ignoreCase = true)
        val errorArchivo = when {
            contenido == null -> "No se pudo leer el archivo"
            esExcel -> "Guarda el Excel como CSV y vuelve a subirlo"
            contenido.size > PESO_MAXIMO_CSV -> "El archivo pesa más de 10 MB"
            else -> null
        }
        if (contenido == null || errorArchivo != null) {
            ultimaCarga = archivo.copy(estado = "Error", detalle = errorArchivo ?: "")
            return null
        }

        val resultado = leerHorarioCsv(textoDeCsv(contenido))
        if (resultado.errores.isNotEmpty() || resultado.clases.isEmpty()) {
            val detalle = resultado.errores.take(5).joinToString("\n").ifEmpty { "El archivo no trae clases" }
            ultimaCarga = archivo.copy(estado = "Error", detalle = detalle)
            return null
        }

        ultimaCarga = archivo
        return resultado.clases
    }

    fun terminarCarga(cargado: Boolean, detalle: String) {
        ultimaCarga = ultimaCarga?.copy(estado = if (cargado) "Listo" else "Error", detalle = detalle)
    }
}
