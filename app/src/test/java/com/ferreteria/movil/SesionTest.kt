package com.ferreteria.movil

import com.ferreteria.movil.datos.EstadoGuardado
import com.ferreteria.movil.datos.Rol
import com.ferreteria.movil.datos.Sesion
import com.ferreteria.movil.datos.api.Usuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class SesionTest {
    private val usuario = Usuario(1, "Carla Mendoza", "vendedor1", "VENDEDOR", 2, "Tienda Centro")

    @Test
    fun `la sesion vale hasta la hora en que vence el token`() {
        val sesion = Sesion("abc", "2026-11-29T18:00:00Z", usuario)
        assertTrue(sesion.vigente(Instant.parse("2026-11-29T17:59:00Z")))
        assertFalse(sesion.vigente(Instant.parse("2026-11-29T18:00:01Z")))
        assertFalse(Sesion("abc", "fecha rota", usuario).vigente())
    }

    @Test
    fun `reconoce los roles del sistema y quien ajusta inventario`() {
        assertEquals(Rol.ALMACENERO, Rol.desde("ALMACENERO"))
        assertEquals(Rol.DESCONOCIDO, Rol.desde("CAJERO"))
        assertTrue(Rol.ADMIN.ajustaInventario)
        assertTrue(Rol.ALMACENERO.ajustaInventario)
        assertFalse(Rol.VENDEDOR.ajustaInventario)
    }

    @Test
    fun `la app arranca donde corresponde segun lo guardado`() {
        val sesion = Sesion("abc", "2099-01-01T00:00:00Z", usuario)
        assertEquals(Rutas.SERVIDOR, Rutas.base(EstadoGuardado(null, null)))
        assertEquals(Rutas.LOGIN, Rutas.base(EstadoGuardado("http://192.168.1.10:8080/", null)))
        assertEquals(Rutas.INICIO, Rutas.base(EstadoGuardado("http://192.168.1.10:8080/", sesion)))
    }
}
