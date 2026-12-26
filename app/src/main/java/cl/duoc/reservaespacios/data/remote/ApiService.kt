package cl.duoc.reservaespacios.data.remote

import cl.duoc.reservaespacios.data.remote.dto.EspacioDto
import cl.duoc.reservaespacios.data.remote.dto.FotoRequest
import cl.duoc.reservaespacios.data.remote.dto.HorarioRequest
import cl.duoc.reservaespacios.data.remote.dto.HorarioRespuesta
import cl.duoc.reservaespacios.data.remote.dto.LoginRequest
import cl.duoc.reservaespacios.data.remote.dto.ReservaDto
import cl.duoc.reservaespacios.data.remote.dto.UsuarioDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    @POST("usuarios/login")
    suspend fun login(@Body datos: LoginRequest): UsuarioDto

    @GET("usuarios")
    suspend fun listarUsuarios(): List<UsuarioDto>

    @PUT("usuarios/{correo}/foto")
    suspend fun actualizarFoto(@Path("correo") correo: String, @Body foto: FotoRequest) : UsuarioDto

    @GET("espacios")
    suspend fun listarEspacios(): List<EspacioDto>

    @POST("espacios")
    suspend fun crearEspacio(@Body espacio: EspacioDto): EspacioDto

    @PUT("espacios/{nombre}")
    suspend fun actualizarEspacio(@Path("nombre") nombre: String, @Body espacio: EspacioDto): EspacioDto

    @GET("reservas")
    suspend fun listarReservas(): List<ReservaDto>

    @POST("reservas")
    suspend fun crearReserva(@Body reserva: ReservaDto): ReservaDto

    @POST("reservas/horario")
    suspend fun cargarHorario(@Body horario: HorarioRequest): HorarioRespuesta

    @PUT("reservas/{id}")
    suspend fun actualizarReserva(@Path("id") id: Int, @Body reserva: ReservaDto): ReservaDto

    @DELETE("reservas/{id}")
    suspend fun eliminarReserva(@Path("id") id: Int): Response<Unit>

}