package cl.duoc.reservaespacios.ui.viewmodel

import android.app.Application
import cl.duoc.reservaespacios.data.remote.dto.HorarioRespuesta
import cl.duoc.reservaespacios.data.repository.EspacioRepository
import cl.duoc.reservaespacios.data.repository.ReservaRepository
import cl.duoc.reservaespacios.data.repository.SesionRepository
import cl.duoc.reservaespacios.data.repository.UsuarioRepository
import cl.duoc.reservaespacios.model.Espacio
import cl.duoc.reservaespacios.model.Reserva
import cl.duoc.reservaespacios.model.Usuario
import cl.duoc.reservaespacios.utils.errorHttp
import cl.duoc.reservaespacios.utils.fechaDesdeHoy
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import java.io.IOException

@ExtendWith(MainDispatcherExtension::class)
@DisplayName("PRUEBAS UNITARIAS DEL VIEWMODEL DE RESERVAS")
class ReservasViewModelTest {

    private val NANCY = "nan.bernal@profesor.duoc.cl"
    private val JAVIER = "jav.pena@profesor.duoc.cl"
    private val ADMIN = "fra.admin@duoc.cl"

    private val HOY = fechaDesdeHoy(0)
    private val MANANA = fechaDesdeHoy(1)

    private val usuarios = listOf(
        Usuario(NANCY, "Nancy", "Bernal", "Docente", ""),
        Usuario(ADMIN, "Francisco", "Soto", "Administrador", "")
    )
    private val espacios = listOf(
        Espacio("Sala S81", 25, "Proyector", "Edificio Sur, piso 8"),
        Espacio("Anfiteatro", 120, "Audio", "Edificio Central"),
        Espacio("Set TV", 15, "Cámaras", "Edificio Norte", estado = "Mantención")
    )
    private val reservas = listOf(
        Reserva(1, "Sala S81", HOY, "14:31 - 15:50", "Clase", "Aprobada", NANCY),
        Reserva(2, "Sala S81", MANANA, "10:01 - 11:20", "Ayudantía", "Aprobada", NANCY),
        Reserva(3, "Anfiteatro", fechaDesdeHoy(3), "08:31 - 09:50", "Charla", "Pendiente", NANCY),
        Reserva(4, "Anfiteatro", fechaDesdeHoy(3), "08:31 - 09:50", "Ensayo", "Pendiente", JAVIER),
        Reserva(5, "Sala S81", fechaDesdeHoy(-2), "08:31 - 09:50", "Prueba", "Rechazada", NANCY)
    )

    private lateinit var reservaRepository: ReservaRepository
    private lateinit var espacioRepository: EspacioRepository
    private lateinit var usuarioRepository: UsuarioRepository
    private lateinit var sesionRepository: SesionRepository
    private lateinit var viewModel: ReservasViewModel

    @BeforeEach
    fun setUp() {
        reservaRepository = mockk()
        espacioRepository = mockk()
        usuarioRepository = mockk()
        sesionRepository = mockk(relaxed = true)

        coEvery { reservaRepository.cargarReservas() } returns reservas
        coEvery { espacioRepository.cargarEspacios() } returns espacios
        coEvery { usuarioRepository.cargarUsuarios() } returns usuarios
        coEvery { reservaRepository.actualizar(any(), any()) } answers { firstArg() }

        coEvery { reservaRepository.obtenerGuardadas() } returns emptyList()
        coEvery { espacioRepository.obtenerGuardados() } returns emptyList()
        coEvery { usuarioRepository.obtenerGuardados() } returns emptyList()

        every { sesionRepository.obtenerCorreo() } returns NANCY
        every { sesionRepository.obtenerModoOscuro() } returns false
        every { sesionRepository.obtenerAvisadas(any()) } returns setOf("1", "2", "5")

        viewModel = crearViewModel()
    }

    private fun crearViewModel() = ReservasViewModel(
        mockk<Application>(relaxed = true), reservaRepository, espacioRepository, usuarioRepository, sesionRepository
    )

