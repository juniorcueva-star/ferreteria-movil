package com.ferreteria.movil.ui.inicio

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ferreteria.movil.datos.Rol
import com.ferreteria.movil.datos.Sesion
import com.ferreteria.movil.ui.comun.LogoTuerca
import com.ferreteria.movil.ui.tema.Marca

/** Lo que se puede hacer desde la app. Cada parte del desarrollo habilita las suyas. */
enum class Accion(val titulo: String, val detalle: String, val icono: ImageVector) {
    BUSCAR("Buscar producto", "Por nombre o código", Icons.Outlined.Search),
    ESCANEAR("Escanear código", "Con la cámara", Icons.Outlined.QrCodeScanner),
    DISPONIBILIDAD("Stock por ubicación", "Tiendas y almacén", Icons.Outlined.Inventory2),
    AJUSTAR("Ajustar inventario", "Entradas y salidas", Icons.Outlined.Tune);

    companion object {
        fun para(rol: Rol): List<Accion> = entries.filter { it != AJUSTAR || rol.ajustaInventario }
    }
}

@Composable
fun PantallaInicio(
    sesion: Sesion,
    disponibles: Set<Accion>,
    alAbrir: (Accion) -> Unit,
    alCerrarSesion: () -> Unit,
) {
    val usuario = sesion.usuario
    Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LogoTuerca(40.dp)
            Text("Ivera", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(start = 12.dp).weight(1f))
            IconButton(onClick = alCerrarSesion) { Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = "Cerrar sesión") }
        }
        // En modo oscuro el fondo ya es tinta: la tarjeta se aclara un poco para que se distinga
        val oscuro = MaterialTheme.colorScheme.background.luminance() < 0.5f
        Surface(color = if (oscuro) androidx.compose.ui.graphics.Color(0xFF262626) else Marca.Tinta, contentColor = androidx.compose.ui.graphics.Color.White, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Hola, ${usuario.nombres.substringBefore(' ')}", style = MaterialTheme.typography.headlineMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Etiqueta(sesion.rol.nombre, Marca.Amarillo, Marca.Tinta)
                    usuario.ubicacionNombre?.let { Etiqueta(it, androidx.compose.ui.graphics.Color(0xFF2A2A2A), androidx.compose.ui.graphics.Color.White) }
                }
            }
        }
        Text("¿Qué quieres hacer?", style = MaterialTheme.typography.titleLarge)
        Accion.para(sesion.rol).chunked(2).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                fila.forEach { accion ->
                    Mosaico(accion, accion in disponibles, { alAbrir(accion) }, Modifier.weight(1f))
                }
                if (fila.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Etiqueta(texto: String, fondo: androidx.compose.ui.graphics.Color, letra: androidx.compose.ui.graphics.Color) {
    Surface(color = fondo, contentColor = letra, shape = RoundedCornerShape(50)) {
        Text(texto, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
    }
}

@Composable
private fun Mosaico(accion: Accion, habilitada: Boolean, alPulsar: () -> Unit, modifier: Modifier) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(2.dp, if (habilitada) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline),
        shadowElevation = 0.dp,
        modifier = modifier.aspectRatio(1f).clickable(enabled = habilitada, role = Role.Button, onClickLabel = accion.titulo, onClick = alPulsar),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                Surface(color = if (habilitada) Marca.Amarillo else MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxSize()) {}
                Icon(accion.icono, contentDescription = null, tint = if (habilitada) Marca.Tinta else MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(accion.titulo, fontWeight = FontWeight.Bold, color = if (habilitada) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
                Text(if (habilitada) accion.detalle else "Próximamente", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
