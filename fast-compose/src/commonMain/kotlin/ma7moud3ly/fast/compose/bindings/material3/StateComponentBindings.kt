@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package ma7moud3ly.fast.compose.bindings.material3

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.TargetedFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.CheckableDropdownMenuItem
import androidx.compose.material3.ExpandedDockedSearchBar
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.MenuItemShapes
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.RangeSliderState
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarState
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TextFieldLabelScope
import androidx.compose.material3.VerticalSlider
import androidx.compose.material3.carousel.CarouselDefaults
import androidx.compose.material3.carousel.CarouselItemScope
import androidx.compose.material3.carousel.CarouselState
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.HorizontalUncontainedCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.material3.rememberRangeSliderState
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.PopupProperties
import ma7moud3ly.fast.compose.interpreter.Args
import ma7moud3ly.fast.compose.interpreter.Registry

/** Marker for the enum `SearchBarValue`, which has no companion object. */
private object SearchBarValues

/** Parameters of the `TextField` and `OutlinedTextField` overloads that take a `TextFieldState`. */
private const val STATE_TEXT_FIELD_PARAMS =
    "(state: TextFieldState, modifier, enabled, readOnly, textStyle, *, label, placeholder, leadingIcon, trailingIcon, " +
        "prefix, suffix, supportingText, isError, inputTransformation, outputTransformation, keyboardOptions, " +
        "onKeyboardAction, lineLimits, scrollState, shape, colors)"

/** Parameters shared by the `ListItem` overloads without a headline, after their first parameters. */
private const val LIST_ITEM_PARAMS =
    "modifier, enabled, leadingContent, trailingContent, overlineContent, supportingContent, verticalAlignment"

/** Parameters shared by the clickable, selectable and checkable `ListItem` overloads, after [LIST_ITEM_PARAMS]. */
private const val CLICKABLE_LIST_ITEM_PARAMS =
    ", onLongClick, onLongClickLabel, shapes, colors, elevation, contentPadding, interactionSource, content)"

/**
 * The state-based Material components: `TextField(state = …)` and `OutlinedTextField(state = …)`, `Slider`,
 * `RangeSlider` and `VerticalSlider` with their states, the `SearchBarState` search bars, `ListItem` without a
 * headline, selectable and checkable menu items, and carousels.
 */
internal fun Registry.stateComponents() {
    stateTextFields()
    stateSliders()
    stateSearchBars()
    contentListItems()
    menuItems()
    carousels()
}

private fun Registry.stateTextFields() {
    composable("TextField" + STATE_TEXT_FIELD_PARAMS) { a -> StateTextField(a, outlined = false) }
    composable("OutlinedTextField" + STATE_TEXT_FIELD_PARAMS) { a -> StateTextField(a, outlined = true) }
}

@Composable
private fun StateTextField(a: Args, outlined: Boolean) {
    val state = a.typedOrNull<TextFieldState>("state") ?: rememberTextFieldState()
    val onKeyboardAction = a.action1OrNull("onKeyboardAction")
    val keyboardActionHandler = onKeyboardAction?.let { action ->
        KeyboardActionHandler { performDefault -> action(performDefault) }
    }
    val textStyle = a.typed("textStyle", LocalTextStyle.current)
    val label = a.scopedContentOrNull<TextFieldLabelScope>("label")
    val scrollState = a.typedOrNull<ScrollState>("scrollState") ?: rememberScrollState()
    if (outlined) {
        OutlinedTextField(
            state = state, modifier = a.modifier(), enabled = a.boolean("enabled", true),
            readOnly = a.boolean("readOnly", false), textStyle = textStyle, label = label,
            placeholder = a.contentOrNull("placeholder"), leadingIcon = a.contentOrNull("leadingIcon"),
            trailingIcon = a.contentOrNull("trailingIcon"), prefix = a.contentOrNull("prefix"),
            suffix = a.contentOrNull("suffix"), supportingText = a.contentOrNull("supportingText"),
            isError = a.boolean("isError", false),
            inputTransformation = a.typedOrNull<InputTransformation>("inputTransformation"),
            outputTransformation = a.typedOrNull<OutputTransformation>("outputTransformation"),
            keyboardOptions = a.typed("keyboardOptions", KeyboardOptions.Default),
            onKeyboardAction = keyboardActionHandler,
            lineLimits = a.typed("lineLimits", TextFieldLineLimits.Default),
            scrollState = scrollState,
            shape = a.typed<Shape>("shape", OutlinedTextFieldDefaults.shape),
            colors = a.typed("colors", OutlinedTextFieldDefaults.colors()),
        )
    } else {
        TextField(
            state = state, modifier = a.modifier(), enabled = a.boolean("enabled", true),
            readOnly = a.boolean("readOnly", false), textStyle = textStyle, label = label,
            placeholder = a.contentOrNull("placeholder"), leadingIcon = a.contentOrNull("leadingIcon"),
            trailingIcon = a.contentOrNull("trailingIcon"), prefix = a.contentOrNull("prefix"),
            suffix = a.contentOrNull("suffix"), supportingText = a.contentOrNull("supportingText"),
            isError = a.boolean("isError", false),
            inputTransformation = a.typedOrNull<InputTransformation>("inputTransformation"),
            outputTransformation = a.typedOrNull<OutputTransformation>("outputTransformation"),
            keyboardOptions = a.typed("keyboardOptions", KeyboardOptions.Default),
            onKeyboardAction = keyboardActionHandler,
            lineLimits = a.typed("lineLimits", TextFieldLineLimits.Default),
            scrollState = scrollState,
            shape = a.typed<Shape>("shape", TextFieldDefaults.shape),
            colors = a.typed("colors", TextFieldDefaults.colors()),
        )
    }
}

