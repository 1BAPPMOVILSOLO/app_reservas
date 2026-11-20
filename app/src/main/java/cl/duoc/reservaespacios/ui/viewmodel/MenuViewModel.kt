package cl.duoc.reservaespacios.ui.viewmodel

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import java.io.ByteArrayOutputStream

class MenuViewModel : ViewModel() {

    // Variables que controlan si se ven los cuadros de diálogo o no
    var mostrarDialogoCerrarSesion by mutableStateOf(false)
        private set

    var mostrarDialogoFoto by mutableStateOf(false)
        private set

    // Funciones para Cerrar Sesión
    fun pedirCerrarSesion() {
        mostrarDialogoCerrarSesion = true
    }

    fun cancelarCerrarSesion() {
        mostrarDialogoCerrarSesion = false
    }

    fun confirmarCerrarSesion(onNavegarLogin: () -> Unit) {
        mostrarDialogoCerrarSesion = false
        onNavegarLogin()
    }

    // Funciones para la Foto de Perfil
    fun pedirCambiarFoto() {
        mostrarDialogoFoto = true
    }

    fun cancelarCambiarFoto() {
        mostrarDialogoFoto = false
    }

    fun procesarSeleccionCamara(onAbrirCamara: () -> Unit) {
        mostrarDialogoFoto = false
        onAbrirCamara()
    }

    fun procesarSeleccionGaleria(onAbrirGaleria: () -> Unit) {
        mostrarDialogoFoto = false
        onAbrirGaleria()
    }

    // Foto de perfil
    var fotoBitmap by mutableStateOf<Bitmap?>(null)
        private set

    // Función para guardar la foto una vez tomada/seleccionada
    fun actualizarFoto(bitmap: Bitmap?) {
        fotoBitmap = bitmap
    }

    // Funciones para convertir de Bitmap a String y viceversa
    fun deImagenTexto(imagenBitMap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        imagenBitMap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        val byteArray = outputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    fun deTextoImagen(imagenString: String): Bitmap? {
        return try {
            if (imagenString.isEmpty()) return null
            val decodedBytes = Base64.decode(imagenString, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
        } catch (_: Exception) {
            null
        }
    }

}