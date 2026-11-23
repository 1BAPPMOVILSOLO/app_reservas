package cl.duoc.reservaespacios.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.reservaespacios.data.repository.UsuarioRepository
import cl.duoc.reservaespacios.data.room.AppDatabase
import cl.duoc.reservaespacios.utils.aMensaje
import cl.duoc.reservaespacios.utils.validarCorreo
import cl.duoc.reservaespacios.utils.validarPassword
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class LoginUiState(
    val correo: String = "",
    val password: String = "",
    val errorCorreo: String? = null,
    val errorPassword: String? = null,
    val cargando: Boolean = false
)

class LoginViewModel @JvmOverloads constructor(
    application: Application,
    private val usuarioRepository: UsuarioRepository = UsuarioRepository(AppDatabase.getInstance(application).usuarioDao())
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onCorreoChange(valor: String) {
        _uiState.update { it.copy(correo = valor, errorCorreo = null) }
    }

    fun onPasswordChange(valor: String) {
        _uiState.update { it.copy(password = valor, errorPassword = null) }
    }

    fun ingresar(onExito: (String) -> Unit) {
        val actual = _uiState.value
        if (actual.cargando) return

        val errorCorreo = validarCorreo(actual.correo)
        val errorPassword = validarPassword(actual.password)

        if (errorCorreo != null || errorPassword != null) {
            _uiState.update { it.copy(errorCorreo = errorCorreo, errorPassword = errorPassword) }
            return
        }

        val correoLimpio = actual.correo.trim().lowercase()

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            try {
                usuarioRepository.login(correoLimpio, actual.password)
                _uiState.value = LoginUiState()
                onExito(correoLimpio)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                when (e.code()) {
                    404 -> _uiState.update { it.copy(errorCorreo = "Usuario no registrado", cargando = false) }
                    401 -> _uiState.update { it.copy(errorPassword = "Contraseña incorrecta", cargando = false) }
                    else -> _uiState.update { it.copy(errorCorreo = e.aMensaje(), cargando = false) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorCorreo = e.aMensaje(), cargando = false) }
            }
        }
    }
}
