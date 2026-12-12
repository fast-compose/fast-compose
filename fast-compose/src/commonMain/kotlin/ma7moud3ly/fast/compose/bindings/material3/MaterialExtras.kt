@file:OptIn(ExperimentalMaterial3Api::class)

package ma7moud3ly.fast.compose.bindings.material3

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailDefaults
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import ma7moud3ly.fast.compose.interpreter.ErrorBox
import ma7moud3ly.fast.compose.interpreter.Registry

/** Material menus, bottom sheets, snack bars, navigation drawer and rail, and Material composition locals. */
internal fun Registry.materialExtras() {
    menus()
    sheets()
    snackbars()
    drawers()
    value("LocalContentColor", LocalContentColor)
    value("LocalTextStyle", LocalTextStyle)
}

private fun Registry.menus() {
    composable(
        "DropdownMenu(expanded, onDismissRequest, modifier, offset, scrollState, properties, shape, containerColor, tonalElevation, " +
            "shadowElevation, border, content)",
    ) { a ->
        val content = a.scopedContent<ColumnScope>()
        DropdownMenu(
            expanded = a.boolean("expanded", false),
            onDismissRequest = a.action("onDismissRequest"),
            modifier = a.modifier(),
            offset = a.typed("offset", DpOffset(0.dp, 0.dp)),
            scrollState = a.typed("scrollState", rememberScrollState()),
            properties = a.typed("properties", PopupProperties(focusable = true)),
            shape = a.typed<Shape>("shape", MenuDefaults.shape),
            containerColor = a.color("containerColor", MenuDefaults.containerColor),
            tonalElevation = a.dp("tonalElevation", MenuDefaults.TonalElevation),
            shadowElevation = a.dp("shadowElevation", MenuDefaults.ShadowElevation),
            border = a.typedOrNull<BorderStroke>("border"),
        ) { content() }
    }
    composable("DropdownMenuItem(text, onClick, modifier, leadingIcon, trailingIcon, enabled, colors, contentPadding, interactionSource)") { a ->
        DropdownMenuItem(
            text = a.content("text"),
            onClick = a.action("onClick"),
            modifier = a.modifier(),
            leadingIcon = a.contentOrNull("leadingIcon"),
            trailingIcon = a.contentOrNull("trailingIcon"),
            enabled = a.boolean("enabled", true),
            colors = a.typed("colors", MenuDefaults.itemColors()),
            contentPadding = a.typed<PaddingValues>("contentPadding", MenuDefaults.DropdownMenuItemContentPadding),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        )
    }
}

private fun Registry.sheets() {
    type<SheetState>("SheetState")
    // Deprecated in Material 3; still accepted for older code, and runs as rememberBottomSheetState.
    composable("rememberModalBottomSheetState(skipPartiallyExpanded, confirmValueChange)") { a ->
        a.warn("rememberModalBottomSheetState is deprecated; use rememberBottomSheetState(initialValue = SheetValue.Hidden)")
        val skipPartiallyExpanded = a.boolean("skipPartiallyExpanded", false)
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = if (skipPartiallyExpanded) {
                setOf(SheetValue.Hidden, SheetValue.Expanded)
            } else {
                setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded)
            },
            confirmValueChange = a.confirmSheetValue(),
        )
    }
    composable(
        "ModalBottomSheet(onDismissRequest, modifier, sheetState, sheetMaxWidth, sheetGesturesEnabled, shape, containerColor, " +
            "contentColor, tonalElevation, scrimColor, dragHandle, contentWindowInsets, properties, content)",
    ) { a ->
        val content = a.scopedContent<ColumnScope>()
        val containerColor = a.color("containerColor", BottomSheetDefaults.ContainerColor)
        val dragHandle: (@Composable () -> Unit)? =
            if (a.has("dragHandle")) a.contentOrNull("dragHandle") else ({ BottomSheetDefaults.DragHandle() })
        val insets = a.composableCalculation("contentWindowInsets")
        val passesInsets = a.has("contentWindowInsets")
        ModalBottomSheet(
            onDismissRequest = a.action("onDismissRequest"),
            modifier = a.modifier(),
            sheetState = a.typed("sheetState", rememberBottomSheetState(initialValue = SheetValue.Hidden)),
            sheetMaxWidth = a.dp("sheetMaxWidth", BottomSheetDefaults.SheetMaxWidth),
            sheetGesturesEnabled = a.boolean("sheetGesturesEnabled", true),
            shape = a.typed<Shape>("shape", BottomSheetDefaults.ExpandedShape),
            containerColor = containerColor,
            contentColor = a.color("contentColor", contentColorFor(containerColor)),
            tonalElevation = a.dp("tonalElevation", 0.dp),
            scrimColor = a.color("scrimColor", BottomSheetDefaults.ScrimColor),
            dragHandle = dragHandle,
            contentWindowInsets = {
                (if (passesInsets) insets() as? WindowInsets else null) ?: BottomSheetDefaults.modalWindowInsets
            },
            properties = a.typed("properties", ModalBottomSheetProperties()),
        ) { content() }
    }
    properties<SheetState>("isVisible" to { it.isVisible }, "currentValue" to { it.currentValue })
    suspendMember<SheetState>("show") { state, _ -> state.show() }
    suspendMember<SheetState>("hide") { state, _ -> state.hide() }
    suspendMember<SheetState>("expand") { state, _ -> state.expand() }
    suspendMember<SheetState>("partialExpand") { state, _ -> state.partialExpand() }
}

