package com.dsh.shiguang.apps.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** 原样复刻旧版底部导航的 4 个线性 SVG 图标（24×24，stroke 1.7，圆头圆角）。 */
object SgIcons {
    val Home: ImageVector by lazy {
        buildVector("Home", strokes = listOf(
            "M7.2,5 L16.8,5 A4,4 0 0 1 20.8,9 L20.8,16.8 A4,4 0 0 1 16.8,20.8 L7.2,20.8 A4,4 0 0 1 3.2,16.8 L3.2,9 A4,4 0 0 1 7.2,5 Z",
            "M8 3.2v3.6M16 3.2v3.6M3.4 10.2h17.2"
        ), fills = listOf("M10.3,15.4 a1.7,1.7 0 1,0 3.4,0 a1.7,1.7 0 1,0 -3.4,0 z"))
    }

    val Cake: ImageVector by lazy {
        buildVector("Cake", strokes = listOf(
            "M6.6,12.8 L17.4,12.8 A2.6,2.6 0 0 1 20,15.4 L20,18.2 A2.6,2.6 0 0 1 17.4,20.8 L6.6,20.8 A2.6,2.6 0 0 1 4,18.2 L4,15.4 A2.6,2.6 0 0 1 6.6,12.8 Z",
            "M4.2 12.8h15.6",
            "M8.2 12.4V9.2M12 12.4V8.8M15.8 12.4V9.2",
            "M8.2 7.8c0-.8.6-1.3 0-2.2M12 7.4c0-.8.6-1.3 0-2.2M15.8 7.8c0-.8.6-1.3 0-2.2"
        ))
    }

    val Gift: ImageVector by lazy {
        buildVector("Gift", strokes = listOf(
            "M6.4,8.6 L17.6,8.6 A3,3 0 0 1 20.6,11.6 L20.6,17.8 A3,3 0 0 1 17.6,20.8 L6.4,20.8 A3,3 0 0 1 3.4,17.8 L3.4,11.6 A3,3 0 0 1 6.4,8.6 Z",
            "M3.6 13.4h16.8M12 8.8v12",
            "M12 8.4c-1.6 0-3.9-.6-3.9-2.4 0-1.1 1-1.9 3.9-.3 2.9-1.6 3.9-.8 3.9.3 0 1.8-2.3 2.4-3.9 2.4z"
        ))
    }

    val Tune: ImageVector by lazy {
        buildVector("Tune", strokes = listOf(
            "M3.8 7.6h6.4M15.2 7.6H20.2M3.8 16.4h3.4M11.8 16.4h8.4",
            "M10.9,7.6 a2.2,2.2 0 1,0 4.4,0 a2.2,2.2 0 1,0 -4.4,0 z",
            "M7.9,16.4 a2.2,2.2 0 1,0 4.4,0 a2.2,2.2 0 1,0 -4.4,0 z"
        ))
    }

    private fun buildVector(name: String, strokes: List<String>, fills: List<String> = emptyList()): ImageVector {
        val b = ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        )
        for (d in strokes) {
            b.addPath(
                pathData = addPathNodes(d),
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            )
        }
        for (d in fills) {
            b.addPath(
                pathData = addPathNodes(d),
                fill = SolidColor(Color.Black)
            )
        }
        return b.build()
    }
}
