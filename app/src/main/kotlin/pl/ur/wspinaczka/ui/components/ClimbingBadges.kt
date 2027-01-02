package pl.ur.wspinaczka.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.SportsGymnastics
import androidx.compose.material.icons.outlined.Terrain
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pl.ur.wspinaczka.data.AscentStyle
import pl.ur.wspinaczka.data.CragRegion
import pl.ur.wspinaczka.data.Discipline
import pl.ur.wspinaczka.data.TrendPoint
import pl.ur.wspinaczka.data.isEnglish
import pl.ur.wspinaczka.data.tr
import pl.ur.wspinaczka.ui.theme.WspinaczkaThemeTokens

@Composable
fun AscentStyleBadge(
    style: AscentStyle,
    showFriendlyLabel: Boolean = true,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val isEn = isEnglish()
    val semantic = WspinaczkaThemeTokens.semantic
    val (bg, fg) = when (style) {
        AscentStyle.OS -> semantic.styleOsContainer to semantic.onStyleOsContainer
        AscentStyle.FL -> semantic.styleFlashContainer to semantic.onStyleFlashContainer
        AscentStyle.RP -> semantic.styleRpContainer to semantic.onStyleRpContainer
    }
    val text = if (showFriendlyLabel) style.displayFriendlyBadge(isEn) else style.code

    if (onClick != null) {
        Surface(
            onClick = onClick,
            color = bg,
            contentColor = fg,
            shape = CircleShape,
            modifier = modifier,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            )
        }
    } else {
        Surface(
            color = bg,
            contentColor = fg,
            shape = CircleShape,
            modifier = modifier,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
fun AscentStyleGuideDialog(
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(26.dp),
                )
            }
        },
        title = {
            Text(
                text = tr("Style przejść: OS, FL i RP", "Ascent styles: OS, FL & RP"),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            val isEn = isEnglish()
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = tr(
                        "Wspinacze zapisują nie tylko wycenę drogi, ale też sposób, w jaki udało się ją pokonać bez odpadnięcia:",
                        "Climbers log not only the route grade, but also the style of a clean ascent without falling:",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AscentStyle.entries.forEach { style ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AscentStyleBadge(style = style, showFriendlyLabel = false)
                                Text(
                                    text = "${style.label} — ${style.displayHint(isEn)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Text(
                                text = style.displayDescription(isEn),
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                text = "${tr("Przykład", "Example")}: ${style.displayExample(isEn)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text(tr("Wszystko jasne", "Got it"))
            }
        },
    )
}

@Composable
fun AddCustomLocationDialog(
    initialDiscipline: Discipline = Discipline.ROPE_OUTDOOR,
    onDismiss: () -> Unit,
    onSaveLocation: (CragRegion) -> Unit,
) {
    var discipline by remember { mutableStateOf(initialDiscipline) }
    var regionOrCountry by remember { mutableStateOf("") }
    var sectorOrGym by remember { mutableStateOf("") }
    var rockOrSurface by remember {
        mutableStateOf(if (initialDiscipline == Discipline.INDOOR) "Panel" else "Wapień")
    }
    var coordsInput by remember { mutableStateOf("") }

    val canSave = regionOrCountry.isNotBlank() && sectorOrGym.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddLocationAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(26.dp),
                )
            }
        },
        title = {
            Text(
                text = tr("Dodaj własną lokalizację", "Add custom location"),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            val isEn = isEnglish()
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = tr(
                        "Dodaj dowolny rejon skalny, górski lub ściankę z Polski albo ze świata.",
                        "Add any crag, alpine area, or climbing gym from anywhere in the world.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    Discipline.entries.forEachIndexed { idx, item ->
                        SegmentedButton(
                            selected = discipline == item,
                            onClick = {
                                discipline = item
                                if (item == Discipline.INDOOR && rockOrSurface == "Wapień") {
                                    rockOrSurface = "Panel"
                                } else if (item != Discipline.INDOOR && rockOrSurface == "Panel") {
                                    rockOrSurface = "Wapień"
                                }
                            },
                            shape = SegmentedButtonDefaults.itemShape(idx, Discipline.entries.size),
                            label = { Text(item.displayShortLabel(isEn), style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }

                OutlinedTextField(
                    value = regionOrCountry,
                    onValueChange = { regionOrCountry = it },
                    label = { Text(tr("Region / Kraj / Miasto *", "Region / Country / City *")) },
                    placeholder = { Text(tr("np. Frankenjura (Niemcy), Arco, Gdańsk", "e.g. Frankenjura, Arco, Bishop")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = sectorOrGym,
                    onValueChange = { sectorOrGym = it },
                    label = {
                        Text(
                            if (discipline == Discipline.INDOOR) tr("Nazwa ścianki *", "Gym name *")
                            else tr("Sektor / Skała *", "Sector / Crag *"),
                        )
                    },
                    placeholder = {
                        Text(
                            if (discipline == Discipline.INDOOR) tr("np. Elewator Gdańsk", "e.g. Local Bouldering Gym")
                            else tr("np. Waldkopf, Massone", "e.g. Waldkopf, Massone"),
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = rockOrSurface,
                    onValueChange = { rockOrSurface = it },
                    label = { Text(tr("Typ skały lub obiektu", "Rock or surface type")) },
                    placeholder = { Text(tr("np. Wapień, Granit, Piaskowiec, Panel", "e.g. Limestone, Granite, Sandstone, Indoor")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                if (discipline != Discipline.INDOOR) {
                    OutlinedTextField(
                        value = coordsInput,
                        onValueChange = { coordsInput = it },
                        label = { Text(tr("Współrzędne GPS (opcjonalnie)", "GPS coordinates (optional)")) },
                        placeholder = { Text(tr("np. 45.9177, 10.8867", "e.g. 45.9177, 10.8867")) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = canSave,
                onClick = {
                    val parts = coordsInput.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull() }
                    val lat = parts.getOrNull(0)
                    val lon = parts.getOrNull(1)
                    val cleanRegion = regionOrCountry.trim()
                    val cleanSector = sectorOrGym.trim()
                    val newCrag = CragRegion(
                        id = "custom_${System.currentTimeMillis()}",
                        region = cleanRegion,
                        sector = "$cleanSector · $cleanRegion",
                        discipline = discipline,
                        latitude = lat,
                        longitude = lon,
                        rockType = rockOrSurface.trim().ifEmpty {
                            if (discipline == Discipline.INDOOR) "Panel" else "Skała"
                        },
                        isCustom = true,
                    )
                    onSaveLocation(newCrag)
                },
            ) {
                Text(tr("Dodaj lokalizację", "Add location"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Anuluj", "Cancel"))
            }
        },
    )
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
            text = discipline.displayShortLabel(isEnglish()),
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
            contentDescription = if (gpsTagged) tr("Lokalizacja GPS", "GPS location") else tr("Obiekt", "Venue"),
            tint = if (gpsTagged) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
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

/**
 * Czysty, symetryczny kafelek wyceny zgodny z Apple DESIGN.md (rounded.lg / hairline border).
 */
@Composable
fun GradeSquareBadge(
    grade: String,
    secondaryGrade: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    val semantic = WspinaczkaThemeTokens.semantic
    val badgeShape = RoundedCornerShape(14.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(width = 62.dp, height = 58.dp)
            .clip(badgeShape)
            .background(containerColor)
            .border(1.dp, semantic.hairline, badgeShape),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = grade,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
            )
            Text(
                text = secondaryGrade,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.72f),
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
    val pointHaloColor = MaterialTheme.colorScheme.surfaceContainerLowest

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
                color = predictionColor.copy(alpha = 0.18f),
            )
        }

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
                color = actualColor.copy(alpha = 0.08f),
            )
        }

        val actualPath = Path().apply {
            moveTo(xFor(0), yFor(points[0].value))
            for (i in 1..lastActualIndex) {
                lineTo(xFor(i), yFor(points[i].value))
            }
        }
        drawPath(
            path = actualPath,
            color = actualColor,
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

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
                    width = 2.6.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f)),
                ),
            )
        }

        points.forEachIndexed { index, point ->
            val center = Offset(xFor(index), yFor(point.value))
            val color = if (point.isPrediction) predictionColor else actualColor
            val radius = if (index == lastActualIndex || index == points.lastIndex) 5.5.dp.toPx() else 3.8.dp.toPx()
            drawCircle(color = pointHaloColor, radius = radius + 1.6.dp.toPx(), center = center)
            drawCircle(color = color, radius = radius, center = center)
        }
    }
}
