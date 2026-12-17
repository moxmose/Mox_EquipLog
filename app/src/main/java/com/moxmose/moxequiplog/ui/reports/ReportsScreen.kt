@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.moxmose.moxequiplog.ui.reports

import android.content.Context
import android.content.Intent
import android.util.Log
import android.graphics.Bitmap
import android.graphics.pdf.PdfDocument
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DonutSmall
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.FilterAltOff
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.core.graphics.toColorInt
import androidx.core.view.drawToBitmap
import com.moxmose.moxequiplog.R
import com.moxmose.moxequiplog.data.local.BenchmarkData
import com.moxmose.moxequiplog.data.local.Category
import com.moxmose.moxequiplog.data.local.ChartPoint
import com.moxmose.moxequiplog.data.local.Equipment
import com.moxmose.moxequiplog.data.local.HeatmapPoint
import com.moxmose.moxequiplog.data.local.PieChartPoint
import com.moxmose.moxequiplog.data.local.ReportFilter
import com.moxmose.moxequiplog.data.local.Section
import com.moxmose.moxequiplog.data.local.TimeGranularity
import com.moxmose.moxequiplog.ui.components.ImageIcon
import com.moxmose.moxequiplog.ui.components.UnifiedSectionSelector
import com.moxmose.moxequiplog.utils.AppConstants
import com.moxmose.moxequiplog.utils.UiConstants
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoZoomState
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisLabelComponent
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisGuidelineComponent
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisTickComponent
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.Zoom
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.core.cartesian.data.columnSeries
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.patrykandpatrick.vico.core.cartesian.layer.ColumnCartesianLayer
import com.patrykandpatrick.vico.core.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.core.common.Fill
import com.patrykandpatrick.vico.core.common.component.LineComponent
import com.patrykandpatrick.vico.core.common.component.ShapeComponent
import com.patrykandpatrick.vico.core.common.shape.CorneredShape
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class ReportDestination {
    MENU, EQUIPMENTS, OPERATIONS, SECTIONS_DIST, EQUIPMENTS_FREQ, OPERATIONS_FREQ, INTERVALS, HEATMAP, BENCHMARKING,
    EQUIPMENTS_VOL, OPERATIONS_VOL, COMBINED_LOGS,
    COSTS_TREND, COSTS_DIST, COSTS_ANALYSIS, JOURNAL
}

@Composable
fun ReportsScreen(viewModel: ReportsViewModel = koinViewModel(), onBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    var currentDestination by rememberSaveable { mutableStateOf(ReportDestination.MENU) }
    BackHandler(enabled = currentDestination != ReportDestination.MENU) { currentDestination = ReportDestination.MENU }
    AnimatedContent(targetState = currentDestination, label = "ReportsNavigation") { destination ->
        when (destination) {
            ReportDestination.MENU -> ReportsMenu(onNavigate = { dest -> currentDestination = dest }, onBack = onBack)
            ReportDestination.EQUIPMENTS -> EquipmentsReportScreen(uiState, viewModel) { currentDestination = ReportDestination.MENU }
            ReportDestination.OPERATIONS -> OperationsReportScreen(uiState, viewModel) { currentDestination = ReportDestination.MENU }
            ReportDestination.SECTIONS_DIST -> SectionsFreqReportScreen(uiState, viewModel) { currentDestination = ReportDestination.MENU }
            ReportDestination.EQUIPMENTS_FREQ -> EquipmentsFreqReportScreen(uiState, viewModel) { currentDestination = ReportDestination.MENU }
            ReportDestination.OPERATIONS_FREQ -> OperationsFreqReportScreen(uiState, viewModel) { currentDestination = ReportDestination.MENU }
            ReportDestination.INTERVALS -> IntervalsReportScreen(uiState, viewModel) { currentDestination = ReportDestination.MENU }
            ReportDestination.HEATMAP -> HeatmapReportScreen(uiState, viewModel) { currentDestination = ReportDestination.MENU }
            ReportDestination.BENCHMARKING -> BenchmarkingReportScreen(uiState, viewModel) { currentDestination = ReportDestination.MENU }
            ReportDestination.EQUIPMENTS_VOL -> EquipmentsVolReportScreen(uiState, viewModel) { currentDestination = ReportDestination.MENU }
            ReportDestination.OPERATIONS_VOL -> OperationsVolReportScreen(uiState, viewModel) { currentDestination = ReportDestination.MENU }
            ReportDestination.COMBINED_LOGS -> CombinedLogsReportScreen(uiState, viewModel) { currentDestination = ReportDestination.MENU }
            ReportDestination.COSTS_TREND -> CostsTrendReportScreen(uiState, viewModel) { currentDestination = ReportDestination.MENU }
            ReportDestination.COSTS_DIST -> CostsDistReportScreen(uiState, viewModel) { currentDestination = ReportDestination.MENU }
            ReportDestination.COSTS_ANALYSIS -> CostsAnalysisReportScreen(uiState, viewModel) { currentDestination = ReportDestination.MENU }
            ReportDestination.JOURNAL -> JournalReportScreen(uiState, viewModel) { currentDestination = ReportDestination.MENU }
        }
    }
}


@Composable
fun ReportBaseScreen(
    title: String,
    onBack: () -> Unit,
    uiState: ReportsUiState,
    viewModel: ReportsViewModel,
    selector: @Composable () -> Unit,
    onSelectAll: (() -> Unit)? = null,
    onInvertSelection: (() -> Unit)? = null,
    onClearSelection: (() -> Unit)? = null,
    granularityEnabled: Boolean = true,
    showVisibilityToggle: Boolean = true,
    content: LazyListScope.() -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    var isSharingPdf by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text(title) }, 
                navigationIcon = { 
                    IconButton(onClick = onBack) { 
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") 
                    } 
                }
            ) 
        }, 
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (isSharingPdf) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) {
                Card {
                    Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        Text(stringResource(R.string.sharing_pdf_report))
                    }
                }
            }
        }

        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
            item {
                UnifiedSectionSelector(
                    allSections = uiState.sections,
                    selectedSectionId = uiState.selectedSectionId,
                    onSectionSelected = { viewModel.onSectionSelected(it); viewModel.refresh() },
                    showDismissedSections = uiState.showDismissedSections,
                    onToggleShowDismissedSections = viewModel::onToggleShowDismissedSections,
                    selectorType = uiState.sectionSelectorType,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
            item { 
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    ReportSelectionHeader(
                        selector = selector, 
                        showDismissed = uiState.showDismissed, 
                        onToggleShowDismissed = if (showVisibilityToggle) { { viewModel.toggleShowDismissed(); viewModel.refresh() } } else null, 
                        onSelectAll = onSelectAll?.let { { it(); viewModel.refresh() } }, 
                        onInvertSelection = onInvertSelection?.let { { it(); viewModel.refresh() } }, 
                        onClearSelection = onClearSelection?.let { { it(); viewModel.refresh() } }
                    ) 
                }
            }
            item { 
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    StandardFilterSection(startDate = uiState.startDate, endDate = uiState.endDate, granularity = uiState.timeGranularity, onDateRangeSelected = viewModel::setDateRange, onGranularitySelected = viewModel::setTimeGranularity, onReset = viewModel::resetDateFilters, onRefresh = viewModel::refresh, enabledGranularity = granularityEnabled)
                }
            }
            item { 
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    FilterManagementRow(savedFilters = uiState.savedFilters, activeFilterName = uiState.activeFilterName, isDirty = uiState.isFilterDirty, onSaveNew = viewModel::saveAsNewFilter, onOverwrite = viewModel::overwriteActiveFilter, onApply = { viewModel.applySavedFilter(it); viewModel.refresh() }, onDelete = viewModel::deleteSavedFilter)
                }
            }
            content()

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = {
                            val csvData = viewModel.getCsvExportData(title)
                            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                            val fileName = "Export_${title.replace(" ", "_")}_$timestamp.csv"
                            shareCsvFile(context, fileName, csvData)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.export_data_csv))
                    }

                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                try {
                                    // 1. Catturiamo la bitmap della vista corrente (viewport)
                                    val bitmap = view.drawToBitmap(Bitmap.Config.ARGB_8888)
                                    
                                    // 2. Mostriamo l'overlay di elaborazione
                                    isSharingPdf = true
                                    
                                    val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                                    val fileName = "Snapshot_${title.replace(" ", "_")}_$timestamp.pdf"
                                    val pdfFile = File(context.cacheDir, fileName)
                                    
                                    val document = PdfDocument()
                                    
                                    // Creiamo una singola pagina della dimensione esatta dello screenshot
                                    val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, 1).create()
                                    val page = document.startPage(pageInfo)
                                    
                                    page.canvas.drawBitmap(bitmap, 0f, 0f, null)
                                    document.finishPage(page)
                                    
                                    pdfFile.outputStream().use { document.writeTo(it) }
                                    document.close()
                                    
                                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", pdfFile)
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/pdf"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Condividi Snapshot PDF"))
                                } catch (e: Exception) {
                                    Log.e("ReportsScreen", "Error creating snapshot PDF", e)
                                    snackbarHostState.showSnackbar("Errore durante la creazione dello snapshot")
                                } finally {
                                    isSharingPdf = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.export_report_pdf) + " (Snapshot)")
                    }
                }
            }
        }
    }
}

fun shareCsvFile(context: Context, fileName: String, content: String) {
    try {
        val file = File(context.cacheDir, fileName)
        file.writeText(content)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, fileName)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Esporta report"))
    } catch (e: Exception) {
        Log.e("ReportsScreen", "Error exporting CSV report", e)
    }
}

@Composable
fun ReportSelectionHeader(
    selector: @Composable (() -> Unit),
    showDismissed: Boolean,
    onToggleShowDismissed: (() -> Unit)? = null,
    onSelectAll: (() -> Unit)? = null,
    onInvertSelection: (() -> Unit)? = null,
    onClearSelection: (() -> Unit)? = null
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.weight(1f)) { selector() }
        
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(0.dp)) {
            if (onToggleShowDismissed != null) {
                VisibilityToggleIconButton(showDismissed, onToggleShowDismissed)
            }
            
            if (onSelectAll != null && onInvertSelection != null && onClearSelection != null) {
                IconButton(onClick = onSelectAll) { Icon(imageVector = Icons.Default.SelectAll, contentDescription = stringResource(R.string.selection_all), tint = MaterialTheme.colorScheme.primary) }
                IconButton(onClick = onInvertSelection) { Icon(imageVector = Icons.Default.SwapHoriz, contentDescription = stringResource(R.string.selection_invert), tint = MaterialTheme.colorScheme.primary) }
                IconButton(onClick = onClearSelection) { Icon(imageVector = Icons.Default.FilterAltOff, contentDescription = stringResource(R.string.selection_clear), tint = MaterialTheme.colorScheme.primary) }
            }
        }
    }
}

