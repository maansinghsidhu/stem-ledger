package com.northfield.stemledger.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.stemledger.R
import com.northfield.stemledger.domain.EventQuoteSummary
import com.northfield.stemledger.domain.StemAllocationSummary
import com.northfield.stemledger.ui.theme.tabular
import kotlin.math.max

@Composable
fun BunchSurplusCanvas(
    summary: EventQuoteSummary,
    selectedVarietyId: Long?,
    onSelectVariety: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val selectedAllocation = summary.allocations.firstOrNull {
        it.variety.id == selectedVarietyId
    } ?: summary.allocations.firstOrNull()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("card_bunch_surplus_canvas"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            RingAndLegendRow(summary = summary)

            if (summary.allocations.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.canvas_allocation_bar_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                StemAllocationBarCanvas(
                    allocations = summary.allocations,
                    totalPurchasedStems = summary.totalPurchasedStems,
                    selectedVarietyId = selectedAllocation?.variety?.id,
                    onSelectVariety = { id ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectVariety(id)
                    },
                )
                VarietyFilterChipsRow(
                    allocations = summary.allocations,
                    selectedVarietyId = selectedAllocation?.variety?.id,
                    onSelectVariety = { id ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectVariety(id)
                    },
                )
                selectedAllocation?.let { SelectedStemInspectionCard(item = it) }
            }
        }
    }
}

@Composable
private fun RingAndLegendRow(summary: EventQuoteSummary) {
    val netColor = MaterialTheme.colorScheme.primary
    val wasteColor = MaterialTheme.colorScheme.tertiary
    val surplusColor = MaterialTheme.colorScheme.secondary

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        RingGaugeBox(
            summary = summary,
            netColor = netColor,
            wasteColor = wasteColor,
            surplusColor = surplusColor,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.canvas_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            LegendMetricRow(netColor, stringResource(R.string.legend_net_stems), summary.totalNetStems.toString())
            LegendMetricRow(
                wasteColor,
                stringResource(R.string.legend_waste_buffer),
                summary.totalWasteBufferStems.toString(),
            )
            LegendMetricRow(
                surplusColor,
                stringResource(R.string.legend_bunch_surplus),
                summary.totalSurplusStems.toString(),
            )
        }
    }
}

@Composable
private fun RingGaugeBox(
    summary: EventQuoteSummary,
    netColor: Color,
    wasteColor: Color,
    surplusColor: Color,
) {
    val totalPurchased = max(1, summary.totalPurchasedStems).toFloat()
    val netRatio by animateFloatAsState(
        targetValue = (summary.totalNetStems / totalPurchased).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "net_ratio",
    )
    val wasteRatio by animateFloatAsState(
        targetValue = (summary.totalWasteBufferStems / totalPurchased).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "waste_ratio",
    )
    val surplusRatio by animateFloatAsState(
        targetValue = (summary.totalSurplusStems / totalPurchased).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "surplus_ratio",
    )
    val canvasA11y = stringResource(
        R.string.a11y_bunch_surplus_canvas,
        summary.totalNetStems,
        summary.totalWasteBufferStems,
        summary.totalSurplusStems,
        summary.totalBunches,
    )

    Box(
        modifier = Modifier
            .size(156.dp)
            .testTag("canvas_bunch_surplus_ring")
            .semantics { contentDescription = canvasA11y },
        contentAlignment = Alignment.Center,
    ) {
        RingGaugeCanvas(
            netRatio = netRatio,
            wasteRatio = wasteRatio,
            surplusRatio = surplusRatio,
            netColor = netColor,
            wasteColor = wasteColor,
            surplusColor = surplusColor,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = summary.totalPurchasedStems.toString(),
                style = MaterialTheme.typography.headlineMedium.tabular(),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.canvas_bunches_badge, summary.totalBunches),
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RingGaugeCanvas(
    netRatio: Float,
    wasteRatio: Float,
    surplusRatio: Float,
    netColor: Color,
    wasteColor: Color,
    surplusColor: Color,
    trackColor: Color,
) {
    Canvas(modifier = Modifier.size(148.dp)) {
        val strokeWidth = 16.dp.toPx()
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )

        val segments = listOf(netRatio to netColor, wasteRatio to wasteColor, surplusRatio to surplusColor)
        var startAngle = -90f
        for ((ratio, color) in segments) {
            val sweep = ratio * 360f
            if (sweep > 0.5f) {
                drawArc(
                    color = color,
                    startAngle = startAngle,
                    sweepAngle = max(2f, sweep - 3f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                )
                startAngle += sweep
            }
        }
    }
}

@Composable
private fun StemAllocationBarCanvas(
    allocations: List<StemAllocationSummary>,
    totalPurchasedStems: Int,
    selectedVarietyId: Long?,
    onSelectVariety: (Long) -> Unit,
) {
    val totalStemsFloat = max(1, totalPurchasedStems).toFloat()
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val outlineColor = MaterialTheme.colorScheme.onSurface

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("canvas_stem_allocation_bar")
            .pointerInput(allocations, totalStemsFloat) {
                detectTapGestures { offset ->
                    val fraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    var accum = 0f
                    for (item in allocations) {
                        accum += item.purchasedStems.toFloat() / totalStemsFloat
                        if (fraction <= accum) {
                            onSelectVariety(item.variety.id)
                            break
                        }
                    }
                }
            },
    ) {
        val barTop = (size.height - 26.dp.toPx()) / 2f
        val barHeight = 26.dp.toPx()
        drawRoundRect(
            color = trackColor,
            topLeft = Offset(0f, barTop),
            size = Size(size.width, barHeight),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
        )
        var cursorX = 0f
        val gapPx = 3.dp.toPx()
        for (item in allocations) {
            val segWidth = (item.purchasedStems.toFloat() / totalStemsFloat) * size.width
            val drawWidth = max(4f, segWidth - gapPx)
            val toneColor = Color(item.variety.colorTone.swatchArgb)
            drawRoundRect(
                color = toneColor,
                topLeft = Offset(cursorX, barTop + 2.dp.toPx()),
                size = Size(drawWidth, barHeight - 4.dp.toPx()),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            )
            if (selectedVarietyId == item.variety.id) {
                drawRoundRect(
                    color = outlineColor,
                    topLeft = Offset(cursorX, barTop + 1.dp.toPx()),
                    size = Size(drawWidth, barHeight - 2.dp.toPx()),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
            cursorX += segWidth
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VarietyFilterChipsRow(
    allocations: List<StemAllocationSummary>,
    selectedVarietyId: Long?,
    onSelectVariety: (Long) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        allocations.forEach { item ->
            val isSelected = selectedVarietyId == item.variety.id
            val chipShape = RoundedCornerShape(50)
            Row(
                modifier = Modifier
                    .clip(chipShape)
                    .background(
                        if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                    )
                    .border(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        shape = chipShape,
                    )
                    .clickable { onSelectVariety(item.variety.id) }
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("chip_variety_${item.variety.id}"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color(item.variety.colorTone.swatchArgb)),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = item.variety.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
            }
        }
    }
}

@Composable
private fun SelectedStemInspectionCard(item: StemAllocationSummary) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_selected_stem_inspection"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = item.variety.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(
                    R.string.canvas_inspection_detail,
                    item.bunchesNeeded,
                    item.variety.bunchSize,
                    item.purchasedStems,
                    item.netStems,
                    item.wasteBufferStems,
                    item.surplusStems,
                ),
                style = MaterialTheme.typography.bodySmall.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LegendMetricRow(
    dotColor: Color,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.tabular(),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
