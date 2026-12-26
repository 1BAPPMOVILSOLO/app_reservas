package cl.duoc.reservaespacios.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.reservaespacios.model.Espacio
import cl.duoc.reservaespacios.ui.componentes.BarraTitulo
import cl.duoc.reservaespacios.ui.componentes.FotoEspacio
import cl.duoc.reservaespacios.ui.viewmodel.SolicitarReservaViewModel
import cl.duoc.reservaespacios.utils.fechaLarga

private val FormaCampo = RoundedCornerShape(8.dp)

@Composable
private fun coloresCampo() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    errorContainerColor = MaterialTheme.colorScheme.surface
)

@Composable
fun SolicitarReservaScreen(
    viewModel: SolicitarReservaViewModel = viewModel (),
    modifier: Modifier = Modifier,
    // Parametros de navegacion iniciales
    espacioParam: String = "",
    fechaParam: String = "",
    horaInicioParam: String = "",
    detalleEspacio: Espacio? = null,
    // Lambda
    onVolver: () -> Unit,
    onGuardarReserva: (espacio: String, fecha: String, horarioCompleto: String, motivo: String, asistentes: Int, invitados: String) -> Unit
) {

    // Inicializamos el ViewModel con los parámetros que recibe la pantalla cuando se abre
    LaunchedEffect (Unit) {
        viewModel.cargarDatosIniciales(espacioParam, fechaParam, horaInicioParam, detalleEspacio?.capacidad ?: 0)
    }

    // Estructura del SolicitarReserva
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        BarraTitulo("Solicitar reserva", onVolver = onVolver)

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            TarjetaEspacioElegido(viewModel.espacio, detalleEspacio)

            // Fecha (Solo Lectura)
            OutlinedTextField(
                value = fechaLarga(viewModel.fecha),
                onValueChange = {},
                readOnly = true,
                label = { Text("Fecha") },
                trailingIcon = { Icon(Icons.Filled.DateRange, contentDescription = null) },
                shape = FormaCampo,
                colors = coloresCampo(),
                modifier = Modifier.fillMaxWidth()
            )

            SelectorBloque(viewModel)

            // en el código sigue siendo motivo, pero en pantalla dice Actividad
            // para que sea igual al RF03
            OutlinedTextField(
                value = viewModel.motivo,
                onValueChange = { nuevoMotivo -> viewModel.cambiarMotivo(nuevoMotivo) },
                label = { Text("Actividad") },
                isError = viewModel.errorMotivo != null,
                supportingText = viewModel.errorMotivo?.let { { Text(it) } },
                trailingIcon = {if (viewModel.errorMotivo != null) Icon(Icons.Filled.Error, contentDescription = "Error")},
                shape = FormaCampo,
                colors = coloresCampo(),
                modifier = Modifier.fillMaxWidth()
            )

            // Asistentes
            OutlinedTextField(
                value = viewModel.asistentes,
                onValueChange = { viewModel.cambiarAsistentes(it) },
                label = { Text("Cantidad de asistentes") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = viewModel.errorAsistentes != null,
                supportingText = viewModel.errorAsistentes?.let { { Text(it) } },
                trailingIcon = {if (viewModel.errorAsistentes != null) Icon(Icons.Filled.Error, contentDescription = "Error")},
                shape = FormaCampo,
                colors = coloresCampo(),
                modifier = Modifier.fillMaxWidth()
            )

            // Invitados
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Invitados externos", style = MaterialTheme.typography.titleMedium, fontSize = 14.sp)
                    Text(
                        "Personas que no pertenecen a Duoc UC",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = viewModel.conInvitados,
                    onCheckedChange = { viewModel.cambiarConInvitados(it) }
                )
            }

            if (viewModel.conInvitados) {
                SeccionInvitados(viewModel)
            }

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "La solicitud quedará pendiente hasta que el administrador la apruebe.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }

            // Botón Solicitar
            Button(
                onClick = {
                    if (viewModel.validarFormulario()) {
                        onGuardarReserva(
                            viewModel.espacio,
                            viewModel.fecha,
                            viewModel.obtenerHorarioFinal(),
                            viewModel.motivo,
                            viewModel.asistentes.toInt(),
                            viewModel.obtenerInvitados()
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("SOLICITAR")
            }
        }
    }
}

@Composable
private fun TarjetaEspacioElegido(nombre: String, detalle: Espacio?) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            FotoEspacio(detalle?.foto ?: "", nombre, 48.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(nombre, style = MaterialTheme.typography.titleMedium)
                if (detalle != null) {
                    Text(
                        "${detalle.ubicacion} · Capacidad ${detalle.capacidad}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SeccionInvitados(viewModel: SolicitarReservaViewModel) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        viewModel.invitados.forEach { invitado ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${invitado.nombre} · ${invitado.correo}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { viewModel.quitarInvitado(invitado) }) { Text("Quitar") }
            }
        }
        OutlinedTextField(
            value = viewModel.nombreInvitado,
            onValueChange = { viewModel.cambiarNombreInvitado(it) },
            label = { Text("Nombre del invitado") },
            singleLine = true,
            shape = FormaCampo,
            colors = coloresCampo(),
            isError = viewModel.errorInvitado != null,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = viewModel.correoInvitado,
            onValueChange = { viewModel.cambiarCorreoInvitado(it) },
            label = { Text("Correo del invitado") },
            singleLine = true,
            shape = FormaCampo,
            colors = coloresCampo(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = viewModel.errorInvitado != null,
            supportingText = { viewModel.errorInvitado?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedButton(onClick = { viewModel.agregarInvitado() }, modifier = Modifier.fillMaxWidth()) {
            Text("AGREGAR INVITADO")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorBloque(viewModel: SolicitarReservaViewModel) {
    ExposedDropdownMenuBox(
        expanded = viewModel.dropdownFinAbierto,
        onExpandedChange = { viewModel.alternarDropdownFin(it) }
    ) {
        OutlinedTextField(
            value = viewModel.obtenerHorarioFinal().replace("-", "–"),
            onValueChange = {},
            readOnly = true,
            label = { Text("Bloque horario") },
            trailingIcon = { Icon(Icons.Filled.Schedule, contentDescription = "Elegir término") },
            shape = FormaCampo,
            colors = coloresCampo(),
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = viewModel.dropdownFinAbierto,
            onDismissRequest = { viewModel.alternarDropdownFin(false) }
        ) {
            viewModel.obtenerBloquesFinDisponibles().forEach { bloque ->
                DropdownMenuItem(
                    text = { Text("${viewModel.horaInicio} – ${bloque.horaFin}") },
                    onClick = { viewModel.seleccionarHoraFin(bloque.horaFin) }
                )
            }
        }
    }
}
