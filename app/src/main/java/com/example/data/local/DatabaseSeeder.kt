package com.example.data.local

import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.TrackEntity
import com.example.data.local.entity.UserSettingsEntity

object DatabaseSeeder {

    val defaultCategories: List<CategoryEntity> = listOf(
        CategoryEntity(
            id = "persian_lullabies",
            title = "لالایی‌های فارسی",
            subtitle = "نواهای گرم و آشنای مادرانه فارسی",
            iconName = "music_note",
            accentColorHex = 0xFF4A90D9,
            sortOrder = 1
        ),
        CategoryEntity(
            id = "traditional_iranian",
            title = "لالایی‌های سنتی ایرانی",
            subtitle = "ملودی‌های اصیل و آرامش‌بخش ایرانی",
            iconName = "auto_awesome",
            accentColorHex = 0xFF8876D6,
            sortOrder = 2
        ),
        CategoryEntity(
            id = "regional_iranian",
            title = "لالایی‌های محلی ایرانی",
            subtitle = "نغمه‌های دلنشین اقوام ایران‌زمین",
            iconName = "landscape",
            accentColorHex = 0xFFE285AB,
            sortOrder = 3
        ),
        CategoryEntity(
            id = "foreign_lullabies",
            title = "لالایی‌های خارجی",
            subtitle = "ملودی‌های کلاسیک و بین‌المللی خواب کودک",
            iconName = "public",
            accentColorHex = 0xFF5FA8D3,
            sortOrder = 4
        ),
        CategoryEntity(
            id = "soothing_baby_music",
            title = "موسیقی آرام‌بخش کودک",
            subtitle = "قطعات ملایم پیانو، چنگ و جعبه‌موسیقی",
            iconName = "piano",
            accentColorHex = 0xFF9C89E8,
            sortOrder = 5
        ),
        CategoryEntity(
            id = "rain_sounds",
            title = "صدای باران",
            subtitle = "نم‌نم باران ملایم برای خوابی عمیق",
            iconName = "water_drop",
            accentColorHex = 0xFF5B9BD5,
            sortOrder = 6
        ),
        CategoryEntity(
            id = "nature_sounds",
            title = "صدای طبیعت",
            subtitle = "آوای آرام‌بخش جویبار و شب‌های طبیعت",
            iconName = "spa",
            accentColorHex = 0xFF6AB09C,
            sortOrder = 7
        ),
        CategoryEntity(
            id = "ocean_waves",
            title = "صدای دریا و امواج",
            subtitle = "ریتم یکنواخت موج‌های ساحلی",
            iconName = "waves",
            accentColorHex = 0xFF3E8EDE,
            sortOrder = 8
        ),
        CategoryEntity(
            id = "wind_forest",
            title = "صدای باد و جنگل",
            subtitle = "نسیم ملایم لابه‌لای برگ‌های جنگل",
            iconName = "air",
            accentColorHex = 0xFF7CA982,
            sortOrder = 9
        ),
        CategoryEntity(
            id = "mother_heartbeat",
            title = "صدای ضربان قلب مادر",
            subtitle = "حس امنیت و آرامش دوران جنینی برای نوزاد",
            iconName = "favorite",
            accentColorHex = 0xFFE57A9E,
            sortOrder = 10
        ),
        CategoryEntity(
            id = "white_noise",
            title = "صدای سفید (White Noise)",
            subtitle = "نویز یکنواخت برای آرام‌کردن کولیک و گریه",
            iconName = "graphic_eq",
            accentColorHex = 0xFF7C8CE0,
            sortOrder = 11
        ),
        CategoryEntity(
            id = "fan_sounds",
            title = "صدای فن و پنکه",
            subtitle = "صدای ملایم و مداوم جریان هوا",
            iconName = "mode_fan",
            accentColorHex = 0xFF6DAEDB,
            sortOrder = 12
        ),
        CategoryEntity(
            id = "deep_sleep_music",
            title = "موسیقی مخصوص خواب عمیق",
            subtitle = "فرکانس‌ها و هارمونی‌های ملایم شبانه",
            iconName = "bedtime",
            accentColorHex = 0xFF6E5DC6,
            sortOrder = 13
        )
    )

