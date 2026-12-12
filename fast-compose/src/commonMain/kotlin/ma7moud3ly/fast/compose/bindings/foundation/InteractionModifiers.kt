package ma7moud3ly.fast.compose.bindings.foundation

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.MarqueeDefaults
import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.DraggableAnchorsConfig
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.gestures.snapTo
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusProperties
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.unit.dp
import ma7moud3ly.fast.compose.interpreter.Registry

/**
 * Focus modifiers (`onFocusChanged`, `onFocusEvent`, `focusProperties`, `focusTarget`, `focusGroup`, `focusRestorer`),
 * `anchoredDraggable` with `AnchoredDraggableState` and `DraggableAnchors`, `basicMarquee`, and the drag and drop
 * modifiers, which leave the modifier as it is since previews don't drag.
 */
internal fun Registry.interactionModifiers() {
    focus()
    anchoredDraggables()
    marquee()
    // A preview doesn't drag, so these leave the modifier as it is.
    member<Modifier>("dragAndDropSource(drawDragDecoration, transferData)") { m, _ -> m }
    member<Modifier>("dragAndDropTarget(shouldStartDragAndDrop, target)") { m, _ -> m }
}

private fun Registry.focus() {
    type<FocusState>("FocusState")
    properties<FocusState>("isFocused" to { it.isFocused }, "hasFocus" to { it.hasFocus }, "isCaptured" to { it.isCaptured })
    member<Modifier>("onFocusChanged(onFocusChanged)") { m, a ->
        val onFocusChanged = a.action1("onFocusChanged")
        m.onFocusChanged { state -> onFocusChanged(state) }
    }
    member<Modifier>("onFocusEvent(onFocusEvent)") { m, a ->
        val onFocusEvent = a.action1("onFocusEvent")
        m.onFocusEvent { state -> onFocusEvent(state) }
    }
    member<Modifier>("focusProperties(scope)") { m, a ->
        val scope = a.scopedAction<FocusProperties>("scope")
        m.focusProperties { scope() }
    }
    member<Modifier>("focusTarget()") { m, _ -> m.focusTarget() }
    member<Modifier>("focusGroup()") { m, _ -> m.focusGroup() }
    member<Modifier>("focusRestorer(fallback)") { m, a -> m.focusRestorer(a.typed("fallback", FocusRequester.Default)) }
    // `canFocus = false`, `next = requester` and the other directions, inside `focusProperties { … }`.
    type<FocusProperties>("FocusProperties")
    properties<FocusProperties>("canFocus" to { it.canFocus })
    setter<FocusProperties>("canFocus") { properties, value -> if (value is Boolean) properties.canFocus = value }
    setter<FocusProperties>("next") { properties, value -> if (value is FocusRequester) properties.next = value }
    setter<FocusProperties>("previous") { properties, value -> if (value is FocusRequester) properties.previous = value }
    setter<FocusProperties>("up") { properties, value -> if (value is FocusRequester) properties.up = value }
    setter<FocusProperties>("down") { properties, value -> if (value is FocusRequester) properties.down = value }
    setter<FocusProperties>("left") { properties, value -> if (value is FocusRequester) properties.left = value }
    setter<FocusProperties>("right") { properties, value -> if (value is FocusRequester) properties.right = value }
    setter<FocusProperties>("start") { properties, value -> if (value is FocusRequester) properties.start = value }
    setter<FocusProperties>("end") { properties, value -> if (value is FocusRequester) properties.end = value }
}

