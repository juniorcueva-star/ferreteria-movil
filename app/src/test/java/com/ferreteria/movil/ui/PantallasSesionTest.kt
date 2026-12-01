package com.ferreteria.movil.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.ferreteria.movil.datos.Resultado
import com.ferreteria.movil.datos.Sesion
import com.ferreteria.movil.datos.api.Usuario
import com.ferreteria.movil.ui.inicio.PantallaInicio
import com.ferreteria.movil.ui.login.LoginViewModel
import com.ferreteria.movil.ui.login.PantallaLogin
import com.ferreteria.movil.ui.tema.IveraTema
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class PantallasSesionTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun sesion(rol: String, ubicacion: String) =
        Sesion("t", "2099-01-01T00:00:00Z", Usuario(1, "Carla Mendoza", "u", rol, 2, ubicacion))

    @Test
    fun `inicio de sesion pide usuario y clave antes de llamar al servidor`() {
        var llamadas = 0
        val vm = LoginViewModel { _, _ -> llamadas++; Resultado.Error("Usuario o contraseña incorrectos.") }
        compose.setContent { IveraTema(oscuro = false) { PantallaLogin("http://192.168.1.10:8080/", {}, vm) } }
        compose.capturar("03-iniciar-sesion")

        compose.onNodeWithText("Ingresar").performClick()
        compose.onNodeWithText("Escribe tu usuario y tu contraseña.").assertIsDisplayed()
        assertEquals(0, llamadas)

        compose.onNodeWithTag("campo-usuario").performTextInput("vendedor1")
        compose.onNodeWithTag("campo-clave").performTextInput("mala")
        compose.onNodeWithText("Ingresar").performClick()
        compose.onNodeWithText("Usuario o contraseña incorrectos.").assertIsDisplayed()
        assertEquals(1, llamadas)
        compose.capturar("04-iniciar-sesion-error")
    }

    @Test
    fun `el vendedor no ve el ajuste de inventario`() {
        compose.setContent { IveraTema(oscuro = false) { PantallaInicio(sesion("VENDEDOR", "Tienda Centro"), emptySet(), {}, {}) } }
        compose.onNodeWithText("Hola, Carla").assertIsDisplayed()
        compose.onNodeWithText("Vendedor").assertIsDisplayed()
        compose.onNodeWithText("Ajustar inventario").assertDoesNotExist()
        compose.capturar("05-inicio-vendedor")
    }

    @Test
    fun `el almacenero si ve el ajuste de inventario`() {
        compose.setContent { IveraTema(oscuro = false) { PantallaInicio(sesion("ALMACENERO", "Almacén Central"), emptySet(), {}, {}) } }
        compose.onNodeWithText("Ajustar inventario").assertIsDisplayed()
        compose.capturar("06-inicio-almacenero")
    }

    @Test
    fun `el dueño ve todo listo y el modo oscuro se distingue`() {
        compose.setContent {
            IveraTema(oscuro = true) {
                androidx.compose.material3.Surface(androidx.compose.ui.Modifier.fillMaxSize(), color = androidx.compose.material3.MaterialTheme.colorScheme.background) {
                    PantallaInicio(sesion("ADMIN", "Oficina"), com.ferreteria.movil.ui.inicio.Accion.entries.toSet(), {}, {})
                }
            }
        }
        compose.onNodeWithText("Dueño").assertIsDisplayed()
        compose.onNodeWithText("Ajustar inventario").assertIsDisplayed()
        compose.onNodeWithText("Próximamente").assertDoesNotExist()
        compose.capturar("18-inicio-dueno-oscuro")
    }
}
