package com.chessroyale.api

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * ApiClient — Hilt модуль, предоставляет Retrofit + ChessRoyaleApi как Singleton.
 * BASE_URL должен быть настроен под конкретный деплой FastAPI backend.
 */
@Module
@InstallIn(SingletonComponent::class)
object ApiClient {

    /** Базовый URL FastAPI backend. Изменить под реальный адрес сервера. */
    private const val BASE_URL = "http://10.0.2.2:8000/"   // localhost для эмулятора

    @Provides
    @Singleton
    fun provideAuthTokenStore(): AuthTokenStore = AuthTokenStore()

    @Provides
    @Singleton
    fun provideOkHttpClient(tokenStore: AuthTokenStore): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val authInterceptor = Interceptor { chain ->
            val token = tokenStore.accessToken
            val req = if (token != null) {
                chain.request().newBuilder()
                    .addHeader("Authorization", "Bearer $token")
                    .build()
            } else chain.request()
            chain.proceed(req)
        }
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideChessRoyaleApi(retrofit: Retrofit): ChessRoyaleApi =
        retrofit.create(ChessRoyaleApi::class.java)
}

/** Хранит JWT access token в памяти. Заменить на EncryptedSharedPreferences для production. */
class AuthTokenStore {
    @Volatile var accessToken: String? = null
}
