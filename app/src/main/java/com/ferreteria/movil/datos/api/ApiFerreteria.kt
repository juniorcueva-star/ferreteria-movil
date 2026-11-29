package com.ferreteria.movil.datos.api

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET

/** Rutas del backend que usa la app. Todas empiezan en /api, igual que en la web. */
interface ApiFerreteria {

    /** Sin token responde 401 con el formato de error de la API: sirve para saber si el servidor es el nuestro. */
    @GET("api/auth/me")
    suspend fun yo(): Response<ResponseBody>
}
