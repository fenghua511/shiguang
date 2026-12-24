package com.dsh.shiguang.apps.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dsh.shiguang.apps.domain.Person
import com.dsh.shiguang.apps.domain.WEEK
import com.dsh.shiguang.apps.domain.lunarOfDate
import com.dsh.shiguang.apps.domain.todayDate
import com.dsh.shiguang.apps.ui.screens.BirthScreen
import com.dsh.shiguang.apps.ui.screens.FestivalScreen
import com.dsh.shiguang.apps.ui.screens.HomeScreen
import com.dsh.shiguang.apps.ui.screens.SettingsScreen
import com.dsh.shiguang.apps.ui.theme.SgIcons
import com.dsh.shiguang.apps.ui.theme.SgTheme
import com.dsh.shiguang.apps.ui.theme.ShiguangTheme
import kotlinx.coroutines.delay

@Composable
fun ShiguangRoot(
    vm: MainViewModel,
    sheet: Sheet?,
    onSheetChange: (Sheet?) -> Unit,
    importText: String,
    onImportTextChange: (String) -> Unit,
    onSaveBackupFile: (String) -> Unit,
    onPickBackupFile: () -> Unit,
    onSaveIcsFile: (String) -> Unit,
    onShareIcs: (String) -> Unit,
    onOpenIcsCalendar: (String) -> Unit
) {
    ShiguangTheme {
        val c = SgTheme.colors
        val context = LocalContext.current
        val db by vm.db.collectAsStateWithLifecycle()
        val storageOk by vm.storageOk.collectAsStateWithLifecycle()

        var curTab by rememberSaveable { mutableStateOf("home") }
        var today by remember { mutableStateOf(todayDate()) }

        LaunchedEffect(Unit) {
            vm.toasts.collect { msg ->
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        }

        LaunchedEffect(Unit) {
            while (true) {
                delay(30_000L)
                val now = todayDate()
                if (now != today) today = now
            }
        }

        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
            today = todayDate()
            vm.refreshWidgetsNow()
        }

        BackHandler(enabled = sheet == null && curTab != "home") { curTab = "home" }

        var deletePersonTarget by remember { mutableStateOf<Person?>(null) }
        var wipeStep by remember { mutableStateOf(0) }

        // 全局确认弹窗
        deletePersonTarget?.let { p ->
            ConfirmDialog(
                title = "删除生日记录",
                message = "删除「${p.name}」的生日记录？",
                confirmText = "删除",
                danger = true,
                onConfirm = { vm.deletePerson(p.id); deletePersonTarget = null },
                onDismiss = { deletePersonTarget = null }
            )
        }
        when (wipeStep) {
            1 -> ConfirmDialog(
                title = "清空全部数据",
                message = "清空全部生日和自定义节日？建议先导出备份。",
                confirmText = "继续",
                danger = true,
                onConfirm = { wipeStep = 2 },
                onDismiss = { wipeStep = 0 }
            )
            2 -> ConfirmDialog(
                title = "最后确认",
                message = "确定清空吗？无法恢复。",
                confirmText = "清空",
                danger = true,
                onConfirm = { vm.wipeAll(); wipeStep = 0 },
                onDismiss = { wipeStep = 0 }
            )
        }

        Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(c.bgTop, c.bgBottom)))) {
            // 顶部暖色环境光晕（复刻原液态玻璃背景）
            Box(
                modifier = Modifier.fillMaxWidth().height(300.dp).drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(c.glow, Color.Transparent),
                            center = Offset(size.width * 0.5f, -20f),
                            radius = size.width * 0.85f
                        ),
                        radius = size.width * 0.85f,
                        center = Offset(size.width * 0.5f, -20f)
                    )
                }
            )

            Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                // 顶栏
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("拾光", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp, color = c.ink)
                        Text("生日 · 节日", fontSize = 11.sp, color = c.sub, modifier = Modifier.padding(start = 7.dp, bottom = 2.dp))
                    }
                    Spacer(Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${today.month}月${today.day}日 ${WEEK[today.dayOfWeek]}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = c.ink)
                        Text(lunarOfDate(today), fontSize = 12.sp, color = c.sub)
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (curTab) {
                        "home" -> HomeScreen(
                            db = db, storageOk = storageOk, today = today,
                            onOpenEvent = { onSheetChange(Sheet.EventDetail(it)) },
                            onGoBirth = { curTab = "birth" },
                            onAddPerson = { onSheetChange(Sheet.PersonForm(null)) },
                            onImportText = { onSheetChange(Sheet.ImportText) }
                        )
                        "birth" -> BirthScreen(
                            db = db, today = today,
                            onAddPerson = { onSheetChange(Sheet.PersonForm(null)) },
                            onEditPerson = { onSheetChange(Sheet.PersonForm(it)) },
                            onRequestDeletePerson = { deletePersonTarget = it }
                        )
                        "fest" -> FestivalScreen(
                            db = db, today = today,
                            onAddCustom = { onSheetChange(Sheet.CustomForm(null)) },
                            onEditCustom = { onSheetChange(Sheet.CustomForm(it)) },
                            onOpenEvent = { onSheetChange(Sheet.EventDetail(it)) }
                        )
                        else -> SettingsScreen(
                            db = db, storageOk = storageOk,
                            onSetLead = { vm.setLead(it) },
                            onToggleFest = { vm.toggleBuiltinFest(it) },
                            onImportText = { onSheetChange(Sheet.ImportText) },
                            onExport = { onSheetChange(Sheet.Export) },
                            onImportJson = {
                                onImportTextChange("")
                                onSheetChange(Sheet.Import())
                            },
                            onWipe = { wipeStep = 1 },
                            onGenerateIcs = { onSheetChange(Sheet.IcsResult) }
                        )
                    }
                }
            }

            SgFloatingNavBar(
                selectedKey = curTab,
                onSelect = { curTab = it },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        SheetHost(
            sheet = sheet,
            db = db,
            today = today,
            vm = vm,
            importText = importText,
            onImportTextChange = onImportTextChange,
            onDismiss = { onSheetChange(null) },
            onChangeSheet = onSheetChange,
            onSaveBackupFile = onSaveBackupFile,
            onPickBackupFile = onPickBackupFile,
            onSaveIcsFile = onSaveIcsFile,
            onShareIcs = onShareIcs,
            onOpenIcsCalendar = onOpenIcsCalendar
        )
    }
}