@Composable
fun VisibilityToggleIconButton(showDismissed: Boolean, onToggle: () -> Unit) {
    IconButton(onClick = onToggle, colors = IconButtonDefaults.iconButtonColors(containerColor = if (showDismissed) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)) { 
        Icon(imageVector = if (showDismissed) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = if (showDismissed) stringResource(R.string.hide_dismissed) else stringResource(R.string.show_dismissed), tint = if (showDismissed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> GenericMultiSelector(
    items: List<T>,
    selectedIds: Set<Int>,
    onToggleSelection: (Int) -> Unit,
    categoryColor: Color,    chartColors: List<Color>,
    label: String,
    placeholder: String,
    category: String,
    getId: (T) -> Int,
    getDescription: (T) -> String,
    getIconIdentifier: (T) -> String?,
    getPhotoUri: (T) -> String?
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    val displayText = if (selectedIds.isEmpty()) placeholder else {
        val firstSelected = items.find { getId(it) == selectedIds.first() }?.let(getDescription)?.takeIf { it.isNotBlank() }
        if (selectedIds.size > 1) "$firstSelected + ${selectedIds.size - 1}" else firstSelected ?: "ID: ${selectedIds.first()}"
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = displayText,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = categoryColor,
                focusedLabelColor = categoryColor
            ),
            singleLine = true,
            maxLines = 1,
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            items.forEachIndexed { index, item ->
                val id = getId(item)
                val isSelected = id in selectedIds

                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Checkbox(checked = isSelected, onCheckedChange = null)

                            // Pallino colore grafico
                            val dotColor = if (chartColors.isNotEmpty()) chartColors[index % chartColors.size] else categoryColor
                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(if (isSelected) dotColor else Color.Transparent.copy(alpha = 0.1f)))

                            ImageIcon(
                                iconIdentifier = getIconIdentifier(item),
                                photoUri = getPhotoUri(item),
                                modifier = Modifier.size(24.dp),
                                category = category,
                                tint = if (isSelected) categoryColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = getDescription(item),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    },
                    onClick = {
                        onToggleSelection(id)
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}


// --- SCREENS ---

@Composable
fun EquipmentsReportScreen(uiState: ReportsUiState, viewModel: ReportsViewModel, onBack: () -> Unit) {
    val categoryColor = Color(uiState.equipmentCategoryColor.toColorInt())
    val chartColors = rememberChartColors(uiState.colorMode, uiState.customColors)
    val allIds = remember(uiState.equipments) { uiState.equipments.map { it.id } }
    val selectedIdsOnly = remember(uiState.equipments, uiState.selectedEquipmentIds) { uiState.equipments.map { it.id }.filter { it in uiState.selectedEquipmentIds } }
    
    ReportBaseScreen(title = stringResource(R.string.report_equipment_title), onBack = onBack, uiState = uiState, viewModel = viewModel, selector = { GenericMultiSelector(items = uiState.equipments, selectedIds = uiState.selectedEquipmentIds, onToggleSelection = { viewModel.toggleEquipmentSelection(it); viewModel.refresh() }, categoryColor = categoryColor, chartColors = chartColors, label = stringResource(R.string.navigation_equipment), placeholder = stringResource(R.string.select_equipment), category = Category.EQUIPMENT, getId = { it.id }, getDescription = { it.description }, getIconIdentifier = { it.iconIdentifier }, getPhotoUri = { it.photoUri }) }, onSelectAll = viewModel::selectAllEquipment, onInvertSelection = viewModel::invertEquipmentSelection, onClearSelection = viewModel::clearEquipmentSelection) {
        item { EquipmentChartCard(chartData = uiState.equipmentChartData, unitLabel = uiState.equipmentUnitLabel, hasMixedUnits = uiState.hasMixedUnits, decimalPlaces = uiState.equipmentMaxDecimalPlaces, requestedGranularity = uiState.timeGranularity, effectiveGranularity = uiState.effectiveGranularity, colors = chartColors, allStableIds = allIds, selectedIds = selectedIdsOnly, equipments = uiState.equipments) }
    }
}

@Composable
fun OperationsReportScreen(uiState: ReportsUiState, viewModel: ReportsViewModel, onBack: () -> Unit) {
    val categoryColor = Color(uiState.operationCategoryColor.toColorInt())
    val chartColors = rememberChartColors(uiState.colorMode, uiState.customColors)
    val allIds = remember(uiState.operationTypes) { uiState.operationTypes.map { it.id } }
    val selectedIdsOnly = remember(uiState.operationTypes, uiState.selectedOperationTypeIds) { uiState.operationTypes.map { it.id }.filter { it in uiState.selectedOperationTypeIds } }
    
    ReportBaseScreen(title = stringResource(R.string.report_operations_title), onBack = onBack, uiState = uiState, viewModel = viewModel, selector = { GenericMultiSelector(items = uiState.operationTypes, selectedIds = uiState.selectedOperationTypeIds, onToggleSelection = { viewModel.toggleOperationTypeSelection(it); viewModel.refresh() }, categoryColor = categoryColor, chartColors = chartColors, label = stringResource(R.string.navigation_operations), placeholder = stringResource(R.string.select_operation_type), category = Category.OPERATION, getId = { it.id }, getDescription = { it.description }, getIconIdentifier = { it.iconIdentifier }, getPhotoUri = { it.photoUri }) }, onSelectAll = viewModel::selectAllOperationTypes, onInvertSelection = viewModel::invertOperationTypeSelection, onClearSelection = viewModel::clearOperationTypeSelection) {
        item { Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) { Column(modifier = Modifier.padding(16.dp)) { val unitsPart = if (uiState.operationUnitLabel.isNotBlank()) uiState.operationUnitLabel.split(", ").joinToString("") { "[$it]" } else "" ; Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(text = "$unitsPart ${stringResource(R.string.report_value_over_time)}", style = MaterialTheme.typography.titleMedium) ; if (uiState.opHasMixedUnits) Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.extraSmall) { Icon(imageVector = Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(14.dp).padding(2.dp), tint = MaterialTheme.colorScheme.onErrorContainer) } } ; if (uiState.opHasMixedUnits) Text(text = stringResource(R.string.mixed_units_warning), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 4.dp)) ; Spacer(modifier = Modifier.height(16.dp)); MultiLineChart(chartDataMap = uiState.operationChartData, decimalPlaces = uiState.operationMaxDecimalPlaces, requestedGranularity = uiState.timeGranularity, effectiveGranularity = uiState.effectiveGranularity, finalColors = chartColors, allStableIds = allIds) ; if (uiState.operationChartData.any { it.value.isNotEmpty() }) { Spacer(modifier = Modifier.height(16.dp)); ChartLegend(items = selectedIdsOnly.mapNotNull { id -> uiState.operationTypes.find { it.id == id }?.description?.let { id to it } }, colors = chartColors, allStableIds = allIds) } } } }
    }
}

@Composable
fun SectionsFreqReportScreen(uiState: ReportsUiState, viewModel: ReportsViewModel, onBack: () -> Unit) {
    ReportBaseScreen(
        title = stringResource(R.string.report_section_sections_freq),
        onBack = onBack,
        uiState = uiState,
        viewModel = viewModel,
        selector = { },
        showVisibilityToggle = false
    ) {
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                PieChartCard(
                    title = stringResource(R.string.report_section_sections_freq),
                    distribution = uiState.sectionDistribution,
                    unit = null
                )
            }
        }
    }
}

@Composable
fun EquipmentsFreqReportScreen(uiState: ReportsUiState, viewModel: ReportsViewModel, onBack: () -> Unit) {
    val categoryColor = Color(uiState.equipmentCategoryColor.toColorInt())
    val chartColors = rememberChartColors(uiState.colorMode, uiState.customColors)
    ReportBaseScreen(title = stringResource(R.string.report_equipment_freq_title), onBack = onBack, uiState = uiState, viewModel = viewModel, selector = { GenericMultiSelector(items = uiState.equipments, selectedIds = uiState.selectedEquipmentIds, onToggleSelection = { viewModel.toggleEquipmentSelection(it); viewModel.refresh() }, categoryColor = categoryColor, chartColors = chartColors, label = stringResource(R.string.navigation_equipment), placeholder = stringResource(R.string.select_equipment), category = Category.EQUIPMENT, getId = { it.id }, getDescription = { it.description }, getIconIdentifier = { it.iconIdentifier }, getPhotoUri = { it.photoUri }) }, onSelectAll = viewModel::selectAllEquipment, onInvertSelection = viewModel::invertEquipmentSelection, onClearSelection = viewModel::clearEquipmentSelection) {
        if (uiState.timeGranularity == null || uiState.equipmentDistributionByPeriod.isEmpty()) {
            item { 
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    PieChartCard(title = stringResource(R.string.report_section_equipment_freq), distribution = uiState.equipmentDistribution) 
                }
            }
        } else {
            items(uiState.equipmentDistributionByPeriod.keys.toList()) { period ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    PieChartCard(title = "${stringResource(R.string.report_section_equipment_freq)}: $period", distribution = uiState.equipmentDistributionByPeriod[period] ?: emptyList())
                }
            }
        }
    }
}

@Composable
fun OperationsFreqReportScreen(uiState: ReportsUiState, viewModel: ReportsViewModel, onBack: () -> Unit) {
    val categoryColor = Color(uiState.operationCategoryColor.toColorInt())
    val chartColors = rememberChartColors(uiState.colorMode, uiState.customColors)
    ReportBaseScreen(title = stringResource(R.string.report_operations_freq_title), onBack = onBack, uiState = uiState, viewModel = viewModel, selector = { GenericMultiSelector(items = uiState.operationTypes, selectedIds = uiState.selectedOperationTypeIds, onToggleSelection = { viewModel.toggleOperationTypeSelection(it); viewModel.refresh() }, categoryColor = categoryColor, chartColors = chartColors, label = stringResource(R.string.navigation_operations), placeholder = stringResource(R.string.select_operation_type), category = Category.OPERATION, getId = { it.id }, getDescription = { it.description }, getIconIdentifier = { it.iconIdentifier }, getPhotoUri = { it.photoUri }) }, onSelectAll = viewModel::selectAllOperationTypes, onInvertSelection = viewModel::invertOperationTypeSelection, onClearSelection = viewModel::clearOperationTypeSelection) {
        if (uiState.timeGranularity == null || uiState.operationDistributionByPeriod.isEmpty()) {
            item { 
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    PieChartCard(title = stringResource(R.string.report_section_operations_freq), distribution = uiState.operationDistribution) 
                }
            }
        } else {
            items(uiState.operationDistributionByPeriod.keys.toList()) { period ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    PieChartCard(title = "${stringResource(R.string.report_section_operations_freq)}: $period", distribution = uiState.operationDistributionByPeriod[period] ?: emptyList())
                }
            }
        }
    }
}

