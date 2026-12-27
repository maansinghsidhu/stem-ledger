package com.northfield.stemledger.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.stemledger.R
import com.northfield.stemledger.domain.ArrangementRecipe
import com.northfield.stemledger.domain.RecipeStemLine
import com.northfield.stemledger.domain.StemColorTone
import com.northfield.stemledger.domain.StemVariety
import com.northfield.stemledger.ui.StemLedgerUiState
import com.northfield.stemledger.ui.theme.tabular
import java.util.Locale

@Composable
fun WorkbenchScreen(
    state: StemLedgerUiState,
    onToggleRecipeExpanded: (ArrangementRecipe) -> Unit,
    onAdjustRecipeQty: (ArrangementRecipe, Int) -> Unit,
    onDeleteRecipe: (Long) -> Unit,
    onAdjustStemLine: (RecipeStemLine, Int) -> Unit,
    onAddStemLine: (Long, Long, Int) -> Unit,
    onOpenNewRecipeDialog: () -> Unit,
    onAddVariety: (String, StemColorTone, Int, Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    var addStemTargetRecipe by remember { mutableStateOf<ArrangementRecipe?>(null) }
    var showNewVarietyDialog by remember { mutableStateOf(false) }

    val varietyById = remember(state.varieties) { state.varieties.associateBy { it.id } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_recipes_workbench"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "workbench_actions_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onOpenNewRecipeDialog,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_new_recipe"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 6.dp),
                    )
                    Text(
                        text = stringResource(R.string.action_new_recipe),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                OutlinedButton(
                    onClick = { showNewVarietyDialog = true },
                    modifier = Modifier.testTag("btn_add_stem_catalog"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFlorist,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 6.dp),
                    )
                    Text(
                        text = stringResource(R.string.action_add_variety),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (state.recipes.isEmpty()) {
            item(key = "empty_recipes") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_empty_recipes"),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.empty_recipes_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.empty_recipes_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = onOpenNewRecipeDialog,
                            modifier = Modifier.testTag("btn_empty_create_recipe"),
                        ) {
                            Text(text = stringResource(R.string.action_new_recipe))
                        }
                    }
                }
            }
        } else {
            items(state.recipes, key = { it.id }) { recipe ->
                val recipeLines = state.lines.filter { it.recipeId == recipe.id }
                val stemsPerUnitTotal = recipeLines.sumOf { it.stemsPerUnit }
                val totalStemsForRecipe = stemsPerUnitTotal * recipe.quantity

                RecipeAccordionCard(
                    recipe = recipe,
                    lines = recipeLines,
                    varietyById = varietyById,
                    totalStemsForRecipe = totalStemsForRecipe,
                    onToggleExpand = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleRecipeExpanded(recipe)
                    },
                    onAdjustQty = { delta ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAdjustRecipeQty(recipe, delta)
                    },
                    onDeleteRecipe = { onDeleteRecipe(recipe.id) },
                    onAdjustLine = onAdjustStemLine,
                    onOpenAddStem = { addStemTargetRecipe = recipe },
                )
            }
        }
    }

    addStemTargetRecipe?.let { target ->
        AddStemToRecipeDialog(
            recipe = target,
            varieties = state.varieties,
            onDismiss = { addStemTargetRecipe = null },
            onConfirm = { varietyId, stemsPerUnit ->
                onAddStemLine(target.id, varietyId, stemsPerUnit)
                addStemTargetRecipe = null
            },
        )
    }

    if (showNewVarietyDialog) {
        NewVarietyDialog(
            onDismiss = { showNewVarietyDialog = false },
            onConfirm = { name, tone, bunchSize, cost ->
                onAddVariety(name, tone, bunchSize, cost)
                showNewVarietyDialog = false
            },
        )
    }
}

