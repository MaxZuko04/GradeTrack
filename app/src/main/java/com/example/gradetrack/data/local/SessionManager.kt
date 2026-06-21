package com.example.gradetrack.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "session_prefs")

class SessionManager(private val context: Context) {
    companion object {
        val STUDENT_ID_KEY = intPreferencesKey("logged_in_student_id")
    }

    val studentIdFlow: Flow<Int?> = context.dataStore.data.map { preferences ->
        preferences[STUDENT_ID_KEY]
    }

    suspend fun saveStudentId(studentId: Int) {
        context.dataStore.edit { preferences ->
            preferences[STUDENT_ID_KEY] = studentId
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences.remove(STUDENT_ID_KEY)
        }
    }
}