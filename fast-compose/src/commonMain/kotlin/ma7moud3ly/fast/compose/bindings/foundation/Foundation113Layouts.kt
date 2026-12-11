@file:OptIn(ExperimentalFoundationApi::class)

package ma7moud3ly.fast.compose.bindings.foundation

import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.expandIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkOut
import androidx.compose.foundation.BasicTooltipBox
import androidx.compose.foundation.BasicTooltipDefaults
import androidx.compose.foundation.BasicTooltipState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.MutatorMutex
import androidx.compose.foundation.layout.FlexAlignContent
import androidx.compose.foundation.layout.FlexAlignItems
import androidx.compose.foundation.layout.FlexAlignSelf
import androidx.compose.foundation.layout.FlexBasis
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexBoxConfig
import androidx.compose.foundation.layout.FlexBoxConfigScope
import androidx.compose.foundation.layout.FlexBoxScope
import androidx.compose.foundation.layout.FlexConfig
import androidx.compose.foundation.layout.FlexConfigScope
import androidx.compose.foundation.layout.FlexDirection
import androidx.compose.foundation.layout.FlexJustifyContent
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.foundation.layout.Fr
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.GridConfigurationScope
import androidx.compose.foundation.layout.GridFlow
import androidx.compose.foundation.layout.GridScope
import androidx.compose.foundation.layout.GridTrackSize
import androidx.compose.foundation.layout.GridTrackSpec
import androidx.compose.foundation.layout.columns
import androidx.compose.foundation.layout.rows
import androidx.compose.foundation.rememberBasicTooltipState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.Measured
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupPositionProvider
import ma7moud3ly.fast.compose.interpreter.Args
import ma7moud3ly.fast.compose.interpreter.ErrorBox
import ma7moud3ly.fast.compose.interpreter.Registry

/**
 * Compose 1.13 layouts: `FlexBox` with `FlexBoxConfig`, `FlexConfig` and `Modifier.flex`, `Grid` with its configuration
 * DSL and `Modifier.gridItem`, `BasicTooltipBox` with `BasicTooltipState`, `SharedTransitionScope` and
 * `CapturedAnimatedVisibility`.
 */
internal fun Registry.foundation113Layouts() {
    flexBox()
    flexConfigs()
    grid()
    gridConfiguration()
    basicTooltips()
    animationScopes()
}

private fun Registry.flexBox() {
    value("FlexDirection", FlexDirection.Companion)
    constants<FlexDirection.Companion>(
        "Row" to FlexDirection.Row,
        "Column" to FlexDirection.Column,
        "RowReverse" to FlexDirection.RowReverse,
        "ColumnReverse" to FlexDirection.ColumnReverse,
    )
    value("FlexWrap", FlexWrap.Companion)
    constants<FlexWrap.Companion>("NoWrap" to FlexWrap.NoWrap, "Wrap" to FlexWrap.Wrap, "WrapReverse" to FlexWrap.WrapReverse)
    value("FlexJustifyContent", FlexJustifyContent.Companion)
    constants<FlexJustifyContent.Companion>(
        "Start" to FlexJustifyContent.Start,
        "End" to FlexJustifyContent.End,
        "Center" to FlexJustifyContent.Center,
        "SpaceBetween" to FlexJustifyContent.SpaceBetween,
        "SpaceAround" to FlexJustifyContent.SpaceAround,
        "SpaceEvenly" to FlexJustifyContent.SpaceEvenly,
    )
    value("FlexAlignItems", FlexAlignItems.Companion)
    constants<FlexAlignItems.Companion>(
        "Start" to FlexAlignItems.Start,
        "End" to FlexAlignItems.End,
        "Center" to FlexAlignItems.Center,
        "Stretch" to FlexAlignItems.Stretch,
        "Baseline" to FlexAlignItems.Baseline,
    )
    value("FlexAlignSelf", FlexAlignSelf.Companion)
    constants<FlexAlignSelf.Companion>(
        "Auto" to FlexAlignSelf.Auto,
        "Start" to FlexAlignSelf.Start,
        "End" to FlexAlignSelf.End,
        "Center" to FlexAlignSelf.Center,
        "Stretch" to FlexAlignSelf.Stretch,
        "Baseline" to FlexAlignSelf.Baseline,
    )
    value("FlexAlignContent", FlexAlignContent.Companion)
    constants<FlexAlignContent.Companion>(
        "Start" to FlexAlignContent.Start,
        "End" to FlexAlignContent.End,
        "Center" to FlexAlignContent.Center,
        "Stretch" to FlexAlignContent.Stretch,
        "SpaceBetween" to FlexAlignContent.SpaceBetween,
        "SpaceAround" to FlexAlignContent.SpaceAround,
    )
    value("FlexBasis", FlexBasis.Companion)
    constants<FlexBasis.Companion>("Auto" to FlexBasis.Auto)
    member<FlexBasis.Companion>("Dp(value)") { _, a -> FlexBasis.Dp(a.dp("value", 0.dp)) }
    member<FlexBasis.Companion>("Percent(value)") { _, a -> FlexBasis.Percent(a.float("value", 0f)) }

    composable("FlexBox(modifier, config, content)") { a ->
        val content = a.scopedContent<FlexBoxScope>()
        FlexBox(modifier = a.modifier(), config = a.flexBoxConfig("config")) { content() }
    }
    // A member of FlexBoxScope on Modifier, inside a FlexBox's content.
    member<Modifier>("flex(flexConfig)") { modifier, a ->
        val scope = a.receiver<FlexBoxScope>()
        if (scope == null) {
            modifier.also { a.warn("Modifier.flex is only available in a FlexBox's content; it is left out") }
        } else {
            with(scope) { modifier.flex(a.flexConfig("flexConfig")) }
        }
    }
}

