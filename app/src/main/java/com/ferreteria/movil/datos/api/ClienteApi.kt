package com.ferreteria.movil.datos.api

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

object ClienteApi {

    /** El backend puede agregar campos nuevos: la app ignora los que no conoce en lugar de fallar. */
    val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        coerceInputValues = true
    }

    /**
     * Crea el cliente para un servidor. [token] se consulta en cada peticion: si hay sesion, va en el header
     * Authorization: Bearer, igual que en la web.
     */
    fun crear(urlBase: String, token: () -> String? = { null }): ApiFerreteria {
        val http = OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor { cadena ->
                val actual = token()
                val peticion = cadena.request().newBuilder()
                    .header("Accept", "application/json")
                    .apply { if (!actual.isNullOrBlank()) header("Authorization", "Bearer $actual") }
                    .build()
                cadena.proceed(peticion)
            }
            .build()
        return Retrofit.Builder()
            .baseUrl(urlBase)
            .client(http)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ApiFerreteria::class.java)
    }
}
