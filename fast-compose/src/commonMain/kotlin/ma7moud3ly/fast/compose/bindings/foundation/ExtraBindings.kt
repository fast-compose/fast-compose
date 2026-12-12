@file:OptIn(ExperimentalFoundationApi::class)

package ma7moud3ly.fast.compose.bindings.foundation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandIn
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Indication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.DraggableState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocal
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.SnapshotMutationPolicy
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerButtons
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.PointerKeyboardModifiers
import androidx.compose.ui.input.pointer.areAnyPressed
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.isAltPressed
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isMetaPressed
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.isTertiaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextGeometricTransform
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.text.style.TextMotion
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import ma7moud3ly.fast.compose.interpreter.Args
import ma7moud3ly.fast.compose.interpreter.InterpreterException
import ma7moud3ly.fast.compose.interpreter.Registry

/** CompositionLocal, styled text, gestures, BoxWithConstraints and animated content. */
internal fun Registry.extras() {
    compositionLocals()
    annotatedStrings()
    gestures()
    constraints()
    transitions()
    sharedTransitions()
}

/**
 * Shared element transitions. `SharedTransitionLayout` gives its content a real `SharedTransitionScope`, so screens that
 * require one find it; the shared-element modifiers leave the modifier as it is, since a preview shows one state and
 * doesn't animate between screens.
 */
private fun Registry.sharedTransitions() {
    type<SharedTransitionScope>("SharedTransitionScope")
    type<SharedTransitionScope.SharedContentState>("SharedContentState")
    // `SharedTransitionScope.ResizeMode`, reached through the scope's name.
    value("SharedTransitionScope", SharedTransitionScopeNames)
    constants<SharedTransitionScopeNames>("ResizeMode" to SharedTransitionScope.ResizeMode.Companion)
    constants<SharedTransitionScope.ResizeMode.Companion>(
        "RemeasureToBounds" to SharedTransitionScope.ResizeMode.RemeasureToBounds,
    )
    member<SharedTransitionScope.ResizeMode.Companion>("scaleToBounds(contentScale, alignment)") { mode, a ->
        mode.scaleToBounds(a.typed("contentScale", ContentScale.FillWidth), a.typed<Alignment>("alignment", Alignment.Center))
    }
    composable("SharedTransitionLayout(modifier, content)") { a ->
        val content = a.scopedContent<SharedTransitionScope>()
        SharedTransitionLayout(a.modifier()) { content() }
    }
    composableMember<SharedTransitionScope>("rememberSharedContentState(key)") { scope, a ->
        scope.rememberSharedContentState(a["key"] ?: Unit)
    }
    function("BoundsTransform(transform)") { _ -> BoundsTransform { _, _ -> spring() } }
    member<Modifier>(
        "sharedElement(sharedContentState, animatedVisibilityScope, boundsTransform, placeholderSize, " +
            "renderInOverlayDuringTransition, zIndexInOverlay, clipInOverlayDuringTransition)",
    ) { m, _ -> m }
    member<Modifier>(
        "sharedBounds(sharedContentState, animatedVisibilityScope, enter, exit, boundsTransform, resizeMode, " +
            "placeholderSize, renderInOverlayDuringTransition, zIndexInOverlay, clipInOverlayDuringTransition)",
    ) { m, _ -> m }
    member<Modifier>("renderInSharedTransitionScopeOverlay(zIndexInOverlay, renderInOverlay)") { m, _ -> m }
    member<Modifier>("skipToLookaheadSize(enabled)") { m, _ -> m }
    member<Modifier>("skipToLookaheadPosition(enabled)") { m, _ -> m }
    member<Modifier>("animateEnterExit(enter, exit, label)") { m, _ -> m }
}

