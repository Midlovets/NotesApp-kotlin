package com.example.notesapp.data.remote

import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // 10.0.2.2 is localhost of the computer for the Android Emulator.
    // For a physical phone use the LAN address of the computer, e.g. "http://192.168.0.10:8000/".
    private const val BASE_URL = "http://10.0.2.2:8000/"

    /** Supplies the JWT for the Authorization header; set once in NotesApp. */
    @Volatile
    var tokenProvider: () -> String? = { null }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val builder = chain.request().newBuilder()
                tokenProvider()?.let { builder.header("Authorization", "Bearer $it") }
                chain.proceed(builder.build())
            }
            .build()
    }

    // Wikipedia is a third-party service: its client has NO token interceptor, so the JWT of
    // the NotesApp server never leaves for another host. Wikimedia requires a User-Agent.
    private const val WIKI_BASE_URL = "https://uk.wikipedia.org/api/rest_v1/"

    private val wikiHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .header("User-Agent", "NotesApp/1.0 (student coursework)")
                        .header("Accept", "application/json")
                        .build()
                )
            }
            .build()
    }

    val wikipediaApi: WikipediaApi by lazy {
        Retrofit.Builder()
            .baseUrl(WIKI_BASE_URL)
            .client(wikiHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WikipediaApi::class.java)
    }

    val apiService: ApiService by lazy {
        // serializeNulls: an explicit "categoryId": null must reach the server to clear the category
        val gson = GsonBuilder().serializeNulls().create()
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }
}
