package cl.duoc.reservaespacios.data.repository

import cl.duoc.reservaespacios.data.remote.FeriadosApiService
import cl.duoc.reservaespacios.data.remote.dto.FeriadoDto
import cl.duoc.reservaespacios.model.Feriado
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("PRUEBAS UNITARIAS DEL REPOSITORY DE FERIADOS (API EXTERNA)")
class FeriadoRepositoryTest {

    private val api: FeriadosApiService = mockk()
    private val repository = FeriadoRepository(api)

    @Test
    @DisplayName("OBTENER FERIADOS: PIDE EL AÑO Y DEVUELVE LAS FECHAS COMO LAS USA LA APP")
    fun obtenerFeriados() = runTest {
        coEvery { api.listarFeriados(2027) } returns listOf(
            FeriadoDto("2027-09-18", "Independencia Nacional"),
            FeriadoDto("2027-12-25", "Navidad")
        )

        val feriados = repository.obtenerFeriados(2027)

        assertEquals(
            listOf(Feriado("18/09/2027", "Independencia Nacional"), Feriado("25/12/2027", "Navidad")),
            feriados
        )
    }
}
