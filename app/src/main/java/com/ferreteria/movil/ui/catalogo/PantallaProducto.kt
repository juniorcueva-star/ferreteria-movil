package com.ferreteria.movil.ui.catalogo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Warehouse
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ferreteria.movil.datos.Formato
import com.ferreteria.movil.datos.api.Presentacion
import com.ferreteria.movil.datos.api.Producto
import com.ferreteria.movil.datos.api.ResumenStock
import com.ferreteria.movil.datos.api.StockUbicacion
import com.ferreteria.movil.datos.ofertaVigente
import com.ferreteria.movil.datos.precioActual
import com.ferreteria.movil.ui.comun.AvisoError
import com.ferreteria.movil.ui.comun.BarraSuperior
import com.ferreteria.movil.ui.comun.Cargando
import com.ferreteria.movil.ui.comun.EstadoVacio
import com.ferreteria.movil.ui.comun.Insignia
import com.ferreteria.movil.ui.tema.Marca

/** Detalle de un producto. Con [stockPrimero] (se abrio desde "Stock por ubicación") el stock va arriba. */
@Composable
fun PantallaProducto(vm: ProductoViewModel, stockPrimero: Boolean, alVolver: () -> Unit) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        BarraSuperior("Detalle del producto", alVolver)
        val producto = estado.producto
        when {
            estado.cargando -> Cargando(texto = "Cargando producto…")
            producto == null -> EstadoVacio(Icons.Outlined.CloudOff, "No se pudo abrir", estado.error.orEmpty(), accion = "Reintentar", alAccionar = vm::cargar)
            else -> Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Cabecera(producto)
                val stock: @Composable () -> Unit = { SeccionStock(producto, estado.stock, estado.errorStock) }
                if (stockPrimero) stock()
                SeccionPrecios(producto)
                if (!stockPrimero) stock()
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Cabecera(producto: Producto) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(producto.nombre, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        Text(
            listOfNotNull(producto.codigo.takeIf { it.isNotBlank() }?.let { "Código $it" }, producto.marca, producto.categoriaNombre).joinToString(" · "),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val datos = listOfNotNull(producto.tipo, producto.medida, producto.acabado)
        if (datos.isNotEmpty() || !producto.activo) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                datos.forEach { Insignia(it, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurface) }
                if (!producto.activo) Insignia("Inactivo", Marca.Peligro, Color.White)
            }
        }
        producto.descripcion?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
    }
}

@Composable
private fun Titulo(texto: String, detalle: String? = null) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(texto, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        detalle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
private fun Tarjeta(contenido: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { contenido() } }
}

@Composable
private fun SeccionPrecios(producto: Producto) {
    val activas = producto.presentaciones.filter { it.activo }.sortedByDescending { it.principal }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Titulo("Precios", "por presentación")
        if (activas.isEmpty()) Text("Este producto no tiene presentaciones a la venta.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        activas.forEach { TarjetaPresentacion(it, producto.unidadBase) }
    }
}

@Composable
private fun TarjetaPresentacion(p: Presentacion, unidadBase: String) {
    val oferta = p.ofertaVigente()
    Tarjeta {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(p.nombre, fontWeight = FontWeight.Bold)
                    if (p.principal) Insignia("Principal", MaterialTheme.colorScheme.onSurface, MaterialTheme.colorScheme.surface)
                }
                if (p.factor != 1.0) Text("Trae ${Formato.cantidad(p.factor, unidadBase)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(Formato.soles(p.precioActual()), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                if (oferta) Text(Formato.soles(p.precioVenta), color = MaterialTheme.colorScheme.onSurfaceVariant, textDecoration = TextDecoration.LineThrough)
            }
        }
        if (oferta) {
            Surface(color = Marca.AmarilloClaro, contentColor = Marca.Tinta, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Oferta vigente" + (Formato.fecha(p.ofertaHasta)?.let { " hasta el $it" } ?: ""),
                    fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
        if (p.escalas.isNotEmpty()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Text("Precio por mayor", style = MaterialTheme.typography.labelLarge)
            p.escalas.sortedBy { it.cantidadMinima }.forEach { e ->
                Row {
                    Text("Desde ${Formato.numero(e.cantidadMinima)}", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${Formato.soles(e.precio)} c/u", fontWeight = FontWeight.Bold)
                }
            }
        }
        p.codigoBarras?.takeIf { it.isNotBlank() }?.let {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SeccionStock(producto: Producto, stock: ResumenStock?, error: String?) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Titulo("Stock por ubicación", "en ${Formato.unidad(producto.unidadBase)}")
        when {
            error != null -> AvisoError(error)
            stock == null || stock.ubicaciones.isEmpty() -> Text("Todavía no hay stock registrado de este producto.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            else -> Tarjeta {
                // Primero las tiendas y al final el almacen
                stock.ubicaciones.sortedWith(compareBy({ it.tipo != "TIENDA" }, { it.ubicacionNombre })).forEachIndexed { i, u ->
                    if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    FilaUbicacion(u, producto.unidadBase)
                }
                HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.onSurface)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Total", fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                    Text(Formato.cantidad(stock.total, producto.unidadBase), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
private fun FilaUbicacion(u: StockUbicacion, unidadBase: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp), modifier = Modifier.size(38.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(if (u.tipo == "ALMACEN") Icons.Outlined.Warehouse else Icons.Outlined.Storefront, contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }
        Column(Modifier.weight(1f)) {
            Text(u.ubicacionNombre, fontWeight = FontWeight.Bold)
            Text(
                (if (u.tipo == "ALMACEN") "Almacén" else "Tienda") + " · mínimo ${Formato.numero(u.stockMinimo)}",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(Formato.cantidad(u.cantidad, unidadBase), fontWeight = FontWeight.Black, color = if (u.bajo) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
            if (u.bajo) Insignia("Stock bajo", Marca.Peligro, Color.White)
        }
    }
}
