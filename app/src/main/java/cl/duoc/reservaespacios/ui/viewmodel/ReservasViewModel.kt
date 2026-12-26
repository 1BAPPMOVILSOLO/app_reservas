package cl.duoc.reservaespacios.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.reservaespacios.data.repository.EspacioRepository
import cl.duoc.reservaespacios.data.repository.ReservaRepository
import cl.duoc.reservaespacios.data.repository.SesionRepository
import cl.duoc.reservaespacios.data.repository.UsuarioRepository
import cl.duoc.reservaespacios.data.room.AppDatabase
import cl.duoc.reservaespacios.model.Espacio
import cl.duoc.reservaespacios.model.Reserva
import cl.duoc.reservaespacios.model.Usuario
import cl.duoc.reservaespacios.utils.BLOQUES_HORARIOS_BASE
import cl.duoc.reservaespacios.utils.ClaseHorario
import cl.duoc.reservaespacios.utils.Recordatorios
import cl.duoc.reservaespacios.utils.aMensaje
import cl.duoc.reservaespacios.utils.fechaDesdeHoy
import cl.duoc.reservaespacios.utils.horaActual
import cl.duoc.reservaespacios.utils.horariosSeCruzan
import cl.duoc.reservaespacios.utils.mostrarNotificacion
import cl.duoc.reservaespacios.utils.numeroFecha
import cl.duoc.reservaespacios.utils.numeroHora
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