@Composable
fun IntervalsReportScreen(uiState: ReportsUiState, viewModel: ReportsViewModel, onBack: () -> Unit) {
    val categoryColor = Color(uiState.equipmentCategoryColor.toColorInt())
    val chartColors = rememberChartColors(uiState.colorMode, uiState.customColors)
    val allIds = remember(uiState.equipments) { uiState.equipments.map { it.id } }
    val selectedIdsOnly = remember(uiState.equipments, uiState.selectedEquipmentIds) { uiState.equipments.map { it.id }.filter { it in uiState.selectedEquipmentIds } }
    
    ReportBaseScreen(title = stringResource(R.string.report_intervals_title), onBack = onBack, uiState = uiState, viewModel = viewModel, selector = { GenericMultiSelector(items = uiState.equipments, selectedIds = uiState.selectedEquipmentIds, onToggleSelection = { viewModel.toggleEquipmentSelection(it); viewModel.refresh() }, categoryColor = categoryColor, chartColors = chartColors, label = stringResource(R.string.navigation_equipment), placeholder = stringResource(R.string.select_equipment), category = Category.EQUIPMENT, getId = { it.id }, getDescription = { it.description }, getIconIdentifier = { it.iconIdentifier }, getPhotoUri = { it.photoUri }) }, onSelectAll = viewModel::selectAllEquipment, onInvertSelection = viewModel::invertEquipmentSelection, onClearSelection = viewModel::clearEquipmentSelection) {
        item { 
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                EquipmentChartCard(title = stringResource(R.string.report_delta_label), chartData = uiState.intervalData, unitLabel = uiState.equipmentUnitLabel, hasMixedUnits = uiState.hasMixedUnits, decimalPlaces = uiState.equipmentMaxDecimalPlaces, requestedGranularity = uiState.timeGranularity, effectiveGranularity = uiState.effectiveGranularity, colors = chartColors, allStableIds = allIds, selectedIds = selectedIdsOnly, equipments = uiState.equipments) 
            }
        }
    }
}

@Composable
fun HeatmapReportScreen(uiState: ReportsUiState, viewModel: ReportsViewModel, onBack: () -> Unit) {
    val categoryColor = Color(uiState.equipmentCategoryColor.toColorInt())
    ReportBaseScreen(title = stringResource(R.string.report_heatmap_title), onBack = onBack, uiState = uiState, viewModel = viewModel, selector = { GenericMultiSelector(items = uiState.equipments, selectedIds = uiState.selectedEquipmentIds, onToggleSelection = { viewModel.toggleEquipmentSelection(it); viewModel.refresh() }, categoryColor = categoryColor, chartColors = emptyList(), label = stringResource(R.string.navigation_equipment), placeholder = stringResource(R.string.select_equipment), category = Category.EQUIPMENT, getId = { it.id }, getDescription = { it.description }, getIconIdentifier = { it.iconIdentifier }, getPhotoUri = { it.photoUri }) }, onSelectAll = viewModel::selectAllEquipment, onInvertSelection = viewModel::invertEquipmentSelection, onClearSelection = viewModel::clearEquipmentSelection, granularityEnabled = false) {
        item { 
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                HeatmapCard(title = stringResource(R.string.report_heatmap_title), data = uiState.heatmapData, baseColor = categoryColor) 
            }
        }
    }
}

@Composable
fun BenchmarkingReportScreen(uiState: ReportsUiState, viewModel: ReportsViewModel, onBack: () -> Unit) {
    val categoryColor = Color(uiState.equipmentCategoryColor.toColorInt())
    val chartColors = rememberChartColors(uiState.colorMode, uiState.customColors)
    ReportBaseScreen(title = stringResource(R.string.report_benchmarking_title), onBack = onBack, uiState = uiState, viewModel = viewModel, selector = { GenericMultiSelector(items = uiState.equipments, selectedIds = uiState.selectedEquipmentIds, onToggleSelection = { viewModel.toggleEquipmentSelection(it); viewModel.refresh() }, categoryColor = categoryColor, chartColors = chartColors, label = stringResource(R.string.navigation_equipment), placeholder = stringResource(R.string.select_equipment), category = Category.EQUIPMENT, getId = { it.id }, getDescription = { it.description }, getIconIdentifier = { it.iconIdentifier }, getPhotoUri = { it.photoUri }) }, onSelectAll = viewModel::selectAllEquipment, onInvertSelection = viewModel::invertEquipmentSelection, onClearSelection = viewModel::clearEquipmentSelection) {
        if (uiState.timeGranularity == null || uiState.timeGranularity == TimeGranularity.HOURS) {
            item { 
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    BenchmarkCard(data = uiState.benchmarkData, colors = chartColors) 
                }
            }
        } else {
            items(uiState.benchmarkByPeriod.keys.toList()) { period ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    BenchmarkCard(title = "${stringResource(R.string.report_benchmarking_title)}: $period", data = uiState.benchmarkByPeriod[period] ?: emptyList(), colors = chartColors)
                }
            }
        }
    }
}

@Composable
fun EquipmentsVolReportScreen(uiState: ReportsUiState, viewModel: ReportsViewModel, onBack: () -> Unit) {
    val categoryColor = Color(uiState.equipmentCategoryColor.toColorInt())
    val chartColors = rememberChartColors(uiState.colorMode, uiState.customColors)
    val allIds = remember(uiState.equipments) { uiState.equipments.map { it.id } }
    val selectedIdsOnly = remember(uiState.equipments, uiState.selectedEquipmentIds) { uiState.equipments.map { it.id }.filter { it in uiState.selectedEquipmentIds } }
    
    ReportBaseScreen(title = stringResource(R.string.report_equipment_vol_title), onBack = onBack, uiState = uiState, viewModel = viewModel, selector = { GenericMultiSelector(items = uiState.equipments, selectedIds = uiState.selectedEquipmentIds, onToggleSelection = { viewModel.toggleEquipmentSelection(it); viewModel.refresh() }, categoryColor = categoryColor, chartColors = chartColors, label = stringResource(R.string.navigation_equipment), placeholder = stringResource(R.string.select_equipment), category = Category.EQUIPMENT, getId = { it.id }, getDescription = { it.description }, getIconIdentifier = { it.iconIdentifier }, getPhotoUri = { it.photoUri }) }, onSelectAll = viewModel::selectAllEquipment, onInvertSelection = viewModel::invertEquipmentSelection, onClearSelection = viewModel::clearEquipmentSelection) {
        item { 
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                EquipmentChartCard(title = stringResource(R.string.report_volume_label), chartData = uiState.equipmentVolumeData, unitLabel = "", hasMixedUnits = false, decimalPlaces = 0, requestedGranularity = uiState.timeGranularity, effectiveGranularity = uiState.effectiveGranularity, colors = chartColors, allStableIds = allIds, selectedIds = selectedIdsOnly, equipments = uiState.equipments) 
            }
        }
    }
}

@Composable
fun OperationsVolReportScreen(uiState: ReportsUiState, viewModel: ReportsViewModel, onBack: () -> Unit) {
    val categoryColor = Color(uiState.operationCategoryColor.toColorInt())
    val chartColors = rememberChartColors(uiState.colorMode, uiState.customColors)
    val allIds = remember(uiState.operationTypes) { uiState.operationTypes.map { it.id } }
    val selectedIdsOnly = remember(uiState.operationTypes, uiState.selectedOperationTypeIds) { uiState.operationTypes.map { it.id }.filter { it in uiState.selectedOperationTypeIds } }
    
    ReportBaseScreen(title = stringResource(R.string.report_operations_vol_title), onBack = onBack, uiState = uiState, viewModel = viewModel, selector = { GenericMultiSelector(items = uiState.operationTypes, selectedIds = uiState.selectedOperationTypeIds, onToggleSelection = { viewModel.toggleOperationTypeSelection(it); viewModel.refresh() }, categoryColor = categoryColor, chartColors = chartColors, label = stringResource(R.string.navigation_operations), placeholder = stringResource(R.string.select_operation_type), category = Category.OPERATION, getId = { it.id }, getDescription = { it.description }, getIconIdentifier = { it.iconIdentifier }, getPhotoUri = { it.photoUri }) }, onSelectAll = viewModel::selectAllOperationTypes, onInvertSelection = viewModel::invertOperationTypeSelection, onClearSelection = viewModel::clearOperationTypeSelection) {
        item { 
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) { Column(modifier = Modifier.padding(16.dp)) { Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(text = stringResource(R.string.report_volume_label), style = MaterialTheme.typography.titleMedium) } ; Spacer(modifier = Modifier.height(16.dp)); MultiLineChart(chartDataMap = uiState.operationVolumeData, decimalPlaces = 0, requestedGranularity = uiState.timeGranularity, effectiveGranularity = uiState.effectiveGranularity, finalColors = chartColors, allStableIds = allIds) ; if (uiState.operationVolumeData.any { it.value.isNotEmpty() }) { Spacer(modifier = Modifier.height(16.dp)); ChartLegend(items = selectedIdsOnly.mapNotNull { id -> uiState.operationTypes.find { it.id == id }?.description?.let { id to it } }, colors = chartColors, allStableIds = allIds) } } } 
            }
        }
    }
}

