package com.ferreteria.movil

import androidx.test.core.app.ApplicationProvider
import com.ferreteria.movil.datos.Conexion
import com.ferreteria.movil.datos.Preferencias
import com.ferreteria.movil.datos.Resultado
import com.ferreteria.movil.datos.Sesion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ConexionTest {
    private lateinit var servidor: MockWebServer
    private lateinit var preferencias: Preferencias

    private val loginOk = """
        {"token":"tok-123","tipo":"Bearer","expiraEn":"2099-01-01T00:00:00Z",
         "usuario":{"id":7,"nombres":"Pedro Huamán","username":"almacen1","rol":"ALMACENERO",
                    "ubicacionId":3,"ubicacionNombre":"Almacén Central","activo":true,"campoNuevo":1}}
    """.trimIndent()

    @Before
    fun iniciar() = runTest {
        servidor = MockWebServer().apply { start() }
        preferencias = Preferencias(ApplicationProvider.getApplicationContext())
        preferencias.guardarServidor(servidor.url("/").toString())
        preferencias.cerrarSesion()
    }

    @After
    fun detener() = servidor.shutdown()

    @Test
    fun `al entrar guarda la sesion y manda el token en las siguientes peticiones`() = runTest {
        val conexion = Conexion(preferencias, this)
        servidor.enqueue(MockResponse().setBody(loginOk))
        val r = conexion.iniciarSesion(" almacen1 ", "clave")

        val sesion = (r as Resultado.Ok<Sesion>).valor
        assertEquals("Almacén Central", sesion.usuario.ubicacionNombre)
        assertEquals("tok-123", preferencias.sesion.first()?.token)
        val login = servidor.takeRequest()
        assertEquals("/api/auth/login", login.path)
        assertEquals("""{"username":"almacen1","password":"clave"}""", login.body.readUtf8())

        servidor.enqueue(MockResponse().setBody(loginOk.substringAfter("\"usuario\":").removeSuffix("}")))
        conexion.api()!!.usuarioActual()
        assertEquals("Bearer tok-123", servidor.takeRequest().getHeader("Authorization"))
    }

    @Test
    fun `usuario o clave incorrectos dan un mensaje claro`() = runTest {
        servidor.enqueue(
            MockResponse().setResponseCode(401)
                .setBody("""{"codigo":"CREDENCIALES_INVALIDAS","mensaje":"Usuario o contrasena incorrectos","detalle":[]}"""),
        )
        val r = Conexion(preferencias, this).iniciarSesion("almacen1", "mala")
        assertEquals(Conexion.CREDENCIALES, (r as Resultado.Error).mensaje)
        assertNull(preferencias.sesion.first())
    }

    @Test
    fun `si el servidor rechaza el token se cierra la sesion`() = runTest {
        val conexion = Conexion(preferencias, this)
        servidor.enqueue(MockResponse().setBody(loginOk))
        conexion.iniciarSesion("almacen1", "clave")
        servidor.enqueue(MockResponse().setResponseCode(401).setBody("""{"codigo":"NO_AUTENTICADO","mensaje":"x","detalle":[]}"""))

        runCatching { conexion.api()!!.usuarioActual() }
        testScheduler.advanceUntilIdle()
        // El borrado lo guarda DataStore en su propio hilo: se espera en tiempo real (maximo 5 s)
        val sesion = withContext(Dispatchers.Default) { withTimeoutOrNull(5_000) { preferencias.sesion.first { it == null } } ?: preferencias.sesion.first() }
        assertNull(sesion)
    }
}