/** A `FlexBoxConfig`, or a `FlexBoxConfigScope.() -> Unit` lambda turned into one; the default config when missing. */
private fun Args.flexBoxConfig(name: String): FlexBoxConfig {
    val value = get(name)
    if (value == null || value is FlexBoxConfig) return value ?: FlexBoxConfig
    val configure = scopedAction<FlexBoxConfigScope>(name)
    return FlexBoxConfig { configure() }
}

/** A `FlexConfig`, or a `FlexConfigScope.() -> Unit` lambda turned into one; the default config when missing. */
private fun Args.flexConfig(name: String): FlexConfig {
    val value = get(name)
    if (value == null || value is FlexConfig) return value ?: FlexConfig
    val configure = scopedAction<FlexConfigScope>(name)
    return FlexConfig { configure() }
}

/** `FlexBoxConfig { … }` and `FlexConfig { … }`, the combining functions, and the scopes the lambdas run in. */
private fun Registry.flexConfigs() {
    type<FlexBoxConfig>("FlexBoxConfig")
    type<FlexConfig>("FlexConfig")
    // The lambda forms first: a trailing lambda can't fill a vararg.
    function("FlexBoxConfig(configure)") { a -> a.flexBoxConfig("configure") }
    function("FlexBoxConfig(vararg configs)") { a ->
        FlexBoxConfig(*a.typed<List<*>>("configs", emptyList<Any>()).filterIsInstance<FlexBoxConfig>().toTypedArray())
    }
    function("FlexConfig(configure)") { a -> a.flexConfig("configure") }
    function("FlexConfig(vararg configs)") { a ->
        FlexConfig(*a.typed<List<*>>("configs", emptyList<Any>()).filterIsInstance<FlexConfig>().toTypedArray())
    }
    member<FlexBoxConfig>("then(other)") { config, a -> config then a.flexBoxConfig("other") }
    member<FlexConfig>("then(other)") { config, a -> config then a.flexConfig("other") }

    properties<FlexBoxConfigScope>("constraints" to { it.constraints })
    member<FlexBoxConfigScope>("direction(value)") { scope, a -> scope.direction(a.typed("value", FlexDirection.Row)) }
    member<FlexBoxConfigScope>("wrap(value)") { scope, a -> scope.wrap(a.typed("value", FlexWrap.NoWrap)) }
    member<FlexBoxConfigScope>("justifyContent(value)") { scope, a ->
        scope.justifyContent(a.typed("value", FlexJustifyContent.Start))
    }
    // One binding for the three overloads: a FlexAlignItems, an AlignmentLine, or a `(Measured) -> Int` lambda.
    member<FlexBoxConfigScope>("alignItems(value)") { scope, a ->
        when (val value = a["value"]) {
            is FlexAlignItems -> scope.alignItems(value)
            is AlignmentLine -> scope.alignItems(value)
            null -> scope.alignItems(FlexAlignItems.Start)
            else -> {
                val block = a.function1("value")
                scope.alignItems { measured: Measured -> (block(measured) as? Number)?.toInt() ?: 0 }
            }
        }
    }
    member<FlexBoxConfigScope>("alignContent(value)") { scope, a -> scope.alignContent(a.typed("value", FlexAlignContent.Start)) }
    member<FlexBoxConfigScope>("maxItemsInEachLine(value)") { scope, a ->
        scope.maxItemsInEachLine(a.int("value", Int.MAX_VALUE).coerceAtLeast(1))
    }
    member<FlexBoxConfigScope>("rowGap(value)") { scope, a -> scope.rowGap(a.dp("value", 0.dp)) }
    member<FlexBoxConfigScope>("columnGap(value)") { scope, a -> scope.columnGap(a.dp("value", 0.dp)) }
    // `gap(all)` first: two positional arguments skip it.
    member<FlexBoxConfigScope>("gap(all)") { scope, a -> scope.gap(a.dp("all", 0.dp)) }
    member<FlexBoxConfigScope>("gap(row, column)") { scope, a -> scope.gap(a.dp("row", 0.dp), a.dp("column", 0.dp)) }

    properties<FlexConfigScope>(
        "flexBoxMainAxisMaxPx" to { it.flexBoxMainAxisMaxPx },
        "flexBoxMainAxisMinPx" to { it.flexBoxMainAxisMinPx },
        "flexBoxCrossAxisMaxPx" to { it.flexBoxCrossAxisMaxPx },
        "flexBoxCrossAxisMinPx" to { it.flexBoxCrossAxisMinPx },
    )
    // One binding for the three overloads: a FlexAlignSelf, an AlignmentLine, or a `(Measured) -> Int` lambda.
    member<FlexConfigScope>("alignSelf(value)") { scope, a ->
        when (val value = a["value"]) {
            is FlexAlignSelf -> scope.alignSelf(value)
            is AlignmentLine -> scope.alignSelf(value)
            null -> scope.alignSelf(FlexAlignSelf.Auto)
            else -> {
                val block = a.function1("value")
                scope.alignSelf { measured: Measured -> (block(measured) as? Number)?.toInt() ?: 0 }
            }
        }
    }
    member<FlexConfigScope>("order(value)") { scope, a -> scope.order(a.int("value", 0)) }
    member<FlexConfigScope>("grow(value)") { scope, a -> scope.grow(a.float("value", 0f)) }
    member<FlexConfigScope>("shrink(value)") { scope, a -> scope.shrink(a.float("value", 1f)) }
    // One binding for the three overloads: a FlexBasis, a Dp, or a fraction of the container.
    member<FlexConfigScope>("basis(value)") { scope, a ->
        when (val value = a["value"]) {
            is FlexBasis -> scope.basis(value)
            is Dp -> scope.basis(value)
            is Number -> scope.basis(value.toFloat())
            else -> scope.basis(FlexBasis.Auto)
        }
    }
}