@Composable
fun CombinedLogsReportScreen(uiState: ReportsUiState, viewModel: ReportsViewModel, onBack: () -> Unit) {
    val chartColors = rememberChartColors(uiState.colorMode, uiState.customColors)
    ReportBaseScreen(
        title = stringResource(R.string.report_combined_logs_title),
        onBack = onBack,
        uiState = uiState,
        viewModel = viewModel,
        showVisibilityToggle = false,
        selector = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Riga Equipaggiamenti
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        GenericMultiSelector(
                            items = uiState.equipments,
                            selectedIds = uiState.selectedEquipmentIds,
                            onToggleSelection = { viewModel.toggleEquipmentSelection(it); viewModel.refresh() },
                            categoryColor = Color(uiState.equipmentCategoryColor.toColorInt()),
                            chartColors = emptyList(),
                            label = stringResource(R.string.navigation_equipment),
                            placeholder = stringResource(R.string.select_equipment),
                            category = Category.EQUIPMENT,
                            getId = { it.id },
                            getDescription = { it.description },
                            getIconIdentifier = { it.iconIdentifier },
                            getPhotoUri = { it.photoUri }
                        )
                    }
                    VisibilityToggleIconButton(uiState.showDismissed) { viewModel.toggleShowDismissed(); viewModel.refresh() }
                    IconButton(onClick = { viewModel.selectAllEquipment(); viewModel.refresh() }) {
                        Icon(Icons.Default.SelectAll, contentDescription = stringResource(R.string.selection_all), tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { viewModel.invertEquipmentSelection(); viewModel.refresh() }) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = stringResource(R.string.selection_invert), tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { viewModel.clearEquipmentSelection(); viewModel.refresh() }) {
                        Icon(Icons.Default.FilterAltOff, contentDescription = stringResource(R.string.selection_clear), tint = MaterialTheme.colorScheme.primary)
                    }
                }

                // Riga Operazioni
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        GenericMultiSelector(
                            items = uiState.operationTypes,
                            selectedIds = uiState.selectedOperationTypeIds,
                            onToggleSelection = { viewModel.toggleOperationTypeSelection(it); viewModel.refresh() },
                            categoryColor = Color(uiState.operationCategoryColor.toColorInt()),
                            chartColors = emptyList(),
                            label = stringResource(R.string.navigation_operations),
                            placeholder = stringResource(R.string.select_operation_type),
                            category = Category.OPERATION,
                            getId = { it.id },
                            getDescription = { it.description },
                            getIconIdentifier = { it.iconIdentifier },
                            getPhotoUri = { it.photoUri }
                        )
                    }
                    VisibilityToggleIconButton(uiState.showDismissed) { viewModel.toggleShowDismissed(); viewModel.refresh() }
                    IconButton(onClick = { viewModel.selectAllOperationTypes(); viewModel.refresh() }) {
                        Icon(Icons.Default.SelectAll, contentDescription = stringResource(R.string.selection_all), tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { viewModel.invertOperationTypeSelection(); viewModel.refresh() }) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = stringResource(R.string.selection_invert), tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { viewModel.clearOperationTypeSelection(); viewModel.refresh() }) {
                        Icon(Icons.Default.FilterAltOff, contentDescription = stringResource(R.string.selection_clear), tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        },
        onSelectAll = null,
        onInvertSelection = null,
        onClearSelection = null
    ) {
        item { 
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) { 
                Column(modifier = Modifier.padding(16.dp)) { 
                    val unitsPart = if (uiState.operationUnitLabel.isNotBlank()) uiState.operationUnitLabel.split(", ").joinToString("") { "[$it]" } else ""
                    Text(text = "$unitsPart ${stringResource(R.string.report_value_over_time)}", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    val dataWithPoints = uiState.combinedLogsData.filter { it.value.isNotEmpty() }
                    if (dataWithPoints.isNotEmpty()) {
                        val modelProducer = remember { CartesianChartModelProducer() }
                        val lineStyles = remember(dataWithPoints, chartColors) { 
                            dataWithPoints.keys.mapIndexed { index, _ -> 
                                val color = chartColors[if (chartColors.isNotEmpty()) index % chartColors.size else 0]
                                LineCartesianLayer.Line(
                                    fill = LineCartesianLayer.LineFill.single(fill = Fill(color.toArgb())),
                                    pointConnector = LineCartesianLayer.PointConnector.cubic(curvature = 0.4f),
                                    pointProvider = LineCartesianLayer.PointProvider.single(
                                        LineCartesianLayer.Point(
                                            ShapeComponent(
                                                shape = CorneredShape.Pill,
                                                color = color.toArgb(),
                                            ),
                                            sizeDp = 4f
                                        )
                                    )
                                )
                            } 
                        }
                        val effectiveGranularity = uiState.effectiveGranularity
                        val dateFormat = remember(effectiveGranularity) { 
                            when (effectiveGranularity) { 
                                TimeGranularity.MINUTES_5, TimeGranularity.MINUTES_15, TimeGranularity.HOURS -> SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
                                TimeGranularity.DAYS, TimeGranularity.WEEKS -> SimpleDateFormat("dd/MM", Locale.getDefault())
                                TimeGranularity.MONTHS -> SimpleDateFormat("MMM yy", Locale.getDefault())
                                TimeGranularity.YEARS -> SimpleDateFormat("yyyy", Locale.getDefault())
                                null -> SimpleDateFormat("dd/MM/yy HH:mm", Locale.getDefault())
                            }.apply { timeZone = TimeZone.getTimeZone("UTC") }
                        }
                        val minDate = remember(dataWithPoints) { dataWithPoints.values.flatten().minOfOrNull { it.date } ?: 0L }
                        val stepMs = remember(effectiveGranularity) {
                            when (effectiveGranularity) {
                                TimeGranularity.MINUTES_5 -> 5 * 60 * 1000.0
                                TimeGranularity.MINUTES_15 -> 15 * 60 * 1000.0
                                TimeGranularity.HOURS -> 60 * 60 * 1000.0
                                TimeGranularity.DAYS -> 24 * 60 * 60 * 1000.0
                                TimeGranularity.WEEKS -> 7 * 24 * 60 * 60 * 1000.0
                                TimeGranularity.MONTHS -> 30 * 24 * 60 * 60 * 1000.0
                                TimeGranularity.YEARS -> 365 * 24 * 60 * 60 * 1000.0
                                else -> 1.0
                            }
                        }
                        LaunchedEffect(dataWithPoints, effectiveGranularity, minDate, stepMs) { 
                            modelProducer.runTransaction { 
                                lineSeries { 
                                    dataWithPoints.values.forEach { points -> 
                                        series(
                                            points.map { 
                                                val x = when (effectiveGranularity) {
                                                    TimeGranularity.MONTHS -> {
                                                        val calMin = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = minDate }
                                                        val calCurr = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = it.date }
                                                        (calCurr.get(Calendar.YEAR) - calMin.get(Calendar.YEAR)) * 12.0 + (calCurr.get(Calendar.MONTH) - calMin.get(Calendar.MONTH))
                                                    }
                                                    TimeGranularity.YEARS -> {
                                                        val calMin = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = minDate }
                                                        val calCurr = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = it.date }
                                                        (calCurr.get(Calendar.YEAR) - calMin.get(Calendar.YEAR)).toDouble()
                                                    }
                                                    else -> (it.date - minDate) / stepMs
                                                }
                                                val roundedX = Math.round(x * 10000.0) / 10000.0
                                                roundedX
                                            }, 
                                            points.map { it.value }
                                        ) 
                                    } 
                                } 
                            } 
                        }
                        key(uiState.timeGranularity, effectiveGranularity, dataWithPoints.keys, chartColors) {
                            CartesianChartHost(
                                chart = rememberCartesianChart(
                                    rememberLineCartesianLayer(lineProvider = LineCartesianLayer.LineProvider.series(lineStyles)),
                                    startAxis = VerticalAxis.rememberStart(
                                        valueFormatter = CartesianValueFormatter { _, value, _ -> String.format(Locale.US, "%.${uiState.operationMaxDecimalPlaces}f", value) }
                                    ),
                                    bottomAxis = HorizontalAxis.rememberBottom(
                                        itemPlacer = remember(effectiveGranularity) {
                                            HorizontalAxis.ItemPlacer.aligned()
                                        },
                                        valueFormatter = CartesianValueFormatter { _, value, _ ->
                                            val date = when (effectiveGranularity) {
                                                TimeGranularity.MONTHS -> {
                                                    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = minDate }
                                                    cal.add(Calendar.MONTH, value.toInt())
                                                    cal.time
                                                }
                                                TimeGranularity.YEARS -> {
                                                    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = minDate }
                                                    cal.add(Calendar.YEAR, value.toInt())
                                                    cal.time
                                                }
                                                else -> Date(minDate + (value * stepMs).toLong())
                                            }
                                            if (effectiveGranularity == TimeGranularity.MONTHS || effectiveGranularity == TimeGranularity.YEARS) {
                                                val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = date.time }
                                                if (effectiveGranularity == TimeGranularity.MONTHS && cal.get(Calendar.DAY_OF_MONTH) != 1) return@CartesianValueFormatter "\u200B"
                                                if (effectiveGranularity == TimeGranularity.YEARS && cal.get(Calendar.DAY_OF_YEAR) != 1) return@CartesianValueFormatter "\u200B"
                                            }
                                            dateFormat.format(date)
                                        },
                                        label = rememberAxisLabelComponent(color = if (uiState.timeGranularity != null && uiState.timeGranularity != effectiveGranularity) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface),
                                        guideline = rememberAxisGuidelineComponent(),
                                        tick = rememberAxisTickComponent(),
                                    ),
                                ),
                                modelProducer = modelProducer,
                                zoomState = rememberVicoZoomState(initialZoom = Zoom.max(Zoom.Content, Zoom.x(12.0))),
                                modifier = Modifier.fillMaxWidth().height(250.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start), verticalArrangement = Arrangement.spacedBy(8.dp)) { 
                            dataWithPoints.keys.forEachIndexed { index, key -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) { val boxColor = if (chartColors.isNotEmpty()) chartColors[index % chartColors.size] else Color.Gray ; Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(boxColor)) ; Spacer(modifier = Modifier.width(6.dp)); Text(text = key, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 10.sp) } } 
                        }
                    } else NoDataPlaceholder()
                } 
            } 
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsMenu(onNavigate: (ReportDestination) -> Unit, onBack: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.reports_title)) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }) }, containerColor = Color.Transparent) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).padding(horizontal = 16.dp).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
            item { Text(stringResource(R.string.um_trend), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp)) }
            item { ReportMenuCard(title = stringResource(R.string.report_equipment_title), description = stringResource(R.string.report_equipment_desc), icon = Icons.Default.PrecisionManufacturing, onClick = { onNavigate(ReportDestination.EQUIPMENTS) }) }
            item { ReportMenuCard(title = stringResource(R.string.report_operations_title), description = stringResource(R.string.report_operations_desc), icon = Icons.Default.Settings, onClick = { onNavigate(ReportDestination.OPERATIONS) }) }
            item { ReportMenuCard(title = stringResource(R.string.report_combined_logs_title), description = stringResource(R.string.report_combined_logs_desc), icon = Icons.Default.QueryStats, onClick = { onNavigate(ReportDestination.COMBINED_LOGS) }) }
            
            item { Text(stringResource(R.string.distribution_analysis), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp)) }
            item { ReportMenuCard(title = stringResource(R.string.report_section_sections_freq), description = stringResource(R.string.report_sections_freq_desc), icon = Icons.Default.GridView, onClick = { onNavigate(ReportDestination.SECTIONS_DIST) }) }
            item { ReportMenuCard(title = stringResource(R.string.report_equipment_freq_title), description = stringResource(R.string.report_equipment_freq_desc), icon = Icons.Default.PieChart, onClick = { onNavigate(ReportDestination.EQUIPMENTS_FREQ) }) }
            item { ReportMenuCard(title = stringResource(R.string.report_operations_freq_title), description = stringResource(R.string.report_operations_freq_desc), icon = Icons.Default.BarChart, onClick = { onNavigate(ReportDestination.OPERATIONS_FREQ) }) }
            item { ReportMenuCard(title = stringResource(R.string.report_equipment_vol_title), description = stringResource(R.string.report_equipment_vol_desc), icon = Icons.Default.Numbers, onClick = { onNavigate(ReportDestination.EQUIPMENTS_VOL) }) }
            item { ReportMenuCard(title = stringResource(R.string.report_operations_vol_title), description = stringResource(R.string.report_operations_vol_desc), icon = Icons.Default.History, onClick = { onNavigate(ReportDestination.OPERATIONS_VOL) }) }

            item { Text("Advanced Analytics", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp)) }
            item { ReportMenuCard(title = stringResource(R.string.report_intervals_title), description = stringResource(R.string.report_intervals_desc), icon = Icons.AutoMirrored.Filled.TrendingUp, onClick = { onNavigate(ReportDestination.INTERVALS) }) }
            item { ReportMenuCard(title = stringResource(R.string.report_heatmap_title), description = stringResource(R.string.report_heatmap_desc), icon = Icons.Default.GridView, onClick = { onNavigate(ReportDestination.HEATMAP) }) }
            item { ReportMenuCard(title = stringResource(R.string.report_benchmarking_title), description = stringResource(R.string.report_benchmarking_desc), icon = Icons.Default.Compare, onClick = { onNavigate(ReportDestination.BENCHMARKING) }) }

            item { Text(stringResource(R.string.journal_section), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp)) }
            item { ReportMenuCard(title = stringResource(R.string.report_journal_title), description = stringResource(R.string.report_journal_desc), icon = Icons.AutoMirrored.Filled.MenuBook, onClick = { onNavigate(ReportDestination.JOURNAL) }) }

            item { Text(stringResource(R.string.cost_analysis), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp)) }
            item { ReportMenuCard(title = stringResource(R.string.report_costs_trend_title), description = stringResource(R.string.report_costs_trend_desc), icon = Icons.Default.Payments, onClick = { onNavigate(ReportDestination.COSTS_TREND) }) }
            item { ReportMenuCard(title = stringResource(R.string.report_costs_dist_title), description = stringResource(R.string.report_costs_dist_desc), icon = Icons.Default.DonutSmall, onClick = { onNavigate(ReportDestination.COSTS_DIST) }) }
            item { ReportMenuCard(title = stringResource(R.string.report_costs_analysis_title), description = stringResource(R.string.report_costs_analysis_desc), icon = Icons.Default.Insights, onClick = { onNavigate(ReportDestination.COSTS_ANALYSIS) }) }
        }
    }
}

