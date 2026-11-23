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
    @DisplayName("CONFIRMAR: LA ÚLTIMA CARGA QUEDA PROCESANDO CON EL NOMBRE DEL ARCHIVO")
    fun confirmar() {
        viewModel.archivoSeleccionadoDesdeDispositivo(archivo, "horario_2027.csv")

        viewModel.confirmarCarga()

        assertEquals(ArchivoCargado("horario_2027.csv", "Calculando...", "Hoy", "Procesando"), viewModel.ultimaCarga)
        assertFalse(viewModel.mostrarDialogoConfirmacion)
        assertNull(viewModel.uriArchivoPendiente)
    }

    @Test
    @DisplayName("CONFIRMAR: SIN NOMBRE USA UNO POR DEFECTO")
    fun confirmar_sinNombre() {
        viewModel.archivoSeleccionadoDesdeDispositivo(archivo, "")

        viewModel.confirmarCarga()

        assertEquals("archivo_nuevo.csv", viewModel.ultimaCarga?.nombre)
    }
}
