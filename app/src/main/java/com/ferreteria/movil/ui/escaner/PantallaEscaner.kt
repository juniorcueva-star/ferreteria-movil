package com.ferreteria.movil.ui.escaner

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FlashlightOff
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.NoPhotography
import androidx.compose.material.icons.outlined.Pin
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ferreteria.movil.datos.api.Producto
import com.ferreteria.movil.ui.comun.AvisoError
import com.ferreteria.movil.ui.comun.BarraSuperior
import com.ferreteria.movil.ui.comun.BotonPrincipal
import com.ferreteria.movil.ui.tema.Marca

/**
 * Escanea un codigo de barras y entrega el producto encontrado en [alEncontrar].
 * [camara] se puede cambiar en las pruebas (Robolectric no tiene camara).
 */
@Composable
fun PantallaEscaner(
    vm: EscanerViewModel,
    alVolver: () -> Unit,
    alEncontrar: (Producto) -> Unit,
    titulo: String = "Escanear código",
    camara: @Composable (activo: Boolean, linterna: Boolean, alLeer: (String) -> Unit, modifier: Modifier) -> Unit =
        { activo, linterna, alLeer, modifier -> VistaCamara(activo, linterna, alLeer, modifier) },
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    var permiso by rememberSaveable {
        mutableStateOf(ContextCompat.checkSelfPermission(contexto, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var negado by rememberSaveable { mutableStateOf(false) }
    var linterna by rememberSaveable { mutableStateOf(false) }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        permiso = ok
        negado = !ok
    }
    // La primera vez se pide el permiso solo; si lo niegan, se explica y se ofrece ir a Ajustes
    LaunchedEffect(Unit) { if (!permiso && !negado) pedirPermiso.launch(Manifest.permission.CAMERA) }

    estado.encontrado?.let { producto ->
        LaunchedEffect(producto.id) {
            vm.listo()
            alEncontrar(producto)
        }
    }

    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
        BarraSuperior(titulo, alVolver)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                Modifier.fillMaxWidth().height(340.dp).clip(RoundedCornerShape(20.dp)).background(Marca.Tinta),
                contentAlignment = Alignment.Center,
            ) {
                if (permiso) {
                    camara(estado.leyendo, linterna, vm::leer, Modifier.fillMaxSize())
                    Marco()
                    FilledTonalIconButton(
                        onClick = { linterna = !linterna },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = if (linterna) Marca.Amarillo else Color.White.copy(alpha = 0.85f), contentColor = Marca.Tinta),
                        modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
                    ) {
                        Icon(if (linterna) Icons.Outlined.FlashlightOff else Icons.Outlined.FlashlightOn, contentDescription = if (linterna) "Apagar linterna" else "Prender linterna")
                    }
                    estado.buscando?.let { Buscando(it) }
                } else {
                    SinPermiso(negado, alPedir = { pedirPermiso.launch(Manifest.permission.CAMERA) }, alAbrirAjustes = {
                        contexto.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", contexto.packageName, null)))
                    })
                }
            }
            if (permiso && estado.error == null) {
                Text("Apunta al código de barras del producto. Se lee solo.", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
            estado.error?.let { error ->
                AvisoError(error)
                if (permiso) BotonPrincipal("Escanear otra vez", vm::reintentar)
            }
            IngresoManual(estado.codigoManual, estado.buscando != null, vm::cambiarCodigoManual, vm::buscarManual)
        }
    }
}

/** Recuadro amarillo que indica donde poner el codigo. */
@Composable
private fun Marco() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(width = 260.dp, height = 140.dp).border(BorderStroke(3.dp, Marca.Amarillo), RoundedCornerShape(16.dp)))
        Surface(color = Marca.Tinta.copy(alpha = 0.7f), contentColor = Color.White, shape = RoundedCornerShape(50)) {
            Text("Código dentro del recuadro", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
        }
    }
}

@Composable
private fun Buscando(codigo: String) {
    Box(Modifier.fillMaxSize().background(Marca.Tinta.copy(alpha = 0.75f)), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator(color = Marca.Amarillo)
            Text("Buscando $codigo…", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SinPermiso(negado: Boolean, alPedir: () -> Unit, alAbrirAjustes: () -> Unit) {
    Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(Icons.Outlined.NoPhotography, contentDescription = null, tint = Marca.Amarillo, modifier = Modifier.size(44.dp))
        Text("Se necesita la cámara", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
            if (negado) "No diste permiso para usar la cámara. Actívalo en Ajustes > Permisos > Cámara, o escribe el código abajo."
            else "La app usa la cámara solo para leer códigos de barras.",
            color = Color.White.copy(alpha = 0.85f), textAlign = TextAlign.Center,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = alPedir, border = BorderStroke(1.dp, Marca.Amarillo), shape = RoundedCornerShape(12.dp)) { Text("Permitir", color = Marca.Amarillo, fontWeight = FontWeight.Bold) }
            if (negado) OutlinedButton(onClick = alAbrirAjustes, border = BorderStroke(1.dp, Color.White), shape = RoundedCornerShape(12.dp)) { Text("Abrir Ajustes", color = Color.White, fontWeight = FontWeight.Bold) }
        }
    }
}

/** Para etiquetas dañadas o para probar en el emulador: escribir el codigo a mano. */
@Composable
private fun IngresoManual(codigo: String, ocupado: Boolean, alCambiar: (String) -> Unit, alBuscar: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("¿No se lee? Escríbelo", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = codigo,
                onValueChange = alCambiar,
                placeholder = { Text("Ej: 7750001000011") },
                leadingIcon = { Icon(Icons.Outlined.Pin, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { alBuscar() }),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).testTag("campo-codigo"),
            )
            OutlinedButton(
                onClick = alBuscar, enabled = !ocupado, shape = RoundedCornerShape(14.dp),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface), modifier = Modifier.height(56.dp),
            ) { Text("Buscar", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) }
        }
    }
}
