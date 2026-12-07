package com.example.notesapp.data.repository

import com.example.notesapp.data.remote.RetrofitClient
import com.example.notesapp.data.remote.WikipediaApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException

/** Result of a reference lookup; "not found" and "service unavailable" are different outcomes. */
sealed interface ReferenceResult {
    data class Found(val title: String, val summary: String, val url: String?) : ReferenceResult
    data object NotFound : ReferenceResult
    data object Unavailable : ReferenceResult
}

/**
 * Third-party service: Wikipedia REST API. The note title is the only data sent to it;
 * the JWT of NotesApp server is never attached to these requests (see RetrofitClient).
 */
class ReferenceRepository(
    private val api: () -> WikipediaApi = { RetrofitClient.wikipediaApi }
) {
    private val mutex = Mutex()

    // In-memory cache of the last lookups (access order, oldest entries are evicted first).
    private val cache = object : LinkedHashMap<String, ReferenceResult.Found>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ReferenceResult.Found>?): Boolean =
            size > MAX_CACHE
    }

    suspend fun lookup(query: String): ReferenceResult {
        val title = query.trim()
        if (title.isEmpty()) return ReferenceResult.NotFound
        val key = title.lowercase()
        mutex.withLock { cache[key] }?.let { return it }

        return try {
            val dto = api().getSummary(title)
            val text = dto.extract?.trim().orEmpty()
            if (dto.type == "disambiguation" || text.isEmpty()) {
                ReferenceResult.NotFound
            } else {
                val found = ReferenceResult.Found(dto.title ?: title, text, dto.contentUrls?.desktop?.page)
                mutex.withLock { cache[key] = found }
                found
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            if (e.code() == 404) ReferenceResult.NotFound else ReferenceResult.Unavailable
        } catch (e: Exception) {
            ReferenceResult.Unavailable // no network, timeout, unreadable response
        }
    }

    private companion object {
        const val MAX_CACHE = 32
    }
}
