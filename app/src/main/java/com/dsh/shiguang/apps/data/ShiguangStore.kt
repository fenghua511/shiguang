package com.dsh.shiguang.apps.data

import android.content.Context
import android.content.SharedPreferences
import com.dsh.shiguang.apps.domain.ShiguangDb
import com.dsh.shiguang.apps.domain.loadDbFromJson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 原生数据仓库：所有数据只存本机 SharedPreferences（JSON 格式与旧备份完全兼容）。
 * 小组件与界面读同一份数据，不再需要 dday.txt / SharedPreferences("oa") 多份文件同步。
 */
class ShiguangStore private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _db = MutableStateFlow(loadDbFromJson(prefs.getString(KEY_DB_JSON, null)))
    val db: StateFlow<ShiguangDb> = _db.asStateFlow()

    private val _storageOk = MutableStateFlow(true)
    val storageOk: StateFlow<Boolean> = _storageOk.asStateFlow()

    val current: ShiguangDb get() = _db.value

    @Synchronized
    fun update(transform: (ShiguangDb) -> ShiguangDb) {
        val next = transform(_db.value)
        val ok = prefs.edit()
            .putString(KEY_DB_JSON, next.toJson(indent = 0))
            .putBoolean(KEY_NATIVE_SAVED, true)
            .commit()
        _storageOk.value = ok
        _db.value = next
    }

    /** 旧 WebView localStorage 迁移：仅在原生库尚未被用户改动过时写入。 */
    @Synchronized
    fun importLegacyIfNeeded(legacyRaw: String?): Boolean {
        if (legacyRaw.isNullOrBlank()) return false
        if (prefs.getBoolean(KEY_NATIVE_SAVED, false)) return false
        val migrated = loadDbFromJson(legacyRaw)
        if (migrated.people.isEmpty() && migrated.customs.isEmpty()) return false
        val ok = prefs.edit()
            .putString(KEY_DB_JSON, migrated.toJson(indent = 0))
            .putBoolean(KEY_NATIVE_SAVED, true)
            .commit()
        if (ok) {
            _storageOk.value = true
            _db.value = migrated
        }
        return ok
    }

    fun shouldRunLegacyMigration(): Boolean = !prefs.getBoolean(KEY_LEGACY_MIGRATED, false)

    fun markLegacyMigrationDone() {
        prefs.edit().putBoolean(KEY_LEGACY_MIGRATED, true).apply()
    }

    companion object {
        private const val PREFS_NAME = "shiguang_native_store"
        private const val KEY_DB_JSON = "db_json"
        private const val KEY_NATIVE_SAVED = "native_saved"
        private const val KEY_LEGACY_MIGRATED = "legacy_migrated"

        @Volatile
        private var instance: ShiguangStore? = null

        fun get(context: Context): ShiguangStore =
            instance ?: synchronized(this) {
                instance ?: ShiguangStore(context).also { instance = it }
            }

        /** 供小组件在任意进程冷启动时直接读取最新快照（SharedPreferences 同进程内存共享，读取开销极低）。 */
        fun loadSnapshot(context: Context): ShiguangDb {
            val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return loadDbFromJson(sp.getString(KEY_DB_JSON, null))
        }
    }
}
