package com.tpmo.releaseradar.core.network.di

import com.tpmo.releaseradar.core.network.BuildConfig
import com.tpmo.releaseradar.core.network.api.GitHubApi
import com.tpmo.releaseradar.core.network.interceptor.AuthTokenProvider
import com.tpmo.releaseradar.core.network.interceptor.ETagInterceptor
import com.tpmo.releaseradar.core.network.interceptor.ETagStore
import com.tpmo.releaseradar.core.network.interceptor.GitHubHeadersInterceptor
import com.tpmo.releaseradar.core.network.interceptor.GuestAuthTokenProvider
import com.tpmo.releaseradar.core.network.interceptor.InMemoryETagStore
import com.tpmo.releaseradar.core.network.interceptor.RateLimitInterceptor
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkBindingsModule {
    @Binds
    @Singleton
    abstract fun bindETagStore(impl: InMemoryETagStore): ETagStore

    @Binds
    @Singleton
    abstract fun bindAuthTokenProvider(impl: GuestAuthTokenProvider): AuthTokenProvider
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val GITHUB_BASE_URL = "https://api.github.com/"

    @Provides
    @Singleton
    fun provideJson(): Json =
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        headersInterceptor: GitHubHeadersInterceptor,
        etagInterceptor: ETagInterceptor,
        rateLimitInterceptor: RateLimitInterceptor,
    ): OkHttpClient {
        val loggingInterceptor =
            HttpLoggingInterceptor().apply {
                level =
                    if (BuildConfig.DEBUG) {
                        HttpLoggingInterceptor.Level.BASIC
                    } else {
                        HttpLoggingInterceptor.Level.NONE
                    }
            }

        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(headersInterceptor)
            .addInterceptor(etagInterceptor)
            .addInterceptor(rateLimitInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        json: Json,
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl(GITHUB_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    fun provideGitHubApi(retrofit: Retrofit): GitHubApi = retrofit.create(GitHubApi::class.java)
}
