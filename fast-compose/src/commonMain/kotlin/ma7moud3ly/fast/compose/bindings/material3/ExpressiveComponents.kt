@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package ma7moud3ly.fast.compose.bindings.material3

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.TargetedFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AppBarColumn
import androidx.compose.material3.AppBarColumnScope
import androidx.compose.material3.AppBarMenuState
import androidx.compose.material3.AppBarOverflowIndicator
import androidx.compose.material3.AppBarRow
import androidx.compose.material3.AppBarRowScope
import androidx.compose.material3.AppBarScope
import androidx.compose.material3.AppBarWithSearch
import androidx.compose.material3.BottomSheet
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.DropdownMenuPopupPositionProvider
import androidx.compose.material3.ExpandedDockedSearchBarWithGap
import androidx.compose.material3.ExpandedFullScreenContainedSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButtonShapes
import androidx.compose.material3.Label
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.LeadingIconTab
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.MediumFloatingActionButton
import androidx.compose.material3.MenuAnchorPosition
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.MenuGroupShapes
import androidx.compose.material3.ModalWideNavigationRail
import androidx.compose.material3.OutlinedIconToggleButton
import androidx.compose.material3.Scrim
import androidx.compose.material3.ScrimDefaults
import androidx.compose.material3.ScrollField
import androidx.compose.material3.ScrollFieldDefaults
import androidx.compose.material3.ScrollFieldState
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarScrollBehavior
import androidx.compose.material3.SearchBarState
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SmallExtendedFloatingActionButton
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.TabIndicatorScope
import androidx.compose.material3.TabPosition
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.TimeScroll
import androidx.compose.material3.TooltipScope
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.VerticalDragHandle
import androidx.compose.material3.VerticalDragHandleDefaults
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailState
import androidx.compose.material3.carousel.CarouselDefaults
import androidx.compose.material3.carousel.CarouselItemScope
import androidx.compose.material3.carousel.CarouselState
import androidx.compose.material3.carousel.HorizontalCenteredHeroCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberScrollFieldState
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.PopupProperties
import ma7moud3ly.fast.compose.interpreter.Args
import ma7moud3ly.fast.compose.interpreter.Registry

/**
 * Material 3 expressive components: wavy progress indicators, flexible top app bars, `AppBarRow` and `AppBarColumn`
 * with their item DSL, `AppBarWithSearch` and the expanded search bars, `BottomSheet`, `ModalWideNavigationRail`,
 * `SegmentedListItem`, `DropdownMenuGroup` and `DropdownMenuPopup`, more FABs, icon toggle buttons and tabs,
 * `ScrollField`, `TimeScroll`, `Scrim`, `Label`, `SplitButtonLayout`, `VerticalDragHandle` and
 * `HorizontalCenteredHeroCarousel`.
 */
internal fun Registry.expressiveComponents() {
    wavyIndicators()
    flexibleAppBars()
    appBarRows()
    searchBars()
    sheetsAndRails()
    segmentedListItems()
    menus()
    buttonsAndTabs()
    fields()
    others()
}

private fun Registry.wavyIndicators() {
    value("WavyProgressIndicatorDefaults", WavyProgressIndicatorDefaults)
    // The indeterminate forms first: a typed modifier keeps a positional progress lambda out of them.
    composable("LinearWavyProgressIndicator(modifier: Modifier, color, trackColor, stroke, trackStroke, gapSize, amplitude, wavelength, waveSpeed)") { a ->
        val wavelength = a.dp("wavelength", WavyProgressIndicatorDefaults.LinearIndeterminateWavelength)
        LinearWavyProgressIndicator(
            modifier = a.modifier(),
            color = a.color("color", WavyProgressIndicatorDefaults.indicatorColor),
            trackColor = a.color("trackColor", WavyProgressIndicatorDefaults.trackColor),
            stroke = a.typed("stroke", WavyProgressIndicatorDefaults.linearIndicatorStroke),
            trackStroke = a.typed("trackStroke", WavyProgressIndicatorDefaults.linearTrackStroke),
            gapSize = a.dp("gapSize", WavyProgressIndicatorDefaults.LinearIndicatorTrackGapSize),
            amplitude = a.float("amplitude", 1f),
            wavelength = wavelength,
            waveSpeed = a.dp("waveSpeed", wavelength),
        )
    }
    composable("LinearWavyProgressIndicator(progress, modifier, color, trackColor, stroke, trackStroke, gapSize, stopSize, amplitude, wavelength, waveSpeed)") { a ->
        val wavelength = a.dp("wavelength", WavyProgressIndicatorDefaults.LinearDeterminateWavelength)
        LinearWavyProgressIndicator(
            progress = a.progress(),
            modifier = a.modifier(),
            color = a.color("color", WavyProgressIndicatorDefaults.indicatorColor),
            trackColor = a.color("trackColor", WavyProgressIndicatorDefaults.trackColor),
            stroke = a.typed("stroke", WavyProgressIndicatorDefaults.linearIndicatorStroke),
            trackStroke = a.typed("trackStroke", WavyProgressIndicatorDefaults.linearTrackStroke),
            gapSize = a.dp("gapSize", WavyProgressIndicatorDefaults.LinearIndicatorTrackGapSize),
            stopSize = a.dp("stopSize", WavyProgressIndicatorDefaults.LinearTrackStopIndicatorSize),
            amplitude = a.amplitude(),
            wavelength = wavelength,
            waveSpeed = a.dp("waveSpeed", wavelength),
        )
    }
    composable("CircularWavyProgressIndicator(modifier: Modifier, color, trackColor, stroke, trackStroke, gapSize, amplitude, wavelength, waveSpeed)") { a ->
        val wavelength = a.dp("wavelength", WavyProgressIndicatorDefaults.CircularWavelength)
        CircularWavyProgressIndicator(
            modifier = a.modifier(),
            color = a.color("color", WavyProgressIndicatorDefaults.indicatorColor),
            trackColor = a.color("trackColor", WavyProgressIndicatorDefaults.trackColor),
            stroke = a.typed("stroke", WavyProgressIndicatorDefaults.circularIndicatorStroke),
            trackStroke = a.typed("trackStroke", WavyProgressIndicatorDefaults.circularTrackStroke),
            gapSize = a.dp("gapSize", WavyProgressIndicatorDefaults.CircularIndicatorTrackGapSize),
            amplitude = a.float("amplitude", 1f),
            wavelength = wavelength,
            waveSpeed = a.dp("waveSpeed", wavelength),
        )
    }
    composable("CircularWavyProgressIndicator(progress, modifier, color, trackColor, stroke, trackStroke, gapSize, amplitude, wavelength, waveSpeed)") { a ->
        val wavelength = a.dp("wavelength", WavyProgressIndicatorDefaults.CircularWavelength)
        CircularWavyProgressIndicator(
            progress = a.progress(),
            modifier = a.modifier(),
            color = a.color("color", WavyProgressIndicatorDefaults.indicatorColor),
            trackColor = a.color("trackColor", WavyProgressIndicatorDefaults.trackColor),
            stroke = a.typed("stroke", WavyProgressIndicatorDefaults.circularIndicatorStroke),
            trackStroke = a.typed("trackStroke", WavyProgressIndicatorDefaults.circularTrackStroke),
            gapSize = a.dp("gapSize", WavyProgressIndicatorDefaults.CircularIndicatorTrackGapSize),
            amplitude = a.amplitude(),
            wavelength = wavelength,
            waveSpeed = a.dp("waveSpeed", wavelength),
        )
    }
}

