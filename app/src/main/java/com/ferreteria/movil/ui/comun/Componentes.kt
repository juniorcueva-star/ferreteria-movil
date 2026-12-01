package com.ferreteria.movil.ui.comun

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Path
import androidx.compose.foundation.Canvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ferreteria.movil.ui.tema.Marca

/** Boton principal amarillo de la marca, con indicador mientras trabaja. */
@Composable
fun BotonPrincipal(texto: String, alPulsar: () -> Unit, modifier: Modifier = Modifier, cargando: Boolean = false, habilitado: Boolean = true) {
    Button(
        onClick = alPulsar,
        enabled = habilitado && !cargando,
        modifier = modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Marca.Amarillo, contentColor = Marca.Tinta),
    ) {
        if (cargando) {
            CircularProgressIndicator(Modifier.size(22.dp), color = Marca.Tinta, strokeWidth = 2.5.dp)
            Spacer(Modifier.width(12.dp))
        }
        Text(texto, fontWeight = FontWeight.Bold)
    }
}

/** Aviso de error en rojo suave, con icono. */
@Composable
fun AvisoError(mensaje: String, modifier: Modifier = Modifier) {
    Surface(color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f), shape = RoundedCornerShape(12.dp), modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Text(mensaje, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Logo: la tuerca hexagonal amarilla, igual que el icono de la app. */
@Composable
fun LogoTuerca(tamano: Dp = 72.dp) {
    Box(Modifier.size(tamano)) {
        Canvas(Modifier.size(tamano)) {
            val w = size.width
            val h = size.height
            val hex = Path().apply {
                moveTo(w * 0.5f, 0f); lineTo(w, h * 0.25f); lineTo(w, h * 0.75f)
                lineTo(w * 0.5f, h); lineTo(0f, h * 0.75f); lineTo(0f, h * 0.25f); close()
            }
            drawPath(hex, Marca.Amarillo)
            drawPath(hex, Marca.Tinta, style = Stroke(width = w * 0.04f))
            drawCircle(Marca.Tinta, radius = w * 0.2f)
        }
    }
}

/** Barra de arriba con flecha para volver y titulo. */
@Composable
fun BarraSuperior(titulo: String, alVolver: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(start = 4.dp, end = 16.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.material3.IconButton(onClick = alVolver) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Volver")
        }
        Text(titulo, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
    }
}

/** Ruedita de carga centrada, con un texto debajo. */
@Composable
fun Cargando(modifier: Modifier = Modifier, texto: String = "Cargando…") {
    androidx.compose.foundation.layout.Column(
        modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.onSurface, strokeWidth = 3.dp)
        Text(texto, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Mensaje amable cuando no hay nada que mostrar, con una accion opcional (Ej: reintentar). */
@Composable
fun EstadoVacio(
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    titulo: String,
    detalle: String,
    modifier: Modifier = Modifier,
    accion: String? = null,
    alAccionar: () -> Unit = {},
) {
    androidx.compose.foundation.layout.Column(
        modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(20.dp), modifier = Modifier.size(72.dp)) {
            Box(contentAlignment = Alignment.Center) { Icon(icono, contentDescription = null, modifier = Modifier.size(34.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Text(detalle, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        if (accion != null) {
            Spacer(Modifier.height(4.dp))
            androidx.compose.material3.OutlinedButton(onClick = alAccionar, shape = RoundedCornerShape(12.dp)) { Text(accion, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) }
        }
    }
}

/** Etiqueta pequena redondeada (Ej: "Oferta", "Stock bajo"). */
@Composable
fun Insignia(texto: String, fondo: androidx.compose.ui.graphics.Color, letra: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Surface(color = fondo, contentColor = letra, shape = RoundedCornerShape(50), modifier = modifier) {
        Text(texto, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp))
    }
}
