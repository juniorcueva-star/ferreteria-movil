package com.ferreteria.movil

import android.app.Application
import com.ferreteria.movil.datos.Catalogo
import com.ferreteria.movil.datos.Conexion
import com.ferreteria.movil.datos.Inventario
import com.ferreteria.movil.datos.Preferencias
import kotlinx.coroutines.MainScope

/** Arranque de la app: aqui se crean una sola vez las piezas compartidas (sin librerias de inyeccion). */
class IveraApp : Application() {
    lateinit var preferencias: Preferencias
        private set
    lateinit var conexion: Conexion
        private set
    lateinit var catalogo: Catalogo
        private set
    lateinit var inventario: Inventario
        private set

    override fun onCreate() {
        super.onCreate()
        preferencias = Preferencias(this)
        conexion = Conexion(preferencias, MainScope())
        catalogo = Catalogo(conexion::api)
        inventario = Inventario(conexion::api)
    }
}
