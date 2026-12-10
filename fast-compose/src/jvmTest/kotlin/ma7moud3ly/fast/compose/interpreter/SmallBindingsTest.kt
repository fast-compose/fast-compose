package ma7moud3ly.fast.compose.interpreter

import androidx.compose.ui.ImageComposeScene
import ma7moud3ly.fast.compose.bindings.foundation.FoundationBindings
import ma7moud3ly.fast.compose.bindings.icons.IconBindings
import ma7moud3ly.fast.compose.bindings.material3.Material3Bindings
import ma7moud3ly.fast.compose.parser.KotlinParser
import kotlin.test.Test
import kotlin.test.assertEquals

/** String and math additions (P129, P143), local extensions and `ColorScheme.copy` (P128), text, layout and shape bindings (P130, P137). */
class SmallBindingsTest {

    @Test
    fun stringsConstantsAndLocalExtensions() {
        val code = """
            fun test(): List<Any?> {
                fun String.shout() = uppercase() + "!"
                val scheme = lightColorScheme().copy(primary = Color.Red, surfaceDim = Color.Blue, primaryFixed = Color.Green)
                return listOf(
                    "  x\n    y".trimIndent(),
                    "|a\n  |b".trimMargin(),
                    "#a\n#b".trimMargin("#"),
                    ">a\n>b".trimMargin(marginPrefix = ">"),
                    TAU > 6.28 && TAU < 6.29,
                    "hi".shout(),
                    scheme.primary == Color.Red,
                    scheme.surfaceDim == Color.Blue,
                    scheme.primaryFixed == Color.Green,
                )
            }
        """.trimIndent()
        val errors = mutableListOf<RuntimeError>()
        val program = KotlinParser.parse(code).program
        val registry = Registry().apply { install(FoundationBindings, Material3Bindings) }
        val result = Interpreter(program, registry, onError = { if (!it.isWarning) errors += it }).call("test")
        assertEquals(emptyList(), errors.map { it.message })
        assertEquals(listOf("x\n  y", "a\nb", "a\nb", "a\nb", true, "HI!", true, true, true), result)
    }

    @Test
    fun textLayoutAndShapes() {
        val code = """
            @Composable
            fun Screen() {
                @Composable
                fun Color.fade(): Color = copy(alpha = 0.5f)
                MaterialTheme(colorScheme = lightColorScheme().copy(primary = Color.Red.fade())) {
                    Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))) {
                        val gradient = Brush.horizontalGradient(listOf(Color.Red, Color.Blue))
                        Text("Gradient", style = MaterialTheme.typography.titleLarge.copy(brush = gradient))
                        Text("Brush", style = TextStyle(brush = gradient, alpha = 0.8f, fontSize = 20.sp))
                        Row {
                            Text("A", Modifier.alignByBaseline())
                            Text("B", Modifier.alignBy(FirstBaseline), fontSize = 24.sp)
                            Text("C", Modifier.alignBy { it.measuredHeight / 2 })
                        }
                        Column { Text("D", Modifier.alignBy { it.measuredWidth }) }
                        OutlinedTextField(
                            rememberTextFieldState("abcdef"),
                            inputTransformation = InputTransformation.maxLengthTrim(3).then(InputTransformation.maxLengthReject(5)),
                        )
                        Box(Modifier.size(40.dp).clip(PolygonShape.star(5, outerRounding = CornerRounding.dp(4.dp))).background(Color.Red))
                        Box(Modifier.size(40.dp).background(Color.Blue, RoundedCornerShape(8.dp).toPolygonShape()))
                        Box(Modifier.size(40.dp).background(Color.Green, PolygonShape.pillStar(8)))
                        val morph = MorphPolygonShape(PolygonShape.circle(), PolygonShape.rectangle(CornerRounding.fraction(0.2f)), { 0.5f })
                        Box(Modifier.size(40.dp).background(Color.Black, morph))
                        println("done")
                    }
                }
            }
        """.trimIndent()
        val errors = mutableListOf<RuntimeError>()
        val logs = mutableListOf<String>()
        val program = KotlinParser.parse(code).program
        val registry = Registry().apply { install(FoundationBindings, Material3Bindings, IconBindings) }
        val interpreter = Interpreter(program, registry, onError = { errors += it }, onLog = { logs += it })
        val scene = ImageComposeScene(600, 1200) { interpreter.Render(program.functions.single()) }
        try {
            scene.render()
        } finally {
            scene.close()
        }
        assertEquals(emptyList(), errors.map { it.message })
        assertEquals(listOf("done"), logs)
    }
}
