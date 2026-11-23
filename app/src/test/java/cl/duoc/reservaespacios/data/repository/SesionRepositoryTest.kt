package cl.duoc.reservaespacios.data.repository

import android.content.Context
import android.content.SharedPreferences
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("PRUEBAS UNITARIAS DEL REPOSITORY DE SESIÓN (SharedPreferences)")
class SesionRepositoryTest {

    private val NANCY = "nan.bernal@profesor.duoc.cl"

    private lateinit var prefs: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor
    private lateinit var repository: SesionRepository

    @BeforeEach
    fun setUp() {
        prefs = mockk()
        editor = mockk(relaxed = true)
        every { prefs.edit() } returns editor
        val context: Context = mockk()
        every { context.getSharedPreferences("sesion", Context.MODE_PRIVATE) } returns prefs
        repository = SesionRepository(context)
    }

    @Test
    @DisplayName("CORREO: LEE, GUARDA Y BORRA AL CERRAR SESIÓN")
    fun correo() {
        every { prefs.getString("correo", "") } returns NANCY

        assertEquals(NANCY, repository.obtenerCorreo())

        repository.guardarCorreo(NANCY)
        repository.cerrar()

        verify { editor.putString("correo", NANCY) }
        verify { editor.remove("correo") }
        verify(exactly = 2) { editor.apply() }
    }

    @Test
    @DisplayName("CORREO: SI NO HAY NADA GUARDADO DEVUELVE VACÍO")
    fun correo_vacio() {
        every { prefs.getString("correo", "") } returns null

        assertEquals("", repository.obtenerCorreo())
    }

    @Test
    @DisplayName("MODO OSCURO: LEE Y GUARDA")
    fun modoOscuro() {
        every { prefs.getBoolean("modo_oscuro", false) } returns true

        assertTrue(repository.obtenerModoOscuro())

        repository.guardarModoOscuro(false)
        verify { editor.putBoolean("modo_oscuro", false) }
    }

    @Test
    @DisplayName("AVISADAS: SE GUARDAN POR USUARIO Y LA PRIMERA VEZ ES null")
    fun avisadas() {
        every { prefs.getStringSet("avisadas_$NANCY", null) } returns null andThen setOf("1", "4")

        assertNull(repository.obtenerAvisadas(NANCY))
        assertEquals(setOf("1", "4"), repository.obtenerAvisadas(NANCY))

        repository.guardarAvisadas(NANCY, setOf("1", "4", "11"))
        verify { editor.putStringSet("avisadas_$NANCY", setOf("1", "4", "11")) }
    }
}
