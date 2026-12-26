package cl.duoc.reservaespacios.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.reservaespacios.ui.viewmodel.SolicitarReservaViewModel
import cl.duoc.reservaespacios.utils.BloqueHorario

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolicitarReservaScreen(
    viewModel: SolicitarReservaViewModel = viewModel (),
    modifier: Modifier = Modifier,
    // Parametros de navegacion iniciales
    espacioParam: String = "",
    fechaParam: String = "",
    horaInicioParam: String = "",
    capacidadParam: Int = 0,
    // Lambda
    onVolver: () -> Unit,
    onGuardarReserva: (espacio: String, fecha: String, horarioCompleto: String, motivo: String, asistentes: Int, invitados: String) -> Unit
) {

    // Inicializamos el ViewModel con los parámetros que recibe la pantalla cuando se abre
    LaunchedEffect (Unit) {
        viewModel.cargarDatosIniciales(espacioParam, fechaParam, horaInicioParam, capacidadParam)
    }

    // Estructura del SolicitarReserva
    Column (
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Encabezado
        Row (
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            IconButton (onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Text(
                text = "Solicitar Reserva",
                style = MaterialTheme.typography.headlineMedium,
            )
        }

        // Nombre del Espacio (Solo Lectura)
        OutlinedTextField(
            value = viewModel.espacio,
            onValueChange = {},
            readOnly = true,
            label = { Text("Espacio") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Fecha (Solo Lectura)
        OutlinedTextField(
            value = viewModel.fecha,
            onValueChange = {},
            readOnly = true,
            label = { Text("Fecha") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Hora de Inicio (Solo Lectura)
        OutlinedTextField(
            value = viewModel.horaInicio,
            onValueChange = {},
            readOnly = true,
            label = { Text("Hora de Inicio") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Hora de Fin
        SelectorHoraFin(
            horaFinSeleccionada = viewModel.horaFinSeleccionada,
            dropdownAbierto = viewModel.dropdownFinAbierto,
            bloquesDisponibles = viewModel.obtenerBloquesFinDisponibles(),
            onAlternarDropdown = { viewModel.alternarDropdownFin(it) },
            onSeleccionarHora = { viewModel.seleccionarHoraFin(it) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // horario completo
        Text(
            text = "Horario final: ${viewModel.obtenerHorarioFinal()}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(12.dp))

        // en el código sigue siendo motivo, pero en pantalla dice Actividad
        // para que sea igual al RF03
        OutlinedTextField(
            value = viewModel.motivo,
            onValueChange = { nuevoMotivo -> viewModel.cambiarMotivo(nuevoMotivo) },
            label = { Text("Actividad") },
            isError = viewModel.errorMotivo != null,
            supportingText = { viewModel.errorMotivo?.let { Text(it) } },
            trailingIcon = {if (viewModel.errorMotivo != null) Icon(Icons.Filled.Error, contentDescription = "Error")},
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Asistentes
        OutlinedTextField(
            value = viewModel.asistentes,
            onValueChange = { viewModel.cambiarAsistentes(it) },
            label = { Text("Cantidad de asistentes") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = viewModel.errorAsistentes != null,
            supportingText = {
                val ayuda = if (viewModel.capacidad > 0) "Máximo ${viewModel.capacidad} personas" else ""
                Text(viewModel.errorAsistentes ?: ayuda)
            },
            modifier = Modifier.fillMaxWidth()
        )

        // Invitados
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Invitados externos", modifier = Modifier.weight(1f))
            Switch(
                checked = viewModel.conInvitados,
                onCheckedChange = { viewModel.cambiarConInvitados(it) }
            )
        }

        if (viewModel.conInvitados) {
            SeccionInvitados(viewModel)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Botón Reservar
        Button (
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

@Composable
private fun SeccionInvitados(viewModel: SolicitarReservaViewModel) {
    Column(modifier = Modifier.fillMaxWidth()) {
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
            isError = viewModel.errorInvitado != null,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = viewModel.correoInvitado,
            onValueChange = { viewModel.cambiarCorreoInvitado(it) },
            label = { Text("Correo del invitado") },
            singleLine = true,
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
fun SelectorHoraFin(
    modifier: Modifier = Modifier,
    horaFinSeleccionada: String,
    dropdownAbierto: Boolean,
    bloquesDisponibles: List<BloqueHorario>,
    onAlternarDropdown: (Boolean) -> Unit,
    onSeleccionarHora: (String) -> Unit
) {
    ExposedDropdownMenuBox(
        expanded = dropdownAbierto,
        onExpandedChange = { onAlternarDropdown(it) },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = horaFinSeleccionada,
            onValueChange = {},
            readOnly = true,
            label = { Text("Hora de Fin (Seleccionable)") },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownAbierto)
            },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = dropdownAbierto,
            onDismissRequest = { onAlternarDropdown(false) }
        ) {
            bloquesDisponibles.forEach { bloque ->
                DropdownMenuItem(
                    text = { Text(bloque.horaFin) },
                    onClick = { onSeleccionarHora(bloque.horaFin) }
                )
            }
        }
    }
}
