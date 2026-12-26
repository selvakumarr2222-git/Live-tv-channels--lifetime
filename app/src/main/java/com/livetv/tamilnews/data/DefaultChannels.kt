package com.livetv.tamilnews.data

import com.livetv.tamilnews.model.Channel
import com.livetv.tamilnews.model.SourceType

/**
 * Built-in catalog of verified official Tamil & English live news YouTube channels.
 * Additional free-to-air HLS (.m3u8) or JSON channels from GitHub playlists can be
 * imported in Settings without modifying the app binary.
 */
object DefaultChannels {
    val list: List<Channel> = listOf(
        Channel(
            id = "polimer-news",
            number = 1,
            name = "Polimer News",
            shortName = "PLM",
            language = "Tamil",
            category = "News",
            sourceType = SourceType.YOUTUBE,
            youtubeChannelId = "UC8Z-VjXBtDJTvq6aqkIskPg",
            youtubeHandle = "@PolimerNews",
            accentColorHex = 0xFFE53935,
            description = "24×7 Tamil Breaking News & Headlines"
        ),
        Channel(
            id = "thanthi-tv",
            number = 2,
            name = "Thanthi TV",
            shortName = "TTV",
            language = "Tamil",
            category = "News",
            sourceType = SourceType.YOUTUBE,
            youtubeChannelId = "UC-JFyL0zDFOsPMpuWu39rPA",
            youtubeHandle = "@thanthitv",
            accentColorHex = 0xFFFB8C00,
            description = "Tamil Nadu News, Debates & Special Reports"
        ),
        Channel(
            id = "puthiya-thalaimurai",
            number = 3,
            name = "Puthiya Thalaimurai",
            shortName = "PT",
            language = "Tamil",
            category = "News",
            sourceType = SourceType.YOUTUBE,
            youtubeChannelId = "UCmyKnNRH0wH-r8I-ceP-dsg",
            youtubeHandle = "@PuthiyaThalaimuraiTV",
            accentColorHex = 0xFFD81B60,
            description = "24×7 Independent Tamil News Channel"
        ),
        Channel(
            id = "sun-news",
            number = 4,
            name = "Sun News",
            shortName = "SUN",
            language = "Tamil",
            category = "News",
            sourceType = SourceType.YOUTUBE,
            youtubeChannelId = "UCYlh4lH762HvHt6mmiecyWQ",
            youtubeHandle = "@Sunnewstamil",
            accentColorHex = 0xFFFDD835,
            description = "Sun Network 24×7 Tamil News"
        ),
        Channel(
            id = "news18-tamil-nadu",
            number = 5,
            name = "News18 Tamil Nadu",
            shortName = "N18",
            language = "Tamil",
            category = "News",
            sourceType = SourceType.YOUTUBE,
            youtubeChannelId = "UCat88i6_rELqI_prwvjspRA",
            youtubeHandle = "@News18Tamilnadu",
            accentColorHex = 0xFF1E88E5,
            description = "Network18 Tamil News & Debates"
        ),
        Channel(
            id = "news7-tamil",
            number = 6,
            name = "News7 Tamil",
            shortName = "N7",
            language = "Tamil",
            category = "News",
            sourceType = SourceType.YOUTUBE,
            youtubeChannelId = "UCGyZswzm4G-wEfRQHgMSAuw",
            youtubeHandle = "@news7tamil",
            accentColorHex = 0xFF00ACC1,
            description = "24×7 Tamil News & Current Affairs"
        ),
        Channel(
            id = "news7-tamil-prime",
            number = 7,
            name = "News7 Tamil PRIME",
            shortName = "N7P",
            language = "Tamil",
            category = "News",
            sourceType = SourceType.YOUTUBE,
            youtubeChannelId = "UC2f4w_ppqHplvjiNaoTAK9w",
            youtubeHandle = "@News7TamilPRIME",
            accentColorHex = 0xFF00897B,
            description = "News7 Prime Live Stories & Updates"
        ),
        Channel(
            id = "news-tamil-24x7",
            number = 8,
            name = "News Tamil 24×7",
            shortName = "NT",
            language = "Tamil",
            category = "News",
            sourceType = SourceType.YOUTUBE,
            youtubeChannelId = "UCtbo6_eDG7zEtaOtcSltJkA",
            youtubeHandle = "@NewsTamil24X7TV",
            accentColorHex = 0xFFFF5252,
            description = "News Tamil 24×7 Satellite Live Feed"
        ),
        Channel(
            id = "sathiyam-news",
            number = 9,
            name = "Sathiyam News",
            shortName = "STV",
            language = "Tamil",
            category = "News",
            sourceType = SourceType.YOUTUBE,
            youtubeChannelId = "UC2ziCMHFPWkFHjocUMXT__Q",
            youtubeHandle = "@SathiyamTV",
            accentColorHex = 0xFF43A047,
            description = "24×7 Tamil Nadu Politics & Breaking News"
        ),
        Channel(
            id = "kalaignar-seithigal",
            number = 10,
            name = "Kalaignar Seithigal",
            shortName = "KS",
            language = "Tamil",
            category = "News",
            sourceType = SourceType.YOUTUBE,
            youtubeChannelId = "UCcVF2Fth-qEA4T1Lhn3CgKg",
            youtubeHandle = "@KalaignarTVNews",
            accentColorHex = 0xFF5E35B1,
            description = "Kalaignar TV 24×7 News & Debates"
        ),
        Channel(
            id = "jaya-plus",
            number = 11,
            name = "Jaya Plus",
            shortName = "JP",
            language = "Tamil",
            category = "News",
            sourceType = SourceType.YOUTUBE,
            youtubeChannelId = "UCOP4Gbw-T1ofcW8vyL89ZDw",
            youtubeHandle = "@JayaPlusNews",
            accentColorHex = 0xFF8E24AA,
            description = "Jaya Network 24×7 News & Analysis"
        ),
        Channel(
            id = "malai-murasu",
            number = 12,
            name = "Malai Murasu 24×7",
            shortName = "MM",
            language = "Tamil",
            category = "News",
            sourceType = SourceType.YOUTUBE,
            youtubeChannelId = "UCXbufH95DIUqyAWSzeDI0JQ",
            youtubeHandle = "@malaimurasunewslive",
            accentColorHex = 0xFF3949AB,
            description = "Malai Murasu Seithigal Live"
        ),
        Channel(
            id = "dd-tamil-news",
            number = 13,
            name = "DD Tamil News",
            shortName = "DDN",
            language = "Tamil",
            category = "Public",
            sourceType = SourceType.YOUTUBE,
            youtubeChannelId = "UCcTKQnC3lRA4aira95_a1pw",
            youtubeHandle = "@DDTamilNews",
            accentColorHex = 0xFF00BFA5,
            description = "Doordarshan Official Tamil News Bulletins"
        ),
        Channel(
            id = "dd-tamil",
            number = 14,
            name = "DD Tamil",
            shortName = "DD",
            language = "Tamil",
            category = "Public",
            sourceType = SourceType.YOUTUBE,
            youtubeChannelId = "UC5-_zkjKabYd7tsLucKsriw",
            youtubeHandle = "@DDTamilOfficial",
            accentColorHex = 0xFF0288D1,
            description = "Doordarshan Tamil Public Broadcast & Live Events"
        ),
        Channel(
            id = "makkal-tv",
            number = 15,
            name = "Makkal TV",
            shortName = "MK",
            language = "Tamil",
            category = "Infotainment",
            sourceType = SourceType.YOUTUBE,
            youtubeChannelId = "UCoxhw7GkSURr8G46SN-d7Iw",
            youtubeHandle = "@MakkalTV",
            accentColorHex = 0xFF7CB342,
            description = "Tamil Infotainment & Cultural Live Events"
        ),
        Channel(
            id = "wion",
            number = 16,
            name = "WION",
            shortName = "WIO",
            language = "English",
            category = "News",
            sourceType = SourceType.YOUTUBE,
            youtubeChannelId = "UC_gUM8rL-Lrg6O3adPW9K1g",
            youtubeHandle = "@WION",
            accentColorHex = 0xFFE65100,
            description = "World Is One News — Global English News"
        ),
        Channel(
            id = "ndtv",
            number = 17,
            name = "NDTV",
            shortName = "NDT",
            language = "English",
            category = "News",
            sourceType = SourceType.YOUTUBE,
            youtubeChannelId = "UCZFMm1mMw0F81Z37aaEzTUA",
            youtubeHandle = "@NDTV",
            accentColorHex = 0xFFC62828,
            description = "India & Global Breaking News in English"
        ),
        Channel(
            id = "al-jazeera-english",
            number = 18,
            name = "Al Jazeera English",
            shortName = "AJE",
            language = "English",
            category = "News",
            sourceType = SourceType.YOUTUBE,
            youtubeChannelId = "UCNye-wNBqNL5ZzHSJj3l8Bg",
            youtubeHandle = "@aljazeeraenglish",
            accentColorHex = 0xFFF9A825,
            description = "24×7 International News & Documentaries"
        ),
        Channel(
            id = "france-24-english",
            number = 19,
            name = "France 24 English",
            shortName = "F24",
            language = "English",
            category = "News",
            sourceType = SourceType.YOUTUBE,
            youtubeChannelId = "UCQfwfsi5VrQ8yKZ-UWmAEFg",
            youtubeHandle = "@France24_en",
            accentColorHex = 0xFF039BE5,
            description = "24×7 International News from Paris"
        ),
        Channel(
            id = "euronews-english",
            number = 20,
            name = "Euronews English",
            shortName = "EUR",
            language = "English",
            category = "News",
            sourceType = SourceType.YOUTUBE,
            youtubeChannelId = "UCSrZ3UV4jOidv8ppoVuvW9Q",
            youtubeHandle = "@euronews",
            accentColorHex = 0xFF26C6DA,
            description = "24×7 European & World News"
        )
    )
}