@Suppress("UNCHECKED_CAST")
private fun Registry.compositionLocals() {
    type<CompositionLocal<*>>("CompositionLocal")
    type<ProvidedValue<*>>("ProvidedValue")
    function("compositionLocalOf(policy, defaultFactory)") { a ->
        val default = a.calculation("defaultFactory")
        @Suppress("UNCHECKED_CAST")
        val policy = a.typedOrNull<SnapshotMutationPolicy<*>>("policy") as SnapshotMutationPolicy<Any?>?
        if (policy != null) compositionLocalOf(policy) { default() } else compositionLocalOf { default() }
    }
    function("staticCompositionLocalOf(defaultFactory)") { a ->
        val default = a.calculation("defaultFactory")
        staticCompositionLocalOf { default() }
    }
    // Compose casts a provided value to the local's type, so a stand-in is not provided: the local keeps its value.
    member<ProvidableCompositionLocal<*>>("provides(value)") { local, a ->
        if (a.isStandIn("value")) a["value"] else (local as ProvidableCompositionLocal<Any?>) provides a["value"]
    }
    composableMember<CompositionLocal<*>>("current") { local, _ -> local.current }
    composable("CompositionLocalProvider(vararg values, content)") { a ->
        ProvideLocals(a.varargs("values").filterIsInstance<ProvidedValue<*>>(), a.content())
    }
    value("LocalDensity", LocalDensity)
    type<Density>("Density")
    function("Density(density, fontScale)") { a -> Density(a.float("density", 1f), a.float("fontScale", 1f)) }
    properties<Density>("density" to { it.density }, "fontScale" to { it.fontScale })
    value("LocalLayoutDirection", LocalLayoutDirection)
    value("LocalLocale", LocalLocale)
    type<LayoutDirection>("LayoutDirection")
    value("LayoutDirection", LayoutDirections)
    constants<LayoutDirections>("Ltr" to LayoutDirection.Ltr, "Rtl" to LayoutDirection.Rtl)
}

/** Calls `CompositionLocalProvider` from a named function, like `Keyed`, to keep the vararg spread out of registry lambdas. */
@Composable
private fun ProvideLocals(values: List<ProvidedValue<*>>, content: @Composable () -> Unit) {
    CompositionLocalProvider(*values.toTypedArray(), content = content)
}

