package cl.duoc.reservaespacios.ui.viewmodel

import cl.duoc.reservaespacios.data.repository.FeriadoRepository
import cl.duoc.reservaespacios.model.Feriado
import cl.duoc.reservaespacios.model.Reserva
import cl.duoc.reservaespacios.utils.BloqueHorario
import cl.duoc.reservaespacios.utils.fechaDesdeHoy
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import java.io.IOException
import java.util.Calendar
import java.util.TimeZone

@ExtendWith(MainDispatcherExtension::class)
@DisplayName("PRUEBAS UNITARIAS DEL VIEWMODEL DEL CALENDARIO")
class CalendarioEspacioViewModelTest {

    private val SALA = "Sala S81"
    private val MANANA = fechaDesdeHoy(1)
    private val FERIADO = fechaDesdeHoy(2)
    private val bloque = BloqueHorario("10:01", "11:20")

    private lateinit var feriadoRepository: FeriadoRepository
    private lateinit var viewModel: CalendarioEspacioViewModel

    @BeforeEach
    fun setUp() {
        feriadoRepository = mockk()
        coEvery { feriadoRepository.obtenerFeriados(any()) } returns listOf(Feriado(FERIADO, "Feriado de prueba"))
        viewModel = CalendarioEspacioViewModel(feriadoRepository)
    }

    private fun reserva(estado: String, horario: String = "10:01 - 11:20", fecha: String = MANANA) =
        Reserva(1, SALA, fecha, horario, "Clase", estado, "nan.bernal@profesor.duoc.cl")

    @Test
    @DisplayName("FERIADOS: AL ABRIR PIDE ESTE AÑO Y EL SIGUIENTE A LA API EXTERNA")
    fun cargarFeriados() {
        val anio = Calendar.getInstance().get(Calendar.YEAR)

        assertEquals("Feriado de prueba", viewModel.nombreFeriado(FERIADO))
        assertNull(viewModel.nombreFeriado(MANANA))
        coVerify { feriadoRepository.obtenerFeriados(anio) }
        coVerify { feriadoRepository.obtenerFeriados(anio + 1) }
    }

    @Test
    @DisplayName("FERIADOS: SI LA API FALLA EL CALENDARIO SIGUE SIN FERIADOS")
    fun cargarFeriados_falla() {
        coEvery { feriadoRepository.obtenerFeriados(any()) } throws IOException()

        val sinInternet = CalendarioEspacioViewModel(feriadoRepository)

        assertTrue(sinInternet.feriados.isEmpty())
    }

    @Test
    @DisplayName("BLOQUE: FERIADO NO SE PUEDE RESERVAR")
    fun bloque_feriado() {
        viewModel.cambiarFechaSeleccionada(FERIADO)

        assertEquals("Feriado", viewModel.obtenerEstadoBloque(bloque, SALA, emptyList()))
    }

    @Test
    @DisplayName("BLOQUE: LIBRE ESTÁ DISPONIBLE")
    fun bloque_disponible() {
        viewModel.cambiarFechaSeleccionada(MANANA)

        assertEquals("Disponible", viewModel.obtenerEstadoBloque(bloque, SALA, emptyList()))
    }

    @Test
    @DisplayName("BLOQUE: MUESTRA EL ESTADO DE LA RESERVA QUE SE CRUZA")
    fun bloque_reservado() {
        viewModel.cambiarFechaSeleccionada(MANANA)

        assertEquals("Aprobada", viewModel.obtenerEstadoBloque(bloque, SALA, listOf(reserva("Aprobada"))))
        assertEquals("Pendiente", viewModel.obtenerEstadoBloque(bloque, SALA, listOf(reserva("Pendiente", "08:31 - 11:20"))))
        assertEquals("En uso", viewModel.obtenerEstadoBloque(bloque, SALA, listOf(reserva("En uso"))))
    }

    @Test
    @DisplayName("BLOQUE: CANCELADAS, OTRA SALA U OTRO DÍA NO LO OCUPAN")
    fun bloque_noOcupado() {
        viewModel.cambiarFechaSeleccionada(MANANA)
        val reservas = listOf(
            reserva("Cancelada"),
            reserva("Aprobada").copy(espacio = "Anfiteatro"),
            reserva("Aprobada", fecha = fechaDesdeHoy(3)),
            reserva("Aprobada", horario = "08:31 - 09:50")
        )

        assertEquals("Disponible", viewModel.obtenerEstadoBloque(bloque, SALA, reservas))
    }

    @Test
    @DisplayName("BLOQUE: UNA RESERVA GUARDADA SIN AÑO TAMBIÉN CUENTA")
    fun bloque_fechaSinAnio() {
        viewModel.cambiarFechaSeleccionada(MANANA)

        val sinAnio = reserva("Aprobada", fecha = MANANA.substringBeforeLast("/"))

        assertEquals("Aprobada", viewModel.obtenerEstadoBloque(bloque, SALA, listOf(sinAnio)))
    }

    @Test
    @DisplayName("BLOQUE: HOY, SI LA HORA YA PASÓ, ESTÁ EXPIRADO")
    fun bloque_pasado() {
        viewModel.cambiarFechaSeleccionada(fechaDesdeHoy(0))

        assertEquals("Pasado", viewModel.obtenerEstadoBloque(BloqueHorario("00:00", "00:01"), SALA, emptyList()))
    }

    @Test
    @DisplayName("MESES: SE PUEDE AVANZAR HASTA 12 Y NO RETROCEDER ANTES DE HOY")
    fun meses() {
        viewModel.retrocederMes()
        assertEquals(0, viewModel.mesActualOffset)

        repeat(15) { viewModel.avanzarMes() }
        assertEquals(12, viewModel.mesActualOffset)

        viewModel.retrocederMes()
        assertEquals(11, viewModel.mesActualOffset)
    }

    @Test
    @DisplayName("DÍAS DEL MES: UNO POR DÍA, Y HOY NO ES PASADO")
    fun diasDelMes() {
        val dias = viewModel.generarDiasDelMes()
        val hoy = dias.first { it.fechaCompleta == fechaDesdeHoy(0) }

        assertEquals(Calendar.getInstance().getActualMaximum(Calendar.DAY_OF_MONTH), dias.size)
        assertFalse(hoy.esPasado)
        assertEquals(fechaDesdeHoy(0), viewModel.fechaSeleccionada)
    }

    @Test
    @DisplayName("TEXTO DEL MES: PARTE CON MAYÚSCULA Y TIENE EL AÑO")
    fun textoMesAnio() {
        val texto = viewModel.obtenerTextoMesAnio()

        assertTrue(texto.first().isUpperCase())
        assertTrue(texto.endsWith(Calendar.getInstance().get(Calendar.YEAR).toString()))
    }

    @Test
    @DisplayName("DATE PICKER: SELECCIONA LA FECHA Y SE MUEVE A ESE MES")
    fun seleccionarDesdePicker() {
        val enDosMeses = Calendar.getInstance().apply { add(Calendar.MONTH, 2); set(Calendar.DAY_OF_MONTH, 15) }
        val millis = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(enDosMeses.get(Calendar.YEAR), enDosMeses.get(Calendar.MONTH), 15)
        }.timeInMillis

        viewModel.seleccionarFechaDesdePicker(millis)

        val esperada = "15/%02d/%04d".format(enDosMeses.get(Calendar.MONTH) + 1, enDosMeses.get(Calendar.YEAR))
        assertEquals(esperada, viewModel.fechaSeleccionada)
        assertEquals(2, viewModel.mesActualOffset)
    }
}
