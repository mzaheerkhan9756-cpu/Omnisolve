package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SubjectId
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PlusJakartaSans
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun SubjectBadge(
    subject: SubjectId,
    size: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    val cornerRadius = (size.value * 0.25f).dp
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(subject.badgeColor),
        contentAlignment = Alignment.Center
    ) {
        when (subject) {
            SubjectId.MATHEMATICS -> {
                Text(
                    text = "Σ",
                    color = Color.White,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = (size.value * 0.60f).sp
                )
            }
            SubjectId.PHYSICS -> {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.68f)
                )
            }
            SubjectId.CHEMISTRY -> {
                Icon(
                    imageVector = Icons.Rounded.Science,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.64f)
                )
            }
            SubjectId.BIOLOGY -> {
                DnaHelixIcon(
                    color = Color.White,
                    modifier = Modifier.size(size * 0.64f)
                )
            }
            SubjectId.COMPUTER_SCIENCE -> {
                Text(
                    text = "{/}",
                    color = Color.White,
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.34f).sp,
                    letterSpacing = (-0.5).sp
                )
            }
        }
    }
}

@Composable
private fun DnaHelixIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.11f
        val path1 = Path()
        val path2 = Path()
        val steps = 20

        // Diagonal DNA double helix from bottom-left to top-right
        for (i in 0..steps) {
            val t = i / steps.toFloat()
            val baseX = w * (0.18f + 0.64f * t)
            val baseY = h * (0.82f - 0.64f * t)
            val amp = w * 0.16f * sin(t * 2.0 * PI).toFloat()
            // Perpendicular direction (normal to bottom-left -> top-right)
            val nx = -0.707f
            val ny = -0.707f

            val x1 = baseX + nx * amp
            val y1 = baseY + ny * amp
            val x2 = baseX - nx * amp
            val y2 = baseY - ny * amp

            if (i == 0) {
                path1.moveTo(x1, y1)
                path2.moveTo(x2, y2)
            } else {
                path1.lineTo(x1, y1)
                path2.lineTo(x2, y2)
            }

            if (i in listOf(3, 6, 14, 17)) {
                drawLine(
                    color = color.copy(alpha = 0.85f),
                    start = Offset(x1, y1),
                    end = Offset(x2, y2),
                    strokeWidth = stroke * 0.72f,
                    cap = StrokeCap.Round
                )
            }
        }

        drawPath(path1, color = color, style = Stroke(width = stroke, cap = StrokeCap.Round))
        drawPath(path2, color = color, style = Stroke(width = stroke, cap = StrokeCap.Round))
    }
}
