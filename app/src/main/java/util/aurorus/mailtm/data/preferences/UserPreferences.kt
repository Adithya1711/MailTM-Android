// data/preferences/UserPreferences.kt
package util.aurorus.mailtm.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    companion object {
        val ACTIVE_ACCOUNT_ID = stringPreferencesKey("active_account_id")
    }

    val activeAccountId: Flow<String?> = dataStore.data.map { preferences ->
        preferences[ACTIVE_ACCOUNT_ID]
    }

    suspend fun setActiveAccountId(accountId: String) {
        dataStore.edit { preferences ->
            preferences[ACTIVE_ACCOUNT_ID] = accountId
        }
    }

    suspend fun clearActiveAccountId() {
        dataStore.edit { preferences ->
            preferences.remove(ACTIVE_ACCOUNT_ID)
        }
    }
}