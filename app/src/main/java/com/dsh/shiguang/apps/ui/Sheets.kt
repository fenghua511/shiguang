package com.dsh.shiguang.apps.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dsh.shiguang.apps.domain.CustomFest
import com.dsh.shiguang.apps.domain.DateInfo
import com.dsh.shiguang.apps.domain.Person
import com.dsh.shiguang.apps.domain.RELS
import com.dsh.shiguang.apps.domain.ShiguangDb
import com.dsh.shiguang.apps.domain.WEEK
import com.dsh.shiguang.apps.domain.ageText
import com.dsh.shiguang.apps.domain.birthSubText
import com.dsh.shiguang.apps.domain.buildEvents
import com.dsh.shiguang.apps.domain.buildICS
import com.dsh.shiguang.apps.domain.dayDiff
import com.dsh.shiguang.apps.domain.fmtYMD
import com.dsh.shiguang.apps.domain.leftText
import com.dsh.shiguang.apps.domain.lunarOfDate
import com.dsh.shiguang.apps.domain.parsePeopleText
import com.dsh.shiguang.apps.domain.solarMonthDays
import com.dsh.shiguang.apps.domain.validateCustomForm
import com.dsh.shiguang.apps.domain.validatePersonForm
import com.dsh.shiguang.apps.ui.theme.SgTheme

sealed class Sheet {
    data class PersonForm(val personId: String?) : Sheet()
    data class CustomForm(val customId: String?) : Sheet()
    data class EventDetail(val key: String) : Sheet()
    data object Export : Sheet()
    data class Import(val prefillKey: Int = 0) : Sheet()
    data object ImportText : Sheet()
    data class ImportPreview(val list: List<Person>) : Sheet()
    data object IcsResult : Sheet()
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    danger: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val c = SgTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, color = c.ink) },
        text = { Text(message, color = c.sub) },
        containerColor = c.card,
        shape = RoundedCornerShape(20.dp),
        confirmButton = {
            Text(
                confirmText,
                color = if (danger) c.danger else c.pri,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.clickable(onClick = onConfirm).padding(horizontal = 12.dp, vertical = 8.dp)
            )
        },
        dismissButton = {
            Text(
                "取消",
                color = c.sub,
                fontSize = 14.sp,
                modifier = Modifier.clickable(onClick = onDismiss).padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheetHost(
    sheet: Sheet?,
    db: ShiguangDb,
    today: DateInfo,
    vm: MainViewModel,
    importText: String,
    onImportTextChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onChangeSheet: (Sheet?) -> Unit,
    onSaveBackupFile: (String) -> Unit,
    onPickBackupFile: () -> Unit,
    onSaveIcsFile: (String) -> Unit,
    onShareIcs: (String) -> Unit,
    onOpenIcsCalendar: (String) -> Unit
) {
    val current = sheet ?: return
    val c = SgTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = c.card,
        contentColor = c.ink,
        tonalElevation = 0.dp,
        scrimColor = androidx.compose.ui.graphics.Color(0x611E140F),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        dragHandle = {
            Box(
                modifier = Modifier.padding(top = 10.dp, bottom = 6.dp)
                    .size(width = 38.dp, height = 4.dp)
                    .background(c.line, RoundedCornerShape(2.dp))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 20.dp)
        ) {
            key(current) {
                when (val s = current) {
                    is Sheet.PersonForm -> PersonFormSheet(s, db, today, vm, onDismiss)
                    is Sheet.CustomForm -> CustomFormSheet(s, db, vm, onDismiss)
                    is Sheet.EventDetail -> EventDetailSheet(s, db, today, onDismiss, onChangeSheet)
                    is Sheet.Export -> ExportSheet(db, vm, onDismiss, onSaveBackupFile)
                    is Sheet.Import -> ImportSheet(importText, onImportTextChange, vm, onDismiss, onPickBackupFile)
                    is Sheet.ImportText -> ImportTextSheet(vm, onDismiss, onChangeSheet)
                    is Sheet.ImportPreview -> ImportPreviewSheet(s, vm, onDismiss)
                    is Sheet.IcsResult -> IcsResultSheet(db, today, vm, onDismiss, onSaveIcsFile, onShareIcs, onOpenIcsCalendar)
                }
            }
        }
    }
}

@Composable
private fun SheetTitle(title: String, sub: String? = null) {
    val c = SgTheme.colors
    Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = c.ink)
    if (!sub.isNullOrEmpty()) {
        Text(sub, fontSize = 12.5.sp, color = c.sub, modifier = Modifier.padding(top = 4.dp, bottom = 2.dp))
    }
}