    @Test
    @DisplayName("CARGAR DATOS: LLENA LAS LISTAS Y QUEDA LISTO")
    fun cargarDatos_ok() {
        assertEquals(5, viewModel.reservas.size)
        assertEquals(3, viewModel.espacios.size)
        assertEquals(2, viewModel.usuarios.size)
        assertEquals(CargaUiState.Listo, viewModel.cargaUiState.value)
    }

    @Test
    @DisplayName("CARGAR DATOS: SIN CONEXIÓN QUEDA EN SinConexion")
    fun cargarDatos_sinConexion() {
        coEvery { reservaRepository.cargarReservas() } throws IOException()

        val vm = crearViewModel()

        assertEquals(CargaUiState.SinConexion, vm.cargaUiState.value)
        assertTrue(vm.reservas.isEmpty())
    }

    @Test
    @DisplayName("CARGAR DATOS: SIN CONEXIÓN MUESTRA LO GUARDADO EN ROOM")
    fun cargarDatos_guardados() {
        coEvery { reservaRepository.cargarReservas() } throws IOException()
        coEvery { reservaRepository.obtenerGuardadas() } returns reservas
        coEvery { espacioRepository.obtenerGuardados() } returns espacios
        coEvery { usuarioRepository.obtenerGuardados() } returns usuarios

        val vm = crearViewModel()

        assertEquals(CargaUiState.Listo, vm.cargaUiState.value)
        assertEquals(5, vm.reservas.size)
        assertEquals("Sin conexión: se muestran los datos guardados", vm.mensaje)
    }

    @Test
    @DisplayName("REFRESCAR: TRAE LOS CAMBIOS DEL BACKEND")
    fun refrescar() {
        coEvery { reservaRepository.cargarReservas() } returns reservas.take(2)

        viewModel.refrescarReservas()

        assertEquals(2, viewModel.reservas.size)
    }

    @Test
    @DisplayName("MODIFICAR: SI HAY TOPE NO LLAMA AL BACKEND, SI NO GUARDA EL CAMBIO")
    fun modificar() {
        viewModel.modificarReserva(reservas[0], "Sala S81", MANANA, "10:01 - 11:20")
        coVerify(exactly = 0) { reservaRepository.actualizar(any(), any()) }

        viewModel.modificarReserva(reservas[0], "Sala S81", MANANA, "13:01 - 14:20")
        assertEquals("13:01 - 14:20", viewModel.reservas.first { it.id == 1 }.horario)
        coVerify { reservaRepository.actualizar(any(), NANCY) }
    }

    @Test
    @DisplayName("CARGAR HORARIO: AVISA CUÁNTOS BLOQUES QUEDARON")
    fun cargarHorario() {
        coEvery { reservaRepository.cargarHorario(any(), any()) } returns HorarioRespuesta(1, 16, 2)
        var detalle = ""

        viewModel.cargarHorario(emptyList()) { _, texto -> detalle = texto }

        assertEquals("16 bloques ocupados por clases, 2 omitidos por tope", detalle)
    }

    @Test
    @DisplayName("MANTENCIÓN: CAMBIA EL ESTADO DEL ESPACIO")
    fun mantencion() {
        coEvery { espacioRepository.actualizar(any()) } answers { firstArg() }

        viewModel.cambiarMantencion(espacios[0])

        assertEquals("En mantención", viewModel.espacios.first().estado)
    }

    @Test
    @DisplayName("CARGAR DATOS: SI EL BACKEND FALLA MUESTRA SU MENSAJE")
    fun cargarDatos_error() {
        coEvery { espacioRepository.cargarEspacios() } throws errorHttp(500, """{"ERROR":"BASE CAÍDA"}""")

        val vm = crearViewModel()

        assertEquals(CargaUiState.Error("BASE CAÍDA"), vm.cargaUiState.value)
    }

