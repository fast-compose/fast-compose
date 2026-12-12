@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package ma7moud3ly.fast.compose.bindings.material3

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.BottomAppBarScrollBehavior
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ButtonGroupMenuState
import androidx.compose.material3.ButtonGroupScope
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ElevatedToggleButton
import androidx.compose.material3.ElevatedToggleButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.FilledTonalToggleButtonDefaults
import androidx.compose.material3.FlexibleBottomAppBar
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.FloatingActionButtonMenuScope
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarHorizontalFabPosition
import androidx.compose.material3.FloatingToolbarScrollBehavior
import androidx.compose.material3.FloatingToolbarVerticalFabPosition
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeExtendedFloatingActionButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LoadingIndicatorDefaults
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumExtendedFloatingActionButton
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.NavigationItemIconPosition
import androidx.compose.material3.OutlinedToggleButton
import androidx.compose.material3.OutlinedToggleButtonDefaults
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarArrangement
import androidx.compose.material3.ShortNavigationBarDefaults
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.ShortNavigationBarItemDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonElevation
import androidx.compose.material3.ToggleButtonSize
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.material3.ToggleFloatingActionButtonScope
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.TwoRowsTopAppBar
import androidx.compose.material3.VerticalFloatingToolbar
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailItemDefaults
import androidx.compose.material3.WideNavigationRailState
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.graphics.shapes.RoundedPolygon
import ma7moud3ly.fast.compose.interpreter.Args
import ma7moud3ly.fast.compose.interpreter.ErrorBox
import ma7moud3ly.fast.compose.interpreter.Registry

/** Marker for the enum `WideNavigationRailValue`, which has no companion object. */
private object WideNavigationRailValues

/** Parameters shared by `ToggleButton`, `ElevatedToggleButton`, `FilledTonalToggleButton` and `OutlinedToggleButton`. */
private const val TOGGLE_BUTTON_PARAMS =
    "(checked, onCheckedChange, modifier, buttonSize, enabled, icon, shapes, colors, elevation, border, contentPadding, interactionSource, content)"

/**
 * Material 3 Expressive: the expressive theme and motion scheme, short navigation bars and wide navigation rails,
 * toggle buttons and button groups, FAB menus and medium or large extended FABs, loading indicators, floating
 * toolbars, the flexible bottom app bar and the two-rows top app bar.
 */
internal fun Registry.expressive() {
    expressiveTheme()
    expressiveNavigation()
    toggleButtons()
    buttonGroups()
    expressiveFabs()
    loadingIndicators()
    floatingToolbars()
    expressiveAppBars()
}

private fun Registry.expressiveTheme() {
    composable("MaterialExpressiveTheme(colorScheme, motionScheme, shapes, typography, content)") { a ->
        val content = a.content()
        MaterialExpressiveTheme(
            colorScheme = a.typedOrNull("colorScheme"),
            motionScheme = a.typedOrNull<MotionScheme>("motionScheme"),
            shapes = a.typedOrNull("shapes"),
            typography = a.typedOrNull("typography"),
        ) { content() }
    }
    composableMember<MaterialTheme>("motionScheme") { _, _ -> MaterialTheme.motionScheme }
    value("MotionScheme", MotionScheme)
    member<MotionScheme.Companion>("expressive()") { _, _ -> MotionScheme.expressive() }
    member<MotionScheme.Companion>("standard()") { _, _ -> MotionScheme.standard() }
}

