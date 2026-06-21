package com.zhouquan.jishiben.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * 用户偏好设置仓库 — 使用 Jetpack DataStore 持久化。
 *
 * 当前支持：
 * - 排序方式（按创建时间 / 按修改时间）
 * - 深色模式跟随系统 / 始终开启
 *
 * DataStore 替代了旧的 SharedPreferences，提供异步、类型安全的 API。
 */
class SettingsRepository(private val context: Context) {

    companion object {
        private val KEY_SORT_BY_CREATED = booleanPreferencesKey("sort_by_created")
        private val KEY_FORCE_DARK_MODE = booleanPreferencesKey("force_dark_mode")
    }

    /** 是否按创建时间排序（false = 按修改时间排序，默认） */
    val sortByCreated: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_SORT_BY_CREATED] ?: false
    }

    /** 是否强制深色模式 */
    val forceDarkMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_FORCE_DARK_MODE] ?: false
    }

    suspend fun setSortByCreated(value: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_SORT_BY_CREATED] = value
        }
    }

    suspend fun setForceDarkMode(value: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_FORCE_DARK_MODE] = value
        }
    }
}
