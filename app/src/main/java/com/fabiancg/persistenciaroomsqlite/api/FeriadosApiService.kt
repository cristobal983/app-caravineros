package com.fabiancg.persistenciaroomsqlite.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

// Interfaz Retrofit para feriados de Chile
interface FeriadosApiService {

    @GET("PublicHolidays/{anio}/CL")
    suspend fun obtenerFeriados(
        @Path("anio") anio: Int
    ): List<Feriado>
}

// Cliente Retrofit
object RetrofitClient {

    private const val BASE_URL = "https://date.nager.at/api/v3/"

    val feriadosApi: FeriadosApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FeriadosApiService::class.java)
    }
}

