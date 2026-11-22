package cl.duoc.reservaespacios.data.remote.dto

import cl.duoc.reservaespacios.model.Espacio
import cl.duoc.reservaespacios.model.Feriado
import cl.duoc.reservaespacios.model.Reserva
import cl.duoc.reservaespacios.model.Usuario

data class UsuarioDto(
    val correo: String,
    val nombre: String,
    val apellido: String,
    val rol: String,
    val foto: String?
)

data class LoginRequest(val correo: String, val password: String)

data class FotoRequest(val foto: String)

data class EspacioDto(
    val nombre: String,
    val capacidad: Int,
    val equipamiento: String?,
    val ubicacion: String,
    val estado: String?,
    val foto: String?
)

data class ReservaDto(
    val id: Int? = null,
    val espacio: String,
    val fecha: String,
    val horario: String,
    val motivo: String,
    val estado: String? = null,
    val correoUsuario: String,
    val horaIngreso: String? = null
)

fun UsuarioDto.toModel() = Usuario(correo, nombre, apellido, rol, password = "", foto = foto ?: "")

fun EspacioDto.toModel() = Espacio(nombre, capacidad, equipamiento ?: "", ubicacion, estado ?: "Disponible", foto ?: "")

fun Espacio.toDto() = EspacioDto(nombre, capacidad, equipamiento, ubicacion, estado, foto)

fun ReservaDto.toModel() = Reserva(id ?:0, espacio, fecha, horario, motivo, estado ?: "Pendiente", correoUsuario, horaIngreso ?: "" )

fun Reserva.toDto() = ReservaDto(
    if(id == 0) null else id, espacio, fecha, horario, motivo, estado, correoUsuario,horaIngreso
)

data class FeriadoDto(
    val date: String,
    val localName: String
)

// la api manda la fecha como 2026-09-18 y en la app se usa 18/09/2026
fun FeriadoDto.toModel(): Feriado {
    val partes = date.split("-")
    return Feriado("${partes[2]}/${partes[1]}/${partes[0]}", localName)
}
