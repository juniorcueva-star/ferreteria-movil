package com.ferreteria.movil.datos

import com.ferreteria.movil.datos.api.AjustePeticion
import com.ferreteria.movil.datos.api.ApiFerreteria

/** Tienda o almacen donde se guarda stock. */
data class Ubicacion(val id: Long, val nombre: String, val tipo: String)

/** Lo que necesita la pantalla de ajuste (interfaz para probarla sin red). */
interface FuenteInventario {
    suspend fun ubicaciones(): Resultado<List<Ubicacion>>
    suspend fun registrar(peticion: AjustePeticion): Resultado<Unit>
}

class Inventario(private val api: suspend () -> ApiFerreteria?) : FuenteInventario {

    /** No hay una ruta de ubicaciones para la app: se sacan del resumen de stock (trae todas las tiendas y el almacen). */
    override suspend fun ubicaciones(): Resultado<List<Ubicacion>> {
        val cliente = api() ?: return Resultado.Error(Conexion.SIN_SERVIDOR)
        return when (val r = llamar { cliente.resumenStock(null) }) {
            is Resultado.Error -> r
            is Resultado.Ok -> Resultado.Ok(
                Catalogo.leerResumen(r.valor).flatMap { it.ubicaciones }
                    .distinctBy { it.ubicacionId }
                    .map { Ubicacion(it.ubicacionId, it.ubicacionNombre, it.tipo) }
                    .sortedWith(compareBy({ it.tipo != "TIENDA" }, { it.nombre })),
            )
        }
    }

    override suspend fun registrar(peticion: AjustePeticion): Resultado<Unit> {
        val cliente = api() ?: return Resultado.Error(Conexion.SIN_SERVIDOR)
        return when (val r = llamar { cliente.ajustar(peticion) }) {
            is Resultado.Error -> r
            is Resultado.Ok -> Resultado.Ok(Unit)
        }
    }
}
