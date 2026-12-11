@file:OptIn(ExperimentalMaterial3Api::class)

package ma7moud3ly.fast.compose.bindings.material3

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerFormatter
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DateRangePickerState
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxDefaults
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TextFieldLabelScope
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimeInputDefaults
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerLayoutType
import androidx.compose.material3.TimePickerSelectionMode
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.input.KeyboardType
import ma7moud3ly.fast.compose.interpreter.Args
import ma7moud3ly.fast.compose.interpreter.Registry

/** Marker for the enum `SwipeToDismissBoxValue`, which has no companion object. */
private object SwipeToDismissBoxValues

/**
 * `SwipeToDismissBox` with its state, `TimePicker` and `TimeInput` with `TimePickerState`, `DateRangePicker` with
 * `DateRangePickerState`, and the password fields `SecureTextField` and `OutlinedSecureTextField`.
 */
internal fun Registry.pickerExtras() {
    swipeToDismiss()
    timePickers()
    dateRangePicker()
    secureTextFields()
}

private fun Registry.swipeToDismiss() {
    type<SwipeToDismissBoxState>("SwipeToDismissBoxState")
    value("SwipeToDismissBoxValue", SwipeToDismissBoxValues)
    constants<SwipeToDismissBoxValues>(
        "StartToEnd" to SwipeToDismissBoxValue.StartToEnd,
        "EndToStart" to SwipeToDismissBoxValue.EndToStart,
        "Settled" to SwipeToDismissBoxValue.Settled,
    )
    composable("rememberSwipeToDismissBoxState(initialValue, positionalThreshold)") { a ->
        rememberSwipeToDismissBoxState(
            initialValue = a.typed("initialValue", SwipeToDismissBoxValue.Settled),
            positionalThreshold = a.positionalThreshold() ?: SwipeToDismissBoxDefaults.positionalThreshold,
        )
    }
    // The deprecated form with `confirmValueChange`, still in older code.
    composable("rememberSwipeToDismissBoxState(initialValue, confirmValueChange, positionalThreshold)") { a ->
        val confirm = a.function1("confirmValueChange")
        @Suppress("DEPRECATION")
        val state = rememberSwipeToDismissBoxState(
            initialValue = a.typed("initialValue", SwipeToDismissBoxValue.Settled),
            confirmValueChange = { value -> confirm(value) as? Boolean ?: true },
            positionalThreshold = a.positionalThreshold() ?: SwipeToDismissBoxDefaults.positionalThreshold,
        )
        state
    }
    properties<SwipeToDismissBoxState>(
        "currentValue" to { it.currentValue },
        "targetValue" to { it.targetValue },
        "settledValue" to { it.settledValue },
        "dismissDirection" to { it.dismissDirection },
        "progress" to { it.progress },
    )
    suspendMember<SwipeToDismissBoxState>("dismiss(direction)") { state, a ->
        state.dismiss(a.typed("direction", SwipeToDismissBoxValue.EndToStart))
    }
    suspendMember<SwipeToDismissBoxState>("snapTo(targetValue)") { state, a ->
        state.snapTo(a.typed("targetValue", SwipeToDismissBoxValue.Settled))
    }
    suspendMember<SwipeToDismissBoxState>("reset") { state, _ -> state.reset() }
    composable(
        "SwipeToDismissBox(state, backgroundContent, modifier, enableDismissFromStartToEnd, enableDismissFromEndToStart, " +
            "gesturesEnabled, onDismiss, content)",
    ) { a ->
        val state = a.typedOrNull<SwipeToDismissBoxState>("state") ?: rememberSwipeToDismissBoxState()
        val background = a.scopedContent<RowScope>("backgroundContent")
        val content = a.scopedContent<RowScope>()
        val onDismiss = a.action1OrNull("onDismiss")
        SwipeToDismissBox(
            state = state,
            backgroundContent = { background() },
            modifier = a.modifier(),
            enableDismissFromStartToEnd = a.boolean("enableDismissFromStartToEnd", true),
            enableDismissFromEndToStart = a.boolean("enableDismissFromEndToStart", true),
            gesturesEnabled = a.boolean("gesturesEnabled", true),
            onDismiss = { value -> onDismiss?.invoke(value) },
        ) { content() }
    }
}

