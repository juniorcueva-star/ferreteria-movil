package com.ferreteria.movil

import android.app.Application
import com.ferreteria.movil.datos.Preferencias

/** Arranque de la app: aqui se crean una sola vez las piezas compartidas (sin librerias de inyeccion). */
class IveraApp : Application() {
    lateinit var preferencias: Preferencias
        private set

    override fun onCreate() {
        super.onCreate()
        preferencias = Preferencias(this)
    }
}
