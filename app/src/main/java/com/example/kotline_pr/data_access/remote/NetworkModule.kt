package com.example.kotline_pr.data_access.remote

import com.example.kotline_pr.data_access.local.TokenManager
import com.example.kotline_pr.data_access.remote.api.AuthApi
import com.example.kotline_pr.data_access.remote.api.SurveyApi
import com.example.kotline_pr.data_access.remote.api.UserApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val BASE_URL = ApiRoutes.BASE_URL

    @Provides
    @Singleton
    fun provideOkHttpClient(
        tokenManager: TokenManager,
        authAuthenticator: AuthAuthenticator
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                // This interceptor will run before every req
                val req = chain.request()
                val path = req.url.encodedPath
                val isAuthEndpoint = path.contains("/auth")

                // Don't send expired/old tokens to login or register endpoints
                val transformedReq = if (isAuthEndpoint) {
                    // Explicitly do not attach the token
                    req
                } else {
                    // Attach token for everything else
                    val token = runBlocking { tokenManager.accessTokenFlow.firstOrNull() }
                    if (token != null) {
                        req.newBuilder()
                            .header("Authorization", "Bearer $token")
                            .build()
                    } else {
                        req
                    }
                }
                chain.proceed(transformedReq)
            }
            .authenticator(authAuthenticator) // Act like a middleware
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY // Helpful for debugging
            })
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        val json = Json {
            ignoreUnknownKeys = true // Ignores extra fields sent by the server
            coerceInputValues = true
            explicitNulls = false
        }
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun provideUserApi(retrofit: Retrofit): UserApi {
        return retrofit.create(UserApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi {
        return retrofit.create(AuthApi::class.java)
    }

    @Provides
    @Singleton
    fun provideSurveyApi(retrofit: Retrofit): SurveyApi {
        return retrofit.create(SurveyApi::class.java)
    }
}