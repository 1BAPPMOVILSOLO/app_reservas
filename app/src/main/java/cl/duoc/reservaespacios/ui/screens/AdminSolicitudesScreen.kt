package cl.duoc.reservaespacios.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.duoc.reservaespacios.model.Reserva
import cl.duoc.reservaespacios.ui.componentes.SelectorEspacio
import cl.duoc.reservaespacios.ui.viewmodel.ReservasViewModel
import cl.duoc.reservaespacios.utils.fechaDesdeHoy
import cl.duoc.reservaespacios.utils.fechaValida
import cl.duoc.reservaespacios.utils.horaValida
import cl.duoc.reservaespacios.utils.numeroFecha

@Composable
fun AdminSolicitudesScreen(reservasViewModel: ReservasViewModel, modifier: Modifier = Modifier) {
    val pendientes = reservasViewModel.reservas.filter { it.estado == "Pendiente" }
    val revisadas = reservasViewModel.reservas.count { it.estado == "Aprobada" || it.estado == "Rechazada" }

    val hoy = numeroFecha(fechaDesdeHoy(0))
    val aprobadas = reservasViewModel.reservas
        .filter { it.estado == "Aprobada" && numeroFecha(it.fecha) >= hoy }
        .sortedBy { numeroFecha(it.fecha) }
    var reservaAModificar by remember { mutableStateOf<Reserva?>(null) }

    Column(modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
            Text(
                "Solicitudes",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(16.dp)
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CuadroNumero(pendientes.size, "Pendientes", Modifier.weight(1f))
                    CuadroNumero(revisadas, "Revisadas", Modifier.weight(1f))
                }
            }

            item {
                Text(
                    "Solicitudes pendientes",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (pendientes.isEmpty()) {
                item {
                    Text(
                        "No hay solicitudes pendientes",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(pendientes, key = { it.id }) { reserva ->
                TarjetaSolicitud(
                    reserva = reserva,
                    reservasViewModel = reservasViewModel,
                    onAprobar = { reservasViewModel.aprobar(reserva) },
                    onRechazar = { reservasViewModel.rechazar(reserva) },
                    modifier = Modifier.animateItem()
                )
            }

            item {
                Text(
                    "Próximas aprobadas",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(aprobadas, key = { it.id }) { reserva ->
                TarjetaAprobada(reserva, onModificar = { reservaAModificar = reserva })
            }
        }
    }

    reservaAModificar?.let { reserva ->
        DialogoModificar(
            reserva = reserva,
            espacios = reservasViewModel.espacios.filter { it.estado == "Disponible" }.map { it.nombre },
            onGuardar = { espacio, fecha, horario ->
                reservasViewModel.modificarReserva(reserva, espacio, fecha, horario)
                reservaAModificar = null
            },
            onCancelar = { reservaAModificar = null }
        )
    }
}

@Composable
private fun TarjetaAprobada(reserva: Reserva, onModificar: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(reserva.espacio, style = MaterialTheme.typography.titleMedium)
            Text("${reserva.fecha} · ${reserva.horario}", style = MaterialTheme.typography.bodySmall)
            Text(
                reserva.motivo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (reserva.historial.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    reserva.historial,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = onModificar) { Text("MODIFICAR") }
        }
    }
}

@Composable
private fun DialogoModificar(
    reserva: Reserva,
    espacios: List<String>,
    onGuardar: (espacio: String, fecha: String, horario: String) -> Unit,
    onCancelar: () -> Unit
) {
    var espacio by remember { mutableStateOf(reserva.espacio) }
    var fecha by remember { mutableStateOf(reserva.fecha) }
    var inicio by remember { mutableStateOf(reserva.horario.take(5)) }
    var termino by remember { mutableStateOf(reserva.horario.takeLast(5)) }

    val valido = fechaValida(fecha) && numeroFecha(fecha) >= numeroFecha(fechaDesdeHoy(0)) &&
            horaValida(inicio) && horaValida(termino) && inicio < termino

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Modificar reserva") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectorEspacio(seleccionado = espacio, opciones = espacios, onSeleccionar = { espacio = it })
                OutlinedTextField(fecha, { fecha = it }, label = { Text("Fecha (dd/MM/yyyy)") }, singleLine = true)
                OutlinedTextField(inicio, { inicio = it }, label = { Text("Inicio (HH:mm)") }, singleLine = true)
                OutlinedTextField(termino, { termino = it }, label = { Text("Término (HH:mm)") }, singleLine = true)
                if (!valido) {
                    Text(
                        "Revisa la fecha y las horas",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onGuardar(espacio, fecha, "$inicio - $termino") }, enabled = valido) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}

@Composable
fun CuadroNumero(numero: Int, texto: String, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("$numero", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(texto, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TarjetaSolicitud(
    reserva: Reserva,
    reservasViewModel: ReservasViewModel,
    onAprobar: () -> Unit,
    onRechazar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val usuario = reservasViewModel.usuarioPorCorreo(reserva.correoUsuario)
    val nombre = if (usuario != null) "${usuario.nombre} ${usuario.apellido}" else "Sin solicitante"
    val iniciales = if (usuario != null) (usuario.nombre.take(1) + usuario.apellido.take(1)).uppercase() else "?"
    val enEspera = reservasViewModel.listaDeEspera(reserva)
    val tope = reservasViewModel.hayTope(reserva)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(iniciales, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(nombre, style = MaterialTheme.typography.titleSmall)
                    Text(
                        usuario?.rol ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (enEspera > 0) {
                    Surface(color = Color(0xFFF4C8BB), shape = RoundedCornerShape(50)) {
                        Text(
                            "Lista de espera: $enEspera",
                            color = Color(0xFF802F1A),
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            Text(reserva.espacio, style = MaterialTheme.typography.titleMedium)
            Text(
                "${reserva.fecha} · ${reserva.horario}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                reserva.motivo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (reserva.asistentes > 0) {
                Text("${reserva.asistentes} asistentes", style = MaterialTheme.typography.bodySmall)
            }
            if (reserva.invitados.isNotEmpty()) {
                Text("Invitados: ${reserva.invitados}", style = MaterialTheme.typography.bodySmall)
            }

            if(tope){
                Spacer(modifier = Modifier.height(8.dp))
                Text("Ya hay una reserva aprobada en este bloque",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onAprobar,
                    enabled = !tope,
                    modifier = Modifier.weight(1f)) {
                    Text("APROBAR")
                }
                OutlinedButton(onClick = onRechazar, modifier = Modifier.weight(1f)) {
                    Text("RECHAZAR")
                }
            }
        }
    }
}