    @Test
    @DisplayName("AVISADAS: GUARDA LAS RESERVAS RESPONDIDAS DEL USUARIO")
    fun avisadas_seGuardan() {
        verify { sesionRepository.guardarAvisadas(NANCY, setOf("1", "2", "5")) }
    }

    @Test
    @DisplayName("AVISADAS: LA PRIMERA VEZ SOLO LAS GUARDA, SIN NOTIFICAR LAS ANTIGUAS")
    fun avisadas_primeraVez() {
        every { sesionRepository.obtenerAvisadas(NANCY) } returns null

        crearViewModel()

        verify(atLeast = 1) { sesionRepository.guardarAvisadas(NANCY, setOf("1", "2", "5")) }
    }

    @Test
    @DisplayName("AVISADAS: SIN SESIÓN NO HACE NADA")
    fun avisadas_sinSesion() {
        every { sesionRepository.obtenerCorreo() } returns ""
        every { sesionRepository.obtenerAvisadas(any()) } returns null

        crearViewModel()

        verify(exactly = 0) { sesionRepository.guardarAvisadas("", any()) }
    }

    @Test
    @DisplayName("USUARIO ACTUAL: NOMBRE, INICIALES Y ROL")
    fun usuarioActual() {
        assertEquals("Nancy", viewModel.nombreUsuario)
        assertEquals("NB", viewModel.inicialesUsuario)
        assertEquals("Docente", viewModel.rolUsuario)
        assertFalse(viewModel.esAdmin)
        assertEquals("Francisco", viewModel.usuarioPorCorreo("FRA.ADMIN@duoc.cl")?.nombre)
    }

    @Test
    @DisplayName("INICIALES: SI EL USUARIO NO ESTÁ CARGADO SALEN DEL CORREO")
    fun iniciales_sinUsuario() {
        coEvery { usuarioRepository.cargarUsuarios() } returns emptyList()

        val vm = crearViewModel()

        assertEquals("NB", vm.inicialesUsuario)
        assertEquals("", vm.nombreUsuario)
    }

    @Test
    @DisplayName("INICIAR SESIÓN: GUARDA EL CORREO Y RECARGA LOS DATOS")
    fun iniciarSesion() {
        viewModel.iniciarSesion(ADMIN)

        assertEquals(ADMIN, viewModel.correoUsuario)
        assertTrue(viewModel.esAdmin)
        verify { sesionRepository.guardarCorreo(ADMIN) }
        coVerify(exactly = 2) { reservaRepository.cargarReservas() }
    }

    @Test
    @DisplayName("CERRAR SESIÓN: BORRA EL CORREO Y VUELVE A INICIO")
    fun cerrarSesion() {
        viewModel.pestanaActual = "Calendario"

        viewModel.cerrarSesion()

        assertEquals("", viewModel.correoUsuario)
        assertEquals("Inicio", viewModel.pestanaActual)
        verify { sesionRepository.cerrar() }
    }

    @Test
    @DisplayName("MODO OSCURO: CAMBIA Y SE GUARDA")
    fun modoOscuro() {
        viewModel.cambiarModoOscuro(true)

        assertTrue(viewModel.isModoOscuro)
        verify { sesionRepository.guardarModoOscuro(true) }
    }

    @Test
    @DisplayName("FOTO: SE ACTUALIZA EN LA LISTA Y SE MANDA AL BACKEND")
    fun actualizarFoto_ok() {
        coEvery { usuarioRepository.actualizarUsuario(any()) } returns Unit

        viewModel.actualizarFotoUsuario("fotoBase64")

        assertEquals("fotoBase64", viewModel.usuarioActual?.foto)
        coVerify { usuarioRepository.actualizarUsuario(match { it.foto == "fotoBase64" }) }
    }

    @Test
    @DisplayName("FOTO: SI FALLA LO AVISA")
    fun actualizarFoto_error() {
        coEvery { usuarioRepository.actualizarUsuario(any()) } throws IOException()

        viewModel.actualizarFotoUsuario("fotoBase64")

        assertEquals("No se pudo guardar la foto: Sin conexión con el servidor", viewModel.mensaje)
    }

