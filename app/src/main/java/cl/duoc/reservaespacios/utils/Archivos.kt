package cl.duoc.reservaespacios.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

const val PESO_MAXIMO_CSV = 10 * 1024 * 1024

fun nombreArchivo(context: Context, uri: Uri): String =
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    } ?: "horario.csv"

fun leerArchivo(context: Context, uri: Uri): ByteArray? = try {
    context.contentResolver.openInputStream(uri)?.use { entrada ->
        val salida = java.io.ByteArrayOutputStream()
        val parte = ByteArray(8192)
        var leidos = entrada.read(parte)
        while (leidos != -1 && salida.size() <= PESO_MAXIMO_CSV) {
            salida.write(parte, 0, leidos)
            leidos = entrada.read(parte)
        }
        salida.toByteArray()
    }
} catch (_: Exception) {
    null
}

fun textoDeCsv(bytes: ByteArray): String {
    val texto = bytes.toString(Charsets.UTF_8)
    return if ('\uFFFD' in texto) bytes.toString(charset("windows-1252")) else texto
}

fun textoPeso(bytes: Int): String = if (bytes < 1024 * 1024) "${(bytes + 1023) / 1024} KB" else "${bytes / (1024 * 1024)} MB"
