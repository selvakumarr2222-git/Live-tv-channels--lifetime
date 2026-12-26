package com.livetv.tamilnews.data

import com.livetv.tamilnews.model.Channel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class ChannelRepository(private val store: PreferencesStore) {

    fun loadChannels(): List<Channel> {
        val base = DefaultChannels.list
        val cachedRaw = store.getCachedPlaylist()
        val custom = if (cachedRaw.isNotBlank()) {
            runCatching { PlaylistParser.parse(cachedRaw, startingNumber = base.size + 1) }
                .getOrDefault(emptyList())
        } else {
            emptyList()
        }
        return base + custom
    }

    suspend fun fetchAndCacheRemotePlaylist(playlistUrl: String): Result<List<Channel>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val trimmed = playlistUrl.trim()
                require(trimmed.startsWith("https://") || trimmed.startsWith("http://")) {
                    "URL must start with https:// or http://"
                }
                val connection = (URL(trimmed).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 15_000
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "TamilNewsLiveTV/1.0")
                }
                try {
                    val code = connection.responseCode
                    if (code !in 200..299) {
                        error("HTTP $code while loading playlist")
                    }
                    val body = BufferedReader(InputStreamReader(connection.inputStream)).use {
                        it.readText()
                    }
                    val parsed = PlaylistParser.parse(
                        content = body,
                        startingNumber = DefaultChannels.list.size + 1
                    )
                    require(parsed.isNotEmpty()) {
                        "No playable channels found in M3U or JSON playlist"
                    }
                    store.saveCachedPlaylist(body)
                    parsed
                } finally {
                    connection.disconnect()
                }
            }
        }

    fun clearRemotePlaylist() {
        store.saveCachedPlaylist("")
    }
}
