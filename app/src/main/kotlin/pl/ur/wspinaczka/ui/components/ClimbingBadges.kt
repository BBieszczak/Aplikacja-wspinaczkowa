package pl.ur.wspinaczka.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.SportsGymnastics
import androidx.compose.material.icons.outlined.Terrain
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pl.ur.wspinaczka.data.AscentStyle
import pl.ur.wspinaczka.data.Discipline
import pl.ur.wspinaczka.data.TrendPoint
import pl.ur.wspinaczka.ui.theme.WspinaczkaThemeTokens

@Composable
fun AscentStyleBadge(
    style: AscentStyle,
    modifier: Modifier = Modifier,
) {
    val semantic = WspinaczkaThemeTokens.semantic
    val (bg, fg) = when (style) {
        AscentStyle.OS -> semantic.styleOsContainer to semantic.onStyleOsContainer
        AscentStyle.FL -> semantic.styleFlashContainer to semantic.onStyleFlashContainer
        AscentStyle.RP -> semantic.styleRpContainer to semantic.onStyleRpContainer
    }
    Surface(
        color = bg,
        contentColor = fg,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier,
    ) {
        Text(
            text = style.code,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
fun DisciplinePill(
    discipline: Discipline,
    modifier: Modifier = Modifier,
) {
    val icon = when (discipline) {
        Discipline.ROPE_OUTDOOR -> Icons.Outlined.Terrain
        Discipline.BOULDERING -> Icons.Outlined.Landscape
        Discipline.INDOOR -> Icons.Outlined.SportsGymnastics
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 7.dp, vertical = 3.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(13.dp),
        )
        Text(
            text = discipline.shortLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun GpsSectorLine(
    sector: String,
    gpsTagged: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier,
    ) {
        Icon(
            imageVector = Icons.Outlined.LocationOn,
            contentDescription = if (gpsTagged) "Lokalizacja GPS" else "Obiekt",
            tint = if (gpsTagged) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = sector,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
fun GradeSquareBadge(
    grade: String,
    secondaryGrade: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(width = 62.dp, height = 58.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = grade,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
            )
            Text(
                text = secondaryGrade,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.8f),
                maxLines = 1,
            )
        }
    }
}

@Composable
fun TrendLineCanvas(
    points: List<TrendPoint>,
    actualColor: Color,
    predictionColor: Color,
    gridColor: Color,
    showUncertaintyBand: Boolean,
    modifier: Modifier = Modifier,
) {
    if (points.size < 2) return

    Canvas(modifier = modifier.fillMaxWidth()) {
        val paddingStart = 12.dp.toPx()
        val paddingEnd = 14.dp.toPx()
        val paddingTop = 14.dp.toPx()
        val paddingBottom = 14.dp.toPx()

        val chartWidth = (size.width - paddingStart - paddingEnd).coerceAtLeast(1f)
        val chartHeight = (size.height - paddingTop - paddingBottom).coerceAtLeast(1f)

        val minVal = (points.minOf { it.lowerBound } - 0.35f)
        val maxVal = (points.maxOf { it.upperBound } + 0.35f)
        val valueRange = (maxVal - minVal).coerceAtLeast(0.5f)

        fun xFor(index: Int): Float = paddingStart + chartWidth * (index.toFloat() / (points.size - 1))
        fun yFor(value: Float): Float = paddingTop + chartHeight * (1f - (value - minVal) / valueRange)

        // Poziome linie siatki
        val gridSteps = 3
        for (i in 0..gridSteps) {
            val y = paddingTop + chartHeight * (i.toFloat() / gridSteps)
            drawLine(
                color = gridColor,
                start = Offset(paddingStart, y),
                end = Offset(paddingStart + chartWidth, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
            )
        }

        val lastActualIndex = points.indexOfLast { !it.isPrediction }.coerceAtLeast(0)

        // Strefa niepewności prognozy (nieliniowy model)
        if (showUncertaintyBand && lastActualIndex < points.lastIndex) {
            val bandPath = Path().apply {
                moveTo(xFor(lastActualIndex), yFor(points[lastActualIndex].value))
                for (i in (lastActualIndex + 1)..points.lastIndex) {
                    lineTo(xFor(i), yFor(points[i].upperBound))
                }
                for (i in points.lastIndex downTo (lastActualIndex + 1)) {
                    lineTo(xFor(i), yFor(points[i].lowerBound))
                }
                close()
            }
            drawPath(
                path = bandPath,
                color = predictionColor.copy(alpha = 0.16f),
            )
        }

        // Wypełnienie pod linią historii
        if (lastActualIndex >= 1) {
            val fillPath = Path().apply {
                moveTo(xFor(0), paddingTop + chartHeight)
                for (i in 0..lastActualIndex) {
                    lineTo(xFor(i), yFor(points[i].value))
                }
                lineTo(xFor(lastActualIndex), paddingTop + chartHeight)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(actualColor.copy(alpha = 0.28f), actualColor.copy(alpha = 0.02f)),
                    startY = paddingTop,
                    endY = paddingTop + chartHeight,
                ),
            )
        }

        // Krzywa historyczna
        val actualPath = Path().apply {
            moveTo(xFor(0), yFor(points[0].value))
            for (i in 1..lastActualIndex) {
                lineTo(xFor(i), yFor(points[i].value))
            }
        }
        drawPath(
            path = actualPath,
            color = actualColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        // Linia przerywana prognozy
        if (lastActualIndex < points.lastIndex) {
            val predPath = Path().apply {
                moveTo(xFor(lastActualIndex), yFor(points[lastActualIndex].value))
                for (i in (lastActualIndex + 1)..points.lastIndex) {
                    lineTo(xFor(i), yFor(points[i].value))
                }
            }
            drawPath(
                path = predPath,
                color = predictionColor,
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
                ),
            )
        }

        // Punkty pomiarowe i prognozowane
        points.forEachIndexed { index, point ->
            val center = Offset(xFor(index), yFor(point.value))
            val color = if (point.isPrediction) predictionColor else actualColor
            val radius = if (index == lastActualIndex || index == points.lastIndex) 5.5.dp.toPx() else 3.8.dp.toPx()
            drawCircle(color = Color.White, radius = radius + 1.5.dp.toPx(), center = center)
            drawCircle(color = color, radius = radius, center = center)
        }
    }
}
