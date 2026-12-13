@file:OptIn(ExperimentalUnicodeApi::class)

package ma7moud3ly.fast.compose.bindings.foundation

import ma7moud3ly.fast.compose.interpreter.Registry
import kotlin.text.unicode.CodePoint
import kotlin.text.unicode.ExperimentalUnicodeApi
import kotlin.text.unicode.toCodePoint

/**
 * Kotlin 2.5's experimental `CodePoint`: `CodePoint(code)`, its `code`, and `toCodePoint()` on `Int` and `Char`.
 * Throws `NoClassDefFoundError` on a JVM whose Kotlin standard library is older than 2.5.
 */
internal fun Registry.unicode() {
    type<CodePoint>("CodePoint")
    function("CodePoint(code)") { a -> CodePoint(a.int("code", 0)) }
    properties<CodePoint>("code" to { it.code })
    member<Int>("toCodePoint") { code, _ -> code.toCodePoint() }
    member<Char>("toCodePoint") { char, _ -> char.toCodePoint() }
}
