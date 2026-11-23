package cl.duoc.reservaespacios.data.repository

import cl.duoc.reservaespacios.data.remote.ApiService
import cl.duoc.reservaespacios.data.remote.dto.FotoRequest
import cl.duoc.reservaespacios.data.remote.dto.LoginRequest
import cl.duoc.reservaespacios.data.remote.dto.UsuarioDto
import cl.duoc.reservaespacios.data.room.UsuarioDao
import cl.duoc.reservaespacios.model.Usuario
import cl.duoc.reservaespacios.utils.errorHttp
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import retrofit2.HttpException

@DisplayName("PRUEBAS UNITARIAS DEL REPOSITORY DE USUARIOS")
class UsuarioRepositoryTest {

    private val NANCY = "nan.bernal@profesor.duoc.cl"
    private val dtoNancy = UsuarioDto(NANCY, "Nancy", "Bernal", "Docente", "")

    private lateinit var api: ApiService
    private lateinit var dao: UsuarioDao
    private lateinit var repository: UsuarioRepository

    @BeforeEach
    fun setUp() {
        api = mockk()
        dao = mockk(relaxed = true)
        repository = UsuarioRepository(dao, api)
    }

    @Test
    @DisplayName("CARGAR: TRAE LOS USUARIOS Y LOS COPIA EN ROOM")
    fun cargarUsuarios() = runTest {
        coEvery { api.listarUsuarios() } returns listOf(dtoNancy)

        val resultado = repository.cargarUsuarios()

        assertEquals("Nancy", resultado[0].nombre)
        coVerifyOrder {
            dao.borrarTodos()
            dao.insertarTodos(resultado)
        }
    }

    @Test
    @DisplayName("LOGIN: MANDA CORREO Y CONTRASEÑA Y DEVUELVE EL USUARIO")
    fun login_ok() = runTest {
        coEvery { api.login(LoginRequest(NANCY, "prueba1")) } returns dtoNancy

        val usuario = repository.login(NANCY, "prueba1")

        assertEquals(NANCY, usuario.correo)
        assertEquals("", usuario.password)
    }

    @Test
    @DisplayName("LOGIN: SI LA CONTRASEÑA ESTÁ MAL EL 401 LLEGA AL VIEWMODEL")
    fun login_incorrecto() = runTest {
        coEvery { api.login(any()) } throws errorHttp(401)

        val error = runCatching { repository.login(NANCY, "otra123") }.exceptionOrNull() as HttpException

        assertEquals(401, error.code())
    }

    @Test
    @DisplayName("FOTO: LA MANDA AL BACKEND Y ACTUALIZA ROOM")
    fun actualizarUsuario() = runTest {
        coEvery { api.actualizarFoto(NANCY, FotoRequest("fotoBase64")) } returns dtoNancy.copy(foto = "fotoBase64")

        repository.actualizarUsuario(Usuario(NANCY, "Nancy", "Bernal", "Docente", "", "fotoBase64"))

        coVerify { dao.actualizar(Usuario(NANCY, "Nancy", "Bernal", "Docente", "", "fotoBase64")) }
    }
}