private fun Registry.annotatedStrings() {
    type<AnnotatedString>("AnnotatedString")
    type<SpanStyle>("SpanStyle")
    type<ParagraphStyle>("ParagraphStyle")
    function("AnnotatedString(text)") { a -> AnnotatedString(a.string("text")) }
    function("buildAnnotatedString(builder)") { a ->
        val builder = a.scopedAction<AnnotatedString.Builder>("builder")
        buildAnnotatedString { builder() }
    }
    // Inside composition the builder is composable code, e.g. `append(stringResource(…))`: Kotlin's builder is inline.
    composable("buildAnnotatedString(builder)") { a ->
        val builder = a.composableScopedCalculation<AnnotatedString.Builder>("builder")
        buildAnnotatedString { val _ = builder() }
    }
    member<AnnotatedString.Builder>("append(text)") { builder, a ->
        when (val text = a["text"]) {
            is AnnotatedString -> builder.append(text)
            is Char -> builder.append(text)
            else -> builder.append(a.string("text"))
        }
        Unit
    }
    member<AnnotatedString.Builder>("withStyle(style, block)") { builder, a ->
        val block = a.scopedCalculation<AnnotatedString.Builder>("block")
        when (val style = a["style"]) {
            is SpanStyle -> builder.withStyle(style) { block() ?: Unit }
            is ParagraphStyle -> builder.withStyle(style) { block() ?: Unit }
            else -> throw InterpreterException("withStyle needs a SpanStyle or ParagraphStyle")
        }
    }
    // `withStyle`'s block is crossinline, so composable code can't run in it: the style is pushed and popped around it.
    composableMember<AnnotatedString.Builder>("withStyle(style, block)") { builder, a ->
        val block = a.composableScopedCalculation<AnnotatedString.Builder>("block")
        val index = when (val style = a["style"]) {
            is SpanStyle -> builder.pushStyle(style)
            is ParagraphStyle -> builder.pushStyle(style)
            else -> throw InterpreterException("withStyle needs a SpanStyle or ParagraphStyle")
        }
        val result = builder.block() ?: Unit
        builder.pop(index)
        result
    }
    member<AnnotatedString.Builder>("pushStyle(style)") { builder, a ->
        val style = a.typedOrNull<SpanStyle>("style")
            ?: throw InterpreterException("pushStyle needs a SpanStyle")
        builder.pushStyle(style)
    }
    member<AnnotatedString.Builder>("pop") { builder, _ -> builder.pop() }
    properties<AnnotatedString.Builder>("length" to { it.length })
    properties<AnnotatedString>("text" to { it.text }, "length" to { it.length })
    member<AnnotatedString>("plus(other)") { text, a ->
        text + (a.typedOrNull<AnnotatedString>("other") ?: AnnotatedString(a.string("other")))
    }
    function(
        "SpanStyle(color, fontSize, fontWeight, fontStyle, fontSynthesis, fontFamily, fontFeatureSettings, letterSpacing, " +
            "baselineShift, textGeometricTransform, localeList, background, textDecoration, shadow, platformStyle, drawStyle)",
    ) { a ->
        SpanStyle(
            color = a.color("color"),
            fontSize = a.sp("fontSize"),
            fontWeight = a.typedOrNull<FontWeight>("fontWeight"),
            fontStyle = a.typedOrNull<FontStyle>("fontStyle"),
            fontSynthesis = a.typedOrNull<FontSynthesis>("fontSynthesis"),
            fontFamily = a.typedOrNull<FontFamily>("fontFamily"),
            fontFeatureSettings = a.stringOrNull("fontFeatureSettings"),
            letterSpacing = a.sp("letterSpacing"),
            baselineShift = a.typedOrNull<BaselineShift>("baselineShift"),
            textGeometricTransform = a.typedOrNull<TextGeometricTransform>("textGeometricTransform"),
            localeList = a.typedOrNull<LocaleList>("localeList"),
            background = a.color("background"),
            textDecoration = a.typedOrNull<TextDecoration>("textDecoration"),
            shadow = a.typedOrNull<Shadow>("shadow"),
            drawStyle = a.typedOrNull<DrawStyle>("drawStyle"),
        )
    }
    function("ParagraphStyle(textAlign, textDirection, lineHeight, textIndent, platformStyle, lineHeightStyle, lineBreak, hyphens, textMotion)") { a ->
        ParagraphStyle(
            textAlign = a.typed("textAlign", TextAlign.Unspecified),
            textDirection = a.typed("textDirection", TextDirection.Unspecified),
            lineHeight = a.sp("lineHeight"),
            textIndent = a.typedOrNull<TextIndent>("textIndent"),
            lineHeightStyle = a.typedOrNull<LineHeightStyle>("lineHeightStyle"),
            lineBreak = a.typed("lineBreak", LineBreak.Unspecified),
            hyphens = a.typed("hyphens", Hyphens.Unspecified),
            textMotion = a.typedOrNull<TextMotion>("textMotion"),
        )
    }
}

