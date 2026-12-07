package vn.fithome.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "fithome")
private val TOKEN = stringPreferencesKey("token")

/** Lưu token đăng nhập. Giữ thêm bản trong bộ nhớ để interceptor đọc nhanh. */
class TokenStore(private val context: Context) {
    @Volatile
    var cached: String? = null
        private set

    suspend fun load(): String? {
        cached = context.dataStore.data.map { it[TOKEN] }.first()
        return cached
    }

    suspend fun save(token: String) {
        cached = token
        context.dataStore.edit { it[TOKEN] = token }
    }

    suspend fun clear() {
        cached = null
        context.dataStore.edit { it.remove(TOKEN) }
    }
}
