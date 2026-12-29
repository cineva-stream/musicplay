/*
 * MusicPlay (2026) | Modified work by Cineva Group
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.cinevagroup.musicplay.innertube.account

import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import kotlinx.serialization.Serializable
import com.cinevagroup.musicplay.innertube.models.Context
import com.cinevagroup.musicplay.innertube.models.YouTubeClient
import com.cinevagroup.musicplay.innertube.models.YouTubeLocale
import com.cinevagroup.musicplay.innertube.models.body.AccountMenuBody
import com.cinevagroup.musicplay.innertube.models.body.AccountsListBody
import com.cinevagroup.musicplay.innertube.models.body.BrowseBody
import com.cinevagroup.musicplay.innertube.network.InnerTubeHttp
import com.cinevagroup.musicplay.innertube.network.PlaybackAuthState

@Serializable
private data class ResolveUrlBody(
    val context: Context,
    val url: String,
)

internal class InnerTubeAccount(private val http: InnerTubeHttp) {
    suspend fun accountMenu(
        client: YouTubeClient,
        authState: PlaybackAuthState,
        locale: YouTubeLocale,
    ): HttpResponse = http.withRetry {
        http.client.post("account/account_menu") {
            with(http) {
                ytClient(client, setLogin = true, authState = authState, locale = locale)
            }
            setBody(AccountMenuBody(client.toContext(locale, authState.visitorData, authState.dataSyncId)))
        }
    }

    suspend fun accountChannels(
        client: YouTubeClient,
        authState: PlaybackAuthState,
        locale: YouTubeLocale,
    ): HttpResponse = http.withRetry {
        val delegatedId = authState.delegatedSessionId
        val requestUrl = client.requestApiUrl("account/accounts_list")
        http.client.post(requestUrl) {
            with(http) {
                ytClient(client, setLogin = true, authState = authState, locale = locale)
            }
            headers {
                append("X-Goog-AuthUser", "0")
                if (!delegatedId.isNullOrBlank()) {
                    append("X-Goog-PageId", delegatedId)
                }
            }
            setBody(AccountsListBody(client.toContext(locale, authState.visitorData, authState.dataSyncId)))
        }
    }

    suspend fun resolveUrl(
        client: YouTubeClient,
        url: String,
        authState: PlaybackAuthState,
        locale: YouTubeLocale,
    ): HttpResponse = http.withRetry {
        http.client.post(client.requestApiUrl("navigation/resolve_url")) {
            with(http) {
                ytClient(client, setLogin = false, authState = authState, locale = locale)
            }
            setBody(ResolveUrlBody(client.toContext(locale, authState.visitorData, null), url))
        }
    }

    suspend fun browseChannel(
        client: YouTubeClient,
        browseId: String,
        authState: PlaybackAuthState,
        locale: YouTubeLocale,
    ): HttpResponse = http.withRetry {
        http.client.post(client.requestApiUrl("browse")) {
            with(http) {
                ytClient(client, setLogin = false, authState = authState, locale = locale)
            }
            setBody(
                BrowseBody(
                    context = client.toContext(locale, authState.visitorData, null),
                    browseId = browseId,
                    params = null,
                    continuation = null,
                ),
            )
        }
    }
}
