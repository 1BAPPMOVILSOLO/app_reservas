package cl.duoc.reservaespacios.data.repository

import cl.duoc.reservaespacios.data.remote.ApiService
import cl.duoc.reservaespacios.data.remote.RetrofitCliente
import cl.duoc.reservaespacios.data.remote.dto.toDto
import cl.duoc.reservaespacios.data.remote.dto.toModel
import cl.duoc.reservaespacios.data.room.ReservaDao
import cl.duoc.reservaespacios.model.Reserva
import retrofit2.HttpException

class ReservaRepository(
    private val dao: ReservaDao,
    private val api: ApiService = RetrofitCliente.api
) {

    suspend fun cargarReservas(): List<Reserva> {
        val reservas = api.listarReservas().map { it.toModel() }
        dao.borrarTodas()
        dao.insertarTodas(reservas)
        return reservas
    }

    suspend fun agregar(reserva: Reserva): Reserva {
        val creada = api.crearReserva(reserva.toDto()).toModel()
        dao.insertar(creada)
        return creada
    }

    suspend fun actualizar(reserva: Reserva): Reserva {
        val actualizada = api.actualizarReserva(reserva.id, reserva.toDto()).toModel()
        dao.actualizar(actualizada)
        return actualizada
    }

    suspend fun eliminar(reserva: Reserva){
        val respuesta = api.eliminarReserva(reserva.id)
        if(!respuesta.isSuccessful) throw HttpException(respuesta)
        dao.borrarReserva(reserva)
    }

}