/** Markers for the enums `SnackbarDuration`, `SnackbarResult` and `DrawerValue`, which have no companion objects. */
private object SnackbarDurations
private object SnackbarResults
private object DrawerValues

private fun Registry.snackbars() {
    type<SnackbarHostState>("SnackbarHostState")
    function("SnackbarHostState") { _ -> SnackbarHostState() }
    composable("SnackbarHost(hostState, modifier, snackbar)") { a ->
        val state = a.typedOrNull<SnackbarHostState>("hostState")
        val snackbar = a.content1("snackbar")
        when {
            state == null -> ErrorBox("SnackbarHost needs a SnackbarHostState")
            a.has("snackbar") -> SnackbarHost(state, a.modifier()) { data -> snackbar(data) }
            else -> SnackbarHost(state, a.modifier())
        }
    }
    composable(
        "Snackbar(modifier, action, dismissAction, actionOnNewLine, shape, containerColor, contentColor, " +
            "actionContentColor, dismissActionContentColor, content)",
    ) { a ->
        val content = a.content()
        Snackbar(
            modifier = a.modifier(),
            action = a.contentOrNull("action"),
            dismissAction = a.contentOrNull("dismissAction"),
            actionOnNewLine = a.boolean("actionOnNewLine", false),
            shape = a.typed<Shape>("shape", SnackbarDefaults.shape),
            containerColor = a.color("containerColor", SnackbarDefaults.color),
            contentColor = a.color("contentColor", SnackbarDefaults.contentColor),
            actionContentColor = a.color("actionContentColor", SnackbarDefaults.actionContentColor),
            dismissActionContentColor = a.color("dismissActionContentColor", SnackbarDefaults.dismissActionContentColor),
        ) { content() }
    }
    suspendMember<SnackbarHostState>("showSnackbar(message, actionLabel, withDismissAction, duration)") { state, a ->
        val actionLabel = a.stringOrNull("actionLabel")
        state.showSnackbar(
            message = a.string("message"),
            actionLabel = actionLabel,
            withDismissAction = a.boolean("withDismissAction", false),
            duration = a.typed("duration", if (actionLabel == null) SnackbarDuration.Short else SnackbarDuration.Indefinite),
        )
    }
    value("SnackbarDuration", SnackbarDurations)
    constants<SnackbarDurations>(
        "Short" to SnackbarDuration.Short,
        "Long" to SnackbarDuration.Long,
        "Indefinite" to SnackbarDuration.Indefinite,
    )
    value("SnackbarResult", SnackbarResults)
    constants<SnackbarResults>("Dismissed" to SnackbarResult.Dismissed, "ActionPerformed" to SnackbarResult.ActionPerformed)
}

