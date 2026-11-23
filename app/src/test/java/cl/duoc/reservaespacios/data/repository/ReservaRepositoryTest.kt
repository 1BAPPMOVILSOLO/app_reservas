package cl.duoc.reservaespacios.data.repository

import cl.duoc.reservaespacios.data.remote.ApiService
import cl.duoc.reservaespacios.data.remote.dto.ReservaDto
import cl.duoc.reservaespacios.data.room.ReservaDao
import cl.duoc.reservaespacios.model.Reserva
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.io.IOException

@DisplayName("PRUEBAS UNITARIAS DEL REPOSITORY DE RESERVAS")
class ReservaRepositoryTest {

    private val NANCY = "nan.bernal@profesor.duoc.cl"

    private lateinit var api: ApiService
    private lateinit var dao: ReservaDao
    private lateinit var repository: ReservaRepository

    @BeforeEach
    fun setUp() {
        api = mockk()
        dao = mockk(relaxed = true)
        repository = ReservaRepository(dao, api)
    }

    @Test
    @DisplayName("CARGAR: TRAE LAS RESERVAS DEL BACKEND Y LAS COPIA EN ROOM")
    fun cargarReservas() = runTest {
        coEvery { api.listarReservas() } returns listOf(
            ReservaDto(1, "Sala S81", "24/12/2099", "14:31 - 15:50", "Ayudantía", "Aprobada", NANCY, "")
        )

        val resultado = repository.cargarReservas()

        assertEquals(1, resultado.size)
        assertEquals("Sala S81", resultado[0].espacio)
        coVerifyOrder {
            dao.borrarTodas()
            dao.insertarTodas(resultado)
        }
    }

    @Test
    @DisplayName("CARGAR: SI NO HAY CONEXIÓN NO BORRA LO QUE HAY EN ROOM")
    fun cargarReservas_sinConexion() = runTest {
        coEvery { api.listarReservas() } throws IOException()

        val error = runCatching { repository.cargarReservas() }.exceptionOrNull()

        assertTrue(error is IOException)

        coVerify(exactly = 0) { dao.borrarTodas() }
    }

    @Test
    @DisplayName("AGREGAR: MANDA LA RESERVA SIN ID Y GUARDA LA QUE DEVUELVE EL BACKEND")
    fun agregar() = runTest {
        val enviada = slot<ReservaDto>()
        coEvery { api.crearReserva(capture(enviada)) } answers { enviada.captured.copy(id = 20, estado = "Pendiente") }
        val nueva = Reserva(espacio = "Sala S81", fecha = "24/12/2099", horario = "14:31 - 15:50",
            motivo = "Ayudantía", estado = "Pendiente", correoUsuario = NANCY)

        val creada = repository.agregar(nueva)

        assertNull(enviada.captured.id)
        assertEquals(20, creada.id)
        coVerify { dao.insertar(creada) }
    }

    @Test
    @DisplayName("ACTUALIZAR: HACE EL PUT CON EL ID Y ACTUALIZA ROOM")
    fun actualizar() = runTest {
        val reserva = Reserva(6, "Sala S81", "24/12/2099", "14:31 - 15:50", "Ayudantía", "Aprobada", NANCY)
        coEvery { api.actualizarReserva(6, any()) } answers { secondArg() }

        val guardada = repository.actualizar(reserva)

        assertEquals(reserva, guardada)
        coVerify { dao.actualizar(reserva) }
    }
}
