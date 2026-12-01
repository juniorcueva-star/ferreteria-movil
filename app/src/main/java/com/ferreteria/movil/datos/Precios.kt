package com.ferreteria.movil.datos

import com.ferreteria.movil.datos.api.Presentacion
import com.ferreteria.movil.datos.api.Producto
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** La oferta vale si tiene precio y hoy esta dentro de sus fechas (una fecha vacia no limita). */
fun Presentacion.ofertaVigente(hoy: LocalDate = LocalDate.now()): Boolean {
    if (precioOferta == null || precioOferta <= 0.0) return false
    val desde = Formato.leerFecha(ofertaDesde)
    val hasta = Formato.leerFecha(ofertaHasta)
    return (desde == null || !hoy.isBefore(desde)) && (hasta == null || !hoy.isAfter(hasta))
}

/** Precio que paga hoy el cliente por una presentacion (oferta si esta vigente). */
fun Presentacion.precioActual(hoy: LocalDate = LocalDate.now()): Double =
    if (ofertaVigente(hoy)) precioOferta!! else precioVenta

/** La presentacion principal; si no hay, la primera activa. */
fun Producto.presentacionPrincipal(): Presentacion? =
    presentaciones.filter { it.activo }.let { activas -> activas.firstOrNull { it.principal } ?: activas.firstOrNull() }

object Formato {
    private val simbolos = DecimalFormatSymbols(Locale.US)
    private val dosDecimales = DecimalFormat("#,##0.00", simbolos)
    private val hastaTres = DecimalFormat("#,##0.###", simbolos)
    private val dia = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    fun soles(valor: Double): String = "S/ " + dosDecimales.format(valor)

    fun numero(valor: Double): String = hastaTres.format(valor)

    /** Ej: "120 und", "2.5 kg", "30 m". */
    fun cantidad(valor: Double, unidadBase: String): String = "${numero(valor)} ${unidad(unidadBase)}"

    fun unidad(unidadBase: String): String = when (unidadBase.uppercase()) {
        "KILO" -> "kg"
        "METRO" -> "m"
        else -> "und"
    }

    /** Acepta "2026-12-15" o "2026-12-15T00:00:00". */
    fun leerFecha(texto: String?): LocalDate? = texto?.takeIf { it.length >= 10 }?.let { runCatching { LocalDate.parse(it.take(10)) }.getOrNull() }

    fun fecha(texto: String?): String? = leerFecha(texto)?.format(dia)
}
