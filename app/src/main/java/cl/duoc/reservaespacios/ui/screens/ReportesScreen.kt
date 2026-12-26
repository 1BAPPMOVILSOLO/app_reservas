package cl.duoc.reservaespacios.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.duoc.reservaespacios.ui.componentes.BarraAdmin
import cl.duoc.reservaespacios.ui.componentes.SelectorEspacio
import cl.duoc.reservaespacios.ui.viewmodel.ReservasViewModel
import cl.duoc.reservaespacios.utils.calcularReporte
import cl.duoc.reservaespacios.utils.fechaDesdeHoy

private const val TODOS = "Todos los espacios"

@Composable
fun ReportesScreen(reservasViewModel: ReservasViewModel, onVolver: () -> Unit) {
    var espacio by remember { mutableStateOf(TODOS) }
    var dias by remember { mutableIntStateOf(30) }

    val desde = fechaDesdeHoy(-dias)
    val hasta = fechaDesdeHoy(0)
    val reporte = calcularReporte(
        reservasViewModel.reservas, espacio.takeIf { it != TODOS }, desde, hasta
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        BarraAdmin()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Encabezado
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
                Text(
                    "Reportes",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(48.dp))
            }

            SelectorEspacio(
                seleccionado = espacio,
                opciones = listOf(TODOS) + reservasViewModel.espacios.map { it.nombre },
                onSeleccionar = { espacio = it }
            )

            // Período
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(7 to "7 días", 30 to "30 días", 180 to "Semestre").forEach { (cantidad, texto) ->
                    FilterChip(
                        selected = dias == cantidad,
                        onClick = { dias = cantidad },
                        label = { Text(texto) }
                    )
                }
            }
            Text(
                "Del $desde al $hasta",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            CuadroNumero(reporte.reservas, "Reservas", Modifier.fillMaxWidth())
            CuadroNumero(reporte.asistentes, "Asistentes", Modifier.fillMaxWidth())
            CuadroNumero(reporte.inasistencias, "Inasistencias", Modifier.fillMaxWidth())
        }
    }
}
