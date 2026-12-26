package cl.duoc.reservaespacios.data.repository

import android.graphics.Bitmap
import cl.duoc.reservaespacios.data.remote.ApiService
import cl.duoc.reservaespacios.data.remote.RetrofitCliente
import cl.duoc.reservaespacios.data.remote.dto.toDto
import cl.duoc.reservaespacios.data.remote.dto.toModel
import cl.duoc.reservaespacios.data.room.EspacioDao
import cl.duoc.reservaespacios.model.Espacio
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class EspacioRepository(
    private val dao: EspacioDao,
    private val carpetaFotos: File,
    private val api: ApiService = RetrofitCliente.api
) {

    suspend fun cargarEspacios(): List<Espacio> {
        val espacios = api.listarEspacios().map { it.toModel() }
        dao.borrarTodos()
        dao.insertarTodos(espacios)
        return espacios
    }

    suspend fun obtenerGuardados(): List<Espacio> = dao.obtenerTodos()

    suspend fun actualizar(espacio: Espacio): Espacio {
        val actualizado = api.actualizarEspacio(espacio.nombre, espacio.toDto()).toModel()
        dao.actualizar(actualizado)
        return actualizado
    }

    suspend fun agregar(espacio: Espacio): Espacio {
        val creado = api.crearEspacio(espacio.toDto()).toModel()
        dao.insertar(creado)
        return creado
    }

    suspend fun guardarFoto(nombreEspacio: String, foto: Bitmap): String = withContext(Dispatchers.IO) {
        val archivo = File(carpetaFotos, "espacio_${nombreEspacio.lowercase().replace(" ", "_")}.jpg")
        archivo.outputStream().use { salida ->
            foto.compress(Bitmap.CompressFormat.JPEG, 85, salida)
        }
        archivo.absolutePath
    }

}
