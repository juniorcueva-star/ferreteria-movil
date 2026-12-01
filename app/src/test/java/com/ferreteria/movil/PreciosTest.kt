package com.ferreteria.movil

import com.ferreteria.movil.datos.Formato
import com.ferreteria.movil.datos.api.Presentacion
import com.ferreteria.movil.datos.api.Producto
import com.ferreteria.movil.datos.ofertaVigente
import com.ferreteria.movil.datos.precioActual
import com.ferreteria.movil.datos.presentacionPrincipal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PreciosTest {
    private val hoy = LocalDate.of(2026, 12, 1)
    private fun pres(oferta: Double?, desde: String?, hasta: String?) =
        Presentacion(1, "Unidad", precioVenta = 1.50, precioOferta = oferta, ofertaDesde = desde, ofertaHasta = hasta)

    @Test
    fun `la oferta solo vale dentro de sus fechas`() {
        assertTrue(pres(1.20, "2026-11-20", "2026-12-15").ofertaVigente(hoy))
        assertTrue(pres(1.20, null, null).ofertaVigente(hoy))
        assertTrue(pres(1.20, "2026-12-01T00:00:00", "2026-12-01").ofertaVigente(hoy))
        assertFalse(pres(1.20, "2026-12-02", null).ofertaVigente(hoy))
        assertFalse(pres(1.20, null, "2026-11-30").ofertaVigente(hoy))
        assertFalse(pres(null, null, null).ofertaVigente(hoy))
        assertEquals(1.20, pres(1.20, null, "2026-12-15").precioActual(hoy), 0.0)
        assertEquals(1.50, pres(1.20, null, "2026-11-30").precioActual(hoy), 0.0)
    }

    @Test
    fun `formatos en soles y en unidad base`() {
        assertEquals("S/ 1,250.50", Formato.soles(1250.5))
        assertEquals("120 und", Formato.cantidad(120.0, "UNIDAD"))
        assertEquals("2.5 kg", Formato.cantidad(2.5, "KILO"))
        assertEquals("15/12/2026", Formato.fecha("2026-12-15"))
    }

    @Test
    fun `la principal es la marcada o la primera activa`() {
        val a = Presentacion(1, "Unidad", activo = false, principal = true)
        val b = Presentacion(2, "Caja x100")
        val c = Presentacion(3, "Ciento", principal = true)
        assertEquals(3L, Producto(1, nombre = "x", presentaciones = listOf(a, b, c)).presentacionPrincipal()?.id)
        assertEquals(2L, Producto(1, nombre = "x", presentaciones = listOf(a, b)).presentacionPrincipal()?.id)
    }
}
