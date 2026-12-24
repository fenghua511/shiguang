package com.dsh.shiguang.apps.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dsh.shiguang.apps.domain.CalEvent
import com.dsh.shiguang.apps.domain.DateInfo
import com.dsh.shiguang.apps.domain.WEEK
import com.dsh.shiguang.apps.domain.avColorHex
import com.dsh.shiguang.apps.domain.dayDiff
import com.dsh.shiguang.apps.domain.fmtMD
import com.dsh.shiguang.apps.domain.leftText
import com.dsh.shiguang.apps.domain.lunarOfDate
import com.dsh.shiguang.apps.ui.theme.SgTheme
import com.dsh.shiguang.apps.ui.theme.parseHexColor
import kotlinx.coroutines.delay

private val EnterEase = CubicBezierEasing(0.2f, 0f, 0f, 1f)

/**
 * 与 openwrtstatus 的 .page.on > * 一致的入场动效：
 * opacity 0→1（250ms）+ translateY 16dp→0（440ms，cubic-bezier(.2,0,0,1)），按 index 错峰（间隔 40ms）。
 * done 集合保证同一个标签页内滚动复用不会重复播放；切走再切回时集合重建，自然重播。
 */
@Composable
fun StaggerBox(
    index: Int,
    done: MutableSet<Int>,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val shouldPlay = remember { index !in done }
    val anim = remember { Animatable(if (shouldPlay) 0f else 1f) }
    LaunchedEffect(Unit) {
        done.add(index)
        if (shouldPlay) {
            val delayMs = index.coerceIn(0, 6) * 40L
            if (delayMs > 0) delay(delayMs)
            anim.animateTo(1f, tween(440, easing = EnterEase))
        } else if (anim.value < 1f) {
            anim.snapTo(1f)
        }
    }
    Box(
        modifier = modifier.fillMaxWidth().graphicsLayer {
            alpha = anim.value
            translationY = (1f - anim.value) * 16.dp.toPx()
        },
        content = { content() }
    )
}

@Composable
fun rememberStaggerDone(): MutableSet<Int> = remember { HashSet<Int>() }

/**
 * 纯 Canvas 绘制的柔和投影（不依赖 RenderNode elevation / graphicsLayer）。
 * 在半透明背景或部分 Android 16 机型上避免阴影块透进卡片内部造成灰边。
 */
fun Modifier.softShadow(
    cornerRadius: androidx.compose.ui.unit.Dp = 16.dp,
    blur: androidx.compose.ui.unit.Dp = 14.dp,
    offsetY: androidx.compose.ui.unit.Dp = 4.dp,
    shadowAlpha: Float = 0.06f
): Modifier = this.drawBehind {
    val cr = cornerRadius.toPx()
    val blurPx = blur.toPx()
    val oy = offsetY.toPx()
    val base = Color(0xFF5A3C28)
    val steps = 12
    for (i in steps downTo 1) {
        val frac = i / steps.toFloat()
        val spread = blurPx * frac
        val a = shadowAlpha * (1f - frac * 0.85f) / steps * 2.2f
        drawRoundRect(
            color = base.copy(alpha = a.coerceIn(0f, 1f)),
            topLeft = Offset(-spread, -spread + oy),
            size = Size(size.width + spread * 2, size.height + spread * 2),
            cornerRadius = CornerRadius(cr + spread, cr + spread)
        )
    }
}

@Composable
fun SgCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val c = SgTheme.colors
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .softShadow(cornerRadius = 16.dp, blur = 14.dp, offsetY = 4.dp, shadowAlpha = 0.055f)
            .clip(shape)
            .background(c.card)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(contentPadding), content = content)
    }
}

@Composable
fun SgListCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = SgTheme.colors
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .softShadow(cornerRadius = 16.dp, blur = 14.dp, offsetY = 4.dp, shadowAlpha = 0.055f)
            .clip(shape)
            .background(c.card)
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
fun RowDivider() {
    val c = SgTheme.colors
    HorizontalDivider(thickness = 0.6.dp, color = c.line)
}

