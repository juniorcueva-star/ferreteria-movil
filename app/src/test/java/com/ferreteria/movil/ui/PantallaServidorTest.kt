package com.ferreteria.movil.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.ferreteria.movil.datos.Preferencias
import com.ferreteria.movil.datos.Resultado
import com.ferreteria.movil.ui.servidor.PantallaServidor
import com.ferreteria.movil.ui.servidor.ServidorViewModel
import com.ferreteria.movil.ui.tema.IveraTema
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class PantallaServidorTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun vm(respuesta: Resultado<Unit>) =
        ServidorViewModel(Preferencias(ApplicationProvider.getApplicationContext()), probar = { respuesta })

    @Test
    fun `muestra la pantalla para conectar con el servidor`() {
        compose.setContent { IveraTema(oscuro = false) { PantallaServidor(alGuardar = {}, vm = vm(Resultado.Ok(Unit))) } }
        compose.onNodeWithText("Conectar con el servidor").assertIsDisplayed()
        compose.capturar("01-conectar-servidor")
    }

    @Test
    fun `explica el error si no hay conexion`() {
        compose.setContent {
            IveraTema(oscuro = false) { PantallaServidor(alGuardar = {}, vm = vm(Resultado.Error("No se pudo conectar con el servidor."))) }
        }
        compose.onNodeWithTag("campo-servidor").performTextInput("192.168.1.10")
        compose.onNodeWithText("Probar y guardar").performClick()
        compose.onNodeWithText("No se pudo conectar con el servidor.").assertIsDisplayed()
        compose.capturar("02-conectar-servidor-error")
    }
}
