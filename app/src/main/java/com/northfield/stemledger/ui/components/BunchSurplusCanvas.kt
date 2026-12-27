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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BunchSurplusCanvas(
    summary: EventQuoteSummary,
    selectedVarietyId: Long?,
    onSelectVariety: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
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

    val netColor = MaterialTheme.colorScheme.primary
    val wasteColor = MaterialTheme.colorScheme.tertiary
    val surplusColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val outlineColor = MaterialTheme.colorScheme.onSurface

    val selectedAllocation: StemAllocationSummary? = summary.allocations.firstOrNull {
        it.variety.id == selectedVarietyId
    } ?: summary.allocations.firstOrNull()

    val canvasA11y = stringResource(
        R.string.a11y_bunch_surplus_canvas,
        summary.totalNetStems,
        summary.totalWasteBufferStems,
        summary.totalSurplusStems,
        summary.totalBunches,
    )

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .testTag("canvas_bunch_surplus_ring")
                        .semantics { contentDescription = canvasA11y },
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(128.dp)) {
                        val strokeWidth = 18.dp.toPx()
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

                        var startAngle = -90f
                        val netSweep = netRatio * 360f
                        if (netSweep > 0.5f) {
                            drawArc(
                                color = netColor,
                                startAngle = startAngle,
                                sweepAngle = max(2f, netSweep - 3f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                            )
                            startAngle += netSweep
                        }

                        val wasteSweep = wasteRatio * 360f
                        if (wasteSweep > 0.5f) {
                            drawArc(
                                color = wasteColor,
                                startAngle = startAngle,
                                sweepAngle = max(2f, wasteSweep - 3f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                            )
                            startAngle += wasteSweep
                        }

                        val surplusSweep = surplusRatio * 360f
                        if (surplusSweep > 0.5f) {
                            drawArc(
                                color = surplusColor,
                                startAngle = startAngle,
                                sweepAngle = max(2f, surplusSweep - 3f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                            )
                        }
                    }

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

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.canvas_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    LegendMetricRow(
                        dotColor = netColor,
                        label = stringResource(R.string.legend_net_stems),
                        value = summary.totalNetStems.toString(),
                    )
                    LegendMetricRow(
                        dotColor = wasteColor,
                        label = stringResource(R.string.legend_waste_buffer),
                        value = summary.totalWasteBufferStems.toString(),
                    )
                    LegendMetricRow(
                        dotColor = surplusColor,
                        label = stringResource(R.string.legend_bunch_surplus),
                        value = summary.totalSurplusStems.toString(),
                    )
                }
            }

            if (summary.allocations.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.canvas_allocation_bar_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                val allocations = summary.allocations
                val totalStemsFloat = max(1, summary.totalPurchasedStems).toFloat()

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp)
                        .testTag("canvas_stem_allocation_bar")
                        .pointerInput(allocations, totalStemsFloat) {
                            detectTapGestures { offset ->
                                val fraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                                var accum = 0f
                                for (item in allocations) {
                                    accum += item.purchasedStems.toFloat() / totalStemsFloat
                                    if (fraction <= accum) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectVariety(item.variety.id)
                                        break
                                    }
                                }
                            }
                        },
                ) {
                    val corner = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset.Zero,
                        size = size,
                        cornerRadius = corner,
                    )

                    var cursorX = 0f
                    val gapPx = 3.dp.toPx()
                    allocations.forEachIndexed { idx, item ->
                        val segWidth = (item.purchasedStems.toFloat() / totalStemsFloat) * size.width
                        val drawWidth = max(4f, segWidth - gapPx)
                        val toneColor = Color(item.variety.colorTone.swatchArgb)
                        val isSelected = selectedAllocation?.variety?.id == item.variety.id

                        drawRoundRect(
                            color = toneColor,
                            topLeft = Offset(cursorX, 2.dp.toPx()),
                            size = Size(drawWidth, size.height - 4.dp.toPx()),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        )
                        if (isSelected) {
                            drawRoundRect(
                                color = outlineColor,
                                topLeft = Offset(cursorX, 1.dp.toPx()),
                                size = Size(drawWidth, size.height - 2.dp.toPx()),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                style = Stroke(width = 2.dp.toPx()),
                            )
                        }
                        cursorX += segWidth
                        if (idx == allocations.lastIndex && cursorX > size.width) {
                            cursorX = size.width
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    allocations.forEach { item ->
                        val isSelected = selectedAllocation?.variety?.id == item.variety.id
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
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectVariety(item.variety.id)
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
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

                selectedAllocation?.let { item ->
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
            }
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