@Composable
fun ReportMenuCard(title: String, description: String, icon: ImageVector, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            // Applicando weight(1f) qui, la colonna occuperà solo lo spazio disponibile tra le due icone
            Column(modifier = Modifier.weight(1f)) { 
                Text(text = title, style = MaterialTheme.typography.titleMedium) 
                Text(text = description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) 
            }
            Spacer(modifier = Modifier.width(16.dp)) 
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
        }
    }
}

@Composable
fun EquipmentChartCard(title: String? = null, chartData: Map<Int, List<ChartPoint>>, unitLabel: String, hasMixedUnits: Boolean, decimalPlaces: Int, requestedGranularity: TimeGranularity?, effectiveGranularity: TimeGranularity?, colors: List<Color>, allStableIds: List<Int>, selectedIds: List<Int>, equipments: List<Equipment>) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
        Column(modifier = Modifier.padding(16.dp)) {
            val unitsPart = if (unitLabel.isNotBlank()) unitLabel.split(", ").joinToString("") { "[$it]" } else ""
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(text = "$unitsPart ${title ?: stringResource(R.string.report_value_over_time)}", style = MaterialTheme.typography.titleMedium) ; if (hasMixedUnits) Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.extraSmall) { Icon(imageVector = Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(14.dp).padding(2.dp), tint = MaterialTheme.colorScheme.onErrorContainer) } }
            if (hasMixedUnits) Text(text = stringResource(R.string.mixed_units_warning), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 4.dp))
            Spacer(modifier = Modifier.height(16.dp)) ; MultiLineChart(chartDataMap = chartData, decimalPlaces = decimalPlaces, requestedGranularity = requestedGranularity, effectiveGranularity = effectiveGranularity, finalColors = colors, allStableIds = allStableIds) ; if (chartData.any { it.value.isNotEmpty() }) { Spacer(modifier = Modifier.height(16.dp)); ChartLegend(items = selectedIds.mapNotNull { id -> equipments.find { it.id == id }?.description?.let { id to it } }, colors = colors, allStableIds = allStableIds) }
        }
    }
}

@Composable
fun HeatmapCard(title: String, data: List<HeatmapPoint>, baseColor: Color) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            if (data.isEmpty()) NoDataPlaceholder() else {
                val maxVal = data.maxOfOrNull { it.value } ?: 1 ; val days = listOf("S", "M", "T", "W", "T", "F", "S")
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) { days.forEach { day -> Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) { Text(day, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp) } } }
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (month in 0..11) { Column(verticalArrangement = Arrangement.spacedBy(4.dp)) { for (dow in 1..7) { val point = data.find { it.x == dow && it.y == month } ; val alpha = if (point != null) (point.value.toFloat() / maxVal).coerceAtLeast(0.1f) else 0.05f ; Box(modifier = Modifier.size(24.dp).clip(RoundedCornerShape(4.dp)).background(baseColor.copy(alpha = alpha))) } } }
                    }
                }
            }
        }
    }
}

@Composable
fun BenchmarkCard(title: String? = null, data: List<BenchmarkData>, colors: List<Color>) {
    val modelProducer = remember { CartesianChartModelProducer() }
    LaunchedEffect(data) { if (data.isNotEmpty()) { modelProducer.runTransaction { columnSeries { series(data.map { it.totalValue }) ; series(data.map { it.avgInterval }) } } } }
    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title ?: stringResource(R.string.report_benchmarking_title), style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            if (data.isEmpty()) NoDataPlaceholder() else {
                CartesianChartHost(
                    chart = rememberCartesianChart(
                        rememberColumnCartesianLayer(
                            columnProvider = ColumnCartesianLayer.ColumnProvider.series(
                                colors.take(2).map { color -> LineComponent(color = color.toArgb(), thicknessDp = 16f) }
                            )
                        ),
                        startAxis = VerticalAxis.rememberStart(),
                        bottomAxis = HorizontalAxis.rememberBottom(
                            valueFormatter = CartesianValueFormatter { _, value, _ -> data.getOrNull(value.toInt())?.equipmentName ?: "" }
                        )
                    ),
                    modelProducer = modelProducer,
                    zoomState = rememberVicoZoomState(initialZoom = Zoom.max(Zoom.Content, Zoom.static(1f))),
                    modifier = Modifier.fillMaxWidth().height(250.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) { Box(modifier = Modifier.size(12.dp).background(colors[0])); Spacer(modifier = Modifier.width(4.dp)); Text(stringResource(R.string.report_benchmark_total), style = MaterialTheme.typography.labelSmall) }
                    Row(verticalAlignment = Alignment.CenterVertically) { Box(modifier = Modifier.size(12.dp).background(colors[1])); Spacer(modifier = Modifier.width(4.dp)); Text(stringResource(R.string.report_benchmark_avg_interval), style = MaterialTheme.typography.labelSmall) }
                }
            }
        }
    }
}

@Composable
fun FilterManagementRow(savedFilters: List<ReportFilter>, activeFilterName: String?, isDirty: Boolean, onSaveNew: (String) -> Unit, onOverwrite: () -> Unit, onApply: (ReportFilter) -> Unit, onDelete: (Int) -> Unit) {
    var showSaveDialog by rememberSaveable { mutableStateOf(false) } ; var filterName by rememberSaveable { mutableStateOf("") } ; var showLoadMenu by rememberSaveable { mutableStateOf(false) }
    if (showSaveDialog) { AlertDialog(onDismissRequest = { showSaveDialog = false }, title = { Text(stringResource(R.string.save_filter)) }, text = { OutlinedTextField(value = filterName, onValueChange = { filterName = it }, label = { Text(stringResource(R.string.filter_name)) }, modifier = Modifier.fillMaxWidth(), singleLine = true) }, confirmButton = { TextButton(onClick = { if (filterName.isNotBlank()) { onSaveNew(filterName); filterName = ""; showSaveDialog = false } }) { Text(stringResource(R.string.button_add)) } }, dismissButton = { TextButton(onClick = { showSaveDialog = false }) { Text(stringResource(R.string.button_cancel)) } }) }
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = Icons.Default.FilterAlt, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = activeFilterName ?: stringResource(R.string.custom_filter), style = MaterialTheme.typography.labelSmall, color = if (isDirty) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.primary, fontStyle = if (isDirty) FontStyle.Italic else FontStyle.Normal, fontWeight = if (activeFilterName != null) FontWeight.Bold else FontWeight.Normal, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        Box {
            IconButton(onClick = { showLoadMenu = true }, enabled = savedFilters.isNotEmpty()) { Icon(imageVector = Icons.Default.FolderOpen, contentDescription = stringResource(R.string.load_filter), tint = if (savedFilters.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)) }
            DropdownMenu(expanded = showLoadMenu, onDismissRequest = { showLoadMenu = false }) { savedFilters.forEach { filter -> DropdownMenuItem(text = { Text(filter.name ?: "", style = MaterialTheme.typography.bodyMedium) }, onClick = { onApply(filter); showLoadMenu = false }, trailingIcon = { IconButton(onClick = { onDelete(filter.id) }, modifier = Modifier.size(24.dp)) { Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error) } }) } }
        }
        if (activeFilterName != null && isDirty) { IconButton(onClick = onOverwrite) { Icon(imageVector = Icons.Default.Save, contentDescription = stringResource(R.string.overwrite_filter), tint = MaterialTheme.colorScheme.secondary) } }
        IconButton(onClick = { showSaveDialog = true }) { Icon(imageVector = Icons.Default.PostAdd, contentDescription = stringResource(R.string.save_new_filter), tint = MaterialTheme.colorScheme.primary) }
    }
}

@Composable
fun PieChartCard(title: String, distribution: List<PieChartPoint>, unit: String? = null) {
    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 16.dp))
            if (distribution.isEmpty()) NoDataPlaceholder() else {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    PieChart(modifier = Modifier.size(140.dp), points = distribution)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) { 
                        distribution.take(5).forEach { point -> 
                            Row(verticalAlignment = Alignment.Top) { 
                                val color = point.color?.let { Color(it.toColorInt()) } ?: Color.Gray 
                                Box(modifier = Modifier.padding(top = 4.dp).size(12.dp).clip(CircleShape).background(color)) 
                                Spacer(modifier = Modifier.width(8.dp))
                                val labelText = if (unit != null) {
                                    val formattedValue = if (unit == "€") {
                                        String.format(Locale.getDefault(), "€ %.2f", point.value)
                                    } else {
                                        "${point.value} $unit"
                                    }
                                    stringResource(R.string.value_format, point.label, formattedValue)
                                } else {
                                    stringResource(R.string.occurrences_format, point.label, point.value.toInt())
                                }
                                Text(text = labelText, style = MaterialTheme.typography.labelSmall) 
                            } 
                        } 
                        if (distribution.size > 5) Text(text = "...", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(start = 20.dp)) 
                    }
                }
            }
        }
    }
}

@Composable
fun PieChart(modifier: Modifier = Modifier, points: List<PieChartPoint>) {
    val total = points.sumOf { it.value.toDouble() }.toFloat()
    Canvas(modifier = modifier) {
        var startAngle = -90f
        points.forEach { point -> 
            val sweepAngle = (point.value / total) * 360f
            val color = point.color?.let { Color(it.toColorInt()) } ?: Color.Gray
            drawArc(color = color, startAngle = startAngle, sweepAngle = sweepAngle, useCenter = true, size = Size(size.minDimension, size.minDimension), topLeft = Offset((size.width - size.minDimension) / 2, (size.height - size.minDimension) / 2))
            drawArc(color = Color.White.copy(alpha = 0.3f), startAngle = startAngle, sweepAngle = sweepAngle, useCenter = true, style = Stroke(width = 1.dp.toPx()), size = Size(size.minDimension, size.minDimension), topLeft = Offset((size.width - size.minDimension) / 2, (size.height - size.minDimension) / 2))
            startAngle += sweepAngle 
        }
    }
}

