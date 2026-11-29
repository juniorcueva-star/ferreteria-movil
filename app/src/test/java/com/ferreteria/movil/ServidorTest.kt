package com.ferreteria.movil

import com.ferreteria.movil.datos.Servidor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ServidorTest {

    @Test
    fun `una IP sola usa http y el puerto 8080 del backend`() {
        assertEquals("http://192.168.1.10:8080/", Servidor.normalizar("192.168.1.10"))
        assertEquals("http://192.168.1.10:8080/", Servidor.normalizar("  192.168.1.10/ "))
    }

    @Test
    fun `respeta el puerto y el esquema que escribe el usuario`() {
        assertEquals("http://192.168.1.10:9090/", Servidor.normalizar("192.168.1.10:9090"))
        assertEquals("https://ivera.pe/", Servidor.normalizar("HTTPS://ivera.pe"))
        assertEquals("http://laptop-tienda:8080/", Servidor.normalizar("http://laptop-tienda:8080/"))
    }

    @Test
    fun `rechaza direcciones invalidas`() {
        assertNull(Servidor.normalizar(""))
        assertNull(Servidor.normalizar("192.168.1 .10"))
        assertNull(Servidor.normalizar("192.168.1.10:abc"))
        assertNull(Servidor.normalizar("192.168.1.10:99999"))
        assertNull(Servidor.normalizar("http://ivera.pe/api"))
        assertNull(Servidor.normalizar("http://"))
    }
}
