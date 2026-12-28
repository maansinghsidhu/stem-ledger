package com.northfield.stemledger.ui.screens

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.northfield.stemledger.domain.AiParseMode
import com.northfield.stemledger.domain.MoodboardSubstitutionResult
import com.northfield.stemledger.ui.StemLedgerUiState
import com.northfield.stemledger.ui.theme.tabular
import java.util.Locale

@Composable
fun StudioToolsScreen(
    state: StemLedgerUiState,
    onExportClientPdf: () -> Unit,
    onExportCoolerPdf: () -> Unit,
    onAnalyzeMedia: (Uri, AiParseMode) -> Unit,
    onRunAiPreview: (AiParseMode) -> Unit,
    onImportAiStems: () -> Unit,
    onSignInGoogle: (Activity) -> Unit,
    onSignOutGoogle: () -> Unit,
    onSyncCloud: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: (Uri) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleDebugProPreview: (Boolean) -> Unit,
    onOpenPaywall: () -> Unit,
    onCreateEvent: (String, String, String) -> Unit,
    onSelectEvent: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var pendingAiMode by remember { mutableStateOf(AiParseMode.WHOLESALER_INVOICE) }
    var showNewEventDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onAnalyzeMedia(uri, pendingAiMode)
    }
    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onAnalyzeMedia(uri, AiParseMode.WHOLESALER_INVOICE)
    }
    val backupRestorePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImportBackup(uri)
    }

    StudioToolsList(
        state = state,
        modifier = modifier,
        onSelectEvent = onSelectEvent,
        onOpenNewEvent = { showNewEventDialog = true },
        onOpenPaywall = onOpenPaywall,
        onExportClientPdf = onExportClientPdf,
        onExportCoolerPdf = onExportCoolerPdf,
        onPickMoodboard = {
            pendingAiMode = AiParseMode.INSPIRATION_MOODBOARD
            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onPickInvoice = {
            pendingAiMode = AiParseMode.WHOLESALER_INVOICE
            pdfPicker.launch(arrayOf("application/pdf", "image/*"))
        },
        onRunAiPreview = onRunAiPreview,
        onImportAiStems = onImportAiStems,
        onSignIn = { (context as? Activity)?.let(onSignInGoogle) },
        onSignOut = onSignOutGoogle,
        onSyncCloud = onSyncCloud,
        onExportBackup = onExportBackup,
        onRestoreBackup = { backupRestorePicker.launch(arrayOf("application/json", "*/*")) },
        onToggleDynamicColor = onToggleDynamicColor,
        onToggleDebugProPreview = onToggleDebugProPreview,
    )

    if (showNewEventDialog) {
        NewEventDialog(
            onDismiss = { showNewEventDialog = false },
            onCreate = { name, client, date ->
                onCreateEvent(name, client, date)
                showNewEventDialog = false
            },
        )
    }
}

@Composable
private fun StudioToolsList(
    state: StemLedgerUiState,
    modifier: Modifier,
    onSelectEvent: (Long) -> Unit,
    onOpenNewEvent: () -> Unit,
    onOpenPaywall: () -> Unit,
    onExportClientPdf: () -> Unit,
    onExportCoolerPdf: () -> Unit,
    onPickMoodboard: () -> Unit,
    onPickInvoice: () -> Unit,
    onRunAiPreview: (AiParseMode) -> Unit,
    onImportAiStems: () -> Unit,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onSyncCloud: () -> Unit,
    onExportBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleDebugProPreview: (Boolean) -> Unit,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_studio_tools"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "events_card") {
            EventsSwitcherCard(
                state = state,
                onSelectEvent = onSelectEvent,
                onRequestCreateEvent = {
                    if (state.billingState.isPro || state.events.isEmpty()) onOpenNewEvent() else onOpenPaywall()
                },
            )
        }
        item(key = "pdf_card") {
            PdfExportCard(state.billingState.isPro, onExportClientPdf, onExportCoolerPdf)
        }
        item(key = "ai_card") {
            AiParserCard(
                state = state,
                onPickMoodboard = { if (state.billingState.isPro) onPickMoodboard() else onOpenPaywall() },
                onPickInvoice = { if (state.billingState.isPro) onPickInvoice() else onOpenPaywall() },
                onRunPreviewSample = { onRunAiPreview(AiParseMode.INSPIRATION_MOODBOARD) },
                onImportAiStems = onImportAiStems,
            )
        }
        item(key = "cloud_card") {
            CloudSyncCard(state = state, onSignIn = onSignIn, onSignOut = onSignOut, onSyncNow = onSyncCloud)
        }
        item(key = "backup_settings_card") {
            BackupAndSettingsCard(
                state = state,
                onExportBackup = onExportBackup,
                onRestoreBackup = onRestoreBackup,
                onToggleDynamicColor = onToggleDynamicColor,
                onToggleDebugPro = onToggleDebugProPreview,
                onOpenPaywall = onOpenPaywall,
            )
        }
    }
}