/** `positionalThreshold`, a function of the total distance, if passed. */
private fun Args.positionalThreshold(): ((Float) -> Float)? {
    if (lambda("positionalThreshold") == null) return null
    val threshold = function1("positionalThreshold")
    return { total -> (threshold(total) as? Number)?.toFloat() ?: (total / 2) }
}

private fun Registry.timePickers() {
    type<TimePickerState>("TimePickerState")
    value("TimePickerSelectionMode", TimePickerSelectionMode.Companion)
    constants<TimePickerSelectionMode.Companion>("Hour" to TimePickerSelectionMode.Hour, "Minute" to TimePickerSelectionMode.Minute)
    value("TimePickerLayoutType", TimePickerLayoutType.Companion)
    constants<TimePickerLayoutType.Companion>("Horizontal" to TimePickerLayoutType.Horizontal, "Vertical" to TimePickerLayoutType.Vertical)
    function("TimePickerState(initialHour, initialMinute, is24Hour, initialSelection)") { a ->
        TimePickerState(
            initialHour = a.int("initialHour", 0),
            initialMinute = a.int("initialMinute", 0),
            is24Hour = a.boolean("is24Hour", false),
            initialSelection = a.typed("initialSelection", TimePickerSelectionMode.Hour),
        )
    }
    composable("rememberTimePickerState(initialHour, initialMinute, is24Hour)") { a ->
        val hour = a.int("initialHour", 0)
        val minute = a.int("initialMinute", 0)
        // Without `is24Hour`, the system's time format decides, as in Compose.
        if (a.has("is24Hour")) rememberTimePickerState(hour, minute, a.boolean("is24Hour", false)) else rememberTimePickerState(hour, minute)
    }
    properties<TimePickerState>(
        "hour" to { it.hour },
        "minute" to { it.minute },
        "is24hour" to { it.is24hour },
        "selection" to { it.selection },
        "hourInput" to { it.hourInput },
        "minuteInput" to { it.minuteInput },
    )
    value("TimePickerDefaults", TimePickerDefaults)
    composableMember<TimePickerDefaults>("colors") { d, _ -> d.colors() }
    composableMember<TimePickerDefaults>("vibrantColors") { d, _ -> d.vibrantColors() }
    composableMember<TimePickerDefaults>("shapes") { d, _ -> d.shapes() }
    composableMember<TimePickerDefaults>("layoutType") { d, _ -> d.layoutType() }
    value("TimeInputDefaults", TimeInputDefaults)
    composableMember<TimeInputDefaults>("colors") { d, _ -> d.colors() }
    composableMember<TimeInputDefaults>("vibrantColors") { d, _ -> d.vibrantColors() }
    composableMember<TimeInputDefaults>("shapes") { d, _ -> d.shapes() }

    // Without `shapes` first: a `Modifier` as the second argument picks it.
    composable("TimePicker(state, modifier: Modifier, colors, layoutType)") { a ->
        TimePicker(
            state = a.timePickerState(),
            modifier = a.modifier(),
            colors = a.typed("colors", TimePickerDefaults.colors()),
            layoutType = a.typed("layoutType", TimePickerDefaults.layoutType()),
        )
    }
    composable("TimePicker(state, shapes, modifier, colors, layoutType)") { a ->
        TimePicker(
            state = a.timePickerState(),
            shapes = a.typed("shapes", TimePickerDefaults.shapes()),
            modifier = a.modifier(),
            colors = a.typed("colors", TimePickerDefaults.colors()),
            layoutType = a.typed("layoutType", TimePickerDefaults.layoutType()),
        )
    }
    composable("TimeInput(state, modifier: Modifier, colors)") { a ->
        TimeInput(
            state = a.timePickerState(),
            modifier = a.modifier(),
            colors = a.typed("colors", TimeInputDefaults.colors()),
        )
    }
    composable("TimeInput(state, shapes, toggle, modifier, colors)") { a ->
        val state = a.timePickerState()
        val shapes = a.typed("shapes", TimeInputDefaults.shapes())
        val colors = a.typed("colors", TimeInputDefaults.colors())
        val toggle = a.contentOrNull("toggle")
        if (toggle != null) {
            TimeInput(state = state, shapes = shapes, toggle = toggle, modifier = a.modifier(), colors = colors)
        } else {
            TimeInput(state = state, shapes = shapes, modifier = a.modifier(), colors = colors)
        }
    }
}

