package com.example.habisin.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp

enum class HabisinIconKind {
    Home,
    Heart,
    Cart,
    Receipt,
    User,
    Search,
    Pin,
    Chevron,
    Plus,
    Minus,
    Star,
    Clock,
    Box,
    Chart,
    Spark,
    Image,
    Back,
    Trash,
    Check,
    Edit,
    Help,
    Logout,
    Store,
    Eye,
    EyeOff,
}

/**
 * Ikon garis sederhana yang digambar dengan Canvas, mengikuti bentuk ikon di
 * file desain tanpa menambah dependensi ikon baru.
 */
@Composable
fun HabisinIcon(
    kind: HabisinIconKind,
    modifier: Modifier = Modifier,
    size: Dp? = null,
    color: Color = Color.Unspecified,
    filled: Boolean = false,
    contentDescription: String? = null,
) {
    val iconSize = size ?: androidx.compose.ui.res.dimensionResource(com.example.habisin.R.dimen.icon_22)
    val tint = if (color == Color.Unspecified) androidx.compose.material3.MaterialTheme.colorScheme.onSurface else color
    val stroke = Stroke(width = iconSize.value / 12f, cap = StrokeCap.Round)
    val iconModifier =
        modifier
            .size(iconSize)
            .let { base ->
                if (contentDescription != null) {
                    base.semantics { this.contentDescription = contentDescription }
                } else {
                    base
                }
            }
    Canvas(iconModifier) {
        val w = this.size.width
        val h = this.size.height
        fun p(vararg points: Float) = Path().apply {
            moveTo(points[0] / 24f * w, points[1] / 24f * h)
            var i = 2
            while (i < points.size) {
                lineTo(points[i] / 24f * w, points[i + 1] / 24f * h)
                i += 2
            }
        }

        fun draw(path: Path) {
            if (filled) drawPath(path, tint) else drawPath(path, tint, style = stroke)
        }

        when (kind) {
            HabisinIconKind.Home -> {
                draw(p(3.2f, 11.2f, 12f, 3.6f, 20.8f, 11.2f))
                draw(p(5.6f, 10f, 5.6f, 20.4f, 18.4f, 20.4f, 18.4f, 10f))
            }
            HabisinIconKind.Heart -> {
                val path = Path().apply {
                    moveTo(12f / 24f * w, 20.2f / 24f * h)
                    cubicTo(12f / 24f * w, 20.2f / 24f * h, 3.8f / 24f * w, 15.2f / 24f * h, 3.8f / 24f * w, 9.6f / 24f * h)
                    cubicTo(3.8f / 24f * w, 6.4f / 24f * h, 6.3f / 24f * w, 4.8f / 24f * h, 8.7f / 24f * w, 4.8f / 24f * h)
                    cubicTo(10.3f / 24f * w, 4.8f / 24f * h, 11.5f / 24f * w, 5.7f / 24f * h, 12f / 24f * w, 6.7f / 24f * h)
                    cubicTo(12.5f / 24f * w, 5.7f / 24f * h, 13.7f / 24f * w, 4.8f / 24f * h, 15.3f / 24f * w, 4.8f / 24f * h)
                    cubicTo(17.7f / 24f * w, 4.8f / 24f * h, 20.2f / 24f * w, 6.4f / 24f * h, 20.2f / 24f * w, 9.6f / 24f * h)
                    cubicTo(20.2f / 24f * w, 15.2f / 24f * h, 12f / 24f * w, 20.2f / 24f * h, 12f / 24f * w, 20.2f / 24f * h)
                    close()
                }
                draw(path)
            }
            HabisinIconKind.Cart -> {
                draw(p(2.8f, 4.4f, 5.8f, 4.4f, 8.4f, 16f, 18.4f, 16f, 20.4f, 7.4f, 6.4f, 7.4f))
                drawCircle(tint, radius = w * 0.045f, center = androidx.compose.ui.geometry.Offset(9f / 24f * w, 20f / 24f * h))
                drawCircle(tint, radius = w * 0.045f, center = androidx.compose.ui.geometry.Offset(16.8f / 24f * w, 20f / 24f * h))
            }
            HabisinIconKind.Receipt -> {
                draw(p(6f, 3.4f, 18f, 3.4f, 18f, 20.6f, 15f, 18.8f, 12f, 20.6f, 9f, 18.8f, 6f, 20.6f, 6f, 3.4f))
                draw(p(9f, 8.6f, 15f, 8.6f))
                draw(p(9f, 12.6f, 15f, 12.6f))
            }
            HabisinIconKind.User -> {
                drawCircle(tint, radius = w * 0.15f, center = androidx.compose.ui.geometry.Offset(12f / 24f * w, 8f / 24f * h), style = if (filled) androidx.compose.ui.graphics.drawscope.Fill else stroke)
                draw(p(4.8f, 20.6f, 4.8f, 16.6f, 8f, 14.2f, 12f, 14.2f, 16f, 14.2f, 19.2f, 16.6f, 19.2f, 20.6f))
            }
            HabisinIconKind.Search -> {
                drawCircle(tint, radius = w * 0.27f, center = androidx.compose.ui.geometry.Offset(10.8f / 24f * w, 10.8f / 24f * h), style = stroke)
                draw(p(15.6f, 15.6f, 20.6f, 20.6f))
            }
            HabisinIconKind.Pin -> {
                draw(p(12f, 3.6f, 17.2f, 8.8f, 12f, 20f, 6.8f, 8.8f, 12f, 3.6f))
            }
            HabisinIconKind.Chevron -> draw(p(9.4f, 5.6f, 15.4f, 12f, 9.4f, 18.4f))
            HabisinIconKind.Back -> draw(p(14.4f, 4.8f, 7.4f, 12f, 14.4f, 19.2f))
            HabisinIconKind.Plus -> {
                draw(p(12f, 5.4f, 12f, 18.6f))
                draw(p(5.4f, 12f, 18.6f, 12f))
            }
            HabisinIconKind.Minus -> draw(p(5.4f, 12f, 18.6f, 12f))
            HabisinIconKind.Star -> {
                val path = p(
                    12f, 3.4f, 14.7f, 9.1f, 20.8f, 10f, 16.4f, 14.3f, 17.5f, 20.4f,
                    12f, 17.5f, 6.5f, 20.4f, 7.6f, 14.3f, 3.2f, 10f, 9.3f, 9.1f,
                )
                path.close()
                if (filled) drawPath(path, tint) else drawPath(path, tint, style = stroke)
            }
            HabisinIconKind.Clock -> {
                drawCircle(tint, radius = w * 0.34f, center = androidx.compose.ui.geometry.Offset(w / 2, h / 2), style = stroke)
                draw(p(12f, 7.4f, 12f, 12.2f, 15.4f, 14.2f))
            }
            HabisinIconKind.Box -> {
                draw(p(4f, 8f, 12f, 3.8f, 20f, 8f, 20f, 16.4f, 12f, 20.4f, 4f, 16.4f, 4f, 8f))
                draw(p(4f, 8f, 12f, 12.2f, 20f, 8f))
                draw(p(12f, 12.2f, 12f, 20.4f))
            }
            HabisinIconKind.Chart -> {
                draw(p(4.4f, 19.6f, 4.4f, 11f))
                draw(p(9.8f, 19.6f, 9.8f, 5.4f))
                draw(p(15.2f, 19.6f, 15.2f, 13.4f))
                draw(p(20.6f, 19.6f, 20.6f, 8.2f))
            }
            HabisinIconKind.Spark -> {
                val path = p(12f, 3.4f, 13.9f, 9.6f, 20.2f, 11.5f, 13.9f, 13.4f, 12f, 19.6f, 10.1f, 13.4f, 3.8f, 11.5f, 10.1f, 9.6f)
                path.close()
                if (filled) drawPath(path, tint) else drawPath(path, tint, style = stroke)
            }
            HabisinIconKind.Image -> {
                draw(p(3.8f, 5.4f, 20.2f, 5.4f, 20.2f, 18.6f, 3.8f, 18.6f, 3.8f, 5.4f))
                draw(p(3.8f, 15.4f, 8.6f, 10.6f, 12.4f, 14.4f, 15.4f, 11.6f, 20.2f, 16.2f))
            }
            HabisinIconKind.Trash -> {
                draw(p(4.8f, 6.6f, 19.2f, 6.6f))
                draw(p(9f, 6.6f, 9f, 3.8f, 15f, 3.8f, 15f, 6.6f))
                draw(p(6.4f, 6.6f, 7.4f, 20f, 16.6f, 20f, 17.6f, 6.6f))
            }
            HabisinIconKind.Check -> draw(p(5f, 12.6f, 9.8f, 17.4f, 19f, 6.6f))
            HabisinIconKind.Edit -> draw(p(4.4f, 19.6f, 8.2f, 19.6f, 19f, 8.6f, 15.4f, 4.9f, 4.4f, 15.9f, 4.4f, 19.6f))
            HabisinIconKind.Help -> {
                drawCircle(tint, radius = w * 0.34f, center = androidx.compose.ui.geometry.Offset(w / 2, h / 2), style = stroke)
                draw(p(9.6f, 9.4f, 9.6f, 8.2f, 11.2f, 7f, 12.8f, 7.6f, 14f, 8.4f, 14f, 10.2f, 12.6f, 11f, 12.2f, 13f))
                draw(p(12.2f, 16.4f, 12.2f, 16.6f))
            }
            HabisinIconKind.Logout -> {
                draw(p(14.6f, 4.4f, 19f, 4.4f, 19f, 19.6f, 14.6f, 19.6f))
                draw(p(11.6f, 12f, 4.4f, 12f))
                draw(p(7.4f, 8.6f, 4.2f, 12f, 7.4f, 15.4f))
            }
            HabisinIconKind.Store -> {
                draw(p(4f, 9.6f, 20f, 9.6f))
                draw(p(4.8f, 9.6f, 4.8f, 20f, 19.2f, 20f, 19.2f, 9.6f))
                draw(p(9f, 20f, 9f, 14.4f, 15f, 14.4f, 15f, 20f))
            }
            HabisinIconKind.Eye -> {
                draw(p(2.6f, 12f, 6.8f, 6.4f, 12f, 6.4f, 17.2f, 6.4f, 21.4f, 12f, 17.2f, 17.6f, 12f, 17.6f, 6.8f, 17.6f, 2.6f, 12f))
                drawCircle(tint, radius = w * 0.135f, center = androidx.compose.ui.geometry.Offset(w / 2, h / 2), style = stroke)
            }
            HabisinIconKind.EyeOff -> {
                draw(p(2.6f, 12f, 6.8f, 6.4f, 12f, 6.4f, 17.2f, 6.4f, 21.4f, 12f, 17.2f, 17.6f, 12f, 17.6f, 6.8f, 17.6f, 2.6f, 12f))
                drawCircle(tint, radius = w * 0.135f, center = androidx.compose.ui.geometry.Offset(w / 2, h / 2), style = stroke)
                draw(p(4.4f, 4.4f, 19.6f, 19.6f))
            }
        }
    }
}