private fun Registry.expressiveNavigation() {
    composable("ShortNavigationBar(modifier, containerColor, contentColor, windowInsets, arrangement, content)") { a ->
        val content = a.content()
        ShortNavigationBar(
            modifier = a.modifier(),
            containerColor = a.color("containerColor", ShortNavigationBarDefaults.containerColor),
            contentColor = a.color("contentColor", ShortNavigationBarDefaults.contentColor),
            windowInsets = a.typed("windowInsets", ShortNavigationBarDefaults.windowInsets),
            arrangement = a.typed("arrangement", ShortNavigationBarDefaults.arrangement),
        ) { content() }
    }
    composable("ShortNavigationBarItem(selected, onClick, icon, label, modifier, enabled, iconPosition, colors, interactionSource)") { a ->
        ShortNavigationBarItem(
            selected = a.boolean("selected", false),
            onClick = a.action("onClick"),
            icon = a.content("icon"),
            label = a.contentOrNull("label"),
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            iconPosition = a.typed("iconPosition", NavigationItemIconPosition.Top),
            colors = a.typed("colors", ShortNavigationBarItemDefaults.colors()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        )
    }
    value("ShortNavigationBarArrangement", ShortNavigationBarArrangement.Companion)
    constants<ShortNavigationBarArrangement.Companion>(
        "EqualWeight" to ShortNavigationBarArrangement.EqualWeight,
        "Centered" to ShortNavigationBarArrangement.Centered,
    )
    value("NavigationItemIconPosition", NavigationItemIconPosition.Companion)
    constants<NavigationItemIconPosition.Companion>(
        "Top" to NavigationItemIconPosition.Top,
        "Start" to NavigationItemIconPosition.Start,
    )
    value("ShortNavigationBarItemDefaults", ShortNavigationBarItemDefaults)
    composableMember<ShortNavigationBarItemDefaults>(
        "colors(selectedIconColor, selectedTextColorTopIconPosition, selectedTextColorStartIconPosition, " +
            "selectedIndicatorColor, unselectedIconColor, unselectedTextColor, disabledIconColor, disabledTextColor)",
    ) { _, a ->
        ShortNavigationBarItemDefaults.colors(
            selectedIconColor = a.color("selectedIconColor"),
            selectedTextColorTopIconPosition = a.color("selectedTextColorTopIconPosition"),
            selectedTextColorStartIconPosition = a.color("selectedTextColorStartIconPosition"),
            selectedIndicatorColor = a.color("selectedIndicatorColor"),
            unselectedIconColor = a.color("unselectedIconColor"),
            unselectedTextColor = a.color("unselectedTextColor"),
            disabledIconColor = a.color("disabledIconColor"),
            disabledTextColor = a.color("disabledTextColor"),
        )
    }

    composable("WideNavigationRail(modifier, state, shape, colors, header, windowInsets, arrangement, contentPadding, content)") { a ->
        val content = a.content()
        WideNavigationRail(
            modifier = a.modifier(),
            state = a.typedOrNull<WideNavigationRailState>("state") ?: rememberWideNavigationRailState(),
            shape = a.typed<Shape>("shape", WideNavigationRailDefaults.shape),
            colors = a.typed("colors", WideNavigationRailDefaults.colors()),
            header = a.contentOrNull("header"),
            windowInsets = a.typed("windowInsets", WideNavigationRailDefaults.windowInsets),
            arrangement = a.typed<Arrangement.Vertical>("arrangement", WideNavigationRailDefaults.arrangement),
            contentPadding = a.typed<PaddingValues>("contentPadding", WideNavigationRailDefaults.ContentPadding),
        ) { content() }
    }
    composable("WideNavigationRailItem(selected, onClick, icon, label, railExpanded, modifier, enabled, iconPosition, colors, interactionSource, *, indicatorPadding)") { a ->
        val railExpanded = a.boolean("railExpanded", false)
        WideNavigationRailItem(
            selected = a.boolean("selected", false),
            onClick = a.action("onClick"),
            icon = a.content("icon"),
            label = a.contentOrNull("label"),
            railExpanded = railExpanded,
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            iconPosition = a.typed("iconPosition", WideNavigationRailItemDefaults.iconPositionFor(railExpanded)),
            colors = a.typed("colors", WideNavigationRailItemDefaults.colors()),
            indicatorPadding = a.typed<PaddingValues>(
                "indicatorPadding",
                WideNavigationRailItemDefaults.indicatorPadding(railExpanded = railExpanded),
            ),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        )
    }
    value("WideNavigationRailItemDefaults", WideNavigationRailItemDefaults)
    composableMember<WideNavigationRailItemDefaults>(
        "colors(selectedIconColor, selectedTextColorTopIconPosition, selectedTextColorStartIconPosition, " +
            "selectedIndicatorColor, unselectedIconColor, unselectedTextColor, disabledIconColor, disabledTextColor)",
    ) { _, a ->
        WideNavigationRailItemDefaults.colors(
            selectedIconColor = a.color("selectedIconColor"),
            selectedTextColorTopIconPosition = a.color("selectedTextColorTopIconPosition"),
            selectedTextColorStartIconPosition = a.color("selectedTextColorStartIconPosition"),
            selectedIndicatorColor = a.color("selectedIndicatorColor"),
            unselectedIconColor = a.color("unselectedIconColor"),
            unselectedTextColor = a.color("unselectedTextColor"),
            disabledIconColor = a.color("disabledIconColor"),
            disabledTextColor = a.color("disabledTextColor"),
        )
    }
    composable("rememberWideNavigationRailState(initialValue)") { a ->
        rememberWideNavigationRailState(a.typed("initialValue", WideNavigationRailValue.Collapsed))
    }
    value("WideNavigationRailValue", WideNavigationRailValues)
    constants<WideNavigationRailValues>(
        "Collapsed" to WideNavigationRailValue.Collapsed,
        "Expanded" to WideNavigationRailValue.Expanded,
    )
    type<WideNavigationRailState>("WideNavigationRailState")
    properties<WideNavigationRailState>(
        "currentValue" to { it.currentValue },
        "targetValue" to { it.targetValue },
        "isAnimating" to { it.isAnimating },
    )
    suspendMember<WideNavigationRailState>("expand()") { state, _ -> state.expand() }
    suspendMember<WideNavigationRailState>("collapse()") { state, _ -> state.collapse() }
    suspendMember<WideNavigationRailState>("toggle()") { state, _ -> state.toggle() }
}

private fun Registry.toggleButtons() {
    composable("ToggleButton" + TOGGLE_BUTTON_PARAMS) { a ->
        val content = a.scopedContent<RowScope>()
        val onCheckedChange = a.action1("onCheckedChange")
        val size = a.typed("buttonSize", ToggleButtonDefaults.size)
        val icon = a.contentOrNull("icon")
        ToggleButton(
            checked = a.boolean("checked", false),
            onCheckedChange = { checked: Boolean -> onCheckedChange(checked) },
            modifier = a.modifier(),
            buttonSize = size,
            enabled = a.boolean("enabled", true),
            icon = icon,
            shapes = a.typed("shapes", ToggleButtonDefaults.shapesFor(size)),
            colors = a.typed("colors", ToggleButtonDefaults.colors()),
            elevation = a.nullable("elevation", ToggleButtonDefaults.elevation()),
            border = a.nullable<BorderStroke>("border", null),
            contentPadding = a.typed<PaddingValues>(
                "contentPadding",
                ToggleButtonDefaults.contentPaddingFor(size, hasStartIcon = icon != null),
            ),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
    composable("ElevatedToggleButton" + TOGGLE_BUTTON_PARAMS) { a ->
        val content = a.scopedContent<RowScope>()
        val onCheckedChange = a.action1("onCheckedChange")
        val size = a.typed("buttonSize", ElevatedToggleButtonDefaults.size)
        val icon = a.contentOrNull("icon")
        ElevatedToggleButton(
            checked = a.boolean("checked", false),
            onCheckedChange = { checked: Boolean -> onCheckedChange(checked) },
            modifier = a.modifier(),
            buttonSize = size,
            enabled = a.boolean("enabled", true),
            icon = icon,
            shapes = a.typed("shapes", ElevatedToggleButtonDefaults.shapesFor(size)),
            colors = a.typed("colors", ElevatedToggleButtonDefaults.colors()),
            elevation = a.nullable("elevation", ElevatedToggleButtonDefaults.elevation()),
            border = a.nullable<BorderStroke>("border", null),
            contentPadding = a.typed<PaddingValues>(
                "contentPadding",
                ElevatedToggleButtonDefaults.contentPaddingFor(size, hasStartIcon = icon != null),
            ),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
    composable("FilledTonalToggleButton" + TOGGLE_BUTTON_PARAMS) { a ->
        val content = a.scopedContent<RowScope>()
        val onCheckedChange = a.action1("onCheckedChange")
        val size = a.typed("buttonSize", FilledTonalToggleButtonDefaults.size)
        val icon = a.contentOrNull("icon")
        FilledTonalToggleButton(
            checked = a.boolean("checked", false),
            onCheckedChange = { checked: Boolean -> onCheckedChange(checked) },
            modifier = a.modifier(),
            buttonSize = size,
            enabled = a.boolean("enabled", true),
            icon = icon,
            shapes = a.typed("shapes", FilledTonalToggleButtonDefaults.shapesFor(size)),
            colors = a.typed("colors", FilledTonalToggleButtonDefaults.colors()),
            elevation = a.nullable("elevation", FilledTonalToggleButtonDefaults.elevation()),
            border = a.nullable<BorderStroke>("border", null),
            contentPadding = a.typed<PaddingValues>(
                "contentPadding",
                FilledTonalToggleButtonDefaults.contentPaddingFor(size, hasStartIcon = icon != null),
            ),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
    composable("OutlinedToggleButton" + TOGGLE_BUTTON_PARAMS) { a ->
        val content = a.scopedContent<RowScope>()
        val onCheckedChange = a.action1("onCheckedChange")
        val checked = a.boolean("checked", false)
        val enabled = a.boolean("enabled", true)
        val size = a.typed("buttonSize", OutlinedToggleButtonDefaults.size)
        val icon = a.contentOrNull("icon")
        OutlinedToggleButton(
            checked = checked,
            onCheckedChange = { isChecked: Boolean -> onCheckedChange(isChecked) },
            modifier = a.modifier(),
            buttonSize = size,
            enabled = enabled,
            icon = icon,
            shapes = a.typed("shapes", OutlinedToggleButtonDefaults.shapesFor(size)),
            colors = a.typed("colors", OutlinedToggleButtonDefaults.colors()),
            elevation = a.nullable<ToggleButtonElevation>("elevation", null),
            border = a.nullable("border", OutlinedToggleButtonDefaults.border(enabled, checked)),
            contentPadding = a.typed<PaddingValues>(
                "contentPadding",
                OutlinedToggleButtonDefaults.contentPaddingFor(size, hasStartIcon = icon != null),
            ),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
    value("ToggleButtonDefaults", ToggleButtonDefaults)
    composableMember<ToggleButtonDefaults>(
        "colors(containerColor, contentColor, disabledContainerColor, disabledContentColor, checkedContainerColor, checkedContentColor)",
    ) { _, a ->
        ToggleButtonDefaults.colors(
            containerColor = a.color("containerColor"),
            contentColor = a.color("contentColor"),
            disabledContainerColor = a.color("disabledContainerColor"),
            disabledContentColor = a.color("disabledContentColor"),
            checkedContainerColor = a.color("checkedContainerColor"),
            checkedContentColor = a.color("checkedContentColor"),
        )
    }
    composableMember<ToggleButtonDefaults>("shapesFor(buttonSize)") { _, a ->
        ToggleButtonDefaults.shapesFor(a.typed("buttonSize", ToggleButtonDefaults.size))
    }
    value("ToggleButtonSize", ToggleButtonSize.Companion)
    constants<ToggleButtonSize.Companion>(
        "ExtraSmall" to ToggleButtonSize.ExtraSmall,
        "Small" to ToggleButtonSize.Small,
        "Medium" to ToggleButtonSize.Medium,
        "Large" to ToggleButtonSize.Large,
        "ExtraLarge" to ToggleButtonSize.ExtraLarge,
    )
}

private fun Registry.buttonGroups() {
    composable("ButtonGroup(overflowIndicator, modifier, expandedRatio, horizontalArrangement, verticalAlignment, content)") { a ->
        val overflowIndicator = a.content1("overflowIndicator")
        val content = a.scopedAction<ButtonGroupScope>()
        ButtonGroup(
            overflowIndicator = { menuState -> overflowIndicator(menuState) },
            modifier = a.modifier(),
            expandedRatio = a.float("expandedRatio", ButtonGroupDefaults.ExpandedRatio),
            horizontalArrangement = a.typed<Arrangement.Horizontal>("horizontalArrangement", ButtonGroupDefaults.HorizontalArrangement),
            verticalAlignment = a.typed<Alignment.Vertical>("verticalAlignment", Alignment.Top),
            content = content,
        )
    }
    member<ButtonGroupScope>("clickableItem(onClick, label, icon, weight, enabled)") { scope, a ->
        scope.clickableItem(
            onClick = a.action("onClick"),
            label = a.string("label"),
            icon = a.contentOrNull("icon"),
            weight = a.float("weight", Float.NaN),
            enabled = a.boolean("enabled", true),
        )
    }
    member<ButtonGroupScope>("toggleableItem(checked, label, onCheckedChange, icon, weight, enabled)") { scope, a ->
        val onCheckedChange = a.action1("onCheckedChange")
        scope.toggleableItem(
            checked = a.boolean("checked", false),
            label = a.string("label"),
            onCheckedChange = { checked: Boolean -> onCheckedChange(checked) },
            icon = a.contentOrNull("icon"),
            weight = a.float("weight", Float.NaN),
            enabled = a.boolean("enabled", true),
        )
    }
    member<ButtonGroupScope>("customItem(buttonGroupContent, menuContent)") { scope, a ->
        val menuContent = a.content1("menuContent")
        scope.customItem(
            buttonGroupContent = a.content("buttonGroupContent"),
            menuContent = { menuState -> menuContent(menuState) },
        )
    }
    type<ButtonGroupMenuState>("ButtonGroupMenuState")
    function("ButtonGroupMenuState(initialIsShowing)") { a -> ButtonGroupMenuState(a.boolean("initialIsShowing", false)) }
    properties<ButtonGroupMenuState>("isShowing" to { it.isShowing })
    member<ButtonGroupMenuState>("show()") { state, _ -> state.show() }
    member<ButtonGroupMenuState>("dismiss()") { state, _ -> state.dismiss() }
    value("ButtonGroupDefaults", ButtonGroupDefaults)
    constants<ButtonGroupDefaults>(
        "ConnectedSpaceBetween" to ButtonGroupDefaults.ConnectedSpaceBetween,
        "ExpandedRatio" to ButtonGroupDefaults.ExpandedRatio,
        "HorizontalArrangement" to ButtonGroupDefaults.HorizontalArrangement,
    )
    composableMember<ButtonGroupDefaults>("OverflowIndicator(menuState, modifier, enabled, shape, colors, interactionSource)") { _, a ->
        ButtonGroupDefaults.OverflowIndicator(
            menuState = a.typedOrNull<ButtonGroupMenuState>("menuState") ?: remember { ButtonGroupMenuState() },
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            shape = a.typed<Shape>("shape", IconButtonDefaults.filledShape),
            colors = a.typed("colors", IconButtonDefaults.filledIconButtonColors()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        )
    }
    composableMember<ButtonGroupDefaults>("connectedLeadingButtonShapes(shape, pressedShape, checkedShape)") { _, a ->
        ButtonGroupDefaults.connectedLeadingButtonShapes().copy(
            shape = a.typedOrNull<Shape>("shape"),
            pressedShape = a.typedOrNull<Shape>("pressedShape"),
            checkedShape = a.typedOrNull<Shape>("checkedShape"),
        )
    }
    composableMember<ButtonGroupDefaults>("connectedMiddleButtonShapes(shape, pressedShape, checkedShape)") { _, a ->
        ButtonGroupDefaults.connectedMiddleButtonShapes().copy(
            shape = a.typedOrNull<Shape>("shape"),
            pressedShape = a.typedOrNull<Shape>("pressedShape"),
            checkedShape = a.typedOrNull<Shape>("checkedShape"),
        )
    }
    composableMember<ButtonGroupDefaults>("connectedTrailingButtonShapes(shape, pressedShape, checkedShape)") { _, a ->
        ButtonGroupDefaults.connectedTrailingButtonShapes().copy(
            shape = a.typedOrNull<Shape>("shape"),
            pressedShape = a.typedOrNull<Shape>("pressedShape"),
            checkedShape = a.typedOrNull<Shape>("checkedShape"),
        )
    }
}

private fun Registry.expressiveFabs() {
    composable("FloatingActionButtonMenu(expanded, button, modifier, horizontalAlignment, content)") { a ->
        val content = a.scopedContent<FloatingActionButtonMenuScope>()
        FloatingActionButtonMenu(
            expanded = a.boolean("expanded", false),
            button = a.content("button"),
            modifier = a.modifier(),
            horizontalAlignment = a.typed<Alignment.Horizontal>("horizontalAlignment", Alignment.End),
        ) { content() }
    }
    composable("FloatingActionButtonMenuItem(onClick, text, icon, modifier, containerColor, contentColor)") { a ->
        val scope = a.receiver<FloatingActionButtonMenuScope>()
        if (scope == null) {
            ErrorBox("FloatingActionButtonMenuItem must be inside FloatingActionButtonMenu")
        } else {
            val containerColor = a.color("containerColor", MaterialTheme.colorScheme.primaryContainer)
            with(scope) {
                FloatingActionButtonMenuItem(
                    onClick = a.action("onClick"),
                    text = a.content("text"),
                    icon = a.content("icon"),
                    modifier = a.modifier(),
                    containerColor = containerColor,
                    contentColor = a.color("contentColor", contentColorFor(containerColor)),
                )
            }
        }
    }
    composable(
        "ToggleFloatingActionButton(checked, onCheckedChange, modifier, containerColor, contentAlignment, containerSize, " +
            "containerCornerRadius, content)",
    ) { a ->
        val content = a.scopedContent<ToggleFloatingActionButtonScope>()
        val onCheckedChange = a.action1("onCheckedChange")
        ToggleFloatingActionButton(
            checked = a.boolean("checked", false),
            onCheckedChange = { checked: Boolean -> onCheckedChange(checked) },
            modifier = a.modifier(),
            containerColor = a.fractionFunction("containerColor", ToggleFloatingActionButtonDefaults.containerColor()),
            contentAlignment = a.typed<Alignment>("contentAlignment", Alignment.TopEnd),
            containerSize = a.fractionFunction("containerSize", ToggleFloatingActionButtonDefaults.containerSize()),
            containerCornerRadius = a.fractionFunction(
                "containerCornerRadius",
                ToggleFloatingActionButtonDefaults.containerCornerRadius(),
            ),
        ) { content() }
    }
    properties<ToggleFloatingActionButtonScope>("checkedProgress" to { it.checkedProgress })
    value("ToggleFloatingActionButtonDefaults", ToggleFloatingActionButtonDefaults)
    composableMember<Modifier>("animateIcon(checkedProgress, color, size)") { modifier, a ->
        val checkedProgress = a.calculation("checkedProgress")
        modifier.animateIcon(
            checkedProgress = { (checkedProgress() as? Number)?.toFloat() ?: 0f },
            color = a.fractionFunction("color", ToggleFloatingActionButtonDefaults.iconColor()),
            size = a.fractionFunction("size", ToggleFloatingActionButtonDefaults.iconSize()),
        )
    }

    // The content overloads come first: a call with `text` and `icon` doesn't fit them.
    composable("MediumExtendedFloatingActionButton(onClick, modifier, shape, containerColor, contentColor, elevation, interactionSource, content)") { a ->
        val content = a.scopedContent<RowScope>()
        val containerColor = a.color("containerColor", FloatingActionButtonDefaults.containerColor)
        MediumExtendedFloatingActionButton(
            onClick = a.action("onClick"),
            modifier = a.modifier(),
            shape = a.typed<Shape>("shape", FloatingActionButtonDefaults.mediumExtendedFabShape),
            containerColor = containerColor,
            contentColor = a.color("contentColor", contentColorFor(containerColor)),
            elevation = a.typed("elevation", FloatingActionButtonDefaults.elevation()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
    composable("MediumExtendedFloatingActionButton(text, icon, onClick, modifier, expanded, shape, containerColor, contentColor, elevation, interactionSource)") { a ->
        val containerColor = a.color("containerColor", FloatingActionButtonDefaults.containerColor)
        MediumExtendedFloatingActionButton(
            text = a.content("text"),
            icon = a.content("icon"),
            onClick = a.action("onClick"),
            modifier = a.modifier(),
            expanded = a.boolean("expanded", true),
            shape = a.typed<Shape>("shape", FloatingActionButtonDefaults.mediumExtendedFabShape),
            containerColor = containerColor,
            contentColor = a.color("contentColor", contentColorFor(containerColor)),
            elevation = a.typed("elevation", FloatingActionButtonDefaults.elevation()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        )
    }
    composable("LargeExtendedFloatingActionButton(onClick, modifier, shape, containerColor, contentColor, elevation, interactionSource, content)") { a ->
        val content = a.scopedContent<RowScope>()
        val containerColor = a.color("containerColor", FloatingActionButtonDefaults.containerColor)
        LargeExtendedFloatingActionButton(
            onClick = a.action("onClick"),
            modifier = a.modifier(),
            shape = a.typed<Shape>("shape", FloatingActionButtonDefaults.largeExtendedFabShape),
            containerColor = containerColor,
            contentColor = a.color("contentColor", contentColorFor(containerColor)),
            elevation = a.typed("elevation", FloatingActionButtonDefaults.elevation()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
    composable("LargeExtendedFloatingActionButton(text, icon, onClick, modifier, expanded, shape, containerColor, contentColor, elevation, interactionSource)") { a ->
        val containerColor = a.color("containerColor", FloatingActionButtonDefaults.containerColor)
        LargeExtendedFloatingActionButton(
            text = a.content("text"),
            icon = a.content("icon"),
            onClick = a.action("onClick"),
            modifier = a.modifier(),
            expanded = a.boolean("expanded", true),
            shape = a.typed<Shape>("shape", FloatingActionButtonDefaults.largeExtendedFabShape),
            containerColor = containerColor,
            contentColor = a.color("contentColor", contentColorFor(containerColor)),
            elevation = a.typed("elevation", FloatingActionButtonDefaults.elevation()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        )
    }
}

private fun Registry.loadingIndicators() {
    // A modifier as the first argument means the indeterminate overload, `LoadingIndicator(Modifier…)`.
    composable("LoadingIndicator(progress, modifier, color, polygons)") { a ->
        val first = a["progress"] as? Modifier
        val progress = if (first != null) null else progressOf(a)
        val modifier = first ?: a.modifier()
        val color = a.color("color", LoadingIndicatorDefaults.indicatorColor)
        val polygons = a.polygons()
        if (progress == null) {
            LoadingIndicator(modifier = modifier, color = color, polygons = polygons ?: LoadingIndicatorDefaults.IndeterminateIndicatorPolygons)
        } else {
            LoadingIndicator(
                progress = progress,
                modifier = modifier,
                color = color,
                polygons = polygons ?: LoadingIndicatorDefaults.DeterminateIndicatorPolygons,
            )
        }
    }
    composable("ContainedLoadingIndicator(progress, modifier, containerColor, indicatorColor, containerShape, polygons)") { a ->
        val first = a["progress"] as? Modifier
        val progress = if (first != null) null else progressOf(a)
        val modifier = first ?: a.modifier()
        val containerColor = a.color("containerColor", LoadingIndicatorDefaults.containedContainerColor)
        val indicatorColor = a.color("indicatorColor", LoadingIndicatorDefaults.containedIndicatorColor)
        val containerShape = a.typed<Shape>("containerShape", LoadingIndicatorDefaults.containerShape)
        val polygons = a.polygons()
        if (progress == null) {
            ContainedLoadingIndicator(
                modifier = modifier,
                containerColor = containerColor,
                indicatorColor = indicatorColor,
                containerShape = containerShape,
                polygons = polygons ?: LoadingIndicatorDefaults.IndeterminateIndicatorPolygons,
            )
        } else {
            ContainedLoadingIndicator(
                progress = progress,
                modifier = modifier,
                containerColor = containerColor,
                indicatorColor = indicatorColor,
                containerShape = containerShape,
                polygons = polygons ?: LoadingIndicatorDefaults.DeterminateIndicatorPolygons,
            )
        }
    }
}

private fun Registry.floatingToolbars() {
    // The overloads without a FAB come first: a call with `floatingActionButton` doesn't fit them.
    composable(
        "HorizontalFloatingToolbar(expanded, modifier: Modifier, colors, contentPadding, scrollBehavior, shape, " +
            "leadingContent, trailingContent, expandedShadowElevation, collapsedShadowElevation, content)",
    ) { a ->
        val content = a.scopedContent<RowScope>()
        HorizontalFloatingToolbar(
            expanded = a.boolean("expanded", true),
            modifier = a.modifier(),
            colors = a.typed("colors", FloatingToolbarDefaults.standardFloatingToolbarColors()),
            contentPadding = a.typed<PaddingValues>("contentPadding", FloatingToolbarDefaults.ContentPadding),
            scrollBehavior = a.typedOrNull<FloatingToolbarScrollBehavior>("scrollBehavior"),
            shape = a.typed<Shape>("shape", FloatingToolbarDefaults.ContainerShape),
            leadingContent = a.scopedContentOrNull<RowScope>("leadingContent"),
            trailingContent = a.scopedContentOrNull<RowScope>("trailingContent"),
            expandedShadowElevation = a.dp("expandedShadowElevation", FloatingToolbarDefaults.ContainerExpandedElevation),
            collapsedShadowElevation = a.dp("collapsedShadowElevation", FloatingToolbarDefaults.ContainerCollapsedElevation),
        ) { content() }
    }
    composable(
        "HorizontalFloatingToolbar(expanded, floatingActionButton, modifier, colors, contentPadding, scrollBehavior, shape, " +
            "floatingActionButtonPosition, animationSpec, expandedShadowElevation, collapsedShadowElevation, content)",
    ) { a ->
        val content = a.scopedContent<RowScope>()
        HorizontalFloatingToolbar(
            expanded = a.boolean("expanded", true),
            floatingActionButton = a.content("floatingActionButton"),
            modifier = a.modifier(),
            colors = a.typed("colors", FloatingToolbarDefaults.standardFloatingToolbarColors()),
            contentPadding = a.typed<PaddingValues>("contentPadding", FloatingToolbarDefaults.ContentPadding),
            scrollBehavior = a.typedOrNull<FloatingToolbarScrollBehavior>("scrollBehavior"),
            shape = a.typed<Shape>("shape", FloatingToolbarDefaults.ContainerShape),
            floatingActionButtonPosition = a.typed(
                "floatingActionButtonPosition",
                FloatingToolbarHorizontalFabPosition.End,
            ),
            animationSpec = a.typed<FiniteAnimationSpec<Float>>("animationSpec", FloatingToolbarDefaults.animationSpec()),
            expandedShadowElevation = a.dp(
                "expandedShadowElevation",
                FloatingToolbarDefaults.ContainerExpandedElevationWithFab,
            ),
            collapsedShadowElevation = a.dp(
                "collapsedShadowElevation",
                FloatingToolbarDefaults.ContainerCollapsedElevationWithFab,
            ),
        ) { content() }
    }
    composable(
        "VerticalFloatingToolbar(expanded, modifier: Modifier, colors, contentPadding, scrollBehavior, shape, " +
            "leadingContent, trailingContent, expandedShadowElevation, collapsedShadowElevation, content)",
    ) { a ->
        val content = a.scopedContent<ColumnScope>()
        VerticalFloatingToolbar(
            expanded = a.boolean("expanded", true),
            modifier = a.modifier(),
            colors = a.typed("colors", FloatingToolbarDefaults.standardFloatingToolbarColors()),
            contentPadding = a.typed<PaddingValues>("contentPadding", FloatingToolbarDefaults.ContentPadding),
            scrollBehavior = a.typedOrNull<FloatingToolbarScrollBehavior>("scrollBehavior"),
            shape = a.typed<Shape>("shape", FloatingToolbarDefaults.ContainerShape),
            leadingContent = a.scopedContentOrNull<ColumnScope>("leadingContent"),
            trailingContent = a.scopedContentOrNull<ColumnScope>("trailingContent"),
            expandedShadowElevation = a.dp("expandedShadowElevation", FloatingToolbarDefaults.ContainerExpandedElevation),
            collapsedShadowElevation = a.dp("collapsedShadowElevation", FloatingToolbarDefaults.ContainerCollapsedElevation),
        ) { content() }
    }
    composable(
        "VerticalFloatingToolbar(expanded, floatingActionButton, modifier, colors, contentPadding, scrollBehavior, shape, " +
            "floatingActionButtonPosition, animationSpec, expandedShadowElevation, collapsedShadowElevation, content)",
    ) { a ->
        val content = a.scopedContent<ColumnScope>()
        VerticalFloatingToolbar(
            expanded = a.boolean("expanded", true),
            floatingActionButton = a.content("floatingActionButton"),
            modifier = a.modifier(),
            colors = a.typed("colors", FloatingToolbarDefaults.standardFloatingToolbarColors()),
            contentPadding = a.typed<PaddingValues>("contentPadding", FloatingToolbarDefaults.ContentPadding),
            scrollBehavior = a.typedOrNull<FloatingToolbarScrollBehavior>("scrollBehavior"),
            shape = a.typed<Shape>("shape", FloatingToolbarDefaults.ContainerShape),
            floatingActionButtonPosition = a.typed(
                "floatingActionButtonPosition",
                FloatingToolbarVerticalFabPosition.Bottom,
            ),
            animationSpec = a.typed<FiniteAnimationSpec<Float>>("animationSpec", FloatingToolbarDefaults.animationSpec()),
            expandedShadowElevation = a.dp(
                "expandedShadowElevation",
                FloatingToolbarDefaults.ContainerExpandedElevationWithFab,
            ),
            collapsedShadowElevation = a.dp(
                "collapsedShadowElevation",
                FloatingToolbarDefaults.ContainerCollapsedElevationWithFab,
            ),
        ) { content() }
    }
    value("FloatingToolbarHorizontalFabPosition", FloatingToolbarHorizontalFabPosition.Companion)
    constants<FloatingToolbarHorizontalFabPosition.Companion>(
        "Start" to FloatingToolbarHorizontalFabPosition.Start,
        "End" to FloatingToolbarHorizontalFabPosition.End,
    )
    value("FloatingToolbarVerticalFabPosition", FloatingToolbarVerticalFabPosition.Companion)
    constants<FloatingToolbarVerticalFabPosition.Companion>(
        "Top" to FloatingToolbarVerticalFabPosition.Top,
        "Bottom" to FloatingToolbarVerticalFabPosition.Bottom,
    )
    value("FloatingToolbarDefaults", FloatingToolbarDefaults)
    constants<FloatingToolbarDefaults>(
        "ContentPadding" to FloatingToolbarDefaults.ContentPadding,
        "ScreenOffset" to FloatingToolbarDefaults.ScreenOffset,
    )
    composableMember<FloatingToolbarDefaults>("ContainerShape") { _, _ -> FloatingToolbarDefaults.ContainerShape }
    composableMember<FloatingToolbarDefaults>(
        "standardFloatingToolbarColors(toolbarContainerColor, toolbarContentColor, fabContainerColor, fabContentColor)",
    ) { _, a ->
        FloatingToolbarDefaults.standardFloatingToolbarColors(
            toolbarContainerColor = a.color("toolbarContainerColor"),
            toolbarContentColor = a.color("toolbarContentColor"),
            fabContainerColor = a.color("fabContainerColor"),
            fabContentColor = a.color("fabContentColor"),
        )
    }
    composableMember<FloatingToolbarDefaults>(
        "vibrantFloatingToolbarColors(toolbarContainerColor, toolbarContentColor, fabContainerColor, fabContentColor)",
    ) { _, a ->
        FloatingToolbarDefaults.vibrantFloatingToolbarColors(
            toolbarContainerColor = a.color("toolbarContainerColor"),
            toolbarContentColor = a.color("toolbarContentColor"),
            fabContainerColor = a.color("fabContainerColor"),
            fabContentColor = a.color("fabContentColor"),
        )
    }
    composableMember<FloatingToolbarDefaults>("StandardFloatingActionButton(onClick, modifier, shape, containerColor, contentColor, interactionSource, content)") { _, a ->
        val content = a.content()
        val colors = FloatingToolbarDefaults.standardFloatingToolbarColors()
        FloatingToolbarDefaults.StandardFloatingActionButton(
            onClick = a.action("onClick"),
            modifier = a.modifier(),
            shape = a.typed<Shape>("shape", FloatingActionButtonDefaults.shape),
            containerColor = a.color("containerColor", colors.fabContainerColor),
            contentColor = a.color("contentColor", colors.fabContentColor),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
    composableMember<FloatingToolbarDefaults>("VibrantFloatingActionButton(onClick, modifier, shape, containerColor, contentColor, interactionSource, content)") { _, a ->
        val content = a.content()
        val colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors()
        FloatingToolbarDefaults.VibrantFloatingActionButton(
            onClick = a.action("onClick"),
            modifier = a.modifier(),
            shape = a.typed<Shape>("shape", FloatingActionButtonDefaults.shape),
            containerColor = a.color("containerColor", colors.fabContainerColor),
            contentColor = a.color("contentColor", colors.fabContentColor),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
}

private fun Registry.expressiveAppBars() {
    composable(
        "FlexibleBottomAppBar(modifier, containerColor, contentColor, contentPadding, horizontalArrangement, expandedHeight, " +
            "windowInsets, scrollBehavior, content)",
    ) { a ->
        val content = a.scopedContent<RowScope>()
        val containerColor = a.color("containerColor", BottomAppBarDefaults.containerColor)
        FlexibleBottomAppBar(
            modifier = a.modifier(),
            containerColor = containerColor,
            contentColor = a.color("contentColor", contentColorFor(containerColor)),
            contentPadding = a.typed<PaddingValues>("contentPadding", BottomAppBarDefaults.FlexibleContentPadding),
            horizontalArrangement = a.typed<Arrangement.Horizontal>(
                "horizontalArrangement",
                BottomAppBarDefaults.FlexibleHorizontalArrangement,
            ),
            expandedHeight = a.dp("expandedHeight", BottomAppBarDefaults.FlexibleBottomAppBarHeight),
            windowInsets = a.typed("windowInsets", BottomAppBarDefaults.windowInsets),
            scrollBehavior = a.typedOrNull<BottomAppBarScrollBehavior>("scrollBehavior"),
        ) { content() }
    }
    composable(
        "TwoRowsTopAppBar(title, modifier, subtitle, navigationIcon, actions, titleHorizontalAlignment, collapsedHeight, " +
            "expandedHeight, windowInsets, colors, scrollBehavior)",
    ) { a ->
        val title = a.content1("title")
        val subtitle = a.content1("subtitle")
        val subtitleSlot: (@Composable (Boolean) -> Unit)? =
            if (a.lambda("subtitle") == null) null else { expanded -> subtitle(expanded) }
        val actions = a.scopedContent<RowScope>("actions")
        TwoRowsTopAppBar(
            title = { expanded -> title(expanded) },
            modifier = a.modifier(),
            subtitle = subtitleSlot,
            navigationIcon = a.content("navigationIcon"),
            actions = { actions() },
            titleHorizontalAlignment = a.typed<Alignment.Horizontal>("titleHorizontalAlignment", Alignment.Start),
            collapsedHeight = a.dp("collapsedHeight", Dp.Unspecified),
            expandedHeight = a.dp("expandedHeight", Dp.Unspecified),
            windowInsets = a.typed("windowInsets", TopAppBarDefaults.windowInsets),
            colors = a.typed("colors", TopAppBarDefaults.topAppBarColors()),
            scrollBehavior = a.typedOrNull<TopAppBarScrollBehavior>("scrollBehavior"),
        )
    }
}

/**
 * A `(Float) -> T` parameter, e.g. ToggleFloatingActionButton's `containerSize`: the passed lambda, called with the
 * checked progress, or [default] when none was passed or it returns another type.
 */
private inline fun <reified T> Args.fractionFunction(name: String, noinline default: (Float) -> T): (Float) -> T {
    if (lambda(name) == null) return default
    val function = function1(name)
    return { fraction -> function(fraction) as? T ?: default(fraction) }
}

/** A loading indicator's `polygons`, or null to use Material's for the indicator's kind. */
private fun Args.polygons(): List<RoundedPolygon>? = typedOrNull<List<*>>("polygons")?.filterIsInstance<RoundedPolygon>()?.takeIf { it.isNotEmpty() }
