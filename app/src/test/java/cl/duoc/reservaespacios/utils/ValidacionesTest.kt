package cl.duoc.reservaespacios.utils

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("PRUEBAS UNITARIAS DE LAS VALIDACIONES")
class ValidacionesTest {

    @Test
    @DisplayName("CORREO: DOCENTE Y ADMINISTRATIVO DE DUOC SON VÁLIDOS")
    fun correo_valido() {
        assertNull(validarCorreo("nan.bernal@profesor.duoc.cl"))
        assertNull(validarCorreo("  AGAJARDO@DUOC.CL  "))
    }

    @Test
    @DisplayName("CORREO: VACÍO, MAL ESCRITO, DE ALUMNO O DE OTRO DOMINIO DAN ERROR")
    fun correo_invalido() {
        assertEquals("Ingresa tu correo", validarCorreo("   "))
        assertEquals("Ingresa un correo válido", validarCorreo("nancy.duoc.cl"))
        assertEquals("Esta app es solo para docentes y administrativos", validarCorreo("alumno@duocuc.cl"))
        assertEquals("Usa tu correo institucional Duoc Uc", validarCorreo("nancy@gmail.com"))
    }

    @Test
    @DisplayName("CONTRASEÑA: CON 6 CARACTERES Y UN NÚMERO ES VÁLIDA")
    fun password_valida() {
        assertNull(validarPassword("prueba1"))
    }

    @Test
    @DisplayName("CONTRASEÑA: VACÍA, CORTA O SIN NÚMERO DA ERROR")
    fun password_invalida() {
        assertEquals("Ingresa tu contraseña", validarPassword(""))
        assertEquals("Debe tener al menos 6 caracteres", validarPassword("ab1"))
        assertEquals("Debe tener al menos un número", validarPassword("sinnumero"))
    }

    @Test
    @DisplayName("NOMBRE DEL ESPACIO: OBLIGATORIO Y QUE NO SE REPITA")
    fun nombreEspacio() {
        assertNull(validarNombreEspacio("Sala S99", yaExiste = false))
        assertEquals("El nombre es obligatorio", validarNombreEspacio(" ", yaExiste = false))
        assertEquals("Ya existe un espacio con ese nombre", validarNombreEspacio("Sala S81", yaExiste = true))
    }

    @Test
    @DisplayName("CAPACIDAD: ENTRE 1 Y 500 PERSONAS")
    fun capacidad() {
        assertNull(validarCapacidad("40"))
        assertEquals("Ingresa la capacidad", validarCapacidad(""))
        assertEquals("Solo números", validarCapacidad("cuarenta"))
        assertEquals("Tiene que ser al menos 1 persona", validarCapacidad("0"))
        assertEquals("Máximo 500 personas", validarCapacidad("501"))
    }

    @Test
    @DisplayName("UBICACIÓN: OBLIGATORIA")
    fun ubicacion() {
        assertNull(validarUbicacion("Edificio Sur, piso 8"))
        assertEquals("Ingresa dónde está el espacio", validarUbicacion(""))
    }
}
