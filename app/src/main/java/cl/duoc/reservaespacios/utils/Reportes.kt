package cl.duoc.reservaespacios.utils

import cl.duoc.reservaespacios.model.Reserva

data class ReporteUso(val reservas: Int, val asistentes: Int, val inasistencias: Int)

fun calcularReporte(reservas: List<Reserva>, espacio: String?, desde: String, hasta: String): ReporteUso {
    val delPeriodo = reservas.filter {
        (espacio == null || it.espacio == espacio) &&
                it.estado in listOf("Aprobada", "En uso", "Finalizada", "No asistió") &&
                numeroFecha(it.fecha) in numeroFecha(desde)..numeroFecha(hasta)
    }
    return ReporteUso(
        reservas = delPeriodo.size,
        asistentes = delPeriodo.filter { it.estado == "En uso" || it.estado == "Finalizada" }.sumOf { it.asistentes },
        inasistencias = delPeriodo.count { it.estado == "No asistió" }
    )
}
