package com.krish.kkmanc.cgpacalc.data.model

enum class ThemeMode(val value: Int, val displayName: String) {
    LIGHT(1, "Light"),
    DARK(2, "Dark"),
    SYSTEM(3, "System Default");

    companion object {
        fun fromValue(value: Int): ThemeMode {
            return values().find { it.value == value } ?: SYSTEM
        }
    }
}

