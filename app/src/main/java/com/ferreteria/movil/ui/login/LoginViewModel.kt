package com.ferreteria.movil.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ferreteria.movil.IveraApp
import com.ferreteria.movil.datos.Resultado
import com.ferreteria.movil.datos.Sesion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoLogin(
    val usuario: String = "",
    val clave: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
)

/** La navegacion reacciona sola cuando se guarda la sesion: este ViewModel solo pide el ingreso. */
class LoginViewModel(private val ingresar: suspend (String, String) -> Resultado<Sesion>) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoLogin())
    val estado: StateFlow<EstadoLogin> = _estado

    fun cambiarUsuario(texto: String) = _estado.update { it.copy(usuario = texto, error = null) }
    fun cambiarClave(texto: String) = _estado.update { it.copy(clave = texto, error = null) }

    fun entrar() {
        val actual = _estado.value
        if (actual.cargando) return
        if (actual.usuario.isBlank() || actual.clave.isEmpty()) {
            _estado.update { it.copy(error = "Escribe tu usuario y tu contraseña.") }
            return
        }
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val r = ingresar(actual.usuario, actual.clave)) {
                is Resultado.Ok -> _estado.update { it.copy(cargando = false, clave = "") }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, error = r.mensaje) }
            }
        }
    }

    companion object {
        val Fabrica = viewModelFactory {
            initializer {
                val conexion = (this[APPLICATION_KEY] as IveraApp).conexion
                LoginViewModel(conexion::iniciarSesion)
            }
        }
    }
}
