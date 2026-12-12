@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package ma7moud3ly.fast.compose.bindings.material3

import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.BadgeDefaults
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SnackbarDefaults
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import ma7moud3ly.fast.compose.interpreter.Registry

/**
 * Members of Material 3 `*Defaults` objects that previews use most: the color functions of buttons, icon buttons,
 * navigation items, list items, chips, menus, segmented buttons, date pickers and search bars; elevation and border
 * functions; and their sizes, paddings, shapes and colors.
 *
 * A color function starts from the default colors and replaces the colors that were passed: `copy` keeps a color given
 * as `Color.Unspecified`. Elevation and border functions take the same defaults as Material 3.
 */
internal fun Registry.commonDefaults() {
    value("NavigationBarItemDefaults", NavigationBarItemDefaults)
    value("NavigationRailItemDefaults", NavigationRailItemDefaults)
    value("NavigationDrawerItemDefaults", NavigationDrawerItemDefaults)
    value("FilterChipDefaults", FilterChipDefaults)
    value("AssistChipDefaults", AssistChipDefaults)
    value("SuggestionChipDefaults", SuggestionChipDefaults)
    value("InputChipDefaults", InputChipDefaults)
    value("FloatingActionButtonDefaults", FloatingActionButtonDefaults)
    value("DividerDefaults", DividerDefaults)
    value("ProgressIndicatorDefaults", ProgressIndicatorDefaults)
    value("SnackbarDefaults", SnackbarDefaults)
    value("DrawerDefaults", DrawerDefaults)
    value("NavigationBarDefaults", NavigationBarDefaults)
    value("AlertDialogDefaults", AlertDialogDefaults)
    value("BadgeDefaults", BadgeDefaults)
    colorFunctions()
    defaultValues()
    elevations()
    bordersAndShapes()
}

