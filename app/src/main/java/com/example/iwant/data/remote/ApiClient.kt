package com.example.iwant.data.remote

import android.content.Context
import com.example.iwant.data.local.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    private const val BASE_URL = "http://10.0.2.2:3000/"

    private var apiServiceInstance: IWantApiService? = null

    fun getApiService(context: Context): IWantApiService {
        return apiServiceInstance ?: synchronized(this) {
            val tokenManager = TokenManager(context.applicationContext)
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            val authInterceptor = AuthInterceptor(tokenManager)

            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .addInterceptor(authInterceptor)
                .build()

            val instance = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(IWantApiService::class.java)

            apiServiceInstance = instance
            instance
        }
    }
}
