package com.ferreteria.movil.ui.tema

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Colores de la marca Bonifaz & Cia: los mismos del sistema web. */
object Marca {
    val Amarillo = Color(0xFFF5C400)
    val AmarilloOscuro = Color(0xFFDCB000)
    val AmarilloClaro = Color(0xFFFFF6CC)
    val Tinta = Color(0xFF111111)
    val TintaSuave = Color(0xFF525252)
    val Fondo = Color(0xFFFAFAFA)
    val Borde = Color(0xFFE5E5E5)
    val Exito = Color(0xFF16A34A)
    val Peligro = Color(0xFFDC2626)
    val Alerta = Color(0xFFD97706)
}

private val Claro = lightColorScheme(
    primary = Marca.Amarillo,
    onPrimary = Marca.Tinta,
    primaryContainer = Marca.AmarilloClaro,
    onPrimaryContainer = Marca.Tinta,
    secondary = Marca.Tinta,
    onSecondary = Color.White,
    background = Marca.Fondo,
    onBackground = Marca.Tinta,
    surface = Color.White,
    onSurface = Marca.Tinta,
    surfaceVariant = Color(0xFFF0F0F0),
    onSurfaceVariant = Marca.TintaSuave,
    outline = Marca.Borde,
    error = Marca.Peligro,
)

private val Oscuro = darkColorScheme(
    primary = Marca.Amarillo,
    onPrimary = Marca.Tinta,
    primaryContainer = Color(0xFF3A3108),
    onPrimaryContainer = Marca.AmarilloClaro,
    secondary = Color(0xFFF2F2F2),
    onSecondary = Marca.Tinta,
    background = Marca.Tinta,
    onBackground = Color(0xFFF2F2F2),
    surface = Color(0xFF1C1C1C),
    onSurface = Color(0xFFF2F2F2),
    surfaceVariant = Color(0xFF2A2A2A),
    onSurfaceVariant = Color(0xFFBDBDBD),
    outline = Color(0xFF3D3D3D),
    error = Color(0xFFF87171),
)

private val Tipos = Typography().let { base ->
    base.copy(
        headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Black),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
        labelLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp),
    )
}

@Composable
fun IveraTema(oscuro: Boolean = isSystemInDarkTheme(), contenido: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (oscuro) Oscuro else Claro, typography = Tipos, content = contenido)
}
