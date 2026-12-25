package com.halil.ozel.unsplashexample.data

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/** The part of https://unsplash.com/documentation that this app uses. */
interface UnsplashService {
    @GET("photos")
    suspend fun latest(@Query("page") page: Int, @Query("per_page") perPage: Int = PAGE_SIZE): List<Photo>

    @GET("search/photos")
    suspend fun search(
        @Query("query") text: String,
        @Query("page") page: Int,
        @Query("per_page") perPage: Int = PAGE_SIZE,
    ): SearchResult

    companion object {
        const val PAGE_SIZE = 20
        private val json = Json { ignoreUnknownKeys = true }

        fun create(accessKey: String, baseUrl: String = "https://api.unsplash.com/"): UnsplashService {
            val client = OkHttpClient.Builder()
                .addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                        .header("Accept-Version", "v1")
                        .header("Authorization", "Client-ID $accessKey")
                        .build()
                    chain.proceed(request)
                }
                .build()
            return Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(UnsplashService::class.java)
        }
    }
}
