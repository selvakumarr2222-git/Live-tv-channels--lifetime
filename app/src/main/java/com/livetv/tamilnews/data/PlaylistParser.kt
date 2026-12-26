package com.livetv.tamilnews.data

import com.livetv.tamilnews.model.Channel
import com.livetv.tamilnews.model.SourceType
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/**
 * Parses either JSON channel manifests or standard M3U/M3U8 IPTV playlists
 * so future GitHub free live channel lists can be plugged directly into the app.
 */
object PlaylistParser {

    private val palette = listOf(
        0xFF00ACC1L, 0xFFE53935L, 0xFFFB8C00L, 0xFF43A047L,
        0xFF5E35B1L, 0xFF1E88E5L, 0xFFD81B60L, 0xFF00897BL
    )

    private val attrRegex = Regex("""([a-zA-Z0-9_-]+)="([^"]*)"""")

    fun parse(content: String, startingNumber: Int = 101): List<Channel> {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return emptyList()

        return when {
            trimmed.startsWith("[") || trimmed.startsWith("{") -> parseJson(trimmed, startingNumber)
            trimmed.contains("#EXTM3U", ignoreCase = true) || trimmed.contains("#EXTINF", ignoreCase = true) ->
                parseM3u(trimmed, startingNumber)
            else -> emptyList()
        }
    }

    fun parseJson(json: String, startingNumber: Int = 101): List<Channel> {
        val array: JSONArray = if (json.trim().startsWith("[")) {
            JSONArray(json)
        } else {
            val root = JSONObject(json)
            root.optJSONArray("channels") ?: JSONArray()
        }

        val result = mutableListOf<Channel>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val name = obj.optString("name").trim()
            if (name.isEmpty()) continue

            val typeRaw = obj.optString("type", obj.optString("sourceType", ""))
                .trim()
                .uppercase(Locale.ROOT)
            val ytChannelId = obj.optString("youtubeChannelId", obj.optString("channelId", "")).trim()
            val ytHandle = obj.optString("youtubeHandle", obj.optString("handle", "")).trim()
            val streamUrl = obj.optString("streamUrl", obj.optString("url", "")).trim()

            val sourceType = when {
                typeRaw == "HLS" || (typeRaw.isEmpty() && streamUrl.isNotBlank()) -> SourceType.HLS
                typeRaw == "YOUTUBE" || ytChannelId.isNotBlank() || ytHandle.isNotBlank() -> SourceType.YOUTUBE
                else -> continue
            }

            if (sourceType == SourceType.HLS && streamUrl.isBlank()) continue
            if (sourceType == SourceType.YOUTUBE && ytChannelId.isBlank() && ytHandle.isBlank()) continue

            val language = obj.optString("language", "Tamil").ifBlank { "Other" }
            val category = obj.optString("category", "News").ifBlank { "General" }
            val id = obj.optString("id").ifBlank {
                "custom-${slugify(name)}-${startingNumber + result.size}"
            }
            val colorHex = parseColorHex(obj.optString("color", ""))
                ?: palette[result.size % palette.size]

            result += Channel(
                id = id,
                number = obj.optInt("number", startingNumber + result.size),
                name = name,
                shortName = obj.optString("shortName").ifBlank { buildShortName(name) },
                language = language,
                category = category,
                sourceType = sourceType,
                youtubeChannelId = ytChannelId,
                youtubeHandle = ytHandle,
                streamUrl = streamUrl,
                accentColorHex = colorHex,
                description = obj.optString("description", "Custom playlist channel"),
                isCustom = true
            )
        }
        return result
    }

