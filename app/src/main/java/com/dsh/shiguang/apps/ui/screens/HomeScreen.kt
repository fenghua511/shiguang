package com.dsh.shiguang.apps.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dsh.shiguang.apps.domain.CalEvent
import com.dsh.shiguang.apps.domain.DateInfo
import com.dsh.shiguang.apps.domain.ShiguangDb
import com.dsh.shiguang.apps.domain.WEEK
import com.dsh.shiguang.apps.domain.ageText
import com.dsh.shiguang.apps.domain.buildEvents
import com.dsh.shiguang.apps.domain.dayDiff
import com.dsh.shiguang.apps.domain.fmtYMD
import com.dsh.shiguang.apps.domain.lunarOfDate
import com.dsh.shiguang.apps.domain.solar2lunar
import com.dsh.shiguang.apps.domain.termToday
import com.dsh.shiguang.apps.ui.BtnKind
import com.dsh.shiguang.apps.ui.EventRow
import com.dsh.shiguang.apps.ui.HintText
import com.dsh.shiguang.apps.ui.RowDivider
import com.dsh.shiguang.apps.ui.SgButton
import com.dsh.shiguang.apps.ui.SgCard
import com.dsh.shiguang.apps.ui.SgListCard
import com.dsh.shiguang.apps.ui.SectionHeader
import com.dsh.shiguang.apps.ui.StaggerBox
import com.dsh.shiguang.apps.ui.rememberStaggerDone
import com.dsh.shiguang.apps.ui.theme.SgTheme

@Composable
fun HomeScreen(
    db: ShiguangDb,
    storageOk: Boolean,
    today: DateInfo,
    onOpenEvent: (String) -> Unit,
    onGoBirth: () -> Unit,
    onAddPerson: () -> Unit,
    onImportText: () -> Unit
) {
    val c = SgTheme.colors
    val evs = buildEvents(db, today)
    val lead = db.settings.lead
    val l = solar2lunar(today.year, today.month, today.day)
    val term = termToday(today)
    val done = rememberStaggerDone()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 112.dp)
    ) {
        if (evs.isNotEmpty()) {
            item(key = "hero") {
                Spacer(Modifier.height(4.dp))
                StaggerBox(index = 0, done = done) {
                    HeroCard(ev = evs.first(), today = today)
                }
            }
        }

        if (!storageOk) {
            item(key = "storageWarn") {
                StaggerBox(index = 1, done = done) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                            .background(c.soft, RoundedCornerShape(12.dp)).padding(12.dp)
                    ) {
                        Text("本地存储写入失败，数据可能无法保存。请尽快在「设置 → 导出备份」留一份。", color = c.pri, fontSize = 12.5.sp, lineHeight = 20.sp)
                    }
                }
            }
        }

        if (evs.isNotEmpty()) {
            item(key = "nextHeader") {
                StaggerBox(index = 1, done = done) {
                    SectionHeader(title = "接下来", actionText = "全部生日 ›", onAction = onGoBirth)
                }
            }
            item(key = "nextList") {
                StaggerBox(index = 2, done = done) {
                    SgListCard {
                        val list = evs.take(14)
                        list.forEachIndexed { index, ev ->
                            if (index > 0) RowDivider()
                            EventRow(ev = ev, lead = lead, today = today, onClick = { onOpenEvent(ev.key) })
                        }
                    }
                }
            }
            item(key = "todayHint") {
                val lunarCn = l?.let { it.monthCn + it.dayCn }.orEmpty()
                StaggerBox(index = 3, done = done) {
                    HintText(
                        text = "今天 $lunarCn" + (if (term.isNotEmpty()) " · $term" else ""),
                        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
                        center = true
                    )
                }
            }
        } else {
            item(key = "empty") {
                StaggerBox(index = 1, done = done) {
                    SgCard(modifier = Modifier.padding(top = 8.dp)) {
                    Text(
                        "还没有记录。\n先加上家人的生日，或者把家族群里的出生表粘贴进来。",
                        color = c.sub,
                        fontSize = 13.5.sp,
                        lineHeight = 24.sp,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    SgButton("＋ 添加生日", onClick = onAddPerson, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    SgButton("从文字批量添加", onClick = onImportText, modifier = Modifier.fillMaxWidth(), kind = BtnKind.Outline)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroCard(ev: CalEvent, today: DateInfo) {
    val n = dayDiff(today, ev.next)
    val isToday = n == 0
    val age = ageText(ev, today)
    val rel = if (ev.kind == "birth") ev.person?.rel.orEmpty() else ""

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFD2562D), Color(0xFFE2703F), Color(0xFFEF9A63))))
    ) {
        Box(
            modifier = Modifier
                .size(180.dp)
                .align(Alignment.TopEnd)
                .offset(x = 40.dp, y = (-50).dp)
                .background(Color.White.copy(alpha = 0.13f), CircleShape)
        )
        Column(modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    when (n) { 0 -> "就是今天"; 1 -> "就是明天"; else -> "" },
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 12.sp
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier.background(Color.White.copy(alpha = 0.22f), RoundedCornerShape(99.dp))
                        .padding(horizontal = 9.dp, vertical = 2.dp)
                ) {
                    Text(if (ev.kind == "birth") "生日" else "节日", color = Color.White, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = if (isToday) "今天" else "$n",
                    color = Color.White,
                    fontSize = if (isToday) 34.sp else 46.sp,
                    lineHeight = if (isToday) 40.sp else 50.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = if (isToday) 0.sp else (-1).sp
                )
                if (!isToday) {
                    Text("天后", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp, modifier = Modifier.padding(start = 6.dp, bottom = 4.dp))
                }
            }
            Text(
                text = ev.name + (if (rel.isNotEmpty()) " · $rel" else ""),
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 2.dp)
            )
            Text(
                text = "${fmtYMD(ev.next)} ${WEEK[ev.next.dayOfWeek]} · ${lunarOfDate(ev.next)}",
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 12.5.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
            if (age.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier.background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(99.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(age, color = Color.White, fontSize = 12.5.sp)
                }
            }
        }
    }
}
