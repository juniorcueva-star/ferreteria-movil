package com.ferreteria.movil.ui

import com.ferreteria.movil.datos.FuenteInventario
import com.ferreteria.movil.datos.Resultado
import com.ferreteria.movil.datos.Ubicacion
import com.ferreteria.movil.datos.api.AjustePeticion

/** Inventario de ejemplo: guarda lo que se registra para revisarlo en la prueba. */
class InventarioFalso(private val respuesta: Resultado<Unit> = Resultado.Ok(Unit)) : FuenteInventario {
    val registrados = mutableListOf<AjustePeticion>()

    override suspend fun ubicaciones(): Resultado<List<Ubicacion>> = Resultado.Ok(
        listOf(Ubicacion(1, "ROMEL", "TIENDA"), Ubicacion(2, "TODOPERNOS", "TIENDA"), Ubicacion(3, "Almacén Central", "ALMACEN")),
    )

    override suspend fun registrar(peticion: AjustePeticion): Resultado<Unit> {
        registrados += peticion
        return respuesta
    }
}
