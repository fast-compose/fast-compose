package ma7moud3ly.fast.compose.bindings.foundation

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.input.PlatformImeOptions
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextGeometricTransform
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.text.style.TextMotion
import androidx.compose.ui.text.style.TextOverflow
import ma7moud3ly.fast.compose.interpreter.Registry

/** `BasicText`, `BasicTextField`, text selection, keyboard options, visual transformations and `TextStyle`. */
internal fun Registry.textInput() {
    keyboard()
    textStyles()
    // Registered before the value-based field, so a `TextFieldState` passed by position picks this overload.
    textFieldState()
    composable("BasicText(text, modifier, style, onTextLayout, overflow, softWrap, maxLines, minLines, color, autoSize)") { a ->
        val color = a.typedOrNull<ColorProducer>("color")
        val autoSize = a.typedOrNull<TextAutoSize>("autoSize")
        val style = a.typed("style", TextStyle.Default)
        val onTextLayout = a.action1OrNull("onTextLayout")
        val overflow = a.typed("overflow", TextOverflow.Clip)
        val softWrap = a.boolean("softWrap", true)
        val maxLines = a.int("maxLines", Int.MAX_VALUE).coerceAtLeast(1)
        val minLines = a.int("minLines", 1).coerceAtLeast(1)
        val annotated = a["text"] as? AnnotatedString
        if (annotated != null) {
            BasicText(
                text = annotated,
                modifier = a.modifier(),
                style = style,
                onTextLayout = onTextLayout,
                overflow = overflow,
                softWrap = softWrap,
                maxLines = maxLines,
                minLines = minLines,
                color = color,
                autoSize = autoSize,
            )
        } else {
            BasicText(
                text = a.string("text"),
                modifier = a.modifier(),
                style = style,
                onTextLayout = onTextLayout,
                overflow = overflow,
                softWrap = softWrap,
                maxLines = maxLines,
                minLines = minLines,
                color = color,
                autoSize = autoSize,
            )
        }
    }
    composable(
        "BasicTextField(value, onValueChange, modifier, enabled, readOnly, textStyle, decorationBox, *, keyboardOptions, " +
            "keyboardActions, singleLine, maxLines, minLines, visualTransformation, onTextLayout, interactionSource, cursorBrush)",
    ) { a ->
        val onTextLayout = a.action1("onTextLayout")
        val onValueChange = a.action1("onValueChange")
        val singleLine = a.boolean("singleLine", false)
        // The value overload, deprecated in Compose 1.13 for `BasicTextField(state = …)`.
        @Suppress("DEPRECATION")
        BasicTextField(
            value = a.string("value"),
            onValueChange = { text: String -> onValueChange(text) },
            modifier = a.modifier(),
            enabled = a.boolean("enabled", true),
            readOnly = a.boolean("readOnly", false),
            textStyle = a.typed("textStyle", TextStyle.Default),
            keyboardOptions = a.typed("keyboardOptions", KeyboardOptions.Default),
            keyboardActions = a.typed("keyboardActions", KeyboardActions.Default),
            singleLine = singleLine,
            maxLines = a.int("maxLines", if (singleLine) 1 else Int.MAX_VALUE).coerceAtLeast(1),
            minLines = a.int("minLines", 1).coerceAtLeast(1),
            visualTransformation = a.typed("visualTransformation", VisualTransformation.None),
            onTextLayout = { result -> onTextLayout(result) },
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
            cursorBrush = a.typed<Brush>("cursorBrush", SolidColor(Color.Black)),
            decorationBox = a.decorator("decorationBox"),
        )
    }
    composable("SelectionContainer(modifier, content)") { a ->
        val content = a.content()
        SelectionContainer(modifier = a.modifier()) { content() }
    }
    composable("DisableSelection(content)") { a ->
        val content = a.content()
        DisableSelection { content() }
    }
}

