package com.ferreteria.movil.ui.catalogo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ferreteria.movil.datos.Formato
import com.ferreteria.movil.datos.api.Producto
import com.ferreteria.movil.datos.api.ResumenStock
import com.ferreteria.movil.datos.ofertaVigente
import com.ferreteria.movil.datos.precioActual
import com.ferreteria.movil.datos.presentacionPrincipal
import com.ferreteria.movil.ui.comun.AvisoError
import com.ferreteria.movil.ui.comun.BarraSuperior
import com.ferreteria.movil.ui.comun.Cargando
import com.ferreteria.movil.ui.comun.EstadoVacio
import com.ferreteria.movil.ui.comun.Insignia
import com.ferreteria.movil.ui.tema.Marca

@Composable
fun PantallaBuscar(vm: BuscarViewModel, alVolver: () -> Unit, alAbrirProducto: (Long) -> Unit) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
        BarraSuperior(vm.modo.titulo, alVolver)
        OutlinedTextField(
            value = estado.texto,
            onValueChange = vm::cambiarTexto,
            placeholder = { Text("Nombre, código o medida") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            trailingIcon = {
                if (estado.texto.isNotEmpty()) {
                    IconButton(onClick = { vm.cambiarTexto(""); vm.buscarAhora() }) { Icon(Icons.Outlined.Close, contentDescription = "Borrar búsqueda") }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { vm.buscarAhora() }),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).testTag("campo-buscar"),
        )
        when {
            estado.cargando -> Cargando(texto = "Buscando productos…")
            estado.error != null && estado.productos.isEmpty() -> EstadoVacio(
                Icons.Outlined.CloudOff, "No se pudo buscar", estado.error!!, accion = "Reintentar", alAccionar = vm::buscarAhora,
            )
            estado.productos.isEmpty() -> EstadoVacio(
                Icons.Outlined.SearchOff,
                if (estado.buscado.isBlank()) "Todavía no hay productos" else "Sin resultados",
                if (estado.buscado.isBlank()) "Cuando se registren productos en el sistema web aparecerán aquí."
                else "No encontramos productos con “${estado.buscado.trim()}”. Prueba con otra palabra o con el código.",
            )
            else -> Lista(estado, vm.modo, alAbrirProducto, vm::cargarMas)
        }
    }
}

@Composable
private fun Lista(estado: EstadoBusqueda, modo: ModoBusqueda, alAbrir: (Long) -> Unit, alLlegarAlFinal: () -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize().testTag("lista-productos"),
    ) {
        item {
            val n = estado.total
            Text(if (n == 1L) "1 producto" else "${Formato.numero(n.toDouble())} productos", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
        items(estado.productos, key = { it.id }) { producto ->
            FilaProducto(producto, modo, estado.stock[producto.id], { alAbrir(producto.id) })
        }
        if (estado.hayMas || estado.cargandoMas) {
            item {
                LaunchedEffect(estado.productos.size) { alLlegarAlFinal() }
                Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(26.dp), strokeWidth = 2.5.dp, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
        estado.error?.let { item { AvisoError(it) } }
    }
}

@Composable
private fun FilaProducto(producto: Producto, modo: ModoBusqueda, stock: ResumenStock?, alPulsar: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = "Ver detalle", onClick = alPulsar),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(color = Marca.AmarilloClaro, contentColor = Marca.Tinta, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(46.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Inventory2, contentDescription = null) }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(producto.nombre, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    listOfNotNull(producto.codigo.takeIf { it.isNotBlank() }, producto.marca, producto.medida).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                if (!producto.activo) Insignia("Inactivo", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
            }
            when (modo) {
                ModoBusqueda.PRECIOS, ModoBusqueda.ELEGIR -> PrecioCorto(producto)
                ModoBusqueda.STOCK -> StockCorto(producto, stock)
            }
        }
    }
}

@Composable
private fun PrecioCorto(producto: Producto) {
    val principal = producto.presentacionPrincipal() ?: return
    val oferta = principal.ofertaVigente()
    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        if (oferta) Insignia("Oferta", Marca.Amarillo, Marca.Tinta)
        Text(Formato.soles(principal.precioActual()), fontWeight = FontWeight.Black)
        if (oferta) {
            Text(Formato.soles(principal.precioVenta), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textDecoration = TextDecoration.LineThrough)
        }
        Text(principal.nombre, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}

@Composable
private fun StockCorto(producto: Producto, stock: ResumenStock?) {
    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        if (stock == null) {
            Text("—", fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurfaceVariant)
            return@Column
        }
        Text(Formato.cantidad(stock.total, producto.unidadBase), fontWeight = FontWeight.Black)
        Text("en total", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        val bajas = stock.ubicaciones.count { it.bajo }
        if (bajas > 0) Insignia(if (bajas == 1) "Bajo en 1 lugar" else "Bajo en $bajas lugares", Marca.Peligro, androidx.compose.ui.graphics.Color.White)
    }
}
