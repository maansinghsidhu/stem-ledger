package com.northfield.stemledger.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.stemledger.MainActivity
import com.northfield.stemledger.R
import com.northfield.stemledger.data.preferences.StudioPreferencesRepository
import com.northfield.stemledger.domain.EventQuoteSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class CoolerPullWidgetSnapshot(
    val eventName: String = "StemLedger Studio",
    val eventDateLabel: String = "",
    val packedBunches: Int = 0,
    val totalBunches: Int = 0,
    val packedStems: Int = 0,
    val totalStems: Int = 0,
    val remainingVarieties: Int = 0,
)

object CoolerPullWidgetUpdater {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun syncFromSummary(
        context: Context,
        prefsRepo: StudioPreferencesRepository,
        summary: EventQuoteSummary?,
    ) {
        withContext(Dispatchers.IO) {
            val snapshot = if (summary == null) {
                CoolerPullWidgetSnapshot()
            } else {
                CoolerPullWidgetSnapshot(
                    eventName = summary.event.name,
                    eventDateLabel = summary.event.eventDateLabel,
                    packedBunches = summary.packedBunches,
                    totalBunches = summary.totalBunches,
                    packedStems = summary.packedStems,
                    totalStems = summary.totalPurchasedStems,
                    remainingVarieties = summary.allocations.count { !it.variety.isPacked },
                )
            }
            prefsRepo.saveWidgetSnapshotJson(json.encodeToString(snapshot))
            runCatching {
                val manager = GlanceAppWidgetManager(context)
                val ids = manager.getGlanceIds(CoolerPullGlanceWidget::class.java)
                ids.forEach { id ->
                    CoolerPullGlanceWidget().update(context, id)
                }
            }
        }
    }

    suspend fun readSnapshot(context: Context): CoolerPullWidgetSnapshot {
        val raw = StudioPreferencesRepository(context).getSnapshot().widgetSnapshotJson
        if (raw.isBlank()) return CoolerPullWidgetSnapshot()
        return runCatching { json.decodeFromString<CoolerPullWidgetSnapshot>(raw) }
            .getOrDefault(CoolerPullWidgetSnapshot())
    }
}

class CoolerPullGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = CoolerPullWidgetUpdater.readSnapshot(context)
        provideContent {
            GlanceTheme {
                CoolerPullWidgetContent(context = context, snapshot = snapshot)
            }
        }
    }
}

@Composable
private fun CoolerPullWidgetContent(
    context: Context,
    snapshot: CoolerPullWidgetSnapshot,
) {
    val openCoolerIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(MainActivity.EXTRA_INITIAL_TAB, MainActivity.TAB_COOLER)
    }
    val progress = if (snapshot.totalBunches > 0) {
        (snapshot.packedBunches.toFloat() / snapshot.totalBunches.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(Color(0xFFFBF9F5)))
            .clickable(actionStartActivity(openCoolerIntent))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WidgetHeaderRow(context = context, dateLabel = snapshot.eventDateLabel)
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = snapshot.eventName,
            maxLines = 1,
            style = TextStyle(
                color = ColorProvider(Color(0xFF1D211E)),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(modifier = GlanceModifier.height(8.dp))
        LinearProgressIndicator(
            progress = progress,
            modifier = GlanceModifier.fillMaxWidth().height(8.dp),
            color = ColorProvider(Color(0xFF3E6B48)),
            backgroundColor = ColorProvider(Color(0xFFE8E1D3)),
        )
        Spacer(modifier = GlanceModifier.height(8.dp))
        WidgetProgressFooter(context = context, snapshot = snapshot)
    }
}

@Composable
private fun WidgetHeaderRow(context: Context, dateLabel: String) {
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = context.getString(R.string.widget_cooler_header),
            style = TextStyle(
                color = ColorProvider(Color(0xFF8C3B4A)),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(modifier = GlanceModifier.defaultWeight())
        if (dateLabel.isNotBlank()) {
            Text(
                text = dateLabel,
                style = TextStyle(
                    color = ColorProvider(Color(0xFF3E6B48)),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
        }
    }
}

@Composable
private fun WidgetProgressFooter(
    context: Context,
    snapshot: CoolerPullWidgetSnapshot,
) {
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = context.getString(
                R.string.widget_bunches_progress,
                snapshot.packedBunches,
                snapshot.totalBunches,
            ),
            style = TextStyle(
                color = ColorProvider(Color(0xFF1D211E)),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(modifier = GlanceModifier.defaultWeight())
        Text(
            text = context.getString(R.string.widget_remaining_varieties, snapshot.remainingVarieties),
            style = TextStyle(
                color = ColorProvider(Color(0xFF4A524C)),
                fontSize = 12.sp,
            ),
        )
    }
}

class CoolerPullWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CoolerPullGlanceWidget()
}
