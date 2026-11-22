package cl.duoc.reservaespacios.utils

import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

fun Throwable.aMensaje(): String = when (this) {
    is HttpException -> mensajeDelBackend(this) ?: "Error del servidor (${code()})"
    is IOException -> "Sin conexión con el servidor"
    else -> "Ocurrió un error inesperado"
}

private fun mensajeDelBackend(error: HttpException): String? = try {
    val texto = error.response()?.errorBody()?.string()
    if (texto.isNullOrBlank()) {
        null
    } else {
        val json = JSONObject(texto)
        if (json.has("ERROR")) json.getString("ERROR")
        else json.keys().asSequence().firstOrNull()?.let { json.getString(it) }
    }
} catch (_: Exception) {
    null
}
