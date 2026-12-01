package com.ferreteria.movil.ui

import android.Manifest
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.ferreteria.movil.datos.api.Producto
import com.ferreteria.movil.ui.escaner.EscanerViewModel
import com.ferreteria.movil.ui.escaner.PantallaEscaner
import com.ferreteria.movil.ui.tema.IveraTema
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class PantallaEscanerTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun darPermiso() = shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(Manifest.permission.CAMERA)

    /** Cámara de prueba: un fondo oscuro que, al tocarlo, "lee" [codigo] (solo si la pantalla está leyendo). */
    private fun camaraFalsa(codigo: String): @Composable (Boolean, Boolean, (String) -> Unit, Modifier) -> Unit = { activo, _, alLeer, modifier ->
        Box(
            modifier.background(Brush.verticalGradient(listOf(Color(0xFF3A3A3A), Color(0xFF1A1A1A))))
                .testTag("camara").clickable { if (activo) alLeer(codigo) },
        )
    }

    private fun mostrar(vm: EscanerViewModel, codigo: String, alEncontrar: (Producto) -> Unit = {}) = compose.setContent {
        IveraTema(oscuro = false) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                PantallaEscaner(vm, {}, alEncontrar, camara = camaraFalsa(codigo))
            }
        }
    }

    @Test
    fun `al leer un codigo conocido abre el producto`() {
        darPermiso()
        var abierto: Producto? = null
        mostrar(EscanerViewModel(CatalogoFalso()), "7750001000028") { abierto = it }
        compose.onNodeWithText("Código dentro del recuadro").assertIsDisplayed()
        compose.capturar("12-escanear-codigo")
        compose.onNodeWithTag("camara").performClick()
        compose.waitForIdle()
        assertEquals(1L, abierto?.id)
    }

    @Test
    fun `si el codigo no existe avisa y deja escanear otra vez`() {
        darPermiso()
        var abierto: Producto? = null
        mostrar(EscanerViewModel(CatalogoFalso()), "123456789") { abierto = it }
        compose.onNodeWithTag("camara").performClick()
        compose.onNodeWithText("No hay ningún producto con el código 123456789.").assertIsDisplayed()
        compose.capturar("13-escanear-no-existe")
        assertNull(abierto)
        compose.onNodeWithText("Escanear otra vez").performClick()
        compose.onNodeWithText("No hay ningún producto con el código 123456789.").assertDoesNotExist()
    }

    @Test
    fun `sin permiso de camara explica y permite escribir el codigo`() {
        var abierto: Producto? = null
        mostrar(EscanerViewModel(CatalogoFalso()), "x") { abierto = it }
        compose.onNodeWithText("Se necesita la cámara").assertIsDisplayed()
        compose.onNodeWithTag("camara").assertDoesNotExist()
        compose.onNodeWithTag("campo-codigo").performTextInput("7750001000011")
        compose.capturar("14-escanear-sin-permiso")
        compose.onNodeWithText("Buscar").performClick()
        compose.waitForIdle()
        assertEquals(1L, abierto?.id)
    }
}
