package com.ferreteria.movil

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.ferreteria.movil.ui.catalogo.BuscarViewModel
import com.ferreteria.movil.ui.catalogo.ModoBusqueda
import com.ferreteria.movil.ui.catalogo.PantallaBuscar
import com.ferreteria.movil.ui.catalogo.PantallaProducto
import com.ferreteria.movil.ui.catalogo.ProductoViewModel
import com.ferreteria.movil.ui.escaner.EscanerViewModel
import com.ferreteria.movil.ui.escaner.PantallaEscaner
import com.ferreteria.movil.ui.ajuste.AjusteViewModel
import com.ferreteria.movil.ui.ajuste.PantallaAjuste
import com.ferreteria.movil.datos.EstadoGuardado
import com.ferreteria.movil.ui.inicio.Accion
import com.ferreteria.movil.ui.inicio.PantallaInicio
import com.ferreteria.movil.ui.login.PantallaLogin
import com.ferreteria.movil.ui.servidor.PantallaServidor
import com.ferreteria.movil.ui.tema.IveraTema
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IveraTema {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { AppIvera() }
            }
        }
    }
}

object Rutas {
    const val SERVIDOR = "servidor"
    const val LOGIN = "login"
    const val INICIO = "inicio"
    const val BUSCAR = "buscar/{modo}"
    const val ESCANEAR = "escanear?elegir={elegir}"
    const val AJUSTE = "ajuste"

    /** Llave con la que la busqueda o el escaner devuelven el producto elegido al ajuste. */
    const val PRODUCTO_ELEGIDO = "productoElegido"

    fun escanear(elegir: Boolean = false) = "escanear?elegir=$elegir"
    const val PRODUCTO = "producto/{id}?stock={stock}"

    fun buscar(modo: ModoBusqueda) = "buscar/${modo.ruta}"
    fun producto(id: Long, stockPrimero: Boolean = false) = "producto/$id?stock=$stockPrimero"

    /** A donde debe estar la app segun lo guardado: sin servidor, a configurarlo; sin sesion, a entrar. */
    fun base(estado: EstadoGuardado): String = when {
        estado.servidor == null -> SERVIDOR
        estado.sesion == null -> LOGIN
        else -> INICIO
    }
}

/** Acciones ya construidas (las demas salen como "Próximamente"). */
private val ACCIONES_LISTAS = Accion.entries.toSet()

@Composable
fun AppIvera() {
    val app = LocalContext.current.applicationContext as IveraApp
    val estado by app.preferencias.estado.collectAsState(initial = null)
    val guardado = estado
    if (guardado == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    val navegador = rememberNavController()
    val alcance = rememberCoroutineScope()
    val base = Rutas.base(guardado)

    // Al iniciar o cerrar sesion (o si vence), la app cambia sola de pantalla y limpia el historial
    LaunchedEffect(base) { irA(navegador, base) }

    NavHost(navegador, startDestination = base) {
        composable(Rutas.SERVIDOR) {
            PantallaServidor(alGuardar = {
                // Si se abrio desde el login, vuelve; si era la primera vez, la navegacion avanza sola
                if (navegador.previousBackStackEntry != null) navegador.popBackStack()
            })
        }
        composable(Rutas.LOGIN) {
            PantallaLogin(servidor = guardado.servidor.orEmpty(), alCambiarServidor = { navegador.navigate(Rutas.SERVIDOR) })
        }
        composable(Rutas.INICIO) {
            guardado.sesion?.let { sesion ->
                PantallaInicio(
                    sesion = sesion,
                    disponibles = ACCIONES_LISTAS,
                    alAbrir = { accion ->
                        when (accion) {
                            Accion.BUSCAR -> navegador.navigate(Rutas.buscar(ModoBusqueda.PRECIOS))
                            Accion.DISPONIBILIDAD -> navegador.navigate(Rutas.buscar(ModoBusqueda.STOCK))
                            Accion.ESCANEAR -> navegador.navigate(Rutas.escanear())
                            Accion.AJUSTAR -> navegador.navigate(Rutas.AJUSTE)
                        }
                    },
                    alCerrarSesion = { alcance.launch { app.conexion.cerrarSesion() } },
                )
            }
        }
        composable(Rutas.BUSCAR, arguments = listOf(navArgument("modo") { type = NavType.StringType })) { entrada ->
            val modo = ModoBusqueda.desde(entrada.arguments?.getString("modo"))
            PantallaBuscar(
                vm = viewModel(factory = BuscarViewModel.fabrica(modo)),
                alVolver = { navegador.popBackStack() },
                alAbrirProducto = { id ->
                    if (modo == ModoBusqueda.ELEGIR) devolverProducto(navegador, id)
                    else navegador.navigate(Rutas.producto(id, modo == ModoBusqueda.STOCK))
                },
            )
        }
        composable(Rutas.ESCANEAR, arguments = listOf(navArgument("elegir") { type = NavType.BoolType; defaultValue = false })) { entrada ->
            val elegir = entrada.arguments?.getBoolean("elegir") ?: false
            // Normal: abre el detalle y con "volver" se escanea otro. Desde el ajuste: devuelve el producto.
            PantallaEscaner(
                vm = viewModel(factory = EscanerViewModel.Fabrica),
                alVolver = { navegador.popBackStack() },
                alEncontrar = { producto ->
                    if (elegir) devolverProducto(navegador, producto.id) else navegador.navigate(Rutas.producto(producto.id))
                },
                titulo = if (elegir) "Escanear producto" else "Escanear código",
            )
        }
        composable(Rutas.AJUSTE) { entrada ->
            val sesion = guardado.sesion ?: return@composable
            val vm: AjusteViewModel = viewModel(factory = AjusteViewModel.fabrica(sesion))
            val elegido by entrada.savedStateHandle.getStateFlow(Rutas.PRODUCTO_ELEGIDO, 0L).collectAsState()
            LaunchedEffect(elegido) {
                if (elegido != 0L) {
                    vm.agregar(elegido)
                    entrada.savedStateHandle[Rutas.PRODUCTO_ELEGIDO] = 0L
                }
            }
            PantallaAjuste(
                vm = vm,
                alVolver = { navegador.popBackStack() },
                alBuscarProducto = { navegador.navigate(Rutas.buscar(ModoBusqueda.ELEGIR)) },
                alEscanearProducto = { navegador.navigate(Rutas.escanear(elegir = true)) },
            )
        }
        composable(
            Rutas.PRODUCTO,
            arguments = listOf(
                navArgument("id") { type = NavType.LongType },
                navArgument("stock") { type = NavType.BoolType; defaultValue = false },
            ),
        ) { entrada ->
            val id = entrada.arguments?.getLong("id") ?: 0L
            PantallaProducto(
                vm = viewModel(factory = ProductoViewModel.fabrica(id)),
                stockPrimero = entrada.arguments?.getBoolean("stock") ?: false,
                alVolver = { navegador.popBackStack() },
            )
        }
    }
}

/** Deja el producto en la pantalla anterior (el ajuste) y vuelve a ella. */
private fun devolverProducto(navegador: NavHostController, id: Long) {
    navegador.previousBackStackEntry?.savedStateHandle?.set(Rutas.PRODUCTO_ELEGIDO, id)
    navegador.popBackStack()
}

private fun irA(navegador: NavHostController, ruta: String) {
    if (navegador.currentDestination?.route == ruta) return
    navegador.navigate(ruta) {
        popUpTo(navegador.graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
