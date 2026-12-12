package ma7moud3ly.fast.compose.interpreter

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ma7moud3ly.fast.compose.parser.Diagnostic
import ma7moud3ly.fast.compose.parser.KotlinParser
import ma7moud3ly.fast.compose.parser.ast.Program

/**
 * Parsed project files by path and text. One cache passed to several [SourceLoader]s, or to several
 * `rememberComposeCode` calls, parses each file once, e.g. for every preview of a project. A file with parse errors
 * gives its last version without errors. Safe to use from several threads.
 */
public class ParseCache {
    private class Parsed(val text: String, val program: Program, val diagnostics: List<Diagnostic>)

    private val mutex = Mutex()
    private val parsed = HashMap<String, Parsed>()
    private val lastGood = HashMap<String, Program>()

    /** [file] parsed, with its parse errors; with errors, the program is its last version without errors, if any. */
    internal suspend fun parse(file: SourceFile): Pair<Program, List<Diagnostic>> {
        val cached = mutex.withLock { parsed[file.path]?.takeIf { it.text == file.text } } ?: run {
            val result = KotlinParser.parse(file.text, file.path)
            Parsed(file.text, result.program, result.diagnostics).also { mutex.withLock { parsed[file.path] = it } }
        }
        val errors = cached.diagnostics.filter { it.severity == Diagnostic.Severity.ERROR }
        val program = mutex.withLock {
            if (errors.isEmpty()) cached.program.also { lastGood[file.path] = it } else lastGood[file.path] ?: cached.program
        }
        return program to errors
    }
}