    fun parseM3u(m3u: String, startingNumber: Int = 101): List<Channel> {
        val lines = m3u.lines()
        val result = mutableListOf<Channel>()
        var pendingName = ""
        var pendingGroup = "General"
        var pendingLanguage = ""

        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue

            if (line.startsWith("#EXTINF", ignoreCase = true)) {
                val attrs = attrRegex.findAll(line).associate {
                    it.groupValues[1].lowercase(Locale.ROOT) to it.groupValues[2]
                }
                pendingGroup = attrs["group-title"]?.trim().takeUnless { it.isNullOrEmpty() } ?: "General"
                pendingLanguage = attrs["tvg-language"]?.trim().orEmpty()
                val afterComma = line.substringAfterLast(",", "").trim()
                pendingName = afterComma.ifEmpty { attrs["tvg-name"]?.trim().orEmpty() }
            } else if (!line.startsWith("#")) {
                val url = line
                val isYoutube = url.contains("youtube.com", ignoreCase = true) ||
                    url.contains("youtu.be", ignoreCase = true)
                val name = pendingName.ifEmpty { "Channel ${startingNumber + result.size}" }
                val language = detectLanguage(pendingLanguage, pendingGroup, name)

                if (isYoutube) {
                    val ytChannelId = extractYouTubeChannelId(url)
                    val ytHandle = extractYouTubeHandle(url)
                    if (ytChannelId.isNotEmpty() || ytHandle.isNotEmpty()) {
                        result += Channel(
                            id = "m3u-${slugify(name)}-${startingNumber + result.size}",
                            number = startingNumber + result.size,
                            name = name,
                            shortName = buildShortName(name),
                            language = language,
                            category = pendingGroup,
                            sourceType = SourceType.YOUTUBE,
                            youtubeChannelId = ytChannelId,
                            youtubeHandle = ytHandle,
                            accentColorHex = palette[result.size % palette.size],
                            description = "$pendingGroup • Imported from M3U",
                            isCustom = true
                        )
                    }
                } else if (url.startsWith("http://", ignoreCase = true) ||
                    url.startsWith("https://", ignoreCase = true)
                ) {
                    result += Channel(
                        id = "m3u-${slugify(name)}-${startingNumber + result.size}",
                        number = startingNumber + result.size,
                        name = name,
                        shortName = buildShortName(name),
                        language = language,
                        category = pendingGroup,
                        sourceType = SourceType.HLS,
                        streamUrl = url,
                        accentColorHex = palette[result.size % palette.size],
                        description = "$pendingGroup • Direct HLS Stream",
                        isCustom = true
                    )
                }

                pendingName = ""
                pendingGroup = "General"
                pendingLanguage = ""
            }
        }
        return result
    }

    internal fun buildShortName(name: String): String {
        val words = name.replace(Regex("[^A-Za-z0-9 ]"), " ")
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
        return when {
            words.isEmpty() -> "TV"
            words.size == 1 -> words[0].take(3).uppercase(Locale.ROOT)
            else -> words.take(3).joinToString("") { it.first().toString() }.uppercase(Locale.ROOT)
        }
    }

    private fun detectLanguage(explicit: String, group: String, name: String): String {
        val combined = "$explicit $group $name".lowercase(Locale.ROOT)
        return when {
            explicit.isNotBlank() -> explicit.replaceFirstChar { it.titlecase(Locale.ROOT) }
            combined.contains("tamil") -> "Tamil"
            combined.contains("english") -> "English"
            else -> "Other"
        }
    }

    private fun extractYouTubeChannelId(url: String): String {
        val regex = Regex("""(UC[A-Za-z0-9_-]{20,26})""")
        return regex.find(url)?.groupValues?.get(1).orEmpty()
    }

    private fun extractYouTubeHandle(url: String): String {
        val regex = Regex("""(@[A-Za-z0-9._-]+)""")
        return regex.find(url)?.groupValues?.get(1).orEmpty()
    }

    private fun slugify(text: String): String =
        text.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), "-").trim('-').take(24)

    private fun parseColorHex(raw: String): Long? {
        if (raw.isBlank()) return null
        val cleaned = raw.trim().removePrefix("#")
        return when (cleaned.length) {
            6 -> cleaned.toLongOrNull(16)?.or(0xFF000000L)
            8 -> cleaned.toLongOrNull(16)
            else -> null
        }
    }
}
