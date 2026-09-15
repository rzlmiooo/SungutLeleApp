package com.example.sungutlele.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    /**
     * Base URL for the FastAPI backend.
     *
     * - Android Emulator: "http://10.0.2.2:8000/api/v1/"
     * - Physical device on same Wi-Fi: use your computer's local IP,
     *   e.g. "http://192.168.1.100:8000/api/v1/"
     *
     * To find your computer's IP: run `ipconfig` (Windows) or `ifconfig` (Mac/Linux).
     */
    private const val BASE_URL = "http://192.168.2.102:8000/api/v1/"

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
