package com.dsh.shiguang.apps.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.dsh.shiguang.apps.data.ShiguangStore
import com.dsh.shiguang.apps.domain.AppSettings
import com.dsh.shiguang.apps.domain.CustomFest
import com.dsh.shiguang.apps.domain.ImportOutcome
import com.dsh.shiguang.apps.domain.Person
import com.dsh.shiguang.apps.domain.ShiguangDb
import com.dsh.shiguang.apps.domain.clampLead
import com.dsh.shiguang.apps.domain.importBackupJson
import com.dsh.shiguang.apps.domain.sanitizeOff
import com.dsh.shiguang.apps.widget.WidgetUpdater
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow

class MainViewModel(app: Application) : AndroidViewModel(app) {

    val store: ShiguangStore = ShiguangStore.get(app)
    val db: StateFlow<ShiguangDb> = store.db
    val storageOk: StateFlow<Boolean> = store.storageOk

    private val _toasts = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val toasts: SharedFlow<String> = _toasts.asSharedFlow()

    fun toast(msg: String) {
        _toasts.tryEmit(msg)
    }

    private fun mutate(block: (ShiguangDb) -> ShiguangDb) {
        store.update(block)
        WidgetUpdater.refreshAll(getApplication())
    }

    fun savePerson(p: Person) {
        val exists = db.value.people.any { it.id == p.id }
        mutate { cur ->
            if (exists) cur.copy(people = cur.people.map { if (it.id == p.id) p else it })
            else cur.copy(people = cur.people + p)
        }
        toast(if (exists) "已保存" else "已添加")
    }

    fun deletePerson(id: String) {
        mutate { cur -> cur.copy(people = cur.people.filterNot { it.id == id }) }
        toast("已删除")
    }

    fun saveCustom(c: CustomFest) {
        val exists = db.value.customs.any { it.id == c.id }
        mutate { cur ->
            if (exists) cur.copy(customs = cur.customs.map { if (it.id == c.id) c else it })
            else cur.copy(customs = cur.customs + c)
        }
        toast(if (exists) "已保存" else "已添加")
    }

    fun deleteCustom(id: String) {
        mutate { cur -> cur.copy(customs = cur.customs.filterNot { it.id == id }) }
        toast("已删除")
    }

    fun setLead(lead: Int) {
        mutate { cur -> cur.copy(settings = cur.settings.copy(lead = lead.coerceIn(0, 365))) }
        toast("已设置")
    }

    fun toggleBuiltinFest(id: String) {
        mutate { cur ->
            val off = cur.settings.off
            val nextOff = if (id in off) off - id else off + id
            cur.copy(settings = cur.settings.copy(off = nextOff))
        }
    }

    fun wipeAll() {
        mutate { ShiguangDb.default() }
        toast("已清空")
    }

    fun importJson(raw: String, merge: Boolean): Boolean {
        return when (val r = importBackupJson(db.value, raw, merge)) {
            is ImportOutcome.Error -> {
                toast(r.message)
                false
            }
            is ImportOutcome.Ok -> {
                mutate { r.db }
                toast("导入完成：${r.peopleCount} 条生日、${r.customsCount} 个节日")
                true
            }
        }
    }

    fun addParsedPeople(list: List<Person>) {
        if (list.isEmpty()) return
        mutate { cur -> cur.copy(people = cur.people + list) }
        toast("加入了 ${list.size} 条")
    }

    fun refreshWidgetsNow() {
        WidgetUpdater.refreshAll(getApplication())
    }
}
