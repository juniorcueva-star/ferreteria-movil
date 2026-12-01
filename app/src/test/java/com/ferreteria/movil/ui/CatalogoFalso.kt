package com.ferreteria.movil.ui

import com.ferreteria.movil.datos.FuenteCatalogo
import com.ferreteria.movil.datos.Resultado
import com.ferreteria.movil.datos.api.Escala
import com.ferreteria.movil.datos.api.Pagina
import com.ferreteria.movil.datos.api.Presentacion
import com.ferreteria.movil.datos.api.Producto
import com.ferreteria.movil.datos.api.ResumenStock
import com.ferreteria.movil.datos.api.StockUbicacion
import java.time.LocalDate

/** Catalogo de ejemplo para probar y capturar las pantallas sin servidor. */
class CatalogoFalso(private val productos: List<Producto> = EJEMPLO) : FuenteCatalogo {
    val busquedas = mutableListOf<String>()

    override suspend fun buscar(texto: String, pagina: Int, tamano: Int): Resultado<Pagina<Producto>> {
        busquedas += texto
        val hallados = productos.filter { texto.isBlank() || it.nombre.contains(texto.trim(), ignoreCase = true) }
        return Resultado.Ok(Pagina(hallados, 0, tamano, hallados.size.toLong(), 1))
    }

    override suspend fun producto(id: Long) =
        productos.firstOrNull { it.id == id }?.let { Resultado.Ok(it) } ?: Resultado.Error("Este producto ya no existe.", estado = 404)

    override suspend fun porCodigo(codigo: String) =
        productos.firstOrNull { p -> p.presentaciones.any { it.codigoBarras == codigo } }?.let { Resultado.Ok(it) }
            ?: Resultado.Error("No hay ningún producto con el código $codigo.", estado = 404)

    override suspend fun stock(productoIds: List<Long>) = Resultado.Ok(STOCK.filterKeys { it in productoIds })

    companion object {
        private val finOferta = LocalDate.now().plusDays(14).toString()

        val EJEMPLO = listOf(
            Producto(
                1, "PH-38200", "Perno hexagonal 3/8\" x 2\"", "Perno grado 5 con rosca corrida.", "Fasten", "Pernos", "UNIDAD",
                tipo = "Hexagonal", medida = "3/8\" x 2\"", acabado = "Zincado",
                presentaciones = listOf(
                    Presentacion(11, "Unidad", 1.0, 0.80, "7750001000011", principal = true, precioOferta = 0.70, ofertaHasta = finOferta,
                        escalas = listOf(Escala(50.0, 0.68), Escala(100.0, 0.62))),
                    Presentacion(12, "Caja x100", 100.0, 65.0, "7750001000028"),
                ),
            ),
            Producto(2, "TU-38", "Tuerca hexagonal 3/8\"", null, "Fasten", "Tuercas", "UNIDAD", medida = "3/8\"",
                presentaciones = listOf(Presentacion(21, "Unidad", 1.0, 0.25, principal = true))),
            Producto(3, "AR-14", "Arandela plana 1/4\"", null, "Pernos Perú", "Arandelas", "UNIDAD", medida = "1/4\"",
                presentaciones = listOf(Presentacion(31, "Ciento", 100.0, 6.50, principal = true))),
            Producto(4, "AL-16", "Alambre negro N° 16", null, "Aceros Arequipa", "Alambres", "KILO",
                presentaciones = listOf(Presentacion(41, "Kilo", 1.0, 7.90, principal = true))),
        )

        private fun u(id: Long, nombre: String, tipo: String, cant: Double, min: Double) = StockUbicacion(id, nombre, tipo, cant, min, cant < min)

        val STOCK = mapOf(
            1L to ResumenStock(1, listOf(u(1, "ROMEL", "TIENDA", 12.0, 30.0), u(2, "TODOPERNOS", "TIENDA", 85.0, 30.0), u(3, "Almacén Central", "ALMACEN", 1200.0, 200.0)), 1297.0),
            2L to ResumenStock(2, listOf(u(1, "ROMEL", "TIENDA", 300.0, 50.0), u(2, "TODOPERNOS", "TIENDA", 240.0, 50.0), u(3, "Almacén Central", "ALMACEN", 5000.0, 500.0)), 5540.0),
            3L to ResumenStock(3, listOf(u(1, "ROMEL", "TIENDA", 900.0, 100.0), u(2, "TODOPERNOS", "TIENDA", 40.0, 100.0), u(3, "Almacén Central", "ALMACEN", 60.0, 300.0)), 1000.0),
            4L to ResumenStock(4, listOf(u(1, "ROMEL", "TIENDA", 18.5, 10.0), u(3, "Almacén Central", "ALMACEN", 250.0, 50.0)), 268.5),
        )
    }
}
