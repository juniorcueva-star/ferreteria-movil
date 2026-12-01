package com.ferreteria.movil.datos

import com.ferreteria.movil.datos.api.ApiFerreteria
import com.ferreteria.movil.datos.api.ClienteApi
import com.ferreteria.movil.datos.api.Pagina
import com.ferreteria.movil.datos.api.Producto
import com.ferreteria.movil.datos.api.ResumenStock
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

/** Lo que las pantallas del catalogo necesitan del servidor (interfaz para poder probarlas sin red). */
interface FuenteCatalogo {
    suspend fun buscar(texto: String, pagina: Int, tamano: Int = TAMANO_PAGINA): Resultado<Pagina<Producto>>
    suspend fun producto(id: Long): Resultado<Producto>
    suspend fun porCodigo(codigo: String): Resultado<Producto>
    suspend fun stock(productoIds: List<Long>): Resultado<Map<Long, ResumenStock>>

    companion object {
        const val TAMANO_PAGINA = 20
    }
}

class Catalogo(private val api: suspend () -> ApiFerreteria?) : FuenteCatalogo {

    override suspend fun buscar(texto: String, pagina: Int, tamano: Int): Resultado<Pagina<Producto>> {
        val cliente = api() ?: return Resultado.Error(Conexion.SIN_SERVIDOR)
        return llamar { cliente.productos(texto.trim().ifBlank { null }, pagina, tamano) }
    }

    override suspend fun producto(id: Long): Resultado<Producto> {
        val cliente = api() ?: return Resultado.Error(Conexion.SIN_SERVIDOR)
        return llamar { cliente.producto(id) }.conMensaje404(NO_EXISTE)
    }

    override suspend fun porCodigo(codigo: String): Resultado<Producto> {
        val cliente = api() ?: return Resultado.Error(Conexion.SIN_SERVIDOR)
        return llamar { cliente.productoPorCodigo(codigo.trim()) }.conMensaje404("No hay ningún producto con el código $codigo.")
    }

    override suspend fun stock(productoIds: List<Long>): Resultado<Map<Long, ResumenStock>> {
        if (productoIds.isEmpty()) return Resultado.Ok(emptyMap())
        val cliente = api() ?: return Resultado.Error(Conexion.SIN_SERVIDOR)
        return when (val r = llamar { cliente.resumenStock(productoIds.distinct().joinToString(",")) }) {
            is Resultado.Error -> r
            is Resultado.Ok -> Resultado.Ok(leerResumen(r.valor).associateBy { it.productoId })
        }
    }

    companion object {
        const val NO_EXISTE = "Este producto ya no existe."

        /** Acepta una lista o una pagina ({contenido: [...]}). El id del producto puede venir como productoId o id. */
        fun leerResumen(json: JsonElement): List<ResumenStock> {
            val lista = when (json) {
                is JsonArray -> json
                is JsonObject -> json["contenido"] as? JsonArray ?: JsonArray(listOf(json))
                else -> JsonArray(emptyList())
            }
            return lista.filterIsInstance<JsonObject>().mapNotNull { obj ->
                val resumen = runCatching { ClienteApi.json.decodeFromJsonElement(ResumenStock.serializer(), obj) }.getOrNull()
                    ?: return@mapNotNull null
                val id = resumen.productoId.takeIf { it != 0L } ?: obj["id"]?.jsonPrimitive?.longOrNull ?: 0L
                resumen.copy(productoId = id)
            }
        }
    }
}

private fun <T> Resultado<T>.conMensaje404(mensaje: String): Resultado<T> =
    if (this is Resultado.Error && estado == 404) copy(mensaje = mensaje) else this
