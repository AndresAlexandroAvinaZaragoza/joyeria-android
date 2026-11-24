package com.andres.joyeria.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    //private const val BASE_URL = "http://192.168.1.53:8000/"
    private const val BASE_URL = "http://127.0.0.1:8000/"
    //para compartir datos: private const val BASE_URL = "http://10.42.0.1:8000/"
    //private const val BASE_URL = "http://127.0.0.1:8000/api/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}