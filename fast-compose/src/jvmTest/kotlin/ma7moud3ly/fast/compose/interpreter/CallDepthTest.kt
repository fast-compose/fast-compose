package ma7moud3ly.fast.compose.interpreter

import ma7moud3ly.fast.compose.parser.KotlinParser
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CallDepthTest {

    private val code = "fun down(n: Int): Int = if (n == 0) 0 else down(n - 1) + 1"

    private fun interpreter(maxCallDepth: Int) =
        Interpreter(KotlinParser.parse(code).program, Registry(), maxCallDepth = maxCallDepth)

    @Test
    fun aStackOverflowKeepsTheLimitForLaterCalls() {
        val interpreter = interpreter(maxCallDepth = 50)
        assertEquals(49, interpreter.call("down", 49))
        assertFailsWith<InterpreterException> { interpreter.call("down", 99) }
        // The count must be back at 0, not below it, so the same call fails again instead of getting deeper.
        assertFailsWith<InterpreterException> { interpreter.call("down", 99) }
        assertEquals(49, interpreter.call("down", 49))
    }

    @Test
    fun aLowerLimitStopsDeepCallsOnASmallStack() {
        var failure: Throwable? = null
        // 512 KiB, the size of a background thread on iOS. On a cold JVM even 100 interpreted calls overflow it.
        val thread = Thread(null, {
            failure = runCatching { interpreter(maxCallDepth = 30).call("down", 10_000) }.exceptionOrNull()
        }, "small-stack", 512L * 1024)
        thread.start()
        thread.join()
        assertEquals(InterpreterException::class, failure?.let { it::class })
    }
}
