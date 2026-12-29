/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.repository

import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import kotlinx.serialization.json.Json
import com.cinevagroup.musicplay.models.NewsItem
import com.cinevagroup.musicplay.network.SharedHttpClients
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NewsRepository
    @Inject
    constructor() {
        private val client =
            SharedHttpClients.newKtorClient(
                okHttpConfigure = {
                    connectTimeout(15, TimeUnit.SECONDS)
                    readTimeout(15, TimeUnit.SECONDS)
                    writeTimeout(15, TimeUnit.SECONDS)
                    retryOnConnectionFailure(false)
                },
            )

        private val json =
            Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
            }

        @Volatile private var metadataCache: List<NewsItem>? = null

        suspend fun fetchNews(): List<NewsItem> {
            val response =
                client.get(METADATA_URL) {
                    headers {
                        append(HttpHeaders.CacheControl, "no-cache, no-store, must-revalidate")
                        append(HttpHeaders.Pragma, "no-cache")
                        append(HttpHeaders.Expires, "0")
                    }
                }
            val text = response.bodyAsText()
            val items = json.decodeFromString<List<NewsItem>>(text)
            metadataCache = items
            return items
        }

        suspend fun fetchNewsContent(id: String): String {
            val response =
                client.get("$CONTENT_BASE_URL$id") {
                    headers {
                        append(HttpHeaders.CacheControl, "no-cache, no-store, must-revalidate")
                        append(HttpHeaders.Pragma, "no-cache")
                        append(HttpHeaders.Expires, "0")
                    }
                }
            return response.bodyAsText()
        }

        fun getCachedItem(id: String): NewsItem? = metadataCache?.find { it.id == id }

        private companion object {
             const val METADATA_URL =
                "https://raw.githubusercontent.com/cineva-stream/musicplay_news/main/metadata.json"

            const val CONTENT_BASE_URL =
                "https://raw.githubusercontent.com/cineva-stream/musicplay_news/main/content/"
        }
    }
