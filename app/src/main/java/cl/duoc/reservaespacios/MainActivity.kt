package cl.duoc.reservaespacios

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import cl.duoc.reservaespacios.navigation.AppNavigation
import cl.duoc.reservaespacios.ui.theme.ReservaEspaciosTheme
import cl.duoc.reservaespacios.ui.viewmodel.ReservasViewModel
import kotlinx.coroutines.delay


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val reservasViewModel: ReservasViewModel = viewModel()
            ReservaEspaciosTheme(darkTheme = reservasViewModel.isModoOscuro) {
                MyApp(reservasViewModel)
            }
        }
    }
}

private const val PERMISO_RED_LOCAL = "android.permission.ACCESS_LOCAL_NETWORK"

@Composable
fun MyApp(reservasViewModel: ReservasViewModel) {
    val navController = rememberNavController()

    //hay q pedir permiso para las notis, después le agrego el de la cámara
    //no necesario un try/catch
    val permisos =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { resultado ->
            if (resultado[PERMISO_RED_LOCAL] == true) reservasViewModel.cargarDatos()
        }

    //es como un UseEffect
    LaunchedEffect(Unit) {
        val pedir = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pedir.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (Build.VERSION.SDK_INT >= 37) {
            pedir.add(PERMISO_RED_LOCAL)
        }
        if (pedir.isNotEmpty()) permisos.launch(pedir.toTypedArray())
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                delay(30_000)
                reservasViewModel.refrescarReservas()
            }
        }
    }

    val context = LocalContext.current
    LaunchedEffect(reservasViewModel.mensaje) {
        reservasViewModel.mensaje?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            reservasViewModel.limpiarMensaje()
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        AppNavigation(navController, reservasViewModel)

    }
}
