package com.northfield.stemledger.ui

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.stemledger.R
import com.northfield.stemledger.ui.components.FloatingWorkbenchBar
import com.northfield.stemledger.ui.screens.CoolerPullScreen
import com.northfield.stemledger.ui.screens.NewRecipeDialog
import com.northfield.stemledger.ui.screens.PaywallModalSheet
import com.northfield.stemledger.ui.screens.StudioToolsScreen
import com.northfield.stemledger.ui.screens.WholesaleSurplusScreen
import com.northfield.stemledger.ui.screens.WorkbenchScreen

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun StemLedgerApp(
    state: StemLedgerUiState,
    snackbarHostState: SnackbarHostState,
    viewModel: StemLedgerViewModel,
) {
    val context = LocalContext.current

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            StudioWorkbenchHeader(
                eventName = state.activeEvent?.name ?: stringResource(R.string.app_name),
                eventDate = state.activeEvent?.eventDateLabel.orEmpty(),
                isPro = state.billingState.isPro,
                activeTab = state.activeTab,
                onSelectTab = viewModel::selectTab,
                onOpenPaywall = { viewModel.setShowPaywallSheet(true) },
            )
        },
        bottomBar = {
            FloatingWorkbenchBar(
                summary = state.quoteSummary,
                onOpenWholesale = { viewModel.selectTab(StudioWorkbenchTab.WHOLESALE) },
                onOpenCooler = { viewModel.selectTab(StudioWorkbenchTab.COOLER) },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                )
            } else {
                when (state.activeTab) {
                    StudioWorkbenchTab.RECIPES -> WorkbenchScreen(
                        state = state,
                        onToggleRecipeExpanded = viewModel::toggleRecipeExpanded,
                        onAdjustRecipeQty = viewModel::adjustRecipeQuantity,
                        onDeleteRecipe = viewModel::deleteRecipe,
                        onAdjustStemLine = viewModel::adjustStemLine,
                        onAddStemLine = viewModel::addStemLineToRecipe,
                        onOpenNewRecipeDialog = { viewModel.setShowNewRecipeDialog(true) },
                        onAddVariety = viewModel::addStemVariety,
                    )

                    StudioWorkbenchTab.WHOLESALE -> WholesaleSurplusScreen(
                        state = state,
                        onSelectVariety = viewModel::selectVarietyForInspection,
                        onUpdatePricing = viewModel::updateActiveEventPricing,
                        onShareOrder = viewModel::shareWholesalerOrder,
                        onExportCsv = viewModel::exportCostCsv,
                    )

                    StudioWorkbenchTab.COOLER -> CoolerPullScreen(
                        state = state,
                        onTogglePacked = viewModel::toggleVarietyPacked,
                        onToggleUnpackedOnly = viewModel::toggleCoolerUnpackedOnly,
                        onResetChecks = viewModel::clearAllCoolerChecks,
                    )

                    StudioWorkbenchTab.TOOLS -> StudioToolsScreen(
                        state = state,
                        onExportClientPdf = viewModel::exportClientProposalPdf,
                        onExportCoolerPdf = viewModel::exportCoolerPullPdf,
                        onAnalyzeMedia = viewModel::analyzePhotoOrInvoice,
                        onRunAiPreview = viewModel::runAiOfflineSample,
                        onImportAiStems = viewModel::importAiStemsToCatalog,
                        onSignInGoogle = viewModel::signInWithGoogle,
                        onSignOutGoogle = viewModel::signOutGoogle,
                        onSyncCloud = viewModel::syncCloudRecords,
                        onExportBackup = viewModel::exportJsonBackup,
                        onImportBackup = viewModel::importJsonBackup,
                        onToggleDynamicColor = viewModel::setDynamicColor,
                        onToggleDebugProPreview = viewModel::setDebugProPreview,
                        onOpenPaywall = { viewModel.setShowPaywallSheet(true) },
                        onCreateEvent = viewModel::createNewEvent,
                        onSelectEvent = viewModel::selectEvent,
                    )
                }
            }
        }
    }

    if (state.showNewRecipeDialog) {
        NewRecipeDialog(
            varieties = state.varieties,
            onDismiss = { viewModel.setShowNewRecipeDialog(false) },
            onCreate = viewModel::createRecipe,
        )
    }

    if (state.showPaywallSheet) {
        PaywallModalSheet(
            billingState = state.billingState,
            onDismiss = { viewModel.setShowPaywallSheet(false) },
            onSelectOffer = { productId ->
                (context as? Activity)?.let { activity ->
                    viewModel.launchBillingPurchase(activity, productId)
                }
            },
            onRestorePurchases = viewModel::restorePurchases,
            onToggleDebugPreview = viewModel::setDebugProPreview,
        )
    }
}

@Composable
private fun StudioWorkbenchHeader(
    eventName: String,
    eventDate: String,
    isPro: Boolean,
    activeTab: StudioWorkbenchTab,
    onSelectTab: (StudioWorkbenchTab) -> Unit,
    onOpenPaywall: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = if (eventDate.isNotBlank()) "$eventName • $eventDate" else eventName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("text_active_event_title"),
                    )
                }
                Surface(
                    onClick = onOpenPaywall,
                    shape = RoundedCornerShape(50),
                    color = if (isPro) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    modifier = Modifier.testTag("btn_open_paywall"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = if (isPro) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                        )
                        Text(
                            text = if (isPro) {
                                stringResource(R.string.badge_pro)
                            } else {
                                stringResource(R.string.badge_free_upgrade)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isPro) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                WorkbenchPillTab(
                    label = stringResource(R.string.tab_recipes),
                    selected = activeTab == StudioWorkbenchTab.RECIPES,
                    testTag = "tab_recipes",
                    onClick = { onSelectTab(StudioWorkbenchTab.RECIPES) },
                    modifier = Modifier.weight(1f),
                )
                WorkbenchPillTab(
                    label = stringResource(R.string.tab_wholesale),
                    selected = activeTab == StudioWorkbenchTab.WHOLESALE,
                    testTag = "tab_wholesale",
                    onClick = { onSelectTab(StudioWorkbenchTab.WHOLESALE) },
                    modifier = Modifier.weight(1f),
                )
                WorkbenchPillTab(
                    label = stringResource(R.string.tab_cooler),
                    selected = activeTab == StudioWorkbenchTab.COOLER,
                    testTag = "tab_cooler",
                    onClick = { onSelectTab(StudioWorkbenchTab.COOLER) },
                    modifier = Modifier.weight(1f),
                )
                WorkbenchPillTab(
                    label = stringResource(R.string.tab_studio),
                    selected = activeTab == StudioWorkbenchTab.TOOLS,
                    testTag = "tab_studio",
                    onClick = { onSelectTab(StudioWorkbenchTab.TOOLS) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun WorkbenchPillTab(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        modifier = modifier.testTag(testTag),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
