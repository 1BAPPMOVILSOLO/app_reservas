package cl.duoc.reservaespacios.ui.viewmodel

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("PRUEBAS UNITARIAS DEL VIEWMODEL DEL MENÚ")
class MenuViewModelTest {

    private val viewModel = MenuViewModel()

    @AfterEach
    fun limpiar() {
        unmockkAll()
    }

    @Test
    @DisplayName("CERRAR SESIÓN: SE PIDE, SE PUEDE CANCELAR Y AL CONFIRMAR VA AL LOGIN")
    fun cerrarSesion() {
        viewModel.pedirCerrarSesion()
        assertTrue(viewModel.mostrarDialogoCerrarSesion)

        viewModel.cancelarCerrarSesion()
        assertFalse(viewModel.mostrarDialogoCerrarSesion)

        var fueAlLogin = false
        viewModel.pedirCerrarSesion()
        viewModel.confirmarCerrarSesion { fueAlLogin = true }

        assertTrue(fueAlLogin)
        assertFalse(viewModel.mostrarDialogoCerrarSesion)
    }

    @Test
    @DisplayName("FOTO: EL DIÁLOGO ABRE LA CÁMARA O LA GALERÍA Y SE CIERRA")
    fun dialogoFoto() {
        var abrio = ""

        viewModel.pedirCambiarFoto()
        assertTrue(viewModel.mostrarDialogoFoto)
        viewModel.cancelarCambiarFoto()
        assertFalse(viewModel.mostrarDialogoFoto)

        viewModel.pedirCambiarFoto()
        viewModel.procesarSeleccionCamara { abrio = "camara" }
        assertEquals("camara", abrio)
        assertFalse(viewModel.mostrarDialogoFoto)

        viewModel.pedirCambiarFoto()
        viewModel.procesarSeleccionGaleria { abrio = "galeria" }
        assertEquals("galeria", abrio)
        assertFalse(viewModel.mostrarDialogoFoto)
    }

    @Test
    @DisplayName("FOTO: SE GUARDA EL BITMAP")
    fun actualizarFoto() {
        val foto: Bitmap = mockk()

        viewModel.actualizarFoto(foto)
        assertSame(foto, viewModel.fotoBitmap)

        viewModel.actualizarFoto(null)
        assertNull(viewModel.fotoBitmap)
    }

    @Test
    @DisplayName("IMAGEN A TEXTO: COMPRIME EN JPEG AL 80% Y LA PASA A BASE64")
    fun deImagenTexto() {
        mockkStatic(Base64::class)
        every { Base64.encodeToString(any(), Base64.DEFAULT) } returns "fotoBase64"
        val foto: Bitmap = mockk()
        every { foto.compress(Bitmap.CompressFormat.JPEG, 80, any()) } returns true

        assertEquals("fotoBase64", viewModel.deImagenTexto(foto))
    }

    @Test
    @DisplayName("TEXTO A IMAGEN: VACÍO O MALO DA null, BUENO DA LA IMAGEN")
    fun deTextoImagen() {
        mockkStatic(Base64::class, BitmapFactory::class)
        val foto: Bitmap = mockk()
        every { Base64.decode("malo", Base64.DEFAULT) } throws IllegalArgumentException()
        every { Base64.decode("bueno", Base64.DEFAULT) } returns byteArrayOf(1, 2, 3)
        every { BitmapFactory.decodeByteArray(any(), 0, 3) } returns foto

        assertNull(viewModel.deTextoImagen(""))
        assertNull(viewModel.deTextoImagen("malo"))
        assertSame(foto, viewModel.deTextoImagen("bueno"))
    }
}
