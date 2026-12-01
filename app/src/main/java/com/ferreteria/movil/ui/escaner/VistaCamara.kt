package com.ferreteria.movil.ui.escaner

import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

/**
 * Vista previa de la camara trasera que lee codigos de barras con ML Kit (sin internet: el modelo va dentro de la app).
 * Llama a [alLeer] solo mientras [activo] sea true. [linterna] prende el flash para lugares oscuros.
 */
@Composable
fun VistaCamara(activo: Boolean, linterna: Boolean, alLeer: (String) -> Unit, modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    val ciclo = LocalLifecycleOwner.current
    val activoActual by rememberUpdatedState(activo)
    val alLeerActual by rememberUpdatedState(alLeer)
    val vista = remember { PreviewView(contexto).apply { scaleType = PreviewView.ScaleType.FILL_CENTER } }
    val lector = remember { crearLector() }
    val hilo = remember { Executors.newSingleThreadExecutor() }
    var camara by remember { mutableStateOf<Camera?>(null) }

    LaunchedEffect(ciclo) {
        val proveedor = ProcessCameraProvider.awaitInstance(contexto)
        val previa = Preview.Builder().build().also { it.surfaceProvider = vista.surfaceProvider }
        val analisis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .also { it.setAnalyzer(hilo) { imagen -> analizar(imagen, lector) { codigo -> if (activoActual) alLeerActual(codigo) } } }
        proveedor.unbindAll()
        camara = proveedor.bindToLifecycle(ciclo, CameraSelector.DEFAULT_BACK_CAMERA, previa, analisis)
    }
    LaunchedEffect(camara, linterna) {
        camara?.takeIf { it.cameraInfo.hasFlashUnit() }?.cameraControl?.enableTorch(linterna)
    }
    DisposableEffect(Unit) {
        onDispose {
            runCatching { ProcessCameraProvider.getInstance(contexto).get().unbindAll() }
            lector.close()
            hilo.shutdown()
        }
    }
    AndroidView({ vista }, modifier)
}

/** Formatos que se usan en ferreteria: EAN/UPC de los productos y Code 128/39 o QR de etiquetas propias. */
private fun crearLector(): BarcodeScanner = BarcodeScanning.getClient(
    BarcodeScannerOptions.Builder()
        .setBarcodeFormats(
            Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8, Barcode.FORMAT_UPC_A, Barcode.FORMAT_UPC_E,
            Barcode.FORMAT_CODE_128, Barcode.FORMAT_CODE_39, Barcode.FORMAT_QR_CODE,
        )
        .build(),
)

@OptIn(ExperimentalGetImage::class)
private fun analizar(imagen: androidx.camera.core.ImageProxy, lector: BarcodeScanner, alLeer: (String) -> Unit) {
    val media = imagen.image ?: return imagen.close()
    lector.process(InputImage.fromMediaImage(media, imagen.imageInfo.rotationDegrees))
        .addOnSuccessListener { codigos -> codigos.firstNotNullOfOrNull { it.rawValue?.trim()?.takeIf(String::isNotEmpty) }?.let(alLeer) }
        .addOnCompleteListener { imagen.close() }
}