@Composable
fun DashedDivider(modifier: Modifier = Modifier) {
    val c = SgTheme.colors
    Canvas(modifier.fillMaxWidth().height(1.dp)) {
        drawLine(
            color = c.line,
            start = Offset(0f, size.height / 2),
            end = Offset(size.width, size.height / 2),
            strokeWidth = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    val c = SgTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 2.dp, end = 2.dp, top = 18.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = c.sub, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.weight(1f))
        if (actionText != null && onAction != null) {
            Text(
                actionText,
                color = c.pri,
                fontSize = 12.5.sp,
                modifier = Modifier.clickable(onClick = onAction).padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun TagPill(text: String, modifier: Modifier = Modifier) {
    val c = SgTheme.colors
    Box(
        modifier = modifier
            .background(c.soft, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 1.dp)
    ) {
        Text(text, color = c.pri, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
fun SgChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val c = SgTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(99.dp),
        color = if (selected) c.soft else c.bg,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(1.dp, if (selected) c.pri else c.line)
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            fontSize = 12.5.sp,
            color = if (selected) c.pri else c.sub,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

enum class BtnKind { Primary, Ghost, Outline, DangerOutline }

@Composable
fun SgButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: BtnKind = BtnKind.Primary,
    fontSizeSp: Float = 14f
) {
    val c = SgTheme.colors
    val shape = RoundedCornerShape(14.dp)
    val contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp)
    when (kind) {
        BtnKind.Primary, BtnKind.Ghost -> {
            Button(
                onClick = onClick,
                modifier = modifier,
                shape = shape,
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    focusedElevation = 0.dp,
                    hoveredElevation = 0.dp
                ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (kind == BtnKind.Primary) c.pri else c.soft,
                    contentColor = if (kind == BtnKind.Primary) Color.White else c.pri
                ),
                contentPadding = contentPadding
            ) { Text(text, fontSize = fontSizeSp.sp, fontWeight = FontWeight.Bold) }
        }
        BtnKind.Outline, BtnKind.DangerOutline -> {
            val borderColor = if (kind == BtnKind.DangerOutline) c.danger.copy(alpha = 0.4f) else c.line
            OutlinedButton(
                onClick = onClick,
                modifier = modifier,
                shape = shape,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (kind == BtnKind.DangerOutline) c.danger else c.ink
                ),
                border = BorderStroke(1.dp, borderColor),
                contentPadding = contentPadding
            ) { Text(text, fontSize = fontSizeSp.sp, fontWeight = FontWeight.Medium) }
        }
    }
}

@Composable
fun Avatar(name: String, emoji: String, isBirth: Boolean) {
    val c = SgTheme.colors
    if (isBirth) {
        Box(
            modifier = Modifier.size(40.dp).background(parseHexColor(avColorHex(name)), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(name.take(1).ifEmpty { "?" }, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
    } else {
        Box(
            modifier = Modifier.size(40.dp).background(c.soft, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji.ifEmpty { "📌" }, fontSize = 19.sp)
        }
    }
}

@Composable
fun EventRow(
    ev: CalEvent,
    lead: Int,
    today: DateInfo,
    onClick: () -> Unit
) {
    val c = SgTheme.colors
    val n = dayDiff(today, ev.next)
    val soon = n <= lead
    val rightColor = if (n == 0 || soon) c.pri else c.sub
    val rightText = if (n == 0) "就是今天" else leftText(n)
    val rel = if (ev.kind == "birth") ev.person?.rel.orEmpty() else ""
    val yr = if (ev.next.year != today.year) " · ${ev.next.year}年" else ""
    val lunar = lunarOfDate(ev.next).replace("农历", "")
    val sub = "${fmtMD(ev.next)} ${WEEK[ev.next.dayOfWeek]}$yr · $lunar"

    Column(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Avatar(name = ev.name, emoji = ev.emoji, isBirth = ev.kind == "birth")
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        ev.name,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = c.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (rel.isNotEmpty()) {
                        Spacer(Modifier.width(6.dp))
                        TagPill(rel)
                    }
                }
                Text(sub, fontSize = 12.sp, color = c.sub, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(rightText, fontSize = if (n == 0) 13.sp else 15.sp, fontWeight = FontWeight.Bold, color = rightColor)
                if (n > 0) Text(fmtMD(ev.next), fontSize = 11.sp, color = c.sub)
            }
        }
    }
}

@Composable
fun KvRow(label: String, value: String, valueColor: Color? = null) {
    val c = SgTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontSize = 13.5.sp, color = c.sub)
            Spacer(Modifier.weight(1f))
            Text(value, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = valueColor ?: c.ink)
        }
        RowDivider()
    }
}

data class Choice<T>(val label: String, val value: T)

@Composable
fun <T> DropdownField(
    choices: List<Choice<T>>,
    selected: T,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = SgTheme.colors
    var expanded by remember { mutableStateOf(false) }
    val currentLabel = choices.firstOrNull { it.value == selected }?.label ?: selected.toString()

    Box(modifier = modifier) {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(12.dp),
            color = c.bg,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            border = BorderStroke(1.dp, c.line)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(currentLabel, fontSize = 14.sp, color = c.ink, modifier = Modifier.weight(1f), maxLines = 1)
                Text("▾", fontSize = 13.sp, color = c.sub)
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 340.dp).background(c.card)
        ) {
            for (ch in choices) {
                DropdownMenuItem(
                    text = {
                        Text(
                            ch.label,
                            color = if (ch.value == selected) c.pri else c.ink,
                            fontWeight = if (ch.value == selected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        onSelected(ch.value)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun FieldLabel(text: String) {
    val c = SgTheme.colors
    Text(text, fontSize = 12.5.sp, color = c.sub, modifier = Modifier.padding(bottom = 6.dp))
}

@Composable
fun HintText(text: String, modifier: Modifier = Modifier, center: Boolean = false) {
    val c = SgTheme.colors
    Text(
        text,
        fontSize = 12.sp,
        lineHeight = 19.sp,
        color = c.sub,
        textAlign = if (center) androidx.compose.ui.text.style.TextAlign.Center else androidx.compose.ui.text.style.TextAlign.Start,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun <T> RowScope.WeightSpacer(weight: Float = 1f) {
    Spacer(Modifier.weight(weight))
}

@Composable
fun BoxCenter(content: @Composable () -> Unit) {
    Box(contentAlignment = Alignment.Center) { content() }
}

@Composable
fun OutlineMiniButton(text: String, danger: Boolean = false, onClick: () -> Unit) {
    val c = SgTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(9.dp),
        color = Color.Transparent,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(1.dp, if (danger) c.danger.copy(alpha = 0.35f) else c.line)
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            fontSize = 12.sp,
            color = if (danger) c.danger else c.sub
        )
    }
}
