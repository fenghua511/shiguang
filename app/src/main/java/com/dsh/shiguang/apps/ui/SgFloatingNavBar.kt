package com.dsh.shiguang.apps.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChangedIgnoreConsumed
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.ImageVector
import android.view.HapticFeedbackConstants
import com.dsh.shiguang.apps.ui.theme.SgIcons
import com.dsh.shiguang.apps.ui.theme.SgTheme
import kotlin.math.abs
import kotlin.math.round
import kotlinx.coroutines.flow.collect

private val NavIndEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f) // openwrtstatus .navind transition 曲线
private val NavBounceEase = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f) // openwrtstatus .navc 回弹曲线
private val NavColorEase = CubicBezierEasing(0.2f, 0f, 0f, 1f) // --ease: cubic-bezier(.2,0,0,1)

private data class NavTabItem(val key: String, val label: String, val icon: ImageVector)

private val NAV_ITEMS = listOf(
    NavTabItem("home", "今天", SgIcons.Home),
    NavTabItem("birth", "生日", SgIcons.Cake),
    NavTabItem("fest", "节日", SgIcons.Gift),
    NavTabItem("set", "设置", SgIcons.Tune)
)

/**
 * 与 com.dsh.openwrtstatus 同款手感（KernelSU FloatingBottomBar 风格）的悬浮玻璃导航栏：
 *  - 胶囊指示器 cubic-bezier(.22,1,.36,1) 420ms 平滑滑动
 *  - .navc 图标文字组 1.12 / 1.16 / 1.18 回弹缩放 + 280ms 颜色过渡
 *  - 支持按住指示器左右拖拽切换（拖动时 1.06 放大、跨格震动、松手落点切换）
 *  - 跟手暖色径向光晕（对应 --lx / --ly）+ 玻璃顶部高光
 */
