package com.northfield.stemledger.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.stemledger.R
import com.northfield.stemledger.ui.StemLedgerUiState
import com.northfield.stemledger.ui.components.BunchSurplusCanvas
import com.northfield.stemledger.ui.theme.tabular
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun WholesaleSurplusScreen(
    state: StemLedgerUiState,
    onSelectVariety: (Long) -> Unit,
    onUpdatePricing: (Double?, Double?, Double?, Double?, Double?) -> Unit,
    onShareOrder: () -> Unit,
    onExportCsv: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val summary = state.quoteSummary
    val event = state.activeEvent

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_wholesale_surplus"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (summary == null || event == null) {
            item(key = "wholesale_empty") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.wholesale_empty_state),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            }
            return@LazyColumn
        }

        item(key = "canvas_surplus") {
            BunchSurplusCanvas(
                summary = summary,
                selectedVarietyId = state.selectedVarietyId,
                onSelectVariety = onSelectVariety,
            )
        }

        item(key = "markup_controls") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_markup_engine_controls"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.wholesale_engine_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    ParameterSliderRow(
                        label = stringResource(
                            R.string.slider_waste_pct,
                            event.wasteShrinkagePct.roundToInt(),
                        ),
                        value = event.wasteShrinkagePct.toFloat(),
                        range = 0f..30f,
                        testTag = "slider_waste_pct",
                        onValueChange = { next ->
                            onUpdatePricing(next.roundToInt().toDouble(), null, null, null, null)
                        },
                    )

                    ParameterSliderRow(
                        label = stringResource(
                            R.string.slider_floral_markup,
                            String.format(Locale.US, "%.1f", event.floralMarkupMultiplier),
                        ),
                        value = event.floralMarkupMultiplier.toFloat(),
                        range = 2.0f..5.0f,
                        testTag = "slider_floral_markup",
                        onValueChange = { next ->
                            val snapped = (next * 2f).roundToInt() / 2.0
                            onUpdatePricing(null, snapped, null, null, null)
                        },
                    )

                    ParameterSliderRow(
                        label = stringResource(
                            R.string.slider_hardgoods_markup,
                            String.format(Locale.US, "%.1f", event.hardgoodsMarkupMultiplier),
                        ),
                        value = event.hardgoodsMarkupMultiplier.toFloat(),
                        range = 1.0f..3.5f,
                        testTag = "slider_hardgoods_markup",
                        onValueChange = { next ->
                            val snapped = (next * 2f).roundToInt() / 2.0
                            onUpdatePricing(null, null, snapped, null, null)
                        },
                    )

                    ParameterSliderRow(
                        label = stringResource(
                            R.string.slider_labor_pct,
                            event.laborPct.roundToInt(),
                        ),
                        value = event.laborPct.toFloat(),
                        range = 0f..45f,
                        testTag = "slider_labor_pct",
                        onValueChange = { next ->
                            onUpdatePricing(null, null, null, next.roundToInt().toDouble(), null)
                        },
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    QuoteLineRow(
                        label = stringResource(R.string.quote_floral_retail),
                        value = "$${fmtMoney(summary.floralRetailSubtotal)}",
                    )
                    QuoteLineRow(
                        label = stringResource(R.string.quote_hardgoods_retail),
                        value = "$${fmtMoney(summary.hardgoodsRetailSubtotal)}",
                    )
                    QuoteLineRow(
                        label = stringResource(R.string.quote_labor_fee),
                        value = "$${fmtMoney(summary.laborFee)}",
                    )
                    QuoteLineRow(
                        label = stringResource(R.string.quote_strike_fee),
                        value = "$${fmtMoney(summary.strikeFee)}",
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.quote_grand_total),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "$${fmtMoney(summary.grandRetailTotal)}",
                            style = MaterialTheme.typography.headlineSmall.tabular(),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("text_grand_retail_total"),
                        )
                    }
                    Text(
                        text = stringResource(
                            R.string.quote_margin_note,
                            fmtMoney(summary.stemWholesaleCost + summary.hardgoodsWholesaleCost),
                            String.format(Locale.US, "%.1f", summary.grossMarginPct),
                        ),
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }

        item(key = "share_actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onShareOrder,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_share_wholesaler_order"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 6.dp),
                    )
                    Text(
                        text = stringResource(R.string.action_share_order),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                OutlinedButton(
                    onClick = onExportCsv,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_export_cost_csv"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TableChart,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 6.dp),
                    )
                    Text(
                        text = stringResource(R.string.action_export_csv),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        item(key = "ledger_heading") {
            Text(
                text = stringResource(R.string.wholesale_ledger_heading),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        items(summary.allocations, key = { it.variety.id }) { item ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_wholesale_row_${item.variety.id}"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.variety.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(
                                R.string.wholesale_row_detail,
                                item.netStems,
                                item.wasteBufferStems,
                                item.variety.bunchSize,
                                item.surplusStems,
                            ),
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = stringResource(R.string.wholesale_row_bunches, item.bunchesNeeded),
                            style = MaterialTheme.typography.labelLarge.tabular(),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "$${fmtMoney(item.wholesaleCost)}",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ParameterSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    testTag: String,
    onValueChange: (Float) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.tabular(),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun QuoteLineRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.tabular(),
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

private fun fmtMoney(value: Double): String = String.format(Locale.US, "%.2f", value)
