package com.moxmose.moxequiplog.ui.options.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.moxmose.moxequiplog.R
import com.moxmose.moxequiplog.data.local.MeasurementUnit
import com.moxmose.moxequiplog.ui.components.CommonActionButtons
import com.moxmose.moxequiplog.ui.components.DraggableLazyColumn
import com.moxmose.moxequiplog.ui.components.UnitItemCard
import com.moxmose.moxequiplog.utils.AppConstants
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitManagementDialog(
    allUnits: List<MeasurementUnit>,
    defaultUnitId: Int?,
    onDismiss: () -> Unit,
    onAddUnit: (String, String, Int) -> Unit,
    onUpdateUnit: (MeasurementUnit) -> Unit,
    onCloneUnit: (MeasurementUnit) -> Unit,
    onUpdateUnitsOrder: (List<MeasurementUnit>) -> Unit,
    onToggleUnitVisibility: (Int) -> Unit,
    onDeleteUnit: (MeasurementUnit) -> Unit,
    onToggleDefaultUnit: (Int) -> Unit,
    unitUsageCounts: Map<Int, Int>
) {
    var showAddUnitDialog by remember { mutableStateOf(false) }
    var showHidden by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val lazyListState = rememberLazyListState()
    val unitsState = remember(allUnits, showHidden) { allUnits.filter { !it.isHidden || showHidden }.toMutableStateList() }

    if (showAddUnitDialog) {
        var label by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var decimalPlaces by remember { mutableIntStateOf(0) }
        val isDuplicate = remember(label, allUnits) {
            val normalized = label.trim().lowercase()
            normalized.isNotEmpty() && allUnits.any { it.label.lowercase() == normalized }
        }

        AlertDialog(
            onDismissRequest = { showAddUnitDialog = false },
            title = { Text(stringResource(R.string.options_add_unit)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = label,
                            onValueChange = { if (it.length <= AppConstants.UNIT_LABEL_MAX_LENGTH) label = it },
                            label = { Text(stringResource(R.string.options_unit_label_placeholder)) },
                            singleLine = true,
                            isError = isDuplicate,
                            supportingText = {
                                if (isDuplicate) {
                                    Text(
                                        text = stringResource(R.string.add_unit_failed_duplicate),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        )
                        OutlinedTextField(
                            value = description,
                            onValueChange = { if (it.length <= AppConstants.UNIT_DESCRIPTION_MAX_LENGTH) description = it },
                            label = { Text(stringResource(R.string.options_unit_desc_placeholder)) },
                            singleLine = true
                        )
                    }

                    Column {
                        Text(
                            text = stringResource(R.string.options_unit_decimals) + ": $decimalPlaces",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Slider(
                            value = decimalPlaces.toFloat(),
                            onValueChange = { decimalPlaces = it.toInt() },
                            valueRange = 0f..AppConstants.MAX_DECIMAL_PLACES.toFloat(),
                            steps = AppConstants.MAX_DECIMAL_PLACES - 1
                        )
                    }
                }
            },
            confirmButton = {
                CommonActionButtons(
                    onConfirm = {
                        if (!isDuplicate) {
                            onAddUnit(label, description, decimalPlaces)
                            showAddUnitDialog = false
                        }
                    },
                    onDismiss = { showAddUnitDialog = false },
                    confirmText = stringResource(R.string.button_add),
                    confirmIcon = Icons.Default.Add,
                    confirmEnabled = label.isNotBlank() && !isDuplicate,
                    compactMode = true
                )
            },
            dismissButton = null
        )
    }

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(modifier = Modifier.padding(16.dp), shape = MaterialTheme.shapes.extraLarge, tonalElevation = 6.dp) {
            Scaffold(
                modifier = Modifier.height(500.dp),
                floatingActionButton = {
                    Column(horizontalAlignment = Alignment.End) {
                        FloatingActionButton(onClick = { showAddUnitDialog = true }) { Icon(Icons.Default.Add, contentDescription = stringResource(R.string.options_add_unit)) }
                        Spacer(Modifier.height(8.dp))
                        FloatingActionButton(onClick = { showHidden = !showHidden; scope.launch { lazyListState.animateScrollToItem(0) } }, containerColor = MaterialTheme.colorScheme.secondary) { Icon(if (showHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = stringResource(R.string.options_show_hide)) }
                    }
                }
            ) { paddingValues ->
                Column(Modifier.padding(paddingValues).padding(16.dp)) {
                    Text(text = stringResource(R.string.options_unit_mgmt_title), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), textAlign = TextAlign.Center)

                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    ) {
                        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.options_info_select_default) + " " + stringResource(R.string.options_info_drag_reorder),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    DraggableLazyColumn(
                        items = unitsState,
                        key = { _, unit -> unit.id },
                        onMove = { from, to -> unitsState.add(to, unitsState.removeAt(from)) },
                        onDrop = {
                            val hiddenUnits = allUnits.filter { it.isHidden && !showHidden }
                            val fullNewList = unitsState + hiddenUnits
                            onUpdateUnitsOrder(fullNewList.mapIndexed { index, unit -> unit.copy(displayOrder = index) })
                        },
                        itemContent = { _, unit ->
                            UnitItemCard(
                                unit = unit,
                                isDefault = unit.id == defaultUnitId,
                                usageCount = unitUsageCounts[unit.id] ?: 0,
                                onUnitSelected = { onToggleDefaultUnit(unit.id) },
                                onUpdateUnit = onUpdateUnit,
                                onCloneUnit = onCloneUnit,
                                onToggleVisibility = { onToggleUnitVisibility(unit.id) },
                                onDeleteUnit = { onDeleteUnit(unit) },
                                compactMode = true
                            )
                        }
                    )
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun UnitManagementDialogPreview() {
    MaterialTheme {
        UnitManagementDialog(
            allUnits = listOf(
                MeasurementUnit(1, "km", "Kilometers", false, false, 0, 0),
                MeasurementUnit(2, "hours", "Hours", false, false, 1, 0)
            ),
            defaultUnitId = 1,
            onDismiss = {},
            onAddUnit = { _, _, _ -> },
            onUpdateUnit = {},
            onCloneUnit = {},
            onUpdateUnitsOrder = {},
            onToggleUnitVisibility = {},
            onDeleteUnit = {},
            onToggleDefaultUnit = {},
            unitUsageCounts = mapOf(1 to 5, 2 to 12)
        )
    }
}
