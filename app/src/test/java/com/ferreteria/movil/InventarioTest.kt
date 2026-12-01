package com.ferreteria.movil

import com.ferreteria.movil.datos.Inventario
import com.ferreteria.movil.datos.Resultado
import com.ferreteria.movil.datos.api.AjustePeticion
import com.ferreteria.movil.datos.api.ClienteApi
import com.ferreteria.movil.datos.api.DetalleAjuste
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class InventarioTest {
    private lateinit var servidor: MockWebServer
    private lateinit var inventario: Inventario

    @Before
    fun iniciar() {
        servidor = MockWebServer().apply { start() }
        val api = ClienteApi.crear(servidor.url("/").toString())
        inventario = Inventario { api }
    }

    @After
    fun detener() = servidor.shutdown()

    @Test
    fun `manda el ajuste sin campos vacios y acepta la respuesta 201`() = runTest {
        servidor.enqueue(MockResponse().setResponseCode(201).setBody("""[{"id":1,"tipo":"AJUSTE_ENTRADA","cantidad":200}]"""))
        val r = inventario.registrar(AjustePeticion(null, "ENTRADA", "Llegó pedido", listOf(DetalleAjuste(5, null, 3.0))))
        assertEquals(Resultado.Ok(Unit), r)
        val peticion = servidor.takeRequest()
        assertEquals("POST", peticion.method)
        assertEquals("/api/inventario/ajustes", peticion.path)
        assertEquals("""{"tipo":"ENTRADA","motivo":"Llegó pedido","detalles":[{"productoId":5,"cantidad":3.0}]}""", peticion.body.readUtf8())
    }

    @Test
    fun `muestra el mensaje del backend si no hay permiso o falta stock`() = runTest {
        servidor.enqueue(MockResponse().setResponseCode(403).setBody("""{"codigo":"ACCESO_DENEGADO","mensaje":"Solo puedes ajustar tu almacén","detalle":[]}"""))
        val r = inventario.registrar(AjustePeticion(1, "SALIDA", "Merma", listOf(DetalleAjuste(5, null, 1.0))))
        assertEquals("Solo puedes ajustar tu almacén", (r as Resultado.Error).mensaje)

        servidor.enqueue(MockResponse().setBody("""[{"productoId":5,"total":10,"ubicaciones":[
            {"ubicacionId":3,"ubicacionNombre":"Almacén Central","tipo":"ALMACEN","cantidad":4},
            {"ubicacionId":1,"ubicacionNombre":"ROMEL","tipo":"TIENDA","cantidad":6}]}]"""))
        val ubicaciones = (inventario.ubicaciones() as Resultado.Ok).valor
        assertEquals(listOf("ROMEL", "Almacén Central"), ubicaciones.map { it.nombre })
        servidor.takeRequest()
        assertEquals("/api/inventario/resumen", servidor.takeRequest().path)
    }
}
