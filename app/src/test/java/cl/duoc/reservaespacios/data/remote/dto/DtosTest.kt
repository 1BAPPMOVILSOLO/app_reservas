package cl.duoc.reservaespacios.data.remote.dto

import cl.duoc.reservaespacios.model.Espacio
import cl.duoc.reservaespacios.model.Feriado
import cl.duoc.reservaespacios.model.Reserva
import cl.duoc.reservaespacios.model.Usuario
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("PRUEBAS UNITARIAS DE LOS DTOs")
class DtosTest {

    @Test
    @DisplayName("USUARIO: SIN FOTO QUEDA VACÍA Y LA CONTRASEÑA NO LLEGA")
    fun usuario_toModel() {
        val dto = UsuarioDto("nan.bernal@profesor.duoc.cl", "Nancy", "Bernal", "Docente", null)

        assertEquals(Usuario("nan.bernal@profesor.duoc.cl", "Nancy", "Bernal", "Docente", "", ""), dto.toModel())
    }

    @Test
    @DisplayName("ESPACIO: SIN ESTADO QUEDA DISPONIBLE, Y DE IDA Y VUELTA ES EL MISMO")
    fun espacio() {
        val dto = EspacioDto("Sala S81", 25, null, "Edificio Sur, piso 8", null, null)
        val espacio = dto.toModel()

        assertEquals(Espacio("Sala S81", 25, "", "Edificio Sur, piso 8", "Disponible", ""), espacio)
        assertEquals(espacio, espacio.toDto().toModel())
    }

    @Test
    @DisplayName("RESERVA NUEVA: EL ID 0 SE MANDA COMO null PARA QUE LO PONGA EL BACKEND")
    fun reserva_nueva() {
        val nueva = Reserva(espacio = "Sala S81", fecha = "24/12/2099", horario = "14:31 - 15:50",
            motivo = "Ayudantía", estado = "Pendiente", correoUsuario = "nan.bernal@profesor.duoc.cl")

        assertNull(nueva.toDto().id)
        assertEquals(7, nueva.copy(id = 7).toDto().id)
    }

    @Test
    @DisplayName("RESERVA: LO QUE FALTA EN EL JSON QUEDA CON VALOR POR DEFECTO")
    fun reserva_toModel() {
        val dto = ReservaDto(null, "Sala S81", "24/12/2099", "14:31 - 15:50", "Ayudantía", null, "nan.bernal@profesor.duoc.cl", null)
        val reserva = dto.toModel()

        assertEquals(0, reserva.id)
        assertEquals("Pendiente", reserva.estado)
        assertEquals("", reserva.horaIngreso)
    }

    @Test
    @DisplayName("FERIADO: LA FECHA yyyy-MM-dd PASA A dd/MM/yyyy")
    fun feriado_toModel() {
        assertEquals(Feriado("18/09/2027", "Independencia Nacional"), FeriadoDto("2027-09-18", "Independencia Nacional").toModel())
    }
}