private fun Registry.grid() {
    type<GridTrackSize>("GridTrackSize")
    value("GridTrackSize", GridTrackSize.Companion)
    constants<GridTrackSize.Companion>(
        "MinContent" to GridTrackSize.MinContent,
        "MaxContent" to GridTrackSize.MaxContent,
        "Auto" to GridTrackSize.Auto,
    )
    member<GridTrackSize.Companion>("Fixed(size)") { _, a -> GridTrackSize.Fixed(a.dp("size", 0.dp)) }
    member<GridTrackSize.Companion>("Percentage(value)") { _, a -> GridTrackSize.Percentage(a.float("value", 0f)) }
    member<GridTrackSize.Companion>("Flex(weight)") { _, a -> GridTrackSize.Flex(a.fr("weight")) }
    member<GridTrackSize.Companion>("MinMax(min, max)") { _, a -> GridTrackSize.MinMax(a.dp("min", 0.dp), a.fr("max")) }
    value("GridFlow", GridFlow.Companion)
    constants<GridFlow.Companion>("Row" to GridFlow.Row, "Column" to GridFlow.Column)
    function("Fr(value)") { a -> Fr(a.float("value", 1f)) }
    member<Fr>("value") { fr, _ -> fr.value }
    // `Int.fr`, `Float.fr` and `Double.fr` of GridConfigurationScope.
    member<Number>("fr") { n, _ -> Fr(n.toFloat()) }

    composable("Grid(config, modifier, content)") { a ->
        val config = a.scopedAction<GridConfigurationScope>("config")
        val content = a.scopedContent<GridScope>()
        Grid(config = config, modifier = a.modifier()) { content() }
    }
    // Members of GridScope on Modifier, inside a Grid's content. The row and column form first: it takes no
    // required arguments, and a positional range or area id skips it.
    member<Modifier>("gridItem(row: Int, column: Int, rowSpan, columnSpan, alignment)") { modifier, a ->
        a.inGrid(modifier) {
            modifier.gridItem(
                row = a.int("row", GridScope.GridIndexUnspecified),
                column = a.int("column", GridScope.GridIndexUnspecified),
                rowSpan = a.int("rowSpan", 1),
                columnSpan = a.int("columnSpan", 1),
                alignment = a.typed<Alignment>("alignment", Alignment.TopStart),
            )
        }
    }
    member<Modifier>("gridItem(rows: IntRange, columns: IntRange, alignment)") { modifier, a ->
        a.inGrid(modifier) {
            modifier.gridItem(
                rows = a.typed("rows", 1..1),
                columns = a.typed("columns", 1..1),
                alignment = a.typed<Alignment>("alignment", Alignment.TopStart),
            )
        }
    }
    member<Modifier>("gridItem(areaId, alignment)") { modifier, a ->
        a.inGrid(modifier) {
            modifier.gridItem(areaId = a["areaId"] ?: Unit, alignment = a.typed<Alignment>("alignment", Alignment.TopStart))
        }
    }
}