@Composable
fun SgFloatingNavBar(
    selectedKey: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = SgTheme.colors
    val density = LocalDensity.current
    val view = LocalView.current

    val selectedIndex = NAV_ITEMS.indexOfFirst { it.key == selectedKey }.coerceAtLeast(0)
    var isDragging by remember { mutableStateOf(false) }
    var hotIndex by remember { mutableIntStateOf(-1) }
    var pressedIndex by remember { mutableIntStateOf(-1) }
    var dragFingerX by remember { mutableFloatStateOf(0f) }

    val barShape = RoundedCornerShape(32.dp)
    val glowColor = c.pri.copy(alpha = if (c.isDark) 0.13f else 0.11f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 12.dp, end = 12.dp, bottom = 10.dp)
            .height(64.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .softShadow(cornerRadius = 32.dp, blur = 24.dp, offsetY = 8.dp, shadowAlpha = if (c.isDark) 0.28f else 0.13f)
                .clip(barShape)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val barWdp = maxWidth
                val pad = 4.dp
                val tw = (barWdp - pad * 2) / 4
                val w = maxOf(tw - 6.dp, 52.dp)

                val barWpx = with(density) { barWdp.toPx() }
                val padPx = with(density) { pad.toPx() }
                val innerWpx = with(density) { (barWdp - pad * 2).toPx() }
                val twPx = with(density) { tw.toPx() }
                val wPx = with(density) { w.toPx() }
                val baseLeftDp = pad + (tw - w) / 2
                val baseLeftPx = with(density) { baseLeftDp.toPx() }

                val indTx = remember { Animatable(0f) }
                var indInit by remember { mutableStateOf(false) }

                LaunchedEffect(twPx, selectedIndex, isDragging) {
                    if (!indInit) {
                        indTx.snapTo(selectedIndex * twPx)
                        indInit = true
                        return@LaunchedEffect
                    }
                    if (isDragging) {
                        snapshotFlow { dragFingerX }.collect { fx ->
                            val minFx = padPx + wPx / 2
                            val maxFx = barWpx - padPx - wPx / 2
                            val clamped = fx.coerceIn(minFx, maxFx)
                            indTx.snapTo((clamped - wPx / 2) - baseLeftPx)
                        }
                    } else {
                        indTx.animateTo(selectedIndex * twPx, tween(420, easing = NavIndEase))
                    }
                }

                val indScale by animateFloatAsState(
                    targetValue = if (isDragging) 1.06f else 1f,
                    animationSpec = tween(if (isDragging) 140 else 260, easing = NavIndEase)
                )

                val lightTargetIdx = if (isDragging && hotIndex >= 0) hotIndex else selectedIndex
                val lightX = remember { Animatable(padPx + twPx / 2 + lightTargetIdx * twPx) }
                LaunchedEffect(lightTargetIdx, twPx, lightTargetIdx == -1) {
                    lightX.animateTo(padPx + twPx / 2 + lightTargetIdx.coerceAtLeast(0) * twPx, tween(300, easing = NavColorEase))
                }

                // 玻璃底色 + 顶部高光 + 跟手光晕（纯 drawBehind 绘制，无光标残留）
                val lightRadius = with(density) { 46.dp.toPx() }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            drawRoundRect(color = c.card, size = Size(size.width, size.height), cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2))

                            // 顶部玻璃反光层
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        (if (c.isDark) Color.White else c.soft).copy(alpha = if (c.isDark) 0.07f else 0.75f),
                                        Color.Transparent
                                    ),
                                    startY = 0f,
                                    endY = size.height * 0.55f
                                ),
                                size = Size(size.width, size.height),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2)
                            )

                            // --lx / --ly 跟手光晕
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(glowColor, Color.Transparent),
                                    center = Offset(lightX.value, size.height * 0.5f),
                                    radius = lightRadius
                                ),
                                radius = lightRadius,
                                center = Offset(lightX.value, size.height * 0.5f)
                            )
                        }
                        // 导航栏统一处理 轻点 + 水平拖拽 手势（避免 clickable 与拖拽重复触发）
                        .pointerInput(NAV_ITEMS.size) {
                            fun slotAt(x: Float): Int {
                                if (twPx <= 0f) return 0
                                val i = round((x - padPx - twPx / 2) / twPx).toInt()
                                return i.coerceIn(0, NAV_ITEMS.lastIndex)
                            }

                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val startX = down.position.x
                                val startY = down.position.y
                                var localDrag = false
                                var localHot = slotAt(startX)
                                pressedIndex = localHot

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break

                                    if (change.changedToUpIgnoreConsumed()) {
                                        if (!localDrag) {
                                            val tapIdx = slotAt(change.position.x)
                                            if (tapIdx in NAV_ITEMS.indices) {
                                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                                onSelect(NAV_ITEMS[tapIdx].key)
                                            }
                                        } else {
                                            val targetIdx = slotAt(dragFingerX)
                                            if (targetIdx in NAV_ITEMS.indices) {
                                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                                onSelect(NAV_ITEMS[targetIdx].key)
                                            }
                                        }
                                        isDragging = false
                                        hotIndex = -1
                                        pressedIndex = -1
                                        change.consume()
                                        break
                                    }

                                    if (!change.pressed) {
                                        isDragging = false
                                        hotIndex = -1
                                        pressedIndex = -1
                                        break
                                    }

                                    val dx = change.position.x - startX
                                    val dy = change.position.y - startY
                                    if (!localDrag) {
                                        // 与 openwrtstatus 一致：水平位移阈值 8px 且水平分量大于垂直分量才进入拖拽
                                        val slopPx = 8.dp.toPx().coerceAtLeast(10f)
                                        if (abs(dx) >= slopPx && abs(dx) > abs(dy)) {
                                            localDrag = true
                                            isDragging = true
                                            dragFingerX = change.position.x
                                            localHot = slotAt(change.position.x)
                                            hotIndex = localHot
                                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        }
                                    } else if (change.positionChangedIgnoreConsumed()) {
                                        dragFingerX = change.position.x
                                        val idx = slotAt(change.position.x)
                                        if (idx != localHot) {
                                            localHot = idx
                                            hotIndex = idx
                                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        }
                                        change.consume()
                                    }
                                }
                            }
                        }
                ) {
                    // 胶囊指示器（.navind）
                    val indBorder = if (c.isDark) Color(0x33FFFFFF) else Color(0xCCFFFFFF)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = baseLeftDp, top = 4.dp)
                            .size(width = w, height = 56.dp)
                            .graphicsLayer {
                                translationX = indTx.value
                                scaleX = indScale
                                scaleY = indScale
                            }
                            .drawBehind {
                                val cr = androidx.compose.ui.geometry.CornerRadius(size.height / 2)
                                // --navindbg：暖橙版 14% 主题色底
                                drawRoundRect(color = c.pri.copy(alpha = if (c.isDark) 0.20f else 0.14f), cornerRadius = cr)
                                // ::before 对角高光渐变
                                drawRoundRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = if (c.isDark) 0.12f else 0.45f),
                                            Color.Transparent,
                                            Color.White.copy(alpha = if (c.isDark) 0.05f else 0.16f)
                                        ),
                                        start = Offset(0f, 0f),
                                        end = Offset(size.width * 0.85f, size.height)
                                    ),
                                    cornerRadius = cr
                                )
                            }
                            .border(1.dp, indBorder, RoundedCornerShape(99.dp))
                    )

                    // 4 个按钮（不单独拦截 pointer，统一交给导航栏手势器处理）
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NAV_ITEMS.forEachIndexed { index, item ->
                            val isSelected = index == selectedIndex
                            val isHot = index == hotIndex
                            val isPressed = index == pressedIndex

                            val scale by animateFloatAsState(
                                targetValue = when {
                                    isHot -> 1.18f
                                    isPressed -> 1.16f
                                    isSelected -> 1.12f
                                    else -> 1f
                                },
                                animationSpec = tween(340, easing = NavBounceEase)
                            )
                            val tint by animateColorAsState(
                                targetValue = if (isSelected || isHot || isPressed) c.pri else c.sub,
                                animationSpec = tween(280, easing = NavColorEase)
                            )

                            Box(
                                modifier = Modifier.weight(1f).fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    modifier = Modifier.graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                    },
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label,
                                        tint = tint,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = item.label,
                                        fontSize = 11.sp,
                                        lineHeight = 13.sp,
                                        fontWeight = if (isSelected || isHot) FontWeight.SemiBold else FontWeight.Normal,
                                        color = tint
                                    )
                                }
                            }
                        }
                    }
                }

                // 胶囊外框高光描边（画在最上层，不影响手势）
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(
                            width = 1.dp,
                            color = if (c.isDark) Color(0x1FFFFFFF) else c.line.copy(alpha = 0.85f),
                            shape = barShape
                        )
                )
            }
        }
    }
}
