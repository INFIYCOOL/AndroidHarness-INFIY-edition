package com.androidharness.app.github

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.githubOauthStore by preferencesDataStore(name = "github_oauth")

/**
 * OAuth App client id for the device-code sign-in. It is public - it appears in every
 * authorization URL - so it lives in plain preferences instead of the key store.
 * Builds that bake one in keep using it unless the user overrides it here.
 */
class GitHubClientIdStore(private val context: Context) {
    private val key = stringPreferencesKey("client_id")

    val clientId: Flow<String> = context.githubOauthStore.data.map { it[key].orEmpty() }

    suspend fun current(): String = clientId.first()

    suspend fun set(value: String) {
        context.githubOauthStore.edit { it[key] = value.trim() }
    }
}