private fun Registry.stateSliders() {
    // Without `onValueChange`, as in Material 3 before 1.13, the slider updates its state.
    composable("Slider(state: SliderState, onValueChange, modifier, enabled, onValueChangeFinished, colors, interactionSource, thumb, track)") { a ->
        val state = a.typedOrNull<SliderState>("state") ?: rememberSliderState()
        val onValueChange = a.action1OrNull("onValueChange")
        val enabled = a.boolean("enabled", true)
        val colors = a.typed("colors", SliderDefaults.colors())
        val interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource") ?: remember { MutableInteractionSource() }
        val thumb = a.content1("thumb")
        val track = a.content1("track")
        val hasThumb = a.has("thumb")
        val hasTrack = a.has("track")
        Slider(
            state = state,
            onValueChange = { value: Float ->
                if (onValueChange != null) {
                    onValueChange(value)
                } else {
                    state.value = value
                }
            },
            modifier = a.modifier(),
            enabled = enabled,
            onValueChangeFinished = a.actionOrNull("onValueChangeFinished"),
            colors = colors,
            interactionSource = interactionSource,
            thumb = { sliderState ->
                if (hasThumb) thumb(sliderState) else SliderDefaults.Thumb(interactionSource = interactionSource, colors = colors, enabled = enabled)
            },
            track = { sliderState ->
                if (hasTrack) track(sliderState) else SliderDefaults.Track(colors = colors, enabled = enabled, sliderState = sliderState)
            },
        )
    }
    composable("VerticalSlider(state, onValueChange, modifier, enabled, onValueChangeFinished, topToBottom, colors, interactionSource, thumb, track)") { a ->
        val state = a.typedOrNull<SliderState>("state") ?: rememberSliderState()
        val onValueChange = a.action1OrNull("onValueChange")
        val enabled = a.boolean("enabled", true)
        val colors = a.typed("colors", SliderDefaults.colors())
        val interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource") ?: remember { MutableInteractionSource() }
        val thumb = a.content1("thumb")
        val track = a.content1("track")
        val hasThumb = a.has("thumb")
        val hasTrack = a.has("track")
        VerticalSlider(
            state = state,
            onValueChange = { value: Float ->
                if (onValueChange != null) {
                    onValueChange(value)
                } else {
                    state.value = value
                }
            },
            modifier = a.modifier(),
            enabled = enabled,
            onValueChangeFinished = a.actionOrNull("onValueChangeFinished"),
            topToBottom = a.boolean("topToBottom", true),
            colors = colors,
            interactionSource = interactionSource,
            thumb = { sliderState ->
                if (hasThumb) {
                    thumb(sliderState)
                } else {
                    SliderDefaults.Thumb(interactionSource = interactionSource, isVertical = true, colors = colors, enabled = enabled)
                }
            },
            track = { sliderState ->
                if (hasTrack) {
                    track(sliderState)
                } else {
                    SliderDefaults.Track(colors = colors, enabled = enabled, sliderState = sliderState, trackCornerSize = Dp.Unspecified)
                }
            },
        )
    }
    composable(
        "RangeSlider(state: RangeSliderState, onValueChange, modifier, enabled, onValueChangeFinished, colors, " +
            "startThumbInteractionSource, endThumbInteractionSource, startThumb, endThumb, track)",
    ) { a ->
        val state = a.typedOrNull<RangeSliderState>("state") ?: rememberRangeSliderState()
        val onValueChange = a.action1OrNull("onValueChange")
        val enabled = a.boolean("enabled", true)
        val colors = a.typed("colors", SliderDefaults.colors())
        val startSource = a.typedOrNull<MutableInteractionSource>("startThumbInteractionSource") ?: remember { MutableInteractionSource() }
        val endSource = a.typedOrNull<MutableInteractionSource>("endThumbInteractionSource") ?: remember { MutableInteractionSource() }
        val startThumb = a.content1("startThumb")
        val endThumb = a.content1("endThumb")
        val track = a.content1("track")
        val hasStart = a.has("startThumb")
        val hasEnd = a.has("endThumb")
        val hasTrack = a.has("track")
        RangeSlider(
            state = state,
            onValueChange = { range: ClosedFloatingPointRange<Float> ->
                if (onValueChange != null) {
                    onValueChange(range)
                } else {
                    state.startValue = range.start
                    state.endValue = range.endInclusive
                }
            },
            modifier = a.modifier(),
            enabled = enabled,
            onValueChangeFinished = a.actionOrNull("onValueChangeFinished"),
            colors = colors,
            startThumbInteractionSource = startSource,
            endThumbInteractionSource = endSource,
            startThumb = { rangeState ->
                if (hasStart) startThumb(rangeState) else SliderDefaults.Thumb(interactionSource = startSource, colors = colors, enabled = enabled)
            },
            endThumb = { rangeState ->
                if (hasEnd) endThumb(rangeState) else SliderDefaults.Thumb(interactionSource = endSource, colors = colors, enabled = enabled)
            },
            track = { rangeState ->
                if (hasTrack) track(rangeState) else SliderDefaults.Track(colors = colors, enabled = enabled, rangeSliderState = rangeState)
            },
        )
    }
    composable("rememberSliderState(value, steps, trackRange)") { a ->
        rememberSliderState(
            value = a.float("value", 0f),
            steps = a.int("steps", 0),
            trackRange = a.floatRange("trackRange"),
        )
    }
    composable("rememberRangeSliderState(startValue, endValue, steps, trackRange)") { a ->
        rememberRangeSliderState(
            startValue = a.float("startValue", 0f),
            endValue = a.float("endValue", 1f),
            steps = a.int("steps", 0),
            trackRange = a.floatRange("trackRange"),
        )
    }
    type<SliderState>("SliderState")
    properties<SliderState>("value" to { it.value }, "steps" to { it.steps }, "trackRange" to { it.trackRange })
    setter<SliderState>("value") { state, value -> (value as? Number)?.let { state.value = it.toFloat() } }
    type<RangeSliderState>("RangeSliderState")
    properties<RangeSliderState>(
        "startValue" to { it.startValue },
        "endValue" to { it.endValue },
        "steps" to { it.steps },
        "trackRange" to { it.trackRange },
    )
    setter<RangeSliderState>("startValue") { state, value -> (value as? Number)?.let { state.startValue = it.toFloat() } }
    setter<RangeSliderState>("endValue") { state, value -> (value as? Number)?.let { state.endValue = it.toFloat() } }
}