private fun Registry.colorFunctions() {
    composableMember<IconButtonDefaults>("iconButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor)") { defaults, a ->
        defaults.iconButtonColors().copy(
            containerColor = a.color("containerColor"),
            contentColor = a.color("contentColor"),
            disabledContainerColor = a.color("disabledContainerColor"),
            disabledContentColor = a.color("disabledContentColor"),
        )
    }
    composableMember<IconButtonDefaults>("filledIconButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor)") { defaults, a ->
        defaults.filledIconButtonColors().copy(
            containerColor = a.color("containerColor"),
            contentColor = a.color("contentColor"),
            disabledContainerColor = a.color("disabledContainerColor"),
            disabledContentColor = a.color("disabledContentColor"),
        )
    }
    composableMember<IconButtonDefaults>("filledTonalIconButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor)") { defaults, a ->
        defaults.filledTonalIconButtonColors().copy(
            containerColor = a.color("containerColor"),
            contentColor = a.color("contentColor"),
            disabledContainerColor = a.color("disabledContainerColor"),
            disabledContentColor = a.color("disabledContentColor"),
        )
    }
    composableMember<IconButtonDefaults>("outlinedIconButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor)") { defaults, a ->
        defaults.outlinedIconButtonColors().copy(
            containerColor = a.color("containerColor"),
            contentColor = a.color("contentColor"),
            disabledContainerColor = a.color("disabledContainerColor"),
            disabledContentColor = a.color("disabledContentColor"),
        )
    }
    composableMember<IconButtonDefaults>("iconToggleButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor, checkedContainerColor, checkedContentColor)") { defaults, a ->
        defaults.iconToggleButtonColors().copy(
            containerColor = a.color("containerColor"),
            contentColor = a.color("contentColor"),
            disabledContainerColor = a.color("disabledContainerColor"),
            disabledContentColor = a.color("disabledContentColor"),
            checkedContainerColor = a.color("checkedContainerColor"),
            checkedContentColor = a.color("checkedContentColor"),
        )
    }
    composableMember<IconButtonDefaults>("filledIconToggleButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor, checkedContainerColor, checkedContentColor)") { defaults, a ->
        defaults.filledIconToggleButtonColors().copy(
            containerColor = a.color("containerColor"),
            contentColor = a.color("contentColor"),
            disabledContainerColor = a.color("disabledContainerColor"),
            disabledContentColor = a.color("disabledContentColor"),
            checkedContainerColor = a.color("checkedContainerColor"),
            checkedContentColor = a.color("checkedContentColor"),
        )
    }
    composableMember<IconButtonDefaults>("filledTonalIconToggleButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor, checkedContainerColor, checkedContentColor)") { defaults, a ->
        defaults.filledTonalIconToggleButtonColors().copy(
            containerColor = a.color("containerColor"),
            contentColor = a.color("contentColor"),
            disabledContainerColor = a.color("disabledContainerColor"),
            disabledContentColor = a.color("disabledContentColor"),
            checkedContainerColor = a.color("checkedContainerColor"),
            checkedContentColor = a.color("checkedContentColor"),
        )
    }
    composableMember<IconButtonDefaults>("outlinedIconToggleButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor, checkedContainerColor, checkedContentColor)") { defaults, a ->
        defaults.outlinedIconToggleButtonColors().copy(
            containerColor = a.color("containerColor"),
            contentColor = a.color("contentColor"),
            disabledContainerColor = a.color("disabledContainerColor"),
            disabledContentColor = a.color("disabledContentColor"),
            checkedContainerColor = a.color("checkedContainerColor"),
            checkedContentColor = a.color("checkedContentColor"),
        )
    }
    composableMember<ButtonDefaults>("filledTonalButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor)") { defaults, a ->
        defaults.filledTonalButtonColors().copy(
            containerColor = a.color("containerColor"),
            contentColor = a.color("contentColor"),
            disabledContainerColor = a.color("disabledContainerColor"),
            disabledContentColor = a.color("disabledContentColor"),
        )
    }
    composableMember<ButtonDefaults>("elevatedButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor)") { defaults, a ->
        defaults.elevatedButtonColors().copy(
            containerColor = a.color("containerColor"),
            contentColor = a.color("contentColor"),
            disabledContainerColor = a.color("disabledContainerColor"),
            disabledContentColor = a.color("disabledContentColor"),
        )
    }
    composableMember<NavigationBarItemDefaults>("colors(selectedIconColor, selectedTextColor, indicatorColor, unselectedIconColor, unselectedTextColor, disabledIconColor, disabledTextColor)") { defaults, a ->
        defaults.colors().copy(
            selectedIconColor = a.color("selectedIconColor"),
            selectedTextColor = a.color("selectedTextColor"),
            selectedIndicatorColor = a.color("indicatorColor"),
            unselectedIconColor = a.color("unselectedIconColor"),
            unselectedTextColor = a.color("unselectedTextColor"),
            disabledIconColor = a.color("disabledIconColor"),
            disabledTextColor = a.color("disabledTextColor"),
        )
    }
    composableMember<NavigationRailItemDefaults>("colors(selectedIconColor, selectedTextColor, indicatorColor, unselectedIconColor, unselectedTextColor, disabledIconColor, disabledTextColor)") { defaults, a ->
        defaults.colors().copy(
            selectedIconColor = a.color("selectedIconColor"),
            selectedTextColor = a.color("selectedTextColor"),
            selectedIndicatorColor = a.color("indicatorColor"),
            unselectedIconColor = a.color("unselectedIconColor"),
            unselectedTextColor = a.color("unselectedTextColor"),
            disabledIconColor = a.color("disabledIconColor"),
            disabledTextColor = a.color("disabledTextColor"),
        )
    }
    // The older form names its colors `headlineColor`, `leadingIconColor`, …; they fill the colors of the newer form.
    composableMember<ListItemDefaults>(
        "colors(containerColor, contentColor, leadingContentColor, trailingContentColor, overlineContentColor, supportingContentColor, disabledContainerColor, disabledContentColor, disabledLeadingContentColor, disabledTrailingContentColor, disabledOverlineContentColor, disabledSupportingContentColor, selectedContainerColor, selectedContentColor, selectedLeadingContentColor, selectedTrailingContentColor, selectedOverlineContentColor, selectedSupportingContentColor, draggedContainerColor, draggedContentColor, draggedLeadingContentColor, draggedTrailingContentColor, draggedOverlineContentColor, draggedSupportingContentColor, *, headlineColor, leadingIconColor, overlineColor, supportingColor, trailingIconColor, disabledHeadlineColor, disabledLeadingIconColor, disabledTrailingIconColor)",
    ) { defaults, a ->
        defaults.colors().copy(
            containerColor = a.color("containerColor"),
            contentColor = a.color("contentColor", a.color("headlineColor")),
            leadingContentColor = a.color("leadingContentColor", a.color("leadingIconColor")),
            trailingContentColor = a.color("trailingContentColor", a.color("trailingIconColor")),
            overlineContentColor = a.color("overlineContentColor", a.color("overlineColor")),
            supportingContentColor = a.color("supportingContentColor", a.color("supportingColor")),
            disabledContainerColor = a.color("disabledContainerColor"),
            disabledContentColor = a.color("disabledContentColor", a.color("disabledHeadlineColor")),
            disabledLeadingContentColor = a.color("disabledLeadingContentColor", a.color("disabledLeadingIconColor")),
            disabledTrailingContentColor = a.color("disabledTrailingContentColor", a.color("disabledTrailingIconColor")),
            disabledOverlineContentColor = a.color("disabledOverlineContentColor"),
            disabledSupportingContentColor = a.color("disabledSupportingContentColor"),
            selectedContainerColor = a.color("selectedContainerColor"),
            selectedContentColor = a.color("selectedContentColor"),
            selectedLeadingContentColor = a.color("selectedLeadingContentColor"),
            selectedTrailingContentColor = a.color("selectedTrailingContentColor"),
            selectedOverlineContentColor = a.color("selectedOverlineContentColor"),
            selectedSupportingContentColor = a.color("selectedSupportingContentColor"),
            draggedContainerColor = a.color("draggedContainerColor"),
            draggedContentColor = a.color("draggedContentColor"),
            draggedLeadingContentColor = a.color("draggedLeadingContentColor"),
            draggedTrailingContentColor = a.color("draggedTrailingContentColor"),
            draggedOverlineContentColor = a.color("draggedOverlineContentColor"),
            draggedSupportingContentColor = a.color("draggedSupportingContentColor"),
        )
    }
    composableMember<FilterChipDefaults>("filterChipColors(containerColor, labelColor, iconColor, disabledContainerColor, disabledLabelColor, disabledLeadingIconColor, disabledTrailingIconColor, selectedContainerColor, disabledSelectedContainerColor, selectedLabelColor, selectedLeadingIconColor, selectedTrailingIconColor)") { defaults, a ->
        defaults.filterChipColors().copy(
            containerColor = a.color("containerColor"),
            labelColor = a.color("labelColor"),
            leadingIconColor = a.color("iconColor"),
            trailingIconColor = a.color("iconColor"),
            disabledContainerColor = a.color("disabledContainerColor"),
            disabledLabelColor = a.color("disabledLabelColor"),
            disabledLeadingIconColor = a.color("disabledLeadingIconColor"),
            disabledTrailingIconColor = a.color("disabledTrailingIconColor"),
            selectedContainerColor = a.color("selectedContainerColor"),
            disabledSelectedContainerColor = a.color("disabledSelectedContainerColor"),
            selectedLabelColor = a.color("selectedLabelColor"),
            selectedLeadingIconColor = a.color("selectedLeadingIconColor"),
            selectedTrailingIconColor = a.color("selectedTrailingIconColor"),
        )
    }
    composableMember<FilterChipDefaults>("elevatedFilterChipColors(containerColor, labelColor, iconColor, disabledContainerColor, disabledLabelColor, disabledLeadingIconColor, disabledTrailingIconColor, selectedContainerColor, disabledSelectedContainerColor, selectedLabelColor, selectedLeadingIconColor, selectedTrailingIconColor)") { defaults, a ->
        defaults.elevatedFilterChipColors().copy(
            containerColor = a.color("containerColor"),
            labelColor = a.color("labelColor"),
            leadingIconColor = a.color("iconColor"),
            trailingIconColor = a.color("iconColor"),
            disabledContainerColor = a.color("disabledContainerColor"),
            disabledLabelColor = a.color("disabledLabelColor"),
            disabledLeadingIconColor = a.color("disabledLeadingIconColor"),
            disabledTrailingIconColor = a.color("disabledTrailingIconColor"),
            selectedContainerColor = a.color("selectedContainerColor"),
            disabledSelectedContainerColor = a.color("disabledSelectedContainerColor"),
            selectedLabelColor = a.color("selectedLabelColor"),
            selectedLeadingIconColor = a.color("selectedLeadingIconColor"),
            selectedTrailingIconColor = a.color("selectedTrailingIconColor"),
        )
    }
    composableMember<AssistChipDefaults>("assistChipColors(containerColor, labelColor, leadingIconContentColor, trailingIconContentColor, disabledContainerColor, disabledLabelColor, disabledLeadingIconContentColor, disabledTrailingIconContentColor)") { defaults, a ->
        defaults.assistChipColors().copy(
            containerColor = a.color("containerColor"),
            labelColor = a.color("labelColor"),
            leadingIconContentColor = a.color("leadingIconContentColor"),
            trailingIconContentColor = a.color("trailingIconContentColor"),
            disabledContainerColor = a.color("disabledContainerColor"),
            disabledLabelColor = a.color("disabledLabelColor"),
            disabledLeadingIconContentColor = a.color("disabledLeadingIconContentColor"),
            disabledTrailingIconContentColor = a.color("disabledTrailingIconContentColor"),
        )
    }
    composableMember<AssistChipDefaults>("elevatedAssistChipColors(containerColor, labelColor, leadingIconContentColor, trailingIconContentColor, disabledContainerColor, disabledLabelColor, disabledLeadingIconContentColor, disabledTrailingIconContentColor)") { defaults, a ->
        defaults.elevatedAssistChipColors().copy(
            containerColor = a.color("containerColor"),
            labelColor = a.color("labelColor"),
            leadingIconContentColor = a.color("leadingIconContentColor"),
            trailingIconContentColor = a.color("trailingIconContentColor"),
            disabledContainerColor = a.color("disabledContainerColor"),
            disabledLabelColor = a.color("disabledLabelColor"),
            disabledLeadingIconContentColor = a.color("disabledLeadingIconContentColor"),
            disabledTrailingIconContentColor = a.color("disabledTrailingIconContentColor"),
        )
    }
    composableMember<SuggestionChipDefaults>("suggestionChipColors(containerColor, labelColor, iconContentColor, disabledContainerColor, disabledLabelColor, disabledIconContentColor)") { defaults, a ->
        defaults.suggestionChipColors().copy(
            containerColor = a.color("containerColor"),
            labelColor = a.color("labelColor"),
            leadingIconContentColor = a.color("iconContentColor"),
            disabledContainerColor = a.color("disabledContainerColor"),
            disabledLabelColor = a.color("disabledLabelColor"),
            disabledLeadingIconContentColor = a.color("disabledIconContentColor"),
        )
    }
    composableMember<SuggestionChipDefaults>("elevatedSuggestionChipColors(containerColor, labelColor, iconContentColor, disabledContainerColor, disabledLabelColor, disabledIconContentColor)") { defaults, a ->
        defaults.elevatedSuggestionChipColors().copy(
            containerColor = a.color("containerColor"),
            labelColor = a.color("labelColor"),
            leadingIconContentColor = a.color("iconContentColor"),
            disabledContainerColor = a.color("disabledContainerColor"),
            disabledLabelColor = a.color("disabledLabelColor"),
            disabledLeadingIconContentColor = a.color("disabledIconContentColor"),
        )
    }
    composableMember<InputChipDefaults>("inputChipColors(containerColor, labelColor, leadingIconColor, trailingIconColor, disabledContainerColor, disabledLabelColor, disabledLeadingIconColor, disabledTrailingIconColor, selectedContainerColor, disabledSelectedContainerColor, selectedLabelColor, selectedLeadingIconColor, selectedTrailingIconColor)") { defaults, a ->
        defaults.inputChipColors().copy(
            containerColor = a.color("containerColor"),
            labelColor = a.color("labelColor"),
            leadingIconColor = a.color("leadingIconColor"),
            trailingIconColor = a.color("trailingIconColor"),
            disabledContainerColor = a.color("disabledContainerColor"),
            disabledLabelColor = a.color("disabledLabelColor"),
            disabledLeadingIconColor = a.color("disabledLeadingIconColor"),
            disabledTrailingIconColor = a.color("disabledTrailingIconColor"),
            selectedContainerColor = a.color("selectedContainerColor"),
            disabledSelectedContainerColor = a.color("disabledSelectedContainerColor"),
            selectedLabelColor = a.color("selectedLabelColor"),
            selectedLeadingIconColor = a.color("selectedLeadingIconColor"),
            selectedTrailingIconColor = a.color("selectedTrailingIconColor"),
        )
    }
    composableMember<MenuDefaults>("itemColors(textColor, leadingIconColor, trailingIconColor, disabledTextColor, disabledLeadingIconColor, disabledTrailingIconColor)") { defaults, a ->
        defaults.itemColors().copy(
            textColor = a.color("textColor"),
            leadingIconColor = a.color("leadingIconColor"),
            trailingIconColor = a.color("trailingIconColor"),
            disabledTextColor = a.color("disabledTextColor"),
            disabledLeadingIconColor = a.color("disabledLeadingIconColor"),
            disabledTrailingIconColor = a.color("disabledTrailingIconColor"),
        )
    }
    composableMember<SegmentedButtonDefaults>("colors(activeContainerColor, activeContentColor, activeBorderColor, inactiveContainerColor, inactiveContentColor, inactiveBorderColor, disabledActiveContainerColor, disabledActiveContentColor, disabledActiveBorderColor, disabledInactiveContainerColor, disabledInactiveContentColor, disabledInactiveBorderColor)") { defaults, a ->
        defaults.colors().copy(
            activeContainerColor = a.color("activeContainerColor"),
            activeContentColor = a.color("activeContentColor"),
            activeBorderColor = a.color("activeBorderColor"),
            inactiveContainerColor = a.color("inactiveContainerColor"),
            inactiveContentColor = a.color("inactiveContentColor"),
            inactiveBorderColor = a.color("inactiveBorderColor"),
            disabledActiveContainerColor = a.color("disabledActiveContainerColor"),
            disabledActiveContentColor = a.color("disabledActiveContentColor"),
            disabledActiveBorderColor = a.color("disabledActiveBorderColor"),
            disabledInactiveContainerColor = a.color("disabledInactiveContainerColor"),
            disabledInactiveContentColor = a.color("disabledInactiveContentColor"),
            disabledInactiveBorderColor = a.color("disabledInactiveBorderColor"),
        )
    }
    composableMember<DatePickerDefaults>("colors(containerColor, titleContentColor, headlineContentColor, weekdayContentColor, subheadContentColor, navigationContentColor, yearContentColor, disabledYearContentColor, currentYearContentColor, selectedYearContentColor, disabledSelectedYearContentColor, selectedYearContainerColor, disabledSelectedYearContainerColor, dayContentColor, disabledDayContentColor, selectedDayContentColor, disabledSelectedDayContentColor, selectedDayContainerColor, disabledSelectedDayContainerColor, todayContentColor, todayDateBorderColor, dayInSelectionRangeContentColor, dayInSelectionRangeContainerColor, dividerColor, dateTextFieldColors)") { defaults, a ->
        val base = defaults.colors()
        base.copy(
            containerColor = a.color("containerColor"),
            titleContentColor = a.color("titleContentColor"),
            headlineContentColor = a.color("headlineContentColor"),
            weekdayContentColor = a.color("weekdayContentColor"),
            subheadContentColor = a.color("subheadContentColor"),
            navigationContentColor = a.color("navigationContentColor"),
            yearContentColor = a.color("yearContentColor"),
            disabledYearContentColor = a.color("disabledYearContentColor"),
            currentYearContentColor = a.color("currentYearContentColor"),
            selectedYearContentColor = a.color("selectedYearContentColor"),
            disabledSelectedYearContentColor = a.color("disabledSelectedYearContentColor"),
            selectedYearContainerColor = a.color("selectedYearContainerColor"),
            disabledSelectedYearContainerColor = a.color("disabledSelectedYearContainerColor"),
            dayContentColor = a.color("dayContentColor"),
            disabledDayContentColor = a.color("disabledDayContentColor"),
            selectedDayContentColor = a.color("selectedDayContentColor"),
            disabledSelectedDayContentColor = a.color("disabledSelectedDayContentColor"),
            selectedDayContainerColor = a.color("selectedDayContainerColor"),
            disabledSelectedDayContainerColor = a.color("disabledSelectedDayContainerColor"),
            todayContentColor = a.color("todayContentColor"),
            todayDateBorderColor = a.color("todayDateBorderColor"),
            dayInSelectionRangeContentColor = a.color("dayInSelectionRangeContentColor"),
            dayInSelectionRangeContainerColor = a.color("dayInSelectionRangeContainerColor"),
            dividerColor = a.color("dividerColor"),
            dateTextFieldColors = a.typed<TextFieldColors>("dateTextFieldColors", base.dateTextFieldColors),
        )
    }
    composableMember<SearchBarDefaults>("colors(containerColor, dividerColor, inputFieldColors)") { defaults, a ->
        val base = defaults.colors()
        base.copy(
            containerColor = a.color("containerColor"),
            dividerColor = a.color("dividerColor"),
            inputFieldColors = a.typed<TextFieldColors>("inputFieldColors", base.inputFieldColors),
        )
    }
    composableMember<NavigationDrawerItemDefaults>(
        "colors(selectedContainerColor, unselectedContainerColor, selectedIconColor, unselectedIconColor, " +
            "selectedTextColor, unselectedTextColor, selectedBadgeColor, unselectedBadgeColor)",
    ) { defaults, a ->
        val scheme = MaterialTheme.colorScheme
        val selectedTextColor = a.color("selectedTextColor", scheme.onSecondaryContainer)
        val unselectedTextColor = a.color("unselectedTextColor", scheme.onSurfaceVariant)
        defaults.colors(
            selectedContainerColor = a.color("selectedContainerColor", scheme.secondaryContainer),
            unselectedContainerColor = a.color("unselectedContainerColor", Color.Transparent),
            selectedIconColor = a.color("selectedIconColor", scheme.onSecondaryContainer),
            unselectedIconColor = a.color("unselectedIconColor", scheme.onSurfaceVariant),
            selectedTextColor = selectedTextColor,
            unselectedTextColor = unselectedTextColor,
            selectedBadgeColor = a.color("selectedBadgeColor", selectedTextColor),
            unselectedBadgeColor = a.color("unselectedBadgeColor", unselectedTextColor),
        )
    }
}

