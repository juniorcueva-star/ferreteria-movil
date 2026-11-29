package com.ferreteria.movil

import com.ferreteria.movil.datos.Errores
import com.ferreteria.movil.datos.ProbadorConexion
import com.ferreteria.movil.datos.Resultado
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ProbadorConexionTest {
    private lateinit var servidor: MockWebServer

    @Before
    fun iniciar() {
        servidor = MockWebServer().apply { start() }
    }

    @After
    fun detener() = servidor.shutdown()

    @Test
    fun `reconoce el backend de Ivera por su error 401 sin token`() = runTest {
        servidor.enqueue(
            MockResponse().setResponseCode(401)
                .setBody("""{"codigo":"NO_AUTENTICADO","mensaje":"Inicia sesión","detalle":[],"fecha":"2026-11-29T10:00:00-05:00"}"""),
        )
        val resultado = ProbadorConexion.probar(servidor.url("/").toString())
        assertEquals(Resultado.Ok(Unit), resultado)
        assertEquals("/api/auth/me", servidor.takeRequest().path)
    }

    @Test
    fun `avisa si en esa direccion responde otra cosa`() = runTest {
        servidor.enqueue(MockResponse().setResponseCode(404).setBody("<html>Router</html>"))
        val resultado = ProbadorConexion.probar(servidor.url("/").toString())
        assertEquals(ProbadorConexion.NO_ES_IVERA, (resultado as Resultado.Error).mensaje)
    }

    @Test
    fun `sin servidor encendido da un mensaje claro`() = runTest {
        val url = servidor.url("/").toString()
        servidor.shutdown()
        val resultado = ProbadorConexion.probar(url)
        assertTrue(resultado is Resultado.Error)
        assertEquals(Errores.SIN_CONEXION, (resultado as Resultado.Error).mensaje)
    }
}
