package cl.duoc.reservaespacios.data.repository

import cl.duoc.reservaespacios.data.remote.FeriadosApiService
import cl.duoc.reservaespacios.data.remote.RetrofitCliente
import cl.duoc.reservaespacios.data.remote.dto.toModel
import cl.duoc.reservaespacios.model.Feriado

class FeriadoRepository(
    private val api: FeriadosApiService = RetrofitCliente.feriadosApi
) {

    suspend fun obtenerFeriados(anio: Int): List<Feriado> {
        return api.listarFeriados(anio).map { it.toModel() }
    }

}