@Suppress("UNCHECKED_CAST")
private fun Registry.anchoredDraggables() {
    type<AnchoredDraggableState<*>>("AnchoredDraggableState")
    type<DraggableAnchors<*>>("DraggableAnchors")
    function("AnchoredDraggableState(initialValue, anchors)") { a ->
        val anchors = a.typedOrNull<DraggableAnchors<*>>("anchors") as DraggableAnchors<Any?>?
        if (anchors != null) AnchoredDraggableState(a["initialValue"], anchors) else AnchoredDraggableState(a["initialValue"])
    }
    function("DraggableAnchors(builder)") { a ->
        val builder = a.scopedAction<DraggableAnchorsConfig<Any>>("builder")
        DraggableAnchors<Any> { builder() }
    }
    // `value at position`, inside `DraggableAnchors { … }`.
    member<Any>("at(position)") { value, a ->
        val config = a.receivers.firstOrNull { it is DraggableAnchorsConfig<*> } as DraggableAnchorsConfig<Any>?
        if (config == null) {
            a.report("'at' is only available inside DraggableAnchors { … }")
        } else {
            with(config) { value at a.float("position", 0f) }
        }
    }
    properties<AnchoredDraggableState<*>>(
        "currentValue" to { it.currentValue },
        "targetValue" to { it.targetValue },
        "settledValue" to { it.settledValue },
        "offset" to { it.offset },
        "anchors" to { it.anchors },
        "isAnimationRunning" to { it.isAnimationRunning },
        "lastVelocity" to { it.lastVelocity },
    )
    member<AnchoredDraggableState<*>>("requireOffset()") { state, _ -> state.requireOffset() }
    member<AnchoredDraggableState<*>>("progress(from, to)") { state, a ->
        (state as AnchoredDraggableState<Any?>).progress(a["from"], a["to"])
    }
    member<AnchoredDraggableState<*>>("updateAnchors(newAnchors, newTarget)") { state, a ->
        val typed = state as AnchoredDraggableState<Any?>
        val anchors = a.typedOrNull<DraggableAnchors<*>>("newAnchors") as DraggableAnchors<Any?>?
        if (anchors != null) {
            if (a.has("newTarget")) typed.updateAnchors(anchors, a["newTarget"]) else typed.updateAnchors(anchors)
        }
    }
    suspendMember<AnchoredDraggableState<*>>("snapTo(targetValue)") { state, a ->
        (state as AnchoredDraggableState<Any?>).snapTo(a["targetValue"])
    }
    suspendMember<AnchoredDraggableState<*>>("animateTo(targetValue, animationSpec)") { state, a ->
        val spec = a.typedOrNull<AnimationSpec<Float>>("animationSpec")
        if (spec != null) (state as AnchoredDraggableState<Any?>).animateTo(a["targetValue"], spec)
        else (state as AnchoredDraggableState<Any?>).animateTo(a["targetValue"])
    }
    properties<DraggableAnchors<*>>("size" to { it.size })
    member<DraggableAnchors<*>>("positionOf(anchor)") { anchors, a -> (anchors as DraggableAnchors<Any?>).positionOf(a["anchor"]) }
    member<DraggableAnchors<*>>("hasPositionFor(anchor)") { anchors, a -> (anchors as DraggableAnchors<Any?>).hasPositionFor(a["anchor"]) }
    member<DraggableAnchors<*>>("closestAnchor(position)") { anchors, a -> anchors.closestAnchor(a.float("position", 0f)) }
    member<DraggableAnchors<*>>("minPosition()") { anchors, _ -> anchors.minPosition() }
    member<DraggableAnchors<*>>("maxPosition()") { anchors, _ -> anchors.maxPosition() }
    // `reverseDirection` picks the overload that takes it.
    member<Modifier>("anchoredDraggable(state, orientation, enabled, interactionSource, overscrollEffect, flingBehavior, *, reverseDirection)") { m, a ->
        val state = a.typedOrNull<AnchoredDraggableState<*>>("state") as AnchoredDraggableState<Any?>?
        if (state == null) {
            m.also { a.report("anchoredDraggable needs an AnchoredDraggableState") }
        } else {
            val orientation = a.typed("orientation", Orientation.Horizontal)
            val enabled = a.boolean("enabled", true)
            val interactionSource = a.typedOrNull<MutableInteractionSource>("interactionSource")
            val overscrollEffect = a.typedOrNull<OverscrollEffect>("overscrollEffect")
            val flingBehavior = a.typedOrNull<FlingBehavior>("flingBehavior")
            if (a.has("reverseDirection")) {
                m.anchoredDraggable(state, a.boolean("reverseDirection", false), orientation, enabled, interactionSource, overscrollEffect, flingBehavior)
            } else {
                m.anchoredDraggable(state, orientation, enabled, interactionSource, overscrollEffect, flingBehavior)
            }
        }
    }
}

private fun Registry.marquee() {
    value("MarqueeAnimationMode", MarqueeAnimationMode.Companion)
    constants<MarqueeAnimationMode.Companion>(
        "Immediately" to MarqueeAnimationMode.Immediately,
        "WhileFocused" to MarqueeAnimationMode.WhileFocused,
    )
    type<MarqueeSpacing>("MarqueeSpacing")
    value("MarqueeSpacing", MarqueeSpacing.Companion)
    function("MarqueeSpacing(spacing)") { a -> MarqueeSpacing(a.dp("spacing", 0.dp)) }
    member<MarqueeSpacing.Companion>("fractionOfContainer(fraction)") { spacing, a -> spacing.fractionOfContainer(a.float("fraction", 1f / 3f)) }
    value("MarqueeDefaults", MarqueeDefaults)
    constants<MarqueeDefaults>(
        "Iterations" to MarqueeDefaults.Iterations,
        "RepeatDelayMillis" to MarqueeDefaults.RepeatDelayMillis,
        "Spacing" to MarqueeDefaults.Spacing,
        "Velocity" to MarqueeDefaults.Velocity,
    )
    member<Modifier>("basicMarquee(iterations, animationMode, repeatDelayMillis, initialDelayMillis, spacing, velocity)") { m, a ->
        val animationMode = a.typed("animationMode", MarqueeAnimationMode.Immediately)
        val repeatDelayMillis = a.int("repeatDelayMillis", MarqueeDefaults.RepeatDelayMillis)
        m.basicMarquee(
            iterations = a.int("iterations", MarqueeDefaults.Iterations),
            animationMode = animationMode,
            repeatDelayMillis = repeatDelayMillis,
            initialDelayMillis = a.int("initialDelayMillis", if (animationMode == MarqueeAnimationMode.Immediately) repeatDelayMillis else 0),
            spacing = a.typed("spacing", MarqueeDefaults.Spacing),
            velocity = a.dp("velocity", MarqueeDefaults.Velocity),
        )
    }
}
