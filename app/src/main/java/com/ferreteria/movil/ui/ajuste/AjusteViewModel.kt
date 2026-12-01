package com.ferreteria.movil.ui.ajuste

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ferreteria.movil.IveraApp
import com.ferreteria.movil.datos.FuenteCatalogo
import com.ferreteria.movil.datos.FuenteInventario
import com.ferreteria.movil.datos.Formato
import com.ferreteria.movil.datos.Resultado
import com.ferreteria.movil.datos.Rol
import com.ferreteria.movil.datos.Sesion
import com.ferreteria.movil.datos.Ubicacion
import com.ferreteria.movil.datos.api.AjustePeticion
import com.ferreteria.movil.datos.api.DetalleAjuste
import com.ferreteria.movil.datos.api.Presentacion
import com.ferreteria.movil.datos.api.Producto
import com.ferreteria.movil.datos.api.ResumenStock
import com.ferreteria.movil.datos.presentacionPrincipal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class TipoAjuste(val titulo: String, val detalle: String) {
    ENTRADA("Entrada", "Suma al stock"),
    SALIDA("Salida", "Resta del stock"),
}

data class LineaAjuste(
    val producto: Producto,
    val presentacion: Presentacion?,
    val cantidad: String = "",
    val stock: ResumenStock? = null,
) {
    /** Cantidad escrita (acepta coma o punto) o null si no es un numero. */
    val numero: Double? get() = cantidad.replace(',', '.').toDoubleOrNull()

    /** La cantidad pasada a unidad base (Ej: 2 cajas x100 = 200 und). */
    val enUnidadBase: Double? get() = numero?.let { it * (presentacion?.factor ?: 1.0) }

    fun stockEn(ubicacionId: Long?): Double? = stock?.ubicaciones?.firstOrNull { it.ubicacionId == ubicacionId }?.cantidad
        ?: if (stock != null) 0.0 else null
}

data class AjusteHecho(val tipo: TipoAjuste, val ubicacion: String, val lineas: List<String>)

data class EstadoAjuste(
    val tipo: TipoAjuste? = null,
    /** El almacenero tiene su almacen fijo; el dueño elige. */
    val ubicacionFija: Ubicacion? = null,
    val ubicaciones: List<Ubicacion> = emptyList(),
    val ubicacionId: Long? = null,
    val cargandoUbicaciones: Boolean = false,
    val lineas: List<LineaAjuste> = emptyList(),
    val motivo: String = "",
    val agregando: Boolean = false,
    val enviando: Boolean = false,
    val error: String? = null,
    val confirmar: Boolean = false,
    val hecho: AjusteHecho? = null,
) {
    val ubicacionElegida: Ubicacion? get() = ubicacionFija ?: ubicaciones.firstOrNull { it.id == ubicacionId }
}

