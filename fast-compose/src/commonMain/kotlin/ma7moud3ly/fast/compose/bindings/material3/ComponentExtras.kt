package ma7moud3ly.fast.compose.bindings.material3

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DismissibleDrawerSheet
import androidx.compose.material3.DismissibleNavigationDrawer
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuBoxScope
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.IconToggleButtonShapes
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.TabIndicatorScope
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.TopAppBarState
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.ripple
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import ma7moud3ly.fast.compose.interpreter.Args
import ma7moud3ly.fast.compose.interpreter.ErrorBox
import ma7moud3ly.fast.compose.interpreter.Registry

/** Marker for the enum `ToggleableState`, which has no companion object. */
private object ToggleableStates

/**
 * More Material components: icon buttons, small and large FABs, clickable cards, scrollable and secondary tabs,
 * medium and large top app bars with scroll behaviors, exposed dropdown menus and permanent or dismissible drawers.
 */
internal fun Registry.componentExtras() {
    iconButtons()
    clickableCards()
    tabs()
    topAppBars()
    exposedDropdownMenus()
    drawerExtras()
    value("ToggleableState", ToggleableStates)
    constants<ToggleableStates>("On" to ToggleableState.On, "Off" to ToggleableState.Off, "Indeterminate" to ToggleableState.Indeterminate)
    function("ToggleableState(value)") { a -> ToggleableState(a.boolean("value", false)) }
    composableMember<CheckboxDefaults>(
        "colors(checkedColor, uncheckedColor, checkmarkColor, disabledCheckedColor, disabledUncheckedColor, disabledIndeterminateColor)",
    ) { _, a ->
        CheckboxDefaults.colors(
            checkedColor = a.color("checkedColor"),
            uncheckedColor = a.color("uncheckedColor"),
            checkmarkColor = a.color("checkmarkColor"),
            disabledCheckedColor = a.color("disabledCheckedColor"),
            disabledUncheckedColor = a.color("disabledUncheckedColor"),
            disabledIndeterminateColor = a.color("disabledIndeterminateColor"),
        )
    }
    value("CheckboxDefaults", CheckboxDefaults)
    function(
        "ripple(bounded, radius, color, focusRingShape, enablePressIndication, enableFocusIndication, enableHoverIndication, " +
            "enableDragIndication)",
    ) { a ->
        ripple(
            bounded = a.boolean("bounded", true),
            radius = a.dp("radius"),
            color = a.color("color"),
            focusRingShape = a.typedOrNull<Shape>("focusRingShape"),
            enablePressIndication = a.boolean("enablePressIndication", true),
            enableFocusIndication = a.boolean("enableFocusIndication", true),
            enableHoverIndication = a.boolean("enableHoverIndication", true),
            enableDragIndication = a.boolean("enableDragIndication", true),
        )
    }
}

