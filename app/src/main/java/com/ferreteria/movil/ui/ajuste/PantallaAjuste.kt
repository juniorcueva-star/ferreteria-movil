package com.ferreteria.movil.ui.ajuste

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Warehouse
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ferreteria.movil.datos.Formato
import com.ferreteria.movil.ui.comun.AvisoError
import com.ferreteria.movil.ui.comun.BarraSuperior
import com.ferreteria.movil.ui.comun.BotonPrincipal
import com.ferreteria.movil.ui.tema.Marca

@Composable
fun PantallaAjuste(
    vm: AjusteViewModel,
    alVolver: () -> Unit,
    alBuscarProducto: () -> Unit,
    alEscanearProducto: () -> Unit,
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
        BarraSuperior("Ajustar inventario", alVolver)
        val hecho = estado.hecho
        if (hecho != null) {
            Hecho(hecho, alOtro = vm::nuevo, alVolver = alVolver)
            return@Column
        }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Paso("1. ¿Qué vas a registrar?") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TipoAjuste.entries.forEach { t ->
                        BotonTipo(t, estado.tipo == t, { vm.elegirTipo(t) }, Modifier.weight(1f))
                    }
                }
            }
            Paso("2. ¿Dónde?") { Ubicaciones(estado, vm) }
            Paso("3. Productos") {
                estado.lineas.forEachIndexed { i, linea -> TarjetaLinea(i, linea, estado, vm) }
                if (estado.agregando) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onSurface)
                        Text("Agregando producto…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BotonAgregar("Buscar", Icons.Outlined.Search, alBuscarProducto, Modifier.weight(1f))
                    BotonAgregar("Escanear", Icons.Outlined.QrCodeScanner, alEscanearProducto, Modifier.weight(1f))
                }
            }
            Paso("4. Motivo") {
                OutlinedTextField(
                    value = estado.motivo,
                    onValueChange = vm::cambiarMotivo,
                    placeholder = { Text("Ej: Conteo físico del lunes, mercadería dañada") },
                    supportingText = { Text("${estado.motivo.length}/${AjusteViewModel.MOTIVO_MAX}") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("campo-motivo"),
                )
            }
            estado.error?.let { AvisoError(it) }
            BotonPrincipal(
                when (estado.tipo) { TipoAjuste.ENTRADA -> "Registrar entrada"; TipoAjuste.SALIDA -> "Registrar salida"; null -> "Registrar ajuste" },
                vm::pedirConfirmacion,
                cargando = estado.enviando,
            )
            Box(Modifier.height(8.dp))
        }
    }
    if (estado.confirmar) Confirmacion(estado, vm::registrar, vm::cancelarConfirmacion)
}

@Composable
private fun Paso(titulo: String, contenido: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        contenido()
    }
}

private fun colorTipo(t: TipoAjuste) = if (t == TipoAjuste.ENTRADA) Marca.Exito else Marca.Peligro

