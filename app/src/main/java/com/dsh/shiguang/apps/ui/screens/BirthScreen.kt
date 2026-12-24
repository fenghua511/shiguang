package com.dsh.shiguang.apps.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dsh.shiguang.apps.domain.DateInfo
import com.dsh.shiguang.apps.domain.Person
import com.dsh.shiguang.apps.domain.ShiguangDb
import com.dsh.shiguang.apps.domain.WEEK
import com.dsh.shiguang.apps.domain.ageText
import com.dsh.shiguang.apps.domain.birthSubText
import com.dsh.shiguang.apps.domain.buildEvents
import com.dsh.shiguang.apps.domain.countdownAfterText
import com.dsh.shiguang.apps.domain.dayDiff
import com.dsh.shiguang.apps.domain.fmtYMD
import com.dsh.shiguang.apps.domain.isLunarMonthEndFallback
import com.dsh.shiguang.apps.ui.Avatar
import com.dsh.shiguang.apps.ui.DashedDivider
import com.dsh.shiguang.apps.ui.HintText
import com.dsh.shiguang.apps.ui.OutlineMiniButton
import com.dsh.shiguang.apps.ui.SgCard
import com.dsh.shiguang.apps.ui.SectionHeader
import com.dsh.shiguang.apps.ui.StaggerBox
import com.dsh.shiguang.apps.ui.TagPill
import com.dsh.shiguang.apps.ui.rememberStaggerDone
import com.dsh.shiguang.apps.ui.theme.SgTheme

@Composable
fun BirthScreen(
    db: ShiguangDb,
    today: DateInfo,
    onAddPerson: () -> Unit,
    onEditPerson: (String) -> Unit,
    onRequestDeletePerson: (Person) -> Unit
) {
    val c = SgTheme.colors
    val people = db.people
    val evMap = remember(db, today) {
        buildEvents(db, today).filter { it.kind == "birth" }.associateBy { it.id }
    }
    val sorted = remember(people, evMap) {
        people.sortedWith(
            compareBy<Person> { evMap[it.id] == null }.thenBy { evMap[it.id]?.next?.epochDay ?: Long.MAX_VALUE }
        )
    }
    val done = rememberStaggerDone()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 112.dp)
    ) {
        item(key = "hdr") {
            StaggerBox(index = 0, done = done) {
                SectionHeader(title = "生日（${people.size}）", actionText = "＋ 添加", onAction = onAddPerson)
            }
        }
        if (sorted.isEmpty()) {
            item(key = "empty") {
                StaggerBox(index = 1, done = done) {
                    SgCard {
                        Text(
                            "还没有生日记录。\n点右上「＋ 添加」，或去设置里粘贴出生表。",
                            color = c.sub,
                            fontSize = 13.5.sp,
                            lineHeight = 24.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp)
                        )
                    }
                }
            }
        } else {
            itemsIndexed(items = sorted, key = { _, p -> p.id }) { index, p ->
                val ev = evMap[p.id]
                StaggerBox(index = index + 1, done = done, modifier = Modifier.padding(bottom = 12.dp)) {
                SgCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(name = p.name, emoji = "🎂", isBirth = true)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    p.name.ifEmpty { "未命名" },
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = c.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (p.rel.isNotEmpty()) {
                                    Spacer(Modifier.width(6.dp))
                                    TagPill(p.rel)
                                }
                            }
                            val age = if (ev != null) ageText(ev, today) else ""
                            Text(
                                birthSubText(p) + (if (age.isNotEmpty()) " · $age" else ""),
                                fontSize = 12.sp,
                                color = c.sub
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(9.dp))
                    DashedDivider()
                    Spacer(modifier = Modifier.height(9.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            if (ev != null) {
                                val n = dayDiff(today, ev.next)
                                val tip = if (isLunarMonthEndFallback(ev)) "（过廿九）" else ""
                                Text(
                                    "${fmtYMD(ev.next)} ${WEEK[ev.next.dayOfWeek]}$tip",
                                    fontSize = 13.sp,
                                    color = c.sub
                                )
                                Text(countdownAfterText(n), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = c.pri)
                            } else {
                                Text("—", fontSize = 13.sp, color = c.sub)
                            }
                        }
                        OutlineMiniButton("编辑", danger = false, onClick = { onEditPerson(p.id) })
                        Spacer(Modifier.width(8.dp))
                        OutlineMiniButton("删除", danger = true, onClick = { onRequestDeletePerson(p) })
                    }
                }
                }
            }
        }
        item(key = "hint") {
            StaggerBox(index = 5, done = done) {
                HintText("点「编辑」可以改名字、历法和日期；农历生日会自动换算成每年的公历日期。", modifier = Modifier.padding(start = 2.dp, top = 2.dp, bottom = 8.dp))
            }
        }
    }
}
