package cl.duoc.reservaespacios.utils

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import cl.duoc.reservaespacios.model.Reserva

private const val MINUTOS_ANTES = 30

class Recordatorios(private val context: Context) {

    fun programar(reservas: List<Reserva>) {
        val alarmas = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        reservas.forEach { reserva ->
            val aviso = crearAviso(reserva)
            val momento = momentoRecordatorio(reserva)
            if (reserva.estado == "Aprobada" && momento != null && momento > System.currentTimeMillis()) {
                alarmas.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, momento, aviso)
            } else {
                alarmas.cancel(aviso)
            }
        }
    }

    fun cancelar(reservas: List<Reserva>) {
        val alarmas = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        reservas.forEach { alarmas.cancel(crearAviso(it)) }
    }

    private fun crearAviso(reserva: Reserva): PendingIntent {
        val intent = Intent(context, RecordatorioReceiver::class.java)
            .putExtra("texto", "Tu reserva en ${reserva.espacio} es a las ${reserva.horario.take(5)}.")
        return PendingIntent.getBroadcast(
            context, reserva.id, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

fun momentoRecordatorio(reserva: Reserva): Long? =
    milisDe(reserva.fecha, reserva.horario.take(5))?.minus(MINUTOS_ANTES * 60_000L)

class RecordatorioReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        mostrarNotificacion(context, "Recordatorio de reserva", intent.getStringExtra("texto") ?: return)
    }
}
