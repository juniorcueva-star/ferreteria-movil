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

    /** A donde debe estar la app segun lo guardado: sin servidor, a configurarlo; sin sesion, a entrar. */
    fun base(estado: EstadoGuardado): String = when {
        estado.servidor == null -> SERVIDOR
        estado.sesion == null -> LOGIN
        else -> INICIO
    }
}

/** Acciones ya construidas (las demas salen como "Próximamente"). */
private val ACCIONES_LISTAS = emptySet<Accion>()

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
                    alAbrir = { },
                    alCerrarSesion = { alcance.launch { app.conexion.cerrarSesion() } },
                )
            }
        }
    }
}

private fun irA(navegador: NavHostController, ruta: String) {
    if (navegador.currentDestination?.route == ruta) return
    navegador.navigate(ruta) {
        popUpTo(navegador.graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
