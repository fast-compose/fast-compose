package ma7moud3ly.fast.compose.interpreter

import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.test.runTest
import ma7moud3ly.fast.compose.parser.Diagnostic
import ma7moud3ly.fast.compose.parser.KotlinParser
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class PropertyDelegateTest {

    /** A host delegate that records each call: `get thisRef name` and `set thisRef name value`. */
    private class Recorder(var value: Any?) : MutablePropertyDelegate {
        val calls = mutableListOf<List<Any?>>()

        override fun getValue(thisRef: Any?, property: DelegatedProperty): Any? {
            calls += listOf("get", thisRef, property.name)
            return value
        }

        override fun setValue(thisRef: Any?, property: DelegatedProperty, value: Any?) {
            calls += listOf("set", thisRef, property.name, value)
            this.value = value
        }
    }

    private class ReadOnly(val value: Any?) : PropertyDelegate {
        override fun getValue(thisRef: Any?, property: DelegatedProperty): Any? = value
    }

    private fun interpreter(code: String, registry: Registry = Registry()): Interpreter {
        val result = KotlinParser.parse(code)
        assertEquals(emptyList<Diagnostic>(), result.diagnostics)
        return Interpreter(result.program, registry)
    }

    private fun box(delegate: Any) = Registry().apply { function("box()") { delegate } }

    @Test
    fun localVarReadsAndWritesThroughHostDelegateWithItsName() {
        val recorder = Recorder("a")
        val code = """
            fun test(): Any? {
                var note by box()
                note = note + "b"
                return note
            }
        """.trimIndent()
        assertEquals("ab", interpreter(code, box(recorder)).call("test"))
        assertEquals<List<List<Any?>>>(
            listOf(listOf("get", null, "note"), listOf("set", null, "note", "ab"), listOf("get", null, "note")),
            recorder.calls,
        )
    }

    @Test
    fun memberGetsItsInstanceAsThisRefAndTopLevelPropertyGetsNull() {
        val member = Recorder(1)
        val topLevel = Recorder(2)
        val registry = Registry().apply {
            function("memberBox()") { member }
            function("topBox()") { topLevel }
        }
        val code = """
            class Form { var count by memberBox() }
            var total by topBox()
            fun test(): Any? {
                val form = Form()
                form.count = form.count + 10
                total = total + 20
                return listOf(form, form.count, total)
            }
        """.trimIndent()
        val result = interpreter(code, registry).call("test") as List<*>
        val form = result[0]
        assertEquals(listOf(11, 22), result.drop(1))
        assertTrue(member.calls.all { it[1] === form && it[2] == "count" }, member.calls.toString())
        assertEquals<List<Any?>>(listOf("set", form, "count", 11), member.calls[1])
        assertEquals<List<List<Any?>>>(
            listOf(listOf("get", null, "total"), listOf("set", null, "total", 22), listOf("get", null, "total")),
            topLevel.calls,
        )
    }

    @Test
    fun scriptClassWithOperatorGetValueAndSetValueIsADelegate() {
        val code = """
            class Logged(var stored: String) {
                val log = mutableListOf<String>()
                operator fun getValue(thisRef: Any?, property: KProperty<*>): String {
                    log.add("get " + property.name)
                    return stored
                }
                operator fun setValue(thisRef: Any?, property: KProperty<*>, value: String) {
                    log.add("set " + property.name + "=" + value)
                    stored = value
                }
            }
            class Owner { val delegate = Logged("m"); var title by delegate }
            fun test(): Any? {
                val local = Logged("x")
                var name by local
                name = name + "y"
                val owner = Owner()
                owner.title = owner.title + "n"
                return listOf(name, local.log, owner.title, owner.delegate.log)
            }
        """.trimIndent()
        assertEquals(
            listOf(
                "xy", listOf("get name", "set name=xy", "get name"),
                "mn", listOf("get title", "set title=mn", "get title"),
            ),
            interpreter(code).call("test"),
        )
    }

    @Test
    fun scriptDelegateReceivesThisRef() {
        val code = """
            class Echo { operator fun getValue(thisRef: Any?, property: KProperty<*>): Any? = thisRef }
            class Owner { val me by Echo() }
            fun test(): Any? { val owner = Owner(); val local by Echo(); return listOf(owner.me === owner, local) }
        """.trimIndent()
        assertEquals(listOf(true, null), interpreter(code).call("test"))
    }

    @Test
    fun nullFromDelegateIsAValue() {
        val code = """
            class Empty { operator fun getValue(thisRef: Any?, property: KProperty<*>): Any? = null }
            fun test(): Any? { val a by Empty(); val b by box(); return listOf(a, b) }
        """.trimIndent()
        assertEquals(listOf(null, null), interpreter(code, box(ReadOnly(null))).call("test"))
    }

    @Test
    fun writesThroughReadOnlyDelegatesOrToValsFail() {
        val readOnly = assertFailsWith<InterpreterException> {
            interpreter("fun test(): Any? { var a by box(); a = 2; return a }", box(ReadOnly(1))).call("test")
        }
        assertTrue("read-only" in readOnly.message.orEmpty(), readOnly.message)

        val noSetter = assertFailsWith<InterpreterException> {
            val code = """
                class Getter { operator fun getValue(thisRef: Any?, property: KProperty<*>): Int = 1 }
                fun test(): Any? { var a by Getter(); a = 2; return a }
            """.trimIndent()
            interpreter(code).call("test")
        }
        assertTrue("setValue" in noSetter.message.orEmpty(), noSetter.message)

        val recorder = Recorder(1)
        val valAssigned = assertFailsWith<InterpreterException> {
            interpreter("fun test(): Any? { val a by box(); a = 2; return a }", box(recorder)).call("test")
        }
        assertTrue("Val cannot be reassigned" in valAssigned.message.orEmpty(), valAssigned.message)
        assertTrue(recorder.calls.none { it[0] == "set" }, recorder.calls.toString())

        val notADelegate = assertFailsWith<InterpreterException> { interpreter("fun test(): Any? { val a by 3; return a }").call("test") }
        assertTrue("getValue" in notADelegate.message.orEmpty(), notADelegate.message)
    }

    @Test
    fun stateAndLazyDelegatesKeepWorking() {
        val registry = Registry().apply { function("mutableStateOf(value)") { a -> mutableStateOf(a["value"]) } }
        val code = """
            var computed = 0
            val top by lazy { computed++; "t" }
            class Holder { val v by lazy { computed++; "m" } }
            fun test(): Any? {
                var count by mutableStateOf(1)
                count += 1
                val local by lazy { computed++; "l" }
                val h = Holder()
                return listOf(count, local, local, h.v, h.v, top, top, computed)
            }
        """.trimIndent()
        assertEquals(listOf(2, "l", "l", "m", "m", "t", "t", 3), interpreter(code, registry).call("test"))
    }

    @Test
    fun suspendCodeDelegatesTheSameWay() = runTest {
        val recorder = Recorder(5)
        val interpreter = interpreter("suspend fun test(): Any? { var n by box(); n = n + 1; return n }", box(recorder))
        assertEquals(6, interpreter.callSuspend("test"))
        assertEquals<List<Any?>>(listOf("set", null, "n", 6), recorder.calls[1])
    }
}
