package com.clubdeportivoapp.data.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.clubdeportivoapp.data.local.entities.UsuarioEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.map
import javax.inject.Inject

private val Context.dataStore by preferencesDataStore("session")

data class LoggedInUser(val id: Long, val username: String, val role: String)

class SessionManager @Inject constructor(
    @ApplicationContext private val ctx: Context
) {
    private val K_ID = longPreferencesKey("user_id")
    private val K_USER = stringPreferencesKey("user_name")
    private val K_ROLE = stringPreferencesKey("user_role")

    val currentUser = ctx.dataStore.data.map { p ->
        val id = p[K_ID] ?: -1L
        val name = p[K_USER]
        val role = p[K_ROLE]
        if (id > 0 && name != null && role != null) LoggedInUser(id, name, role) else null
    }

    suspend fun setUser(u: UsuarioEntity?) {
        ctx.dataStore.edit { p ->
            if (u == null) {
                p.remove(K_ID); p.remove(K_USER); p.remove(K_ROLE)
            } else {
                p[K_ID] = u.id
                p[K_USER] = u.username
                p[K_ROLE] = u.role.name
            }
        }
    }
}
