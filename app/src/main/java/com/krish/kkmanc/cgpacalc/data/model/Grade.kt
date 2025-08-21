package com.krish.kkmanc.cgpacalc.data.model

enum class Grade(val displayName: String, val points: Int) {
    S("S", 10),
    A_PLUS("A+", 9),
    A("A", 8),
    B("B", 7),
    C("C", 6),
    D("D", 5),
    F("F", 2);

    companion object {
        fun fromString(grade: String): Grade? {
            return values().find { it.displayName == grade }
        }
        
        fun getAllGrades(): List<String> {
            return values().map { it.displayName }
        }
    }
}

