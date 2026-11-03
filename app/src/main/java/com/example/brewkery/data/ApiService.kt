package com.example.brewkery.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

interface BrewkeryApiService {
    @GET("data.json")
    suspend fun getMenu(): MenuResponse

    @GET("api/items/{id}.json")
    suspend fun getItemDetail(@Path("id") id: String): ItemDetailResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://raw.githubusercontent.com/VivekShah138/Brewkery/main/"

    val api: BrewkeryApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BrewkeryApiService::class.java)
    }
}