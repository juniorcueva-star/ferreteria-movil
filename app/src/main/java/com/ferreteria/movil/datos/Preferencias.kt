package com.ferreteria.movil.datos

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.almacen: DataStore<Preferences> by preferencesDataStore(name = "ivera")

/** Lo que la app recuerda en el celular: la direccion del servidor (y, desde la parte 1, la sesion). */
class Preferencias(private val context: Context) {

    private object Claves {
        val SERVIDOR = stringPreferencesKey("servidor")
    }

    val servidor: Flow<String?> = context.almacen.data.map { it[Claves.SERVIDOR] }

    suspend fun guardarServidor(url: String) {
        context.almacen.edit { it[Claves.SERVIDOR] = url }
    }
}
