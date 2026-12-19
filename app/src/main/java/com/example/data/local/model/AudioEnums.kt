package com.example.data.local.model

enum class DownloadStatus(val labelFa: String) {
    NOT_DOWNLOADED("آماده دانلود"),
    QUEUED("در صف دانلود"),
    DOWNLOADING("در حال دانلود"),
    PAUSED("متوقف‌شده"),
    DOWNLOADED("دانلودشده"),
    FAILED("خطا در دانلود")
}

enum class AudioQuality(val labelFa: String, val bitrateKbps: Int) {
    LOW("کم‌مصرف (۶۴ کیلوبیت)", 64),
    MEDIUM("متعادل (۱۲۸ کیلوبیت)", 128),
    HIGH("کیفیت بالا (۱۹۲ کیلوبیت)", 192)
}

enum class AppThemeMode(val labelFa: String) {
    LIGHT("روشن"),
    DARK("تاریک"),
    SYSTEM("هماهنگ با سیستم")
}

enum class RepeatPreference(val labelFa: String) {
    OFF("بدون تکرار"),
    ONE("تکرار یک آهنگ"),
    ALL("تکرار لیست پخش")
}
