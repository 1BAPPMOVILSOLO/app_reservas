package cl.duoc.reservaespacios.utils

import java.text.Normalizer

data class ClaseHorario(
    val espacio: String,
    val dia: String,
    val horario: String,
    val asignatura: String,
    val desde: String,
    val hasta: String
)

data class ResultadoCsv(val clases: List<ClaseHorario>, val errores: List<String>)

private val DIAS_CLASES = listOf("LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO")

fun leerHorarioCsv(texto: String): ResultadoCsv {
    val clases = mutableListOf<ClaseHorario>()
    val errores = mutableListOf<String>()

    texto.removePrefix("\uFEFF").lines().forEachIndexed { indice, linea ->
        if (linea.isBlank()) return@forEachIndexed
        val separador = if (';' in linea) ';' else ','
        val datos = linea.split(separador).map { it.trim().removeSurrounding("\"") }
        if (indice == 0 && datos[0].equals("espacio", ignoreCase = true)) return@forEachIndexed

        val error = errorDeLinea(datos)
        if (error != null) {
            errores.add("Línea ${indice + 1}: $error")
        } else {
            clases.add(
                ClaseHorario(
                    espacio = datos[0],
                    dia = sinTildes(datos[1]),
                    horario = "${horaConCero(datos[2])} - ${horaConCero(datos[3])}",
                    asignatura = datos[4],
                    desde = datos[5],
                    hasta = datos[6]
                )
            )
        }
    }
    return ResultadoCsv(clases, errores)
}

private fun errorDeLinea(datos: List<String>): String? = when {
    datos.size != 7 -> "tiene que tener 7 columnas"
    datos[0].isBlank() -> "falta el espacio"
    sinTildes(datos[1]) !in DIAS_CLASES -> "el día ${datos[1]} no es válido"
    !horaValida(horaConCero(datos[2])) || !horaValida(horaConCero(datos[3])) -> "la hora tiene que ser HH:mm"
    horaStringAMinutos(datos[2]) >= horaStringAMinutos(datos[3]) -> "la hora de término va después de la de inicio"
    datos[4].isBlank() -> "falta la asignatura"
    !fechaValida(datos[5]) || !fechaValida(datos[6]) -> "la fecha tiene que ser dd/MM/yyyy"
    numeroFecha(datos[5]) > numeroFecha(datos[6]) -> "la fecha de término va después de la de inicio"
    else -> null
}

private fun horaConCero(hora: String): String = hora.padStart(5, '0')

private fun sinTildes(texto: String): String =
    Normalizer.normalize(texto.trim().uppercase(), Normalizer.Form.NFD).replace(Regex("\\p{M}"), "")