/** [block] run in the enclosing `GridScope`, or [modifier] with a warning outside a Grid. */
private fun Args.inGrid(modifier: Modifier, block: GridScope.() -> Modifier): Modifier {
    val scope = receiver<GridScope>()
    if (scope == null) {
        warn("Modifier.gridItem is only available in a Grid's content; it is left out")
        return modifier
    }
    return scope.block()
}

/** An `Fr` weight; a plain number is taken as one. */
private fun Args.fr(name: String): Fr =
    when (val value = get(name)) {
        is Fr -> value
        is Number -> Fr(value.toFloat())
        else -> Fr(1f)
    }

/** Members of GridConfigurationScope, in a Grid's `config` lambda. */
private fun Registry.gridConfiguration() {
    properties<GridConfigurationScope>("constraints" to { it.constraints }, "flow" to { it.flow })
    setter<GridConfigurationScope>("flow") { scope, value -> if (value is GridFlow) scope.flow = value }
    // One binding for the four overloads of each: a Dp, an Fr weight, a GridTrackSize, or a fraction of the grid.
    member<GridConfigurationScope>("column(size)") { scope, a ->
        when (val size = a["size"]) {
            is Dp -> scope.column(size)
            is Fr -> scope.column(size)
            is GridTrackSize -> scope.column(size)
            is Number -> scope.column(size.toFloat())
            else -> scope.column(GridTrackSize.Auto)
        }
    }
    member<GridConfigurationScope>("row(size)") { scope, a ->
        when (val size = a["size"]) {
            is Dp -> scope.row(size)
            is Fr -> scope.row(size)
            is GridTrackSize -> scope.row(size)
            is Number -> scope.row(size.toFloat())
            else -> scope.row(GridTrackSize.Auto)
        }
    }
    member<GridConfigurationScope>("columns(vararg specs)") { scope, a ->
        scope.columns(*a.typed<List<*>>("specs", emptyList<Any>()).filterIsInstance<GridTrackSpec>().toTypedArray())
    }
    member<GridConfigurationScope>("rows(vararg specs)") { scope, a ->
        scope.rows(*a.typed<List<*>>("specs", emptyList<Any>()).filterIsInstance<GridTrackSpec>().toTypedArray())
    }
    // The range form first: its typed ranges keep row and column numbers out of it.
    member<GridConfigurationScope>("area(areaId, rows: IntRange, columns: IntRange)") { scope, a ->
        scope.area(areaId = a["areaId"] ?: Unit, rows = a.typed("rows", 1..1), columns = a.typed("columns", 1..1))
    }
    member<GridConfigurationScope>("area(areaId, row, column, rowSpan, columnSpan)") { scope, a ->
        scope.area(
            areaId = a["areaId"] ?: Unit,
            row = a.int("row", GridScope.GridIndexUnspecified),
            column = a.int("column", GridScope.GridIndexUnspecified),
            rowSpan = a.int("rowSpan", 1),
            columnSpan = a.int("columnSpan", 1),
        )
    }
    // `gap(all)` first: two positional arguments skip it.
    member<GridConfigurationScope>("gap(all)") { scope, a -> scope.gap(a.dp("all", 0.dp)) }
    member<GridConfigurationScope>("gap(row, column)") { scope, a -> scope.gap(a.dp("row", 0.dp), a.dp("column", 0.dp)) }
    member<GridConfigurationScope>("columnGap(gap)") { scope, a -> scope.columnGap(a.dp("gap", 0.dp)) }
    member<GridConfigurationScope>("rowGap(gap)") { scope, a -> scope.rowGap(a.dp("gap", 0.dp)) }
}