private fun Registry.drawers() {
    type<DrawerState>("DrawerState")
    value("DrawerValue", DrawerValues)
    constants<DrawerValues>("Closed" to DrawerValue.Closed, "Open" to DrawerValue.Open)
    composable("rememberDrawerState(initialValue, confirmStateChange)") { a ->
        val confirm = a.function1("confirmStateChange")
        val passes = a.has("confirmStateChange")
        rememberDrawerState(a.typed("initialValue", DrawerValue.Closed)) { value -> !passes || confirm(value) != false }
    }
    properties<DrawerState>("isOpen" to { it.isOpen }, "isClosed" to { it.isClosed }, "currentValue" to { it.currentValue })
    suspendMember<DrawerState>("open") { state, _ -> state.open() }
    suspendMember<DrawerState>("close") { state, _ -> state.close() }
    composable("ModalNavigationDrawer(drawerContent, modifier, drawerState, gesturesEnabled, scrimColor, content)") { a ->
        ModalNavigationDrawer(
            drawerContent = a.content("drawerContent"),
            modifier = a.modifier(),
            drawerState = a.typed("drawerState", rememberDrawerState(DrawerValue.Closed)),
            gesturesEnabled = a.boolean("gesturesEnabled", true),
            scrimColor = a.color("scrimColor", DrawerDefaults.scrimColor),
            content = a.content(),
        )
    }
    composable(
        "ModalDrawerSheet(modifier, drawerShape, drawerContainerColor, drawerContentColor, drawerTonalElevation, windowInsets, content)",
    ) { a ->
        val content = a.scopedContent<ColumnScope>()
        val containerColor = a.color("drawerContainerColor", DrawerDefaults.modalContainerColor)
        ModalDrawerSheet(
            modifier = a.modifier(),
            drawerShape = a.typed<Shape>("drawerShape", DrawerDefaults.shape),
            drawerContainerColor = containerColor,
            drawerContentColor = a.color("drawerContentColor", contentColorFor(containerColor)),
            drawerTonalElevation = a.dp("drawerTonalElevation", DrawerDefaults.ModalDrawerElevation),
            windowInsets = a.typed("windowInsets", DrawerDefaults.windowInsets),
        ) { content() }
    }
    composable(
        "ModalDrawerSheet(drawerState: DrawerState, modifier, drawerShape, drawerContainerColor, drawerContentColor, " +
            "drawerTonalElevation, windowInsets, content)",
    ) { a ->
        val content = a.scopedContent<ColumnScope>()
        val containerColor = a.color("drawerContainerColor", DrawerDefaults.modalContainerColor)
        ModalDrawerSheet(
            drawerState = a.typed("drawerState", rememberDrawerState(DrawerValue.Closed)),
            modifier = a.modifier(),
            drawerShape = a.typed<Shape>("drawerShape", DrawerDefaults.shape),
            drawerContainerColor = containerColor,
            drawerContentColor = a.color("drawerContentColor", contentColorFor(containerColor)),
            drawerTonalElevation = a.dp("drawerTonalElevation", DrawerDefaults.ModalDrawerElevation),
            windowInsets = a.typed("windowInsets", DrawerDefaults.windowInsets),
        ) { content() }
    }
    composable("NavigationDrawerItem(label, selected, onClick, modifier, icon, badge, shape, colors, interactionSource)") { a ->
        NavigationDrawerItem(
            label = a.content("label"),
            selected = a.boolean("selected", false),
            onClick = a.action("onClick"),
            modifier = a.modifier(),
            icon = a.contentOrNull("icon"),
            badge = a.contentOrNull("badge"),
            shape = a.typed<Shape>("shape", CircleShape),
            colors = a.typed("colors", NavigationDrawerItemDefaults.colors()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        )
    }
    composable("NavigationRail(modifier, containerColor, contentColor, header, windowInsets, content)") { a ->
        val content = a.scopedContent<ColumnScope>()
        val containerColor = a.color("containerColor", NavigationRailDefaults.ContainerColor)
        NavigationRail(
            modifier = a.modifier(),
            containerColor = containerColor,
            contentColor = a.color("contentColor", contentColorFor(containerColor)),
            header = a.scopedContentOrNull<ColumnScope>("header"),
            windowInsets = a.typed("windowInsets", NavigationRailDefaults.windowInsets),
        ) { content() }
    }
    composable("NavigationRailItem(selected, onClick, icon, modifier, enabled, label, alwaysShowLabel, colors, interactionSource)") { a ->
        NavigationRailItem(
            selected = a.boolean("selected", false),
            onClick = a.action("onClick"),
            icon = a.content("icon"),
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            label = a.contentOrNull("label"),
            alwaysShowLabel = a.boolean("alwaysShowLabel", true),
            colors = a.typed("colors", NavigationRailItemDefaults.colors()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        )
    }
}