@Composable
private fun EventsSwitcherCard(
    state: StemLedgerUiState,
    onSelectEvent: (Long) -> Unit,
    onRequestCreateEvent: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.studio_events_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                FilledTonalButton(
                    onClick = onRequestCreateEvent,
                    modifier = Modifier.testTag("btn_new_event"),
                ) {
                    Text(
                        text = if (state.billingState.isPro) {
                            stringResource(R.string.action_new_event)
                        } else {
                            stringResource(R.string.action_new_event_pro)
                        },
                    )
                }
            }
            state.events.forEach { event ->
                val selected = event.id == state.activeEvent?.id
                Surface(
                    onClick = { onSelectEvent(event.id) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text(
                            text = event.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                        Text(
                            text = "${event.clientName} • ${event.eventDateLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PdfExportCard(
    isPro: Boolean,
    onExportClientPdf: () -> Unit,
    onExportCoolerPdf: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(text = stringResource(R.string.studio_pdf_title), style = MaterialTheme.typography.titleLarge)
            Text(
                text = if (isPro) {
                    stringResource(R.string.studio_pdf_subtitle_pro)
                } else {
                    stringResource(R.string.studio_pdf_subtitle_free)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onExportClientPdf,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_export_client_pdf"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PictureAsPdf,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 6.dp),
                    )
                    Text(
                        text = stringResource(R.string.action_proposal_pdf),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onExportCoolerPdf,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_export_cooler_pdf"),
                ) {
                    Text(
                        text = stringResource(R.string.action_cooler_pdf),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun AiParserCard(
    state: StemLedgerUiState,
    onPickMoodboard: () -> Unit,
    onPickInvoice: () -> Unit,
    onRunPreviewSample: () -> Unit,
    onImportAiStems: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_gemini_parser"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(text = stringResource(R.string.studio_ai_title), style = MaterialTheme.typography.titleLarge)
            }
            Text(
                text = stringResource(R.string.studio_ai_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (state.isAiBusy) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                AiActionButtonsRow(onPickInvoice, onPickMoodboard, onRunPreviewSample)
            }
            state.aiResult?.let { AiResultPreviewBox(result = it, onImportAiStems = onImportAiStems) }
        }
    }
}

@Composable
private fun AiActionButtonsRow(
    onPickInvoice: () -> Unit,
    onPickMoodboard: () -> Unit,
    onRunPreviewSample: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onPickInvoice,
            modifier = Modifier
                .weight(1f)
                .testTag("btn_ai_parse_invoice"),
        ) {
            Text(
                text = stringResource(R.string.action_ai_invoice),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        OutlinedButton(
            onClick = onPickMoodboard,
            modifier = Modifier
                .weight(1f)
                .testTag("btn_ai_moodboard"),
        ) {
            Text(
                text = stringResource(R.string.action_ai_moodboard),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    TextButton(
        onClick = onRunPreviewSample,
        modifier = Modifier.testTag("btn_ai_sample_preview"),
    ) {
        Text(text = stringResource(R.string.action_ai_sample_preview))
    }
}

@Composable
private fun AiResultPreviewBox(
    result: MoodboardSubstitutionResult,
    onImportAiStems: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_ai_result_preview"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = result.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            result.stems.forEach { stem ->
                val costFmt = String.format(Locale.US, "%.2f", stem.wholesaleBunchCost)
                Text(
                    text = "• ${stem.name} (${stem.bunchSize}/bn, $$costFmt)",
                    style = MaterialTheme.typography.bodySmall.tabular(),
                )
            }
            FilledTonalButton(
                onClick = onImportAiStems,
                modifier = Modifier.testTag("btn_import_ai_stems"),
            ) {
                Text(text = stringResource(R.string.action_import_ai_stems))
            }
        }
    }
}

@Composable
private fun CloudSyncCard(
    state: StemLedgerUiState,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
) {
    val sync = state.cloudSyncState
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudSync,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                )
                Text(text = stringResource(R.string.studio_sync_title), style = MaterialTheme.typography.titleLarge)
            }
            Text(
                text = sync.userEmail ?: stringResource(R.string.studio_sync_offline_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            sync.lastSyncMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!sync.isSignedIn) {
                    OutlinedButton(onClick = onSignIn, modifier = Modifier.testTag("btn_google_sign_in")) {
                        Text(text = stringResource(R.string.action_google_sign_in))
                    }
                } else {
                    OutlinedButton(onClick = onSignOut, modifier = Modifier.testTag("btn_google_sign_out")) {
                        Text(text = stringResource(R.string.action_sign_out))
                    }
                }
                Button(
                    onClick = onSyncNow,
                    enabled = !sync.isSyncing,
                    modifier = Modifier.testTag("btn_sync_cloud_now"),
                ) {
                    Text(text = stringResource(R.string.action_sync_now))
                }
            }
        }
    }
}

@Composable
private fun BackupAndSettingsCard(
    state: StemLedgerUiState,
    onExportBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleDebugPro: (Boolean) -> Unit,
    onOpenPaywall: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = stringResource(R.string.studio_settings_title), style = MaterialTheme.typography.titleLarge)
            BackupActionsRow(onExportBackup = onExportBackup, onRestoreBackup = onRestoreBackup)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.setting_dynamic_color),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = state.preferences.dynamicColorEnabled,
                    onCheckedChange = onToggleDynamicColor,
                    modifier = Modifier.testTag("switch_dynamic_color"),
                )
            }
            if (state.billingState.isDebugPreviewAvailable) {
                DebugProToggleRow(isPro = state.billingState.isPro, onToggle = onToggleDebugPro)
            }
            Button(
                onClick = onOpenPaywall,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_manage_pro_plan"),
            ) {
                Text(
                    text = if (state.billingState.isPro) {
                        stringResource(R.string.pro_status_active)
                    } else {
                        stringResource(R.string.action_upgrade_pro)
                    },
                )
            }
        }
    }
}

