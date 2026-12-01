package com.ferreteria.movil.datos.api

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import kotlinx.serialization.json.JsonElement

/** Rutas del backend que usa la app. Todas empiezan en /api, igual que en la web. */
interface ApiFerreteria {

    /** Sin token responde 401 con el formato de error de la API: sirve para saber si el servidor es el nuestro. */
    @GET("api/auth/me")
    suspend fun yo(): Response<ResponseBody>

    @POST("api/auth/login")
    suspend fun login(@Body peticion: LoginPeticion): LoginRespuesta

    @GET("api/auth/me")
    suspend fun usuarioActual(): Usuario

    /** Busca por nombre, codigo o medida. Sin texto lista todos. */
    @GET("api/productos")
    suspend fun productos(@Query("texto") texto: String?, @Query("page") pagina: Int, @Query("size") tamano: Int): Pagina<Producto>

    @GET("api/productos/{id}")
    suspend fun producto(@Path("id") id: Long): Producto

    @GET("api/productos/codigo-barras/{codigo}")
    suspend fun productoPorCodigo(@Path("codigo") codigo: String): Producto

    /** Stock de varios productos en cada ubicacion. Se lee como JSON libre para aceptar lista o pagina. */
    @GET("api/inventario/resumen")
    suspend fun resumenStock(@Query("productoIds") productoIds: String?): JsonElement

    /** Solo ADMIN y ALMACENERO. Responde 201 con los movimientos de kardex creados. */
    @POST("api/inventario/ajustes")
    suspend fun ajustar(@Body peticion: AjustePeticion): JsonElement
}