@Composable
private fun BotonTipo(t: TipoAjuste, elegido: Boolean, alPulsar: () -> Unit, modifier: Modifier) {
    val color = colorTipo(t)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (elegido) color else MaterialTheme.colorScheme.surface,
        contentColor = if (elegido) Color.White else MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(2.dp, if (elegido) color else MaterialTheme.colorScheme.outline),
        modifier = modifier.clickable(role = Role.RadioButton, onClick = alPulsar),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(
                if (t == TipoAjuste.ENTRADA) Icons.Outlined.AddCircleOutline else Icons.Outlined.RemoveCircleOutline,
                contentDescription = null, tint = if (elegido) Color.White else color,
            )
            Text(t.titulo, fontWeight = FontWeight.Black)
            Text(t.detalle, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Ubicaciones(estado: EstadoAjuste, vm: AjusteViewModel) {
    val fija = estado.ubicacionFija
    when {
        fija != null -> Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Outlined.Warehouse, contentDescription = null)
                Column {
                    Text(fija.nombre, fontWeight = FontWeight.Bold)
                    Text("Tu almacén (el almacenero solo ajusta el suyo)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        estado.cargandoUbicaciones -> Text("Cargando tiendas y almacén…", color = MaterialTheme.colorScheme.onSurfaceVariant)
        estado.ubicaciones.isEmpty() -> TextButton(onClick = vm::cargarUbicaciones) { Text("Volver a cargar las ubicaciones", fontWeight = FontWeight.Bold) }
        else -> FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            estado.ubicaciones.forEach { u ->
                FilterChip(
                    selected = estado.ubicacionId == u.id,
                    onClick = { vm.elegirUbicacion(u.id) },
                    label = { Text(u.nombre, fontWeight = FontWeight.Bold) },
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Marca.Amarillo, selectedLabelColor = Marca.Tinta),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaLinea(indice: Int, linea: LineaAjuste, estado: EstadoAjuste, vm: AjusteViewModel) {
    val producto = linea.producto
    val unidad = producto.unidadBase
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(producto.nombre, fontWeight = FontWeight.Bold)
                    val ubicacion = estado.ubicacionElegida
                    val hay = linea.stockEn(ubicacion?.id)
                    Text(
                        when {
                            ubicacion == null -> "Elige dónde para ver el stock"
                            hay == null -> "Stock en ${ubicacion.nombre}: no disponible"
                            else -> "Stock en ${ubicacion.nombre}: ${Formato.cantidad(hay, unidad)}"
                        },
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = { vm.quitar(indice) }) { Icon(Icons.Outlined.Delete, contentDescription = "Quitar ${producto.nombre}") }
            }
            val activas = producto.presentaciones.filter { it.activo }
            if (activas.size > 1) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    activas.forEach { p ->
                        FilterChip(
                            selected = linea.presentacion?.id == p.id,
                            onClick = { vm.cambiarPresentacion(indice, p) },
                            label = { Text(p.nombre) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Marca.Amarillo, selectedLabelColor = Marca.Tinta),
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = linea.cantidad,
                    onValueChange = { vm.cambiarCantidad(indice, it) },
                    label = { Text("Cantidad") },
                    suffix = { Text(linea.presentacion?.nombre ?: Formato.unidad(unidad)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.width(200.dp).testTag("cantidad-$indice"),
                )
                val base = linea.enUnidadBase
                if (base != null && (linea.presentacion?.factor ?: 1.0) != 1.0) {
                    Text("= ${Formato.cantidad(base, unidad)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun BotonAgregar(texto: String, icono: ImageVector, alPulsar: () -> Unit, modifier: Modifier) {
    OutlinedButton(
        onClick = alPulsar,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface),
        modifier = modifier.height(52.dp),
    ) {
        Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
        androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
        Text(texto, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun Confirmacion(estado: EstadoAjuste, alConfirmar: () -> Unit, alCancelar: () -> Unit) {
    val tipo = estado.tipo ?: return
    val n = estado.lineas.size
    AlertDialog(
        onDismissRequest = alCancelar,
        title = { Text("¿Registrar ${tipo.titulo.lowercase()}?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("${if (n == 1) "1 producto" else "$n productos"} en ${estado.ubicacionElegida?.nombre}:")
                estado.lineas.forEach { l ->
                    Text("• ${l.producto.nombre}: ${l.cantidad} ${l.presentacion?.nombre ?: Formato.unidad(l.producto.unidadBase)}", fontWeight = FontWeight.Bold)
                }
                Text("Motivo: ${estado.motivo.trim()}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Quedará en el kardex y no se puede borrar.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            TextButton(onClick = alConfirmar) { Text("Sí, registrar", fontWeight = FontWeight.Black, color = colorTipo(tipo)) }
        },
        dismissButton = { TextButton(onClick = alCancelar) { Text("Revisar", color = MaterialTheme.colorScheme.onSurface) } },
    )
}

@Composable
private fun Hecho(hecho: AjusteHecho, alOtro: () -> Unit, alVolver: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = Marca.Exito, modifier = Modifier.size(72.dp))
        Text("${hecho.tipo.titulo} registrada", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        Text("En ${hecho.ubicacion}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Surface(color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                hecho.lineas.forEach { Text(it) }
            }
        }
        BotonPrincipal("Hacer otro ajuste", alOtro)
        TextButton(onClick = alVolver) { Text("Volver al inicio", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) }
    }
}