/** `awaitEachGesture`, `awaitPointerEvent`, `awaitFirstDown` and the events they give, for custom gestures. */
private fun Registry.pointerEvents() {
    suspendMember<PointerInputScope>("awaitEachGesture(block)") { scope, a ->
        scope.awaitEachGesture(a.suspendBlock("block"))
    }
    suspendMember<PointerInputScope>("awaitPointerEventScope(block)") { scope, a ->
        scope.awaitPointerEventScope(a.suspendCalculation("block"))
    }
    type<AwaitPointerEventScope>("AwaitPointerEventScope")
    suspendMember<AwaitPointerEventScope>("awaitPointerEvent(pass)") { scope, a ->
        awaitEvent(scope, a.typed("pass", PointerEventPass.Main))
    }
    suspendMember<AwaitPointerEventScope>("awaitFirstDown(requireUnconsumed, pass)") { scope, a ->
        awaitDown(scope, a.boolean("requireUnconsumed", true), a.typed("pass", PointerEventPass.Main))
    }
    properties<AwaitPointerEventScope>("size" to { it.size }, "currentEvent" to { it.currentEvent })
    type<PointerEvent>("PointerEvent")
    properties<PointerEvent>(
        "type" to { it.type },
        "changes" to { it.changes },
        "buttons" to { it.buttons },
        "keyboardModifiers" to { it.keyboardModifiers },
    )
    properties<PointerButtons>(
        "isPrimaryPressed" to { it.isPrimaryPressed },
        "isSecondaryPressed" to { it.isSecondaryPressed },
        "isTertiaryPressed" to { it.isTertiaryPressed },
        "areAnyPressed" to { it.areAnyPressed },
    )
    properties<PointerKeyboardModifiers>(
        "isCtrlPressed" to { it.isCtrlPressed },
        "isMetaPressed" to { it.isMetaPressed },
        "isShiftPressed" to { it.isShiftPressed },
        "isAltPressed" to { it.isAltPressed },
    )
    value("PointerEventType", PointerEventType.Companion)
    constants<PointerEventType.Companion>(
        "Press" to PointerEventType.Press, "Release" to PointerEventType.Release, "Move" to PointerEventType.Move,
        "Enter" to PointerEventType.Enter, "Exit" to PointerEventType.Exit, "Scroll" to PointerEventType.Scroll,
        "Unknown" to PointerEventType.Unknown,
    )
    value("PointerEventPass", PointerEventPasses)
    constants<PointerEventPasses>(
        "Initial" to PointerEventPass.Initial, "Main" to PointerEventPass.Main, "Final" to PointerEventPass.Final,
    )
}

/*
 * AwaitPointerEventScope restricts suspension: its functions can be called only from lambdas on that scope. Bindings
 * run in the interpreter's own suspend functions, so they call them through these lambdas, typed as plain functions.
 * At runtime the calls still happen inside the gesture's coroutine, as the interpreted code is.
 */
private val restrictedAwaitEvent: suspend AwaitPointerEventScope.(PointerEventPass) -> PointerEvent = { awaitPointerEvent(it) }
private val restrictedAwaitDown: suspend AwaitPointerEventScope.(Boolean, PointerEventPass) -> PointerInputChange =
    { requireUnconsumed, pass -> awaitFirstDown(requireUnconsumed, pass) }

@Suppress("UNCHECKED_CAST", "USELESS_CAST")
private val awaitEvent = restrictedAwaitEvent as suspend (AwaitPointerEventScope, PointerEventPass) -> PointerEvent

@Suppress("UNCHECKED_CAST", "USELESS_CAST")
private val awaitDown = restrictedAwaitDown as suspend (AwaitPointerEventScope, Boolean, PointerEventPass) -> PointerInputChange

/** Marker for `PointerEventPass.Initial`, `Main` and `Final` (an enum without a companion). */
private object PointerEventPasses

/** Marker for `Orientation.Horizontal` and `Orientation.Vertical` (an enum without a companion). */
private object Orientations

/** `SharedTransitionScope` as a name, for its nested `ResizeMode`. */
private object SharedTransitionScopeNames

/** Marker for `LayoutDirection.Ltr` and `LayoutDirection.Rtl` (an enum without a companion). */
private object LayoutDirections

