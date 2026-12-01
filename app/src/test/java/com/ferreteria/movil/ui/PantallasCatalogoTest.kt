package com.ferreteria.movil.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.ferreteria.movil.ui.catalogo.BuscarViewModel
import com.ferreteria.movil.ui.catalogo.ModoBusqueda
import com.ferreteria.movil.ui.catalogo.PantallaBuscar
import com.ferreteria.movil.ui.catalogo.PantallaProducto
import com.ferreteria.movil.ui.catalogo.ProductoViewModel
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
class PantallasCatalogoTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `buscar muestra precios, oferta y abre el detalle`() {
        val catalogo = CatalogoFalso()
        val vm = BuscarViewModel(catalogo, ModoBusqueda.PRECIOS, espera = 0)
        var abierto = 0L
        compose.setContent { Tema(oscuro = false) { PantallaBuscar(vm, {}, { abierto = it }) } }
        compose.onNodeWithText("4 productos").assertIsDisplayed()
        compose.onNodeWithText("S/ 0.70").assertIsDisplayed()
        compose.onNodeWithText("Oferta").assertIsDisplayed()
        compose.capturar("07-buscar-producto")

        compose.onNodeWithText("Perno hexagonal 3/8\" x 2\"").performClick()
        assertEquals(1L, abierto)
    }

    @Test
    fun `sin resultados lo dice claramente`() {
        val catalogo = CatalogoFalso()
        val vm = BuscarViewModel(catalogo, ModoBusqueda.PRECIOS, espera = 0)
        compose.setContent { Tema(oscuro = false) { PantallaBuscar(vm, {}, {}) } }
        compose.onNodeWithTag("campo-buscar").performTextInput("taladro")
        compose.onNodeWithTag("campo-buscar").performImeAction()
        compose.onNodeWithText("Sin resultados").assertIsDisplayed()
        assertEquals("taladro", catalogo.busquedas.last())
        compose.capturar("08-buscar-sin-resultados")
    }

    @Test
    fun `stock por ubicacion muestra el total y avisa si esta bajo`() {
        val vm = BuscarViewModel(CatalogoFalso(), ModoBusqueda.STOCK, espera = 0)
        compose.setContent { Tema(oscuro = false) { PantallaBuscar(vm, {}, {}) } }
        compose.onNodeWithText("1,297 und").assertIsDisplayed()
        compose.onNodeWithText("Bajo en 2 lugares").assertIsDisplayed()
        compose.capturar("09-stock-por-ubicacion")
    }

    @Test
    fun `el detalle muestra presentaciones, precio por mayor y stock en cada lugar`() {
        val vm = ProductoViewModel(CatalogoFalso(), 1)
        compose.setContent { Tema(oscuro = false) { PantallaProducto(vm, stockPrimero = false, alVolver = {}) } }
        compose.onNodeWithText("Caja x100").assertIsDisplayed()
        compose.onNodeWithText("Desde 100").assertIsDisplayed()
        compose.onNodeWithText("Oferta vigente", substring = true).assertIsDisplayed()
        compose.capturar("10-detalle-producto")
        compose.onNodeWithText("Almacén Central").performScrollToNodeOrSelf()
        compose.onNodeWithText("Stock bajo").assertIsDisplayed()
        compose.onNodeWithText("1,297 und").assertIsDisplayed()
    }

    @Test
    fun `detalle desde stock pone el stock arriba, tambien en modo oscuro`() {
        val vm = ProductoViewModel(CatalogoFalso(), 3)
        compose.setContent { Tema(oscuro = true) { PantallaProducto(vm, stockPrimero = true, alVolver = {}) } }
        compose.onNodeWithText("Stock por ubicación").assertIsDisplayed()
        compose.onNodeWithText("1,000 und").assertIsDisplayed()
        compose.capturar("11-detalle-stock-oscuro")
    }

    @Test
    fun `la busqueda en modo oscuro se lee bien`() {
        val vm = BuscarViewModel(CatalogoFalso(), ModoBusqueda.PRECIOS, espera = 0)
        compose.setContent { Tema(oscuro = true) { PantallaBuscar(vm, {}, {}) } }
        compose.onNodeWithText("S/ 0.70").assertIsDisplayed()
        compose.capturar("19-buscar-oscuro")
    }

    @Test
    fun `si el producto ya no existe se puede reintentar`() {
        val vm = ProductoViewModel(CatalogoFalso(), 99)
        compose.setContent { Tema(oscuro = false) { PantallaProducto(vm, stockPrimero = false, alVolver = {}) } }
        compose.onNodeWithText("Este producto ya no existe.").assertIsDisplayed()
        compose.onNodeWithText("Reintentar").assertIsDisplayed()
    }
}

private fun androidx.compose.ui.test.SemanticsNodeInteraction.performScrollToNodeOrSelf() = apply {
    runCatching { performScrollTo() }
}

/** Igual que en MainActivity: el tema con el fondo de la app (asi el modo oscuro se ve completo). */
@Composable
private fun Tema(oscuro: Boolean, contenido: @Composable () -> Unit) {
    IveraTema(oscuro = oscuro) { Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { contenido() } }
}
