package com.ferreteria.movil

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ferreteria.movil.ui.comun.LogoTuerca
import com.ferreteria.movil.ui.servidor.PantallaServidor
import com.ferreteria.movil.ui.tema.IveraTema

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
    const val INICIO = "inicio"
}

@Composable
fun AppIvera() {
    val preferencias = (LocalContext.current.applicationContext as IveraApp).preferencias
    // Cargando = todavia no se leyo; "" = no hay servidor guardado
    val servidor by preferencias.servidor.collectAsState(initial = CARGANDO)
    if (servidor == CARGANDO) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    val navegador = rememberNavController()
    NavHost(navegador, startDestination = if (servidor == null) Rutas.SERVIDOR else Rutas.INICIO) {
        composable(Rutas.SERVIDOR) {
            PantallaServidor(alGuardar = {
                navegador.navigate(Rutas.INICIO) { popUpTo(Rutas.SERVIDOR) { inclusive = true } }
            })
        }
        composable(Rutas.INICIO) {
            PantallaInicioTemporal(servidor.orEmpty(), alCambiarServidor = { navegador.navigate(Rutas.SERVIDOR) })
        }
    }
}

private const val CARGANDO = "\u0000cargando"

/** Temporal (parte 0): la parte 1 la reemplaza por el inicio de sesion. */
@Composable
private fun PantallaInicioTemporal(servidor: String, alCambiarServidor: () -> Unit) {
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LogoTuerca(96.dp)
        Text("Conectado", style = MaterialTheme.typography.headlineMedium)
        Text(servidor, color = MaterialTheme.colorScheme.onSurfaceVariant)
        TextButton(onClick = alCambiarServidor) { Text("Cambiar servidor") }
    }
}