/** The `progress: () -> Float` lambda of a determinate indicator. */
private fun Args.progress(): () -> Float {
    val progress = calculation("progress")
    return { (progress() as? Number)?.toFloat() ?: 0f }
}

/** The `amplitude: (progress: Float) -> Float` lambda of a determinate wavy indicator. */
private fun Args.amplitude(): (Float) -> Float {
    if (lambda("amplitude") == null) return WavyProgressIndicatorDefaults.indicatorAmplitude
    val amplitude = function1("amplitude")
    return { progress -> (amplitude(progress) as? Number)?.toFloat() ?: 0f }
}

private fun Registry.flexibleAppBars() {
    composable(
        "MediumFlexibleTopAppBar(title, modifier, subtitle, navigationIcon, actions, titleHorizontalAlignment, " +
            "collapsedHeight, expandedHeight, windowInsets, colors, scrollBehavior)",
    ) { a ->
        val subtitle = a.contentOrNull("subtitle")
        val actions = a.scopedContent<RowScope>("actions")
        MediumFlexibleTopAppBar(
            title = a.content("title"),
            modifier = a.modifier(),
            subtitle = subtitle,
            navigationIcon = a.content("navigationIcon"),
            actions = { actions() },
            titleHorizontalAlignment = a.typed<Alignment.Horizontal>("titleHorizontalAlignment", Alignment.Start),
            collapsedHeight = a.dp("collapsedHeight", TopAppBarDefaults.MediumAppBarCollapsedHeight),
            expandedHeight = a.dp(
                "expandedHeight",
                if (subtitle != null) {
                    TopAppBarDefaults.MediumFlexibleAppBarWithSubtitleExpandedHeight
                } else {
                    TopAppBarDefaults.MediumFlexibleAppBarWithoutSubtitleExpandedHeight
                },
            ),
            windowInsets = a.typed("windowInsets", TopAppBarDefaults.windowInsets),
            colors = a.typed("colors", TopAppBarDefaults.topAppBarColors()),
            scrollBehavior = a.typedOrNull<TopAppBarScrollBehavior>("scrollBehavior"),
        )
    }
    composable(
        "LargeFlexibleTopAppBar(title, modifier, subtitle, navigationIcon, actions, titleHorizontalAlignment, " +
            "collapsedHeight, expandedHeight, windowInsets, colors, scrollBehavior)",
    ) { a ->
        val subtitle = a.contentOrNull("subtitle")
        val actions = a.scopedContent<RowScope>("actions")
        LargeFlexibleTopAppBar(
            title = a.content("title"),
            modifier = a.modifier(),
            subtitle = subtitle,
            navigationIcon = a.content("navigationIcon"),
            actions = { actions() },
            titleHorizontalAlignment = a.typed<Alignment.Horizontal>("titleHorizontalAlignment", Alignment.Start),
            collapsedHeight = a.dp("collapsedHeight", TopAppBarDefaults.LargeAppBarCollapsedHeight),
            expandedHeight = a.dp(
                "expandedHeight",
                if (subtitle != null) {
                    TopAppBarDefaults.LargeFlexibleAppBarWithSubtitleExpandedHeight
                } else {
                    TopAppBarDefaults.LargeFlexibleAppBarWithoutSubtitleExpandedHeight
                },
            ),
            windowInsets = a.typed("windowInsets", TopAppBarDefaults.windowInsets),
            colors = a.typed("colors", TopAppBarDefaults.topAppBarColors()),
            scrollBehavior = a.typedOrNull<TopAppBarScrollBehavior>("scrollBehavior"),
        )
    }
}

