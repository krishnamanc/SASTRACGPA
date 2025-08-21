package com.krish.kkmanc.cgpacalc.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.krish.kkmanc.cgpacalc.data.model.Semester
import com.krish.kkmanc.cgpacalc.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sba_data")

class PreferencesRepository(private val context: Context) {

    companion object {
        private val THEME_MODE_KEY = intPreferencesKey("theme_mode")
        private val NUMBER_OF_SEMESTERS_KEY = intPreferencesKey("number_of_semesters")
        private val CURRENT_CGPA_KEY = doublePreferencesKey("current_cgpa")
        private val CURRENT_CREDITS_KEY = intPreferencesKey("current_credits")
        private val WELCOME_MESSAGE_SHOWN_KEY = booleanPreferencesKey("welcome_message_shown")

        // Keys for semester data (up to 10 semesters)
        private fun getSemesterCreditsKey(semesterIndex: Int) = intPreferencesKey("semester_${semesterIndex}_credits")
        private fun getSemesterSgpaKey(semesterIndex: Int) = doublePreferencesKey("semester_${semesterIndex}_sgpa")
    }

    // Theme preferences
    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { preferences ->
        ThemeMode.fromValue(preferences[THEME_MODE_KEY] ?: ThemeMode.SYSTEM.value)
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        context.dataStore.edit { preferences ->
            preferences[THEME_MODE_KEY] = themeMode.value
        }
    }

    // Semester data
    val numberOfSemesters: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[NUMBER_OF_SEMESTERS_KEY] ?: 0
    }

    val currentCgpa: Flow<Double> = context.dataStore.data.map { preferences ->
        preferences[CURRENT_CGPA_KEY] ?: 0.0
    }

    val currentCredits: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[CURRENT_CREDITS_KEY] ?: 0
    }

    suspend fun saveSemesterData(semesters: List<Semester>) {
        context.dataStore.edit { preferences ->
            preferences[NUMBER_OF_SEMESTERS_KEY] = semesters.size

            // Clear existing semester data
            for (i in 0 until 10) {
                preferences.remove(getSemesterCreditsKey(i))
                preferences.remove(getSemesterSgpaKey(i))
            }

            // Save new semester data
            semesters.forEachIndexed { index, semester ->
                preferences[getSemesterCreditsKey(index)] = semester.credits
                preferences[getSemesterSgpaKey(index)] = semester.sgpa
            }

            // Calculate and save CGPA
            if (semesters.isNotEmpty()) {
                val totalGradePoints = semesters.sumOf { it.getTotalGradePoints() }
                val totalCredits = semesters.sumOf { it.credits }
                val cgpa = if (totalCredits > 0) totalGradePoints / totalCredits else 0.0

                preferences[CURRENT_CGPA_KEY] = cgpa
                preferences[CURRENT_CREDITS_KEY] = totalCredits
            }
        }
    }

    fun getSemesters(): Flow<List<Semester>> = context.dataStore.data.map { preferences ->
        val numberOfSems = preferences[NUMBER_OF_SEMESTERS_KEY] ?: 0
        val semesters = mutableListOf<Semester>()

        for (i in 0 until numberOfSems) {
            val credits = preferences[getSemesterCreditsKey(i)] ?: 0
            val sgpa = preferences[getSemesterSgpaKey(i)] ?: 0.0

            if (credits > 0 && sgpa > 0) {
                semesters.add(Semester(i + 1, credits, sgpa))
            }
        }

        semesters
    }

    suspend fun clearAllData() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    val welcomeMessageShown: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[WELCOME_MESSAGE_SHOWN_KEY] ?: false
    }

    suspend fun setWelcomeMessageShown(shown: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[WELCOME_MESSAGE_SHOWN_KEY] = shown
        }
    }
}