class ReservasViewModel @JvmOverloads constructor(
    application: Application,
    private val reservaRepository: ReservaRepository = ReservaRepository(AppDatabase.getInstance(application).reservaDao()),
    private val espacioRepository: EspacioRepository = EspacioRepository(AppDatabase.getInstance(application).espacioDao(), application.filesDir),
    private val usuarioRepository: UsuarioRepository = UsuarioRepository(AppDatabase.getInstance(application).usuarioDao()),
    private val sesionRepository: SesionRepository = SesionRepository(application),
    private val recordatorios: Recordatorios = Recordatorios(application)
) : AndroidViewModel(application) {

    val reservas = mutableStateListOf<Reserva>()

    var correoUsuario by mutableStateOf(sesionRepository.obtenerCorreo())
        private set

    var isModoOscuro by mutableStateOf(sesionRepository.obtenerModoOscuro())
        private set

    fun cambiarModoOscuro(esOscuro: Boolean) {
        isModoOscuro = esOscuro
        sesionRepository.guardarModoOscuro(esOscuro)
    }

    val usuarios = mutableStateListOf<Usuario>()

    val espacios = mutableStateListOf<Espacio>()

    var mensaje by mutableStateOf<String?>(null)
        private set

    fun limpiarMensaje() {
        mensaje = null
    }

    var pestanaActual by mutableStateOf("Inicio")

    private val _cargaUiState = MutableStateFlow<CargaUiState>(CargaUiState.Cargando)
    val cargaUiState : StateFlow<CargaUiState> = _cargaUiState.asStateFlow()

    val usuarioActual: Usuario?
        get() = usuarios.find {
            it.correo.equals(
                correoUsuario,
                ignoreCase = true
            )
        }

    val nombreUsuario: String get() = usuarioActual?.nombre ?: ""

    val proximaReserva : Reserva? get() {
        val hoy = numeroFecha(fechaDesdeHoy(0))
        return reservas.filter{
            it.correoUsuario.equals(correoUsuario, ignoreCase = true) &&
                    it.estado == "Aprobada" && numeroFecha(it.fecha) >= hoy
        }.minByOrNull { numeroFecha(it.fecha).toLong() * 10000 + numeroHora(it.horario) }
    }

    val espaciosDisponiblesHoy : List<Espacio> get() {
        val hoy = fechaDesdeHoy(0)
        val ocupados = reservas.filter{ it.fecha == hoy && it.estado in listOf("Aprobada", "En uso")}.map { it.espacio }
        val clases = reservas.filter { it.fecha == hoy && it.estado == "Clase" }
        return espacios.filter { espacio ->
            val clasesDelEspacio = clases.filter { it.espacio == espacio.nombre }
            val quedaBloque = BLOQUES_HORARIOS_BASE.any { bloque ->
                clasesDelEspacio.none { horariosSeCruzan(it.horario, "${bloque.horaInicio} - ${bloque.horaFin}") }
            }
            espacio.estado == "Disponible" && espacio.nombre !in ocupados && quedaBloque
        }
    }

    val misReservas : List<Reserva> get() = reservas.filter { it.correoUsuario.equals(correoUsuario, ignoreCase = true) }

    val inicialesUsuario: String
        get() {
            val usuario = usuarioActual
            return if (usuario != null) {
                (usuario.nombre.take(1) + usuario.apellido.take(1)).uppercase()
            } else {
                correoUsuario.substringBefore("@").split(".").take(2)
                    .joinToString("") { it.take(1).uppercase() }
            }
        }

    val rolUsuario: String get() = usuarioActual?.rol ?: ""

    val esAdmin: Boolean get() = rolUsuario == "Administrador"



    fun iniciarSesion(correo: String) {
        correoUsuario = correo
        sesionRepository.guardarCorreo(correo)
        cargarDatos()
    }

    fun cerrarSesion() {
        recordatorios.cancelar(misReservas)
        correoUsuario = ""
        pestanaActual = "Inicio"
        sesionRepository.cerrar()
    }

    // Funcion para la Foto de Perfil
    fun actualizarFotoUsuario(nuevaFoto: String) {
        val usuario = usuarioActual
        if (usuario != null) {
            val index = usuarios.indexOfFirst { it.correo.equals(usuario.correo, ignoreCase = true) }
            if (index != -1) {
                val usuarioActualizado = usuario.copy(foto = nuevaFoto)
                usuarios[index] = usuarioActualizado
                viewModelScope.launch {
                    try {
                        usuarioRepository.actualizarUsuario(usuarioActualizado)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        mensaje = "No se pudo guardar la foto: ${e.aMensaje()}"
                    }
                }
            }
        }
    }

    init {
        cargarDatos()
    }

    fun cargarDatos(){
        viewModelScope.launch {
            _cargaUiState.value = CargaUiState.Cargando
            try{
                val nuevasReservas = reservaRepository.cargarReservas()
                val nuevosEspacios = espacioRepository.cargarEspacios()
                val nuevosUsuarios = usuarioRepository.cargarUsuarios()
                reservas.clear()
                reservas.addAll(nuevasReservas)
                espacios.clear()
                espacios.addAll(nuevosEspacios)
                usuarios.clear()
                usuarios.addAll(nuevosUsuarios)
                avisarReservasRespondidas(nuevasReservas)
                recordatorios.programar(misReservas)
                _cargaUiState.value = CargaUiState.Listo
            } catch (e: CancellationException) {
                throw e
            } catch (_: IOException){
                mostrarGuardados()
            } catch (e: Exception){
                _cargaUiState.value = CargaUiState.Error(e.aMensaje())
            }
        }
    }

    private suspend fun mostrarGuardados() {
        val reservasGuardadas = reservaRepository.obtenerGuardadas()
        val usuariosGuardados = usuarioRepository.obtenerGuardados()
        if (reservasGuardadas.isEmpty() || usuariosGuardados.isEmpty()) {
            _cargaUiState.value = CargaUiState.SinConexion
            return
        }
        val espaciosGuardados = espacioRepository.obtenerGuardados()
        reservas.clear()
        reservas.addAll(reservasGuardadas)
        espacios.clear()
        espacios.addAll(espaciosGuardados)
        usuarios.clear()
        usuarios.addAll(usuariosGuardados)
        mensaje = "Sin conexión: se muestran los datos guardados"
        _cargaUiState.value = CargaUiState.Listo
    }

    fun refrescarReservas() {
        if (correoUsuario.isEmpty() || _cargaUiState.value != CargaUiState.Listo) return
        viewModelScope.launch {
            try {
                val nuevas = reservaRepository.cargarReservas()
                if (nuevas != reservas.toList()) {
                    reservas.clear()
                    reservas.addAll(nuevas)
                    avisarReservasRespondidas(nuevas)
                    recordatorios.programar(misReservas)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    private fun avisarReservasRespondidas(lista: List<Reserva>) {
        if (correoUsuario.isEmpty()) return

        val respondidas = lista.filter {
            it.correoUsuario.equals(correoUsuario, ignoreCase = true) && it.estado in listOf("Aprobada", "Rechazada")
        }
        val avisadas = sesionRepository.obtenerAvisadas(correoUsuario)

        if (avisadas != null) {
            respondidas.filter { it.id.toString() !in avisadas }.forEach { reserva ->
                mostrarNotificacionSistema(
                    "Reserva ${reserva.estado}",
                    "Tu reserva para ${reserva.espacio} el ${reserva.fecha} ha sido ${reserva.estado.lowercase()}."
                )
            }
        }

        sesionRepository.guardarAvisadas(correoUsuario, (avisadas ?: emptySet()) + respondidas.map { it.id.toString() })
    }

    private fun actualizar(reservaCambiada: Reserva, alGuardar: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                val guardada = reservaRepository.actualizar(reservaCambiada, correoUsuario)
                val index = reservas.indexOfFirst { it.id == guardada.id }
                if (index != -1) reservas[index] = guardada
                recordatorios.programar(misReservas)
                alGuardar()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensaje = e.aMensaje()
            }
        }
    }

    fun eliminar(reserva : Reserva){
        viewModelScope.launch {
            try{
                reservaRepository.eliminar(reserva)
                reservas.remove(reserva)
                mensaje = "Reserva eliminada"
            } catch (e: CancellationException){
                throw e
            } catch ( e: Exception){
                mensaje = e.aMensaje()
            }
        }
    }


    // Notificaciones del sistema sobre si fue aprobado o no una reserva

    private fun mostrarNotificacionSistema(titulo: String, mensaje: String) =
        mostrarNotificacion(getApplication<Application>(), titulo, mensaje)

    fun cancelar(reserva: Reserva) = actualizar(reserva.copy(estado = "Cancelada"))

    fun aprobar(reserva: Reserva) {

        if(hayTope(reserva)) return

        actualizar(reserva.copy(estado = "Aprobada")) {
            mensaje = "Reserva aprobada"
        }
    }

    fun rechazar(reserva: Reserva) {
        actualizar(reserva.copy(estado = "Rechazada")) {
            mensaje = "Reserva rechazada"
        }
    }

    fun registrarIngreso(reserva: Reserva) = actualizar(reserva.copy(estado = "En uso",
        horaIngreso = horaActual())
    )

    fun registrarSalida(reserva : Reserva) = actualizar(reserva.copy(estado = "Finalizada",
        horaSalida = horaActual())
    )

    fun modificarReserva(reserva: Reserva, espacio: String, fecha: String, horario: String) {
        val cambiada = reserva.copy(espacio = espacio, fecha = fecha, horario = horario)
        if (hayTope(cambiada)) {
            mensaje = "Ese horario ya está ocupado en $espacio"
            return
        }
        actualizar(cambiada) { mensaje = "Reserva modificada" }
    }

    fun cargarHorario(clases: List<ClaseHorario>, alTerminar: (cargado: Boolean, detalle: String) -> Unit) {
        viewModelScope.launch {
            try {
                val respuesta = reservaRepository.cargarHorario(correoUsuario, clases)
                val omitidos = if (respuesta.omitidos > 0) ", ${respuesta.omitidos} omitidos por tope" else ""
                alTerminar(true, "${respuesta.bloqueados} bloques ocupados por clases$omitidos")
                cargarDatos()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                alTerminar(false, e.aMensaje())
            }
        }
    }

    fun cambiarMantencion(espacio: Espacio) {
        val estado = if (espacio.estado == "Disponible") "En mantención" else "Disponible"
        viewModelScope.launch {
            try {
                val guardado = espacioRepository.actualizar(espacio.copy(estado = estado))
                val index = espacios.indexOfFirst { it.nombre == guardado.nombre }
                if (index != -1) espacios[index] = guardado
                mensaje = "${guardado.nombre}: ${guardado.estado.lowercase()}"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensaje = e.aMensaje()
            }
        }
    }

    fun agregarReserva(
        espacio: String,
        fecha: String,
        horario: String,
        motivo: String,
        asistentes: Int = 0,
        invitados: String = "",
        alGuardar: () -> Unit = {}
    ) {
        val nueva = Reserva(
            espacio = espacio,
            fecha = fecha,
            horario = horario,
            motivo = motivo,
            estado = "Pendiente",
            correoUsuario = correoUsuario,
            asistentes = asistentes,
            invitados = invitados
        )
        viewModelScope.launch {
            try {
                reservas.add(reservaRepository.agregar(nueva))
                mensaje = "Solicitud enviada"
                alGuardar()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensaje = e.aMensaje()
            }
        }
    }

    fun usuarioPorCorreo(correo: String): Usuario? =
        usuarios.find { it.correo.equals(correo, ignoreCase = true) }

    fun listaDeEspera(reserva: Reserva): Int = reservas.count {
        it.id < reserva.id && it.estado == "Pendiente" &&
                it.espacio == reserva.espacio && it.fecha == reserva.fecha && it.horario == reserva.horario
    }

    //problema q trate de solucionar con esto
    // el admin podía aprobar dos reservas en la misma sala, mismo día, mismo bloque, mismo mismo
    // la idea es q haya cero topes de horarios
    //tengo q llevarla después al adminSOlicituedesScreen
    fun hayTope(reserva: Reserva): Boolean = reservas.any{
        it.id != reserva.id && it.espacio == reserva.espacio &&
                it.fecha == reserva.fecha &&
                horariosSeCruzan(it.horario, reserva.horario) &&
                it.estado in listOf("Aprobada", "En uso", "Clase")
    }

    fun existeEspacio(nombre: String): Boolean =
        espacios.any { it.nombre.equals(nombre.trim(), ignoreCase = true) }

    fun agregarEspacio(
        nombre: String,
        capacidad: Int,
        equipamiento: String,
        ubicacion: String,
        estado: String,
        foto: Bitmap?
    ) {
        viewModelScope.launch {
            try {
                val rutaFoto = if (foto != null) espacioRepository.guardarFoto(nombre.trim(), foto) else ""
                val nuevo = Espacio(nombre.trim(), capacidad, equipamiento.trim(), ubicacion.trim(), estado, rutaFoto)
                espacios.add(espacioRepository.agregar(nuevo))
                mensaje = "Espacio guardado"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensaje = e.aMensaje()
            }
        }
    }

    // Retorna las notificaciones procesadas solo para el usuario actual
    val notificacionesUsuario: List<Notificacion>
        get() = reservas
            // Filtramos solo las reservas del usuario actual que ya fueron respondidas
            .filter { it.correoUsuario == correoUsuario && (it.estado == "Aprobada" || it.estado == "Rechazada") }
            // Las transformamos en objetos Notificacion
            .map { reserva ->
                val titulo = if (reserva.estado == "Aprobada") "Reserva Aprobada" else "Reserva Rechazada"
                val mensaje = "Su reserva para ${reserva.espacio} (${reserva.horario}) ha sido ${reserva.estado.lowercase()}."
                Notificacion(
                    titulo = titulo,
                    mensaje = mensaje,
                    fecha = reserva.fecha,
                    leida = true
                )
            }
            .reversed()
}

sealed interface CargaUiState{
    data object Cargando: CargaUiState
    data object Listo: CargaUiState
    data object SinConexion : CargaUiState
    data class Error(val mensaje: String) : CargaUiState
}

// Estructura de Notificacion ocupada en notificacionesUsuario
data class Notificacion(
    val titulo: String,
    val mensaje: String,
    val fecha: String,
    val leida: Boolean
)