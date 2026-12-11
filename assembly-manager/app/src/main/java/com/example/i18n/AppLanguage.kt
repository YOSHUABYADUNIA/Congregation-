package com.example.i18n

enum class AppLanguage(val code: String, val displayName: String, val flagLabel: String) {
    FR("fr", "Français", "FR"),
    EN("en", "English", "EN"),
    SW("sw", "Kiswahili", "SW");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: FR
    }
}
