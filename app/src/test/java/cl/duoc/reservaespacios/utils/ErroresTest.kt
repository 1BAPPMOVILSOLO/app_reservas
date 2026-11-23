package cl.duoc.reservaespacios.utils

import okhttp3.ResponseBody
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

fun errorHttp(codigo: Int, cuerpo: String = ""): HttpException =
    HttpException(Response.error<Any>(codigo, ResponseBody.create(null, cuerpo)))

@DisplayName("PRUEBAS UNITARIAS DE LOS MENSAJES DE ERROR")
class ErroresTest {

    @Test
    @DisplayName("HTTP: USA EL MENSAJE \"ERROR\" QUE MANDA EL BACKEND")
    fun http_conError() {
        val error = errorHttp(409, """{"ERROR":"ESE HORARIO YA ESTÁ OCUPADO EN Sala S81"}""")

        assertEquals("ESE HORARIO YA ESTÁ OCUPADO EN Sala S81", error.aMensaje())
    }

    @Test
    @DisplayName("HTTP: SI ES UN ERROR DE VALIDACIÓN USA EL PRIMER CAMPO")
    fun http_validacion() {
        val error = errorHttp(400, """{"motivo":"EL MOTIVO ES OBLIGATORIO"}""")

        assertEquals("EL MOTIVO ES OBLIGATORIO", error.aMensaje())
    }

    @Test
    @DisplayName("HTTP: SIN CUERPO O CON ALGO QUE NO ES JSON MUESTRA EL CÓDIGO")
    fun http_sinMensaje() {
        assertEquals("Error del servidor (500)", errorHttp(500).aMensaje())
        assertEquals("Error del servidor (502)", errorHttp(502, "<html>").aMensaje())
    }

    @Test
    @DisplayName("SIN CONEXIÓN: IOException")
    fun sinConexion() {
        assertEquals("Sin conexión con el servidor", IOException().aMensaje())
    }

    @Test
    @DisplayName("CUALQUIER OTRO ERROR: MENSAJE GENÉRICO")
    fun otroError() {
        assertEquals("Ocurrió un error inesperado", IllegalStateException().aMensaje())
    }
}