@Composable
fun NoDataPlaceholder() { Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) { Text(text = stringResource(R.string.report_no_data), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) } }

@Composable
fun MultiLineChart(chartDataMap: Map<Int, List<ChartPoint>>, decimalPlaces: Int, requestedGranularity: TimeGranularity?, effectiveGranularity: TimeGranularity?, finalColors: List<Color>, allStableIds: List<Int>) {
    val modelProducer = remember { CartesianChartModelProducer() } ; val dataWithPoints = remember(chartDataMap) { chartDataMap.filter { it.value.isNotEmpty() } }
    val lineStyles = remember(dataWithPoints, allStableIds, finalColors) { 
        dataWithPoints.keys.map { id -> 
            val colorIndex = allStableIds.indexOf(id) ; 
            val color = finalColors[if (finalColors.isNotEmpty()) colorIndex % finalColors.size else 0]
            LineCartesianLayer.Line(
                fill = LineCartesianLayer.LineFill.single(fill = Fill(color.toArgb())),
                pointConnector = LineCartesianLayer.PointConnector.cubic(curvature = 0.4f),
                pointProvider = LineCartesianLayer.PointProvider.single(
                    LineCartesianLayer.Point(
                        ShapeComponent(
                            shape = CorneredShape.Pill,
                            color = color.toArgb(),
                        ),
                        sizeDp = 4f
                    )
                )
            )
        } 
    }
    val dateFormat = remember(effectiveGranularity) { 
        when (effectiveGranularity) { 
            TimeGranularity.MINUTES_5, TimeGranularity.MINUTES_15, TimeGranularity.HOURS -> SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
            TimeGranularity.DAYS, TimeGranularity.WEEKS -> SimpleDateFormat("dd/MM", Locale.getDefault())
            TimeGranularity.MONTHS -> SimpleDateFormat("MMM yy", Locale.getDefault())
            TimeGranularity.YEARS -> SimpleDateFormat("yyyy", Locale.getDefault())
            null -> SimpleDateFormat("dd/MM/yy HH:mm", Locale.getDefault())
        }.apply { timeZone = TimeZone.getTimeZone("UTC") }
    }
    val minDate = remember(dataWithPoints) { dataWithPoints.values.flatten().minOfOrNull { it.date } ?: 0L }
    val stepMs = remember(effectiveGranularity) {
        when (effectiveGranularity) {
            TimeGranularity.MINUTES_5 -> 5 * 60 * 1000.0
            TimeGranularity.MINUTES_15 -> 15 * 60 * 1000.0
            TimeGranularity.HOURS -> 60 * 60 * 1000.0
            TimeGranularity.DAYS -> 24 * 60 * 60 * 1000.0
            TimeGranularity.WEEKS -> 7 * 24 * 60 * 60 * 1000.0
            TimeGranularity.MONTHS -> 30 * 24 * 60 * 60 * 1000.0
            TimeGranularity.YEARS -> 365 * 24 * 60 * 60 * 1000.0
            else -> 1.0
        }
    }
    LaunchedEffect(dataWithPoints, effectiveGranularity, minDate, stepMs) { 
        if (dataWithPoints.isNotEmpty()) { 
            modelProducer.runTransaction { 
                lineSeries { 
                    dataWithPoints.values.forEach { points -> 
                        series(
                            points.map { 
                                val x = when (effectiveGranularity) {
                                    TimeGranularity.MONTHS -> {
                                        val calMin = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = minDate }
                                        val calCurr = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = it.date }
                                        (calCurr.get(Calendar.YEAR) - calMin.get(Calendar.YEAR)) * 12.0 + (calCurr.get(Calendar.MONTH) - calMin.get(Calendar.MONTH))
                                    }
                                    TimeGranularity.YEARS -> {
                                        val calMin = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = minDate }
                                        val calCurr = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = it.date }
                                        (calCurr.get(Calendar.YEAR) - calMin.get(Calendar.YEAR)).toDouble()
                                    }
                                    else -> (it.date - minDate) / stepMs
                                }
                                val roundedX = Math.round(x * 10000.0) / 10000.0
                                roundedX
                            }, 
                            points.map { it.value }
                        ) 
                    } 
                } 
            } 
        } 
    }
    if (dataWithPoints.isNotEmpty()) { key(requestedGranularity, effectiveGranularity, dataWithPoints.keys, finalColors) { 
        CartesianChartHost(
            chart = rememberCartesianChart(
                rememberLineCartesianLayer(lineProvider = LineCartesianLayer.LineProvider.series(lineStyles)), 
                startAxis = VerticalAxis.rememberStart(
                    valueFormatter = CartesianValueFormatter { _, value, _ -> String.format(Locale.US, "%.${decimalPlaces}f", value) }
                ),
                bottomAxis = HorizontalAxis.rememberBottom(
                    itemPlacer = remember(effectiveGranularity) {
                        HorizontalAxis.ItemPlacer.aligned()
                    },
                    valueFormatter = CartesianValueFormatter { _, value, _ ->
                        val date = when (effectiveGranularity) {
                            TimeGranularity.MONTHS -> {
                                val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = minDate }
                                cal.add(Calendar.MONTH, value.toInt())
                                cal.time
                            }
                            TimeGranularity.YEARS -> {
                                val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = minDate }
                                cal.add(Calendar.YEAR, value.toInt())
                                cal.time
                            }
                            else -> Date(minDate + (value * stepMs).toLong())
                        }
                        if (effectiveGranularity == TimeGranularity.MONTHS || effectiveGranularity == TimeGranularity.YEARS) {
                            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = date.time }
                            if (effectiveGranularity == TimeGranularity.MONTHS && cal.get(Calendar.DAY_OF_MONTH) != 1) return@CartesianValueFormatter "\u200B"
                            if (effectiveGranularity == TimeGranularity.YEARS && cal.get(Calendar.DAY_OF_YEAR) != 1) return@CartesianValueFormatter "\u200B"
                        }
                        dateFormat.format(date)
                    },
                    label = rememberAxisLabelComponent(color = if (requestedGranularity != null && requestedGranularity != effectiveGranularity) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface),
                    guideline = rememberAxisGuidelineComponent(),
                    tick = rememberAxisTickComponent(),
                ),
            ), 
            modelProducer = modelProducer, 
            zoomState = rememberVicoZoomState(initialZoom = Zoom.max(Zoom.Content, Zoom.x(12.0))),
            modifier = Modifier.fillMaxWidth().height(250.dp)
        ) 
    } } else NoDataPlaceholder()
}

@Composable
fun ChartLegend(items: List<Pair<Int, String>>, colors: List<Color>, allStableIds: List<Int>) { 
    FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start), verticalArrangement = Arrangement.spacedBy(8.dp)) { 
        items.forEach { pair -> 
            val colorIndex = allStableIds.indexOf(pair.first)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) { 
                val boxColor = if (colors.isNotEmpty()) colors[colorIndex % colors.size] else Color.Gray
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(boxColor)) ;
                Spacer(modifier = Modifier.width(6.dp)); 
                Text(text = pair.second, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 10.sp) 
            } 
        } 
    } 
}

@Composable
fun CostsTrendReportScreen(uiState: ReportsUiState, viewModel: ReportsViewModel, onBack: () -> Unit) {
    val categoryColor = MaterialTheme.colorScheme.primary
    val chartColors = rememberChartColors(uiState.colorMode, uiState.customColors)
    val equipIds = remember(uiState.equipments) { uiState.equipments.map { it.id } }
    val opIds = remember(uiState.operationTypes) { uiState.operationTypes.map { it.id } }
    val selectedEquipIds = remember(uiState.equipments, uiState.selectedEquipmentIds) { uiState.equipments.map { it.id }.filter { it in uiState.selectedEquipmentIds } }
    val selectedOpIds = remember(uiState.operationTypes, uiState.selectedOperationTypeIds) { uiState.operationTypes.map { it.id }.filter { it in uiState.selectedOperationTypeIds } }

    ReportBaseScreen(
        title = stringResource(R.string.report_costs_trend_title),
        onBack = onBack,
        uiState = uiState,
        viewModel = viewModel,
        showVisibilityToggle = false,
        selector = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        GenericMultiSelector(items = uiState.equipments, selectedIds = uiState.selectedEquipmentIds, onToggleSelection = { viewModel.toggleEquipmentSelection(it); viewModel.refresh() }, categoryColor = categoryColor, chartColors = chartColors, label = stringResource(R.string.navigation_equipment), placeholder = stringResource(R.string.select_equipment), category = Category.EQUIPMENT, getId = { it.id }, getDescription = { it.description }, getIconIdentifier = { it.iconIdentifier }, getPhotoUri = { it.photoUri })
                    }
                    VisibilityToggleIconButton(uiState.showDismissed) { viewModel.toggleShowDismissed(); viewModel.refresh() }
                    IconButton(onClick = { viewModel.selectAllEquipment(); viewModel.refresh() }) {
                        Icon(Icons.Default.SelectAll, contentDescription = stringResource(R.string.selection_all), tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { viewModel.invertEquipmentSelection(); viewModel.refresh() }) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = stringResource(R.string.selection_invert), tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { viewModel.clearEquipmentSelection(); viewModel.refresh() }) {
                        Icon(Icons.Default.FilterAltOff, contentDescription = stringResource(R.string.selection_clear), tint = MaterialTheme.colorScheme.primary)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        GenericMultiSelector(items = uiState.operationTypes, selectedIds = uiState.selectedOperationTypeIds, onToggleSelection = { viewModel.toggleOperationTypeSelection(it); viewModel.refresh() }, categoryColor = categoryColor, chartColors = chartColors, label = stringResource(R.string.navigation_operations), placeholder = stringResource(R.string.select_operation_type), category = Category.OPERATION, getId = { it.id }, getDescription = { it.description }, getIconIdentifier = { it.iconIdentifier }, getPhotoUri = { it.photoUri })
                    }
                    VisibilityToggleIconButton(uiState.showDismissed) { viewModel.toggleShowDismissed(); viewModel.refresh() }
                    IconButton(onClick = { viewModel.selectAllOperationTypes(); viewModel.refresh() }) {
                        Icon(Icons.Default.SelectAll, contentDescription = stringResource(R.string.selection_all), tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { viewModel.invertOperationTypeSelection(); viewModel.refresh() }) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = stringResource(R.string.selection_invert), tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { viewModel.clearOperationTypeSelection(); viewModel.refresh() }) {
                        Icon(Icons.Default.FilterAltOff, contentDescription = stringResource(R.string.selection_clear), tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.report_total_cost_label), style = MaterialTheme.typography.labelMedium)
                        Text(String.format(Locale.getDefault(), "€ %.2f", uiState.totalCost), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.report_avg_cost_log_label), style = MaterialTheme.typography.labelMedium)
                        Text(String.format(Locale.getDefault(), "€ %.2f", uiState.averageCostPerLog), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item {
            EquipmentChartCard(
                title = "${stringResource(R.string.report_cost_evolution)} (${stringResource(R.string.report_section_equipment)})",
                chartData = uiState.equipmentCostData,
                unitLabel = "€",
                hasMixedUnits = false,
                decimalPlaces = 2,
                requestedGranularity = uiState.timeGranularity,
                effectiveGranularity = uiState.effectiveGranularity,
                colors = chartColors,
                allStableIds = equipIds,
                selectedIds = selectedEquipIds,
                equipments = uiState.equipments
            )
        }
        item {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "€ ${stringResource(R.string.report_cost_evolution)} (${stringResource(R.string.report_section_operations)})", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    MultiLineChart(chartDataMap = uiState.operationCostData, decimalPlaces = 2, requestedGranularity = uiState.timeGranularity, effectiveGranularity = uiState.effectiveGranularity, finalColors = chartColors, allStableIds = opIds)
                    if (uiState.operationCostData.any { it.value.isNotEmpty() }) {
                        Spacer(modifier = Modifier.height(16.dp))
                        ChartLegend(items = selectedOpIds.mapNotNull { id -> uiState.operationTypes.find { it.id == id }?.description?.let { id to it } }, colors = chartColors, allStableIds = opIds)
                    }
                }
            }
        }
    }
}

