package com.ferreteria.movil.ui.escaner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ferreteria.movil.IveraApp
import com.ferreteria.movil.datos.FuenteCatalogo
import com.ferreteria.movil.datos.Resultado
import com.ferreteria.movil.datos.api.Producto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoEscaner(
    val codigoManual: String = "",
    /** Codigo que se esta buscando en el servidor (la camara se pausa mientras tanto). */
    val buscando: String? = null,
    val error: String? = null,
    /** Producto encontrado: la pantalla lo abre y llama a [EscanerViewModel.listo]. */
    val encontrado: Producto? = null,
) {
    /** La camara solo lee cuando no esta buscando, ni mostrando un error, ni abriendo un producto. */
    val leyendo: Boolean get() = buscando == null && error == null && encontrado == null
}

class EscanerViewModel(private val catalogo: FuenteCatalogo) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoEscaner())
    val estado: StateFlow<EstadoEscaner> = _estado

    fun cambiarCodigoManual(texto: String) = _estado.update { it.copy(codigoManual = texto.filter { c -> !c.isWhitespace() }) }

    fun buscarManual() {
        val codigo = _estado.value.codigoManual
        if (codigo.isBlank()) {
            _estado.update { it.copy(error = "Escribe el código de barras.") }
            return
        }
        _estado.update { it.copy(error = null) }
        leer(codigo)
    }

    /** Llega desde la camara (puede llegar varias veces seguidas el mismo codigo: solo se atiende la primera). */
    fun leer(codigo: String) {
        if (_estado.value.buscando != null || _estado.value.encontrado != null) return
        _estado.update { it.copy(buscando = codigo, error = null) }
        viewModelScope.launch {
            when (val r = catalogo.porCodigo(codigo)) {
                is Resultado.Ok -> _estado.update { it.copy(buscando = null, encontrado = r.valor, codigoManual = "") }
                is Resultado.Error -> _estado.update { it.copy(buscando = null, error = r.mensaje) }
            }
        }
    }

    /** "Escanear otra vez": borra el error y vuelve a leer. */
    fun reintentar() = _estado.update { it.copy(error = null) }

    /** La pantalla ya abrio el producto: al volver, la camara sigue leyendo. */
    fun listo() = _estado.update { it.copy(encontrado = null) }

    companion object {
        val Fabrica = viewModelFactory {
            initializer { EscanerViewModel((this[APPLICATION_KEY] as IveraApp).catalogo) }
        }
    }
}