private fun Registry.stateSearchBars() {
    composable("SearchBar(state: SearchBarState, inputField, modifier, shape, colors, tonalElevation, shadowElevation)") { a ->
        SearchBar(
            state = a.typedOrNull<SearchBarState>("state") ?: rememberSearchBarState(),
            inputField = a.content("inputField"),
            modifier = a.modifier(),
            shape = a.typed<Shape>("shape", SearchBarDefaults.inputFieldShape),
            colors = a.typed("colors", SearchBarDefaults.colors()),
            tonalElevation = a.dp("tonalElevation", SearchBarDefaults.TonalElevation),
            shadowElevation = a.dp("shadowElevation", SearchBarDefaults.ShadowElevation),
        )
    }
    composable(
        "ExpandedFullScreenSearchBar(state, inputField, modifier, collapsedShape, colors, tonalElevation, shadowElevation, " +
            "windowInsets, properties, content)",
    ) { a ->
        val content = a.scopedContent<ColumnScope>()
        ExpandedFullScreenSearchBar(
            state = a.typedOrNull<SearchBarState>("state") ?: rememberSearchBarState(),
            inputField = a.content("inputField"),
            modifier = a.modifier(),
            collapsedShape = a.typed<Shape>("collapsedShape", SearchBarDefaults.inputFieldShape),
            colors = a.typed("colors", SearchBarDefaults.colors()),
            tonalElevation = a.dp("tonalElevation", SearchBarDefaults.TonalElevation),
            shadowElevation = a.dp("shadowElevation", SearchBarDefaults.ShadowElevation),
            windowInsets = a.fullScreenInsets(),
            properties = a.typed("properties", DialogProperties()),
        ) { content() }
    }
    composable("ExpandedDockedSearchBar(state, inputField, modifier, shape, colors, tonalElevation, shadowElevation, properties, content)") { a ->
        val content = a.scopedContent<ColumnScope>()
        ExpandedDockedSearchBar(
            state = a.typedOrNull<SearchBarState>("state") ?: rememberSearchBarState(),
            inputField = a.content("inputField"),
            modifier = a.modifier(),
            shape = a.typed<Shape>("shape", SearchBarDefaults.dockedShape),
            colors = a.typed("colors", SearchBarDefaults.colors()),
            tonalElevation = a.dp("tonalElevation", SearchBarDefaults.TonalElevation),
            shadowElevation = a.dp("shadowElevation", SearchBarDefaults.ShadowElevation),
            properties = a.typed("properties", PopupProperties(focusable = true, clippingEnabled = false)),
        ) { content() }
    }
    composableMember<SearchBarDefaults>(
        "InputField(textFieldState: TextFieldState, searchBarState, onSearch, modifier, enabled, readOnly, textStyle, " +
            "placeholder, leadingIcon, trailingIcon, prefix, suffix, inputTransformation, outputTransformation, " +
            "scrollState, shape, colors, interactionSource, *, keyboardOptions, lineLimits)",
    ) { _, a ->
        val onSearch = a.action1("onSearch")
        SearchBarDefaults.InputField(
            textFieldState = a.typedOrNull<TextFieldState>("textFieldState") ?: rememberTextFieldState(),
            searchBarState = a.typedOrNull<SearchBarState>("searchBarState") ?: rememberSearchBarState(),
            onSearch = { query: String -> onSearch(query) },
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            readOnly = a.boolean("readOnly", false),
            textStyle = a.typed("textStyle", LocalTextStyle.current),
            placeholder = a.contentOrNull("placeholder"),
            leadingIcon = a.contentOrNull("leadingIcon"),
            trailingIcon = a.contentOrNull("trailingIcon"),
            prefix = a.contentOrNull("prefix"),
            suffix = a.contentOrNull("suffix"),
            inputTransformation = a.typedOrNull<InputTransformation>("inputTransformation"),
            outputTransformation = a.typedOrNull<OutputTransformation>("outputTransformation"),
            scrollState = a.typedOrNull<ScrollState>("scrollState") ?: rememberScrollState(),
            shape = a.typed<Shape>("shape", SearchBarDefaults.inputFieldShape),
            colors = a.typed("colors", SearchBarDefaults.inputFieldColors()),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
            keyboardOptions = a.typed("keyboardOptions", KeyboardOptions.Default),
            lineLimits = a.typed("lineLimits", TextFieldLineLimits.SingleLine),
        )
    }
    // The animations' defaults are Material motion tokens, so they are passed only when both are given.
    composable("rememberSearchBarState(initialValue, animationSpecForExpand, animationSpecForCollapse)") { a ->
        val initialValue = a.typed("initialValue", SearchBarValue.Collapsed)
        val expand = a.typedOrNull<AnimationSpec<Float>>("animationSpecForExpand")
        val collapse = a.typedOrNull<AnimationSpec<Float>>("animationSpecForCollapse")
        if (expand != null && collapse != null) {
            rememberSearchBarState(initialValue, expand, collapse)
        } else {
            rememberSearchBarState(initialValue = initialValue)
        }
    }
    value("SearchBarValue", SearchBarValues)
    constants<SearchBarValues>("Collapsed" to SearchBarValue.Collapsed, "Expanded" to SearchBarValue.Expanded)
    type<SearchBarState>("SearchBarState")
    properties<SearchBarState>(
        "currentValue" to { it.currentValue },
        "targetValue" to { it.targetValue },
        "isAnimating" to { it.isAnimating },
        "progress" to { it.progress },
    )
    suspendMember<SearchBarState>("animateToExpanded()") { state, _ -> state.animateToExpanded() }
    suspendMember<SearchBarState>("animateToCollapsed()") { state, _ -> state.animateToCollapsed() }
}

