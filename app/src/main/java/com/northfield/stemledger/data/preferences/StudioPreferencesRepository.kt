package com.northfield.stemledger.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(name = "stemledger_prefs")

data class StudioPreferences(
    val dynamicColorEnabled: Boolean = false,
    val activeEventId: Long = 1L,
    val debugProPreview: Boolean = false,
    val defaultFloralMarkup: Double = 3.5,
    val defaultHardgoodsMarkup: Double = 2.0,
    val defaultWastePct: Double = 10.0,
    val widgetSnapshotJson: String = "",
)

class StudioPreferencesRepository(context: Context) {

    private val dataStore = context.applicationContext.studioDataStore

    private object Keys {
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color_enabled")
        val ACTIVE_EVENT_ID = longPreferencesKey("active_event_id")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val DEFAULT_FLORAL_MARKUP = doublePreferencesKey("default_floral_markup")
        val DEFAULT_HARDGOODS_MARKUP = doublePreferencesKey("default_hardgoods_markup")
        val DEFAULT_WASTE_PCT = doublePreferencesKey("default_waste_pct")
        val WIDGET_SNAPSHOT_JSON = stringPreferencesKey("widget_snapshot_json")
    }

    val preferencesFlow: Flow<StudioPreferences> = dataStore.data
        .map { prefs ->
            StudioPreferences(
                dynamicColorEnabled = prefs[Keys.DYNAMIC_COLOR] ?: false,
                activeEventId = prefs[Keys.ACTIVE_EVENT_ID] ?: 1L,
                debugProPreview = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
                defaultFloralMarkup = prefs[Keys.DEFAULT_FLORAL_MARKUP] ?: 3.5,
                defaultHardgoodsMarkup = prefs[Keys.DEFAULT_HARDGOODS_MARKUP] ?: 2.0,
                defaultWastePct = prefs[Keys.DEFAULT_WASTE_PCT] ?: 10.0,
                widgetSnapshotJson = prefs[Keys.WIDGET_SNAPSHOT_JSON] ?: "",
            )
        }
        .flowOn(Dispatchers.IO)

    suspend fun getSnapshot(): StudioPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setActiveEventId(eventId: Long) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.ACTIVE_EVENT_ID] = eventId }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setDefaultTemplates(
        floralMarkup: Double,
        hardgoodsMarkup: Double,
        wastePct: Double,
    ) {
        withContext(Dispatchers.IO) {
            dataStore.edit { prefs ->
                prefs[Keys.DEFAULT_FLORAL_MARKUP] = floralMarkup
                prefs[Keys.DEFAULT_HARDGOODS_MARKUP] = hardgoodsMarkup
                prefs[Keys.DEFAULT_WASTE_PCT] = wastePct
            }
        }
    }

    suspend fun saveWidgetSnapshotJson(json: String) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.WIDGET_SNAPSHOT_JSON] = json }
        }
    }
}
