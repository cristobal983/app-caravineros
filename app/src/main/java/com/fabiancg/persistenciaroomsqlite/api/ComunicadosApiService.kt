package com.fabiancg.persistenciaroomsqlite.api

import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

interface ComunicadosApiService {

    @GET("api/comunicados")
    suspend fun listar(): List<Comunicado>

    @POST("api/comunicados")
    suspend fun crear(@Body comunicado: Comunicado): Comunicado

    @DELETE("api/comunicados/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>

    @POST("api/verificacion/enviar")
    suspend fun enviarCodigoVerificacion(@Body datos: Map<String, String>): Map<String, String>
}

object BackendClient {

    const val DEFAULT_BASE_URL = "https://esfocar-api-cp86.onrender.com/"

    // Render + Neon en plan gratuito pueden demorar al despertar de inactividad
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(90, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(90, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    fun crearServicio(baseUrl: String = DEFAULT_BASE_URL): ComunicadosApiService {
        val urlNormalizada = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        return Retrofit.Builder()
            .baseUrl(urlNormalizada)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ComunicadosApiService::class.java)
    }
}
