package com.northfield.stemledger.ui

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.stemledger.data.ai.FloralAiRepository
import com.northfield.stemledger.data.billing.PlayBillingManager
import com.northfield.stemledger.data.export.BackupJsonManager
import com.northfield.stemledger.data.export.FloralPdfExporter
import com.northfield.stemledger.data.local.AiHistoryEntity
import com.northfield.stemledger.data.local.ArrangementRecipeEntity
import com.northfield.stemledger.data.local.EventEntity
import com.northfield.stemledger.data.local.PriceHistoryEntity
import com.northfield.stemledger.data.local.RecipeStemLineEntity
import com.northfield.stemledger.data.local.StarterStudioSeeder
import com.northfield.stemledger.data.local.StemLedgerDatabase
import com.northfield.stemledger.data.local.StemVarietyEntity
import com.northfield.stemledger.data.local.toDomain
import com.northfield.stemledger.data.local.toEntity
import com.northfield.stemledger.data.preferences.StudioPreferences
import com.northfield.stemledger.data.preferences.StudioPreferencesRepository
import com.northfield.stemledger.data.remote.CloudSyncRepository
import com.northfield.stemledger.data.remote.CloudSyncState
import com.northfield.stemledger.domain.AiParseMode
import com.northfield.stemledger.domain.ArrangementRecipe
import com.northfield.stemledger.domain.BillingState
import com.northfield.stemledger.domain.CoolerPullGroup
import com.northfield.stemledger.domain.CsvSanitizer
import com.northfield.stemledger.domain.EventQuoteSummary
import com.northfield.stemledger.domain.MoodboardSubstitutionResult
import com.northfield.stemledger.domain.RecipeStemLine
import com.northfield.stemledger.domain.StemColorTone
import com.northfield.stemledger.domain.StemVariety
import com.northfield.stemledger.domain.WeddingEvent
import com.northfield.stemledger.domain.WholesaleBunchEngine
import com.northfield.stemledger.widget.CoolerPullWidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.math.max

enum class StudioWorkbenchTab {
    RECIPES,
    WHOLESALE,
    COOLER,
    TOOLS,
}

data class StemLedgerUiState(
    val isLoading: Boolean = true,
    val activeTab: StudioWorkbenchTab = StudioWorkbenchTab.RECIPES,
    val events: List<WeddingEvent> = emptyList(),
    val activeEvent: WeddingEvent? = null,
    val recipes: List<ArrangementRecipe> = emptyList(),
    val lines: List<RecipeStemLine> = emptyList(),
    val varieties: List<StemVariety> = emptyList(),
    val quoteSummary: EventQuoteSummary? = null,
    val coolerGroups: List<CoolerPullGroup> = emptyList(),
    val selectedVarietyId: Long? = null,
    val coolerShowUnpackedOnly: Boolean = false,
    val preferences: StudioPreferences = StudioPreferences(),
    val billingState: BillingState = BillingState(),
    val cloudSyncState: CloudSyncState = CloudSyncState(),
    val aiResult: MoodboardSubstitutionResult? = null,
    val isAiBusy: Boolean = false,
    val priceHistory: List<PriceHistoryEntity> = emptyList(),
    val showPaywallSheet: Boolean = false,
    val showNewRecipeDialog: Boolean = false,
)

sealed interface StudioSideEffect {
    data class ShowMessage(val message: String) : StudioSideEffect
    data class ShareText(val subject: String, val body: String) : StudioSideEffect
    data class ShareFile(val file: File, val mimeType: String, val subject: String) : StudioSideEffect
}

