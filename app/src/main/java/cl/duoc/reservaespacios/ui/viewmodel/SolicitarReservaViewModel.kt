package cl.duoc.reservaespacios.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import cl.duoc.reservaespacios.utils.BLOQUES_HORARIOS_BASE
import cl.duoc.reservaespacios.utils.BloqueHorario

data class Invitado(val nombre: String, val correo: String)

class SolicitarReservaViewModel : ViewModel() {

    // Estados del formulario
    var espacio by mutableStateOf("")
        private set
    var fecha by mutableStateOf("")
        private set
    var horaInicio by mutableStateOf("")
        private set
    var horaFinSeleccionada by mutableStateOf("")
        private set
    var motivo by mutableStateOf("")
        private set

    // Control de Dropdown
    var dropdownFinAbierto by mutableStateOf(false)
        private set

    // Estado de carga inicial
    var inicializado by mutableStateOf(false)
        private set

    //
    var errorMotivo by mutableStateOf<String?>(null)
        private set

    var capacidad by mutableIntStateOf(0)
        private set
    var asistentes by mutableStateOf("")
        private set
    var errorAsistentes by mutableStateOf<String?>(null)
        private set
    var conInvitados by mutableStateOf(false)
        private set
    var nombreInvitado by mutableStateOf("")
        private set
    var correoInvitado by mutableStateOf("")
        private set
    var errorInvitado by mutableStateOf<String?>(null)
        private set
    val invitados = mutableStateListOf<Invitado>()

    fun cambiarAsistentes(texto: String) {
        asistentes = texto.filter { it.isDigit() }.take(3)
        errorAsistentes = errorCapacidad()
    }

    private fun errorCapacidad(): String? {
        val cantidad = asistentes.toIntOrNull() ?: 0
        return if (capacidad in 1 until cantidad) "Supera la capacidad de la sala ($capacidad)" else null
    }

    fun cambiarConInvitados(activo: Boolean) {
        conInvitados = activo
        errorInvitado = null
    }

    fun cambiarNombreInvitado(nombre: String) {
        nombreInvitado = nombre.take(60)
        errorInvitado = null
    }

    fun cambiarCorreoInvitado(correo: String) {
        correoInvitado = correo.take(80)
        errorInvitado = null
    }

    fun agregarInvitado() {
        val nombre = nombreInvitado.trim()
        val correo = correoInvitado.trim()
        val nuevo = Invitado(nombre, correo)
        errorInvitado = when {
            nombre.isEmpty() -> "Ingrese el nombre del invitado."
            !Regex("[^@\\s]+@[^@\\s]+\\.[^@\\s]+").matches(correo) -> "Ingrese un correo válido."
            textoInvitados(invitados + nuevo).length > 1000 -> "No se pueden agregar más invitados."
            else -> null
        }
        if (errorInvitado == null) {
            invitados.add(nuevo)
            nombreInvitado = ""
            correoInvitado = ""
        }
    }

    fun quitarInvitado(invitado: Invitado) {
        invitados.remove(invitado)
    }

    private fun textoInvitados(lista: List<Invitado>) = lista.joinToString("; ") { "${it.nombre} (${it.correo})" }

    fun obtenerInvitados(): String = if (conInvitados) textoInvitados(invitados) else ""

    fun validarFormulario(): Boolean {
        val cantidad = asistentes.toIntOrNull() ?: 0
        errorMotivo = if (motivo.isBlank()) "Por favor, ingrese la actividad de la reserva." else null
        errorAsistentes = if (cantidad < 1) "Ingrese la cantidad de asistentes." else errorCapacidad()
        errorInvitado = if (conInvitados && invitados.isEmpty()) "Agregue al menos un invitado." else null
        return errorMotivo == null && errorAsistentes == null && errorInvitado == null
    }

    fun cargarDatosIniciales(espacioParam: String, fechaParam: String, horaInicioParam: String, capacidadParam: Int = 0) {
        if (!inicializado) {
            espacio = espacioParam
            fecha = fechaParam.replace("-", "/")
            horaInicio = horaInicioParam
            capacidad = capacidadParam
            horaFinSeleccionada = obtenerBloquesFinDisponibles().firstOrNull()?.horaFin ?: BLOQUES_HORARIOS_BASE.first().horaFin
            inicializado = true
        }
    }

    // Retorna los bloques de fin que sean mayores o iguales a la hora de inicio seleccionada usando BLOQUES_HORARIOS_BASE
    fun obtenerBloquesFinDisponibles(): List<BloqueHorario> {
        return BLOQUES_HORARIOS_BASE.filter { it.horaFin >= horaInicio }
    }

    // Funciones para interactuar con la interfaz
    fun cambiarMotivo(nuevoMotivo: String) {
        motivo = nuevoMotivo
        errorMotivo = null
    }

    fun alternarDropdownFin(abierto: Boolean) {
        dropdownFinAbierto = abierto
    }

    fun seleccionarHoraFin(nuevaHoraFin: String) {
        horaFinSeleccionada = nuevaHoraFin
        dropdownFinAbierto = false
    }

    // Retorna el string con el formato "08:31 - 09:50" para guardar en la base de datos
    fun obtenerHorarioFinal(): String {
        return "$horaInicio - $horaFinSeleccionada"
    }
}