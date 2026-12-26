package cl.duoc.reservaespacios.data.repository

import cl.duoc.reservaespacios.data.remote.ApiService
import cl.duoc.reservaespacios.data.remote.RetrofitCliente
import cl.duoc.reservaespacios.data.remote.dto.HorarioRequest
import cl.duoc.reservaespacios.data.remote.dto.HorarioRespuesta
import cl.duoc.reservaespacios.data.remote.dto.toDto
import cl.duoc.reservaespacios.data.remote.dto.toModel
import cl.duoc.reservaespacios.data.room.ReservaDao
import cl.duoc.reservaespacios.model.Reserva
import cl.duoc.reservaespacios.utils.ClaseHorario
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

    suspend fun obtenerGuardadas(): List<Reserva> = dao.obtenerTodas()

    suspend fun cargarHorario(correo: String, clases: List<ClaseHorario>): HorarioRespuesta =
        api.cargarHorario(HorarioRequest(correo, clases))

    suspend fun actualizar(reserva: Reserva, modificadoPor: String = ""): Reserva {
        val actualizada = api.actualizarReserva(reserva.id, reserva.toDto().copy(modificadoPor = modificadoPor)).toModel()
        dao.actualizar(actualizada)
        return actualizada
    }

    suspend fun eliminar(reserva: Reserva){
        val respuesta = api.eliminarReserva(reserva.id)
        if(!respuesta.isSuccessful) throw HttpException(respuesta)
        dao.borrarReserva(reserva)
    }

}
