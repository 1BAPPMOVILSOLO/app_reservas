package cl.duoc.reservaespacios

import android.Manifest
import android.os.Build
import android.os.Bundle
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import cl.duoc.reservaespacios.navigation.AppNavigation
import cl.duoc.reservaespacios.ui.theme.ReservaEspaciosTheme
import cl.duoc.reservaespacios.ui.viewmodel.ReservasViewModel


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

@Composable
fun MyApp(reservasViewModel: ReservasViewModel) {
    val navController = rememberNavController()

    //hay q pedir permiso para las notis, después le agrego el de la cámara
    //no necesario un try/catch
    val permisoNotificaciones =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    //es como un UseEffect
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    Surface(modifier = Modifier.fillMaxSize()) {
        AppNavigation(navController, reservasViewModel)

    }
}