private fun Registry.basicTooltips() {
    type<BasicTooltipState>("BasicTooltipState")
    composable("rememberBasicTooltipState(initialIsVisible, isPersistent, mutatorMutex)") { a ->
        rememberBasicTooltipState(
            initialIsVisible = a.boolean("initialIsVisible", false),
            isPersistent = a.boolean("isPersistent", true),
            mutatorMutex = a.typed<MutatorMutex>("mutatorMutex", BasicTooltipDefaults.GlobalMutatorMutex),
        )
    }
    properties<BasicTooltipState>("isVisible" to { it.isVisible }, "isPersistent" to { it.isPersistent })
    suspendMember<BasicTooltipState>("show(mutatePriority)") { state, a ->
        state.show(a.typed("mutatePriority", MutatePriority.Default))
    }
    member<BasicTooltipState>("dismiss()") { state, _ -> state.dismiss() }
    member<BasicTooltipState>("onDispose()") { state, _ -> state.onDispose() }
    composable(
        "BasicTooltipBox(positionProvider, tooltip, state, modifier, focusable, enableUserInput, " +
            "propagateMinConstraints, content)",
    ) { a ->
        val tooltip = a.content("tooltip")
        val content = a.content()
        val positionProvider = a.typedOrNull<PopupPositionProvider>("positionProvider")
        val state = a.typedOrNull<BasicTooltipState>("state")
        if (positionProvider == null || state == null) {
            ErrorBox("BasicTooltipBox needs a positionProvider and a BasicTooltipState, e.g. rememberBasicTooltipState()")
        } else {
            BasicTooltipBox(
                positionProvider = positionProvider,
                tooltip = tooltip,
                state = state,
                modifier = a.modifier(),
                focusable = a.boolean("focusable", true),
                enableUserInput = a.boolean("enableUserInput", true),
                propagateMinConstraints = a.boolean("propagateMinConstraints", false),
            ) { content() }
        }
    }
}

private fun Registry.animationScopes() {
    composable("SharedTransitionScope(content)") { a ->
        val content = a.scopedContent1<SharedTransitionScope>()
        SharedTransitionScope { modifier -> content(modifier) }
    }
    composable("CapturedAnimatedVisibility(visibleState: MutableTransitionState, modifier, enter, exit, label, content)") { a ->
        val content = a.content()
        @Suppress("UNCHECKED_CAST")
        val state = a.typed<MutableTransitionState<*>>("visibleState", MutableTransitionState(true)) as MutableTransitionState<Boolean>
        CapturedAnimatedVisibility(
            visibleState = state,
            modifier = a.modifier(),
            enter = a.typed("enter", fadeIn() + expandIn()),
            exit = a.typed("exit", shrinkOut() + fadeOut()),
            label = a.string("label", "CapturedAnimatedVisibility"),
        ) { content() }
    }
    composable("CapturedAnimatedVisibility(visible, modifier, enter, exit, label, content)") { a ->
        val content = a.content()
        CapturedAnimatedVisibility(
            visible = a.boolean("visible", true),
            modifier = a.modifier(),
            enter = a.typed("enter", fadeIn() + expandIn()),
            exit = a.typed("exit", shrinkOut() + fadeOut()),
            label = a.string("label", "CapturedAnimatedVisibility"),
        ) { content() }
    }
}
