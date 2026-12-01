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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** PRECIOS: buscar producto (muestra el precio). STOCK: stock por ubicacion (muestra el total y si esta bajo). */
enum class ModoBusqueda(val ruta: String, val titulo: String) {
    PRECIOS("precios", "Buscar producto"),
    STOCK("stock", "Stock por ubicación"),

    /** Para el ajuste de inventario: al tocar un producto se devuelve a la pantalla anterior. */
    ELEGIR("elegir", "Elegir producto");

    companion object {
        fun desde(ruta: String?): ModoBusqueda = entries.firstOrNull { it.ruta == ruta } ?: PRECIOS
    }
}

data class EstadoBusqueda(
    val texto: String = "",
    val productos: List<Producto> = emptyList(),
    val stock: Map<Long, ResumenStock> = emptyMap(),
    val total: Long = 0,
    val pagina: Int = 0,
    val hayMas: Boolean = false,
    val cargando: Boolean = true,
    val cargandoMas: Boolean = false,
    val error: String? = null,
    /** Texto con el que se hizo la ultima busqueda (para el mensaje de "sin resultados"). */
    val buscado: String = "",
)

/**
 * Busca mientras se escribe (espera [espera] ms sin teclear para no llamar en cada letra) y carga la siguiente
 * pagina al llegar al final de la lista.
 */
class BuscarViewModel(
    private val catalogo: FuenteCatalogo,
    val modo: ModoBusqueda,
    private val espera: Long = 350,
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoBusqueda())
    val estado: StateFlow<EstadoBusqueda> = _estado
    private var trabajo: Job? = null

    init {
        buscarAhora()
    }

    fun cambiarTexto(texto: String) {
        _estado.update { it.copy(texto = texto) }
        trabajo?.cancel()
        trabajo = viewModelScope.launch {
            delay(espera)
            cargarPrimera(texto)
        }
    }

    /** Boton de buscar del teclado o "Reintentar": sin esperar. */
    fun buscarAhora() {
        trabajo?.cancel()
        trabajo = viewModelScope.launch { cargarPrimera(_estado.value.texto) }
    }

    fun cargarMas() {
        val actual = _estado.value
        if (!actual.hayMas || actual.cargandoMas || actual.cargando) return
        _estado.update { it.copy(cargandoMas = true) }
        trabajo = viewModelScope.launch {
            when (val r = catalogo.buscar(actual.buscado, actual.pagina + 1)) {
                is Resultado.Error -> _estado.update { it.copy(cargandoMas = false, error = r.mensaje) }
                is Resultado.Ok -> {
                    val pagina = r.valor
                    _estado.update {
                        it.copy(
                            productos = (it.productos + pagina.contenido).distinctBy { p -> p.id },
                            pagina = pagina.pagina,
                            hayMas = pagina.pagina + 1 < pagina.totalPaginas,
                            cargandoMas = false,
                            error = null,
                        )
                    }
                    cargarStock(pagina.contenido)
                }
            }
        }
    }

    private suspend fun cargarPrimera(texto: String) {
        _estado.update { it.copy(cargando = true, error = null) }
        when (val r = catalogo.buscar(texto, 0)) {
            is Resultado.Error -> _estado.update { it.copy(cargando = false, error = r.mensaje, productos = emptyList(), hayMas = false, buscado = texto) }
            is Resultado.Ok -> {
                val pagina = r.valor
                _estado.update {
                    it.copy(
                        productos = pagina.contenido,
                        stock = emptyMap(),
                        total = pagina.totalElementos,
                        pagina = pagina.pagina,
                        hayMas = pagina.pagina + 1 < pagina.totalPaginas,
                        cargando = false,
                        buscado = texto,
                    )
                }
                cargarStock(pagina.contenido)
            }
        }
    }

    /** En modo stock pide el total de cada producto de la pagina. Si falla, la lista se sigue viendo. */
    private suspend fun cargarStock(productos: List<Producto>) {
        if (modo != ModoBusqueda.STOCK) return
        val r = catalogo.stock(productos.map { it.id })
        if (r is Resultado.Ok) _estado.update { it.copy(stock = it.stock + r.valor) }
    }

    companion object {
        fun fabrica(modo: ModoBusqueda) = viewModelFactory {
            initializer { BuscarViewModel((this[APPLICATION_KEY] as IveraApp).catalogo, modo) }
        }
    }
}
