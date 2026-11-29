package com.ferreteria.movil.ui.servidor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ferreteria.movil.ui.comun.AvisoError
import com.ferreteria.movil.ui.comun.BotonPrincipal
import com.ferreteria.movil.ui.comun.LogoTuerca

/** Primera pantalla: a que servidor se conecta la app (la laptop de la tienda o la nube). */
@Composable
fun PantallaServidor(alGuardar: () -> Unit, vm: ServidorViewModel = viewModel(factory = ServidorViewModel.Fabrica)) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    LaunchedEffect(estado.guardado) { if (estado.guardado) alGuardar() }

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        LogoTuerca()
        Text("Conectar con el servidor", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Escribe la dirección de la laptop donde corre el sistema. El celular y la laptop deben estar en la misma red Wi-Fi.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = estado.texto,
            onValueChange = vm::cambiarTexto,
            label = { Text("Dirección del servidor") },
            placeholder = { Text("192.168.1.10:8080") },
            leadingIcon = { Icon(Icons.Outlined.Dns, contentDescription = null) },
            singleLine = true,
            isError = estado.error != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = { vm.probarYGuardar() }),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("campo-servidor"),
        )
        estado.error?.let { AvisoError(it) }
        BotonPrincipal("Probar y guardar", vm::probarYGuardar, cargando = estado.probando)
        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("¿Cómo sé la dirección?", fontWeight = FontWeight.Bold)
                Text(
                    "En la laptop abre la terminal y escribe ipconfig. Busca \"Dirección IPv4\" (por ejemplo 192.168.1.10) y agrega :8080.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
