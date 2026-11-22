package cl.duoc.reservaespacios.data.remote

import cl.duoc.reservaespacios.data.remote.dto.FeriadoDto
import retrofit2.http.GET
import retrofit2.http.Path

interface FeriadosApiService {

    @GET("PublicHolidays/{anio}/CL")
    suspend fun listarFeriados(@Path("anio") anio: Int): List<FeriadoDto>

}
