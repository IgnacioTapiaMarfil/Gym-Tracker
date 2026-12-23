package com.example.gymtracker.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Iconos de trazo del diseño (24×24). El color lo pone el `tint` de Icon. */
object GymIcons {
    val ChevronLeft = stroke("chevron_left", "M15 5l-7 7 7 7")
    val ChevronRight = stroke("chevron_right", "M9 5l7 7-7 7")
    val ChevronDown = stroke("chevron_down", "M6 9l6 6 6-6")
    val ChevronUp = stroke("chevron_up", "M6 15l6-6 6 6")
    val Info = stroke("info", "M12 3.5a8.5 8.5 0 1 0 0 17a8.5 8.5 0 1 0 0-17M12 11v5.5M12 7.8h.01", width = 1.8f)
    val Search = stroke("search", "M10.5 4a6.5 6.5 0 1 0 0 13a6.5 6.5 0 1 0 0-13M15.5 15.5L20 20")
    val ListLines = stroke("list", "M9 6h11M9 12h11M9 18h11M4.5 6h.01M4.5 12h.01M4.5 18h.01", width = 2.2f)
    val ArrowLeft = stroke("arrow_left", "M19 12H5M12 19l-7-7 7-7")
    val Check = stroke("check", "M5 12.5l4.5 4.5L19 7.5")
    val Plus = stroke("plus", "M12 5v14M5 12h14")
    val Close = stroke("close", "M6 6l12 12M18 6L6 18")
    val Backspace = stroke("backspace", "M9 5h11v14H9l-6-7zM12 9.5l5 5M17 9.5l-5 5")
    val Trash = stroke("trash", "M4 7h16M10 11v6M14 11v6M6 7l1 13h10l1-13M9 7V4h6v3")
    val More = stroke("more", "M12 5h.01M12 12h.01M12 19h.01", width = 3.5f)
    val Today = stroke("today", "M4 5h16v14H4zM4 10h16M10 10v9")
    val Calendar = stroke("calendar", "M4 6h16v14H4zM4 11h16M8 3v4M16 3v4")
    val Templates = stroke("templates", "M5 4h14v5H5zM5 13h6v7H5zM15 13h4v7h-4z")
    val Progress = stroke("progress", "M4 20h16M7 16v-4M12 16V7M17 16v-8")
    val Dumbbell = stroke("dumbbell", "M8 12h8", "M6 7v10", "M3.5 9.5v5", "M18 7v10", "M20.5 9.5v5")
    private fun stroke(name: String, vararg paths: String, width: Float = 2f): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            paths.forEach { d ->
                addPath(
                    pathData = addPathNodes(d),
                    fill = null,
                    stroke = SolidColor(Color.White),
                    strokeLineWidth = width,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }.build()
}
