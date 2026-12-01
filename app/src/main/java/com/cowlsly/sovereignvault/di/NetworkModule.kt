package com.cowlsly.sovereignvault.di

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.cowlsly.sovereignvault.data.remote.{GoogleCloudApi, AwsApi, GitHubApi, CloudflareApi}
import io.insert.koin.core.context.module
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Network dependency injection module.
 * Provides OkHttpClient, Retrofit, and API service interfaces.
 */
val NetworkModule = module {
    // Gson with custom configuration
    single<Gson> {
        GsonBuilder()
            .setLenient()
            .serializeNulls()
            .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            .create()
    }

    // OkHttpClient with logging and timeouts
    single<OkHttpClient> {
        val logging = HttpLoggingInterceptor()
        logging.level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    // Base Retrofit builder
    single<Retrofit.Builder> {
        Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create(get()))
    }

    // Google Cloud API
    single<GoogleCloudApi> {
        get<Retrofit.Builder>()
            .baseUrl("https://cloudresourcemanager.googleapis.com/")
            .client(get<OkHttpClient>())
            .build()
            .create(GoogleCloudApi::class.java)
    }

    // AWS API (using localstack-compatible endpoint for dev)
    single<AwsApi> {
        get<Retrofit.Builder>()
            .baseUrl("https://sts.amazonaws.com/")
            .client(get<OkHttpClient>())
            .build()
            .create(AwsApi::class.java)
    }

    // GitHub API
    single<GitHubApi> {
        get<Retrofit.Builder>()
            .baseUrl("https://api.github.com/")
            .client(get<OkHttpClient>())
            .build()
            .create(GitHubApi::class.java)
    }

    // Cloudflare API
    single<CloudflareApi> {
        get<Retrofit.Builder>()
            .baseUrl("https://api.cloudflare.com/client/v4/")
            .client(get<OkHttpClient>())
            .build()
            .create(CloudflareApi::class.java)
    }
}

// Import BuildConfig
import com.cowlsly.sovereignvault.BuildConfig