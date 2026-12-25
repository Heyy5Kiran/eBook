package com.example.data.remote

import com.example.data.local.SecureTokenStore
import com.squareup.moshi.Moshi
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object ApiClientFactory {

    private val moshi: Moshi = Moshi.Builder().build()

    fun isValidApiBaseUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return false
        val normalized = if (trimmed.endsWith("/")) trimmed else "$trimmed/"
        val parsed = normalized.toHttpUrlOrNull() ?: return false
        val isLocalDebugHost = parsed.host == "10.0.2.2" || parsed.host == "localhost" || parsed.host == "127.0.0.1"
        return parsed.scheme == "https" || (parsed.scheme == "http" && isLocalDebugHost)
    }

    fun create(baseUrl: String, tokenStore: SecureTokenStore): ChakrirBazarApi? {
        if (!isValidApiBaseUrl(baseUrl)) return null
        val normalized = if (baseUrl.trim().endsWith("/")) baseUrl.trim() else "${baseUrl.trim()}/"

        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val token = tokenStore.getAccessToken()
                val req = if (!token.isNullOrBlank()) {
                    chain.request().newBuilder()
                        .header("Authorization", "Bearer $token")
                        .header("Accept", "application/json")
                        .build()
                } else {
                    chain.request().newBuilder()
                        .header("Accept", "application/json")
                        .build()
                }
                chain.proceed(req)
            }
            .build()

        return Retrofit.Builder()
            .baseUrl(normalized)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(ChakrirBazarApi::class.java)
    }
}
