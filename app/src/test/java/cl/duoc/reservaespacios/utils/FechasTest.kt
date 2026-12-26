package cl.duoc.reservaespacios.utils

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.util.Calendar

@DisplayName("PRUEBAS UNITARIAS DE LAS FECHAS Y HORARIOS")
class FechasTest {

    @Test
    @DisplayName("FECHA DESDE HOY: 0 ES HOY CON FORMATO dd/MM/yyyy")
    fun fechaDesdeHoy_hoy() {
        val hoy = Calendar.getInstance()
        val esperada = "%02d/%02d/%04d".format(
            hoy.get(Calendar.DAY_OF_MONTH), hoy.get(Calendar.MONTH) + 1, hoy.get(Calendar.YEAR)
        )

        assertEquals(esperada, fechaDesdeHoy(0))
    }

    @Test
    @DisplayName("NÚMERO DE FECHA: SIRVE PARA ORDENAR, CON Y SIN AÑO")
    fun numeroFecha_ok() {
        val anio = Calendar.getInstance().get(Calendar.YEAR) % 100

        assertEquals(261026, numeroFecha("26/10/2026"))
        assertEquals(anio * 10000 + 1026, numeroFecha("26/10"))
        assertTrue(numeroFecha("01/01/2027") > numeroFecha("31/12/2026"))
    }

    @Test
    @DisplayName("NÚMERO DE HORA: TOMA LA HORA DE INICIO Y SI NO ES HORA DA 0")
    fun numeroHora_ok() {
        assertEquals(1001, numeroHora("10:01 - 11:20"))
        assertEquals(0, numeroHora("hola"))
    }

    @Test
    @DisplayName("TEXTO DEL DÍA: HOY, MAÑANA O LA FECHA SIN AÑO")
    fun textoDia_ok() {
        assertEquals("Hoy", textoDia(fechaDesdeHoy(0)))
        assertEquals("Mañana", textoDia(fechaDesdeHoy(1)))
        assertEquals("01/01", textoDia("01/01/2099"))
        assertEquals("30/02", textoDia("30/02"))
    }

    @Test
    @DisplayName("SUMAR MINUTOS: 08:31 + 79 MIN = 09:50")
    fun sumarMins_ok() {
        assertEquals("09:50", sumarMins("08:31", 79))
        assertEquals("12:00", sumarMins("11:45", 15))
    }

    @Test
    @DisplayName("HORA A MINUTOS: 08:31 SON 511 Y SI ESTÁ MAL ES 0")
    fun horaStringAMinutos_ok() {
        assertEquals(511, horaStringAMinutos(" 08:31 "))
        assertEquals(0, horaStringAMinutos("0831"))
    }

    @Test
    @DisplayName("HORARIOS SE CRUZAN: SOLO SI UNO EMPIEZA ANTES DE QUE TERMINE EL OTRO")
    fun horariosSeCruzan_ok() {
        assertTrue(horariosSeCruzan("08:31 - 09:50", "08:31 - 09:50"))
        assertTrue(horariosSeCruzan("08:31 - 11:20", "10:01 - 11:20"))
        assertTrue(horariosSeCruzan("10:01 - 11:20", "08:31 - 11:20"))
        assertFalse(horariosSeCruzan("08:31 - 09:50", "10:01 - 11:20"))
        assertFalse(horariosSeCruzan("08:31 - 10:01", "10:01 - 11:20"))
    }

    @Test
    @DisplayName("HORA ACTUAL Y SALUDO TIENEN EL FORMATO CORRECTO")
    fun horaActual_y_saludo() {
        assertTrue(Regex("\\d{2}:\\d{2}").matches(horaActual()))
        assertTrue(saludoSegunHora() in listOf("Buenos días", "Buenas tardes", "Buenas noches"))
    }

    @Test
    @DisplayName("BLOQUES: SON 5 Y PARTEN A LAS 08:31")
    fun bloques() {
        assertEquals(5, BLOQUES_HORARIOS_BASE.size)
        assertEquals(BloqueHorario("08:31", "09:50"), BLOQUES_HORARIOS_BASE.first())
    }

    @Test
    @DisplayName("FECHA LARGA: COMO EN EL MOCKUP")
    fun fechaLarga_ok() {
        assertEquals("Martes, 20 de octubre", fechaLarga("20/10/2026"))
        assertEquals("sin fecha", fechaLarga("sin fecha"))
    }
}
