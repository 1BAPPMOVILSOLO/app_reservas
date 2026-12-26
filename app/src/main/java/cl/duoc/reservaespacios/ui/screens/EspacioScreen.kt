package cl.duoc.reservaespacios.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import cl.duoc.reservaespacios.model.Espacio
import cl.duoc.reservaespacios.model.listaEquipamiento
import cl.duoc.reservaespacios.ui.componentes.BarraTitulo
import cl.duoc.reservaespacios.ui.componentes.FotoEspacio
import cl.duoc.reservaespacios.ui.viewmodel.ReservasViewModel

@Composable
fun EspacioScreen(
    navController: NavController,
    reservasViewModel: ReservasViewModel,
    modifier: Modifier = Modifier
) {
    EspacioScreenContent(
        espacios = reservasViewModel.espacios,
        onVerCalendario = { espacioNombre ->
            navController.navigate("calendarioEspacio/$espacioNombre")
        },
        esAdmin = reservasViewModel.esAdmin,
        onCambiarMantencion = { reservasViewModel.cambiarMantencion(it) },
        modifier = modifier
    )
}

@Composable
fun EspacioScreenContent(
    espacios: List<Espacio>,
    onVerCalendario: (String) -> Unit,
    esAdmin: Boolean = false,
    onCambiarMantencion: (Espacio) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var buscarEspacio by remember { mutableStateOf("") }
    var capacidadMinimaFilter by remember { mutableIntStateOf(0) }

    // Opciones de capacidad rápida para filtrar
    val opcionesCapacidad = listOf(10, 20, 30, 40)

    var equipamientoFilter by remember { mutableStateOf("") }
    val opcionesEquipamiento = espacios.flatMap { it.listaEquipamiento() }.distinct().sorted()

    val espaciosFiltrados = espacios.filter { espacio ->
        val coincideTexto = espacio.nombre.contains(buscarEspacio, ignoreCase = true) ||
                espacio.equipamiento.contains(buscarEspacio, ignoreCase = true) ||
                espacio.ubicacion.contains(buscarEspacio, ignoreCase = true)

        val coincideCapacidad = espacio.capacidad >= capacidadMinimaFilter

        val coincideEquipamiento = equipamientoFilter.isEmpty() || equipamientoFilter in espacio.listaEquipamiento()

        coincideTexto && coincideCapacidad && coincideEquipamiento
    }

    val disponibles = espaciosFiltrados.count { it.estado == "Disponible" }
    val sinFiltros = capacidadMinimaFilter == 0 && equipamientoFilter.isEmpty()

    Column(modifier = modifier.fillMaxSize()) {
        BarraTitulo("Espacios")

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                OutlinedTextField(
                    value = buscarEspacio,
                    onValueChange = { buscarEspacio = it },
                    placeholder = { Text("Buscar espacio") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.secondary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Filtros
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipFiltro(
                        texto = "Todos",
                        seleccionado = sinFiltros,
                        onClick = {
                            capacidadMinimaFilter = 0
                            equipamientoFilter = ""
                        }
                    )
                    ChipMenu(
                        texto = if (capacidadMinimaFilter == 0) "Capacidad" else "≥ $capacidadMinimaFilter",
                        seleccionado = capacidadMinimaFilter != 0,
                        opciones = opcionesCapacidad.map { "$it personas o más" },
                        onElegir = { capacidadMinimaFilter = opcionesCapacidad[it] }
                    )
                    ChipMenu(
                        texto = equipamientoFilter.ifEmpty { "Equipamiento" },
                        seleccionado = equipamientoFilter.isNotEmpty(),
                        opciones = opcionesEquipamiento,
                        onElegir = { equipamientoFilter = opcionesEquipamiento[it] },
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }

            item {
                Text(
                    text = if (disponibles == 1) "1 espacio disponible" else "$disponibles espacios disponibles",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(espaciosFiltrados, key = { it.nombre }) { espacio ->
                TarjetaEspacio(
                    espacio = espacio,
                    esAdmin = esAdmin,
                    onVerCalendario = { onVerCalendario(espacio.nombre) },
                    onCambiarMantencion = { onCambiarMantencion(espacio) }
                )
            }
        }
    }
}

@Composable
private fun ChipFiltro(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    conMenu: Boolean = false
) {
    FilterChip(
        selected = seleccionado,
        onClick = onClick,
        label = { Text(texto, maxLines = 1) },
        leadingIcon = if (seleccionado) {
            { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
        } else null,
        trailingIcon = if (conMenu) {
            { Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(16.dp)) }
        } else null,
        shape = RoundedCornerShape(8.dp),
        colors = FilterChipDefaults.filterChipColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    )
}

@Composable
private fun ChipMenu(
    texto: String,
    seleccionado: Boolean,
    opciones: List<String>,
    onElegir: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var abierto by remember { mutableStateOf(false) }

    Box(modifier) {
        ChipFiltro(texto, seleccionado, onClick = { abierto = true }, conMenu = true)
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            opciones.forEachIndexed { indice, opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        onElegir(indice)
                        abierto = false
                    }
                )
            }
        }
    }
}

@Composable
private fun TarjetaEspacio(
    espacio: Espacio,
    esAdmin: Boolean,
    onVerCalendario: () -> Unit,
    onCambiarMantencion: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FotoEspacio(espacio.foto, espacio.nombre, 76.dp)

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            espacio.nombre,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        EtiquetaEstado(espacio.estado)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.People,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "${espacio.capacidad} personas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        espacio.equipamiento.ifEmpty { espacio.ubicacion },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedButton(
                onClick = onVerCalendario,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("VER DISPONIBILIDAD")
            }

            if (esAdmin) {
                TextButton(onClick = onCambiarMantencion, modifier = Modifier.fillMaxWidth()) {
                    Text(if (espacio.estado == "Disponible") "Poner en mantención" else "Habilitar")
                }
            }
        }
    }
}

@Composable
private fun EtiquetaEstado(estado: String) {
    val claro = if (estado == "Disponible") Color(0xFFD0E6C0) else Color(0xFFF4C8BB)
    val fuerte = if (estado == "Disponible") Color(0xFF31570E) else Color(0xFF802F1A)
    val oscuro = MaterialTheme.colorScheme.background.luminance() < 0.5f

    Surface(color = if (oscuro) fuerte else claro, shape = RoundedCornerShape(6.dp)) {
        Text(
            estado,
            color = if (oscuro) claro else fuerte,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