class AjusteViewModel(
    private val catalogo: FuenteCatalogo,
    private val inventario: FuenteInventario,
    sesion: Sesion,
) : ViewModel() {

    private val esDueno = sesion.rol == Rol.ADMIN
    private val inicial = EstadoAjuste(
        ubicacionFija = if (esDueno) null else Ubicacion(sesion.usuario.ubicacionId ?: 0, sesion.usuario.ubicacionNombre ?: "Tu almacén", "ALMACEN"),
    )
    private val _estado = MutableStateFlow(inicial)
    val estado: StateFlow<EstadoAjuste> = _estado

    init {
        if (esDueno) cargarUbicaciones()
    }

    fun cargarUbicaciones() {
        _estado.update { it.copy(cargandoUbicaciones = true, error = null) }
        viewModelScope.launch {
            when (val r = inventario.ubicaciones()) {
                is Resultado.Ok -> _estado.update { it.copy(cargandoUbicaciones = false, ubicaciones = r.valor) }
                is Resultado.Error -> _estado.update { it.copy(cargandoUbicaciones = false, error = "No se pudieron cargar las ubicaciones. ${r.mensaje}") }
            }
        }
    }

    fun elegirTipo(tipo: TipoAjuste) = _estado.update { it.copy(tipo = tipo, error = null) }
    fun elegirUbicacion(id: Long) = _estado.update { it.copy(ubicacionId = id, error = null) }
    fun cambiarMotivo(texto: String) = _estado.update { it.copy(motivo = texto.take(MOTIVO_MAX), error = null) }

    fun cambiarCantidad(indice: Int, texto: String) = cambiarLinea(indice) { it.copy(cantidad = texto.filter { c -> c.isDigit() || c == '.' || c == ',' }) }
    fun cambiarPresentacion(indice: Int, presentacion: Presentacion?) = cambiarLinea(indice) { it.copy(presentacion = presentacion) }
    fun quitar(indice: Int) = _estado.update { it.copy(lineas = it.lineas.filterIndexed { i, _ -> i != indice }, error = null) }

    private fun cambiarLinea(indice: Int, cambio: (LineaAjuste) -> LineaAjuste) =
        _estado.update { e -> e.copy(lineas = e.lineas.mapIndexed { i, l -> if (i == indice) cambio(l) else l }, error = null) }

    /** Llega desde la busqueda o el escaner. Trae el producto y su stock en cada ubicacion. */
    fun agregar(productoId: Long) {
        if (_estado.value.lineas.any { it.producto.id == productoId }) {
            _estado.update { it.copy(error = "Ese producto ya está en la lista. Cambia su cantidad.") }
            return
        }
        _estado.update { it.copy(agregando = true, error = null) }
        viewModelScope.launch {
            when (val r = catalogo.producto(productoId)) {
                is Resultado.Error -> _estado.update { it.copy(agregando = false, error = r.mensaje) }
                is Resultado.Ok -> {
                    val stock = (catalogo.stock(listOf(productoId)) as? Resultado.Ok)?.valor?.get(productoId)
                    val linea = LineaAjuste(r.valor, r.valor.presentacionPrincipal(), stock = stock)
                    _estado.update { it.copy(agregando = false, lineas = it.lineas + linea) }
                }
            }
        }
    }

    /** Revisa todo antes de preguntar "¿Registrar?". Devuelve el primer problema en palabras simples. */
    fun validar(e: EstadoAjuste = _estado.value): String? {
        if (e.tipo == null) return "Elige si es una entrada o una salida."
        val ubicacion = e.ubicacionElegida ?: return "Elige la tienda o el almacén."
        if (e.lineas.isEmpty()) return "Agrega al menos un producto."
        for (l in e.lineas) {
            val n = l.numero
            if (n == null || n <= 0.0) return "Escribe una cantidad mayor que cero para ${l.producto.nombre}."
            if (l.producto.unidadBase.uppercase() == "UNIDAD" && n % 1.0 != 0.0) return "${l.producto.nombre} se cuenta por unidades: la cantidad debe ser entera."
            val hay = l.stockEn(ubicacion.id)
            if (e.tipo == TipoAjuste.SALIDA && hay != null && (l.enUnidadBase ?: 0.0) > hay) {
                return "No hay suficiente ${l.producto.nombre} en ${ubicacion.nombre}: hay ${Formato.cantidad(hay, l.producto.unidadBase)}."
            }
        }
        val motivo = e.motivo.trim()
        if (motivo.length < MOTIVO_MIN) return "Escribe el motivo (mínimo $MOTIVO_MIN letras). Ej: Conteo físico, mercadería dañada."
        return null
    }

    fun pedirConfirmacion() {
        val problema = validar()
        _estado.update { if (problema != null) it.copy(error = problema) else it.copy(confirmar = true, error = null) }
    }

    fun cancelarConfirmacion() = _estado.update { it.copy(confirmar = false) }

    fun registrar() {
        val e = _estado.value
        if (e.enviando || validar(e) != null) return
        val tipo = e.tipo!!
        val ubicacion = e.ubicacionElegida!!
        val peticion = AjustePeticion(
            ubicacionId = if (esDueno) ubicacion.id else null,
            tipo = tipo.name,
            motivo = e.motivo.trim(),
            detalles = e.lineas.map { DetalleAjuste(it.producto.id, it.presentacion?.id, it.numero!!) },
        )
        _estado.update { it.copy(confirmar = false, enviando = true, error = null) }
        viewModelScope.launch {
            when (val r = inventario.registrar(peticion)) {
                is Resultado.Error -> _estado.update { it.copy(enviando = false, error = r.mensaje) }
                is Resultado.Ok -> {
                    // Stock nuevo para mostrarlo en el resumen (si no carga, se muestra solo la cantidad)
                    val nuevo = (catalogo.stock(e.lineas.map { it.producto.id }) as? Resultado.Ok)?.valor.orEmpty()
                    val signo = if (tipo == TipoAjuste.ENTRADA) "+" else "−"
                    val lineas = e.lineas.map { l ->
                        val unidad = l.producto.unidadBase
                        val ahora = nuevo[l.producto.id]?.ubicaciones?.firstOrNull { it.ubicacionId == ubicacion.id }?.cantidad
                        "${l.producto.nombre}: $signo${Formato.cantidad(l.enUnidadBase!!, unidad)}" +
                            (ahora?.let { " · ahora hay ${Formato.cantidad(it, unidad)}" } ?: "")
                    }
                    _estado.update { it.copy(enviando = false, hecho = AjusteHecho(tipo, ubicacion.nombre, lineas)) }
                }
            }
        }
    }

    /** "Hacer otro ajuste": limpia todo menos la ubicacion y las ubicaciones cargadas. */
    fun nuevo() = _estado.update { EstadoAjuste(ubicacionFija = it.ubicacionFija, ubicaciones = it.ubicaciones, ubicacionId = it.ubicacionId) }

    companion object {
        const val MOTIVO_MIN = 5
        const val MOTIVO_MAX = 300

        fun fabrica(sesion: Sesion) = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as IveraApp
                AjusteViewModel(app.catalogo, app.inventario, sesion)
            }
        }
    }
}