// `VisualTransformation` is deprecated in Compose 1.13, but preview code still passes it to value-based fields.
@Suppress("DEPRECATION")
private fun Registry.keyboard() {
    type<KeyboardOptions>("KeyboardOptions")
    function("KeyboardOptions(capitalization, autoCorrectEnabled, keyboardType, imeAction, platformImeOptions, showKeyboardOnFocus, hintLocales)") { a ->
        KeyboardOptions(
            capitalization = a.typed("capitalization", KeyboardCapitalization.Unspecified),
            autoCorrectEnabled = a.typedOrNull<Boolean>("autoCorrectEnabled"),
            keyboardType = a.typed("keyboardType", KeyboardType.Unspecified),
            imeAction = a.typed("imeAction", ImeAction.Unspecified),
            platformImeOptions = a.typedOrNull<PlatformImeOptions>("platformImeOptions"),
            showKeyboardOnFocus = a.typedOrNull<Boolean>("showKeyboardOnFocus"),
            hintLocales = a.typedOrNull<LocaleList>("hintLocales"),
        )
    }
    value("KeyboardOptions", KeyboardOptions.Companion)
    constants<KeyboardOptions.Companion>("Default" to KeyboardOptions.Default)
    type<KeyboardActions>("KeyboardActions")
    function("KeyboardActions(onDone, onGo, onNext, onPrevious, onSearch, onSend)") { a ->
        fun handler(name: String): (KeyboardActionScope.() -> Unit)? = a.actionOrNull(name)?.let { action -> { action() } }
        KeyboardActions(
            onDone = handler("onDone"),
            onGo = handler("onGo"),
            onNext = handler("onNext"),
            onPrevious = handler("onPrevious"),
            onSearch = handler("onSearch"),
            onSend = handler("onSend"),
        )
    }
    value("KeyboardType", KeyboardType.Companion)
    constants<KeyboardType.Companion>(
        "Text" to KeyboardType.Text, "Ascii" to KeyboardType.Ascii, "Number" to KeyboardType.Number,
        "Phone" to KeyboardType.Phone, "Uri" to KeyboardType.Uri, "Email" to KeyboardType.Email,
        "Password" to KeyboardType.Password, "NumberPassword" to KeyboardType.NumberPassword, "Decimal" to KeyboardType.Decimal,
    )
    value("ImeAction", ImeAction.Companion)
    constants<ImeAction.Companion>(
        "Default" to ImeAction.Default, "None" to ImeAction.None, "Go" to ImeAction.Go, "Search" to ImeAction.Search,
        "Send" to ImeAction.Send, "Previous" to ImeAction.Previous, "Next" to ImeAction.Next, "Done" to ImeAction.Done,
    )
    value("KeyboardCapitalization", KeyboardCapitalization.Companion)
    constants<KeyboardCapitalization.Companion>(
        "None" to KeyboardCapitalization.None, "Characters" to KeyboardCapitalization.Characters,
        "Words" to KeyboardCapitalization.Words, "Sentences" to KeyboardCapitalization.Sentences,
    )
    type<VisualTransformation>("VisualTransformation")
    value("VisualTransformation", VisualTransformation.Companion)
    constants<VisualTransformation.Companion>("None" to VisualTransformation.None)
    function("PasswordVisualTransformation(mask)") { a ->
        PasswordVisualTransformation(a.string("mask", "•").firstOrNull() ?: '•')
    }
}

/** Android's `PlatformTextStyle(includeFontPadding = …)`, which previews ignore. */
internal object PreviewPlatformTextStyle

