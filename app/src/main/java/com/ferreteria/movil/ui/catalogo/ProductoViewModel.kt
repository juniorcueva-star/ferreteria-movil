package com.ferreteria.movil.ui.catalogo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ferreteria.movil.IveraApp
import com.ferreteria.movil.datos.FuenteCatalogo
import com.ferreteria.movil.datos.Resultado
import com.ferreteria.movil.datos.api.Producto
import com.ferreteria.movil.datos.api.ResumenStock
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class EstadoProducto(
    val cargando: Boolean = true,
    val producto: Producto? = null,
    val error: String? = null,
    val stock: ResumenStock? = null,
    /** Si el stock falla, el producto y sus precios se siguen mostrando con este aviso. */
    val errorStock: String? = null,
)

/** Pide al mismo tiempo el producto y su stock en cada ubicacion. */
class ProductoViewModel(private val catalogo: FuenteCatalogo, private val id: Long) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoProducto())
    val estado: StateFlow<EstadoProducto> = _estado

    init {
        cargar()
    }

    fun cargar() {
        _estado.value = _estado.value.copy(cargando = true, error = null)
        viewModelScope.launch {
            val stock = async { catalogo.stock(listOf(id)) }
            val producto = catalogo.producto(id)
            val rStock = stock.await()
            _estado.value = when (producto) {
                is Resultado.Error -> EstadoProducto(cargando = false, error = producto.mensaje)
                is Resultado.Ok -> EstadoProducto(
                    cargando = false,
                    producto = producto.valor,
                    stock = (rStock as? Resultado.Ok)?.valor?.get(id) ?: if (rStock is Resultado.Ok) ResumenStock(id) else null,
                    errorStock = (rStock as? Resultado.Error)?.let { "No se pudo cargar el stock. ${it.mensaje}" },
                )
            }
        }
    }

    companion object {
        fun fabrica(id: Long) = viewModelFactory {
            initializer { ProductoViewModel((this[APPLICATION_KEY] as IveraApp).catalogo, id) }
        }
    }
}
