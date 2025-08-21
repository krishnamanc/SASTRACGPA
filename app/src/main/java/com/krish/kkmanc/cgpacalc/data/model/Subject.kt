package com.krish.kkmanc.cgpacalc.data.model

data class Subject(
    val credits: Int = 0,
    val grade: Grade? = null
) {
    fun isValid(): Boolean {
        return credits > 0 && grade != null
    }
    
    fun getGradePoints(): Double {
        return if (isValid()) {
            credits * (grade?.points?.toDouble() ?: 0.0)
        } else {
            0.0
        }
    }
}

