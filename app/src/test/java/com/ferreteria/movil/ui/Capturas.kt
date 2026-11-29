package com.ferreteria.movil.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.test.ext.junit.rules.ActivityScenarioRule
import java.io.File

typealias ReglaCompose = AndroidComposeTestRule<ActivityScenarioRule<ComponentActivity>, ComponentActivity>

/**
 * Dibuja la pantalla en un Bitmap y, si se pidio con -Pcapturas, la guarda como PNG en docs/capturas.
 * (Se dibuja la vista directamente: captureToImage espera un redibujado que Robolectric no hace.)
 */
fun ReglaCompose.capturar(nombre: String) {
    waitForIdle()
    val vista = activity.window.decorView
    val imagen = Bitmap.createBitmap(vista.width, vista.height, Bitmap.Config.ARGB_8888)
    vista.draw(Canvas(imagen))
    val carpeta = System.getProperty("capturas.dir") ?: return
    File(carpeta).mkdirs()
    File(carpeta, "$nombre.png").outputStream().use { imagen.compress(Bitmap.CompressFormat.PNG, 100, it) }
}
