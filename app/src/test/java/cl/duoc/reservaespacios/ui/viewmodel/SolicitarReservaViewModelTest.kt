package cl.duoc.reservaespacios.ui.viewmodel

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("PRUEBAS UNITARIAS DEL VIEWMODEL DE SOLICITAR RESERVA")
class SolicitarReservaViewModelTest {

    private lateinit var viewModel: SolicitarReservaViewModel

    @BeforeEach
    fun setUp() {
        viewModel = SolicitarReservaViewModel()
        viewModel.cargarDatosIniciales("Sala S81", "24-12-2099", "10:01", 25)
    }

    @Test
    @DisplayName("DATOS INICIALES: ARREGLA LA FECHA Y ELIGE EL PRIMER TÉRMINO POSIBLE")
    fun datosIniciales() {
        assertEquals("Sala S81", viewModel.espacio)
        assertEquals("24/12/2099", viewModel.fecha)
        assertEquals("10:01 - 11:20", viewModel.obtenerHorarioFinal())
        assertTrue(viewModel.inicializado)
    }

    @Test
    @DisplayName("DATOS INICIALES: SOLO SE CARGAN UNA VEZ (AL GIRAR LA PANTALLA NO SE PIERDE LO ESCRITO)")
    fun datosIniciales_unaVez() {
        viewModel.cambiarMotivo("Tutoría")

        viewModel.cargarDatosIniciales("Anfiteatro", "01-01-2099", "08:31")

        assertEquals("Sala S81", viewModel.espacio)
        assertEquals("Tutoría", viewModel.motivo)
    }

    @Test
    @DisplayName("BLOQUES DE TÉRMINO: SOLO LOS QUE TERMINAN DESPUÉS DEL INICIO")
    fun bloquesFin() {
        assertEquals(listOf("11:20", "12:50", "14:20", "15:50"), viewModel.obtenerBloquesFinDisponibles().map { it.horaFin })
    }

    @Test
    @DisplayName("HORA DE TÉRMINO: AL ELEGIRLA SE CIERRA LA LISTA")
    fun seleccionarHoraFin() {
        viewModel.alternarDropdownFin(true)
        assertTrue(viewModel.dropdownFinAbierto)

        viewModel.seleccionarHoraFin("14:20")

        assertFalse(viewModel.dropdownFinAbierto)
        assertEquals("10:01 - 14:20", viewModel.obtenerHorarioFinal())
    }

    @Test
    @DisplayName("MOTIVO Y ASISTENTES: OBLIGATORIOS, Y AL ESCRIBIR SE BORRA EL ERROR")
    fun obligatorios() {
        assertFalse(viewModel.validarFormulario())
        assertEquals("Ingrese la cantidad de asistentes.", viewModel.errorAsistentes)

        viewModel.cambiarMotivo("Tutoría")
        viewModel.cambiarAsistentes("25")

        assertNull(viewModel.errorMotivo)
        assertNull(viewModel.errorAsistentes)
        assertTrue(viewModel.validarFormulario())
    }

    @Test
    @DisplayName("ASISTENTES: NO PUEDEN SER MÁS QUE LA CAPACIDAD")
    fun sobreCapacidad() {
        viewModel.cambiarMotivo("Tutoría")
        viewModel.cambiarAsistentes("26")
        assertEquals("Supera la capacidad de la sala (25)", viewModel.errorAsistentes)

        assertFalse(viewModel.validarFormulario())
    }

    @Test
    @DisplayName("INVITADOS: PIDE NOMBRE Y CORREO, Y SOLO SE MANDAN SI ESTÁ MARCADO")
    fun invitados() {
        viewModel.cambiarConInvitados(true)
        viewModel.cambiarNombreInvitado("Ana Soto")
        viewModel.agregarInvitado()
        assertEquals("Ingrese un correo válido.", viewModel.errorInvitado)

        viewModel.cambiarCorreoInvitado("ana@correo.cl")
        viewModel.agregarInvitado()
        assertEquals("Ana Soto (ana@correo.cl)", viewModel.obtenerInvitados())

        viewModel.cambiarConInvitados(false)
        assertEquals("", viewModel.obtenerInvitados())
    }
}
