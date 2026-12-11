package ma7moud3ly.fast.compose.interpreter

import androidx.compose.ui.ImageComposeScene
import ma7moud3ly.fast.compose.bindings.foundation.FoundationBindings
import ma7moud3ly.fast.compose.bindings.icons.IconBindings
import ma7moud3ly.fast.compose.bindings.material3.Material3Bindings
import ma7moud3ly.fast.compose.parser.KotlinParser
import kotlin.test.Test
import kotlin.test.assertEquals

/** String and math additions (P129, P143), local extensions and `ColorScheme.copy` (P128), text, layout and shape bindings (P130, P137), Material 3 1.13 extras (P144). */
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

    @Test
    fun kotlin25ExperimentalFunctions() {
        val code = """
            fun test(): List<Any?> {
                val log = mutableListOf<String>()
                val added = true.onTrue { log.add("added") }
                val removed = false.onFalse { log.add("missing") }
                return listOf(
                    added,
                    removed,
                    log,
                    ifOrNull(1 < 2) { "yes" },
                    ifOrNull(2 < 1) { "no" },
                    CodePoint(65).code,
                    'A'.toCodePoint().code,
                    0x1F600.toCodePoint().code,
                )
            }
        """.trimIndent()
        val errors = mutableListOf<RuntimeError>()
        val program = KotlinParser.parse(code).program
        val registry = Registry().apply { install(FoundationBindings) }
        val result = Interpreter(program, registry, onError = { if (!it.isWarning) errors += it }).call("test")
        assertEquals(emptyList(), errors.map { it.message })
        assertEquals(listOf(true, false, listOf("added", "missing"), "yes", null, 65, 65, 0x1F600), result)
    }

    @Test
    fun polygonBuilderAndMaterialExtras() {
        val code = """
            @Composable
            fun Screen() {
                Column {
                    val hexagon = PolygonShape { polygon(6, rounding = CornerRounding.dp(2.dp)) }
                    Box(Modifier.size(40.dp).background(Color.Red, hexagon))
                    val turned = PolygonShape.star(5).copy()
                    turned.transform { rotate(36f) }
                    Box(Modifier.size(40.dp).background(Color.Blue, turned))
                    val triangle = PolygonShape {
                        polygon(listOf(Offset(size.width / 2, 0f), Offset(size.width, size.height), Offset(0f, size.height)))
                    }
                    Box(Modifier.size(40.dp).background(Color.Green, triangle))
                    val searchScroll = rememberSearchBarScrollState()
                    Text("Offset " + searchScroll.scrollOffset)
                    val scroll = rememberScrollState()
                    Column(
                        Modifier.height(80.dp)
                            .verticalScroll(scroll)
                            .nonInteractiveScrollbar(scroll.scrollIndicatorState, Orientation.Vertical),
                    ) {
                        repeat(10) { Text("Row " + it) }
                    }
                    println("done")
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

    @Test
    fun pickersSecureFieldsAndSwipeToDismiss() {
        val code = """
            @Composable
            fun Screen() {
                Column {
                    val dismiss = rememberSwipeToDismissBoxState(positionalThreshold = { it / 3 })
                    SwipeToDismissBox(
                        state = dismiss,
                        backgroundContent = { Text("Delete") },
                        enableDismissFromStartToEnd = false,
                        onDismiss = { println("dismissed " + it) },
                    ) {
                        Text("Swipe me " + dismiss.currentValue)
                    }
                    val time = rememberTimePickerState(initialHour = 9, initialMinute = 30, is24Hour = true)
                    TimePicker(time, Modifier.padding(8.dp))
                    TimePicker(state = time, shapes = TimePickerDefaults.shapes(), layoutType = TimePickerLayoutType.Vertical)
                    TimeInput(state = time)
                    Text("Time " + time.hour + ":" + time.minute)
                    val range = rememberDateRangePickerState(
                        initialSelectedStartDateMillis = 1_700_000_000_000L,
                        initialSelectedEndDateMillis = 1_700_500_000_000L,
                    )
                    DateRangePicker(state = range, modifier = Modifier.height(300.dp), title = { Text("Trip") })
                    Text("From " + range.selectedStartDateMillis)
                    val password = rememberTextFieldState("secret")
                    SecureTextField(state = password, label = { Text("Password") })
                    OutlinedSecureTextField(state = password, textObfuscationMode = TextObfuscationMode.Visible)
                    BasicSecureTextField(state = password, textObfuscationCharacter = '*')
                    ExtendedFloatingActionButton(onClick = {}) { Text("Content form") }
                    ExtendedFloatingActionButton(text = { Text("Text form") }, icon = { Text("+") }, onClick = {})
                    val listState = rememberLazyListState()
                    val parallax = CarouselParallaxScrollEffectState(listState)
                    LazyRow(state = listState, modifier = Modifier.height(60.dp)) {
                        items(5) { index ->
                            Box(
                                Modifier.size(80.dp, 60.dp)
                                    .carouselParallaxScrollEffect(index, parallax, RoundedCornerShape(8.dp))
                                    .background(Color.Gray),
                            )
                        }
                    }
                    println("done")
                }
            }
        """.trimIndent()
        val errors = mutableListOf<RuntimeError>()
        val logs = mutableListOf<String>()
        val program = KotlinParser.parse(code).program
        val registry = Registry().apply { install(FoundationBindings, Material3Bindings, IconBindings) }
        val interpreter = Interpreter(program, registry, onError = { errors += it }, onLog = { logs += it })
        val scene = ImageComposeScene(800, 3000) { interpreter.Render(program.functions.single()) }
        try {
            scene.render()
        } finally {
            scene.close()
        }
        assertEquals(emptyList(), errors.map { it.message })
        assertEquals(listOf("done"), logs)
    }
}
