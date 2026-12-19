package com.storewizard.di

import com.storewizard.BuildConfig
import com.storewizard.sync.VisitApi
import dagger.Module
import dagger.Provides
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
object NetworkModule {
    @Provides @Singleton
    fun client(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder().header("Accept", "application/json").build()
            chain.proceed(request)
        }
        .build()

    @Provides @Singleton
    fun converter(): GsonConverterFactory = GsonConverterFactory.create()

    @Provides @Singleton
    fun retrofit(client: OkHttpClient, converter: GsonConverterFactory): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.VISITS_API_URL.substringBeforeLast('/') + "/")
            .client(client)
            .addConverterFactory(converter)
            .build()

    @Provides @Singleton
    fun service(retrofit: Retrofit): VisitApi = retrofit.create(VisitApi::class.java)
}
