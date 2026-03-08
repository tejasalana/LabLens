package com.codesudoku.lablens.ui.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codesudoku.lablens.domain.model.HealthParameterWithDate
import com.codesudoku.lablens.ui.util.toDisplayDate
import com.codesudoku.lablens.ui.util.toShortDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToRecords: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val groups by viewModel.parameterGroups.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { onNavigateToRecords(viewModel.profileId) }) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Records")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        if (groups.isEmpty()) {
            Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No data yet", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Upload a lab report to see your health dashboard",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { onNavigateToRecords(viewModel.profileId) }) {
                        Text("Upload Report")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(groups, key = { it.name }) { group ->
                    ParameterCard(group)
                }
            }
        }
    }
}

// ── Parameter Card ────────────────────────────────────────────────────────────

@Composable
private fun ParameterCard(group: ParameterGroup) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header row: name + optimal range badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = group.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (group.unit.isNotBlank()) {
                        Text(
                            text = group.unit,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (group.optimalMin != null || group.optimalMax != null) {
                    val rangeText = when {
                        group.optimalMin != null && group.optimalMax != null ->
                            "${group.optimalMin} – ${group.optimalMax}"
                        group.optimalMin != null -> "> ${group.optimalMin}"
                        else -> "< ${group.optimalMax}"
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Optimal: $rangeText",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            if (group.entries.size == 1) {
                SingleValueDisplay(group.entries.first(), group.unit)
            } else {
                ParameterLineChart(
                    entries = group.entries,
                    optimalMin = group.optimalMin,
                    optimalMax = group.optimalMax,
                    modifier = Modifier.fillMaxWidth().height(200.dp)
                )
            }

            if (group.hasRangeMismatch) {
                Spacer(Modifier.height(8.dp))
                RangeMismatchTable(group)
            }
        }
    }
}

// ── Single value (only one record) ───────────────────────────────────────────

@Composable
private fun SingleValueDisplay(entry: HealthParameterWithDate, unit: String) {
    val inRange = entry.isInRange
    val valueColor = if (inRange) Color(0xFF2E7D32) else Color(0xFFC62828)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "${entry.value} $unit",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
            Text(
                text = "Checkup: ${entry.checkupDate.toDisplayDate()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            color = if (inRange) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = if (inRange) "Normal" else "Abnormal",
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                color = valueColor,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

// ── Range mismatch table ──────────────────────────────────────────────────────

@Composable
private fun RangeMismatchTable(group: ParameterGroup) {
    Surface(color = Color(0xFFFFF8E1), shape = RoundedCornerShape(8.dp)) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = "⚠ Reference range varies across records",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFF57F17)
            )
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                TableCell("Date", weight = 1.5f, header = true)
                TableCell("Value", weight = 1f, header = true)
                TableCell("Ref Range", weight = 2f, header = true)
            }
            group.entries.forEach { e ->
                val range = when {
                    e.optimalMin != null && e.optimalMax != null -> "${e.optimalMin} – ${e.optimalMax}"
                    e.optimalMin != null -> "> ${e.optimalMin}"
                    e.optimalMax != null -> "< ${e.optimalMax}"
                    else -> "—"
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    TableCell(e.checkupDate.toShortDate(), weight = 1.5f)
                    TableCell(e.value.toString(), weight = 1f)
                    TableCell(range, weight = 2f)
                }
            }
        }
    }
}

@Composable
private fun RowScope.TableCell(text: String, weight: Float, header: Boolean = false) {
    Text(
        text = text,
        modifier = Modifier.weight(weight),
        style = if (header) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodySmall,
        fontWeight = if (header) FontWeight.Bold else FontWeight.Normal
    )
}

// ── Line Chart ────────────────────────────────────────────────────────────────

