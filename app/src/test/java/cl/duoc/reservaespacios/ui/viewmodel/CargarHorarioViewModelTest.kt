package cl.duoc.reservaespacios.ui.viewmodel

import android.net.Uri
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("PRUEBAS UNITARIAS DEL VIEWMODEL DE CARGAR HORARIO")
class CargarHorarioViewModelTest {

    private val viewModel = CargarHorarioViewModel()
    private val archivo: Uri = mockk()

    @Test
    @DisplayName("SELECCIONAR: SI NO SE ELIGIÓ ARCHIVO NO PASA NADA")
    fun seleccionar_sinArchivo() {
        viewModel.archivoSeleccionadoDesdeDispositivo(null, "")

        assertFalse(viewModel.mostrarDialogoConfirmacion)
    }

    @Test
    @DisplayName("SELECCIONAR: CON ARCHIVO PIDE CONFIRMAR")
    fun seleccionar_conArchivo() {
        viewModel.archivoSeleccionadoDesdeDispositivo(archivo, "horario_2027.csv")

        assertTrue(viewModel.mostrarDialogoConfirmacion)
        assertEquals("horario_2027.csv", viewModel.nombreArchivoPendiente)
    }

    @Test
    @DisplayName("CANCELAR: CIERRA EL DIÁLOGO Y OLVIDA EL ARCHIVO")
    fun cancelar() {
        viewModel.archivoSeleccionadoDesdeDispositivo(archivo, "horario_2027.csv")

        viewModel.cancelarCarga()

        assertFalse(viewModel.mostrarDialogoConfirmacion)
        assertNull(viewModel.uriArchivoPendiente)
        assertEquals("", viewModel.nombreArchivoPendiente)
    }

    @Test
    @DisplayName("CONFIRMAR: CON UN CSV BUENO DEVUELVE LAS CLASES Y QUEDA PROCESANDO")
    fun confirmar() {
        viewModel.archivoSeleccionadoDesdeDispositivo(archivo, "horario_2027.csv")

        val clases = viewModel.confirmarCarga("Sala S81;Lunes;08:31;09:50;DSY1105;01/03/2027;30/06/2027".toByteArray())

        assertEquals(1, clases?.size)
        assertEquals("Procesando", viewModel.ultimaCarga?.estado)
        assertFalse(viewModel.mostrarDialogoConfirmacion)

        viewModel.terminarCarga(true, "17 bloques")
        assertEquals("Listo", viewModel.ultimaCarga?.estado)
    }

    @Test
    @DisplayName("CONFIRMAR: CON UN EXCEL O UNA LÍNEA MALA QUEDA EN ERROR")
    fun confirmar_malo() {
        viewModel.archivoSeleccionadoDesdeDispositivo(archivo, "horario.xlsx")
        assertNull(viewModel.confirmarCarga("x".toByteArray()))
        assertEquals("Error", viewModel.ultimaCarga?.estado)

        viewModel.archivoSeleccionadoDesdeDispositivo(archivo, "horario.csv")
        assertNull(viewModel.confirmarCarga("Sala S81;Lunes".toByteArray()))
        assertEquals("Línea 1: tiene que tener 7 columnas", viewModel.ultimaCarga?.detalle)
    }
}