@Composable
private fun BackupActionsRow(onExportBackup: () -> Unit, onRestoreBackup: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = onExportBackup,
            modifier = Modifier
                .weight(1f)
                .testTag("btn_export_json_backup"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Upload,
                contentDescription = null,
                modifier = Modifier.padding(end = 6.dp),
            )
            Text(text = stringResource(R.string.action_export_json))
        }
        OutlinedButton(
            onClick = onRestoreBackup,
            modifier = Modifier
                .weight(1f)
                .testTag("btn_import_json_backup"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Download,
                contentDescription = null,
                modifier = Modifier.padding(end = 6.dp),
            )
            Text(text = stringResource(R.string.action_restore_json))
        }
    }
}

@Composable
private fun DebugProToggleRow(isPro: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = stringResource(R.string.debug_pro_preview_title), style = MaterialTheme.typography.bodyMedium)
            Text(
                text = stringResource(R.string.debug_pro_preview_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = isPro,
            onCheckedChange = onToggle,
            modifier = Modifier.testTag("switch_settings_pro_preview"),
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NewEventDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var client by remember { mutableStateOf("") }
    var dateLabel by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_new_event_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(text = stringResource(R.string.field_event_name)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_event_name"),
                )
                OutlinedTextField(
                    value = client,
                    onValueChange = { client = it },
                    label = { Text(text = stringResource(R.string.field_client_name)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_client_name"),
                )
                OutlinedTextField(
                    value = dateLabel,
                    onValueChange = { dateLabel = it },
                    label = { Text(text = stringResource(R.string.field_event_date)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_event_date"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, client, dateLabel) },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_confirm_new_event"),
            ) {
                Text(text = stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_cancel_new_event"),
            ) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
    )
}
