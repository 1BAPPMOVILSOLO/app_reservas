package cl.duoc.reservaespacios.data.repository

import cl.duoc.reservaespacios.data.remote.ApiService
import cl.duoc.reservaespacios.data.remote.RetrofitCliente
import cl.duoc.reservaespacios.data.remote.dto.FotoRequest
import cl.duoc.reservaespacios.data.remote.dto.LoginRequest
import cl.duoc.reservaespacios.data.remote.dto.toModel
import cl.duoc.reservaespacios.data.room.UsuarioDao
import cl.duoc.reservaespacios.model.Usuario

class UsuarioRepository(
    private val dao: UsuarioDao,
    private val api: ApiService = RetrofitCliente.api
) {

    suspend fun cargarUsuarios(): List<Usuario> {
        val usuarios = api.listarUsuarios().map { it.toModel() }
        dao.borrarTodos()
        dao.insertarTodos(usuarios)
        return usuarios
    }

    suspend fun login(correo: String, password: String): Usuario =
        api.login(LoginRequest(correo, password)).toModel()

    suspend fun buscarPorCorreo(correo: String): Usuario? = dao.buscarPorCorreo(correo)

    suspend fun actualizarUsuario(usuario: Usuario) {
        val actualizado = api.actualizarFoto(usuario.correo, FotoRequest(usuario.foto)).toModel()
        dao.actualizar(actualizado)
    }
}