@Composable
private fun RecipeAccordionCard(
    recipe: ArrangementRecipe,
    lines: List<RecipeStemLine>,
    varietyById: Map<Long, StemVariety>,
    totalStemsForRecipe: Int,
    onToggleExpand: () -> Unit,
    onAdjustQty: (Int) -> Unit,
    onDeleteRecipe: () -> Unit,
    onAdjustLine: (RecipeStemLine, Int) -> Unit,
    onOpenAddStem: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_recipe_${recipe.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = if (recipe.isExpanded) 2.dp else 0.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("btn_toggle_recipe_${recipe.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recipe.category.uppercase(Locale.US),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = recipe.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(
                            R.string.recipe_card_meta,
                            recipe.quantity,
                            totalStemsForRecipe,
                            String.format(Locale.US, "%.2f", recipe.hardgoodsCostPerUnit),
                        ),
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Icon(
                    imageVector = if (recipe.isExpanded) {
                        Icons.Rounded.ExpandLess
                    } else {
                        Icons.Rounded.ExpandMore
                    },
                    contentDescription = stringResource(R.string.a11y_expand_recipe),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            AnimatedVisibility(
                visible = recipe.isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.recipe_arrangement_qty_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            IconButton(
                                onClick = { onAdjustQty(-1) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_recipe_qty_minus_${recipe.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = stringResource(R.string.a11y_decrease_qty),
                                )
                            }
                            Text(
                                text = recipe.quantity.toString(),
                                style = MaterialTheme.typography.titleMedium.tabular(),
                                modifier = Modifier.testTag("text_recipe_qty_${recipe.id}"),
                            )
                            IconButton(
                                onClick = { onAdjustQty(1) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_recipe_qty_plus_${recipe.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.a11y_increase_qty),
                                )
                            }
                        }
                    }

                    lines.forEach { line ->
                        val variety = varietyById[line.varietyId]
                        if (variety != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Color(variety.colorTone.swatchArgb)),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = variety.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = stringResource(
                                                R.string.recipe_line_total_stems,
                                                line.stemsPerUnit,
                                                line.stemsPerUnit * recipe.quantity,
                                            ),
                                            style = MaterialTheme.typography.labelSmall.tabular(),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(
                                        onClick = { onAdjustLine(line, -1) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("btn_line_minus_${line.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = stringResource(R.string.a11y_decrease_stems),
                                        )
                                    }
                                    Text(
                                        text = line.stemsPerUnit.toString(),
                                        style = MaterialTheme.typography.labelLarge.tabular(),
                                    )
                                    IconButton(
                                        onClick = { onAdjustLine(line, 1) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("btn_line_plus_${line.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = stringResource(R.string.a11y_increase_stems),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilledTonalButton(
                            onClick = onOpenAddStem,
                            modifier = Modifier.testTag("btn_add_stem_to_recipe_${recipe.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.padding(end = 4.dp),
                            )
                            Text(text = stringResource(R.string.action_add_stem_line))
                        }

                        IconButton(
                            onClick = onDeleteRecipe,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_delete_recipe_${recipe.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.a11y_delete_recipe),
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NewRecipeDialog(
    varieties: List<StemVariety>,
    onDismiss: () -> Unit,
    onCreate: (String, String, Int, Double, Long?, Int) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Bridal Bouquet") }
    var qtyText by remember { mutableStateOf("1") }
    var hardgoodsText by remember { mutableStateOf("15") }
    var selectedVarietyId by remember { mutableStateOf(varieties.firstOrNull()?.id) }
    var stemsText by remember { mutableStateOf("7") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_new_recipe_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(text = stringResource(R.string.field_recipe_title)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_recipe_title"),
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text(text = stringResource(R.string.field_recipe_category)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_recipe_category"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter(Char::isDigit) },
                        label = { Text(text = stringResource(R.string.field_arrangement_qty)) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_recipe_qty"),
                    )
                    OutlinedTextField(
                        value = hardgoodsText,
                        onValueChange = { hardgoodsText = it },
                        label = { Text(text = stringResource(R.string.field_hardgoods_cost)) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_recipe_hardgoods"),
                    )
                }
                if (varieties.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.field_starter_stem_label),
                        style = MaterialTheme.typography.labelMedium,
                    )
                    varieties.take(4).forEach { variety ->
                        val selected = selectedVarietyId == variety.id
                        Surface(
                            onClick = { selectedVarietyId = variety.id },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pick_starter_variety_${variety.id}"),
                        ) {
                            Text(
                                text = variety.name,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            )
                        }
                    }
                    OutlinedTextField(
                        value = stemsText,
                        onValueChange = { stemsText = it.filter(Char::isDigit) },
                        label = { Text(text = stringResource(R.string.field_stems_per_unit)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_recipe_stems_per_unit"),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(
                        title,
                        category,
                        qtyText.toIntOrNull() ?: 1,
                        hardgoodsText.toDoubleOrNull() ?: 0.0,
                        selectedVarietyId,
                        stemsText.toIntOrNull() ?: 0,
                    )
                },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_confirm_new_recipe"),
            ) {
                Text(text = stringResource(R.string.action_save_recipe))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_cancel_new_recipe"),
            ) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun AddStemToRecipeDialog(
    recipe: ArrangementRecipe,
    varieties: List<StemVariety>,
    onDismiss: () -> Unit,
    onConfirm: (Long, Int) -> Unit,
) {
    var selectedVarietyId by remember { mutableStateOf(varieties.firstOrNull()?.id ?: 0L) }
    var stemsCountText by remember { mutableStateOf("5") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = recipe.title,
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.dialog_add_stem_prompt),
                    style = MaterialTheme.typography.bodySmall,
                )
                varieties.take(6).forEach { variety ->
                    val selected = variety.id == selectedVarietyId
                    Surface(
                        onClick = { selectedVarietyId = variety.id },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pick_variety_for_line_${variety.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(variety.colorTone.swatchArgb)),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = variety.name,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = stemsCountText,
                    onValueChange = { stemsCountText = it.filter(Char::isDigit) },
                    label = { Text(text = stringResource(R.string.field_stems_per_unit)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_add_stem_count"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedVarietyId > 0L) {
                        onConfirm(selectedVarietyId, stemsCountText.toIntOrNull() ?: 5)
                    }
                },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_confirm_add_stem"),
            ) {
                Text(text = stringResource(R.string.action_add))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            ) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NewVarietyDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, StemColorTone, Int, Double) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var bunchSize by remember { mutableStateOf("25") }
    var cost by remember { mutableStateOf("38.00") }
    var tone by remember { mutableStateOf(StemColorTone.BLUSH) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_new_variety_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(text = stringResource(R.string.field_variety_name)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_variety_name"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bunchSize,
                        onValueChange = { bunchSize = it.filter(Char::isDigit) },
                        label = { Text(text = stringResource(R.string.field_bunch_size)) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_variety_bunch_size"),
                    )
                    OutlinedTextField(
                        value = cost,
                        onValueChange = { cost = it },
                        label = { Text(text = stringResource(R.string.field_bunch_cost)) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_variety_cost"),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        StemColorTone.BLUSH,
                        StemColorTone.IVORY,
                        StemColorTone.TERRACOTTA,
                        StemColorTone.EUCALYPTUS,
                    ).forEach { candidate ->
                        Surface(
                            onClick = { tone = candidate },
                            shape = RoundedCornerShape(10.dp),
                            color = if (tone == candidate) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            modifier = Modifier.height(36.dp),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color(candidate.swatchArgb)),
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        name,
                        tone,
                        bunchSize.toIntOrNull() ?: 25,
                        cost.toDoubleOrNull() ?: 24.0,
                    )
                },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_confirm_new_variety"),
            ) {
                Text(text = stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            ) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
    )
}