private fun Registry.iconButtons() {
    composable("FilledIconButton(onClick, modifier, enabled, shape, colors, interactionSource, content)") { a ->
        val content = a.content()
        FilledIconButton(
            onClick = a.action("onClick"),
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            shape = a.typed<Shape>("shape", IconButtonDefaults.filledShape),
            colors = a.typed("colors", IconButtonDefaults.filledIconButtonColors()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
    composable("FilledTonalIconButton(onClick, modifier, enabled, shape, colors, interactionSource, content)") { a ->
        val content = a.content()
        FilledTonalIconButton(
            onClick = a.action("onClick"),
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            shape = a.typed<Shape>("shape", IconButtonDefaults.filledShape),
            colors = a.typed("colors", IconButtonDefaults.filledTonalIconButtonColors()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
    composable("OutlinedIconButton(onClick, modifier, enabled, shape, colors, border, interactionSource, content)") { a ->
        val content = a.content()
        val enabled = a.boolean("enabled", true)
        OutlinedIconButton(
            onClick = a.action("onClick"),
            modifier = a.modifier(),
            enabled = enabled,
            shape = a.typed<Shape>("shape", IconButtonDefaults.outlinedShape),
            colors = a.typed("colors", IconButtonDefaults.outlinedIconButtonColors()),
            border = a.nullable("border", IconButtonDefaults.outlinedIconButtonBorder(enabled)),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
    // The shape form first, with a typed modifier: a positional `shapes` skips it.
    composable("IconToggleButton(checked, onCheckedChange, modifier: Modifier, enabled, colors, interactionSource, shape, content)") { a ->
        val content = a.content()
        val onCheckedChange = a.action1("onCheckedChange")
        IconToggleButton(
            checked = a.boolean("checked", false),
            onCheckedChange = { checked: Boolean -> onCheckedChange(checked) },
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            colors = a.typed("colors", IconButtonDefaults.iconToggleButtonColors()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
            shape = a.typed<Shape>("shape", IconButtonDefaults.standardShape),
        ) { content() }
    }
    composable("IconToggleButton(checked, onCheckedChange, shapes, modifier, enabled, colors, interactionSource, content)") { a ->
        val content = a.content()
        val onCheckedChange = a.action1("onCheckedChange")
        IconToggleButton(
            checked = a.boolean("checked", false),
            onCheckedChange = { checked: Boolean -> onCheckedChange(checked) },
            shapes = a.typedOrNull<IconToggleButtonShapes>("shapes") ?: IconButtonDefaults.toggleableShapes(),
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            colors = a.typed("colors", IconButtonDefaults.iconToggleButtonVibrantColors()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
    composable("SmallFloatingActionButton(onClick, modifier, shape, containerColor, contentColor, elevation, interactionSource, content)") { a ->
        val content = a.content()
        val containerColor = a.color("containerColor", FloatingActionButtonDefaults.containerColor)
        SmallFloatingActionButton(
            onClick = a.action("onClick"),
            modifier = a.modifier(),
            shape = a.typed<Shape>("shape", FloatingActionButtonDefaults.smallShape),
            containerColor = containerColor,
            contentColor = a.color("contentColor", contentColorFor(containerColor)),
            elevation = a.typed("elevation", FloatingActionButtonDefaults.elevation()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
    composable("LargeFloatingActionButton(onClick, modifier, shape, containerColor, contentColor, elevation, interactionSource, content)") { a ->
        val content = a.content()
        val containerColor = a.color("containerColor", FloatingActionButtonDefaults.containerColor)
        LargeFloatingActionButton(
            onClick = a.action("onClick"),
            modifier = a.modifier(),
            shape = a.typed<Shape>("shape", FloatingActionButtonDefaults.largeShape),
            containerColor = containerColor,
            contentColor = a.color("contentColor", contentColorFor(containerColor)),
            elevation = a.typed("elevation", FloatingActionButtonDefaults.elevation()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
    value("IconButtonDefaults", IconButtonDefaults)
}

private fun Registry.clickableCards() {
    composable("ElevatedCard(onClick, modifier, enabled, shape, colors, elevation, interactionSource, content)") { a ->
        val content = a.scopedContent<ColumnScope>()
        ElevatedCard(
            onClick = a.action("onClick"),
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            shape = a.typed<Shape>("shape", CardDefaults.elevatedShape),
            colors = a.typed("colors", CardDefaults.elevatedCardColors()),
            elevation = a.typed("elevation", CardDefaults.elevatedCardElevation()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
    composable("OutlinedCard(onClick, modifier, enabled, shape, colors, elevation, border, interactionSource, content)") { a ->
        val content = a.scopedContent<ColumnScope>()
        val enabled = a.boolean("enabled", true)
        OutlinedCard(
            onClick = a.action("onClick"),
            modifier = a.modifier(),
            enabled = enabled,
            shape = a.typed<Shape>("shape", CardDefaults.outlinedShape),
            colors = a.typed("colors", CardDefaults.outlinedCardColors()),
            elevation = a.typed("elevation", CardDefaults.outlinedCardElevation()),
            border = a.typed<BorderStroke>("border", CardDefaults.outlinedCardBorder(enabled)),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        ) { content() }
    }
}

private fun Registry.tabs() {
    // ScrollableTabRow is the older name; both use the current PrimaryScrollableTabRow.
    // `ScrollableTabRow`, deprecated for `PrimaryScrollableTabRow`, runs as one; its indicator takes tab positions.
    // `ScrollableTabRow` is deprecated; its indicator takes the tab positions.
    composable("ScrollableTabRow(selectedTabIndex, modifier, containerColor, contentColor, edgePadding, indicator, divider, tabs)") { a ->
        val tabs = a.content("tabs")
        val indicator = a.content1("indicator")
        val hasIndicator = a.has("indicator")
        val selectedTabIndex = a.int("selectedTabIndex", 0)
        val divider: @Composable () -> Unit = a.contentOrNull("divider") ?: { HorizontalDivider() }
        @Suppress("DEPRECATION")
        androidx.compose.material3.ScrollableTabRow(
            selectedTabIndex = selectedTabIndex,
            modifier = a.modifier(),
            containerColor = a.color("containerColor", TabRowDefaults.primaryContainerColor),
            contentColor = a.color("contentColor", TabRowDefaults.primaryContentColor),
            edgePadding = a.dp("edgePadding", TabRowDefaults.ScrollableTabRowEdgeStartPadding),
            indicator = { positions ->
                if (hasIndicator) {
                    indicator(positions)
                } else if (selectedTabIndex < positions.size) {
                    TabRowDefaults.SecondaryIndicator(with(TabRowDefaults) { Modifier.tabIndicatorOffset(positions[selectedTabIndex]) })
                }
            },
            divider = divider,
        ) { tabs() }
    }
    composable(
        "PrimaryScrollableTabRow(selectedTabIndex, modifier, scrollState, containerColor, contentColor, edgePadding, indicator, " +
            "divider, minTabWidth, tabs)",
    ) { a -> ScrollableTabs(a) }
    composable("SecondaryTabRow(selectedTabIndex, modifier, containerColor, contentColor, indicator, divider, tabs)") { a ->
        val tabs = a.content("tabs")
        val selectedTabIndex = a.int("selectedTabIndex", 0)
        val indicator: @Composable TabIndicatorScope.() -> Unit = a.scopedContentOrNull<TabIndicatorScope>("indicator") ?: {
            TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(selectedTabIndex, matchContentSize = false))
        }
        val divider: @Composable () -> Unit = a.contentOrNull("divider") ?: { HorizontalDivider() }
        SecondaryTabRow(
            selectedTabIndex = selectedTabIndex,
            modifier = a.modifier(),
            containerColor = a.color("containerColor", TabRowDefaults.secondaryContainerColor),
            contentColor = a.color("contentColor", TabRowDefaults.secondaryContentColor),
            indicator = indicator,
            divider = divider,
        ) { tabs() }
    }
}

@Composable
private fun ScrollableTabs(a: Args) {
    val tabs = a.content("tabs")
    val selectedTabIndex = a.int("selectedTabIndex", 0)
    val indicator: @Composable TabIndicatorScope.() -> Unit = a.scopedContentOrNull<TabIndicatorScope>("indicator") ?: {
        TabRowDefaults.PrimaryIndicator(Modifier.tabIndicatorOffset(selectedTabIndex, matchContentSize = true), width = Dp.Unspecified)
    }
    val divider: @Composable () -> Unit = a.contentOrNull("divider") ?: { HorizontalDivider() }
    PrimaryScrollableTabRow(
        selectedTabIndex = selectedTabIndex,
        modifier = a.modifier(),
        scrollState = a.typed("scrollState", rememberScrollState()),
        containerColor = a.color("containerColor", TabRowDefaults.primaryContainerColor),
        contentColor = a.color("contentColor", TabRowDefaults.primaryContentColor),
        edgePadding = a.dp("edgePadding", TabRowDefaults.ScrollableTabRowEdgeStartPadding),
        indicator = indicator,
        divider = divider,
        minTabWidth = a.dp("minTabWidth", TabRowDefaults.ScrollableTabRowMinTabWidth),
    ) { tabs() }
}

private fun Registry.topAppBars() {
    composable("MediumTopAppBar(title, modifier, navigationIcon, actions, collapsedHeight, expandedHeight, windowInsets, colors, scrollBehavior)") { a ->
        val actions = a.scopedContent<RowScope>("actions")
        MediumTopAppBar(
            title = a.content("title"),
            modifier = a.modifier(),
            navigationIcon = a.content("navigationIcon"),
            actions = { actions() },
            collapsedHeight = a.dp("collapsedHeight", TopAppBarDefaults.MediumAppBarCollapsedHeight),
            expandedHeight = a.dp("expandedHeight", TopAppBarDefaults.MediumAppBarExpandedHeight),
            windowInsets = a.typed("windowInsets", TopAppBarDefaults.windowInsets),
            colors = a.typed("colors", TopAppBarDefaults.topAppBarColors()),
            scrollBehavior = a.typedOrNull<TopAppBarScrollBehavior>("scrollBehavior"),
        )
    }
    composable("LargeTopAppBar(title, modifier, navigationIcon, actions, collapsedHeight, expandedHeight, windowInsets, colors, scrollBehavior)") { a ->
        val actions = a.scopedContent<RowScope>("actions")
        LargeTopAppBar(
            title = a.content("title"),
            modifier = a.modifier(),
            navigationIcon = a.content("navigationIcon"),
            actions = { actions() },
            collapsedHeight = a.dp("collapsedHeight", TopAppBarDefaults.LargeAppBarCollapsedHeight),
            expandedHeight = a.dp("expandedHeight", TopAppBarDefaults.LargeAppBarExpandedHeight),
            windowInsets = a.typed("windowInsets", TopAppBarDefaults.windowInsets),
            colors = a.typed("colors", TopAppBarDefaults.topAppBarColors()),
            scrollBehavior = a.typedOrNull<TopAppBarScrollBehavior>("scrollBehavior"),
        )
    }
    type<TopAppBarScrollBehavior>("TopAppBarScrollBehavior")
    composableMember<TopAppBarDefaults>("pinnedScrollBehavior(state, canScroll)") { _, a ->
        val canScroll = a.calculationOrTrue("canScroll")
        TopAppBarDefaults.pinnedScrollBehavior(a.typedOrNull<TopAppBarState>("state") ?: rememberTopAppBarState(), canScroll = { canScroll() })
    }
    composableMember<TopAppBarDefaults>("enterAlwaysScrollBehavior(state, canScroll, snapAnimationSpec, flingAnimationSpec)") { _, a ->
        val canScroll = a.calculationOrTrue("canScroll")
        TopAppBarDefaults.enterAlwaysScrollBehavior(
            state = a.typedOrNull<TopAppBarState>("state") ?: rememberTopAppBarState(),
            canScroll = { canScroll() },
            snapAnimationSpec = if (a.has("snapAnimationSpec")) a.typedOrNull<AnimationSpec<Float>>("snapAnimationSpec") else TopAppBarDefaults.snapAnimationSpec,
            flingAnimationSpec = if (a.has("flingAnimationSpec")) a.typedOrNull<DecayAnimationSpec<Float>>("flingAnimationSpec") else TopAppBarDefaults.flingAnimationSpec,
        )
    }
    composableMember<TopAppBarDefaults>("exitUntilCollapsedScrollBehavior(state, canScroll, snapAnimationSpec, flingAnimationSpec)") { _, a ->
        val canScroll = a.calculationOrTrue("canScroll")
        TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
            state = a.typedOrNull<TopAppBarState>("state") ?: rememberTopAppBarState(),
            canScroll = { canScroll() },
            snapAnimationSpec = if (a.has("snapAnimationSpec")) a.typedOrNull<AnimationSpec<Float>>("snapAnimationSpec") else TopAppBarDefaults.snapAnimationSpec,
            flingAnimationSpec = if (a.has("flingAnimationSpec")) a.typedOrNull<DecayAnimationSpec<Float>>("flingAnimationSpec") else TopAppBarDefaults.flingAnimationSpec,
        )
    }
    properties<TopAppBarScrollBehavior>("nestedScrollConnection" to { it.nestedScrollConnection }, "state" to { it.state })
}

/** `canScroll` of a scroll behavior: the passed lambda's result, or always true. */
private fun Args.calculationOrTrue(name: String): () -> Boolean {
    if (lambda(name) == null) return { true }
    val calculation = calculation(name)
    return { calculation() != false }
}

private fun Registry.exposedDropdownMenus() {
    composable("ExposedDropdownMenuBox(expanded, onExpandedChange, modifier, content)") { a ->
        val content = a.scopedContent<ExposedDropdownMenuBoxScope>()
        val onExpandedChange = a.action1("onExpandedChange")
        ExposedDropdownMenuBox(
            expanded = a.boolean("expanded", false),
            onExpandedChange = { expanded: Boolean -> onExpandedChange(expanded) },
            modifier = a.modifier(),
        ) { content() }
    }
    composable(
        "ExposedDropdownMenu(expanded, onDismissRequest, modifier, scrollState, matchAnchorWidth, shape, containerColor, " +
            "tonalElevation, shadowElevation, border, content)",
    ) { a ->
        val scope = a.receiver<ExposedDropdownMenuBoxScope>()
        val content = a.scopedContent<ColumnScope>()
        if (scope == null) {
            ErrorBox("ExposedDropdownMenu must be inside ExposedDropdownMenuBox")
        } else {
            with(scope) {
                ExposedDropdownMenu(
                    expanded = a.boolean("expanded", false),
                    onDismissRequest = a.action("onDismissRequest"),
                    modifier = a.modifier(),
                    scrollState = a.typed("scrollState", rememberScrollState()),
                    // Only the current overload has this parameter; the deprecated one takes `focusable`.
                    matchAnchorWidth = a.boolean("matchAnchorWidth", true),
                    shape = a.typed<Shape>("shape", MenuDefaults.shape),
                    containerColor = a.color("containerColor", MenuDefaults.containerColor),
                    tonalElevation = a.dp("tonalElevation", MenuDefaults.TonalElevation),
                    shadowElevation = a.dp("shadowElevation", MenuDefaults.ShadowElevation),
                    border = a.typedOrNull<BorderStroke>("border"),
                ) { content() }
            }
        }
    }
    member<Modifier>("menuAnchor(type, enabled)") { m, a ->
        val scope = a.receiver<ExposedDropdownMenuBoxScope>()
        if (scope == null) {
            a.report("menuAnchor() must be used inside ExposedDropdownMenuBox")
            m
        } else {
            with(scope) { m.menuAnchor(a.typed("type", ExposedDropdownMenuAnchorType.PrimaryNotEditable), a.boolean("enabled", true)) }
        }
    }
    value("ExposedDropdownMenuAnchorType", ExposedDropdownMenuAnchorType.Companion)
    constants<ExposedDropdownMenuAnchorType.Companion>(
        "PrimaryNotEditable" to ExposedDropdownMenuAnchorType.PrimaryNotEditable,
        "PrimaryEditable" to ExposedDropdownMenuAnchorType.PrimaryEditable,
        "SecondaryEditable" to ExposedDropdownMenuAnchorType.SecondaryEditable,
    )
    value("ExposedDropdownMenuDefaults", ExposedDropdownMenuDefaults)
    composableMember<ExposedDropdownMenuDefaults>("TrailingIcon(expanded, modifier)") { _, a ->
        ExposedDropdownMenuDefaults.TrailingIcon(expanded = a.boolean("expanded", false), modifier = a.modifier())
    }
}

private fun Registry.drawerExtras() {
    composable("PermanentNavigationDrawer(drawerContent, modifier, content)") { a ->
        PermanentNavigationDrawer(drawerContent = a.content("drawerContent"), modifier = a.modifier(), content = a.content())
    }
    composable("DismissibleNavigationDrawer(drawerContent, modifier, drawerState, gesturesEnabled, content)") { a ->
        DismissibleNavigationDrawer(
            drawerContent = a.content("drawerContent"),
            modifier = a.modifier(),
            drawerState = a.typed("drawerState", rememberDrawerState(DrawerValue.Closed)),
            gesturesEnabled = a.boolean("gesturesEnabled", true),
            content = a.content(),
        )
    }
    composable("PermanentDrawerSheet(modifier, drawerShape, drawerContainerColor, drawerContentColor, drawerTonalElevation, windowInsets, content)") { a ->
        val content = a.scopedContent<ColumnScope>()
        val containerColor = a.color("drawerContainerColor", DrawerDefaults.standardContainerColor)
        PermanentDrawerSheet(
            modifier = a.modifier(),
            drawerShape = a.typed<Shape>("drawerShape", RectangleShape),
            drawerContainerColor = containerColor,
            drawerContentColor = a.color("drawerContentColor", contentColorFor(containerColor)),
            drawerTonalElevation = a.dp("drawerTonalElevation", DrawerDefaults.PermanentDrawerElevation),
            windowInsets = a.typed("windowInsets", DrawerDefaults.windowInsets),
        ) { content() }
    }
    composable("DismissibleDrawerSheet(modifier, drawerShape, drawerContainerColor, drawerContentColor, drawerTonalElevation, windowInsets, content)") { a ->
        val content = a.scopedContent<ColumnScope>()
        val containerColor = a.color("drawerContainerColor", DrawerDefaults.standardContainerColor)
        DismissibleDrawerSheet(
            modifier = a.modifier(),
            drawerShape = a.typed<Shape>("drawerShape", RectangleShape),
            drawerContainerColor = containerColor,
            drawerContentColor = a.color("drawerContentColor", contentColorFor(containerColor)),
            drawerTonalElevation = a.dp("drawerTonalElevation", DrawerDefaults.DismissibleDrawerElevation),
            windowInsets = a.typed("windowInsets", DrawerDefaults.windowInsets),
        ) { content() }
    }
}