private fun Registry.gestures() {
    type<PointerInputScope>("PointerInputScope")
    type<PointerInputChange>("PointerInputChange")
    member<Modifier>("pointerInput(vararg keys, block)") { m, a ->
        val block = a.suspendBlock<PointerInputScope>()
        m.pointerInput(a.varargs("keys")) { block() }
    }
    suspendMember<PointerInputScope>("detectTapGestures(onDoubleTap, onLongPress, onPress, onTap)") { scope, a ->
        scope.detectTapGestures(
            onDoubleTap = a.action1OrNull("onDoubleTap"),
            onLongPress = a.action1OrNull("onLongPress"),
            onTap = a.action1OrNull("onTap"),
        )
    }
    suspendMember<PointerInputScope>("detectDragGestures(onDragStart, onDragEnd, onDragCancel, onDrag)") { scope, a ->
        scope.detectDragGestures(
            onDragStart = a.action1("onDragStart"),
            onDragEnd = a.action("onDragEnd"),
            onDragCancel = a.action("onDragCancel"),
            onDrag = a.action2("onDrag"),
        )
    }
    suspendMember<PointerInputScope>("detectHorizontalDragGestures(onDragStart, onDragEnd, onDragCancel, onHorizontalDrag)") { scope, a ->
        scope.detectHorizontalDragGestures(
            onDragStart = a.action1("onDragStart"),
            onDragEnd = a.action("onDragEnd"),
            onDragCancel = a.action("onDragCancel"),
            onHorizontalDrag = a.action2("onHorizontalDrag"),
        )
    }
    suspendMember<PointerInputScope>("detectVerticalDragGestures(onDragStart, onDragEnd, onDragCancel, onVerticalDrag)") { scope, a ->
        scope.detectVerticalDragGestures(
            onDragStart = a.action1("onDragStart"),
            onDragEnd = a.action("onDragEnd"),
            onDragCancel = a.action("onDragCancel"),
            onVerticalDrag = a.action2("onVerticalDrag"),
        )
    }
    properties<PointerInputChange>(
        "position" to { it.position },
        "pressed" to { it.pressed },
        "previousPosition" to { it.previousPosition },
        "previousPressed" to { it.previousPressed },
        "uptimeMillis" to { it.uptimeMillis },
        "isConsumed" to { it.isConsumed },
        "id" to { it.id },
        "type" to { it.type },
    )
    member<PointerInputChange>("consume") { change, _ -> change.consume() }
    member<PointerInputChange>("positionChange()") { change, _ -> change.positionChange() }
    member<PointerInputChange>("changedToDown()") { change, _ -> change.changedToDown() }
    member<PointerInputChange>("changedToUp()") { change, _ -> change.changedToUp() }
    pointerEvents()

    value("Orientation", Orientations)
    constants<Orientations>(
        "Horizontal" to Orientation.Horizontal,
        "Vertical" to Orientation.Vertical
    )
    composable("rememberDraggableState(onDelta)") { a -> rememberDraggableState(a.action1("onDelta")) }
    member<Modifier>(
        "draggable(state, orientation, enabled, interactionSource, startDragImmediately, onDragStarted, onDragStopped, " +
            "reverseDirection)",
    ) { m, a ->
        val onDragStarted = a.suspendAction1("onDragStarted")
        val onDragStopped = a.suspendAction1("onDragStopped")
        m.draggable(
            state = a.typedOrNull<DraggableState>("state")
                ?: throw InterpreterException("draggable needs state = rememberDraggableState { … }"),
            orientation = a.typed("orientation", Orientation.Horizontal),
            enabled = a.boolean("enabled", true),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
            startDragImmediately = a.boolean("startDragImmediately", false),
            onDragStarted = { offset -> onDragStarted(offset) },
            onDragStopped = { velocity -> onDragStopped(velocity) },
            reverseDirection = a.boolean("reverseDirection", false),
        )
    }
    member<Modifier>(
        "combinedClickable(enabled, onClickLabel, role, onLongClickLabel, onLongClick, onDoubleClick, hapticFeedbackEnabled, " +
            "interactionSource, onClick)",
    ) { m, a ->
        m.combinedClickable(
            enabled = a.boolean("enabled", true),
            onClickLabel = a.stringOrNull("onClickLabel"),
            role = a.typedOrNull<Role>("role"),
            onLongClickLabel = a.stringOrNull("onLongClickLabel"),
            onLongClick = a.actionOrNull("onLongClick"),
            onDoubleClick = a.actionOrNull("onDoubleClick"),
            hapticFeedbackEnabled = a.boolean("hapticFeedbackEnabled", true),
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
            onClick = a.action("onClick"),
        )
    }
    member<Modifier>(
        "combinedClickable(interactionSource, indication, enabled, onClickLabel, role, onLongClickLabel, onLongClick, onDoubleClick, " +
            "hapticFeedbackEnabled, onClick)",
    ) { m, a ->
        m.combinedClickable(
            interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource"),
            indication = a.typedOrNull<Indication>("indication"),
            enabled = a.boolean("enabled", true),
            onClickLabel = a.stringOrNull("onClickLabel"),
            role = a.typedOrNull<Role>("role"),
            onLongClickLabel = a.stringOrNull("onLongClickLabel"),
            onLongClick = a.actionOrNull("onLongClick"),
            onDoubleClick = a.actionOrNull("onDoubleClick"),
            hapticFeedbackEnabled = a.boolean("hapticFeedbackEnabled", true),
            onClick = a.action("onClick"),
        )
    }

    type<IntOffset>("IntOffset")
    function("IntOffset(x, y)") { a -> IntOffset(a.int("x", 0), a.int("y", 0)) }
    value("IntOffset", IntOffset.Companion)
    constants<IntOffset.Companion>("Zero" to IntOffset.Zero)
    properties<IntOffset>("x" to { it.x }, "y" to { it.y })
}

