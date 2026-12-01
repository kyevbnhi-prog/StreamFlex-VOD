package com.example.localization

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val isRtl: Boolean
) {
    EN(code = "en", nativeLabel = "English", isRtl = false),
    FR(code = "fr", nativeLabel = "Français", isRtl = false),
    AR(code = "ar", nativeLabel = "العربية", isRtl = true);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}
