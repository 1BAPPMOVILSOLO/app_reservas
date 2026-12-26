package cl.duoc.reservaespacios.utils

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("PRUEBAS UNITARIAS DEL CSV DEL HORARIO")
class HorarioCsvTest {

    @Test
    @DisplayName("CSV: SALTA EL ENCABEZADO, QUITA TILDES Y COMPLETA LA HORA")
    fun csv_ok() {
        val resultado = leerHorarioCsv("espacio;dia;inicio;termino;asignatura;desde;hasta\nSala S81;Miércoles;8:31;9:50;DSY1105;01/03/2027;30/06/2027\n")

        assertTrue(resultado.errores.isEmpty())
        assertEquals(ClaseHorario("Sala S81", "MIERCOLES", "08:31 - 09:50", "DSY1105", "01/03/2027", "30/06/2027"), resultado.clases.single())
    }

    @Test
    @DisplayName("CSV: AVISA LA LÍNEA CON LA FECHA QUE NO EXISTE")
    fun csv_fechaMala() {
        val resultado = leerHorarioCsv("Sala S81,Lunes,08:31,09:50,DSY1105,31/02/2027,30/06/2027")

        assertEquals(listOf("Línea 1: la fecha tiene que ser dd/MM/yyyy"), resultado.errores)
    }

    @Test
    @DisplayName("TEXTO: LEE LAS TILDES DE UN CSV GUARDADO CON EXCEL")
    fun csv_windows() {
        assertEquals("Miércoles", textoDeCsv("Miércoles".toByteArray(charset("windows-1252"))))
    }
}