private fun Registry.constraints() {
    type<BoxWithConstraintsScope>("BoxWithConstraintsScope")
    composable("BoxWithConstraints(modifier, contentAlignment, propagateMinConstraints, content)") { a ->
        val content = a.scopedContent<BoxWithConstraintsScope>()
        BoxWithConstraints(
            modifier = a.modifier(),
            contentAlignment = a.typed<Alignment>("contentAlignment", Alignment.TopStart),
            propagateMinConstraints = a.boolean("propagateMinConstraints", false),
        ) { content() }
    }
    properties<BoxWithConstraintsScope>(
        "maxWidth" to { it.maxWidth },
        "maxHeight" to { it.maxHeight },
        "minWidth" to { it.minWidth },
        "minHeight" to { it.minHeight },
        "constraints" to { it.constraints },
    )
}

/** `animationSpec` argument at index, or null for the transition's default. */
@Suppress("UNCHECKED_CAST")
private fun <T> Args.finiteSpec(): FiniteAnimationSpec<T>? =
    typedOrNull<FiniteAnimationSpec<*>>("animationSpec") as FiniteAnimationSpec<T>?

/** Offset lambda such as `initialOffsetY = { it / 2 }`, called with the full size in pixels. */
private fun Args.offsetLambda(name: String): ((Int) -> Int)? {
    if (lambda(name) == null) return null
    val fn = function1(name)
    return { size -> (fn(size) as? Number)?.toInt() ?: 0 }
}