class StemLedgerViewModel @JvmOverloads constructor(
    application: Application,
    private val db: StemLedgerDatabase = StemLedgerDatabase.getInstance(application),
    private val prefsRepo: StudioPreferencesRepository = StudioPreferencesRepository(application),
) : AndroidViewModel(application) {

    private val dao = db.dao()
    private val billingManager = PlayBillingManager(application, prefsRepo)
    private val aiRepo = FloralAiRepository(application)
    private val cloudSyncRepo = CloudSyncRepository(application, dao)
    private val json = Json { ignoreUnknownKeys = true }

    private val activeTabFlow = MutableStateFlow(StudioWorkbenchTab.RECIPES)
    private val selectedVarietyIdFlow = MutableStateFlow<Long?>(null)
    private val coolerUnpackedOnlyFlow = MutableStateFlow(false)
    private val aiResultFlow = MutableStateFlow<MoodboardSubstitutionResult?>(null)
    private val aiBusyFlow = MutableStateFlow(false)
    private val paywallSheetFlow = MutableStateFlow(false)
    private val newRecipeDialogFlow = MutableStateFlow(false)
    private val isSeededFlow = MutableStateFlow(false)

    private val _sideEffects = MutableSharedFlow<StudioSideEffect>(extraBufferCapacity = 8)
    val sideEffects = _sideEffects.asSharedFlow()

    private val coreDataFlow = combine(
        dao.observeEvents(),
        dao.observeRecipes(),
        dao.observeLines(),
        dao.observeVarieties(),
        prefsRepo.preferencesFlow,
    ) { eventEntities, recipeEntities, lineEntities, varietyEntities, prefs ->
        val events = eventEntities.map { it.toDomain() }
        val recipes = recipeEntities.map { it.toDomain() }
        val lines = lineEntities.map { it.toDomain() }
        val varieties = varietyEntities.map { it.toDomain() }
        val activeEvent = events.firstOrNull { it.id == prefs.activeEventId } ?: events.firstOrNull()
        val summary = activeEvent?.let {
            WholesaleBunchEngine.calculateEventQuote(it, recipes, lines, varieties)
        }
        CoreStudioSnapshot(
            events = events,
            activeEvent = activeEvent,
            recipes = recipes.filter { activeEvent == null || it.eventId == activeEvent.id },
            lines = lines,
            varieties = varieties,
            summary = summary,
            prefs = prefs,
        )
    }

    private val uiFlagsFlow = combine(
        activeTabFlow,
        selectedVarietyIdFlow,
        coolerUnpackedOnlyFlow,
        paywallSheetFlow,
        newRecipeDialogFlow,
    ) { tab, selectedVar, unpackedOnly, showPaywall, showNewRecipe ->
        UiFlagsSnapshot(
            activeTab = tab,
            selectedVarietyId = selectedVar,
            coolerUnpackedOnly = unpackedOnly,
            showPaywallSheet = showPaywall,
            showNewRecipeDialog = showNewRecipe,
        )
    }

    val uiState: StateFlow<StemLedgerUiState> = combine(
        coreDataFlow,
        uiFlagsFlow,
        billingManager.billingState,
        cloudSyncRepo.syncState,
        combine(aiResultFlow, aiBusyFlow, dao.observePriceHistory(), isSeededFlow) { aiRes, busy, hist, seeded ->
            AuxStudioSnapshot(aiRes, busy, hist, seeded)
        },
    ) { core, flags, billing, sync, aux ->
        val coolerGroups = core.summary?.let { summary ->
            val filtered = if (flags.coolerUnpackedOnly) {
                summary.allocations.filter { !it.variety.isPacked }
            } else {
                summary.allocations
            }
            WholesaleBunchEngine.groupCoolerPullByTone(filtered)
        }.orEmpty()

        StemLedgerUiState(
            isLoading = !aux.isSeeded && core.events.isEmpty(),
            activeTab = flags.activeTab,
            events = core.events,
            activeEvent = core.activeEvent,
            recipes = core.recipes,
            lines = core.lines,
            varieties = core.varieties,
            quoteSummary = core.summary,
            coolerGroups = coolerGroups,
            selectedVarietyId = flags.selectedVarietyId,
            coolerShowUnpackedOnly = flags.coolerUnpackedOnly,
            preferences = core.prefs,
            billingState = billing,
            cloudSyncState = sync,
            aiResult = aux.aiResult,
            isAiBusy = aux.isAiBusy,
            priceHistory = aux.priceHistory,
            showPaywallSheet = flags.showPaywallSheet,
            showNewRecipeDialog = flags.showNewRecipeDialog,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StemLedgerUiState(),
    )

    init {
        viewModelScope.launch {
            val seededEventId = StarterStudioSeeder.seedIfEmpty(dao)
            val currentPrefs = prefsRepo.getSnapshot()
            if (currentPrefs.activeEventId <= 0L) {
                prefsRepo.setActiveEventId(seededEventId)
            }
            isSeededFlow.value = true
        }
        viewModelScope.launch {
            coreDataFlow.collect { snapshot ->
                CoolerPullWidgetUpdater.syncFromSummary(
                    context = getApplication(),
                    prefsRepo = prefsRepo,
                    summary = snapshot.summary,
                )
            }
        }
    }

    fun selectTab(tab: StudioWorkbenchTab) {
        activeTabFlow.value = tab
    }

    fun handleIntentRoute(routeExtra: String?) {
        when (routeExtra) {
            "cooler" -> activeTabFlow.value = StudioWorkbenchTab.COOLER
            "new_recipe" -> {
                activeTabFlow.value = StudioWorkbenchTab.RECIPES
                newRecipeDialogFlow.value = true
            }
        }
    }

    fun onAppResumed() {
        billingManager.refreshPurchasesOnResume()
        cloudSyncRepo.refreshAuthState()
    }

    fun selectVarietyForInspection(varietyId: Long) {
        selectedVarietyIdFlow.value = varietyId
    }

    fun toggleCoolerUnpackedOnly(unpackedOnly: Boolean) {
        coolerUnpackedOnlyFlow.value = unpackedOnly
    }

    fun toggleRecipeExpanded(recipe: ArrangementRecipe) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateRecipeExpanded(recipe.id, !recipe.isExpanded)
        }
    }

    fun adjustRecipeQuantity(recipe: ArrangementRecipe, delta: Int) {
        val nextQty = max(0, recipe.quantity + delta)
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertRecipe(recipe.copy(quantity = nextQty).toEntity())
        }
    }

    fun updateRecipeHardgoodsCost(recipe: ArrangementRecipe, cost: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertRecipe(recipe.copy(hardgoodsCostPerUnit = max(0.0, cost)).toEntity())
        }
    }

    fun setShowNewRecipeDialog(show: Boolean) {
        newRecipeDialogFlow.value = show
    }

    fun createRecipe(
        title: String,
        category: String,
        quantity: Int,
        hardgoodsCostPerUnit: Double,
        initialVarietyId: Long?,
        initialStemsPerUnit: Int,
    ) {
        val eventId = uiState.value.activeEvent?.id ?: return
        val cleanTitle = title.trim().ifBlank { "Custom Arrangement" }
        val cleanCategory = category.trim().ifBlank { "Centerpiece" }
        viewModelScope.launch(Dispatchers.IO) {
            val newId = dao.upsertRecipe(
                ArrangementRecipeEntity(
                    eventId = eventId,
                    title = cleanTitle,
                    category = cleanCategory,
                    quantity = max(1, quantity),
                    hardgoodsCostPerUnit = max(0.0, hardgoodsCostPerUnit),
                    isExpanded = true,
                    sortOrder = uiState.value.recipes.size,
                ),
            )
            if (initialVarietyId != null && initialStemsPerUnit > 0) {
                dao.upsertLine(
                    RecipeStemLineEntity(
                        recipeId = newId,
                        varietyId = initialVarietyId,
                        stemsPerUnit = initialStemsPerUnit,
                    ),
                )
            }
            newRecipeDialogFlow.value = false
        }
    }

    fun deleteRecipe(recipeId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteRecipeById(recipeId)
        }
    }

    fun adjustStemLine(line: RecipeStemLine, delta: Int) {
        val next = line.stemsPerUnit + delta
        viewModelScope.launch(Dispatchers.IO) {
            if (next <= 0) {
                dao.deleteLineById(line.id)
            } else {
                dao.upsertLine(line.copy(stemsPerUnit = next).toEntity())
            }
        }
    }

    fun addStemLineToRecipe(recipeId: Long, varietyId: Long, stemsPerUnit: Int) {
        if (stemsPerUnit <= 0) return
        viewModelScope.launch(Dispatchers.IO) {
            val existing = uiState.value.lines.firstOrNull {
                it.recipeId == recipeId && it.varietyId == varietyId
            }
            if (existing != null) {
                dao.upsertLine(existing.copy(stemsPerUnit = existing.stemsPerUnit + stemsPerUnit).toEntity())
            } else {
                dao.upsertLine(
                    RecipeStemLineEntity(
                        recipeId = recipeId,
                        varietyId = varietyId,
                        stemsPerUnit = stemsPerUnit,
                    ),
                )
            }
        }
    }

    fun addStemVariety(
        name: String,
        colorTone: StemColorTone,
        bunchSize: Int,
        wholesaleBunchCost: Double,
        notes: String = "",
    ) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        val safeBunch = max(1, bunchSize)
        val safeCost = max(0.0, wholesaleBunchCost)
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertVariety(
                StemVarietyEntity(
                    name = cleanName,
                    colorTone = colorTone.name,
                    bunchSize = safeBunch,
                    wholesaleBunchCost = safeCost,
                    notes = notes.trim(),
                ),
            )
            dao.upsertPriceHistory(
                PriceHistoryEntity(
                    varietyName = cleanName,
                    bunchSize = safeBunch,
                    wholesaleBunchCost = safeCost,
                    recordedAtEpochMs = System.currentTimeMillis(),
                ),
            )
        }
    }

    fun toggleVarietyPacked(variety: StemVariety) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateVarietyPacked(variety.id, !variety.isPacked)
        }
    }

    fun clearAllCoolerChecks() {
        viewModelScope.launch(Dispatchers.IO) {
            dao.clearAllPackedFlags()
        }
    }

    fun updateActiveEventPricing(
        wasteShrinkagePct: Double? = null,
        floralMarkupMultiplier: Double? = null,
        hardgoodsMarkupMultiplier: Double? = null,
        laborPct: Double? = null,
        strikeFee: Double? = null,
    ) {
        val event = uiState.value.activeEvent ?: return
        val updated = event.copy(
            wasteShrinkagePct = wasteShrinkagePct?.coerceIn(0.0, 100.0) ?: event.wasteShrinkagePct,
            floralMarkupMultiplier = floralMarkupMultiplier?.coerceIn(1.0, 10.0) ?: event.floralMarkupMultiplier,
            hardgoodsMarkupMultiplier = hardgoodsMarkupMultiplier?.coerceIn(1.0, 10.0)
                ?: event.hardgoodsMarkupMultiplier,
            laborPct = laborPct?.coerceIn(0.0, 100.0) ?: event.laborPct,
            strikeFee = strikeFee?.coerceAtLeast(0.0) ?: event.strikeFee,
        )
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertEvent(updated.toEntity())
        }
    }

    fun selectEvent(eventId: Long) {
        viewModelScope.launch {
            prefsRepo.setActiveEventId(eventId)
        }
    }

    fun createNewEvent(name: String, clientName: String, dateLabel: String) {
        val isPro = uiState.value.billingState.isPro
        if (!isPro && uiState.value.events.isNotEmpty()) {
            paywallSheetFlow.value = true
            return
        }
        val prefs = uiState.value.preferences
        viewModelScope.launch(Dispatchers.IO) {
            val id = dao.upsertEvent(
                EventEntity(
                    name = name.trim().ifBlank { "New Wedding Event" },
                    clientName = clientName.trim().ifBlank { "Studio Client" },
                    eventDateLabel = dateLabel.trim().ifBlank { "TBD" },
                    wasteShrinkagePct = prefs.defaultWastePct,
                    floralMarkupMultiplier = prefs.defaultFloralMarkup,
                    hardgoodsMarkupMultiplier = prefs.defaultHardgoodsMarkup,
                ),
            )
            prefsRepo.setActiveEventId(id)
        }
    }

    fun shareWholesalerOrder() {
        val event = uiState.value.activeEvent ?: return
        val summary = uiState.value.quoteSummary ?: return
        val text = CsvSanitizer.buildWholesalerOrderText(event, summary)
        _sideEffects.tryEmit(StudioSideEffect.ShareText("Wholesale Order — ${event.name}", text))
    }

    fun exportCostCsv() {
        val event = uiState.value.activeEvent ?: return
        val summary = uiState.value.quoteSummary ?: return
        val csv = CsvSanitizer.buildEventCostCsv(event, uiState.value.recipes, summary)
        viewModelScope.launch(Dispatchers.IO) {
            val dir = File(getApplication<Application>().cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, "stemledger_cost_${event.id}.csv")
            file.writeText(csv)
            _sideEffects.emit(StudioSideEffect.ShareFile(file, "text/csv", "StemLedger CSV — ${event.name}"))
        }
    }

    fun exportClientProposalPdf() {
        if (!uiState.value.billingState.isPro) {
            paywallSheetFlow.value = true
            return
        }
        val event = uiState.value.activeEvent ?: return
        val summary = uiState.value.quoteSummary ?: return
        viewModelScope.launch {
            val file = FloralPdfExporter.exportClientProposalPdf(
                context = getApplication(),
                event = event,
                recipes = uiState.value.recipes,
                summary = summary,
            )
            _sideEffects.emit(
                StudioSideEffect.ShareFile(file, "application/pdf", "Floral Proposal — ${event.name}"),
            )
        }
    }

    fun exportCoolerPullPdf() {
        if (!uiState.value.billingState.isPro) {
            paywallSheetFlow.value = true
            return
        }
        val event = uiState.value.activeEvent ?: return
        val summary = uiState.value.quoteSummary ?: return
        viewModelScope.launch {
            val file = FloralPdfExporter.exportCoolerPullPdf(
                context = getApplication(),
                event = event,
                summary = summary,
            )
            _sideEffects.emit(
                StudioSideEffect.ShareFile(file, "application/pdf", "Cooler Pull Sheet — ${event.name}"),
            )
        }
    }

    fun analyzePhotoOrInvoice(uri: Uri, mode: AiParseMode) {
        if (!uiState.value.billingState.isPro) {
            paywallSheetFlow.value = true
            return
        }
        viewModelScope.launch {
            aiBusyFlow.value = true
            val result = aiRepo.analyzeDocumentOrMoodboard(uri, mode)
            aiResultFlow.value = result
            withContext(Dispatchers.IO) {
                dao.upsertAiHistory(
                    AiHistoryEntity(
                        mode = result.mode,
                        summary = result.summary,
                        payloadJson = json.encodeToString(result),
                        createdAtEpochMs = System.currentTimeMillis(),
                    ),
                )
            }
            aiBusyFlow.value = false
        }
    }

    fun runAiOfflineSample(mode: AiParseMode) {
        if (!uiState.value.billingState.isPro) {
            paywallSheetFlow.value = true
            return
        }
        aiResultFlow.value = aiRepo.buildOfflinePreview(mode)
    }

    fun importAiStemsToCatalog() {
        val result = aiResultFlow.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            for (stem in result.stems) {
                val tone = StemColorTone.entries.firstOrNull {
                    it.name.equals(stem.colorTone, ignoreCase = true)
                } ?: StemColorTone.BLUSH
                dao.upsertVariety(
                    StemVarietyEntity(
                        name = stem.name,
                        colorTone = tone.name,
                        bunchSize = max(1, stem.bunchSize),
                        wholesaleBunchCost = max(0.0, stem.wholesaleBunchCost),
                        notes = stem.notes,
                    ),
                )
                dao.upsertPriceHistory(
                    PriceHistoryEntity(
                        varietyName = stem.name,
                        bunchSize = max(1, stem.bunchSize),
                        wholesaleBunchCost = max(0.0, stem.wholesaleBunchCost),
                        recordedAtEpochMs = System.currentTimeMillis(),
                    ),
                )
            }
            _sideEffects.emit(StudioSideEffect.ShowMessage("Imported ${result.stems.size} stems into catalog."))
        }
    }

    fun exportJsonBackup() {
        viewModelScope.launch(Dispatchers.IO) {
            val payload = BackupJsonManager.exportBackup(
                events = dao.getAllEvents().map { it.toDomain() },
                varieties = dao.getAllVarieties().map { it.toDomain() },
                recipes = dao.getAllRecipes().map { it.toDomain() },
                lines = dao.getAllLines().map { it.toDomain() },
            )
            val dir = File(getApplication<Application>().cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, "stemledger_backup.json")
            file.writeText(payload)
            _sideEffects.emit(StudioSideEffect.ShareFile(file, "application/json", "StemLedger Backup JSON"))
        }
    }

    fun importJsonBackup(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val bytes = getApplication<Application>().contentResolver.openInputStream(uri)?.use {
                it.readBytes()
            }
            if (bytes == null) {
                _sideEffects.emit(StudioSideEffect.ShowMessage("Unable to read selected backup file."))
                return@launch
            }
            val parsed = BackupJsonManager.parseBackup(bytes)
            parsed.onSuccess { bundle ->
                bundle.events.forEach { dao.upsertEvent(it.toEntity()) }
                bundle.varieties.forEach { dao.upsertVariety(it.toEntity()) }
                bundle.recipes.forEach { dao.upsertRecipe(it.toEntity()) }
                bundle.lines.forEach { dao.upsertLine(it.toEntity()) }
                _sideEffects.emit(
                    StudioSideEffect.ShowMessage(
                        "Restored ${bundle.events.size} events and ${bundle.recipes.size} recipes.",
                    ),
                )
            }.onFailure { err ->
                _sideEffects.emit(StudioSideEffect.ShowMessage(err.localizedMessage ?: "Invalid backup JSON."))
            }
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDynamicColor(enabled) }
    }

    fun setDebugProPreview(enabled: Boolean) {
        billingManager.setDebugProPreview(enabled)
    }

    fun setShowPaywallSheet(show: Boolean) {
        paywallSheetFlow.value = show
    }

    fun launchBillingPurchase(activity: Activity, productId: String) {
        billingManager.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        billingManager.restorePurchases()
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch { cloudSyncRepo.signInWithGoogle(activity) }
    }

    fun signOutGoogle() {
        cloudSyncRepo.signOut()
    }

    fun syncCloudRecords() {
        if (!uiState.value.billingState.isPro) {
            paywallSheetFlow.value = true
            return
        }
        viewModelScope.launch { cloudSyncRepo.syncStudioRecords() }
    }

    private data class CoreStudioSnapshot(
        val events: List<WeddingEvent>,
        val activeEvent: WeddingEvent?,
        val recipes: List<ArrangementRecipe>,
        val lines: List<RecipeStemLine>,
        val varieties: List<StemVariety>,
        val summary: EventQuoteSummary?,
        val prefs: StudioPreferences,
    )

    private data class UiFlagsSnapshot(
        val activeTab: StudioWorkbenchTab,
        val selectedVarietyId: Long?,
        val coolerUnpackedOnly: Boolean,
        val showPaywallSheet: Boolean,
        val showNewRecipeDialog: Boolean,
    )

    private data class AuxStudioSnapshot(
        val aiResult: MoodboardSubstitutionResult?,
        val isAiBusy: Boolean,
        val priceHistory: List<PriceHistoryEntity>,
        val isSeeded: Boolean,
    )
}
