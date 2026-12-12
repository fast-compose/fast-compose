package ma7moud3ly.fast.compose.interpreter

import androidx.compose.runtime.AbstractApplier
import androidx.compose.runtime.Composition
import androidx.compose.runtime.Recomposer
import androidx.compose.ui.ImageComposeScene
import kotlinx.coroutines.test.runTest
import ma7moud3ly.fast.compose.bindings.foundation.FoundationBindings
import ma7moud3ly.fast.compose.bindings.icons.IconBindings
import ma7moud3ly.fast.compose.bindings.material3.Material3Bindings
import ma7moud3ly.fast.compose.parser.KotlinParser
import kotlin.test.Test
import kotlin.test.assertEquals

/** Material 3 1.13 components: Expressive (P135), state-based overloads (P133) and others (P136). */
class Material313Test {

    @Test
    fun expressiveComponents() {
        val code = """
            @Composable
            fun Screen() {
                MaterialExpressiveTheme(motionScheme = MotionScheme.expressive()) {
                    Column {
                        ShortNavigationBar {
                            ShortNavigationBarItem(
                                selected = true,
                                onClick = {},
                                icon = { Icon(Icons.Default.Home, null) },
                                label = { Text("Home") },
                            )
                        }
                        val railState = rememberWideNavigationRailState()
                        WideNavigationRail(state = railState) {
                            WideNavigationRailItem(
                                selected = true,
                                onClick = {},
                                icon = { Icon(Icons.Default.Home, null) },
                                label = { Text("Home") },
                                railExpanded = railState.targetValue == WideNavigationRailValue.Expanded,
                            )
                        }
                        var checked by remember { mutableStateOf(false) }
                        ToggleButton(checked = checked, onCheckedChange = { checked = it }) { Text("Toggle") }
                        OutlinedToggleButton(
                            checked = true,
                            onCheckedChange = {},
                            shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
                        ) { Text("A") }
                        ButtonGroup(overflowIndicator = { menuState -> ButtonGroupDefaults.OverflowIndicator(menuState = menuState) }) {
                            clickableItem(onClick = {}, label = "One")
                            toggleableItem(checked = false, label = "Two", onCheckedChange = {})
                        }
                        LoadingIndicator()
                        ContainedLoadingIndicator(progress = { 0.5f })
                        HorizontalFloatingToolbar(expanded = true) { Text("Tools") }
                        MediumExtendedFloatingActionButton(onClick = {}) { Text("Medium") }
                        LargeExtendedFloatingActionButton(text = { Text("Large") }, icon = { Icon(Icons.Default.Add, null) }, onClick = {})
                        FloatingActionButtonMenu(
                            expanded = true,
                            button = {
                                ToggleFloatingActionButton(checked = true, onCheckedChange = {}) {
                                    Icon(Icons.Default.Add, null, Modifier.animateIcon({ checkedProgress }))
                                }
                            },
                        ) {
                            FloatingActionButtonMenuItem(onClick = {}, text = { Text("Item") }, icon = { Icon(Icons.Default.Home, null) })
                        }
                        TwoRowsTopAppBar(title = { expanded -> Text(if (expanded) "Big" else "Small") })
                        println("done")
                    }
                }
            }
        """.trimIndent()
        assertRendersWithoutErrors(code)
    }

    @Test
    fun stateBasedComponents() {
        val code = """
            @Composable
            fun Screen() {
                Column {
                    val text = rememberTextFieldState("hi")
                    TextField(state = text, label = { Text("Name") })
                    OutlinedTextField(text)
                    TextField(value = "old", onValueChange = {})
                    val slider = rememberSliderState(value = 0.3f)
                    Slider(slider)
                    Slider(value = 0.5f, onValueChange = {})
                    VerticalSlider(state = slider, onValueChange = {})
                    RangeSlider(state = rememberRangeSliderState(0.2f, 0.8f))
                    val search = rememberSearchBarState()
                    SearchBar(
                        state = search,
                        inputField = { SearchBarDefaults.InputField(textFieldState = text, searchBarState = search, onSearch = {}) },
                    )
                    ListItem { Text("Content") }
                    ListItem(onClick = {}, leadingContent = { Text("L") }) { Text("Click") }
                    ListItem(selected = true, onClick = {}) { Text("Selected") }
                    ListItem(checked = true, onCheckedChange = {}) { Text("Checked") }
                    ListItem(headlineContent = { Text("Headline") })
                    SelectableDropdownMenuItem(selected = true, onClick = {}, text = { Text("A") }, shapes = MenuDefaults.itemShape(0, 2))
                    HorizontalMultiBrowseCarousel(state = rememberCarouselState { 3 }, preferredItemWidth = 120.dp) { index ->
                        Box(Modifier.size(100.dp).maskClip(MaterialTheme.shapes.medium)) { Text("Item " + index) }
                    }
                    println("done")
                }
            }
        """.trimIndent()
        assertRendersWithoutErrors(code)
    }

    @Test
    fun entryArgumentsByName() = runTest {
        val code = """
            @Composable
            fun Greeting(name: String, punctuation: String = "!") {
                println("Hello " + name + punctuation)
            }
        """.trimIndent()
        val logs = mutableListOf<String>()
        val program = KotlinParser.parse(code).program
        val interpreter = Interpreter(program, Registry(), onLog = { logs += it })
        val recomposer = Recomposer(coroutineContext)
        val composition = Composition(object : AbstractApplier<Unit>(Unit) {
            override fun insertTopDown(index: Int, instance: Unit) = Unit
            override fun insertBottomUp(index: Int, instance: Unit) = Unit
            override fun remove(index: Int, count: Int) = Unit
            override fun move(from: Int, to: Int, count: Int) = Unit
            override fun onClear() = Unit
        }, recomposer)
        val greeting = program.functions.single()
        try {
            composition.setContent {
                interpreter.Render(greeting, namedArguments = mapOf("name" to "Ana"))
                interpreter.Render(greeting, listOf("Bo"), mapOf("punctuation" to "?"))
            }
        } finally {
            composition.dispose()
            recomposer.cancel()
        }
        assertEquals(listOf("Hello Ana!", "Hello Bo?"), logs)
    }

    /** Renders the only function of [code] off-screen and checks that it ran to its end without errors. */
    private fun assertRendersWithoutErrors(code: String) {
        val errors = mutableListOf<RuntimeError>()
        val logs = mutableListOf<String>()
        val program = KotlinParser.parse(code).program
        val registry = Registry().apply { install(FoundationBindings, Material3Bindings, IconBindings) }
        val interpreter = Interpreter(program, registry, onError = { if (!it.isWarning) errors += it }, onLog = { logs += it })
        val scene = ImageComposeScene(600, 3000) { interpreter.Render(program.functions.single()) }
        try {
            scene.render()
        } finally {
            scene.close()
        }
        assertEquals(emptyList(), errors.map { it.message })
        assertEquals(listOf("done"), logs)
    }
}
