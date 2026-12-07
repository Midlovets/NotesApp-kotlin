package com.example.notesapp.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Path

/** Short summary of a Wikipedia article (REST API, no API key required). */
data class WikiSummaryDto(
    val type: String?,
    val title: String?,
    val extract: String?,
    @SerializedName("content_urls") val contentUrls: WikiContentUrls?
)

data class WikiContentUrls(val desktop: WikiPageUrl?)

data class WikiPageUrl(val page: String?)

interface WikipediaApi {
    /** 404 when no article has the given title. */
    @GET("page/summary/{title}")
    suspend fun getSummary(@Path("title") title: String): WikiSummaryDto
}
