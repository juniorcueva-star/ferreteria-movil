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