@Composable
private fun SheetScroll(content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), content = content)
}

@Composable
private fun SheetTextArea(
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    readOnly: Boolean = false,
    mono: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        readOnly = readOnly,
        singleLine = false,
        textStyle = TextStyle(
            fontSize = if (mono) 11.sp else 13.sp,
            fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
            color = SgTheme.colors.ink,
            lineHeight = 18.sp
        ),
        placeholder = { Text(placeholder, fontSize = 12.5.sp, color = SgTheme.colors.sub) },
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun SheetInput(
    value: String,
    onChange: (String) -> Unit,
    placeholder: String = "",
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        singleLine = singleLine,
        textStyle = TextStyle(fontSize = 14.sp, color = SgTheme.colors.ink),
        placeholder = { Text(placeholder, fontSize = 13.sp, color = SgTheme.colors.sub) },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun Segmented(options: List<Choice<String>>, selected: String, onSelect: (String) -> Unit) {
    val c = SgTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().background(c.soft, RoundedCornerShape(12.dp)).padding(3.dp)
    ) {
        for (opt in options) {
            val on = opt.value == selected
            Surface(
                onClick = { onSelect(opt.value) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(9.dp),
                color = if (on) c.card else androidx.compose.ui.graphics.Color.Transparent
            ) {
                Text(
                    opt.label,
                    modifier = Modifier.padding(vertical = 8.dp),
                    fontSize = 13.5.sp,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                    color = if (on) c.pri else c.sub,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PersonFormSheet(
    s: Sheet.PersonForm,
    db: ShiguangDb,
    today: DateInfo,
    vm: MainViewModel,
    onDismiss: () -> Unit
) {
    val existing = remember(s.personId) { db.people.firstOrNull { it.id == s.personId } }
    val isNew = existing == null
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var rel by remember { mutableStateOf(existing?.rel ?: "") }
    var type by remember { mutableStateOf(if (existing?.type == "lunar") "lunar" else "solar") }
    var year by remember { mutableStateOf(existing?.y) }
    var month by remember { mutableStateOf(existing?.m ?: 1) }
    var day by remember { mutableStateOf(existing?.d ?: 1) }
    var leap by remember { mutableStateOf(existing?.leap ?: false) }
    var note by remember { mutableStateOf(existing?.note ?: "") }

    val maxDay = if (type == "solar") solarMonthDays(year ?: 2000, month) else 30
    val effectiveDay = day.coerceAtMost(maxDay)
    val years = remember(today.year) {
        listOf(Choice("不知道", null as Int?)) + (today.year downTo 1900).map { Choice("$it 年", it as Int?) }
    }
    val months = remember { (1..12).map { Choice("$it 月", it) } }
    val days = remember(maxDay) { (1..maxDay).map { Choice("$it 日", it) } }

    SheetScroll {
        SheetTitle(if (isNew) "添加生日" else "编辑生日")

        Spacer(Modifier.height(10.dp))
        FieldLabel("名字")
        SheetInput(name, { name = it }, "如：奶奶")

        Spacer(Modifier.height(12.dp))
        FieldLabel("关系（可留空）")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            for (r in RELS) SgChip(r, selected = rel == r, onClick = { rel = r })
        }
        Spacer(Modifier.height(8.dp))
        SheetInput(rel, { rel = it }, "也可以自己写")

        Spacer(Modifier.height(12.dp))
        FieldLabel("生日按")
        Segmented(listOf(Choice("公历", "solar"), Choice("农历", "lunar")), type, { type = it })

        Spacer(Modifier.height(12.dp))
        FieldLabel("出生年份（不知道就留空）")
        DropdownField(years, year, { year = it })

        Spacer(Modifier.height(12.dp))
        FieldLabel("日期")
        Row(modifier = Modifier.fillMaxWidth()) {
            DropdownField(months, month, { month = it }, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            DropdownField(days, effectiveDay, { day = it }, modifier = Modifier.weight(1f))
        }

        if (type == "lunar") {
            Spacer(Modifier.height(10.dp))
            Row {
                SgChip("出生在闰月", selected = leap, onClick = { leap = !leap })
            }
        }

        Spacer(Modifier.height(12.dp))
        FieldLabel("备注")
        SheetInput(note, { note = it }, "如：爱吃蛋黄酥")

        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            SgButton("取消", onClick = onDismiss, modifier = Modifier.weight(1f), kind = BtnKind.Outline)
            Spacer(Modifier.width(8.dp))
            SgButton(
                "保存",
                onClick = {
                    val (p, err) = validatePersonForm(
                        id = existing?.id, name = name, rel = rel, type = type,
                        year = year, month = month, day = effectiveDay, leap = leap, note = note
                    )
                    if (p == null) vm.toast(err ?: "请检查填写内容") else {
                        vm.savePerson(p)
                        onDismiss()
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomFormSheet(s: Sheet.CustomForm, db: ShiguangDb, vm: MainViewModel, onDismiss: () -> Unit) {
    val existing = remember(s.customId) { db.customs.firstOrNull { it.id == s.customId } }
    val isNew = existing == null
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var emoji by remember { mutableStateOf(existing?.emoji ?: "📌") }
    var type by remember { mutableStateOf(if (existing?.type == "lunar") "lunar" else "solar") }
    var month by remember { mutableStateOf(existing?.m ?: 1) }
    var day by remember { mutableStateOf(existing?.d ?: 1) }
    var leap by remember { mutableStateOf(existing?.leap ?: false) }
    var showDelete by remember { mutableStateOf(false) }

    val maxDay = if (type == "solar") solarMonthDays(2000, month) else 30
    val effectiveDay = day.coerceAtMost(maxDay)
    val months = remember { (1..12).map { Choice("$it 月", it) } }
    val days = remember(maxDay) { (1..maxDay).map { Choice("$it 日", it) } }

    if (showDelete && existing != null) {
        ConfirmDialog(
            title = "删除节日",
            message = "删除「${existing.name}」这个自定义节日？",
            confirmText = "删除",
            danger = true,
            onConfirm = { showDelete = false; vm.deleteCustom(existing.id); onDismiss() },
            onDismiss = { showDelete = false }
        )
    }

    SheetScroll {
        SheetTitle(if (isNew) "添加节日" else "编辑节日")

        Spacer(Modifier.height(10.dp))
        FieldLabel("名称")
        SheetInput(name, { name = it }, "如：爷爷奶奶结婚纪念日")

        Spacer(Modifier.height(12.dp))
        FieldLabel("图标（一个表情）")
        SheetInput(emoji, { emoji = it }, "📌")

        Spacer(Modifier.height(12.dp))
        FieldLabel("按")
        Segmented(listOf(Choice("公历", "solar"), Choice("农历", "lunar")), type, { type = it })

        Spacer(Modifier.height(12.dp))
        FieldLabel("日期")
        Row(modifier = Modifier.fillMaxWidth()) {
            DropdownField(months, month, { month = it }, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            DropdownField(days, effectiveDay, { day = it }, modifier = Modifier.weight(1f))
        }

        if (type == "lunar") {
            Spacer(Modifier.height(10.dp))
            SgChip("闰月", selected = leap, onClick = { leap = !leap })
        }

        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            SgButton("取消", onClick = onDismiss, modifier = Modifier.weight(1f), kind = BtnKind.Outline)
            Spacer(Modifier.width(8.dp))
            SgButton(
                "保存",
                onClick = {
                    val (cst, err) = validateCustomForm(existing?.id, name, emoji, type, month, effectiveDay, leap)
                    if (cst == null) vm.toast(err ?: "请检查填写内容") else {
                        vm.saveCustom(cst)
                        onDismiss()
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }

        if (existing != null) {
            Spacer(Modifier.height(10.dp))
            SgButton("删除这个节日", onClick = { showDelete = true }, modifier = Modifier.fillMaxWidth(), kind = BtnKind.DangerOutline)
        }
    }
}

@Composable
private fun EventDetailSheet(
    s: Sheet.EventDetail,
    db: ShiguangDb,
    today: DateInfo,
    onDismiss: () -> Unit,
    onChangeSheet: (Sheet?) -> Unit
) {
    val ev = buildEvents(db, today).firstOrNull { it.key == s.key }
    if (ev == null) {
        SheetScroll {
            SheetTitle("这个事项已不存在")
            Spacer(Modifier.height(12.dp))
            SgButton("关闭", onClick = onDismiss, modifier = Modifier.fillMaxWidth(), kind = BtnKind.Outline)
        }
        return
    }
    val n = dayDiff(today, ev.next)
    val typeLabel = if (ev.type == "lunar" || ev.type == "eve") "农历" else "公历"
    val age = ageText(ev, today)

    SheetScroll {
        SheetTitle(ev.name, sub = "${if (ev.kind == "birth") "生日" else "节日"} · $typeLabel")
        Spacer(Modifier.height(10.dp))
        SgCard {
            KvRow("下一次", "${fmtYMD(ev.next)} ${WEEK[ev.next.dayOfWeek]}")
            KvRow("还有", if (n == 0) "就是今天" else "${leftText(n)}（$n 天）")
            KvRow("农历", lunarOfDate(ev.next))
            if (ev.kind == "birth") KvRow("生日", birthSubText(ev.person))
            if (ev.kind == "birth" && age.isNotEmpty()) KvRow("年龄", age)
            val note = ev.person?.note.orEmpty()
            if (note.isNotEmpty()) KvRow("备注", note)
        }

        when {
            ev.kind == "birth" && ev.person != null -> {
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    SgButton("关闭", onClick = onDismiss, modifier = Modifier.weight(1f), kind = BtnKind.Outline)
                    Spacer(Modifier.width(8.dp))
                    SgButton("编辑", onClick = { onChangeSheet(Sheet.PersonForm(ev.person!!.id)) }, modifier = Modifier.weight(1f))
                }
            }
            ev.isCustom && ev.custom != null -> {
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    SgButton("关闭", onClick = onDismiss, modifier = Modifier.weight(1f), kind = BtnKind.Outline)
                    Spacer(Modifier.width(8.dp))
                    SgButton("编辑", onClick = { onChangeSheet(Sheet.CustomForm(ev.custom!!.id)) }, modifier = Modifier.weight(1f))
                }
            }
            else -> {
                Spacer(Modifier.height(10.dp))
                SgButton("关闭", onClick = onDismiss, modifier = Modifier.fillMaxWidth(), kind = BtnKind.Outline)
                HintText("想关掉这个节日：设置 → 显示哪些节日。", modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}

@Composable
private fun ExportSheet(db: ShiguangDb, vm: MainViewModel, onDismiss: () -> Unit, onSaveFile: (String) -> Unit) {
    val c = SgTheme.colors
    val clip = LocalClipboardManager.current
    val txt = remember { db.toJson(indent = 1) }

    SheetScroll {
        SheetTitle("导出备份", sub = "这段文字就是全部数据，存到笔记、保存成文件或发给自己都行。")
        Spacer(Modifier.height(8.dp))
        SheetTextArea(txt, {}, readOnly = true, mono = true, modifier = Modifier.height(180.dp))
        Spacer(Modifier.height(10.dp))
        SgButton("保存成文件（.json）", onClick = { onSaveFile(txt) }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        SgButton("复制备份文字", onClick = {
            clip.setText(AnnotatedString(txt))
            vm.toast("已复制，存到笔记里就行")
        }, modifier = Modifier.fillMaxWidth(), kind = BtnKind.Ghost)
        Spacer(Modifier.height(8.dp))
        SgButton("关闭", onClick = onDismiss, modifier = Modifier.fillMaxWidth(), kind = BtnKind.Outline)
    }
}

@Composable
private fun ImportSheet(
    text: String,
    onTextChange: (String) -> Unit,
    vm: MainViewModel,
    onDismiss: () -> Unit,
    onPickFile: () -> Unit
) {
    SheetScroll {
        SheetTitle("导入备份", sub = "粘贴之前导出的备份文字，或直接从文件选择。")
        Spacer(Modifier.height(8.dp))
        SheetTextArea(text, onTextChange, placeholder = "把备份内容粘到这里", mono = true, modifier = Modifier.height(170.dp))
        Spacer(Modifier.height(10.dp))
        SgButton("从文件选择备份", onClick = onPickFile, modifier = Modifier.fillMaxWidth(), kind = BtnKind.Ghost)
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            SgButton("取消", onClick = onDismiss, modifier = Modifier.weight(1f), kind = BtnKind.Outline)
            Spacer(Modifier.width(8.dp))
            SgButton("覆盖导入", onClick = { if (vm.importJson(text, merge = false)) onDismiss() }, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        SgButton("只合并，不覆盖", onClick = { if (vm.importJson(text, merge = true)) onDismiss() }, modifier = Modifier.fillMaxWidth(), kind = BtnKind.Outline)
    }
}

@Composable
private fun ImportTextSheet(vm: MainViewModel, onDismiss: () -> Unit, onChangeSheet: (Sheet?) -> Unit) {
    var txt by remember { mutableStateOf("") }
    SheetScroll {
        SheetTitle("从文字批量添加", sub = "把家族群里的出生表整段粘进来，一行一个，或者用逗号分开。")
        Spacer(Modifier.height(8.dp))
        SheetTextArea(txt, { txt = it }, placeholder = "奶奶 农历1948-06-12\n爷爷 1945-09-03\n妈妈 5月12日", modifier = Modifier.height(150.dp))
        HintText("认得出：1990-05-12 / 1990年5月12日 / 5月12日 / 19900512；农历就写「农历」，闰月写「闰」。\n解析完先给你看一眼，确认再存。", modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(12.dp))
        SgButton("解析看看", onClick = {
            val list = parsePeopleText(txt)
            if (list.isEmpty()) vm.toast("没认出来，换个格式试试") else onChangeSheet(Sheet.ImportPreview(list))
        }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        SgButton("取消", onClick = onDismiss, modifier = Modifier.fillMaxWidth(), kind = BtnKind.Outline)
    }
}

@Composable
private fun ImportPreviewSheet(s: Sheet.ImportPreview, vm: MainViewModel, onDismiss: () -> Unit) {
    val c = SgTheme.colors
    val checked = remember(s.list) { mutableStateListOf<Boolean>().apply { s.list.forEach { add(true) } } }

    Column(modifier = Modifier.fillMaxWidth()) {
        SheetTitle("认出了 ${s.list.size} 条", sub = "核对一下，取消勾选的不保存。")
        Spacer(Modifier.height(8.dp))
        SgCard(contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)) {
            LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp)) {
                itemsIndexed(items = s.list, key = { _, p -> p.id }) { i, p ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { checked[i] = !checked[i] }.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = checked[i], onCheckedChange = { checked[i] = it })
                        Spacer(Modifier.width(4.dp))
                        Text(p.name, fontWeight = FontWeight.Bold, color = c.ink, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Text(
                            (if (p.type == "lunar") "农历" else "") + (if (p.leap) "闰" else "") + "${p.m}月${p.d}日" + (p.y?.let { " · $it" } ?: ""),
                            color = c.sub,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            SgButton("取消", onClick = onDismiss, modifier = Modifier.weight(1f), kind = BtnKind.Outline)
            Spacer(Modifier.width(8.dp))
            SgButton("加入这些", onClick = {
                val selected = s.list.filterIndexed { i, _ -> checked[i] }
                vm.addParsedPeople(selected)
                onDismiss()
            }, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun IcsResultSheet(
    db: ShiguangDb,
    today: DateInfo,
    vm: MainViewModel,
    onDismiss: () -> Unit,
    onSaveFile: (String) -> Unit,
    onShare: (String) -> Unit,
    onOpenCalendar: (String) -> Unit
) {
    val c = SgTheme.colors
    val clip = LocalClipboardManager.current
    val ics = remember(db, today) { buildICS(db, today) }
    val count = remember(ics) { ics.split("\r\n").count { it == "BEGIN:VEVENT" } }

    SheetScroll {
        SheetTitle("日历文件已生成", sub = "共 $count 个日程，覆盖未来 10 年。")
        Spacer(Modifier.height(8.dp))
        Box(modifier = Modifier.fillMaxWidth().height(140.dp).background(c.bg, RoundedCornerShape(12.dp)).verticalScroll(rememberScrollState()).padding(10.dp)) {
            Text(ics.take(4000), fontFamily = FontFamily.Monospace, fontSize = 10.sp, lineHeight = 14.sp, color = c.sub)
        }
        HintText("提示：「用日历应用打开」部分机型会直接调起日历导入；也可以「保存到文件」后在文件管理里点开 .ics。", modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(10.dp))
        SgButton("保存 .ics 到文件", onClick = { onSaveFile(ics) }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        SgButton("分享日历文件", onClick = { onShare(ics) }, modifier = Modifier.fillMaxWidth(), kind = BtnKind.Ghost)
        Spacer(Modifier.height(8.dp))
        SgButton("用日历应用打开", onClick = { onOpenCalendar(ics) }, modifier = Modifier.fillMaxWidth(), kind = BtnKind.Outline)
        Spacer(Modifier.height(8.dp))
        SgButton("复制日历内容", onClick = {
            clip.setText(AnnotatedString(ics))
            vm.toast("已复制完整日历内容")
        }, modifier = Modifier.fillMaxWidth(), kind = BtnKind.Outline)
        Spacer(Modifier.height(8.dp))
        SgButton("好了", onClick = onDismiss, modifier = Modifier.fillMaxWidth(), kind = BtnKind.Outline)
    }
}