/** `AppBarRow` and `AppBarColumn`, their item DSL, and the overflow menu state. */
private fun Registry.appBarRows() {
    type<AppBarMenuState>("AppBarMenuState")
    properties<AppBarMenuState>("isShowing" to { it.isShowing })
    member<AppBarMenuState>("show()") { state, _ -> state.show() }
    member<AppBarMenuState>("dismiss()") { state, _ -> state.dismiss() }
    composable("AppBarRow(modifier, overflowIndicator, maxItemCount, content)") { a ->
        AppBarRow(
            modifier = a.modifier(),
            overflowIndicator = a.overflowIndicator(),
            maxItemCount = a.int("maxItemCount", Int.MAX_VALUE),
            content = a.scopedAction<AppBarRowScope>(),
        )
    }
    composable("AppBarColumn(modifier, overflowIndicator, maxItemCount, content)") { a ->
        AppBarColumn(
            modifier = a.modifier(),
            overflowIndicator = a.overflowIndicator(),
            maxItemCount = a.int("maxItemCount", Int.MAX_VALUE),
            content = a.scopedAction<AppBarColumnScope>(),
        )
    }
    composable("AppBarOverflowIndicator(menuState, modifier, enabled, shape, colors, interactionSource)") { a ->
        AppBarOverflowIndicator(
            menuState = a.typedOrNull<AppBarMenuState>("menuState") ?: remember { AppBarMenuState() },
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            shape = a.typed<Shape>("shape", IconButtonDefaults.standardShape),
            colors = a.typed("colors", IconButtonDefaults.iconButtonColors()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        )
    }
    member<AppBarScope>("clickableItem(onClick, icon, label, enabled)") { scope, a ->
        scope.clickableItem(
            onClick = a.action("onClick"),
            icon = a.content("icon"),
            label = a.string("label"),
            enabled = a.boolean("enabled", true),
        )
    }
    member<AppBarScope>("toggleableItem(checked, onCheckedChange, icon, label, enabled)") { scope, a ->
        scope.toggleableItem(
            checked = a.boolean("checked", false),
            onCheckedChange = a.onCheckedChange(),
            icon = a.content("icon"),
            label = a.string("label"),
            enabled = a.boolean("enabled", true),
        )
    }
    member<AppBarScope>("customItem(appbarContent, menuContent)") { scope, a ->
        val menuContent = a.content1("menuContent")
        scope.customItem(appbarContent = a.content("appbarContent"), menuContent = { state -> menuContent(state) })
    }
}

/** An app bar's `overflowIndicator: @Composable (AppBarMenuState) -> Unit`, by default `AppBarOverflowIndicator`. */
private fun Args.overflowIndicator(): @Composable (AppBarMenuState) -> Unit {
    if (lambda("overflowIndicator") == null) return { menuState -> AppBarOverflowIndicator(menuState) }
    val indicator = content1("overflowIndicator")
    return { menuState -> indicator(menuState) }
}

private fun Args.onCheckedChange(): (Boolean) -> Unit {
    val onCheckedChange = action1("onCheckedChange")
    return { checked -> onCheckedChange(checked) }
}

/** A `@Composable () -> WindowInsets` parameter, or [default] when it was not passed. */
private fun Args.windowInsets(name: String, default: @Composable () -> WindowInsets): @Composable () -> WindowInsets {
    if (lambda(name) == null) return default
    val insets = composableCalculation(name)
    return { insets() as? WindowInsets ?: default() }
}

private fun Registry.searchBars() {
    composable(
        "AppBarWithSearch(state, inputField, modifier, navigationIcon, actions, shape, colors, tonalElevation, " +
            "shadowElevation, contentPadding, windowInsets, scrollBehavior)",
    ) { a ->
        AppBarWithSearch(
            state = a.typedOrNull<SearchBarState>("state") ?: rememberSearchBarState(),
            inputField = a.content("inputField"),
            modifier = a.modifier(),
            navigationIcon = a.contentOrNull("navigationIcon"),
            actions = a.scopedContentOrNull<RowScope>("actions"),
            shape = a.typed<Shape>("shape", SearchBarDefaults.inputFieldShape),
            colors = a.typed("colors", SearchBarDefaults.appBarWithSearchColors()),
            tonalElevation = a.dp("tonalElevation", SearchBarDefaults.TonalElevation),
            shadowElevation = a.dp("shadowElevation", SearchBarDefaults.ShadowElevation),
            contentPadding = a.typed<PaddingValues>("contentPadding", SearchBarDefaults.AppBarContentPadding),
            windowInsets = a.typed("windowInsets", SearchBarDefaults.windowInsets),
            scrollBehavior = a.typedOrNull<SearchBarScrollBehavior>("scrollBehavior"),
        )
    }
    composable(
        "ExpandedDockedSearchBarWithGap(state, inputField, modifier, shape, dropdownShape, dropdownGapSize, " +
            "dropdownScrimColor, colors, tonalElevation, shadowElevation, properties, content)",
    ) { a ->
        val content = a.scopedContent<ColumnScope>()
        ExpandedDockedSearchBarWithGap(
            state = a.typedOrNull<SearchBarState>("state") ?: rememberSearchBarState(),
            inputField = a.content("inputField"),
            modifier = a.modifier(),
            shape = a.typed<Shape>("shape", SearchBarDefaults.dockedShape),
            dropdownShape = a.typed<Shape>("dropdownShape", SearchBarDefaults.dockedDropdownShape),
            dropdownGapSize = a.dp("dropdownGapSize", SearchBarDefaults.dockedDropdownGapSize),
            dropdownScrimColor = a.color("dropdownScrimColor", SearchBarDefaults.dockedDropdownScrimColor),
            colors = a.typed("colors", SearchBarDefaults.colors()),
            tonalElevation = a.dp("tonalElevation", SearchBarDefaults.TonalElevation),
            shadowElevation = a.dp("shadowElevation", SearchBarDefaults.ShadowElevation),
            properties = a.typed("properties", PopupProperties(focusable = true, clippingEnabled = false)),
        ) { content() }
    }
    composable(
        "ExpandedFullScreenContainedSearchBar(state, inputField, modifier, collapsedShape, colors, tonalElevation, " +
            "shadowElevation, windowInsets, properties, content)",
    ) { a ->
        val content = a.scopedContent<ColumnScope>()
        val state = a.typedOrNull<SearchBarState>("state") ?: rememberSearchBarState()
        ExpandedFullScreenContainedSearchBar(
            state = state,
            inputField = a.content("inputField"),
            modifier = a.modifier(),
            collapsedShape = a.typed<Shape>("collapsedShape", SearchBarDefaults.inputFieldShape),
            colors = a.typed("colors", SearchBarDefaults.containedColors(state = state)),
            tonalElevation = a.dp("tonalElevation", SearchBarDefaults.TonalElevation),
            shadowElevation = a.dp("shadowElevation", SearchBarDefaults.ShadowElevation),
            windowInsets = a.windowInsets("windowInsets") { SearchBarDefaults.fullScreenWindowInsets },
            properties = a.typed("properties", DialogProperties()),
        ) { content() }
    }
}

private fun Registry.sheetsAndRails() {
    composable(
        "BottomSheet(modifier, state, onDismissRequest, maxWidth, gesturesEnabled, backHandlerEnabled, dragHandle, " +
            "contentWindowInsets, shape, containerColor, contentColor, tonalElevation, shadowElevation, content)",
    ) { a ->
        val content = a.scopedContent<ColumnScope>()
        val containerColor = a.color("containerColor", BottomSheetDefaults.ContainerColor)
        val dragHandle: (@Composable () -> Unit)? =
            if (a.has("dragHandle")) a.contentOrNull("dragHandle") else ({ BottomSheetDefaults.DragHandle() })
        BottomSheet(
            modifier = a.modifier(),
            state = a.typedOrNull<SheetState>("state") ?: rememberBottomSheetState(initialValue = SheetValue.Hidden),
            onDismissRequest = a.action("onDismissRequest"),
            maxWidth = a.dp("maxWidth", BottomSheetDefaults.SheetMaxWidth),
            gesturesEnabled = a.boolean("gesturesEnabled", true),
            backHandlerEnabled = a.boolean("backHandlerEnabled", true),
            dragHandle = dragHandle,
            contentWindowInsets = a.windowInsets("contentWindowInsets") { BottomSheetDefaults.standardWindowInsets },
            shape = a.typed<Shape>("shape", BottomSheetDefaults.ExpandedShape),
            containerColor = containerColor,
            contentColor = a.color("contentColor", contentColorFor(containerColor)),
            tonalElevation = a.dp("tonalElevation", BottomSheetDefaults.Elevation),
            shadowElevation = a.dp("shadowElevation", 0.dp),
        ) { content() }
    }
    value("VerticalDragHandleDefaults", VerticalDragHandleDefaults)
    composable("VerticalDragHandle(modifier, sizes, colors, shapes, interactionSource)") { a ->
        VerticalDragHandle(
            modifier = a.modifier(),
            sizes = a.typed("sizes", VerticalDragHandleDefaults.sizes()),
            colors = a.typed("colors", VerticalDragHandleDefaults.colors()),
            shapes = a.typed("shapes", VerticalDragHandleDefaults.shapes()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        )
    }
    composable(
        "ModalWideNavigationRail(modifier, state, hideOnCollapse, collapsedShape, expandedShape, colors, header, " +
            "expandedHeaderTopPadding, windowInsets, arrangement, expandedProperties, contentPadding, content)",
    ) { a ->
        val content = a.content()
        ModalWideNavigationRail(
            modifier = a.modifier(),
            state = a.typedOrNull<WideNavigationRailState>("state") ?: rememberWideNavigationRailState(),
            hideOnCollapse = a.boolean("hideOnCollapse", false),
            collapsedShape = a.typed<Shape>("collapsedShape", WideNavigationRailDefaults.modalCollapsedShape),
            expandedShape = a.typed<Shape>("expandedShape", WideNavigationRailDefaults.modalExpandedShape),
            colors = a.typed("colors", WideNavigationRailDefaults.colors()),
            header = a.contentOrNull("header"),
            expandedHeaderTopPadding = a.dp("expandedHeaderTopPadding", 0.dp),
            windowInsets = a.typed("windowInsets", WideNavigationRailDefaults.windowInsets),
            arrangement = a.typed<Arrangement.Vertical>("arrangement", WideNavigationRailDefaults.arrangement),
            expandedProperties = a.typed("expandedProperties", WideNavigationRailDefaults.ModalExpandedProperties),
            contentPadding = a.typed<PaddingValues>("contentPadding", WideNavigationRailDefaults.ContentPadding),
        ) { content() }
    }
}

private const val SEGMENTED_ITEM_PARAMS =
    "shapes, modifier, enabled, leadingContent, trailingContent, overlineContent, supportingContent, verticalAlignment"

private const val CLICKABLE_SEGMENTED_ITEM_PARAMS =
    ", onLongClick, onLongClickLabel, colors, elevation, contentPadding, interactionSource, content)"

/**
 * `SegmentedListItem` overloads, told apart by their parameter names. The plain one comes first, with a typed `shapes`
 * so a positional `onClick` skips it.
 */
private fun Registry.segmentedListItems() {
    type<ListItemShapes>("ListItemShapes")
    value("ListItemDefaults", ListItemDefaults)
    composableMember<ListItemDefaults>("segmentedShapes(index, count, defaultShapes)") { defaults, a ->
        defaults.segmentedShapes(
            index = a.int("index", 0),
            count = a.int("count", 1),
            defaultShapes = a.typedOrNull<ListItemShapes>("defaultShapes") ?: defaults.shapes(),
        )
    }
    composable(
        "SegmentedListItem(shapes: ListItemShapes, modifier, enabled, leadingContent, trailingContent, overlineContent, " +
            "supportingContent, verticalAlignment, colors, elevation, contentPadding, content)",
    ) { a ->
        SegmentedListItem(
            shapes = a.listItemShapes(),
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            leadingContent = a.contentOrNull("leadingContent"),
            trailingContent = a.contentOrNull("trailingContent"),
            overlineContent = a.contentOrNull("overlineContent"),
            supportingContent = a.contentOrNull("supportingContent"),
            verticalAlignment = a.typed<Alignment.Vertical>("verticalAlignment", ListItemDefaults.verticalAlignment()),
            colors = a.typed("colors", ListItemDefaults.segmentedColors()),
            elevation = a.typed("elevation", ListItemDefaults.elevation()),
            contentPadding = a.typed<PaddingValues>("contentPadding", ListItemDefaults.ContentPadding),
            content = a.content(),
        )
    }
    composable("SegmentedListItem(onClick, " + SEGMENTED_ITEM_PARAMS + CLICKABLE_SEGMENTED_ITEM_PARAMS) { a ->
        SegmentedListItem(
            onClick = a.action("onClick"),
            shapes = a.listItemShapes(),
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            leadingContent = a.contentOrNull("leadingContent"),
            trailingContent = a.contentOrNull("trailingContent"),
            overlineContent = a.contentOrNull("overlineContent"),
            supportingContent = a.contentOrNull("supportingContent"),
            verticalAlignment = a.typed<Alignment.Vertical>("verticalAlignment", ListItemDefaults.verticalAlignment()),
            onLongClick = a.actionOrNull("onLongClick"),
            onLongClickLabel = a.stringOrNull("onLongClickLabel"),
            colors = a.typed("colors", ListItemDefaults.segmentedColors()),
            elevation = a.typed("elevation", ListItemDefaults.elevation()),
            contentPadding = a.typed<PaddingValues>("contentPadding", ListItemDefaults.ContentPadding),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
            content = a.content(),
        )
    }
    composable("SegmentedListItem(selected, onClick, " + SEGMENTED_ITEM_PARAMS + CLICKABLE_SEGMENTED_ITEM_PARAMS) { a ->
        SegmentedListItem(
            selected = a.boolean("selected", false),
            onClick = a.action("onClick"),
            shapes = a.listItemShapes(),
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            leadingContent = a.contentOrNull("leadingContent"),
            trailingContent = a.contentOrNull("trailingContent"),
            overlineContent = a.contentOrNull("overlineContent"),
            supportingContent = a.contentOrNull("supportingContent"),
            verticalAlignment = a.typed<Alignment.Vertical>("verticalAlignment", ListItemDefaults.verticalAlignment()),
            onLongClick = a.actionOrNull("onLongClick"),
            onLongClickLabel = a.stringOrNull("onLongClickLabel"),
            colors = a.typed("colors", ListItemDefaults.segmentedColors()),
            elevation = a.typed("elevation", ListItemDefaults.elevation()),
            contentPadding = a.typed<PaddingValues>("contentPadding", ListItemDefaults.ContentPadding),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
            content = a.content(),
        )
    }
    composable("SegmentedListItem(checked, onCheckedChange, " + SEGMENTED_ITEM_PARAMS + CLICKABLE_SEGMENTED_ITEM_PARAMS) { a ->
        SegmentedListItem(
            checked = a.boolean("checked", false),
            onCheckedChange = a.onCheckedChange(),
            shapes = a.listItemShapes(),
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            leadingContent = a.contentOrNull("leadingContent"),
            trailingContent = a.contentOrNull("trailingContent"),
            overlineContent = a.contentOrNull("overlineContent"),
            supportingContent = a.contentOrNull("supportingContent"),
            verticalAlignment = a.typed<Alignment.Vertical>("verticalAlignment", ListItemDefaults.verticalAlignment()),
            onLongClick = a.actionOrNull("onLongClick"),
            onLongClickLabel = a.stringOrNull("onLongClickLabel"),
            colors = a.typed("colors", ListItemDefaults.segmentedColors()),
            elevation = a.typed("elevation", ListItemDefaults.elevation()),
            contentPadding = a.typed<PaddingValues>("contentPadding", ListItemDefaults.ContentPadding),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
            content = a.content(),
        )
    }
}

/** The required `shapes` of a segmented list item; a single item's shapes when it was not passed. */
@Composable
private fun Args.listItemShapes(): ListItemShapes =
    typedOrNull<ListItemShapes>("shapes") ?: ListItemDefaults.segmentedShapes(index = 0, count = 1)

private fun Registry.menus() {
    type<MenuGroupShapes>("MenuGroupShapes")
    composableMember<MenuDefaults>("groupShapes(shape, inactiveShape)") { defaults, a ->
        defaults.groupShapes(shape = a.typedOrNull<Shape>("shape"), inactiveShape = a.typedOrNull<Shape>("inactiveShape"))
    }
    composable(
        "DropdownMenuGroup(shapes, modifier, containerColor, tonalElevation, shadowElevation, border, contentPadding, " +
            "interactionSource, content)",
    ) { a ->
        val content = a.scopedContent<ColumnScope>()
        DropdownMenuGroup(
            shapes = a.typedOrNull<MenuGroupShapes>("shapes") ?: MenuDefaults.groupShapes(),
            modifier = a.modifier(),
            containerColor = a.color("containerColor", MenuDefaults.groupStandardContainerColor),
            tonalElevation = a.dp("tonalElevation", MenuDefaults.TonalElevation),
            shadowElevation = a.dp("shadowElevation", MenuDefaults.ShadowElevation),
            border = a.typedOrNull<BorderStroke>("border"),
            contentPadding = a.typed<PaddingValues>("contentPadding", MenuDefaults.DropdownMenuGroupContentPadding),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
    composable("DropdownMenuPopup(expanded, onDismissRequest, modifier, popupPositionProvider, properties, content)") { a ->
        val content = a.scopedContent<ColumnScope>()
        DropdownMenuPopup(
            expanded = a.boolean("expanded", false),
            onDismissRequest = a.action("onDismissRequest"),
            modifier = a.modifier(),
            popupPositionProvider = a.typedOrNull<DropdownMenuPopupPositionProvider>("popupPositionProvider")
                ?: MenuDefaults.rememberDropdownMenuPopupPositionProvider(MenuAnchorPosition.Below),
            properties = a.typed("properties", MenuDefaults.DefaultMenuProperties),
        ) { content() }
    }
}

/** FABs, icon toggle buttons, tabs and `SplitButtonLayout`. The shape forms come first, with a typed modifier. */
private fun Registry.buttonsAndTabs() {
    composable("MediumFloatingActionButton(onClick, modifier, shape, containerColor, contentColor, elevation, interactionSource, content)") { a ->
        val content = a.content()
        val containerColor = a.color("containerColor", FloatingActionButtonDefaults.containerColor)
        MediumFloatingActionButton(
            onClick = a.action("onClick"),
            modifier = a.modifier(),
            shape = a.typed<Shape>("shape", FloatingActionButtonDefaults.mediumShape),
            containerColor = containerColor,
            contentColor = a.color("contentColor", contentColorFor(containerColor)),
            elevation = a.typed("elevation", FloatingActionButtonDefaults.elevation()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
    // The content form first: a trailing lambda would otherwise fill the text form's last parameter.
    composable(
        "SmallExtendedFloatingActionButton(onClick, modifier: Modifier, shape, containerColor, contentColor, elevation, " +
            "interactionSource, content)",
    ) { a ->
        val content = a.scopedContent<RowScope>()
        val containerColor = a.color("containerColor", FloatingActionButtonDefaults.containerColor)
        SmallExtendedFloatingActionButton(
            onClick = a.action("onClick"),
            modifier = a.modifier(),
            shape = a.typed<Shape>("shape", FloatingActionButtonDefaults.smallExtendedFabShape),
            containerColor = containerColor,
            contentColor = a.color("contentColor", contentColorFor(containerColor)),
            elevation = a.typed("elevation", FloatingActionButtonDefaults.elevation()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
    composable(
        "SmallExtendedFloatingActionButton(text, icon, onClick, modifier, expanded, shape, containerColor, contentColor, " +
            "elevation, interactionSource)",
    ) { a ->
        val containerColor = a.color("containerColor", FloatingActionButtonDefaults.containerColor)
        SmallExtendedFloatingActionButton(
            text = a.content("text"),
            icon = a.content("icon"),
            onClick = a.action("onClick"),
            modifier = a.modifier(),
            expanded = a.boolean("expanded", true),
            shape = a.typed<Shape>("shape", FloatingActionButtonDefaults.smallExtendedFabShape),
            containerColor = containerColor,
            contentColor = a.color("contentColor", contentColorFor(containerColor)),
            elevation = a.typed("elevation", FloatingActionButtonDefaults.elevation()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        )
    }

    type<IconToggleButtonShapes>("IconToggleButtonShapes")
    composableMember<IconButtonDefaults>("toggleableShapes(shape, pressedShape, checkedShape)") { defaults, a ->
        defaults.toggleableShapes(
            shape = a.typedOrNull<Shape>("shape"),
            pressedShape = a.typedOrNull<Shape>("pressedShape"),
            checkedShape = a.typedOrNull<Shape>("checkedShape"),
        )
    }
    composable("FilledTonalIconToggleButton(checked, onCheckedChange, modifier: Modifier, enabled, shape, colors, interactionSource, content)") { a ->
        val content = a.content()
        FilledTonalIconToggleButton(
            checked = a.boolean("checked", false),
            onCheckedChange = a.onCheckedChange(),
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            shape = a.typed<Shape>("shape", IconButtonDefaults.filledShape),
            colors = a.typed("colors", IconButtonDefaults.filledTonalIconToggleButtonColors()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
    composable("FilledTonalIconToggleButton(checked, onCheckedChange, shapes, modifier, enabled, colors, interactionSource, content)") { a ->
        val content = a.content()
        FilledTonalIconToggleButton(
            checked = a.boolean("checked", false),
            onCheckedChange = a.onCheckedChange(),
            shapes = a.typedOrNull<IconToggleButtonShapes>("shapes") ?: IconButtonDefaults.toggleableShapes(),
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            colors = a.typed("colors", IconButtonDefaults.filledTonalIconToggleButtonColors()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
    composable(
        "OutlinedIconToggleButton(checked, onCheckedChange, modifier: Modifier, enabled, shape, colors, border, " +
            "interactionSource, content)",
    ) { a ->
        val content = a.content()
        val checked = a.boolean("checked", false)
        val enabled = a.boolean("enabled", true)
        OutlinedIconToggleButton(
            checked = checked,
            onCheckedChange = a.onCheckedChange(),
            modifier = a.modifier(),
            enabled = enabled,
            shape = a.typed<Shape>("shape", IconButtonDefaults.outlinedShape),
            colors = a.typed("colors", IconButtonDefaults.outlinedIconToggleButtonColors()),
            border = if (a.has("border")) {
                a.typedOrNull<BorderStroke>("border")
            } else {
                IconButtonDefaults.outlinedIconToggleButtonBorder(enabled, checked)
            },
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
    composable(
        "OutlinedIconToggleButton(checked, onCheckedChange, shapes, modifier, enabled, colors, border, " +
            "interactionSource, content)",
    ) { a ->
        val content = a.content()
        val checked = a.boolean("checked", false)
        val enabled = a.boolean("enabled", true)
        OutlinedIconToggleButton(
            checked = checked,
            onCheckedChange = a.onCheckedChange(),
            shapes = a.typedOrNull<IconToggleButtonShapes>("shapes") ?: IconButtonDefaults.toggleableShapes(),
            modifier = a.modifier(),
            enabled = enabled,
            colors = a.typed("colors", IconButtonDefaults.outlinedIconToggleButtonVibrantColors()),
            border = if (a.has("border")) {
                a.typedOrNull<BorderStroke>("border")
            } else {
                IconButtonDefaults.outlinedIconToggleButtonVibrantBorder(enabled, checked)
            },
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }

    composable(
        "LeadingIconTab(selected, onClick, text, icon, modifier, enabled, selectedContentColor, unselectedContentColor, " +
            "interactionSource)",
    ) { a ->
        val selectedContentColor = a.color("selectedContentColor", LocalContentColor.current)
        LeadingIconTab(
            selected = a.boolean("selected", false),
            onClick = a.action("onClick"),
            text = a.content("text"),
            icon = a.content("icon"),
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            selectedContentColor = selectedContentColor,
            unselectedContentColor = a.color("unselectedContentColor", selectedContentColor),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        )
    }
    composable(
        "SecondaryScrollableTabRow(selectedTabIndex, modifier, scrollState, containerColor, contentColor, edgePadding, " +
            "indicator, divider, minTabWidth, tabs)",
    ) { a ->
        val selectedTabIndex = a.int("selectedTabIndex", 0)
        val indicator: @Composable TabIndicatorScope.() -> Unit = a.scopedContentOrNull<TabIndicatorScope>("indicator") ?: {
            TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(selectedTabIndex, matchContentSize = false))
        }
        val divider: @Composable () -> Unit = a.contentOrNull("divider") ?: { HorizontalDivider() }
        SecondaryScrollableTabRow(
            selectedTabIndex = selectedTabIndex,
            modifier = a.modifier(),
            scrollState = a.typedOrNull<ScrollState>("scrollState") ?: rememberScrollState(),
            containerColor = a.color("containerColor", TabRowDefaults.secondaryContainerColor),
            contentColor = a.color("contentColor", TabRowDefaults.secondaryContentColor),
            edgePadding = a.dp("edgePadding", TabRowDefaults.ScrollableTabRowEdgeStartPadding),
            indicator = indicator,
            divider = divider,
            minTabWidth = a.dp("minTabWidth", TabRowDefaults.ScrollableTabRowMinTabWidth),
            tabs = a.content("tabs"),
        )
    }
    // A member of TabIndicatorScope on Modifier, inside a tab row's indicator.
    member<Modifier>("tabIndicatorOffset(selectedTabIndex, matchContentSize)") { modifier, a ->
        val scope = a.receiver<TabIndicatorScope>()
        val index = a["selectedTabIndex"] as? Number
        val position = a["selectedTabIndex"] as? TabPosition
        if (position != null) {
            // `TabRowDefaults.tabIndicatorOffset(currentTabPosition)`, deprecated, in the indicator of `TabRow`.
            @Suppress("DEPRECATION")
            with(TabRowDefaults) { modifier.tabIndicatorOffset(position) }
        } else if (scope == null || index == null) {
            modifier.also { a.warn("Modifier.tabIndicatorOffset(selectedTabIndex) is only available in a tab row's indicator; it is left out") }
        } else {
            with(scope) { modifier.tabIndicatorOffset(index.toInt(), a.boolean("matchContentSize", false)) }
        }
    }

    composable("SplitButtonLayout(leadingButton, trailingButton, modifier, spacing)") { a ->
        SplitButtonLayout(
            leadingButton = a.content("leadingButton"),
            trailingButton = a.content("trailingButton"),
            modifier = a.modifier(),
            spacing = a.dp("spacing", SplitButtonDefaults.Spacing),
        )
    }
}

/** `ScrollField` with its state, and `TimeScroll`. */
private fun Registry.fields() {
    type<ScrollFieldState>("ScrollFieldState")
    composable("rememberScrollFieldState(itemCount, index)") { a ->
        rememberScrollFieldState(itemCount = a.int("itemCount", 1).coerceAtLeast(1), index = a.int("index", 0))
    }
    properties<ScrollFieldState>(
        "itemCount" to { it.itemCount },
        "selectedOption" to { it.selectedOption },
        "targetOption" to { it.targetOption },
        "isScrollInProgress" to { it.isScrollInProgress },
    )
    suspendMember<ScrollFieldState>("scrollToOption(option)") { state, a -> state.scrollToOption(a.int("option", 0)) }
    suspendMember<ScrollFieldState>("animateScrollToOption(option)") { state, a -> state.animateScrollToOption(a.int("option", 0)) }
    composable(
        "ScrollField(state, contentDescription, modifier, enabled, colors, fieldAccessibilityDescription, " +
            "interactionSource, field)",
    ) { a ->
        val colors = a.typed("colors", ScrollFieldDefaults.colors())
        val describe = a.function1("fieldAccessibilityDescription")
        val custom = if (a.has("field")) a.content3("field") else null
        val field: @Composable (Int, Boolean, Boolean) -> Unit = if (custom != null) {
            { index, selected, enabled -> custom(index, selected, enabled) }
        } else {
            { index, selected, enabled -> ScrollFieldDefaults.Item(index = index, selected = selected, enabled = enabled, colors = colors) }
        }
        ScrollField(
            state = a.typedOrNull<ScrollFieldState>("state") ?: rememberScrollFieldState(itemCount = 1),
            contentDescription = a.stringOrNull("contentDescription"),
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            colors = colors,
            fieldAccessibilityDescription = if (a.has("fieldAccessibilityDescription")) {
                { index -> describe(index)?.toString().orEmpty() }
            } else {
                { index -> index.toString() }
            },
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
            field = field,
        )
    }
    // One binding for both overloads: a toggle picks the overload with one.
    composable("TimeScroll(state, shapes, toggle, modifier, colors)") { a ->
        val state = a.typedOrNull<TimePickerState>("state") ?: rememberTimePickerState()
        val shapes = a.typed("shapes", TimePickerDefaults.shapes())
        val colors = a.typed("colors", TimePickerDefaults.vibrantColors())
        if (a.has("toggle")) {
            TimeScroll(state = state, shapes = shapes, toggle = a.content("toggle"), modifier = a.modifier(), colors = colors)
        } else {
            TimeScroll(state = state, shapes = shapes, modifier = a.modifier(), colors = colors)
        }
    }
}

/** `Scrim`, `Label` and `HorizontalCenteredHeroCarousel`. */
private fun Registry.others() {
    value("ScrimDefaults", ScrimDefaults)
    composable("Scrim(contentDescription, modifier, onClick, alpha, color)") { a ->
        val alpha = a.calculation("alpha")
        Scrim(
            contentDescription = a.stringOrNull("contentDescription"),
            modifier = a.modifier(),
            onClick = if (a.has("onClick")) a.actionOrNull("onClick") else ({}),
            alpha = if (a.has("alpha")) ({ (alpha() as? Number)?.toFloat() ?: 1f }) else ({ 1f }),
            color = a.color("color", ScrimDefaults.color),
        )
    }
    composable("Label(label, modifier, interactionSource, isPersistent, content)") { a ->
        val content = a.content()
        Label(
            label = a.scopedContent<TooltipScope>("label"),
            modifier = a.modifier(),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
            isPersistent = a.boolean("isPersistent", false),
        ) { content() }
    }
    composable(
        "HorizontalCenteredHeroCarousel(state, modifier, preferredItemWidth, itemSpacing, flingBehavior, " +
            "userScrollEnabled, minSmallItemWidth, maxSmallItemWidth, contentPadding, content)",
    ) { a ->
        val content = a.scopedContent1<CarouselItemScope>()
        val state = a.typedOrNull<CarouselState>("state") ?: rememberCarouselState { 0 }
        HorizontalCenteredHeroCarousel(
            state = state,
            modifier = a.modifier(),
            preferredItemWidth = a.dp("preferredItemWidth", Dp.Unspecified),
            itemSpacing = a.dp("itemSpacing", CarouselDefaults.ItemSpacing),
            flingBehavior = a.typedOrNull<TargetedFlingBehavior>("flingBehavior")
                ?: CarouselDefaults.singleAdvanceFlingBehavior(state = state),
            userScrollEnabled = a.boolean("userScrollEnabled", true),
            minSmallItemWidth = a.dp("minSmallItemWidth", CarouselDefaults.MinSmallItemSize),
            maxSmallItemWidth = a.dp("maxSmallItemWidth", CarouselDefaults.MaxSmallItemSize),
            contentPadding = a.typed<PaddingValues>("contentPadding", CarouselDefaults.ContentPadding),
        ) { index -> content(index) }
    }
}
