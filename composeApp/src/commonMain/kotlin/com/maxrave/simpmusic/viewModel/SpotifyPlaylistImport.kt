/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file). In short:
 * - Do not use this code in closed-source or non-GPL software. Any software
 *   that includes it and is distributed must be released, with its full
 *   source code, under the GPL v3.
 * - Keep this notice intact and show "Based on SimpMusic by maxrave-dev"
 *   in the app's About or Credits screen.
 * - Give modified versions a different name, application ID and icon, and do
 *   not use the SimpMusic name or logo.
 * - Do not use this code to train, fine-tune or evaluate AI models.
 *
 * Violations will be reported, including DMCA takedown notices to the
 * hosting service or app store.
 */

package com.maxrave.simpmusic.viewModel

import com.maxrave.domain.data.model.importdata.LinkImportData
import com.maxrave.domain.data.model.importdata.LinkImportPlaylist
import com.maxrave.domain.data.model.importdata.LinkImportSong
import com.maxrave.ktorext.getEngine
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

private val playlistLink =
    Regex("""https://open\.spotify\.com/(?:intl-[a-zA-Z-]+/)?playlist/([A-Za-z0-9]{22})/?(?:[?#][^\s]*)?""")
private val embeddedData = Regex("""<script\b[^>]*\bid="__NEXT_DATA__"[^>]*>(.*?)</script>""", RegexOption.DOT_MATCHES_ALL)
// The public embed separates artist credits with a comma followed by a nonbreaking space.
private val artistSeparator = Regex(", *\u00a0+")
private val spotifyTrack = Regex("spotify:track:([A-Za-z0-9]{22})")

internal fun spotifyPlaylistId(link: String): String? =
    playlistLink.matchEntire(link.trim())?.groupValues?.get(1)

internal suspend fun fetchSpotifyPlaylist(playlistId: String): String {
    val client = HttpClient(getEngine()) {
        expectSuccess = true
        followRedirects = false
        install(HttpTimeout) { requestTimeoutMillis = 20_000 }
    }
    try {
        val response = client.get("https://open.spotify.com/embed/playlist/$playlistId")
        return Json.encodeToString(LinkImportData.serializer(), parseSpotifyPlaylist(response.bodyAsText()))
    } finally {
        client.close()
    }
}

internal fun parseSpotifyPlaylist(html: String): LinkImportData {
    val script = requireNotNull(embeddedData.find(html)?.groupValues?.get(1))
    val playlist = listOf("props", "pageProps", "state", "data", "entity")
        .fold(Json.parseToJsonElement(script)) { element, key -> element.jsonObject.getValue(key) }
        .jsonObject
    val title = playlist.getValue("title").jsonPrimitive.content
    val songs = playlist.getValue("trackList").jsonArray.mapNotNull { item ->
        val track = item.jsonObject
        val id = track["uri"]?.jsonPrimitive?.contentOrNull
            ?.let { spotifyTrack.matchEntire(it)?.groupValues?.get(1) }
            ?: return@mapNotNull null
        val trackTitle = track["title"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
            ?: return@mapNotNull null
        LinkImportSong(
            key = id,
            title = trackTitle,
            artistName = track["subtitle"]?.jsonPrimitive?.contentOrNull
                ?.split(artistSeparator)?.map(String::trim)?.filter(String::isNotEmpty),
            durationSeconds = (((track["duration"]?.jsonPrimitive?.longOrNull ?: 0L) + 500L) / 1000L).toInt(),
            isExplicit = track["isExplicit"]?.jsonPrimitive?.booleanOrNull ?: false,
        )
    }
    require(songs.isNotEmpty())
    return LinkImportData(
        songs = songs.distinctBy { it.key },
        playlists = listOf(LinkImportPlaylist(title = title, keys = songs.map { it.key })),
    )
}
