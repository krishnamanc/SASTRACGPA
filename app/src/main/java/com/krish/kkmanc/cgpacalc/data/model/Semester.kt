package com.krish.kkmanc.cgpacalc.data.model

data class Semester(
    val semesterNumber: Int,
    val credits: Int = 0,
    val sgpa: Double = 0.0
) {
    fun isValid(): Boolean {
        return credits > 0 && sgpa > 0.0 && sgpa <= 10.0
    }
    
    fun getTotalGradePoints(): Double {
        return credits * sgpa
    }
}