private fun Registry.transitions() {
    type<EnterTransition>("EnterTransition")
    type<ExitTransition>("ExitTransition")
    type<ContentTransform>("ContentTransform")
    function("fadeIn(animationSpec, initialAlpha)") { a ->
        a.finiteSpec<Float>()?.let { fadeIn(it, a.float("initialAlpha", 0f)) } ?: fadeIn(
            initialAlpha = a.float("initialAlpha", 0f)
        )
    }
    function("fadeOut(animationSpec, targetAlpha)") { a ->
        a.finiteSpec<Float>()?.let { fadeOut(it, a.float("targetAlpha", 0f)) } ?: fadeOut(
            targetAlpha = a.float("targetAlpha", 0f)
        )
    }
    function("slideInVertically(animationSpec, initialOffsetY)") { a ->
        val offset = a.offsetLambda("initialOffsetY") ?: { size: Int -> -size / 2 }
        a.finiteSpec<IntOffset>()?.let { slideInVertically(it, offset) } ?: slideInVertically(
            initialOffsetY = offset
        )
    }
    function("slideOutVertically(animationSpec, targetOffsetY)") { a ->
        val offset = a.offsetLambda("targetOffsetY") ?: { size: Int -> -size / 2 }
        a.finiteSpec<IntOffset>()?.let { slideOutVertically(it, offset) } ?: slideOutVertically(
            targetOffsetY = offset
        )
    }
    function("slideInHorizontally(animationSpec, initialOffsetX)") { a ->
        val offset = a.offsetLambda("initialOffsetX") ?: { size: Int -> -size / 2 }
        a.finiteSpec<IntOffset>()?.let { slideInHorizontally(it, offset) } ?: slideInHorizontally(
            initialOffsetX = offset
        )
    }
    function("slideOutHorizontally(animationSpec, targetOffsetX)") { a ->
        val offset = a.offsetLambda("targetOffsetX") ?: { size: Int -> -size / 2 }
        a.finiteSpec<IntOffset>()?.let { slideOutHorizontally(it, offset) } ?: slideOutHorizontally(
            targetOffsetX = offset
        )
    }
    function("expandVertically") { _ -> expandVertically() }
    function("shrinkVertically") { _ -> shrinkVertically() }
    function("expandHorizontally") { _ -> expandHorizontally() }
    function("shrinkHorizontally") { _ -> shrinkHorizontally() }
    function("expandIn") { _ -> expandIn() }
    function("shrinkOut") { _ -> shrinkOut() }
    function("scaleIn(animationSpec, initialScale, transformOrigin)") { a ->
        val initialScale = a.float("initialScale", 0f)
        val origin = a.typed("transformOrigin", TransformOrigin.Center)
        a.finiteSpec<Float>()?.let { scaleIn(it, initialScale, origin) }
            ?: scaleIn(initialScale = initialScale, transformOrigin = origin)
    }
    function("scaleOut(animationSpec, targetScale, transformOrigin)") { a ->
        val targetScale = a.float("targetScale", 0f)
        val origin = a.typed("transformOrigin", TransformOrigin.Center)
        a.finiteSpec<Float>()?.let { scaleOut(it, targetScale, origin) }
            ?: scaleOut(targetScale = targetScale, transformOrigin = origin)
    }
    member<EnterTransition>("plus(enter)") { enter, a ->
        enter + (a.typedOrNull<EnterTransition>("enter")
            ?: throw InterpreterException("Expected an EnterTransition"))
    }
    member<ExitTransition>("plus(exit)") { exit, a ->
        exit + (a.typedOrNull<ExitTransition>("exit")
            ?: throw InterpreterException("Expected an ExitTransition"))
    }
    member<EnterTransition>("togetherWith(exit)") { enter, a ->
        enter togetherWith (a.typedOrNull<ExitTransition>("exit")
            ?: throw InterpreterException("Expected an ExitTransition"))
    }

    composable("AnimatedContent(targetState, modifier, transitionSpec, contentAlignment, label, contentKey, content)") { a ->
        val content = a.scopedContent1<AnimatedContentScope>()
        val transition = if (a.lambda("transitionSpec") == null) null
        else a.scopedCalculation<AnimatedContentTransitionScope<Any?>>("transitionSpec")
        AnimatedContent(
            targetState = a["targetState"],
            modifier = a.modifier(),
            transitionSpec = {
                transition?.invoke(this) as? ContentTransform
                    ?: ((fadeIn(tween(220, delayMillis = 90)) + scaleIn(
                        tween(
                            220,
                            delayMillis = 90
                        ), initialScale = 0.92f
                    )) togetherWith fadeOut(tween(90)))
            },
            contentAlignment = a.typed("contentAlignment", Alignment.TopStart),
            label = a.string("label", "AnimatedContent"),
            contentKey = if (a.lambda("contentKey") == null) ({ it }) else a.function1("contentKey"),
        ) { state -> content(state) }
    }
    composable("Crossfade(targetState, modifier, animationSpec, label, content)") { a ->
        val content = a.content1()
        Crossfade(
            targetState = a["targetState"],
            modifier = a.modifier(),
            animationSpec = a.finiteSpec() ?: tween(),
            label = a.string("label", "Crossfade"),
        ) { state -> content(state) }
    }
    member<Modifier>("animateContentSize(animationSpec, finishedListener)") { m, a ->
        val listener = if (a.lambda("finishedListener") != null) a.action2("finishedListener") else null
        val finishedListener: ((IntSize, IntSize) -> Unit)? = listener?.let { { initial, target -> it(initial, target) } }
        // Compose's default spec.
        val spec = a.finiteSpec() ?: spring(stiffness = Spring.StiffnessMediumLow, visibilityThreshold = IntSize.VisibilityThreshold)
        m.animateContentSize(spec, finishedListener)
    }
}
