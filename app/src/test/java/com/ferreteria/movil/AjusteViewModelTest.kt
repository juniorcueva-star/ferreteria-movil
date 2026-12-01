package com.ferreteria.movil

import com.ferreteria.movil.datos.Sesion
import com.ferreteria.movil.datos.api.Usuario
import com.ferreteria.movil.ui.CatalogoFalso
import com.ferreteria.movil.ui.InventarioFalso
import com.ferreteria.movil.ui.ajuste.AjusteViewModel
import com.ferreteria.movil.ui.ajuste.TipoAjuste
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AjusteViewModelTest {
    @Before fun antes() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun despues() = Dispatchers.resetMain()

    private fun sesion(rol: String) = Sesion("t", "2099-01-01T00:00:00Z", Usuario(1, "Ana", "u", rol, 3, "Almacén Central"))

    @Test
    fun `el almacenero ajusta su almacen sin mandar la ubicacion`() {
        val inventario = InventarioFalso()
        val vm = AjusteViewModel(CatalogoFalso(), inventario, sesion("ALMACENERO"))
        vm.elegirTipo(TipoAjuste.ENTRADA)
        vm.agregar(1)
        vm.cambiarPresentacion(0, vm.estado.value.lineas[0].producto.presentaciones[1]) // Caja x100
        vm.cambiarCantidad(0, "2")
        vm.cambiarMotivo("Llegó pedido del proveedor")
        assertEquals(200.0, vm.estado.value.lineas[0].enUnidadBase!!, 0.0)

        vm.pedirConfirmacion()
        assertTrue(vm.estado.value.confirmar)
        vm.registrar()

        val enviado = inventario.registrados.single()
        assertNull(enviado.ubicacionId)
        assertEquals("ENTRADA", enviado.tipo)
        assertEquals(12L, enviado.detalles.single().presentacionId)
        assertEquals(2.0, enviado.detalles.single().cantidad, 0.0)
        assertNotNull(vm.estado.value.hecho)
    }

    @Test
    fun `revisa los datos antes de enviar y el dueño elige la ubicacion`() {
        val inventario = InventarioFalso()
        val vm = AjusteViewModel(CatalogoFalso(), inventario, sesion("ADMIN"))
        vm.pedirConfirmacion()
        assertEquals("Elige si es una entrada o una salida.", vm.estado.value.error)
        vm.elegirTipo(TipoAjuste.SALIDA)
        vm.pedirConfirmacion()
        assertEquals("Elige la tienda o el almacén.", vm.estado.value.error)
        vm.elegirUbicacion(1) // ROMEL: hay 12 pernos
        vm.pedirConfirmacion()
        assertEquals("Agrega al menos un producto.", vm.estado.value.error)
        vm.agregar(1)
        vm.agregar(1)
        assertEquals("Ese producto ya está en la lista. Cambia su cantidad.", vm.estado.value.error)
        vm.cambiarCantidad(0, "1.5")
        vm.pedirConfirmacion()
        assertTrue(vm.estado.value.error!!.contains("debe ser entera"))
        vm.cambiarCantidad(0, "20")
        vm.pedirConfirmacion()
        assertEquals("No hay suficiente Perno hexagonal 3/8\" x 2\" en ROMEL: hay 12 und.", vm.estado.value.error)
        vm.cambiarCantidad(0, "5")
        vm.cambiarMotivo("mal")
        vm.pedirConfirmacion()
        assertTrue(vm.estado.value.error!!.startsWith("Escribe el motivo"))
        vm.cambiarMotivo("Producto dañado por humedad")
        vm.pedirConfirmacion()
        vm.registrar()
        assertEquals(1L, inventario.registrados.single().ubicacionId)
    }
}