@Composable
fun CostsDistReportScreen(uiState: ReportsUiState, viewModel: ReportsViewModel, onBack: () -> Unit) {
    val categoryColor = MaterialTheme.colorScheme.primary
    val chartColors = rememberChartColors(uiState.colorMode, uiState.customColors)
    ReportBaseScreen(
        title = stringResource(R.string.report_costs_dist_title),
        onBack = onBack,
        uiState = uiState,
        viewModel = viewModel,
        showVisibilityToggle = false,
        selector = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        GenericMultiSelector(items = uiState.equipments, selectedIds = uiState.selectedEquipmentIds, onToggleSelection = { viewModel.toggleEquipmentSelection(it); viewModel.refresh() }, categoryColor = categoryColor, chartColors = chartColors, label = stringResource(R.string.navigation_equipment), placeholder = stringResource(R.string.select_equipment), category = Category.EQUIPMENT, getId = { it.id }, getDescription = { it.description }, getIconIdentifier = { it.iconIdentifier }, getPhotoUri = { it.photoUri })
                    }
                    VisibilityToggleIconButton(uiState.showDismissed) { viewModel.toggleShowDismissed(); viewModel.refresh() }
                    IconButton(onClick = { viewModel.selectAllEquipment(); viewModel.refresh() }) {
                        Icon(Icons.Default.SelectAll, contentDescription = stringResource(R.string.selection_all), tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { viewModel.invertEquipmentSelection(); viewModel.refresh() }) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = stringResource(R.string.selection_invert), tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { viewModel.clearEquipmentSelection(); viewModel.refresh() }) {
                        Icon(Icons.Default.FilterAltOff, contentDescription = stringResource(R.string.selection_clear), tint = MaterialTheme.colorScheme.primary)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        GenericMultiSelector(items = uiState.operationTypes, selectedIds = uiState.selectedOperationTypeIds, onToggleSelection = { viewModel.toggleOperationTypeSelection(it); viewModel.refresh() }, categoryColor = categoryColor, chartColors = chartColors, label = stringResource(R.string.navigation_operations), placeholder = stringResource(R.string.select_operation_type), category = Category.OPERATION, getId = { it.id }, getDescription = { it.description }, getIconIdentifier = { it.iconIdentifier }, getPhotoUri = { it.photoUri })
                    }
                    VisibilityToggleIconButton(uiState.showDismissed) { viewModel.toggleShowDismissed(); viewModel.refresh() }
                    IconButton(onClick = { viewModel.selectAllOperationTypes(); viewModel.refresh() }) {
                        Icon(Icons.Default.SelectAll, contentDescription = stringResource(R.string.selection_all), tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { viewModel.invertOperationTypeSelection(); viewModel.refresh() }) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = stringResource(R.string.selection_invert), tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { viewModel.clearOperationTypeSelection(); viewModel.refresh() }) {
                        Icon(Icons.Default.FilterAltOff, contentDescription = stringResource(R.string.selection_clear), tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    ) {
        item { 
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                PieChartCard(title = "${stringResource(R.string.report_costs_dist_title)} - ${stringResource(R.string.report_section_equipment)}", distribution = uiState.costDistributionByEquipment, unit = "€") 
            }
        }
        item { 
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                PieChartCard(title = "${stringResource(R.string.report_costs_dist_title)} - ${stringResource(R.string.report_section_operations)}", distribution = uiState.costDistributionByOperation, unit = "€") 
            }
        }
    }
}

@Composable
fun CostsAnalysisReportScreen(uiState: ReportsUiState, viewModel: ReportsViewModel, onBack: () -> Unit) {
    val categoryColor = MaterialTheme.colorScheme.primary
    val chartColors = rememberChartColors(uiState.colorMode, uiState.customColors)
    val equipIds = remember(uiState.equipments) { uiState.equipments.map { it.id } }
    val selectedEquipIds = remember(uiState.equipments, uiState.selectedEquipmentIds) { uiState.equipments.map { it.id }.filter { it in uiState.selectedEquipmentIds } }

    ReportBaseScreen(
        title = stringResource(R.string.report_costs_analysis_title),
        onBack = onBack,
        uiState = uiState,
        viewModel = viewModel,
        selector = {
            GenericMultiSelector(items = uiState.equipments, selectedIds = uiState.selectedEquipmentIds, onToggleSelection = { viewModel.toggleEquipmentSelection(it); viewModel.refresh() }, categoryColor = categoryColor, chartColors = chartColors, label = stringResource(R.string.navigation_equipment), placeholder = stringResource(R.string.select_equipment), category = Category.EQUIPMENT, getId = { it.id }, getDescription = { it.description }, getIconIdentifier = { it.iconIdentifier }, getPhotoUri = { it.photoUri })
        },
        onSelectAll = viewModel::selectAllEquipment,
        onInvertSelection = viewModel::invertEquipmentSelection,
        onClearSelection = viewModel::clearEquipmentSelection
    ) {
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                EquipmentChartCard(
                    title = stringResource(R.string.report_cost_per_usage_label),
                    chartData = uiState.costVsUsageData,
                    unitLabel = "€/unit",
                    hasMixedUnits = uiState.hasMixedUnits,
                    decimalPlaces = 3,
                    requestedGranularity = uiState.timeGranularity,
                    effectiveGranularity = uiState.effectiveGranularity,
                    colors = chartColors,
                    allStableIds = equipIds,
                    selectedIds = selectedEquipIds,
                    equipments = uiState.equipments
                )
            }
        }
    }
}

