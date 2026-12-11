package ma7moud3ly.fast.compose.interpreter

import ma7moud3ly.fast.compose.parser.Diagnostic
import ma7moud3ly.fast.compose.parser.KotlinParser
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Kotlin 2.5 syntax and ktlint's layout (REAL_PROJECTS.md P132, P138–P140), parsed without errors and run as Kotlin does. */
class Kotlin25SyntaxTest {

    private fun run(code: String): Any? {
        val result = KotlinParser.parse(code.trimIndent())
        assertEquals(emptyList<Diagnostic>(), result.diagnostics)
        return Interpreter(result.program, Registry()).call("test")
    }

    @Test
    fun constructorOnTheNextLine() {
        val code = """
            class Box
            internal constructor(
                private val a: Int,
                private val b: Int,
            ) {
                fun sum() = a + b
            }

            class Tagged
            @Suppress("unused")
            constructor(val tag: String)

            class Empty
            @Suppress("unused")
            fun empty() = Empty()

            fun test() = listOf(Box(1, 2).sum(), Tagged("x").tag, empty() is Empty)
        """
        assertEquals(listOf(3, "x", true), run(code))
    }

    @Test
    fun positionalDestructuringWithBrackets() {
        val code = """
            fun test(): List<Any> {
                val [a, b] = Pair(1, "x")
                var [c, _, d] = listOf(1, 2, 3)
                c += 10
                val sums = listOf(1 to 2, 3 to 4).map { [x, y] -> x + y }
                val joined = mutableListOf<String>()
                for ([k, v] in mapOf("a" to 1)) joined += k + v
                return listOf(a, b, c, d, sums, joined)
            }
        """
        assertEquals(listOf(1, "x", 11, 3, listOf(3, 7), listOf("a1")), run(code))
    }

    @Test
    fun nameBasedDestructuring() {
        val code = """
            data class User(val name: String, val age: Int)
            data class Point(val x: Int, val y: Int)

            fun test(): List<Any> {
                val user = User("Ana", 30)
                (val age, val name) = user
                (val years = age, var label: String = name) = user
                label += "!"
                val sums = listOf(Point(1, 2)).map { (val y, val x) -> x * 10 + y }
                val ys = mutableListOf<Int>()
                for ((val y) in listOf(Point(3, 4))) ys += y
                return listOf(age, name, years, label, sums, ys)
            }
        """
        assertEquals(listOf(30, "Ana", 30, "Ana!", listOf(12), listOf(4)), run(code))
    }

    @Test
    fun explicitBackingFields() {
        val code = """
            class Store {
                val items: List<String> field = mutableListOf()
                val tags: List<String>
                    field = mutableListOf("a")

                fun add(item: String) {
                    items.add(item)
                    tags.add(item)
                }
            }

            fun test(): List<Any> {
                val store = Store()
                store.add("b")
                return listOf(store.items, store.tags)
            }
        """
        assertEquals(listOf(listOf("b"), listOf("a", "b")), run(code))
    }

    @Test
    fun valueClassesCompareByValue() {
        val code = """
            @JvmInline
            value class Id(val value: Int)
            value class Size(val width: Int, val height: Int)
            sealed interface Response
            value object Unknown : Response

            fun test() = listOf(
                Id(1) == Id(1),
                Id(1) == Id(2),
                Size(1, 2) == Size(1, 2),
                setOf(Id(1), Id(1)).size,
                Size(1, 2).toString(),
                Id(7).toString(),
                Unknown.toString(),
            )
        """
        assertEquals(listOf(true, false, true, 1, "Size(width=1, height=2)", "Id(value=7)", "Unknown"), run(code))
    }

    @Test
    fun companionBlocksAndExtensions() {
        val code = """
            class Vector(val x: Int, val y: Int) {
                companion {
                    val Zero: Vector get() = Vector(0, 0)
                    fun of(n: Int) = Vector(n, n)
                }
            }

            class Temperature(val degrees: Int) {
                companion object {
                    val Freezing = Temperature(0)
                }
            }

            class Plain(val n: Int)

            companion val Vector.UnitX: Vector get() = Vector(1, 0)
            companion fun Vector.diagonal(n: Int) = Vector(n, -n)
            companion fun Temperature.boiling() = Temperature(100)
            companion val Plain.One: Plain get() = Plain(1)

            fun test() = listOf(
                Vector.Zero.x,
                Vector.of(2).y,
                Vector.UnitX.x,
                Vector.diagonal(3).y,
                Temperature.boiling().degrees,
                Temperature.Freezing.degrees,
                Plain.One.n,
            )
        """
        assertEquals(listOf(0, 2, 1, -3, 100, 0, 1), run(code))
    }

    @Test
    fun nameBasedDestructuringReadsAnyProperty() {
        val code = """
            class Rect(val width: Int, val height: Int) {
                val area: Int get() = width * height
            }
            value class Size(val width: Int, val height: Int)

            fun test(): List<Any> {
                (val area, val width) = Rect(2, 3)
                (val height) = Size(4, 5)
                val labels = listOf(Rect(1, 2)).map { (val w = width, val a = area) -> "${'$'}w:${'$'}a" }
                val seconds = listOf(1 to "a", 2 to "b").map { [_, second] -> second }
                return listOf(area, width, height, labels, seconds)
            }
        """
        assertEquals(listOf(6, 2, 5, listOf("1:2"), listOf("a", "b")), run(code))
    }

    /** Value classes have no `copy` or `componentN`: using them warns, as any member nothing provides. */
    @Test
    fun valueClassesHaveNoCopyOrComponents() {
        fun warnings(test: String): List<String> {
            val program = KotlinParser.parse("value class Size(val width: Int, val height: Int)\n$test").program
            val warnings = mutableListOf<String>()
            Interpreter(program, Registry(), onError = { warnings += it.message }).call("test")
            return warnings
        }
        assertTrue(warnings("fun test() = Size(1, 2).copy(width = 3)").any { "'copy'" in it })
        assertTrue(warnings("fun test() { val [w, h] = Size(1, 2) }").any { "'component1'" in it })
    }

    @Test
    fun genericValueClasses() {
        val code = """
            value class Range<T>(val start: T, val end: T)
            sealed value class Interval<T> protected constructor(val start: T, val end: T)

            fun test() = listOf(
                Range(1, 2) == Range(1, 2),
                Range(1, 2) == Range(1, 3),
                Range(1, 2).hashCode() == Range(1, 2).hashCode(),
                Range("a", "b").toString(),
            )
        """
        assertEquals(listOf(true, false, true, "Range(start=a, end=b)"), run(code))
    }
}