@Composable
private fun Args.timePickerState(): TimePickerState = typedOrNull<TimePickerState>("state") ?: rememberTimePickerState()

private fun Registry.dateRangePicker() {
    type<DateRangePickerState>("DateRangePickerState")
    type<SelectableDates>("SelectableDates")
    composable(
        "rememberDateRangePickerState(initialSelectedStartDateMillis, initialSelectedEndDateMillis, " +
            "initialDisplayedMonthMillis, yearRange, initialDisplayMode, selectableDates)",
    ) { a ->
        val start = a.typedOrNull<Number>("initialSelectedStartDateMillis")?.toLong()
        val displayedMonth = if (a.has("initialDisplayedMonthMillis")) a.typedOrNull<Number>("initialDisplayedMonthMillis")?.toLong() else start
        rememberDateRangePickerState(
            initialSelectedStartDateMillis = start,
            initialSelectedEndDateMillis = a.typedOrNull<Number>("initialSelectedEndDateMillis")?.toLong(),
            initialDisplayedMonthMillis = displayedMonth,
            yearRange = a.typed("yearRange", DatePickerDefaults.YearRange),
            initialDisplayMode = a.typed("initialDisplayMode", DisplayMode.Picker),
            selectableDates = a.typed("selectableDates", DatePickerDefaults.AllDates),
        )
    }
    properties<DateRangePickerState>(
        "selectedStartDateMillis" to { it.selectedStartDateMillis },
        "selectedEndDateMillis" to { it.selectedEndDateMillis },
        "displayedMonthMillis" to { it.displayedMonthMillis },
        "displayMode" to { it.displayMode },
        "yearRange" to { it.yearRange },
    )
    member<DateRangePickerState>("setSelection(startDateMillis, endDateMillis)") { state, a ->
        state.setSelection(
            a.typedOrNull<Number>("startDateMillis")?.toLong(),
            a.typedOrNull<Number>("endDateMillis")?.toLong(),
        )
    }
    composable("DateRangePicker(state, modifier, dateFormatter, colors, title, headline, showModeToggle, focusRequester)") { a ->
        DateRangePickerWithSlots(a)
    }
}

/** Keeps Compose's default `title` and `headline` slots unless they are passed. */
@Composable
private fun DateRangePickerWithSlots(a: Args) {
    val state = a.typedOrNull<DateRangePickerState>("state") ?: rememberDateRangePickerState()
    val modifier = a.modifier()
    val formatter = a.typedOrNull<DatePickerFormatter>("dateFormatter") ?: remember { DatePickerDefaults.dateFormatter() }
    val colors = a.typed("colors", DatePickerDefaults.colors())
    val showModeToggle = a.boolean("showModeToggle", true)
    val focusRequester = a.typedOrNull<FocusRequester>("focusRequester") ?: remember { FocusRequester() }
    val title = a.contentOrNull("title")
    val headline = a.contentOrNull("headline")
    when {
        a.has("title") && a.has("headline") -> DateRangePicker(
            state, modifier, formatter, colors, title = title, headline = headline,
            showModeToggle = showModeToggle, focusRequester = focusRequester,
        )
        a.has("title") -> DateRangePicker(
            state, modifier, formatter, colors, title = title, showModeToggle = showModeToggle, focusRequester = focusRequester,
        )
        a.has("headline") -> DateRangePicker(
            state, modifier, formatter, colors, headline = headline, showModeToggle = showModeToggle, focusRequester = focusRequester,
        )
        else -> DateRangePicker(state, modifier, formatter, colors, showModeToggle = showModeToggle, focusRequester = focusRequester)
    }
}

