package cl.duoc.reservaespacios.utils

import cl.duoc.reservaespacios.model.Reserva
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("PRUEBAS UNITARIAS DE REPORTES E INGRESO")
class ReportesTest {

    private val base = Reserva(1, "Sala S81", "10/12/2026", "08:31 - 09:50", "Taller", "Finalizada", asistentes = 20)

    @Test
    @DisplayName("REPORTE: CUENTA SOLO EL ESPACIO Y EL PERÍODO, SIN CLASES")
    fun reporte() {
        val reservas = listOf(
            base,
            base.copy(id = 2, estado = "No asistió"),
            base.copy(id = 3, estado = "Clase"),
            base.copy(id = 4, espacio = "Anfiteatro"),
            base.copy(id = 5, fecha = "10/01/2026")
        )

        assertEquals(ReporteUso(2, 20, 1), calcularReporte(reservas, "Sala S81", "01/12/2026", "31/12/2026"))
        assertEquals(3, calcularReporte(reservas, null, "01/12/2026", "31/12/2026").reservas)
    }

    @Test
    @DisplayName("INGRESO: DESDE EL INICIO HASTA 10 MINUTOS DESPUÉS")
    fun ingreso() {
        fun puede(hora: String) = puedeRegistrarIngreso(base.fecha, base.horario, milisDe(base.fecha, hora)!!)

        assertFalse(puede("08:30"))
        assertTrue(puede("08:31"))
        assertTrue(puede("08:41"))
        assertFalse(puede("08:42"))
    }

    @Test
    @DisplayName("RECORDATORIO: 30 MINUTOS ANTES")
    fun recordatorio() {
        assertEquals(milisDe(base.fecha, "08:01"), momentoRecordatorio(base))
    }
}