@Composable
fun ParameterLineChart(
    entries: List<HealthParameterWithDate>,
    optimalMin: Float?,
    optimalMax: Float?,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary,
    rangeColor: Color = Color(0x3343A047)
) {

    val density = LocalDensity.current
    val labelTextSize = with(density) { 10.sp.toPx() }
    val textColor = MaterialTheme.colorScheme.onSurface
    val textColorInt = with(textColor) {
        android.graphics.Color.argb(
            (alpha * 255).toInt(),
            (red * 255).toInt(),
            (green * 255).toInt(),
            (blue * 255).toInt()
        )
    }

    val values = entries.map { it.value }
    val allValues = buildList {
        addAll(values)
        optimalMin?.let { add(it) }
        optimalMax?.let { add(it) }
    }
    val dataMin = allValues.minOrNull() ?: 0f
    val dataMax = allValues.maxOrNull() ?: 1f
    val pad = (dataMax - dataMin) * 0.15f
    val yMin = (dataMin - pad).coerceAtLeast(0f)
    val yMax = dataMax + pad

    Canvas(modifier = modifier) {
        val leftPad = 52.dp.toPx()
        val rightPad = 12.dp.toPx()
        val topPad = 20.dp.toPx()
        val bottomPad = 38.dp.toPx()
        val chartW = size.width - leftPad - rightPad
        val chartH = size.height - topPad - bottomPad
        val n = entries.size

        fun xOf(i: Int) = leftPad + i * (chartW / (n - 1).coerceAtLeast(1))
        fun yOf(v: Float) = topPad + chartH * (1f - (v - yMin) / (yMax - yMin).coerceAtLeast(0.001f))

        val paint = android.graphics.Paint().apply {
            textSize = labelTextSize
            color = textColorInt
            isAntiAlias = true
        }

        // ── Optimal range band ────────────────────────────────────────────────
        if (optimalMin != null && optimalMax != null) {
            val bandTop = yOf(optimalMax)
            val bandBot = yOf(optimalMin)
            drawRect(
                color = rangeColor,
                topLeft = Offset(leftPad, bandTop),
                size = Size(chartW, bandBot - bandTop)
            )
            val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 4f))
            drawLine(Color(0xFF43A047), Offset(leftPad, bandTop),
                Offset(leftPad + chartW, bandTop), 1.dp.toPx(), pathEffect = dash)
            drawLine(Color(0xFF43A047), Offset(leftPad, bandBot),
                Offset(leftPad + chartW, bandBot), 1.dp.toPx(), pathEffect = dash)
        }

        // ── Y-axis grid + labels ──────────────────────────────────────────────
        repeat(5) { i ->
            val v = yMin + (yMax - yMin) * i / 4f
            val y = yOf(v)
            drawLine(Color(0x20000000), Offset(leftPad, y), Offset(leftPad + chartW, y), 1f)
            drawContext.canvas.nativeCanvas.drawText(
                "%.1f".format(v),
                leftPad - 4.dp.toPx(), y + labelTextSize / 3f,
                paint.apply { textAlign = android.graphics.Paint.Align.RIGHT }
            )
        }

        // ── Line path ─────────────────────────────────────────────────────────
        if (n >= 2) {
            val path = Path()
            entries.forEachIndexed { i, e ->
                val x = xOf(i); val y = yOf(e.value)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, lineColor, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
        }

        // ── Data points + labels ──────────────────────────────────────────────
        entries.forEachIndexed { i, e ->
            val x = xOf(i); val y = yOf(e.value)
            val dot = if (e.isInRange) Color(0xFF2E7D32) else Color(0xFFC62828)

            drawCircle(Color.White, 6.dp.toPx(), Offset(x, y))
            drawCircle(dot, 4.dp.toPx(), Offset(x, y))

            // Value above dot
            drawContext.canvas.nativeCanvas.drawText(
                "%.1f".format(e.value), x, y - 8.dp.toPx(),
                paint.apply { textAlign = android.graphics.Paint.Align.CENTER }
            )

            // Date on x-axis (skip alternating when crowded)
            if (n <= 5 || i % 2 == 0) {
                drawContext.canvas.nativeCanvas.drawText(
                    e.checkupDate.toShortDate(), x, size.height - 4.dp.toPx(),
                    paint.apply { textAlign = android.graphics.Paint.Align.CENTER }
                )
            }
        }
    }
}

