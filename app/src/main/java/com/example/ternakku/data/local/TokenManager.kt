package com.example.ternakku.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "auth")

class TokenManager(private val context: Context) {
    private val TOKEN = stringPreferencesKey("jwt")
    private val USERNAME = stringPreferencesKey("username")

    val token: Flow<String?> = context.dataStore.data.map { it[TOKEN] }
    val username: Flow<String?> = context.dataStore.data.map { it[USERNAME] }

    suspend fun save(token: String, username: String?) {
        context.dataStore.edit {
            it[TOKEN] = token
            if (username != null) it[USERNAME] = username
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