    @Test
    @DisplayName("PRÓXIMA RESERVA: LA APROBADA MÁS CERCANA DESDE HOY")
    fun proximaReserva() {
        assertEquals(1, viewModel.proximaReserva?.id)
    }

    @Test
    @DisplayName("MIS RESERVAS: SOLO LAS DEL USUARIO")
    fun misReservas() {
        assertEquals(listOf(1, 2, 3, 5), viewModel.misReservas.map { it.id })
    }

    @Test
    @DisplayName("ESPACIOS DISPONIBLES HOY: SIN LOS OCUPADOS NI LOS QUE NO ESTÁN DISPONIBLES")
    fun espaciosDisponiblesHoy() {
        assertEquals(listOf("Anfiteatro"), viewModel.espaciosDisponiblesHoy.map { it.nombre })
    }

    @Test
    @DisplayName("NOTIFICACIONES: LAS RESPONDIDAS DEL USUARIO, LA ÚLTIMA PRIMERO")
    fun notificacionesUsuario() {
        val notificaciones = viewModel.notificacionesUsuario

        assertEquals(listOf("Reserva Rechazada", "Reserva Aprobada", "Reserva Aprobada"), notificaciones.map { it.titulo })
        assertTrue(notificaciones[0].mensaje.contains("rechazada"))
    }

    @Test
    @DisplayName("LISTA DE ESPERA: CUÁNTAS PENDIENTES HAY ANTES PARA EL MISMO BLOQUE")
    fun listaDeEspera() {
        assertEquals(0, viewModel.listaDeEspera(reservas[2]))
        assertEquals(1, viewModel.listaDeEspera(reservas[3]))
    }

    @Test
    @DisplayName("EXISTE ESPACIO: SIN IMPORTAR MAYÚSCULAS NI ESPACIOS")
    fun existeEspacio() {
        assertTrue(viewModel.existeEspacio(" sala s81 "))
        assertFalse(viewModel.existeEspacio("Sala S99"))
    }

    @Test
    @DisplayName("HAY TOPE: OTRA APROBADA EN LA MISMA SALA, DÍA Y HORA")
    fun hayTope() {
        val choca = Reserva(9, "Sala S81", MANANA, "08:31 - 11:20", "Otra", "Pendiente", JAVIER)
        val noChoca = choca.copy(horario = "13:01 - 14:20")

        assertTrue(viewModel.hayTope(choca))
        assertFalse(viewModel.hayTope(noChoca))
        assertFalse(viewModel.hayTope(reservas[1]))
    }

    @Test
    @DisplayName("APROBAR: CAMBIA EL ESTADO Y AVISA")
    fun aprobar_ok() {
        viewModel.aprobar(reservas[2])

        assertEquals("Aprobada", viewModel.reservas.first { it.id == 3 }.estado)
        assertEquals("Reserva aprobada", viewModel.mensaje)
    }

    @Test
    @DisplayName("APROBAR: SI HAY TOPE NO LLAMA AL BACKEND")
    fun aprobar_conTope() {
        viewModel.aprobar(Reserva(9, "Sala S81", MANANA, "10:01 - 11:20", "Otra", "Pendiente", JAVIER))

        coVerify(exactly = 0) { reservaRepository.actualizar(any(), any()) }
    }

    @Test
    @DisplayName("APROBAR: SI EL BACKEND RESPONDE 409 MUESTRA EL MENSAJE Y NO CAMBIA NADA")
    fun aprobar_409() {
        coEvery { reservaRepository.actualizar(any(), any()) } throws errorHttp(409, """{"ERROR":"ESE HORARIO YA ESTÁ OCUPADO EN Anfiteatro"}""")

        viewModel.aprobar(reservas[2])

        assertEquals("ESE HORARIO YA ESTÁ OCUPADO EN Anfiteatro", viewModel.mensaje)
        assertEquals("Pendiente", viewModel.reservas.first { it.id == 3 }.estado)
    }