    val defaultTracks: List<TrackEntity> = listOf(
        // 1. لالایی‌های فارسی
        TrackEntity(
            id = "persian_mahtab_shab",
            title = "لالایی مهتاب شب",
            categoryId = "persian_lullabies",
            artist = "آرشیو گل‌ها (مالکیت عمومی)",
            coverUrl = "",
            streamUrl = "https://archive.org/download/golha_SOUND/S170.MP3",
            downloadUrl = "https://archive.org/download/golha_SOUND/S170.MP3",
            durationSeconds = 186,
            fileSizeBytes = 1_485_418L,
            isPopular = true
        ),
        TrackEntity(
            id = "persian_setare_aram",
            title = "لالایی ستاره آرام",
            categoryId = "persian_lullabies",
            artist = "آرشیو گل‌ها (مالکیت عمومی)",
            coverUrl = "",
            streamUrl = "https://archive.org/download/golha_SOUND/S3102.MP3",
            downloadUrl = "https://archive.org/download/golha_SOUND/S3102.MP3",
            durationSeconds = 111,
            fileSizeBytes = 444_948L,
            isPopular = false
        ),

        // 2. لالایی‌های سنتی ایرانی
        TrackEntity(
            id = "trad_araq_mahur",
            title = "آوای سنتی ماهور",
            categoryId = "traditional_iranian",
            artist = "موسیقی کلاسیک ایرانی (Wikimedia)",
            coverUrl = "",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/3/3d/Araq_Mahur.ogg",
            downloadUrl = "https://upload.wikimedia.org/wikipedia/commons/3/3d/Araq_Mahur.ogg",
            durationSeconds = 46,
            fileSizeBytes = 903_953L,
            isPopular = true
        ),
        TrackEntity(
            id = "trad_naghme_golha",
            title = "نغمه دلنشین گل‌ها",
            categoryId = "traditional_iranian",
            artist = "آرشیو موسیقی اصیل ایرانی",
            coverUrl = "",
            streamUrl = "https://archive.org/download/golha_SOUND/S212.MP3",
            downloadUrl = "https://archive.org/download/golha_SOUND/S212.MP3",
            durationSeconds = 478,
            fileSizeBytes = 2_869_776L,
            isPopular = false
        ),

        // 3. لالایی‌های محلی ایرانی
        TrackEntity(
            id = "regional_dasht_night",
            title = "لالایی شبانگاهی دشت",
            categoryId = "regional_iranian",
            artist = "نغمه‌های سنتی ایران",
            coverUrl = "",
            streamUrl = "https://archive.org/download/golha_SOUND/S1700.MP3",
            downloadUrl = "https://archive.org/download/golha_SOUND/S1700.MP3",
            durationSeconds = 501,
            fileSizeBytes = 4_006_564L,
            isPopular = false
        ),
        TrackEntity(
            id = "regional_koohestan",
            title = "ترانه آرامش کوهستان",
            categoryId = "regional_iranian",
            artist = "نواهای بومی ایران",
            coverUrl = "",
            streamUrl = "https://archive.org/download/golha_SOUND/S17001.MP3",
            downloadUrl = "https://archive.org/download/golha_SOUND/S17001.MP3",
            durationSeconds = 276,
            fileSizeBytes = 1_103_203L,
            isPopular = false
        ),

        // 4. لالایی‌های خارجی
        TrackEntity(
            id = "foreign_brahms_lullaby",
            title = "لالایی معروف برامس (Wiegenlied)",
            categoryId = "foreign_lullabies",
            artist = "یوهانس برامس • مالکیت عمومی",
            coverUrl = "",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/d/df/Johannes_Brahms_ninna_nanna_op_49_n_4.ogg",
            downloadUrl = "https://upload.wikimedia.org/wikipedia/commons/d/df/Johannes_Brahms_ninna_nanna_op_49_n_4.ogg",
            durationSeconds = 109,
            fileSizeBytes = 2_518_819L,
            isPopular = true
        ),
        TrackEntity(
            id = "foreign_irish_lullaby",
            title = "لالایی آرام ایرلندی",
            categoryId = "foreign_lullabies",
            artist = "CC BY 3.0 • Wikimedia Commons",
            coverUrl = "",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/f/f7/Irish_lullaby.ogg",
            downloadUrl = "https://upload.wikimedia.org/wikipedia/commons/f/f7/Irish_lullaby.ogg",
            durationSeconds = 121,
            fileSizeBytes = 1_987_190L,
            isPopular = true
        ),
        TrackEntity(
            id = "foreign_edo_lullaby",
            title = "لالایی سنتی ادو (ژاپنی)",
            categoryId = "foreign_lullabies",
            artist = "CC BY 3.0 • Wikimedia Commons",
            coverUrl = "",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/e/e5/Edo_Lullaby.ogg",
            downloadUrl = "https://upload.wikimedia.org/wikipedia/commons/e/e5/Edo_Lullaby.ogg",
            durationSeconds = 30,
            fileSizeBytes = 373_967L,
            isPopular = false
        ),

        // 5. موسیقی آرام‌بخش کودک
        TrackEntity(
            id = "soothing_clair_de_lune",
            title = "نوای پیانو مهتاب (دبوسی)",
            categoryId = "soothing_baby_music",
            artist = "کلود دبوسی • مالکیت عمومی",
            coverUrl = "",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/b/be/Clair_de_lune_%28Claude_Debussy%29_Suite_bergamasque.ogg",
            downloadUrl = "https://upload.wikimedia.org/wikipedia/commons/b/be/Clair_de_lune_%28Claude_Debussy%29_Suite_bergamasque.ogg",
            durationSeconds = 304,
            fileSizeBytes = 15_740_765L,
            isPopular = true
        ),
        TrackEntity(
            id = "soothing_music_box",
            title = "جعبه موسیقی لالایی کودک",
            categoryId = "soothing_baby_music",
            artist = "مالکیت عمومی • Wikimedia Commons",
            coverUrl = "",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/e/e4/Lullaby_wound_up_clock.ogg",
            downloadUrl = "https://upload.wikimedia.org/wikipedia/commons/e/e4/Lullaby_wound_up_clock.ogg",
            durationSeconds = 85,
            fileSizeBytes = 2_612_319L,
            isPopular = true
        ),
        TrackEntity(
            id = "soothing_chopin_nocturne",
            title = "نوکتورن آرام پیانو (شوپن)",
            categoryId = "soothing_baby_music",
            artist = "کائلا هریسون • Archive.org",
            coverUrl = "",
            streamUrl = "https://archive.org/download/CaelaHarrisonNocturneinGminor_Op.15No.3_Chopin_/20081026chopin.mp3",
            downloadUrl = "https://archive.org/download/CaelaHarrisonNocturneinGminor_Op.15No.3_Chopin_/20081026chopin.mp3",
            durationSeconds = 239,
            fileSizeBytes = 4_799_250L,
            isPopular = false
        ),

        // 6. صدای باران
        TrackEntity(
            id = "rain_bourne_woods",
            title = "باران ملایم در جنگل",
            categoryId = "rain_sounds",
            artist = "CC BY-SA 4.0 • ثبت میدانی",
            coverUrl = "",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/b/ba/Bourne_woods_rain_2020-05-10_0757.mp3",
            downloadUrl = "https://upload.wikimedia.org/wikipedia/commons/b/ba/Bourne_woods_rain_2020-05-10_0757.mp3",
            durationSeconds = 52,
            fileSizeBytes = 1_728_000L,
            isPopular = true
        ),
        TrackEntity(
            id = "rain_birdsong_morning",
            title = "باران آرام و نوای پرندگان",
            categoryId = "rain_sounds",
            artist = "CC BY-SA 4.0 • ثبت میدانی",
            coverUrl = "",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/2/24/Bourne_woods_Birdsong_and_rain_2020-06-17_0742.mp3",
            downloadUrl = "https://upload.wikimedia.org/wikipedia/commons/2/24/Bourne_woods_Birdsong_and_rain_2020-06-17_0742.mp3",
            durationSeconds = 75,
            fileSizeBytes = 2_104_218L,
            isPopular = false
        ),

        // 7. صدای طبیعت
        TrackEntity(
            id = "nature_forest_brook",
            title = "جویبار آرام در دل طبیعت",
            categoryId = "nature_sounds",
            artist = "CC BY-SA 3.0 • Wikimedia Commons",
            coverUrl = "",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/8/88/Brook.ogg",
            downloadUrl = "https://upload.wikimedia.org/wikipedia/commons/8/88/Brook.ogg",
            durationSeconds = 1551,
            fileSizeBytes = 20_615_537L,
            isPopular = false
        ),
        TrackEntity(
            id = "nature_morning_ambience",
            title = "طبیعت آرام پس از باران",
            categoryId = "nature_sounds",
            artist = "SeventhSamurai • Archive.org",
            coverUrl = "",
            streamUrl = "https://archive.org/download/soundica-fs-790352-seaside-morning-post-rain-ambience-hamba/790352__seventhsamurai__seaside-morning-post-rain-ambience-hambantota-sri-lanka.mp3",
            downloadUrl = "https://archive.org/download/soundica-fs-790352-seaside-morning-post-rain-ambience-hamba/790352__seventhsamurai__seaside-morning-post-rain-ambience-hambantota-sri-lanka.mp3",
            durationSeconds = 181,
            fileSizeBytes = 4_117_403L,
            isPopular = false
        ),

        // 8. صدای دریا و امواج
        TrackEntity(
            id = "ocean_night_waves",
            title = "امواج آرام شبانه دریا",
            categoryId = "ocean_waves",
            artist = "Koops • Archive.org",
            coverUrl = "",
            streamUrl = "https://archive.org/download/soundica-fs-586116-ocean-waves-loop-night/586116__koops__ocean-waves-loop-night.mp3",
            downloadUrl = "https://archive.org/download/soundica-fs-586116-ocean-waves-loop-night/586116__koops__ocean-waves-loop-night.mp3",
            durationSeconds = 61,
            fileSizeBytes = 1_246_698L,
            isPopular = true
        ),
        TrackEntity(
            id = "ocean_white_beach",
            title = "ساحل آرام و موج‌های ملایم",
            categoryId = "ocean_waves",
            artist = "ثبت طبیعی • Archive.org",
            coverUrl = "",
            streamUrl = "https://archive.org/download/soundica-fs-829444-250730-055349-ph-ocean-waves-at-white-beach/829444.mp3",
            downloadUrl = "https://archive.org/download/soundica-fs-829444-250730-055349-ph-ocean-waves-at-white-beach/829444.mp3",
            durationSeconds = 477,
            fileSizeBytes = 10_967_856L,
            isPopular = false
        ),

        // 9. صدای باد و جنگل
        TrackEntity(
            id = "wind_forest_serenity",
            title = "آرامش در میان درختان جنگل",
            categoryId = "wind_forest",
            artist = "Archive.org • مجوز آزاد",
            coverUrl = "",
            streamUrl = "https://archive.org/download/serenity-in-the-forest/Serenity%20in%20the%20Forest.mp3",
            downloadUrl = "https://archive.org/download/serenity-in-the-forest/Serenity%20in%20the%20Forest.mp3",
            durationSeconds = 240,
            fileSizeBytes = 5_761_197L,
            isPopular = false
        ),
        TrackEntity(
            id = "wind_tall_forest",
            title = "نسیم ملایم در جنگل بلند",
            categoryId = "wind_forest",
            artist = "Sounds of Nature • Archive.org",
            coverUrl = "",
            streamUrl = "https://archive.org/download/SoundsOfNatureTallForest/soundsofnaturetallforest.mp3",
            downloadUrl = "https://archive.org/download/SoundsOfNatureTallForest/soundsofnaturetallforest.mp3",
            durationSeconds = 179,
            fileSizeBytes = 3_238_195L,
            isPopular = false
        ),

        // 10. صدای ضربان قلب مادر
        TrackEntity(
            id = "heartbeat_mother",
            title = "صدای آرام‌بخش ضربان قلب مادر",
            categoryId = "mother_heartbeat",
            artist = "CC BY 3.0 • Wikimedia Commons",
            coverUrl = "",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/7/75/Heartbeat.ogg",
            downloadUrl = "https://upload.wikimedia.org/wikipedia/commons/7/75/Heartbeat.ogg",
            durationSeconds = 21,
            fileSizeBytes = 199_816L,
            isPopular = true
        ),
        TrackEntity(
            id = "heartbeat_warm_womb",
            title = "آوای ملایم و گرم دوران جنینی",
            categoryId = "mother_heartbeat",
            artist = "Chuck Berglund • Archive.org",
            coverUrl = "",
            streamUrl = "https://archive.org/download/WhiteBrownNoise/BrownNoise.mp3",
            downloadUrl = "https://archive.org/download/WhiteBrownNoise/BrownNoise.mp3",
            durationSeconds = 457,
            fileSizeBytes = 7_321_318L,
            isPopular = false
        ),

        // 11. صدای سفید (White Noise)
        TrackEntity(
            id = "white_noise_pure",
            title = "صدای سفید خالص برای آرام‌کردن کولیک",
            categoryId = "white_noise",
            artist = "مالکیت عمومی • Wikimedia Commons",
            coverUrl = "",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/a/aa/White_noise.ogg",
            downloadUrl = "https://upload.wikimedia.org/wikipedia/commons/a/aa/White_noise.ogg",
            durationSeconds = 10,
            fileSizeBytes = 201_371L,
            isPopular = true
        ),
        TrackEntity(
            id = "white_noise_pink",
            title = "نویز صورتی ملایم (Pink Noise)",
            categoryId = "white_noise",
            artist = "CC BY-SA 3.0 • Wikimedia Commons",
            coverUrl = "",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/6/6c/Pink_noise.ogg",
            downloadUrl = "https://upload.wikimedia.org/wikipedia/commons/6/6c/Pink_noise.ogg",
            durationSeconds = 10,
            fileSizeBytes = 161_738L,
            isPopular = false
        ),

        // 12. صدای فن و پنکه
        TrackEntity(
            id = "fan_steady_room",
            title = "صدای یکنواخت پنکه اتاق (۱۰ دقیقه)",
            categoryId = "fan_sounds",
            artist = "Archive.org • مجوز آزاد",
            coverUrl = "",
            streamUrl = "https://archive.org/download/19-fan-10min/19-Fan-10min.mp3",
            downloadUrl = "https://archive.org/download/19-fan-10min/19-Fan-10min.mp3",
            durationSeconds = 638,
            fileSizeBytes = 10_210_992L,
            isPopular = false
        ),

        // 13. موسیقی مخصوص خواب عمیق
        TrackEntity(
            id = "deep_sleep_grace",
            title = "ملودی بی‌کلام آرامش خواب عمیق",
            categoryId = "deep_sleep_music",
            artist = "Throne Room • Archive.org",
            coverUrl = "",
            streamUrl = "https://archive.org/download/music-collection-from-west-to-east-2016/099%20Throne%20Room%20Company%20-%20Grace%20%28instr%29.mp3",
            downloadUrl = "https://archive.org/download/music-collection-from-west-to-east-2016/099%20Throne%20Room%20Company%20-%20Grace%20%28instr%29.mp3",
            durationSeconds = 221,
            fileSizeBytes = 9_015_877L,
            isPopular = true
        ),
        TrackEntity(
            id = "deep_sleep_night_wind",
            title = "نسیم آرام خواب عمیق شبانه",
            categoryId = "deep_sleep_music",
            artist = "Aonescape • Jamendo / Archive.org",
            coverUrl = "",
            streamUrl = "https://archive.org/download/jamendo-635082/01-2321198-Aonescape-Wind.mp3",
            downloadUrl = "https://archive.org/download/jamendo-635082/01-2321198-Aonescape-Wind.mp3",
            durationSeconds = 98,
            fileSizeBytes = 2_367_403L,
            isPopular = false
        )
    )

    val defaultUserSettings = UserSettingsEntity(
        id = UserSettingsEntity.SINGLETON_ID
    )
}