/**
 * `ListItem` without a headline. The overloads are told apart by their parameter names, so the one with the fewest
 * comes first and the deprecated headline overload, bound with the other lists, last.
 */
private fun Registry.contentListItems() {
    composable("ListItem(modifier: Modifier, enabled, leadingContent, trailingContent, overlineContent, supportingContent, verticalAlignment, shapes, colors, elevation, contentPadding, content)") { a ->
        ListItem(
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            leadingContent = a.contentOrNull("leadingContent"),
            trailingContent = a.contentOrNull("trailingContent"),
            overlineContent = a.contentOrNull("overlineContent"),
            supportingContent = a.contentOrNull("supportingContent"),
            verticalAlignment = a.typed<Alignment.Vertical>("verticalAlignment", ListItemDefaults.verticalAlignment()),
            shapes = a.typed("shapes", ListItemDefaults.shapes()),
            colors = a.typed("colors", ListItemDefaults.colors()),
            elevation = a.typed("elevation", ListItemDefaults.elevation()),
            contentPadding = a.typed<PaddingValues>("contentPadding", ListItemDefaults.ContentPadding),
            content = a.content(),
        )
    }
    composable("ListItem(onClick, " + LIST_ITEM_PARAMS + CLICKABLE_LIST_ITEM_PARAMS) { a ->
        ListItem(
            onClick = a.action("onClick"),
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            leadingContent = a.contentOrNull("leadingContent"),
            trailingContent = a.contentOrNull("trailingContent"),
            overlineContent = a.contentOrNull("overlineContent"),
            supportingContent = a.contentOrNull("supportingContent"),
            verticalAlignment = a.typed<Alignment.Vertical>("verticalAlignment", ListItemDefaults.verticalAlignment()),
            onLongClick = a.actionOrNull("onLongClick"),
            onLongClickLabel = a.stringOrNull("onLongClickLabel"),
            shapes = a.typed("shapes", ListItemDefaults.shapes()),
            colors = a.typed("colors", ListItemDefaults.colors()),
            elevation = a.typed("elevation", ListItemDefaults.elevation()),
            contentPadding = a.typed<PaddingValues>("contentPadding", ListItemDefaults.ContentPadding),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
            content = a.content(),
        )
    }
    composable("ListItem(selected, onClick, " + LIST_ITEM_PARAMS + CLICKABLE_LIST_ITEM_PARAMS) { a ->
        ListItem(
            selected = a.boolean("selected", false),
            onClick = a.action("onClick"),
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            leadingContent = a.contentOrNull("leadingContent"),
            trailingContent = a.contentOrNull("trailingContent"),
            overlineContent = a.contentOrNull("overlineContent"),
            supportingContent = a.contentOrNull("supportingContent"),
            verticalAlignment = a.typed<Alignment.Vertical>("verticalAlignment", ListItemDefaults.verticalAlignment()),
            onLongClick = a.actionOrNull("onLongClick"),
            onLongClickLabel = a.stringOrNull("onLongClickLabel"),
            shapes = a.typed("shapes", ListItemDefaults.shapes()),
            colors = a.typed("colors", ListItemDefaults.colors()),
            elevation = a.typed("elevation", ListItemDefaults.elevation()),
            contentPadding = a.typed<PaddingValues>("contentPadding", ListItemDefaults.ContentPadding),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
            content = a.content(),
        )
    }
    composable("ListItem(checked, onCheckedChange, " + LIST_ITEM_PARAMS + CLICKABLE_LIST_ITEM_PARAMS) { a ->
        val onCheckedChange = a.action1("onCheckedChange")
        ListItem(
            checked = a.boolean("checked", false),
            onCheckedChange = { checked: Boolean -> onCheckedChange(checked) },
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            leadingContent = a.contentOrNull("leadingContent"),
            trailingContent = a.contentOrNull("trailingContent"),
            overlineContent = a.contentOrNull("overlineContent"),
            supportingContent = a.contentOrNull("supportingContent"),
            verticalAlignment = a.typed<Alignment.Vertical>("verticalAlignment", ListItemDefaults.verticalAlignment()),
            onLongClick = a.actionOrNull("onLongClick"),
            onLongClickLabel = a.stringOrNull("onLongClickLabel"),
            shapes = a.typed("shapes", ListItemDefaults.shapes()),
            colors = a.typed("colors", ListItemDefaults.colors()),
            elevation = a.typed("elevation", ListItemDefaults.elevation()),
            contentPadding = a.typed<PaddingValues>("contentPadding", ListItemDefaults.ContentPadding),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
            content = a.content(),
        )
    }
}