@Composable
fun JournalReportScreen(uiState: ReportsUiState, viewModel: ReportsViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSharingPdf by remember { mutableStateOf(false) }
    
    // Uniamo log e predizioni in un'unica lista cronologica
    val combinedItems = remember(uiState.journalLogs, uiState.predictions, uiState.startDate, uiState.endDate) {
        val logs = uiState.journalLogs.map { it to "LOG" }
        val preds = uiState.predictions
            .filter { p -> 
                (uiState.startDate == null || p.predictedDate >= uiState.startDate) && 
                (uiState.endDate == null || p.predictedDate <= uiState.endDate) 
            }
            .map { it to "PREDICTION" }
        (logs + preds).sortedBy { 
            when (val item = it.first) {
                is com.moxmose.moxequiplog.data.local.MaintenanceLogDetails -> item.log.date
                is com.moxmose.moxequiplog.data.local.PredictionDetails -> item.predictedDate
                else -> 0L
            }
        }
    }

    ReportBaseScreen(
        title = stringResource(R.string.report_journal_title),
        onBack = onBack,
        uiState = uiState,
        viewModel = viewModel,
        showVisibilityToggle = false,
        selector = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        GenericMultiSelector(items = uiState.equipments, selectedIds = uiState.selectedEquipmentIds, onToggleSelection = { viewModel.toggleEquipmentSelection(it); viewModel.refresh() }, categoryColor = MaterialTheme.colorScheme.primary, chartColors = emptyList(), label = stringResource(R.string.navigation_equipment), placeholder = stringResource(R.string.select_equipment), category = Category.EQUIPMENT, getId = { it.id }, getDescription = { it.description }, getIconIdentifier = { it.iconIdentifier }, getPhotoUri = { it.photoUri })
                    }
                    VisibilityToggleIconButton(uiState.showDismissed) { viewModel.toggleShowDismissed(); viewModel.refresh() }
                    IconButton(onClick = { viewModel.selectAllEquipment(); viewModel.refresh() }) { Icon(Icons.Default.SelectAll, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                    IconButton(onClick = { viewModel.invertEquipmentSelection(); viewModel.refresh() }) { Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                    IconButton(onClick = { viewModel.clearEquipmentSelection(); viewModel.refresh() }) { Icon(Icons.Default.FilterAltOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        GenericMultiSelector(items = uiState.operationTypes, selectedIds = uiState.selectedOperationTypeIds, onToggleSelection = { viewModel.toggleOperationTypeSelection(it); viewModel.refresh() }, categoryColor = MaterialTheme.colorScheme.secondary, chartColors = emptyList(), label = stringResource(R.string.navigation_operations), placeholder = stringResource(R.string.select_operation_type), category = Category.OPERATION, getId = { it.id }, getDescription = { it.description }, getIconIdentifier = { it.iconIdentifier }, getPhotoUri = { it.photoUri })
                    }
                    VisibilityToggleIconButton(uiState.showDismissed) { viewModel.toggleShowDismissed(); viewModel.refresh() }
                    IconButton(onClick = { viewModel.selectAllOperationTypes(); viewModel.refresh() }) { Icon(Icons.Default.SelectAll, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                    IconButton(onClick = { viewModel.invertOperationTypeSelection(); viewModel.refresh() }) { Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                    IconButton(onClick = { viewModel.clearOperationTypeSelection(); viewModel.refresh() }) { Icon(Icons.Default.FilterAltOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                }
            }
        },
        granularityEnabled = false
    ) {
        if (combinedItems.isEmpty()) {
            item { 
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    NoDataPlaceholder() 
                }
            }
        } else {
            items(combinedItems) { (item, type) ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    JournalEntryCard(item = item, type = type)
                }
            }
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Button(
                        onClick = {
                            scope.launch {
                                isSharingPdf = true
                                try {
                                    shareJournalPdf(context, uiState, combinedItems)
                                } finally {
                                    isSharingPdf = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.export_journal_pdf))
                    }
                }
            }
        }
    }
}

@Composable
fun JournalEntryCard(item: Any, type: String) {
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val isPrediction = type == "PREDICTION"
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isPrediction) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.2f) 
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        border = if (isPrediction) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)) else null
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = if (isPrediction) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = if (isPrediction) stringResource(R.string.report_prediction_label) else stringResource(R.string.report_log_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPrediction) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                val date = when (item) {
                    is com.moxmose.moxequiplog.data.local.MaintenanceLogDetails -> item.log.date
                    is com.moxmose.moxequiplog.data.local.PredictionDetails -> item.predictedDate
                    else -> 0L
                }
                Text(dateFormat.format(Date(date)), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            val equipDesc = when (item) {
                is com.moxmose.moxequiplog.data.local.MaintenanceLogDetails -> item.equipmentDescription
                is com.moxmose.moxequiplog.data.local.PredictionDetails -> item.equipmentDescription
                else -> ""
            }
            val opDesc = when (item) {
                is com.moxmose.moxequiplog.data.local.MaintenanceLogDetails -> item.operationTypeDescription
                is com.moxmose.moxequiplog.data.local.PredictionDetails -> item.operationTypeDescription
                else -> ""
            }
            
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ImageIcon(
                    iconIdentifier = if (item is com.moxmose.moxequiplog.data.local.MaintenanceLogDetails) item.equipmentIconIdentifier else (item as? com.moxmose.moxequiplog.data.local.PredictionDetails)?.equipmentIconIdentifier,
                    photoUri = if (item is com.moxmose.moxequiplog.data.local.MaintenanceLogDetails) item.equipmentPhotoUri else (item as? com.moxmose.moxequiplog.data.local.PredictionDetails)?.equipmentPhotoUri,
                    modifier = Modifier.size(24.dp),
                    category = Category.EQUIPMENT
                )
                Text(equipDesc, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            }
            
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                ImageIcon(
                    iconIdentifier = if (item is com.moxmose.moxequiplog.data.local.MaintenanceLogDetails) item.operationTypeIconIdentifier else (item as? com.moxmose.moxequiplog.data.local.PredictionDetails)?.operationTypeIconIdentifier,
                    photoUri = if (item is com.moxmose.moxequiplog.data.local.MaintenanceLogDetails) item.operationTypePhotoUri else (item as? com.moxmose.moxequiplog.data.local.PredictionDetails)?.operationTypePhotoUri,
                    modifier = Modifier.size(20.dp),
                    category = Category.OPERATION
                )
                Text(opDesc, style = MaterialTheme.typography.bodySmall)
            }
            
            if (item is com.moxmose.moxequiplog.data.local.MaintenanceLogDetails) {
                val valuePart = item.log.value?.let { " - $it" } ?: ""
                val costPart = item.log.cost?.let { " - € $it" } ?: ""
                if (valuePart.isNotBlank() || costPart.isNotBlank()) {
                    Text(text = "$valuePart$costPart", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (!item.log.notes.isNullOrBlank()) {
                    Text(text = item.log.notes!!, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}

fun shareJournalPdf(context: Context, uiState: ReportsUiState, items: List<Pair<Any, String>>) {
    try {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "Journal_$timestamp.pdf"
        val pdfFile = File(context.cacheDir, fileName)
        
        val document = PdfDocument()
        val paint = android.graphics.Paint()
        val titlePaint = android.graphics.Paint().apply { 
            textSize = 18f
            isFakeBoldText = true
        }
        val headerPaint = android.graphics.Paint().apply { 
            textSize = 14f
            isFakeBoldText = true
        }
        val textPaint = android.graphics.Paint().apply { 
            textSize = 12f
        }
        val smallPaint = android.graphics.Paint().apply { 
            textSize = 10f
            color = android.graphics.Color.GRAY
        }

        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val pageWidth = 595 // A4 width in points (approx)
        val pageHeight = 842 // A4 height in points
        
        var currentPage = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPage).create()
        var page = document.startPage(pageInfo)
        var canvas = page.canvas
        var y = 50f

        // Title
        canvas.drawText("Mox EquipLog - Libro Giornale", 50f, y, titlePaint)
        y += 30f
        canvas.drawText("Periodo: ${uiState.startDate?.let { dateFormat.format(Date(it)) } ?: "Inizio"} - ${uiState.endDate?.let { dateFormat.format(Date(it)) } ?: "Fine"}", 50f, y, textPaint)
        y += 40f

        // Summary Section
        canvas.drawText("Riepilogo Equipment Selezionati", 50f, y, headerPaint)
        y += 20f
        uiState.equipments.filter { it.id in uiState.selectedEquipmentIds }.forEach { equip ->
            if (y > pageHeight - 50) {
                document.finishPage(page)
                currentPage++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPage).create()
                page = document.startPage(pageInfo)
                canvas = page.canvas
                y = 50f
            }
            canvas.drawText("- ${equip.description}", 70f, y, textPaint)
            y += 15f
        }
        y += 10f

        canvas.drawText("Riepilogo Attività Selezionate", 50f, y, headerPaint)
        y += 20f
        uiState.operationTypes.filter { it.id in uiState.selectedOperationTypeIds }.forEach { op ->
            if (y > pageHeight - 50) {
                document.finishPage(page)
                currentPage++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPage).create()
                page = document.startPage(pageInfo)
                canvas = page.canvas
                y = 50f
            }
            canvas.drawText("- ${op.description}", 70f, y, textPaint)
            y += 15f
        }
        y += 30f

        canvas.drawText("Cronologia Log e Predizioni", 50f, y, headerPaint)
        y += 25f

        items.forEach { (item, type) ->
            if (y > pageHeight - 120) {
                document.finishPage(page)
                currentPage++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPage).create()
                page = document.startPage(pageInfo)
                canvas = page.canvas
                y = 50f
            }

            val date = when (item) {
                is com.moxmose.moxequiplog.data.local.MaintenanceLogDetails -> item.log.date
                is com.moxmose.moxequiplog.data.local.PredictionDetails -> item.predictedDate
                else -> 0L
            }
            val equipDesc = when (item) {
                is com.moxmose.moxequiplog.data.local.MaintenanceLogDetails -> item.equipmentDescription
                is com.moxmose.moxequiplog.data.local.PredictionDetails -> item.equipmentDescription
                else -> ""
            }
            val opDesc = when (item) {
                is com.moxmose.moxequiplog.data.local.MaintenanceLogDetails -> item.operationTypeDescription
                is com.moxmose.moxequiplog.data.local.PredictionDetails -> item.operationTypeDescription
                else -> ""
            }

            canvas.drawText("[$type] ${dateFormat.format(Date(date))}", 50f, y, headerPaint)
            y += 20f
            canvas.drawText("Equipment: $equipDesc", 70f, y, textPaint)
            y += 15f
            canvas.drawText("Attività: $opDesc", 70f, y, textPaint)
            y += 15f
            
            if (item is com.moxmose.moxequiplog.data.local.MaintenanceLogDetails) {
                val valStr = item.log.value?.let { "Valore: $it" } ?: ""
                val costStr = item.log.cost?.let { "Costo: € $it" } ?: ""
                if (valStr.isNotBlank() || costStr.isNotBlank()) {
                    canvas.drawText("$valStr $costStr", 70f, y, smallPaint)
                    y += 15f
                }
                if (!item.log.notes.isNullOrBlank()) {
                    canvas.drawText("Note: ${item.log.notes}", 70f, y, smallPaint)
                    y += 15f
                }
            }
            
            y += 15f // Space between items
            canvas.drawLine(50f, y - 10f, (pageWidth - 50).toFloat(), y - 10f, paint.apply { color = android.graphics.Color.LTGRAY })
            y += 10f
        }

        document.finishPage(page)
        pdfFile.outputStream().use { document.writeTo(it) }
        document.close()
        
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", pdfFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Condividi Libro Giornale PDF"))
    } catch (e: Exception) {
        Log.e("ReportsScreen", "Error exporting CSV report", e)
    }
}

@Composable
fun rememberChartColors(colorMode: String, customColors: List<String>): List<Color> {
    return remember(colorMode, customColors) {
        if (customColors.isNotEmpty()) {
            customColors.map { Color(it.toColorInt()) }
        } else {
            // Fallback minimo di sicurezza se la lista fosse vuota
            listOf(Color(0xFF4285F4), Color(0xFF34A853), Color(0xFFFBBC05), Color(0xFFEA4335), Color(0xFF9C27B0), Color(0xFF00BCD4))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StandardFilterSection(startDate: Long?, endDate: Long?, granularity: TimeGranularity?, onDateRangeSelected: (Long?, Long?) -> Unit, onGranularitySelected: (TimeGranularity?) -> Unit, onReset: () -> Unit, onRefresh: () -> Unit, enabledGranularity: Boolean = true) {
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) } ; var showDatePickerRange by rememberSaveable { mutableStateOf(false) }
    if (showDatePickerRange) { val dateRangePickerState = rememberDateRangePickerState(initialSelectedStartDateMillis = startDate, initialSelectedEndDateMillis = endDate) ; DatePickerDialog(onDismissRequest = { showDatePickerRange = false }, confirmButton = { TextButton(onClick = { onDateRangeSelected(dateRangePickerState.selectedStartDateMillis, dateRangePickerState.selectedEndDateMillis) ; showDatePickerRange = false ; onRefresh() }) { Text(stringResource(R.string.button_ok)) } }, dismissButton = { TextButton(onClick = { showDatePickerRange = false }) { Text(stringResource(R.string.button_cancel)) } }) { DateRangePicker(state = dateRangePickerState, title = { Text(stringResource(R.string.date), modifier = Modifier.padding(16.dp)) }, showModeToggle = false, modifier = Modifier.fillMaxWidth().height(400.dp) ) } }
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) { 
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { 
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) { 
                OutlinedButton(onClick = { showDatePickerRange = true }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 8.dp)) { 
                    Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(18.dp)); 
                    Spacer(modifier = Modifier.width(4.dp)); 
                    Text(text = if (startDate != null && endDate != null) { "${dateFormat.format(Date(startDate))} - ${dateFormat.format(Date(endDate))}" } else { stringResource(R.string.date) }, style = MaterialTheme.typography.labelMedium) 
                } ; 
                IconButton(onClick = { onReset(); onRefresh() }, modifier = Modifier.size(40.dp)) { 
                    Icon(imageVector = Icons.Default.FilterAltOff, contentDescription = stringResource(R.string.filter_reset), tint = MaterialTheme.colorScheme.primary) 
                } 
            } ; 
            if (enabledGranularity) { 
                FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) { 
                    TimeGranularity.entries.forEach { entry -> 
                        val isSelected = entry == granularity ; 
                        FilterChip(
                            selected = isSelected, 
                            onClick = { onGranularitySelected(entry); onRefresh() }, 
                            label = { Text(text = when (entry) { 
                                TimeGranularity.MINUTES_5 -> stringResource(R.string.granularity_5min)
                                TimeGranularity.MINUTES_15 -> stringResource(R.string.granularity_15min)
                                TimeGranularity.HOURS -> stringResource(R.string.granularity_hours) 
                                TimeGranularity.DAYS -> stringResource(R.string.granularity_days) 
                                TimeGranularity.WEEKS -> stringResource(R.string.granularity_weeks) 
                                TimeGranularity.MONTHS -> stringResource(R.string.granularity_months) 
                                TimeGranularity.YEARS -> stringResource(R.string.granularity_years) 
                            }, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.weight(1f, fill = false)
                        ) 
                    } 
                } 
            } 
        } 
    }
}