    @Test
    @DisplayName("RECHAZAR, CANCELAR, INGRESO Y SALIDA CAMBIAN EL ESTADO")
    fun cambiosDeEstado() {
        viewModel.rechazar(reservas[3])
        assertEquals("Rechazada", viewModel.reservas.first { it.id == 4 }.estado)
        assertEquals("Reserva rechazada", viewModel.mensaje)

        viewModel.cancelar(reservas[2])
        assertEquals("Cancelada", viewModel.reservas.first { it.id == 3 }.estado)

        viewModel.registrarIngreso(reservas[0])
        val enUso = viewModel.reservas.first { it.id == 1 }
        assertEquals("En uso", enUso.estado)
        assertTrue(enUso.horaIngreso.isNotBlank())

        viewModel.registrarSalida(enUso)
        assertEquals("Finalizada", viewModel.reservas.first { it.id == 1 }.estado)
    }

    @Test
    @DisplayName("LIMPIAR MENSAJE: DESPUÉS DEL TOAST QUEDA EN null")
    fun limpiarMensaje() {
        viewModel.rechazar(reservas[3])

        viewModel.limpiarMensaje()

        assertNull(viewModel.mensaje)
    }

    @Test
    @DisplayName("AGREGAR RESERVA: QUEDA PENDIENTE, CON EL ID DEL BACKEND, Y VUELVE AL CALENDARIO")
    fun agregarReserva_ok() {
        coEvery { reservaRepository.agregar(any()) } answers { firstArg<Reserva>().copy(id = 20) }
        var volvio = false

        viewModel.agregarReserva("Sala S81", MANANA, "13:01 - 14:20", "Tutoría") { volvio = true }

        val nueva = viewModel.reservas.last()
        assertEquals(20, nueva.id)
        assertEquals("Pendiente", nueva.estado)
        assertEquals(NANCY, nueva.correoUsuario)
        assertEquals("Solicitud enviada", viewModel.mensaje)
        assertTrue(volvio)
    }

    @Test
    @DisplayName("AGREGAR RESERVA: SI FALLA SE QUEDA EN EL FORMULARIO")
    fun agregarReserva_error() {
        coEvery { reservaRepository.agregar(any()) } throws errorHttp(409, """{"ERROR":"ESE HORARIO YA ESTÁ OCUPADO EN Sala S81"}""")
        var volvio = false

        viewModel.agregarReserva("Sala S81", MANANA, "10:01 - 11:20", "Tutoría") { volvio = true }

        assertEquals("ESE HORARIO YA ESTÁ OCUPADO EN Sala S81", viewModel.mensaje)
        assertFalse(volvio)
        assertEquals(5, viewModel.reservas.size)
    }

    @Test
    @DisplayName("AGREGAR ESPACIO: SIN FOTO SE GUARDA CON LOS TEXTOS LIMPIOS")
    fun agregarEspacio_ok() {
        coEvery { espacioRepository.agregar(any()) } answers { firstArg() }

        viewModel.agregarEspacio(" Sala S99 ", 30, " Pizarra ", " Edificio Norte ", "Disponible", null)

        assertEquals(Espacio("Sala S99", 30, "Pizarra", "Edificio Norte", "Disponible", ""), viewModel.espacios.last())
        assertEquals("Espacio guardado", viewModel.mensaje)
    }

    @Test
    @DisplayName("AGREGAR ESPACIO: SI YA EXISTE MUESTRA EL ERROR")
    fun agregarEspacio_error() {
        coEvery { espacioRepository.agregar(any()) } throws errorHttp(409, """{"ERROR":"YA EXISTE UN ESPACIO CON EL NOMBRE Sala S81"}""")

        viewModel.agregarEspacio("Sala S81", 30, "", "Edificio Sur", "Disponible", null)

        assertEquals("YA EXISTE UN ESPACIO CON EL NOMBRE Sala S81", viewModel.mensaje)
        assertEquals(3, viewModel.espacios.size)
    }
}