/** The `windowInsets: @Composable () -> WindowInsets` of a full-screen search bar, by default the full-screen insets. */
private fun Args.fullScreenInsets(): @Composable () -> WindowInsets {
    if (lambda("windowInsets") == null) return { SearchBarDefaults.fullScreenWindowInsets }
    val insets = composableCalculation("windowInsets")
    return { insets() as? WindowInsets ?: SearchBarDefaults.fullScreenWindowInsets }
}

private fun Registry.menuItems() {
    composable(
        "SelectableDropdownMenuItem(selected, onClick, text, shapes, modifier, leadingIcon, selectedLeadingIcon, " +
            "trailingContent, supportingText, enabled, colors, horizontalArrangement, contentPadding, interactionSource)",
    ) { a ->
        SelectableDropdownMenuItem(
            selected = a.boolean("selected", false),
            onClick = a.action("onClick"),
            text = a.content("text"),
            shapes = a.typedOrNull<MenuItemShapes>("shapes") ?: MenuDefaults.itemShapes(),
            modifier = a.modifier(),
            leadingIcon = a.contentOrNull("leadingIcon"),
            selectedLeadingIcon = a.contentOrNull("selectedLeadingIcon"),
            trailingContent = a.contentOrNull("trailingContent"),
            supportingText = a.contentOrNull("supportingText"),
            enabled = a.boolean("enabled", true),
            colors = a.typed("colors", MenuDefaults.selectableItemColors()),
            horizontalArrangement = a.typed<Arrangement.Horizontal>(
                "horizontalArrangement",
                MenuDefaults.DropdownMenuItemHorizontalArrangement,
            ),
            contentPadding = a.typed<PaddingValues>("contentPadding", MenuDefaults.DropdownMenuSelectableItemContentPadding),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        )
    }
    composable(
        "CheckableDropdownMenuItem(checked, onCheckedChange, text, shapes, modifier, leadingIcon, checkedLeadingIcon, " +
            "trailingContent, supportingText, enabled, colors, horizontalArrangement, contentPadding, interactionSource)",
    ) { a ->
        val onCheckedChange = a.action1("onCheckedChange")
        CheckableDropdownMenuItem(
            checked = a.boolean("checked", false),
            onCheckedChange = { checked: Boolean -> onCheckedChange(checked) },
            text = a.content("text"),
            shapes = a.typedOrNull<MenuItemShapes>("shapes") ?: MenuDefaults.itemShapes(),
            modifier = a.modifier(),
            leadingIcon = a.contentOrNull("leadingIcon"),
            checkedLeadingIcon = a.contentOrNull("checkedLeadingIcon"),
            trailingContent = a.contentOrNull("trailingContent"),
            supportingText = a.contentOrNull("supportingText"),
            enabled = a.boolean("enabled", true),
            colors = a.typed("colors", MenuDefaults.selectableItemColors()),
            horizontalArrangement = a.typed<Arrangement.Horizontal>(
                "horizontalArrangement",
                MenuDefaults.DropdownMenuItemHorizontalArrangement,
            ),
            contentPadding = a.typed<PaddingValues>("contentPadding", MenuDefaults.DropdownMenuSelectableItemContentPadding),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
        )
    }
    value("MenuDefaults", MenuDefaults)
    composableMember<MenuDefaults>("DropdownMenuGroupLabel(modifier, contentAlignment, padding, content)") { _, a ->
        val content = a.content()
        MenuDefaults.DropdownMenuGroupLabel(
            modifier = a.modifier(),
            contentAlignment = a.typed<Alignment>("contentAlignment", Alignment.CenterStart),
            padding = a.typed<PaddingValues>("padding", MenuDefaults.DropdownMenuGroupLabelHorizontalPadding),
        ) { content() }
    }
    composableMember<MenuDefaults>("itemShape(index, count)") { _, a ->
        MenuDefaults.itemShape(a.int("index", 0), a.int("count", 1))
    }
    composableMember<MenuDefaults>("itemShapes()") { _, _ -> MenuDefaults.itemShapes() }
}

