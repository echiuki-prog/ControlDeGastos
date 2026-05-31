package com.esteban.controldegastos.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

interface ApiService {

    @POST("api/sync")
    suspend fun sincronizar(@Body request: SyncRequest): SyncResponse

    @GET("api/sync/inicial")
    suspend fun syncInicial(): SyncResponse

    @GET("api/usuarios")
    suspend fun getUsuarios(): List<UsuarioDto>

    companion object {
        // Dispositivo físico en WiFi de casa → IP de la notebook (ESTEBAN-CASA)
        // Si la IP cambia, actualizar este valor (ver con: ipconfig en la notebook)
        private const val BASE_URL = "http://192.168.68.107:5000/"

        fun create(): ApiService {
            val client = OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build()
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        }
    }
}
