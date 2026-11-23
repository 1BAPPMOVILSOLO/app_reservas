package cl.duoc.reservaespacios.data.repository

import cl.duoc.reservaespacios.data.remote.ApiService
import cl.duoc.reservaespacios.data.remote.dto.EspacioDto
import cl.duoc.reservaespacios.data.room.EspacioDao
import cl.duoc.reservaespacios.model.Espacio
import cl.duoc.reservaespacios.utils.errorHttp
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import retrofit2.HttpException
import java.io.File

@DisplayName("PRUEBAS UNITARIAS DEL REPOSITORY DE ESPACIOS")
class EspacioRepositoryTest {

    @TempDir
    lateinit var carpeta: File

    private lateinit var api: ApiService
    private lateinit var dao: EspacioDao
    private lateinit var repository: EspacioRepository

    @BeforeEach
    fun setUp() {
        api = mockk()
        dao = mockk(relaxed = true)
        repository = EspacioRepository(dao, carpeta, api)
    }

    @Test
    @DisplayName("CARGAR: TRAE LOS ESPACIOS Y LOS COPIA EN ROOM")
    fun cargarEspacios() = runTest {
        coEvery { api.listarEspacios() } returns listOf(
            EspacioDto("Sala S81", 25, "Proyector", "Edificio Sur, piso 8", "Disponible", "")
        )

        val resultado = repository.cargarEspacios()

        assertEquals(listOf(Espacio("Sala S81", 25, "Proyector", "Edificio Sur, piso 8")), resultado)
        coVerifyOrder {
            dao.borrarTodos()
            dao.insertarTodos(resultado)
        }
    }

    @Test
    @DisplayName("AGREGAR: GUARDA EN ROOM EL ESPACIO QUE DEVUELVE EL BACKEND")
    fun agregar_ok() = runTest {
        val nuevo = Espacio("Sala S99", 30, "Pizarra", "Edificio Norte")
        coEvery { api.crearEspacio(any()) } answers { firstArg() }

        val creado = repository.agregar(nuevo)

        assertEquals(nuevo, creado)
        coVerify { dao.insertar(nuevo) }
    }

    @Test
    @DisplayName("AGREGAR: SI EL NOMBRE YA EXISTE (409) NO SE GUARDA EN ROOM")
    fun agregar_duplicado() = runTest {
        coEvery { api.crearEspacio(any()) } throws errorHttp(409, """{"ERROR":"YA EXISTE"}""")

        val error = runCatching { repository.agregar(Espacio("Sala S81", 25, "", "Edificio Sur")) }.exceptionOrNull()

        assertTrue(error is HttpException)

        coVerify(exactly = 0) { dao.insertar(any()) }
    }
}
