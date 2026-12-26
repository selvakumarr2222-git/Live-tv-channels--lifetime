package com.livetv.tamilnews

import com.livetv.tamilnews.data.PlaylistParser
import com.livetv.tamilnews.model.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaylistParserTest {

    @Test
    fun parsesJsonPlaylistWithHlsAndYoutubeChannels() {
        val json = """
            {
              "channels": [
                {
                  "id": "demo-hls",
                  "number": 21,
                  "name": "DD Tamil HLS",
                  "language": "Tamil",
                  "category": "Public",
                  "type": "hls",
                  "streamUrl": "https://example.com/live/ddtamil.m3u8",
                  "color": "#00ACC1"
                },
                {
                  "name": "Example News YT",
                  "language": "English",
                  "category": "News",
                  "type": "youtube",
                  "youtubeChannelId": "UC8Z-VjXBtDJTvq6aqkIskPg"
                }
              ]
            }
        """.trimIndent()

        val parsed = PlaylistParser.parse(json, startingNumber = 21)
        assertEquals(2, parsed.size)

        assertEquals("demo-hls", parsed[0].id)
        assertEquals(SourceType.HLS, parsed[0].sourceType)
        assertEquals("https://example.com/live/ddtamil.m3u8", parsed[0].streamUrl)
        assertTrue(parsed[0].isCustom)

        assertEquals("Example News YT", parsed[1].name)
        assertEquals(SourceType.YOUTUBE, parsed[1].sourceType)
        assertEquals("UC8Z-VjXBtDJTvq6aqkIskPg", parsed[1].youtubeChannelId)
        assertEquals(22, parsed[1].number)
    }

    @Test
    fun parsesM3uPlaylistWithDirectAndYoutubeLinks() {
        val m3u = """
            #EXTM3U
            #EXTINF:-1 tvg-language="Tamil" group-title="News",Tamil Free News
            https://cdn.example.com/tamilnews/index.m3u8
            #EXTINF:-1 group-title="English News",World Live YT
            https://www.youtube.com/channel/UC_gUM8rL-Lrg6O3adPW9K1g/live
        """.trimIndent()

        val parsed = PlaylistParser.parse(m3u, startingNumber = 30)
        assertEquals(2, parsed.size)

        assertEquals("Tamil Free News", parsed[0].name)
        assertEquals(SourceType.HLS, parsed[0].sourceType)
        assertEquals("Tamil", parsed[0].language)
        assertEquals(30, parsed[0].number)

        assertEquals("World Live YT", parsed[1].name)
        assertEquals(SourceType.YOUTUBE, parsed[1].sourceType)
        assertEquals("UC_gUM8rL-Lrg6O3adPW9K1g", parsed[1].youtubeChannelId)
        assertEquals("English", parsed[1].language)
        assertEquals(31, parsed[1].number)
    }

    @Test
    fun skipsInvalidEntriesAndBuildsShortNames() {
        val json = """[{"name": "Broken Channel", "type": "hls", "streamUrl": ""}]"""
        assertTrue(PlaylistParser.parse(json).isEmpty())
        assertEquals("PN", PlaylistParser.buildShortName("Polimer News"))
        assertEquals("DTN", PlaylistParser.buildShortName("DD Tamil News"))
        assertEquals("WIO", PlaylistParser.buildShortName("WION"))
    }
}