private fun Registry.carousels() {
    composable(
        "HorizontalMultiBrowseCarousel(state, preferredItemWidth, modifier, itemSpacing, flingBehavior, userScrollEnabled, " +
            "minSmallItemWidth, maxSmallItemWidth, contentPadding, content)",
    ) { a ->
        val content = a.scopedContent1<CarouselItemScope>()
        val state = a.typedOrNull<CarouselState>("state") ?: rememberCarouselState { 0 }
        HorizontalMultiBrowseCarousel(
            state = state,
            preferredItemWidth = a.dp("preferredItemWidth", 200.dp),
            modifier = a.modifier(),
            itemSpacing = a.dp("itemSpacing", 0.dp),
            flingBehavior = a.typedOrNull<TargetedFlingBehavior>("flingBehavior") ?: CarouselDefaults.singleAdvanceFlingBehavior(state = state),
            userScrollEnabled = a.boolean("userScrollEnabled", true),
            minSmallItemWidth = a.dp("minSmallItemWidth", CarouselDefaults.MinSmallItemSize),
            maxSmallItemWidth = a.dp("maxSmallItemWidth", CarouselDefaults.MaxSmallItemSize),
            contentPadding = a.typed<PaddingValues>("contentPadding", PaddingValues(0.dp)),
        ) { index -> content(index) }
    }
    composable(
        "HorizontalUncontainedCarousel(state, itemWidth, modifier, itemSpacing, flingBehavior, userScrollEnabled, contentPadding, content)",
    ) { a ->
        val content = a.scopedContent1<CarouselItemScope>()
        HorizontalUncontainedCarousel(
            state = a.typedOrNull<CarouselState>("state") ?: rememberCarouselState { 0 },
            itemWidth = a.dp("itemWidth", 200.dp),
            modifier = a.modifier(),
            itemSpacing = a.dp("itemSpacing", 0.dp),
            flingBehavior = a.typedOrNull<TargetedFlingBehavior>("flingBehavior") ?: CarouselDefaults.noSnapFlingBehavior(),
            userScrollEnabled = a.boolean("userScrollEnabled", true),
            contentPadding = a.typed<PaddingValues>("contentPadding", PaddingValues(0.dp)),
        ) { index -> content(index) }
    }
    composable("rememberCarouselState(initialItem, itemCount)") { a ->
        val itemCount = a.calculation("itemCount")
        rememberCarouselState(initialItem = a.int("initialItem", 0)) { (itemCount() as? Number)?.toInt() ?: 0 }
    }
    type<CarouselState>("CarouselState")
    properties<CarouselState>("currentItem" to { it.currentItem }, "isScrollInProgress" to { it.isScrollInProgress })
    suspendMember<CarouselState>("animateScrollToItem(item, animationSpec)") { state, a ->
        state.animateScrollToItem(a.int("item", 0), a.typed<AnimationSpec<Float>>("animationSpec", spring()))
    }
    suspendMember<CarouselState>("scrollToItem(item)") { state, a -> state.scrollToItem(a.int("item", 0)) }
    // Members of CarouselItemScope on Modifier, inside a carousel's items.
    composableMember<Modifier>("maskClip(shape)") { modifier, a ->
        val scope = a.receiver<CarouselItemScope>()
        val shape = a.typed<Shape>("shape", RectangleShape)
        if (scope == null) {
            modifier.also { a.warn("Modifier.maskClip is only available in a carousel item; it is left out") }
        } else {
            with(scope) { modifier.maskClip(shape) }
        }
    }
    composableMember<Modifier>("maskBorder(border, shape)") { modifier, a ->
        val scope = a.receiver<CarouselItemScope>()
        val border = a.typedOrNull<BorderStroke>("border")
        val shape = a.typed<Shape>("shape", RectangleShape)
        if (scope == null || border == null) {
            modifier.also { a.warn("Modifier.maskBorder needs a border in a carousel item; it is left out") }
        } else {
            with(scope) { modifier.maskBorder(border, shape) }
        }
    }
}
