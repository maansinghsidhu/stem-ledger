package com.northfield.stemledger.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.northfield.stemledger.R
import com.northfield.stemledger.domain.StemVariety
import com.northfield.stemledger.ui.StemLedgerUiState
import com.northfield.stemledger.ui.theme.tabular

@Composable
fun CoolerPullScreen(
    state: StemLedgerUiState,
    onTogglePacked: (StemVariety) -> Unit,
    onToggleUnpackedOnly: (Boolean) -> Unit,
    onResetChecks: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val summary = state.quoteSummary
    val packedBunches = summary?.packedBunches ?: 0
    val totalBunches = summary?.totalBunches ?: 0
    val progress = if (totalBunches > 0) packedBunches.toFloat() / totalBunches.toFloat() else 0f

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_cooler_pull"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "cooler_progress_card") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_cooler_progress"),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.cooler_header_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Text(
                                text = stringResource(
                                    R.string.cooler_progress_detail,
                                    packedBunches,
                                    totalBunches,
                                    summary?.packedStems ?: 0,
                                    summary?.totalPurchasedStems ?: 0,
                                ),
                                style = MaterialTheme.typography.bodyMedium.tabular(),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                        TextButton(
                            onClick = onResetChecks,
                            modifier = Modifier.testTag("btn_reset_cooler_checks"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.padding(end = 4.dp),
                            )
                            Text(text = stringResource(R.string.action_reset))
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = MaterialTheme.colorScheme.surface,
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !state.coolerShowUnpackedOnly,
                            onClick = { onToggleUnpackedOnly(false) },
                            label = { Text(text = stringResource(R.string.cooler_filter_all)) },
                            modifier = Modifier.testTag("chip_cooler_all"),
                        )
                        FilterChip(
                            selected = state.coolerShowUnpackedOnly,
                            onClick = { onToggleUnpackedOnly(true) },
                            label = { Text(text = stringResource(R.string.cooler_filter_remaining)) },
                            modifier = Modifier.testTag("chip_cooler_remaining"),
                        )
                    }
                }
            }
        }

        if (state.coolerGroups.isEmpty()) {
            item(key = "cooler_empty") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_cooler_empty"),
                ) {
                    Text(
                        text = stringResource(R.string.cooler_all_packed_or_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            }
        } else {
            state.coolerGroups.forEach { group ->
                item(key = "tone_header_${group.colorTone.name}") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Color(group.colorTone.swatchArgb)),
                        )
                        Text(
                            text = stringResource(
                                R.string.cooler_tone_group_header,
                                group.colorTone.name,
                                group.packedBunches,
                                group.totalBunches,
                            ),
                            style = MaterialTheme.typography.titleMedium.tabular(),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                items(group.items, key = { it.variety.id }) { allocation ->
                    val packed = allocation.variety.isPacked
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTogglePacked(allocation.variety)
                            }
                            .testTag("row_cooler_stem_${allocation.variety.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (packed) {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = if (packed) {
                                    Icons.Rounded.CheckCircle
                                } else {
                                    Icons.Rounded.RadioButtonUnchecked
                                },
                                contentDescription = stringResource(R.string.a11y_toggle_cooler_packed),
                                tint = if (packed) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                },
                                modifier = Modifier.size(26.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = allocation.variety.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    textDecoration = if (packed) TextDecoration.LineThrough else TextDecoration.None,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = stringResource(
                                        R.string.cooler_item_detail,
                                        allocation.bunchesNeeded,
                                        allocation.variety.bunchSize,
                                        allocation.purchasedStems,
                                        allocation.surplusStems,
                                    ),
                                    style = MaterialTheme.typography.bodySmall.tabular(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (allocation.variety.notes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = allocation.variety.notes,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.tertiary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
