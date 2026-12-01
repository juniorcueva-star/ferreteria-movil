package com.ferreteria.movil.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.ferreteria.movil.datos.Sesion
import com.ferreteria.movil.datos.api.Usuario
import com.ferreteria.movil.ui.ajuste.AjusteViewModel
import com.ferreteria.movil.ui.ajuste.PantallaAjuste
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
class PantallaAjusteTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun sesion(rol: String) = Sesion("t", "2099-01-01T00:00:00Z", Usuario(1, "Ana", "u", rol, 3, "Almacén Central"))

    private fun mostrar(vm: AjusteViewModel, alBuscar: () -> Unit = {}) = compose.setContent {
        IveraTema(oscuro = false) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { PantallaAjuste(vm, {}, alBuscar, {}) }
        }
    }

    @Test
    fun `el almacenero registra una entrada en su almacen`() {
        val inventario = InventarioFalso()
        val vm = AjusteViewModel(CatalogoFalso(), inventario, sesion("ALMACENERO"))
        mostrar(vm)
        compose.onNodeWithText("Tu almacén (el almacenero solo ajusta el suyo)").assertIsDisplayed()
        compose.onNodeWithText("Entrada").performClick()
        vm.agregar(1)
        compose.waitForIdle()
        compose.onNodeWithText("Caja x100").performClick()
        compose.onNodeWithTag("cantidad-0").performTextInput("2")
        compose.onNodeWithText("= 200 und").assertIsDisplayed()
        compose.onNodeWithTag("campo-motivo").performScrollTo().performTextInput("Llegó pedido de Fasten")
        compose.capturar("15-ajuste-entrada")

        compose.onNodeWithText("Registrar entrada").performScrollTo().performClick()
        compose.onNodeWithText("¿Registrar entrada?").assertIsDisplayed()
        compose.onNodeWithText("Sí, registrar").performClick()
        compose.onNodeWithText("Entrada registrada").assertIsDisplayed()
        assertEquals(1, inventario.registrados.size)
        compose.capturar("17-ajuste-registrado")
    }

    @Test
    fun `el dueño elige la tienda y ve si no alcanza el stock`() {
        var buscar = 0
        val vm = AjusteViewModel(CatalogoFalso(), InventarioFalso(), sesion("ADMIN"))
        mostrar(vm) { buscar++ }
        compose.onNodeWithText("Buscar").performClick()
        assertEquals(1, buscar)
        compose.onNodeWithText("Salida").performClick()
        compose.onNodeWithText("ROMEL").performClick()
        vm.agregar(1)
        compose.waitForIdle()
        compose.onNodeWithText("Stock en ROMEL: 12 und").assertIsDisplayed()
        compose.onNodeWithTag("cantidad-0").performTextInput("20")
        compose.onNodeWithTag("campo-motivo").performScrollTo().performTextInput("Venta sin registrar")
        compose.onNodeWithText("Registrar salida").performScrollTo().performClick()
        compose.onNodeWithText("No hay suficiente Perno hexagonal 3/8\" x 2\" en ROMEL: hay 12 und.").performScrollTo().assertIsDisplayed()
        compose.capturar("16-ajuste-salida-sin-stock")
    }
}
