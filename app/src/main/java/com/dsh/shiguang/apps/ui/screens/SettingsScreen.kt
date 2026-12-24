package com.dsh.shiguang.apps.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dsh.shiguang.apps.domain.BUILTIN
import com.dsh.shiguang.apps.domain.ShiguangDb
import com.dsh.shiguang.apps.domain.safeEmoji
import com.dsh.shiguang.apps.ui.BtnKind
import com.dsh.shiguang.apps.ui.HintText
import com.dsh.shiguang.apps.ui.KvRow
import com.dsh.shiguang.apps.ui.SgButton
import com.dsh.shiguang.apps.ui.SgCard
import com.dsh.shiguang.apps.ui.SgChip
import com.dsh.shiguang.apps.ui.SectionHeader
import com.dsh.shiguang.apps.ui.StaggerBox
import com.dsh.shiguang.apps.ui.rememberStaggerDone
import com.dsh.shiguang.apps.ui.theme.SgTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    db: ShiguangDb,
    storageOk: Boolean,
    onSetLead: (Int) -> Unit,
    onToggleFest: (String) -> Unit,
    onImportText: () -> Unit,
    onExport: () -> Unit,
    onImportJson: () -> Unit,
    onWipe: () -> Unit,
    onGenerateIcs: () -> Unit
) {
    val c = SgTheme.colors
    val ctx = LocalContext.current
    val version = remember {
        runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: "3.0"
    }
    val lead = db.settings.lead
    val done = rememberStaggerDone()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 112.dp)
    ) {
        item(key = "leadSec") {
            StaggerBox(index = 0, done = done) {
            androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxWidth()) {
            SectionHeader("提醒辅助")
            SgCard {
                Text("提前多少天开始把日子标红", fontSize = 13.5.sp, color = c.ink, modifier = Modifier.padding(bottom = 9.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf(0, 3, 7, 14, 30).forEach { d ->
                        SgChip(if (d == 0) "不标红" else "$d 天", selected = lead == d, onClick = { onSetLead(d) })
                    }
                }
                HintText("真正的到点提醒：用下面「写进手机日历」，导入后每年都会响。", modifier = Modifier.padding(top = 10.dp))
            }
            }
            }
        }

        item(key = "festSec") {
            StaggerBox(index = 1, done = done) {
            androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxWidth()) {
            SectionHeader("显示哪些节日")
            SgCard {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    for (f in BUILTIN) {
                        SgChip("${safeEmoji(f.emoji)} ${f.name}", selected = f.id !in db.settings.off, onClick = { onToggleFest(f.id) })
                    }
                }
            }
            }
            }
        }

        item(key = "dataSec") {
            StaggerBox(index = 2, done = done) {
            androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxWidth()) {
            SectionHeader("数据")
            SgCard {
                KvRow("生日", "${db.people.size} 位")
                KvRow("自定义节日", "${db.customs.size} 个")
                KvRow("本地保存", if (storageOk) "正常" else "不可用", if (storageOk) c.ok else c.danger)
                Spacer(Modifier.height(12.dp))
                SgButton("从文字批量添加（粘贴出生表）", onClick = onImportText, modifier = Modifier.fillMaxWidth(), kind = BtnKind.Ghost)
                Spacer(Modifier.height(8.dp))
                SgButton("导出备份", onClick = onExport, modifier = Modifier.fillMaxWidth(), kind = BtnKind.Outline)
                Spacer(Modifier.height(8.dp))
                SgButton("导入备份", onClick = onImportJson, modifier = Modifier.fillMaxWidth(), kind = BtnKind.Outline)
                Spacer(Modifier.height(8.dp))
                SgButton("清空全部数据", onClick = onWipe, modifier = Modifier.fillMaxWidth(), kind = BtnKind.DangerOutline)
            }
            }
            }
        }

        item(key = "icsSec") {
            StaggerBox(index = 3, done = done) {
            androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxWidth()) {
            SectionHeader("写进手机日历（真正到点提醒）")
            SgCard {
                Text("生成「拾光节日.ics」，可直接保存到文件、分享或用日历应用打开导入，未来 10 年每年都会提醒。", fontSize = 13.5.sp, lineHeight = 20.sp, color = c.ink)
                Spacer(Modifier.height(10.dp))
                SgButton("生成日历文件", onClick = onGenerateIcs, modifier = Modifier.fillMaxWidth())
                HintText("农历节日按真实公历日期逐年写入，不会错位。", modifier = Modifier.padding(top = 8.dp))
            }
            }
            }
        }

        item(key = "aboutSec") {
            StaggerBox(index = 4, done = done) {
            androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxWidth()) {
            SectionHeader("关于")
            SgCard {
                KvRow("应用名", "拾光")
                KvRow("版本", "$version（原生 Kotlin 版）")
                KvRow("农历支持", "1900–2100")
                HintText("数据只存在这台手机里，不上传。卸载或清理 App 数据会丢，记得偶尔「导出备份」。", modifier = Modifier.padding(top = 8.dp))
            }
            }
            }
        }
    }
}
