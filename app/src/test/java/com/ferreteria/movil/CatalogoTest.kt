package com.ferreteria.movil

import com.ferreteria.movil.datos.Catalogo
import com.ferreteria.movil.datos.Resultado
import com.ferreteria.movil.datos.api.ClienteApi
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CatalogoTest {
    private lateinit var servidor: MockWebServer
    private lateinit var catalogo: Catalogo

    @Before
    fun iniciar() {
        servidor = MockWebServer().apply { start() }
        val api = ClienteApi.crear(servidor.url("/").toString())
        catalogo = Catalogo { api }
    }

    @After
    fun detener() = servidor.shutdown()

    @Test
    fun `busca por texto y lee la pagina con sus presentaciones`() = runTest {
        servidor.enqueue(MockResponse().setBody("""
            {"contenido":[{"id":5,"codigo":"PH-38","nombre":"Perno hexagonal 3/8 x 2","marca":"Fasten","unidadBase":"UNIDAD",
              "activo":true,"tipo":"Hexagonal","campoNuevo":true,
              "presentaciones":[{"id":9,"nombre":"Unidad","factor":1,"precioVenta":0.8,"principal":true,"activo":true,
                "decimales":0,"escalas":[{"cantidadMinima":100,"precio":0.65}]}]}],
             "pagina":0,"tamano":20,"totalElementos":41,"totalPaginas":3}
        """.trimIndent()))
        val r = catalogo.buscar(" perno 3/8 ", 0) as Resultado.Ok
        assertEquals(41L, r.valor.totalElementos)
        assertEquals(0.65, r.valor.contenido.single().presentaciones.single().escalas.single().precio, 0.0)
        assertEquals("/api/productos?texto=perno%203%2F8&page=0&size=20", servidor.takeRequest().path)
    }

    @Test
    fun `sin texto no manda el filtro y un 404 da un mensaje claro`() = runTest {
        servidor.enqueue(MockResponse().setBody("""{"contenido":[],"pagina":0,"tamano":20,"totalElementos":0,"totalPaginas":0}"""))
        catalogo.buscar("  ", 0)
        assertEquals("/api/productos?page=0&size=20", servidor.takeRequest().path)

        servidor.enqueue(MockResponse().setResponseCode(404).setBody("""{"codigo":"NO_ENCONTRADO","mensaje":"Producto no encontrado","detalle":[]}"""))
        assertEquals(Catalogo.NO_EXISTE, (catalogo.producto(77) as Resultado.Error).mensaje)
    }

    @Test
    fun `lee el stock por producto y ubicacion`() = runTest {
        servidor.enqueue(MockResponse().setBody("""
            [{"productoId":5,"productoNombre":"Perno","total":130,
              "ubicaciones":[{"ubicacionId":1,"ubicacionNombre":"ROMEL","tipo":"TIENDA","cantidad":10,"stockMinimo":20,"bajo":true},
                             {"ubicacionId":3,"ubicacionNombre":"Almacén Central","tipo":"ALMACEN","cantidad":120,"stockMinimo":50,"bajo":false}]}]
        """.trimIndent()))
        val stock = (catalogo.stock(listOf(5, 6)) as Resultado.Ok).valor
        assertEquals(130.0, stock.getValue(5).total, 0.0)
        assertEquals(true, stock.getValue(5).ubicaciones.first().bajo)
        assertEquals("/api/inventario/resumen?productoIds=5%2C6", servidor.takeRequest().path)
    }
}
