package com.moxmose.moxequiplog.ui.options.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import com.moxmose.moxequiplog.R
import com.moxmose.moxequiplog.data.local.AppColor
import com.moxmose.moxequiplog.data.local.Category
import com.moxmose.moxequiplog.ui.options.CategoryUiState
import com.moxmose.moxequiplog.data.local.Image
import com.moxmose.moxequiplog.data.local.MeasurementUnit
import com.moxmose.moxequiplog.data.local.Section
import com.moxmose.moxequiplog.ui.components.*
import com.moxmose.moxequiplog.utils.AppConstants
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SectionManagementDialog(
    allSections: List<Section>,
    allColors: List<AppColor>,
    allImages: List<Image>,
    allUnits: List<MeasurementUnit>,
    categoriesUiState: List<CategoryUiState>,
    onDismiss: () -> Unit,
    onAddSection: (String, String?, String?, String?, Int) -> Unit,
    onUpdateSection: (Section) -> Unit,
    onCloneSection: (Section) -> Unit,
    onDeleteSection: (Section) -> Unit,
    onUpdateSectionsOrder: (List<Section>) -> Unit,
    onShowColorManagerCustom: ((String) -> Unit) -> Unit,
    onAddImage: (String, String) -> Unit,
    sectionUsageCounts: Map<Int, Int>
) {
    var showAddSectionDialog by remember { mutableStateOf(false) }
    var showDismissed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val lazyListState = rememberLazyListState()

    val sectionsState = remember(allSections, showDismissed) {
        allSections.filter { !it.dismissed || showDismissed }.toMutableStateList()
    }

    val categoryColorsMap = remember(categoriesUiState) { categoriesUiState.associate { it.category.id to it.color } }
    val categoryDefaultIconsMap = remember(categoriesUiState) { categoriesUiState.associate { it.category.id to it.defaultIconIdentifier } }
    val categoryDefaultPhotosMap = remember(categoriesUiState) { categoriesUiState.associate { it.category.id to it.defaultPhotoUri } }
    val allCategories = categoriesUiState.map { it.category }.filter {
        it.id != Category.LOGS && it.id != Category.REPORTS && it.id != Category.OPTIONS
    }

    if (showAddSectionDialog) {
        var name by remember { mutableStateOf("") }
        var selectedIcon by remember { mutableStateOf<String?>("build") }
        var selectedPhotoUri by remember { mutableStateOf<String?>(null) }
        var selectedColor by remember { mutableStateOf(AppConstants.DEFAULT_SECTION_COLOR) }
        var selectedUnitId by remember { mutableIntStateOf(1) }
        var showImagePicker by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddSectionDialog = false },
            title = { Text(stringResource(R.string.add_section)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(stringResource(R.string.section_name)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    UnitSelector(
                        measurementUnits = allUnits,
                        selectedUnitId = selectedUnitId,
                        onUnitSelected = { id -> selectedUnitId = id },
                        label = stringResource(R.string.default_measurement_unit),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(stringResource(R.string.select_icon), style = MaterialTheme.typography.labelMedium)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ImageIcon(
                            photoUri = selectedPhotoUri,
                            iconIdentifier = selectedIcon,
                            modifier = Modifier
                                .size(64.dp)
                                .clickable { showImagePicker = true },
                            category = Category.SECTIONS,
                            borderColor = Color(selectedColor.toColorInt()),
                            contentPadding = 8.dp,
                            tint = Color(selectedColor.toColorInt())
                        )

                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(selectedColor.toColorInt()))
                                .border(2.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                .clickable {
                                    onShowColorManagerCustom { newColor ->
                                        selectedColor = newColor
                                    }
                                }
                        )
                    }
                }
            },
            confirmButton = {
                CommonActionButtons(
                    onConfirm = {
                        onAddSection(name, selectedIcon, selectedPhotoUri, selectedColor, selectedUnitId)
                        showAddSectionDialog = false
                    },
                    onDismiss = { showAddSectionDialog = false },
                    confirmText = stringResource(R.string.button_add),
                    confirmIcon = Icons.Default.Add,
                    confirmEnabled = name.isNotBlank(),
                    compactMode = true
                )
            },
            dismissButton = null
        )

        if (showImagePicker) {
            ImagePickerDialog(
                onDismissRequest = { showImagePicker = false },
                photoUri = selectedPhotoUri,
                iconIdentifier = selectedIcon,
                onImageSelected = { (icon, photo) ->
                    selectedIcon = icon
                    selectedPhotoUri = photo
                    showImagePicker = false
                },
                imageLibrary = allImages,
                categories = allCategories,
                categoryColors = categoryColorsMap.toMutableMap().apply { put(Category.SECTIONS, selectedColor) },
                categoryDefaultIcons = categoryDefaultIconsMap,
                categoryDefaultPhotos = categoryDefaultPhotosMap,
                onAddImage = onAddImage,
                onRemoveImage = null,
                onUpdateImageOrder = null,
                onToggleImageVisibility = null,
                onSetDefaultInCategory = null,
                isPhotoUsed = null,
                isPrefsMode = false,
                forcedCategory = Category.SECTIONS
            )
        }
    }

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(modifier = Modifier.padding(16.dp), shape = MaterialTheme.shapes.extraLarge, tonalElevation = 6.dp) {
            Scaffold(
                modifier = Modifier.height(550.dp),
                floatingActionButton = {
                    Column(horizontalAlignment = Alignment.End) {
                        FloatingActionButton(onClick = { showAddSectionDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_section))
                        }
                        Spacer(Modifier.height(8.dp))
                        FloatingActionButton(
                            onClick = { showDismissed = !showDismissed; scope.launch { lazyListState.animateScrollToItem(0) } },
                            containerColor = MaterialTheme.colorScheme.secondary
                        ) {
                            Icon(if (showDismissed) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = null)
                        }
                    }
                }
            ) { paddingValues ->
                Column(Modifier.padding(paddingValues).padding(16.dp)) {
                    Text(text = stringResource(R.string.options_manage_sections), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), textAlign = TextAlign.Center)

                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    ) {
                        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.options_info_drag_reorder),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    DraggableLazyColumn(
                        items = sectionsState,
                        key = { _, section -> section.id },
                        onMove = { from, to -> sectionsState.add(to, sectionsState.removeAt(from)) },
                        onDrop = {
                            val dismissedSections = allSections.filter { it.dismissed && !showDismissed }
                            val fullNewList = sectionsState + dismissedSections
                            onUpdateSectionsOrder(fullNewList.mapIndexed { index, section -> section.copy(displayOrder = index) })
                        },
                        itemContent = { _, section ->
                            SectionItemCard(
                                section = section,
                                allColors = allColors,
                                allImages = allImages,
                                allUnits = allUnits,
                                categoriesUiState = categoriesUiState,
                                usageCount = sectionUsageCounts[section.id] ?: 0,
                                onUpdateSection = onUpdateSection,
                                onCloneSection = onCloneSection,
                                onDeleteSection = onDeleteSection,
                                onShowColorManager = { _, callback ->
                                    onShowColorManagerCustom(callback)
                                },
                                onAddImage = onAddImage,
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
fun SectionManagementDialogPreview() {
    MaterialTheme {
        SectionManagementDialog(
            allSections = listOf(
                Section(1, "Vehicles", "directions_car", null, "#4285F4", 0, false),
                Section(2, "Tools", "build", null, "#34A853", 1, false)
            ),
            allColors = emptyList(),
            allImages = emptyList(),
            allUnits = emptyList(),
            categoriesUiState = emptyList(),
            onDismiss = {},
            onAddSection = { _, _, _, _, _ -> },
            onUpdateSection = {},
            onCloneSection = {},
            onDeleteSection = {},
            onUpdateSectionsOrder = {},
            onShowColorManagerCustom = {},
            onAddImage = { _, _ -> },
            sectionUsageCounts = mapOf(1 to 3, 2 to 8)
        )
    }
}
