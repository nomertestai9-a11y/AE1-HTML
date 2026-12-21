package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "koding_html_prefs")

class ProgressRepository(private val context: Context) {

    private object Keys {
        val COMPLETED_LESSONS = stringSetPreferencesKey("completed_lessons")
        val PLAYGROUND_DRAFT = stringPreferencesKey("playground_draft")
    }

    val completedLessonIds: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.COMPLETED_LESSONS] ?: emptySet()
    }

    val playgroundDraft: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.PLAYGROUND_DRAFT] ?: LearningContent.defaultPlaygroundCode
    }

    suspend fun markLessonCompleted(lessonId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_LESSONS] ?: emptySet()
            prefs[Keys.COMPLETED_LESSONS] = current + lessonId
        }
    }

    suspend fun savePlaygroundDraft(code: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PLAYGROUND_DRAFT] = code
        }
    }

    suspend fun resetAllProgress() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.COMPLETED_LESSONS)
        }
    }
}
