package ma7moud3ly.fast.compose.interpreter

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex

/**
 * Inline marker for a runtime error, shown where the failing code would render. It takes about the space of a small
 * component, so siblings in a `Row` keep theirs; long messages are cut, and the full ones are in the logs. Boxes placed
 * at the same spot, e.g. children of a `Box`, are stacked one below the other inside a preview's [Interpreter.Render].
 */
@Composable
public fun ErrorBox(message: String) {
    val stack = LocalErrorBoxStack.current
    val key = remember { Any() }
    if (stack != null) DisposableEffect(stack) { onDispose { stack.remove(key) } }
    BasicText(
        text = "⚠ $message",
        style = TextStyle(color = Color(0xFFB00020), fontSize = 12.sp),
        maxLines = 4,
        overflow = TextOverflow.Ellipsis,
        // Drawn above later siblings, e.g. a full-size Scaffold composed after the error in the same Box.
        modifier = Modifier
            .zIndex(1f)
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                layout(placeable.width, placeable.height) {
                    val spot = coordinates?.positionInRoot()?.round()
                    val y = if (stack != null && spot != null) stack.place(key, spot, placeable.height) else 0
                    placeable.place(0, y)
                }
            }
            .widthIn(max = 240.dp)
            .background(Color(0xFFFCE8EC))
            .padding(4.dp),
    )
}

/** Error boxes by the spot of the window where they are placed, so each is moved below the earlier ones there. */
internal class ErrorBoxStack {
    private val boxes = HashMap<IntOffset, MutableList<Any>>()
    private val spots = HashMap<Any, IntOffset>()
    private val heights = HashMap<Any, Int>()

    /** Records [box] of [height] at [spot]; returns how far down to move it: the heights of the boxes before it there. */
    fun place(box: Any, spot: IntOffset, height: Int): Int {
        spots[box]?.takeIf { it != spot }?.let { boxes[it]?.remove(box) }
        spots[box] = spot
        heights[box] = height
        val here = boxes.getOrPut(spot) { mutableListOf() }
        if (here.none { it === box }) here += box
        return here.takeWhile { it !== box }.sumOf { heights[it] ?: 0 }
    }

    fun remove(box: Any) {
        spots.remove(box)?.let { boxes[it]?.remove(box) }
        heights.remove(box)
    }
}

/** The [ErrorBoxStack] of the preview being rendered; null outside [Interpreter.Render]. */
internal val LocalErrorBoxStack = staticCompositionLocalOf<ErrorBoxStack?> { null }
