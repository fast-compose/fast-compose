package ma7moud3ly.fast.compose.interpreter

import androidx.compose.ui.unit.IntOffset
import kotlin.test.Test
import kotlin.test.assertEquals

/** Error boxes at the same spot are stacked (P94). */
class ErrorBoxStackTest {

    @Test
    fun boxesAtTheSameSpotAreStacked() {
        val stack = ErrorBoxStack()
        val first = Any()
        val second = Any()
        val third = Any()
        val elsewhere = Any()
        assertEquals(0, stack.place(first, IntOffset(0, 0), 20))
        assertEquals(20, stack.place(second, IntOffset(0, 0), 30))
        assertEquals(50, stack.place(third, IntOffset(0, 0), 10))
        assertEquals(0, stack.place(elsewhere, IntOffset(0, 100), 10))
        // Placed again in the next frame, each keeps its place; a removed box frees its space.
        assertEquals(20, stack.place(second, IntOffset(0, 0), 30))
        stack.remove(first)
        assertEquals(0, stack.place(second, IntOffset(0, 0), 30))
        assertEquals(30, stack.place(third, IntOffset(0, 0), 10))
    }
}
