package com.ferreteria.movil.ui.servidor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ferreteria.movil.IveraApp
import com.ferreteria.movil.datos.Preferencias
import com.ferreteria.movil.datos.ProbadorConexion
import com.ferreteria.movil.datos.Resultado
import com.ferreteria.movil.datos.Servidor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoServidor(
    val texto: String = "",
    val probando: Boolean = false,
    val error: String? = null,
    val guardado: Boolean = false,
)

class ServidorViewModel(
    private val preferencias: Preferencias,
    private val probar: suspend (String) -> Resultado<Unit> = ProbadorConexion::probar,
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoServidor())
    val estado: StateFlow<EstadoServidor> = _estado

    init {
        viewModelScope.launch {
            val actual = preferencias.servidor.first()
            if (actual != null) _estado.update { it.copy(texto = actual.removeSuffix("/")) }
        }
    }

    fun cambiarTexto(texto: String) = _estado.update { it.copy(texto = texto, error = null) }

    fun probarYGuardar() {
        val url = Servidor.normalizar(_estado.value.texto)
        if (url == null) {
            _estado.update { it.copy(error = "Escribe la dirección del servidor, por ejemplo 192.168.1.10:8080") }
            return
        }
        _estado.update { it.copy(probando = true, error = null) }
        viewModelScope.launch {
            when (val r = probar(url)) {
                is Resultado.Ok -> {
                    preferencias.guardarServidor(url)
                    _estado.update { it.copy(probando = false, guardado = true, texto = url.removeSuffix("/")) }
                }
                is Resultado.Error -> _estado.update { it.copy(probando = false, error = r.mensaje) }
            }
        }
    }

    companion object {
        val Fabrica = viewModelFactory {
            initializer { ServidorViewModel((this[APPLICATION_KEY] as IveraApp).preferencias) }
        }
    }
}