private fun Registry.textStyles() {
    function(
        "TextStyle(color, fontSize, fontWeight, fontStyle, *, fontFamily, letterSpacing, background, textDecoration, shadow, " +
            "textAlign, textDirection, lineHeight, platformStyle, lineHeightStyle, lineBreak, " +
            "fontSynthesis, fontFeatureSettings, baselineShift, textGeometricTransform, localeList, drawStyle, textIndent, hyphens, textMotion)",
    ) { a ->
        TextStyle(
            color = a.color("color"),
            fontSize = a.sp("fontSize"),
            fontWeight = a.typedOrNull<FontWeight>("fontWeight"),
            fontStyle = a.typedOrNull<FontStyle>("fontStyle"),
            fontFamily = a.typedOrNull<FontFamily>("fontFamily"),
            letterSpacing = a.sp("letterSpacing"),
            background = a.color("background"),
            textDecoration = a.typedOrNull<TextDecoration>("textDecoration"),
            shadow = a.typedOrNull<Shadow>("shadow"),
            textAlign = a.typed("textAlign", TextAlign.Unspecified),
            textDirection = a.typed("textDirection", TextDirection.Unspecified),
            lineHeight = a.sp("lineHeight"),
            lineHeightStyle = a.typedOrNull<LineHeightStyle>("lineHeightStyle"),
            lineBreak = a.typed("lineBreak", LineBreak.Unspecified),
            fontSynthesis = a.typedOrNull<FontSynthesis>("fontSynthesis"),
            fontFeatureSettings = a.stringOrNull("fontFeatureSettings"),
            baselineShift = a.typedOrNull<BaselineShift>("baselineShift"),
            textGeometricTransform = a.typedOrNull<TextGeometricTransform>("textGeometricTransform"),
            localeList = a.typedOrNull<LocaleList>("localeList"),
            drawStyle = a.typedOrNull<DrawStyle>("drawStyle"),
            textIndent = a.typedOrNull<TextIndent>("textIndent"),
            hyphens = a.typed("hyphens", Hyphens.Unspecified),
            textMotion = a.typedOrNull<TextMotion>("textMotion"),
        )
    }
    function(
        "TextStyle(brush, alpha, fontSize, fontWeight, fontStyle, *, fontFamily, letterSpacing, background, " +
            "textDecoration, shadow, textAlign, textDirection, lineHeight, platformStyle, lineHeightStyle, lineBreak, " +
            "fontSynthesis, fontFeatureSettings, baselineShift, textGeometricTransform, localeList, drawStyle, textIndent, hyphens, textMotion)",
    ) { a ->
        TextStyle(
            brush = a.typedOrNull<Brush>("brush"),
            alpha = a.float("alpha", Float.NaN),
            fontSize = a.sp("fontSize"),
            fontWeight = a.typedOrNull<FontWeight>("fontWeight"),
            fontStyle = a.typedOrNull<FontStyle>("fontStyle"),
            fontFamily = a.typedOrNull<FontFamily>("fontFamily"),
            letterSpacing = a.sp("letterSpacing"),
            background = a.color("background"),
            textDecoration = a.typedOrNull<TextDecoration>("textDecoration"),
            shadow = a.typedOrNull<Shadow>("shadow"),
            textAlign = a.typed("textAlign", TextAlign.Unspecified),
            textDirection = a.typed("textDirection", TextDirection.Unspecified),
            lineHeight = a.sp("lineHeight"),
            lineHeightStyle = a.typedOrNull<LineHeightStyle>("lineHeightStyle"),
            lineBreak = a.typed("lineBreak", LineBreak.Unspecified),
            fontSynthesis = a.typedOrNull<FontSynthesis>("fontSynthesis"),
            fontFeatureSettings = a.stringOrNull("fontFeatureSettings"),
            baselineShift = a.typedOrNull<BaselineShift>("baselineShift"),
            textGeometricTransform = a.typedOrNull<TextGeometricTransform>("textGeometricTransform"),
            localeList = a.typedOrNull<LocaleList>("localeList"),
            drawStyle = a.typedOrNull<DrawStyle>("drawStyle"),
            textIndent = a.typedOrNull<TextIndent>("textIndent"),
            hyphens = a.typed("hyphens", Hyphens.Unspecified),
            textMotion = a.typedOrNull<TextMotion>("textMotion"),
        )
    }
    value("TextStyle", TextStyle.Companion)
    type<PreviewPlatformTextStyle>("PlatformTextStyle")
    function("PlatformTextStyle(includeFontPadding)") { _ -> PreviewPlatformTextStyle }
    constants<TextStyle.Companion>("Default" to TextStyle.Default)
    type<Shadow>("Shadow")
    function("Shadow(color, offset, blurRadius)") { a ->
        Shadow(a.color("color", Color(0xFF000000)), a.typed("offset", Offset.Zero), a.float("blurRadius", 0f))
    }
    member<TextStyle>("merge(other)") { style, a -> style.merge(a.typedOrNull<TextStyle>("other")) }
}