private fun Registry.defaultValues() {
    constants<ButtonDefaults>("ButtonWithIconContentPadding" to ButtonDefaults.ButtonWithIconContentPadding, "TextButtonContentPadding" to ButtonDefaults.TextButtonContentPadding, "TextButtonWithIconContentPadding" to ButtonDefaults.TextButtonWithIconContentPadding, "SmallIconSize" to ButtonDefaults.SmallIconSize, "LargeIconSize" to ButtonDefaults.LargeIconSize)
    composableMember<ButtonDefaults>("elevatedShape") { defaults, _ -> defaults.elevatedShape }
    composableMember<ButtonDefaults>("filledTonalShape") { defaults, _ -> defaults.filledTonalShape }
    composableMember<ButtonDefaults>("outlinedShape") { defaults, _ -> defaults.outlinedShape }
    composableMember<ButtonDefaults>("textShape") { defaults, _ -> defaults.textShape }
    composableMember<IconButtonDefaults>("filledShape") { defaults, _ -> defaults.filledShape }
    composableMember<IconButtonDefaults>("outlinedShape") { defaults, _ -> defaults.outlinedShape }
    composableMember<IconButtonDefaults>("standardShape") { defaults, _ -> defaults.standardShape }
    composableMember<CardDefaults>("elevatedShape") { defaults, _ -> defaults.elevatedShape }
    composableMember<CardDefaults>("outlinedShape") { defaults, _ -> defaults.outlinedShape }
    constants<FloatingActionButtonDefaults>("LargeIconSize" to FloatingActionButtonDefaults.LargeIconSize, "MediumIconSize" to FloatingActionButtonDefaults.MediumIconSize)
    composableMember<FloatingActionButtonDefaults>("containerColor") { defaults, _ -> defaults.containerColor }
    composableMember<FloatingActionButtonDefaults>("shape") { defaults, _ -> defaults.shape }
    composableMember<FloatingActionButtonDefaults>("smallShape") { defaults, _ -> defaults.smallShape }
    composableMember<FloatingActionButtonDefaults>("largeShape") { defaults, _ -> defaults.largeShape }
    composableMember<FloatingActionButtonDefaults>("extendedFabShape") { defaults, _ -> defaults.extendedFabShape }
    constants<DividerDefaults>("Thickness" to DividerDefaults.Thickness)
    composableMember<DividerDefaults>("color") { defaults, _ -> defaults.color }
    constants<TabRowDefaults>("ScrollableTabRowEdgeStartPadding" to TabRowDefaults.ScrollableTabRowEdgeStartPadding, "ScrollableTabRowMinTabWidth" to TabRowDefaults.ScrollableTabRowMinTabWidth)
    composableMember<TabRowDefaults>("primaryContainerColor") { defaults, _ -> defaults.primaryContainerColor }
    composableMember<TabRowDefaults>("primaryContentColor") { defaults, _ -> defaults.primaryContentColor }
    composableMember<TabRowDefaults>("secondaryContainerColor") { defaults, _ -> defaults.secondaryContainerColor }
    composableMember<TabRowDefaults>("secondaryContentColor") { defaults, _ -> defaults.secondaryContentColor }
    constants<NavigationDrawerItemDefaults>("ItemPadding" to NavigationDrawerItemDefaults.ItemPadding)
    constants<ListItemDefaults>("ContentPadding" to ListItemDefaults.ContentPadding)
    composableMember<ListItemDefaults>("containerColor") { defaults, _ -> defaults.containerColor }
    composableMember<ListItemDefaults>("contentColor") { defaults, _ -> defaults.contentColor }
    constants<FilterChipDefaults>("Height" to FilterChipDefaults.Height, "IconSize" to FilterChipDefaults.IconSize)
    composableMember<FilterChipDefaults>("shape") { defaults, _ -> defaults.shape }
    constants<AssistChipDefaults>("Height" to AssistChipDefaults.Height, "IconSize" to AssistChipDefaults.IconSize)
    composableMember<AssistChipDefaults>("shape") { defaults, _ -> defaults.shape }
    constants<SuggestionChipDefaults>("Height" to SuggestionChipDefaults.Height, "IconSize" to SuggestionChipDefaults.IconSize)
    composableMember<SuggestionChipDefaults>("shape") { defaults, _ -> defaults.shape }
    constants<InputChipDefaults>("Height" to InputChipDefaults.Height, "IconSize" to InputChipDefaults.IconSize, "AvatarSize" to InputChipDefaults.AvatarSize)
    composableMember<InputChipDefaults>("shape") { defaults, _ -> defaults.shape }
    constants<MenuDefaults>("TonalElevation" to MenuDefaults.TonalElevation, "ShadowElevation" to MenuDefaults.ShadowElevation, "DropdownMenuItemContentPadding" to MenuDefaults.DropdownMenuItemContentPadding)
    composableMember<MenuDefaults>("containerColor") { defaults, _ -> defaults.containerColor }
    composableMember<MenuDefaults>("shape") { defaults, _ -> defaults.shape }
    constants<ProgressIndicatorDefaults>("CircularStrokeWidth" to ProgressIndicatorDefaults.CircularStrokeWidth, "LinearStrokeCap" to ProgressIndicatorDefaults.LinearStrokeCap, "CircularDeterminateStrokeCap" to ProgressIndicatorDefaults.CircularDeterminateStrokeCap, "CircularIndeterminateStrokeCap" to ProgressIndicatorDefaults.CircularIndeterminateStrokeCap)
    composableMember<ProgressIndicatorDefaults>("circularColor") { defaults, _ -> defaults.circularColor }
    composableMember<ProgressIndicatorDefaults>("linearColor") { defaults, _ -> defaults.linearColor }
    composableMember<ProgressIndicatorDefaults>("linearTrackColor") { defaults, _ -> defaults.linearTrackColor }
    composableMember<ProgressIndicatorDefaults>("circularDeterminateTrackColor") { defaults, _ -> defaults.circularDeterminateTrackColor }
    composableMember<ProgressIndicatorDefaults>("circularIndeterminateTrackColor") { defaults, _ -> defaults.circularIndeterminateTrackColor }
    composableMember<SnackbarDefaults>("color") { defaults, _ -> defaults.color }
    composableMember<SnackbarDefaults>("contentColor") { defaults, _ -> defaults.contentColor }
    composableMember<SnackbarDefaults>("actionColor") { defaults, _ -> defaults.actionColor }
    composableMember<SnackbarDefaults>("actionContentColor") { defaults, _ -> defaults.actionContentColor }
    composableMember<SnackbarDefaults>("dismissActionContentColor") { defaults, _ -> defaults.dismissActionContentColor }
    composableMember<SnackbarDefaults>("shape") { defaults, _ -> defaults.shape }
    constants<DrawerDefaults>("ModalDrawerElevation" to DrawerDefaults.ModalDrawerElevation, "PermanentDrawerElevation" to DrawerDefaults.PermanentDrawerElevation, "DismissibleDrawerElevation" to DrawerDefaults.DismissibleDrawerElevation, "MaximumDrawerWidth" to DrawerDefaults.MaximumDrawerWidth)
    composableMember<DrawerDefaults>("shape") { defaults, _ -> defaults.shape }
    composableMember<DrawerDefaults>("modalContainerColor") { defaults, _ -> defaults.modalContainerColor }
    composableMember<DrawerDefaults>("standardContainerColor") { defaults, _ -> defaults.standardContainerColor }
    composableMember<DrawerDefaults>("scrimColor") { defaults, _ -> defaults.scrimColor }
    composableMember<DrawerDefaults>("windowInsets") { defaults, _ -> defaults.windowInsets }
    constants<NavigationBarDefaults>("Elevation" to NavigationBarDefaults.Elevation)
    composableMember<NavigationBarDefaults>("containerColor") { defaults, _ -> defaults.containerColor }
    composableMember<NavigationBarDefaults>("windowInsets") { defaults, _ -> defaults.windowInsets }
    constants<AlertDialogDefaults>("IconSize" to AlertDialogDefaults.IconSize, "TonalElevation" to AlertDialogDefaults.TonalElevation)
    composableMember<AlertDialogDefaults>("containerColor") { defaults, _ -> defaults.containerColor }
    composableMember<AlertDialogDefaults>("iconContentColor") { defaults, _ -> defaults.iconContentColor }
    composableMember<AlertDialogDefaults>("shape") { defaults, _ -> defaults.shape }
    composableMember<AlertDialogDefaults>("textContentColor") { defaults, _ -> defaults.textContentColor }
    composableMember<AlertDialogDefaults>("titleContentColor") { defaults, _ -> defaults.titleContentColor }
    constants<BottomSheetDefaults>("Elevation" to BottomSheetDefaults.Elevation, "SheetPeekHeight" to BottomSheetDefaults.SheetPeekHeight, "SheetMaxWidth" to BottomSheetDefaults.SheetMaxWidth)
    composableMember<BottomSheetDefaults>("ContainerColor") { defaults, _ -> defaults.ContainerColor }
    composableMember<BottomSheetDefaults>("ExpandedShape") { defaults, _ -> defaults.ExpandedShape }
    composableMember<BottomSheetDefaults>("HiddenShape") { defaults, _ -> defaults.HiddenShape }
    composableMember<BottomSheetDefaults>("ScrimColor") { defaults, _ -> defaults.ScrimColor }
    composableMember<BottomSheetDefaults>("modalWindowInsets") { defaults, _ -> defaults.modalWindowInsets }
    composableMember<BottomSheetDefaults>("standardWindowInsets") { defaults, _ -> defaults.standardWindowInsets }
    constants<TopAppBarDefaults>("TopAppBarExpandedHeight" to TopAppBarDefaults.TopAppBarExpandedHeight, "MediumAppBarCollapsedHeight" to TopAppBarDefaults.MediumAppBarCollapsedHeight, "MediumAppBarExpandedHeight" to TopAppBarDefaults.MediumAppBarExpandedHeight, "LargeAppBarCollapsedHeight" to TopAppBarDefaults.LargeAppBarCollapsedHeight, "LargeAppBarExpandedHeight" to TopAppBarDefaults.LargeAppBarExpandedHeight, "ContentPadding" to TopAppBarDefaults.ContentPadding)
    composableMember<TopAppBarDefaults>("windowInsets") { defaults, _ -> defaults.windowInsets }
    constants<SearchBarDefaults>("InputFieldHeight" to SearchBarDefaults.InputFieldHeight, "TonalElevation" to SearchBarDefaults.TonalElevation, "ShadowElevation" to SearchBarDefaults.ShadowElevation)
    composableMember<SearchBarDefaults>("inputFieldShape") { defaults, _ -> defaults.inputFieldShape }
    composableMember<SearchBarDefaults>("dockedShape") { defaults, _ -> defaults.dockedShape }
    composableMember<SearchBarDefaults>("fullScreenShape") { defaults, _ -> defaults.fullScreenShape }
    composableMember<SearchBarDefaults>("windowInsets") { defaults, _ -> defaults.windowInsets }
    constants<TextFieldDefaults>("MinHeight" to TextFieldDefaults.MinHeight, "MinWidth" to TextFieldDefaults.MinWidth, "FocusedIndicatorThickness" to TextFieldDefaults.FocusedIndicatorThickness, "UnfocusedIndicatorThickness" to TextFieldDefaults.UnfocusedIndicatorThickness)
    composableMember<TextFieldDefaults>("shape") { defaults, _ -> defaults.shape }
    constants<OutlinedTextFieldDefaults>("MinHeight" to OutlinedTextFieldDefaults.MinHeight, "MinWidth" to OutlinedTextFieldDefaults.MinWidth, "FocusedBorderThickness" to OutlinedTextFieldDefaults.FocusedBorderThickness, "UnfocusedBorderThickness" to OutlinedTextFieldDefaults.UnfocusedBorderThickness)
    composableMember<OutlinedTextFieldDefaults>("shape") { defaults, _ -> defaults.shape }
    constants<SwitchDefaults>("IconSize" to SwitchDefaults.IconSize)
    constants<CheckboxDefaults>("StrokeWidth" to CheckboxDefaults.StrokeWidth)
    composableMember<BadgeDefaults>("containerColor") { defaults, _ -> defaults.containerColor }
    constants<SegmentedButtonDefaults>("BorderWidth" to SegmentedButtonDefaults.BorderWidth, "IconSize" to SegmentedButtonDefaults.IconSize)
    composableMember<SegmentedButtonDefaults>("baseShape") { defaults, _ -> defaults.baseShape }
    constants<DatePickerDefaults>("TonalElevation" to DatePickerDefaults.TonalElevation, "YearRange" to DatePickerDefaults.YearRange)
    composableMember<DatePickerDefaults>("shape") { defaults, _ -> defaults.shape }
}

