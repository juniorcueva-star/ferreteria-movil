package com.ferreteria.movil.datos.api

import kotlinx.serialization.Serializable

/** Formato unico de error de la API (ErrorResponse del backend). */
@Serializable
data class ErrorApi(
    val codigo: String = "",
    val mensaje: String = "",
    val detalle: List<String> = emptyList(),
)

@Serializable
data class LoginPeticion(val username: String, val password: String)

/** expiraEn llega como instante ISO-8601 (Ej: 2026-11-29T18:00:00Z). */
@Serializable
data class LoginRespuesta(val token: String, val tipo: String = "Bearer", val expiraEn: String, val usuario: Usuario)

@Serializable
data class Usuario(
    val id: Long,
    val nombres: String,
    val username: String,
    val rol: String,
    val ubicacionId: Long? = null,
    val ubicacionNombre: String? = null,
    val activo: Boolean = true,
)

/** Pagina de resultados del backend (Spring): pagina empieza en 0. */
@Serializable
data class Pagina<T>(
    val contenido: List<T> = emptyList(),
    val pagina: Int = 0,
    val tamano: Int = 0,
    val totalElementos: Long = 0,
    val totalPaginas: Int = 0,
)

/** Precio por mayor: desde [cantidadMinima] (en la presentacion) cada una cuesta [precio]. */
@Serializable
data class Escala(val cantidadMinima: Double, val precio: Double)

/** Forma de vender un producto (unidad, caja x100, kilo...). [factor] = cuantas unidades base trae. */
@Serializable
data class Presentacion(
    val id: Long,
    val nombre: String,
    val factor: Double = 1.0,
    val precioVenta: Double = 0.0,
    val codigoBarras: String? = null,
    val principal: Boolean = false,
    val activo: Boolean = true,
    val precioOferta: Double? = null,
    val ofertaDesde: String? = null,
    val ofertaHasta: String? = null,
    val escalas: List<Escala> = emptyList(),
)

@Serializable
data class Producto(
    val id: Long,
    val codigo: String = "",
    val nombre: String,
    val descripcion: String? = null,
    val marca: String? = null,
    val categoriaNombre: String? = null,
    val unidadBase: String = "UNIDAD",
    val imagenUrl: String? = null,
    val activo: Boolean = true,
    val presentaciones: List<Presentacion> = emptyList(),
    val tipo: String? = null,
    val acabado: String? = null,
    val medida: String? = null,
)

/** Stock de un producto en una tienda o en el almacen, en unidad base. */
@Serializable
data class StockUbicacion(
    val ubicacionId: Long,
    val ubicacionNombre: String,
    val tipo: String = "TIENDA",
    val cantidad: Double = 0.0,
    val stockMinimo: Double = 0.0,
    val bajo: Boolean = false,
)

@Serializable
data class ResumenStock(
    val productoId: Long = 0,
    val ubicaciones: List<StockUbicacion> = emptyList(),
    val total: Double = 0.0,
)

/** Ajuste de inventario. El almacenero no manda ubicacionId: el backend usa su almacen. */
@Serializable
data class AjustePeticion(
    val ubicacionId: Long? = null,
    val tipo: String,
    val motivo: String,
    val detalles: List<DetalleAjuste>,
)

/** [cantidad] va en la presentacion elegida; sin presentacion, en unidad base. */
@Serializable
data class DetalleAjuste(val productoId: Long, val presentacionId: Long? = null, val cantidad: Double)
