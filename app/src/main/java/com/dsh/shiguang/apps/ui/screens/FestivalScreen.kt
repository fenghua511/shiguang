package com.dsh.shiguang.apps.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dsh.shiguang.apps.domain.CustomFest
import com.dsh.shiguang.apps.domain.DateInfo
import com.dsh.shiguang.apps.domain.ShiguangDb
import com.dsh.shiguang.apps.domain.buildEvents
import com.dsh.shiguang.apps.domain.dayDiff
import com.dsh.shiguang.apps.domain.fmtMD
import com.dsh.shiguang.apps.domain.leftText
import com.dsh.shiguang.apps.domain.lunarText
import com.dsh.shiguang.apps.ui.Avatar
import com.dsh.shiguang.apps.ui.EventRow
import com.dsh.shiguang.apps.ui.HintText
import com.dsh.shiguang.apps.ui.RowDivider
import com.dsh.shiguang.apps.ui.SgListCard
import com.dsh.shiguang.apps.ui.SectionHeader
import com.dsh.shiguang.apps.ui.StaggerBox
import com.dsh.shiguang.apps.ui.rememberStaggerDone
import com.dsh.shiguang.apps.ui.theme.SgTheme

@Composable
fun FestivalScreen(
    db: ShiguangDb,
    today: DateInfo,
    onAddCustom: () -> Unit,
    onEditCustom: (String) -> Unit,
    onOpenEvent: (String) -> Unit
) {
    val c = SgTheme.colors
    val lead = db.settings.lead
    val evs = remember(db, today) { buildEvents(db, today).filter { it.kind == "fest" } }
    val evByCustomId = remember(evs) { evs.filter { it.isCustom }.associateBy { it.id } }
    val done = rememberStaggerDone()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 112.dp)
    ) {
        item(key = "hdr") {
            StaggerBox(index = 0, done = done) {
                SectionHeader(title = "节日", actionText = "＋ 自定义", onAction = onAddCustom)
            }
        }
        item(key = "mainList") {
            StaggerBox(index = 1, done = done) {
                SgListCard {
                    evs.forEachIndexed { index, ev ->
                        if (index > 0) RowDivider()
                        EventRow(ev = ev, lead = lead, today = today, onClick = { onOpenEvent(ev.key) })
                    }
                }
            }
        }

        val customs = db.customs
        if (customs.isNotEmpty()) {
            item(key = "customHdr") {
                StaggerBox(index = 2, done = done) {
                    SectionHeader(title = "我添加的")
                }
            }
            item(key = "customList") {
                StaggerBox(index = 3, done = done) {
                    SgListCard {
                        customs.forEachIndexed { index, cust ->
                            if (index > 0) RowDivider()
                            CustomRow(
                                cst = cust,
                                ev = evByCustomId[cust.id],
                                today = today,
                                onClick = { onEditCustom(cust.id) }
                            )
                        }
                    }
                }
            }
        }

        item(key = "hint") {
            StaggerBox(index = 4, done = done) {
                HintText("不想要的节日可以在「设置 → 显示哪些节日」里关掉。", modifier = Modifier.padding(start = 2.dp, top = 12.dp))
            }
        }
    }
}

@Composable
private fun CustomRow(cst: CustomFest, ev: com.dsh.shiguang.apps.domain.CalEvent?, today: DateInfo, onClick: () -> Unit) {
    val c = SgTheme.colors
    val sub = if (cst.type == "lunar") "农历${lunarText(cst.m, cst.d, cst.leap)}" else "公历 ${cst.m}月${cst.d}日"
    val right = if (ev != null) leftText(dayDiff(today, ev.next)) else "—"
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(name = cst.name, emoji = cst.emoji, isBirth = false)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(cst.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = c.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(sub, fontSize = 12.sp, color = c.sub, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(right, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = c.sub)
            if (ev != null) Text(fmtMD(ev.next), fontSize = 11.sp, color = c.sub)
        }
    }
}