private fun Registry.elevations() {
    composableMember<ButtonDefaults>(
        "elevatedButtonElevation(defaultElevation, pressedElevation, focusedElevation, hoveredElevation, disabledElevation)",
    ) { defaults, a ->
        defaults.elevatedButtonElevation(
            defaultElevation = a.dp("defaultElevation", 1.dp),
            pressedElevation = a.dp("pressedElevation", 1.dp),
            focusedElevation = a.dp("focusedElevation", 1.dp),
            hoveredElevation = a.dp("hoveredElevation", 3.dp),
            disabledElevation = a.dp("disabledElevation", 0.dp),
        )
    }
    composableMember<ButtonDefaults>(
        "filledTonalButtonElevation(defaultElevation, pressedElevation, focusedElevation, hoveredElevation, disabledElevation)",
    ) { defaults, a ->
        defaults.filledTonalButtonElevation(
            defaultElevation = a.dp("defaultElevation", 0.dp),
            pressedElevation = a.dp("pressedElevation", 0.dp),
            focusedElevation = a.dp("focusedElevation", 0.dp),
            hoveredElevation = a.dp("hoveredElevation", 1.dp),
            disabledElevation = a.dp("disabledElevation", 0.dp),
        )
    }
    composableMember<CardDefaults>(
        "elevatedCardElevation(defaultElevation, pressedElevation, focusedElevation, hoveredElevation, draggedElevation, disabledElevation)",
    ) { defaults, a ->
        defaults.elevatedCardElevation(
            defaultElevation = a.dp("defaultElevation", 1.dp),
            pressedElevation = a.dp("pressedElevation", 1.dp),
            focusedElevation = a.dp("focusedElevation", 1.dp),
            hoveredElevation = a.dp("hoveredElevation", 3.dp),
            draggedElevation = a.dp("draggedElevation", 8.dp),
            disabledElevation = a.dp("disabledElevation", 1.dp),
        )
    }
    composableMember<CardDefaults>(
        "outlinedCardElevation(defaultElevation, pressedElevation, focusedElevation, hoveredElevation, draggedElevation, disabledElevation)",
    ) { defaults, a ->
        val elevation = a.dp("defaultElevation", 0.dp)
        defaults.outlinedCardElevation(
            defaultElevation = elevation,
            pressedElevation = a.dp("pressedElevation", elevation),
            focusedElevation = a.dp("focusedElevation", elevation),
            hoveredElevation = a.dp("hoveredElevation", elevation),
            draggedElevation = a.dp("draggedElevation", 6.dp),
            disabledElevation = a.dp("disabledElevation", 0.dp),
        )
    }
    composableMember<FloatingActionButtonDefaults>("elevation(defaultElevation, pressedElevation, focusedElevation, hoveredElevation)") { defaults, a ->
        defaults.elevation(
            defaultElevation = a.dp("defaultElevation", 6.dp),
            pressedElevation = a.dp("pressedElevation", 6.dp),
            focusedElevation = a.dp("focusedElevation", 6.dp),
            hoveredElevation = a.dp("hoveredElevation", 8.dp),
        )
    }
    composableMember<FloatingActionButtonDefaults>("loweredElevation(defaultElevation, pressedElevation, focusedElevation, hoveredElevation)") { defaults, a ->
        defaults.loweredElevation(
            defaultElevation = a.dp("defaultElevation", 1.dp),
            pressedElevation = a.dp("pressedElevation", 1.dp),
            focusedElevation = a.dp("focusedElevation", 1.dp),
            hoveredElevation = a.dp("hoveredElevation", 3.dp),
        )
    }
    member<FloatingActionButtonDefaults>("bottomAppBarFabElevation(defaultElevation, pressedElevation, focusedElevation, hoveredElevation)") { defaults, a ->
        defaults.bottomAppBarFabElevation(
            defaultElevation = a.dp("defaultElevation", 0.dp),
            pressedElevation = a.dp("pressedElevation", 0.dp),
            focusedElevation = a.dp("focusedElevation", 0.dp),
            hoveredElevation = a.dp("hoveredElevation", 0.dp),
        )
    }
    composableMember<FilterChipDefaults>(
        "filterChipElevation(elevation, pressedElevation, focusedElevation, hoveredElevation, draggedElevation, disabledElevation)",
    ) { defaults, a ->
        val elevation = a.dp("elevation", 0.dp)
        defaults.filterChipElevation(
            elevation = elevation,
            pressedElevation = a.dp("pressedElevation", 0.dp),
            focusedElevation = a.dp("focusedElevation", 0.dp),
            hoveredElevation = a.dp("hoveredElevation", 1.dp),
            draggedElevation = a.dp("draggedElevation", 8.dp),
            disabledElevation = a.dp("disabledElevation", elevation),
        )
    }
    composableMember<AssistChipDefaults>(
        "assistChipElevation(elevation, pressedElevation, focusedElevation, hoveredElevation, draggedElevation, disabledElevation)",
    ) { defaults, a ->
        val elevation = a.dp("elevation", 0.dp)
        defaults.assistChipElevation(
            elevation = elevation,
            pressedElevation = a.dp("pressedElevation", elevation),
            focusedElevation = a.dp("focusedElevation", elevation),
            hoveredElevation = a.dp("hoveredElevation", elevation),
            draggedElevation = a.dp("draggedElevation", 8.dp),
            disabledElevation = a.dp("disabledElevation", elevation),
        )
    }
    composableMember<SuggestionChipDefaults>(
        "suggestionChipElevation(elevation, pressedElevation, focusedElevation, hoveredElevation, draggedElevation, disabledElevation)",
    ) { defaults, a ->
        val elevation = a.dp("elevation", 0.dp)
        defaults.suggestionChipElevation(
            elevation = elevation,
            pressedElevation = a.dp("pressedElevation", elevation),
            focusedElevation = a.dp("focusedElevation", elevation),
            hoveredElevation = a.dp("hoveredElevation", elevation),
            draggedElevation = a.dp("draggedElevation", 8.dp),
            disabledElevation = a.dp("disabledElevation", elevation),
        )
    }
    member<ListItemDefaults>("elevation(elevation, draggedElevation)") { defaults, a ->
        defaults.elevation(elevation = a.dp("elevation", 0.dp), draggedElevation = a.dp("draggedElevation", 8.dp))
    }
}