private const val SECURE_TEXT_FIELD_PARAMS =
    "(state: TextFieldState, modifier, enabled, textStyle, *, label, placeholder, leadingIcon, trailingIcon, " +
        "prefix, suffix, supportingText, isError, inputTransformation, textObfuscationMode, textObfuscationCharacter, " +
        "keyboardOptions, onKeyboardAction, shape, colors)"

private fun Registry.secureTextFields() {
    composable("SecureTextField" + SECURE_TEXT_FIELD_PARAMS) { a -> SecureField(a, outlined = false) }
    composable("OutlinedSecureTextField" + SECURE_TEXT_FIELD_PARAMS) { a -> SecureField(a, outlined = true) }
}

@Composable
private fun SecureField(a: Args, outlined: Boolean) {
    val state = a.typedOrNull<TextFieldState>("state") ?: rememberTextFieldState()
    val onKeyboardAction = a.action1OrNull("onKeyboardAction")
    val keyboardActionHandler = onKeyboardAction?.let { action ->
        KeyboardActionHandler { performDefault -> action(performDefault) }
    }
    val textStyle = a.typed("textStyle", LocalTextStyle.current)
    val label = a.scopedContentOrNull<TextFieldLabelScope>("label")
    val mode = a.typed("textObfuscationMode", TextObfuscationMode.RevealLastTyped)
    val character = a.typed("textObfuscationCharacter", '•')
    val keyboardOptions = a.typed("keyboardOptions", SecureKeyboardOptions)
    if (outlined) {
        OutlinedSecureTextField(
            state = state, modifier = a.modifier(), enabled = a.boolean("enabled", true), textStyle = textStyle,
            label = label, placeholder = a.contentOrNull("placeholder"), leadingIcon = a.contentOrNull("leadingIcon"),
            trailingIcon = a.contentOrNull("trailingIcon"), prefix = a.contentOrNull("prefix"),
            suffix = a.contentOrNull("suffix"), supportingText = a.contentOrNull("supportingText"),
            isError = a.boolean("isError", false),
            inputTransformation = a.typedOrNull<InputTransformation>("inputTransformation"),
            textObfuscationMode = mode, textObfuscationCharacter = character,
            keyboardOptions = keyboardOptions, onKeyboardAction = keyboardActionHandler,
            shape = a.typed<Shape>("shape", OutlinedTextFieldDefaults.shape),
            colors = a.typed("colors", OutlinedTextFieldDefaults.colors()),
        )
    } else {
        SecureTextField(
            state = state, modifier = a.modifier(), enabled = a.boolean("enabled", true), textStyle = textStyle,
            label = label, placeholder = a.contentOrNull("placeholder"), leadingIcon = a.contentOrNull("leadingIcon"),
            trailingIcon = a.contentOrNull("trailingIcon"), prefix = a.contentOrNull("prefix"),
            suffix = a.contentOrNull("suffix"), supportingText = a.contentOrNull("supportingText"),
            isError = a.boolean("isError", false),
            inputTransformation = a.typedOrNull<InputTransformation>("inputTransformation"),
            textObfuscationMode = mode, textObfuscationCharacter = character,
            keyboardOptions = keyboardOptions, onKeyboardAction = keyboardActionHandler,
            shape = a.typed<Shape>("shape", TextFieldDefaults.shape),
            colors = a.typed("colors", TextFieldDefaults.colors()),
        )
    }
}

/** The keyboard secure fields default to: a password keyboard without autocorrect. */
private val SecureKeyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Password)
