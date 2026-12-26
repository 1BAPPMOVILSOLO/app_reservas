package cl.duoc.reservaespacios.ui.componentes

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun FotoEspacio(foto: String, nombre: String, tamano: Dp, modifier: Modifier = Modifier) {
    val bitmap = remember(foto) { if (foto.isNotEmpty()) BitmapFactory.decodeFile(foto) else null }
    val forma = RoundedCornerShape(10.dp)

    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Foto de $nombre",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(tamano)
                .clip(forma)
        )
    } else {
        val oscuro = MaterialTheme.colorScheme.background.luminance() < 0.5f
        val colores = if (oscuro) listOf(Color(0xFF4A3A12), Color(0xFF8A6A1C))
        else listOf(Color(0xFFFFF1CC), Color(0xFFFFD978))
        Box(
            modifier = modifier
                .size(tamano)
                .background(Brush.linearGradient(colores), forma)
        )
    }
}
