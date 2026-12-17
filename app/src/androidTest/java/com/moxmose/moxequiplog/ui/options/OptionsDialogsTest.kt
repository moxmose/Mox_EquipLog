package com.moxmose.moxequiplog.ui.options

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.moxmose.moxequiplog.data.local.AppColor
import com.moxmose.moxequiplog.data.local.MeasurementUnit
import com.moxmose.moxequiplog.data.local.Section
import com.moxmose.moxequiplog.ui.options.components.ColorLibraryManagerDialog
import com.moxmose.moxequiplog.ui.options.components.SectionManagementDialog
import com.moxmose.moxequiplog.ui.options.components.UnitManagementDialog
import org.junit.Rule
import org.junit.Test

class OptionsDialogsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun colorLibraryManagerDialog_displaysTitleAndColors() {
        val colors = listOf(
            AppColor(1L, "#FF0000", "Red", false, 0, false),
            AppColor(2L, "#00FF00", "Green", false, 1, false)
        )

        composeTestRule.setContent {
            ColorLibraryManagerDialog(
                mode = ColorManagerMode.CATEGORY_PICKER,
                title = "Color Library",
                allColors = colors,
                selectedHex = "#FF0000",
                onDismiss = {},
                onColorSelected = {},
                onAddColor = { _, _ -> },
                onUpdateColor = {},
                onDeleteColor = {},
                onUpdateOrder = {},
                onToggleVisibility = {}
            )
        }

        composeTestRule.onNodeWithText("Color Library").assertIsDisplayed()
        composeTestRule.onNodeWithText("Red").assertIsDisplayed()
        composeTestRule.onNodeWithText("Green").assertIsDisplayed()
    }

    @Test
    fun unitManagementDialog_displaysTitleAndUnits() {
        val units = listOf(
            MeasurementUnit(1, "kg", "Kilogram", false, false, 0, 0),
            MeasurementUnit(2, "h", "Hours", false, false, 1, 0)
        )

        composeTestRule.setContent {
            UnitManagementDialog(
                allUnits = units,
                defaultUnitId = 1,
                onDismiss = {},
                onAddUnit = { _, _, _ -> },
                onUpdateUnit = {},
                onCloneUnit = {},
                onUpdateUnitsOrder = {},
                onToggleUnitVisibility = {},
                onDeleteUnit = {},
                onToggleDefaultUnit = {},
                unitUsageCounts = emptyMap()
            )
        }

        composeTestRule.onNodeWithText("kg").assertIsDisplayed()
        composeTestRule.onNodeWithText("h").assertIsDisplayed()
    }

    @Test
    fun sectionManagementDialog_displaysTitleAndSections() {
        val sections = listOf(
            Section(1, "Section A", "build", null, "#FF0000", 0, false),
            Section(2, "Section B", "settings", null, "#00FF00", 1, false)
        )

        composeTestRule.setContent {
            SectionManagementDialog(
                allSections = sections,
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
                sectionUsageCounts = emptyMap()
            )
        }

        composeTestRule.onNodeWithText("Section A").assertIsDisplayed()
        composeTestRule.onNodeWithText("Section B").assertIsDisplayed()
    }
}
