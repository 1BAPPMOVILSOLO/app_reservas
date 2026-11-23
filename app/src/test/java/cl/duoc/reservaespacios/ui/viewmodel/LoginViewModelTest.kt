package cl.duoc.reservaespacios.ui.viewmodel

import android.app.Application
import cl.duoc.reservaespacios.data.repository.UsuarioRepository
import cl.duoc.reservaespacios.model.Usuario
import cl.duoc.reservaespacios.utils.errorHttp
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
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
@DisplayName("PRUEBAS UNITARIAS DEL VIEWMODEL DE LOGIN")
class LoginViewModelTest {

    private val NANCY = "nan.bernal@profesor.duoc.cl"
    private val CLAVE = "prueba1"

    private lateinit var usuarioRepository: UsuarioRepository
    private lateinit var viewModel: LoginViewModel

    @BeforeEach
    fun setUp() {
        usuarioRepository = mockk()
        viewModel = LoginViewModel(mockk<Application>(relaxed = true), usuarioRepository)
    }

    private fun escribir(correo: String, password: String) {
        viewModel.onCorreoChange(correo)
        viewModel.onPasswordChange(password)
    }

    @Test
    @DisplayName("INGRESAR: CON DATOS INVÁLIDOS MUESTRA LOS ERRORES Y NO LLAMA AL BACKEND")
    fun ingresar_datosInvalidos() {
        escribir("nancy@gmail.com", "abc")

        viewModel.ingresar { }

        assertEquals("Usa tu correo institucional Duoc Uc", viewModel.uiState.value.errorCorreo)
        assertEquals("Debe tener al menos 6 caracteres", viewModel.uiState.value.errorPassword)
        coVerify(exactly = 0) { usuarioRepository.login(any(), any()) }
    }

    @Test
    @DisplayName("ESCRIBIR: AL CAMBIAR EL TEXTO SE BORRA EL ERROR")
    fun escribir_borraError() {
        viewModel.ingresar { }

        escribir(NANCY, CLAVE)

        assertNull(viewModel.uiState.value.errorCorreo)
        assertNull(viewModel.uiState.value.errorPassword)
    }

    @Test
    @DisplayName("INGRESAR: SI EL BACKEND LO ACEPTA ENTRA CON EL CORREO EN MINÚSCULAS")
    fun ingresar_ok() {
        coEvery { usuarioRepository.login(NANCY, CLAVE) } returns Usuario(NANCY, "Nancy", "Bernal", "Docente", "")
        escribir("  NAN.BERNAL@profesor.duoc.cl ", CLAVE)
        var correoQueEntro = ""

        viewModel.ingresar { correoQueEntro = it }

        assertEquals(NANCY, correoQueEntro)
        assertEquals(LoginUiState(), viewModel.uiState.value)
    }

    @Test
    @DisplayName("INGRESAR: 404 ES USUARIO NO REGISTRADO")
    fun ingresar_noRegistrado() {
        coEvery { usuarioRepository.login(any(), any()) } throws errorHttp(404)
        escribir(NANCY, CLAVE)

        viewModel.ingresar { }

        assertEquals("Usuario no registrado", viewModel.uiState.value.errorCorreo)
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    @DisplayName("INGRESAR: 401 ES CONTRASEÑA INCORRECTA")
    fun ingresar_claveIncorrecta() {
        coEvery { usuarioRepository.login(any(), any()) } throws errorHttp(401)
        escribir(NANCY, CLAVE)

        viewModel.ingresar { }

        assertEquals("Contraseña incorrecta", viewModel.uiState.value.errorPassword)
    }

    @Test
    @DisplayName("INGRESAR: OTRO ERROR DEL BACKEND MUESTRA SU MENSAJE")
    fun ingresar_errorServidor() {
        coEvery { usuarioRepository.login(any(), any()) } throws errorHttp(500, """{"ERROR":"ALGO FALLÓ"}""")
        escribir(NANCY, CLAVE)

        viewModel.ingresar { }

        assertEquals("ALGO FALLÓ", viewModel.uiState.value.errorCorreo)
    }

    @Test
    @DisplayName("INGRESAR: SIN CONEXIÓN LO AVISA")
    fun ingresar_sinConexion() {
        coEvery { usuarioRepository.login(any(), any()) } throws IOException()
        escribir(NANCY, CLAVE)

        viewModel.ingresar { }

        assertEquals("Sin conexión con el servidor", viewModel.uiState.value.errorCorreo)
    }

    @Test
    @DisplayName("INGRESAR: MIENTRAS ESPERA AL BACKEND NO SE MANDA DOS VECES")
    fun ingresar_noDosVeces() {
        val respuesta = CompletableDeferred<Usuario>()
        coEvery { usuarioRepository.login(any(), any()) } coAnswers { respuesta.await() }
        escribir(NANCY, CLAVE)

        viewModel.ingresar { }
        assertTrue(viewModel.uiState.value.cargando)
        viewModel.ingresar { }

        coVerify(exactly = 1) { usuarioRepository.login(any(), any()) }
        respuesta.complete(Usuario(NANCY, "Nancy", "Bernal", "Docente", ""))
    }
}
