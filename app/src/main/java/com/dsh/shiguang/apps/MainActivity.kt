package com.dsh.shiguang.apps

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.dsh.shiguang.apps.data.LegacyWebViewMigrator
import com.dsh.shiguang.apps.data.ShiguangStore
import com.dsh.shiguang.apps.ui.MainViewModel
import com.dsh.shiguang.apps.ui.Sheet
import com.dsh.shiguang.apps.ui.ShiguangRoot
import com.dsh.shiguang.apps.widget.WidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val sheetState = mutableStateOf<Sheet?>(null)
    private val importTextState = mutableStateOf("")
    private var pendingSaveText: String = ""

    private val createBackupLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) writeUriAndToast(uri, pendingSaveText, "备份文件已保存") else Unit
    }

    private val createIcsLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/calendar")
    ) { uri: Uri? ->
        if (uri != null) writeUriAndToast(uri, pendingSaveText, "日历文件已保存") else Unit
    }

    private val openBackupLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) readBackupFromUri(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val store = ShiguangStore.get(applicationContext)
        LegacyWebViewMigrator.migrateIfNeeded(applicationContext, store) { imported ->
            if (imported) {
                runOnUiThread {
                    Toast.makeText(this, "已从旧版网页版自动迁移数据", Toast.LENGTH_LONG).show()
                }
            }
        }
        WidgetUpdater.scheduleNextMidnight(applicationContext)

        setContent {
            val vm: MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
            ShiguangRoot(
                vm = vm,
                sheet = sheetState.value,
                onSheetChange = { sheetState.value = it },
                importText = importTextState.value,
                onImportTextChange = { importTextState.value = it },
                onSaveBackupFile = { txt ->
                    pendingSaveText = txt
                    val stamp = SimpleDateFormat("yyyyMMdd", Locale.ROOT).format(Date())
                    try {
                        createBackupLauncher.launch("拾光备份-$stamp.json")
                    } catch (_: Exception) {
                        toast("无法打开文件保存器，请用复制备份")
                    }
                },
                onPickBackupFile = {
                    try {
                        openBackupLauncher.launch(arrayOf("*/*"))
                    } catch (_: Exception) {
                        toast("无法打开文件选择器")
                    }
                },
                onSaveIcsFile = { ics ->
                    pendingSaveText = ics
                    try {
                        createIcsLauncher.launch("拾光节日.ics")
                    } catch (_: Exception) {
                        toast("无法打开文件保存器，请用分享或复制")
                    }
                },
                onShareIcs = { ics -> shareIcs(ics) },
                onOpenIcsCalendar = { ics -> openIcsInCalendar(ics) }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        WidgetUpdater.scheduleNextMidnight(applicationContext)
    }

    private fun writeUriAndToast(uri: Uri, content: String, okMsg: String) {
        lifecycleScope.launch {
            val ok = withContext(Dispatchers.IO) {
                try {
                    // "wt" 明确截断旧内容，避免部分 DocumentsProvider 残留旧尾巴
                    contentResolver.openOutputStream(uri, "wt")?.use { out ->
                        out.write(content.toByteArray(Charsets.UTF_8))
                        out.flush()
                        true
                    } ?: false
                } catch (_: Exception) {
                    false
                }
            }
            toast(if (ok) okMsg else "保存失败，请重试")
        }
    }

    private fun readBackupFromUri(uri: Uri) {
        lifecycleScope.launch {
            val content = withContext(Dispatchers.IO) {
                try {
                    contentResolver.openInputStream(uri)?.use { input ->
                        val bytes = input.readBytes()
                        if (bytes.size > 8 * 1024 * 1024) null
                        else String(bytes, Charsets.UTF_8)
                    }
                } catch (_: Exception) {
                    null
                }
            }
            if (content != null) {
                importTextState.value = content
                sheetState.value = Sheet.Import()
                toast("已读入文件内容，请确认后导入")
            } else {
                toast("文件太大或无法读取")
            }
        }
    }

    private fun writeSharedIcs(ics: String): Uri {
        val dir = File(cacheDir, "shared").apply { mkdirs() }
        val file = File(dir, "拾光节日.ics")
        file.writeText(ics, Charsets.UTF_8)
        return FileProvider.getUriForFile(this, "com.dsh.shiguang.apps.fileprovider", file)
    }

    private fun shareIcs(ics: String) {
        lifecycleScope.launch {
            val uri = withContext(Dispatchers.IO) {
                try { writeSharedIcs(ics) } catch (_: Exception) { null }
            }
            if (uri == null) {
                toast("生成分享文件失败")
                return@launch
            }
            try {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/calendar"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(Intent.createChooser(send, "分享日历文件"))
            } catch (_: Exception) {
                toast("没有可分享的应用，请用「保存到文件」")
            }
        }
    }

    private fun openIcsInCalendar(ics: String) {
        lifecycleScope.launch {
            val uri = withContext(Dispatchers.IO) {
                try { writeSharedIcs(ics) } catch (_: Exception) { null }
            }
            if (uri == null) {
                toast("生成日历文件失败")
                return@launch
            }
            try {
                val view = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "text/calendar")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(view)
            } catch (_: Exception) {
                toast("没有直接打开 .ics 的应用，请用「保存到文件」后在文件管理里导入")
            }
        }
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
