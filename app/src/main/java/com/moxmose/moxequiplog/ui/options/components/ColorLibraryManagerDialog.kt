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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.moxmose.moxequiplog.R
import com.moxmose.moxequiplog.data.local.AppColor
import com.moxmose.moxequiplog.ui.components.AddColorDialog
import com.moxmose.moxequiplog.ui.components.ColorItemCard
import com.moxmose.moxequiplog.ui.components.DraggableLazyColumn
import com.moxmose.moxequiplog.ui.options.ColorManagerMode
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorLibraryManagerDialog(
    mode: ColorManagerMode,
    title: String,
    allColors: List<AppColor>,
    selectedHex: String?,
    onDismiss: () -> Unit,
    onColorSelected: (String) -> Unit,
    onAddColor: (String, String) -> Unit,
    onUpdateColor: (AppColor) -> Unit,
    onDeleteColor: (AppColor) -> Unit,
    onUpdateOrder: (List<AppColor>) -> Unit,
    onToggleVisibility: (Long) -> Unit
) {
    var showAddColorDialog by remember { mutableStateOf(false) }
    var showHidden by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val lazyListState = rememberLazyListState()

    val colorsState = remember(allColors, showHidden) {
        allColors.filter { color ->
            if (mode == ColorManagerMode.REPORTS_MANAGER) {
                !color.reportHidden || showHidden
            } else {
                !color.hidden || showHidden
            }
        }.toMutableStateList()
    }

    if (showAddColorDialog) {
        AddColorDialog(onDismiss = { showAddColorDialog = false }, onAddColor = { hex, name ->
            onAddColor(hex, name)
            showAddColorDialog = false
        })
    }

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(modifier = Modifier.padding(16.dp), shape = MaterialTheme.shapes.extraLarge, tonalElevation = 6.dp) {
            Scaffold(
                modifier = Modifier.height(550.dp),
                floatingActionButton = {
                    Column(horizontalAlignment = Alignment.End) {
                        FloatingActionButton(onClick = { showAddColorDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.options_add_color))
                        }
                        Spacer(Modifier.height(8.dp))
                        FloatingActionButton(
                            onClick = { showHidden = !showHidden; scope.launch { lazyListState.animateScrollToItem(0) } },
                            containerColor = MaterialTheme.colorScheme.secondary
                        ) {
                            Icon(if (showHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = null)
                        }
                    }
                }
            ) { paddingValues ->
                Column(Modifier.padding(paddingValues).padding(16.dp)) {
                    Text(text = title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), textAlign = TextAlign.Center)

                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Info, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.options_info_drag_reorder), style = MaterialTheme.typography.labelSmall)
                            }
                            if (mode == ColorManagerMode.REPORTS_MANAGER) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.options_info_min_one_color),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    DraggableLazyColumn(
                        items = colorsState,
                        key = { _, color -> color.id },
                        onMove = { from, to -> colorsState.add(to, colorsState.removeAt(from)) },
                        onDrop = {
                            val hiddenColors = allColors.filter {
                                if (mode == ColorManagerMode.REPORTS_MANAGER) it.reportHidden && !showHidden
                                else it.hidden && !showHidden
                            }
                            val fullList = colorsState + hiddenColors
                            val updatedList = fullList.mapIndexed { index, color ->
                                if (mode == ColorManagerMode.REPORTS_MANAGER) color.copy(reportOrder = index)
                                else color.copy(displayOrder = index)
                            }
                            onUpdateOrder(updatedList)
                        },
                        itemContent = { _, color ->
                            ColorItemCard(
                                color = color,
                                isSelected = color.hexValue.equals(selectedHex, ignoreCase = true),
                                onColorSelected = { onColorSelected(color.hexValue) },
                                onUpdateColor = onUpdateColor,
                                onDeleteColor = onDeleteColor,
                                onToggleVisibility = { onToggleVisibility(color.id) },
                                showReportVisibility = mode == ColorManagerMode.REPORTS_MANAGER,
                                canDelete = colorsState.size > 1,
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
fun ColorLibraryManagerDialogPreview() {
    MaterialTheme {
        ColorLibraryManagerDialog(
            mode = ColorManagerMode.CATEGORY_PICKER,
            title = "Color Library",
            allColors = listOf(
                AppColor(1L, "#4285F4", "Google Blue", false, 0, false),
                AppColor(2L, "#34A853", "Google Green", false, 1, false)
            ),
            selectedHex = "#4285F4",
            onDismiss = {},
            onColorSelected = {},
            onAddColor = { _, _ -> },
            onUpdateColor = {},
            onDeleteColor = {},
            onUpdateOrder = {},
            onToggleVisibility = {}
        )
    }
}