private fun Registry.bordersAndShapes() {
    composableMember<ButtonDefaults>("outlinedButtonBorder(enabled)") { defaults, a -> defaults.outlinedButtonBorder(a.boolean("enabled", true)) }
    composableMember<CardDefaults>("outlinedCardBorder(enabled)") { defaults, a -> defaults.outlinedCardBorder(a.boolean("enabled", true)) }
    composableMember<IconButtonDefaults>("outlinedIconButtonBorder(enabled)") { defaults, a ->
        defaults.outlinedIconButtonBorder(a.boolean("enabled", true))
    }
    composableMember<IconButtonDefaults>("outlinedIconToggleButtonBorder(enabled, checked)") { defaults, a ->
        defaults.outlinedIconToggleButtonBorder(a.boolean("enabled", true), a.boolean("checked", false))
    }
    composableMember<FilterChipDefaults>(
        "filterChipBorder(enabled, selected, borderColor, selectedBorderColor, disabledBorderColor, " +
            "disabledSelectedBorderColor, borderWidth, selectedBorderWidth)",
    ) { defaults, a ->
        val scheme = MaterialTheme.colorScheme
        defaults.filterChipBorder(
            enabled = a.boolean("enabled", true),
            selected = a.boolean("selected", false),
            borderColor = a.color("borderColor", scheme.outlineVariant),
            selectedBorderColor = a.color("selectedBorderColor", Color.Transparent),
            disabledBorderColor = a.color("disabledBorderColor", scheme.onSurface.copy(alpha = 0.12f)),
            disabledSelectedBorderColor = a.color("disabledSelectedBorderColor", Color.Transparent),
            borderWidth = a.dp("borderWidth", 1.dp),
            selectedBorderWidth = a.dp("selectedBorderWidth", 0.dp),
        )
    }
    composableMember<AssistChipDefaults>("assistChipBorder(enabled, borderColor, disabledBorderColor, borderWidth)") { defaults, a ->
        val scheme = MaterialTheme.colorScheme
        defaults.assistChipBorder(
            enabled = a.boolean("enabled", true),
            borderColor = a.color("borderColor", scheme.outlineVariant),
            disabledBorderColor = a.color("disabledBorderColor", scheme.onSurface.copy(alpha = 0.12f)),
            borderWidth = a.dp("borderWidth", 1.dp),
        )
    }
    composableMember<SuggestionChipDefaults>("suggestionChipBorder(enabled, borderColor, disabledBorderColor, borderWidth)") { defaults, a ->
        val scheme = MaterialTheme.colorScheme
        defaults.suggestionChipBorder(
            enabled = a.boolean("enabled", true),
            borderColor = a.color("borderColor", scheme.outlineVariant),
            disabledBorderColor = a.color("disabledBorderColor", scheme.onSurface.copy(alpha = 0.12f)),
            borderWidth = a.dp("borderWidth", 1.dp),
        )
    }
    composableMember<InputChipDefaults>(
        "inputChipBorder(enabled, selected, borderColor, selectedBorderColor, disabledBorderColor, " +
            "disabledSelectedBorderColor, borderWidth, selectedBorderWidth)",
    ) { defaults, a ->
        val scheme = MaterialTheme.colorScheme
        defaults.inputChipBorder(
            enabled = a.boolean("enabled", true),
            selected = a.boolean("selected", false),
            borderColor = a.color("borderColor", scheme.outlineVariant),
            selectedBorderColor = a.color("selectedBorderColor", Color.Transparent),
            disabledBorderColor = a.color("disabledBorderColor", scheme.onSurface.copy(alpha = 0.12f)),
            disabledSelectedBorderColor = a.color("disabledSelectedBorderColor", Color.Transparent),
            borderWidth = a.dp("borderWidth", 1.dp),
            selectedBorderWidth = a.dp("selectedBorderWidth", 0.dp),
        )
    }
    member<SegmentedButtonDefaults>("borderStroke(color, width)") { defaults, a ->
        defaults.borderStroke(a.color("color", Color.Black), a.dp("width", SegmentedButtonDefaults.BorderWidth))
    }
    composableMember<ListItemDefaults>("shapes(shape, selectedShape, pressedShape, focusedShape, hoveredShape, draggedShape)") { defaults, a ->
        defaults.shapes(
            shape = a.typedOrNull<Shape>("shape"),
            selectedShape = a.typedOrNull<Shape>("selectedShape"),
            pressedShape = a.typedOrNull<Shape>("pressedShape"),
            focusedShape = a.typedOrNull<Shape>("focusedShape"),
            hoveredShape = a.typedOrNull<Shape>("hoveredShape"),
            draggedShape = a.typedOrNull<Shape>("draggedShape"),
        )
    }
    composableMember<ListItemDefaults>("verticalAlignment()") { defaults, _ -> defaults.verticalAlignment() }
}
