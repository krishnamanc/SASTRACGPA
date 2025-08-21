package com.krish.kkmanc.cgpacalc.utils

import com.krish.kkmanc.cgpacalc.data.model.Semester
import com.krish.kkmanc.cgpacalc.data.model.Subject

object CalculationUtils {
    
    fun calculateSgpa(subjects: List<Subject>): Double {
        val validSubjects = subjects.filter { it.isValid() }
        if (validSubjects.isEmpty()) return 0.0
        
        val totalGradePoints = validSubjects.sumOf { it.getGradePoints() }
        val totalCredits = validSubjects.sumOf { it.credits }
        
        return if (totalCredits > 0) totalGradePoints / totalCredits else 0.0
    }
    
    fun calculateCgpa(semesters: List<Semester>): Double {
        val validSemesters = semesters.filter { it.isValid() }
        if (validSemesters.isEmpty()) return 0.0
        
        val totalGradePoints = validSemesters.sumOf { it.getTotalGradePoints() }
        val totalCredits = validSemesters.sumOf { it.credits }
        
        return if (totalCredits > 0) totalGradePoints / totalCredits else 0.0
    }
    
    fun calculateCgpaWithCurrentSemester(
        previousSemesters: List<Semester>,
        currentSubjects: List<Subject>
    ): Double {
        val currentSgpa = calculateSgpa(currentSubjects)
        val currentCredits = currentSubjects.filter { it.isValid() }.sumOf { it.credits }
        
        if (currentCredits == 0) return calculateCgpa(previousSemesters)
        
        val allSemesters = previousSemesters.toMutableList()
        allSemesters.add(Semester(previousSemesters.size + 1, currentCredits, currentSgpa))
        
        return calculateCgpa(allSemesters)
    }
    
    fun calculateRequiredSgpaForTarget(
        currentCgpa: Double,
        currentCredits: Int,
        nextSemesterCredits: Int,
        targetCgpa: Double
    ): Double {
        if (nextSemesterCredits <= 0) return 0.0
        
        val totalCreditsAfter = currentCredits + nextSemesterCredits
        val requiredTotalGradePoints = targetCgpa * totalCreditsAfter
        val currentTotalGradePoints = currentCgpa * currentCredits
        val requiredNextSemesterGradePoints = requiredTotalGradePoints - currentTotalGradePoints
        
        return requiredNextSemesterGradePoints / nextSemesterCredits
    }
    
    fun calculateRequiredAverageSgpaForTarget(
        currentCgpa: Double,
        currentCredits: Int,
        totalCredits: Int,
        targetCgpa: Double
    ): Double {
        val remainingCredits = totalCredits - currentCredits
        if (remainingCredits <= 0) return 0.0
        
        val requiredTotalGradePoints = targetCgpa * totalCredits
        val currentTotalGradePoints = currentCgpa * currentCredits
        val requiredRemainingGradePoints = requiredTotalGradePoints - currentTotalGradePoints
        
        return requiredRemainingGradePoints / remainingCredits
    }
    
    fun formatGpa(gpa: Double): String {
        return String.format("%.4f", gpa)
    }
}

