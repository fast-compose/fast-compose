package ma7moud3ly.fast.compose.interpreter

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import java.util.concurrent.Executors
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import ma7moud3ly.fast.compose.bindings.coil.CoilBindings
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

    @Test
    fun expressiveComponents() {
        val code = """
            @Composable
            fun Screen() {
                Column {
                    LinearWavyProgressIndicator()
                    LinearWavyProgressIndicator(progress = { 0.4f }, amplitude = { 0.5f })
                    CircularWavyProgressIndicator(Modifier.size(40.dp))
                    CircularWavyProgressIndicator({ 0.7f })
                    MediumFlexibleTopAppBar(title = { Text("Title") }, subtitle = { Text("Subtitle") })
                    LargeFlexibleTopAppBar(title = { Text("Large") }, actions = { Text("A") })
                    AppBarRow(maxItemCount = 2) {
                        clickableItem(onClick = {}, icon = { Text("1") }, label = "One")
                        toggleableItem(checked = true, onCheckedChange = {}, icon = { Text("2") }, label = "Two")
                        customItem(appbarContent = { Text("3") }, menuContent = { state -> Text("Three " + state.isShowing) })
                    }
                    AppBarColumn(modifier = Modifier.height(120.dp)) {
                        clickableItem(onClick = {}, icon = { Text("C") }, label = "Column")
                    }
                    val search = rememberSearchBarState()
                    AppBarWithSearch(state = search, inputField = { Text("Search") }, navigationIcon = { Text("<") })
                    BottomSheet(state = rememberBottomSheetState(initialValue = SheetValue.Expanded)) { Text("Sheet") }
                    VerticalDragHandle()
                    ModalWideNavigationRail(hideOnCollapse = false) { Text("Rail") }
                    SegmentedListItem(shapes = ListItemDefaults.segmentedShapes(0, 3)) { Text("Plain") }
                    SegmentedListItem(onClick = {}, shapes = ListItemDefaults.segmentedShapes(1, 3)) { Text("Click") }
                    SegmentedListItem(selected = true, onClick = {}, shapes = ListItemDefaults.segmentedShapes(2, 3)) { Text("Selected") }
                    SegmentedListItem(checked = true, onCheckedChange = {}, shapes = ListItemDefaults.segmentedShapes(0, 1)) { Text("Checked") }
                    DropdownMenuGroup(shapes = MenuDefaults.groupShapes()) { Text("Group") }
                    DropdownMenuPopup(expanded = false, onDismissRequest = {}) { Text("Popup") }
                    MediumFloatingActionButton(onClick = {}) { Text("M") }
                    SmallExtendedFloatingActionButton(onClick = {}) { Text("Content form") }
                    SmallExtendedFloatingActionButton(text = { Text("Text form") }, icon = { Text("+") }, onClick = {})
                    FilledTonalIconToggleButton(checked = true, onCheckedChange = {}) { Text("T") }
                    FilledTonalIconToggleButton(checked = false, onCheckedChange = {}, shapes = IconButtonDefaults.toggleableShapes()) { Text("S") }
                    OutlinedIconToggleButton(checked = true, onCheckedChange = {}) { Text("O") }
                    OutlinedIconToggleButton(checked = true, onCheckedChange = {}, shapes = IconButtonDefaults.toggleableShapes()) { Text("V") }
                    SecondaryScrollableTabRow(selectedTabIndex = 1) {
                        LeadingIconTab(selected = false, onClick = {}, text = { Text("One") }, icon = { Text("1") })
                        LeadingIconTab(selected = true, onClick = {}, text = { Text("Two") }, icon = { Text("2") })
                    }
                    SplitButtonLayout(leadingButton = { Text("Lead") }, trailingButton = { Text("Trail") })
                    val field = rememberScrollFieldState(itemCount = 12, index = 3)
                    ScrollField(state = field, contentDescription = "Hours", modifier = Modifier.height(120.dp))
                    Text("Option " + field.selectedOption)
                    Box(Modifier.size(80.dp)) { Scrim(contentDescription = "Close", alpha = { 0.5f }) }
                    Label(label = { Text("Label") }) { Text("Labeled") }
                    HorizontalCenteredHeroCarousel(rememberCarouselState { 4 }, Modifier.height(80.dp)) { index ->
                        Text("Hero " + index)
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
        val scene = ImageComposeScene(800, 4000) { interpreter.Render(program.functions.single()) }
        try {
            scene.render()
        } finally {
            scene.close()
        }
        assertEquals(emptyList(), errors.map { it.message })
        assertEquals(listOf("done"), logs)
    }

    @Test
    fun flexBoxGridTooltipAndAnimationScopes() {
        val code = """
            import androidx.compose.foundation.layout.GridTrackSize.Companion.Fixed
            import androidx.compose.foundation.layout.GridTrackSize.Companion.Flex

            @Composable
            fun Screen() {
                Column {
                    FlexBox(
                        modifier = Modifier.width(300.dp),
                        config = FlexBoxConfig {
                            direction(FlexDirection.Row)
                            wrap(FlexWrap.Wrap)
                            justifyContent(FlexJustifyContent.SpaceBetween)
                            alignItems(FlexAlignItems.Center)
                            gap(8.dp)
                        },
                    ) {
                        Text("Grow", Modifier.flex {
                            grow(1f)
                            basis(40.dp)
                        })
                        Text("Fixed", Modifier.flex(FlexConfig { alignSelf(FlexAlignSelf.End) }))
                    }
                    FlexBox(config = {
                        direction(FlexDirection.Column)
                        gap(4.dp, 2.dp)
                    }) {
                        Text("Column")
                    }
                    Grid(
                        config = {
                            columns(Fixed(80.dp), Flex(1.fr))
                            row(40.dp)
                            row(GridTrackSize.Auto)
                            gap(4.dp)
                            area("footer", rows = 2..2, columns = 1..2)
                            flow = GridFlow.Row
                        },
                        modifier = Modifier.width(300.dp),
                    ) {
                        Text("A", Modifier.gridItem(row = 1, column = 1))
                        Text("B", Modifier.gridItem(1..1, 2..2))
                        Text("Footer", Modifier.gridItem("footer"))
                    }
                    val tooltip = rememberBasicTooltipState(initialIsVisible = true)
                    BasicTooltipBox(
                        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                        tooltip = { Text("Tip") },
                        state = tooltip,
                    ) {
                        Text("Anchor " + tooltip.isVisible)
                    }
                    SharedTransitionScope { modifier ->
                        Box(modifier) { Text("Shared") }
                    }
                    CapturedAnimatedVisibility(visible = true) { Text("Captured") }
                    CapturedAnimatedVisibility(MutableTransitionState(true)) { Text("State") }
                    println("done")
                }
            }
        """.trimIndent()
        val errors = mutableListOf<RuntimeError>()
        val logs = mutableListOf<String>()
        val program = KotlinParser.parse(code).program
        val registry = Registry().apply { install(FoundationBindings, Material3Bindings, IconBindings) }
        val interpreter = Interpreter(program, registry, onError = { errors += it }, onLog = { logs += it })
        val scene = ImageComposeScene(800, 2000) { interpreter.Render(program.functions.single()) }
        try {
            scene.render()
        } finally {
            scene.close()
        }
        assertEquals(emptyList(), errors.map { it.message })
        assertEquals(listOf("done"), logs)
    }

    @Test
    fun realAppParametersAndOverloads() {
        val code = """
            @Composable
            fun Screen() {
                Column {
                    Box(Modifier.size(40.dp).clip(RoundedCornerShape(percent = 50)))
                    Box(Modifier.size(40.dp).clip(RoundedCornerShape(corner = CornerSize(8.dp))))
                    Box(Modifier.size(40.dp).clip(RoundedCornerShape(CornerSize(25))))
                    Box(Modifier.size(40.dp).border(width = 2.dp, brush = Brush.linearGradient(listOf(Color.Red, Color.Blue)), shape = CircleShape))
                    Text("Wrap", Modifier.fillMaxWidth().wrapContentWidth(Alignment.Start))
                    val scroll = rememberScrollState(0)
                    Text("Scroll " + scroll.value, style = TextStyle(textDirection = TextDirection.Ltr))
                    Box(
                        Modifier.layout { measurable, constraints ->
                            val placeable = measurable.measure(constraints)
                            layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                        },
                    ) {
                        Text("Layout")
                    }
                    val drag = rememberDraggableState { }
                    Box(
                        Modifier.size(40.dp).draggable(
                            state = drag,
                            orientation = Orientation.Horizontal,
                            interactionSource = remember { MutableInteractionSource() },
                            onDragStarted = { },
                            onDragStopped = { },
                        ),
                    )
                    IconToggleButton(checked = true, onCheckedChange = {}) { Text("I") }
                    IconToggleButton(checked = true, onCheckedChange = {}, shapes = IconButtonDefaults.toggleableShapes()) { Text("S") }
                    FilledIconToggleButton(checked = true, onCheckedChange = {}) { Text("F") }
                    FilledIconToggleButton(checked = false, onCheckedChange = {}, shapes = IconButtonDefaults.toggleableShapes()) { Text("G") }
                    SearchBarDefaults.InputField(
                        query = "query",
                        onQueryChange = {},
                        onSearch = {},
                        expanded = false,
                        onExpandedChange = {},
                        interactionSource = remember { MutableInteractionSource() },
                    )
                    val mode = SharedTransitionScope.ResizeMode.scaleToBounds()
                    println(mode == SharedTransitionScope.ResizeMode.RemeasureToBounds)
                }
            }
        """.trimIndent()
        val errors = mutableListOf<RuntimeError>()
        val logs = mutableListOf<String>()
        val program = KotlinParser.parse(code).program
        val registry = Registry().apply { install(FoundationBindings, Material3Bindings, IconBindings) }
        val interpreter = Interpreter(program, registry, onError = { errors += it }, onLog = { logs += it })
        val scene = ImageComposeScene(800, 2000) { interpreter.Render(program.functions.single()) }
        try {
            scene.render()
        } finally {
            scene.close()
        }
        assertEquals(emptyList(), errors.map { it.message })
        assertEquals(listOf("false"), logs)
    }

    @Test
    fun importedNestedClassAndExtensionOverloads() {
        val code = """
            import androidx.compose.ui.text.style.LineHeightStyle.Alignment

            fun Orientation.valueOf(offset: Offset) = when (this) {
                Orientation.Horizontal -> offset.x
                Orientation.Vertical -> offset.y
            }

            fun Orientation.valueOf(intSize: IntSize) = when (this) {
                Orientation.Horizontal -> intSize.width
                Orientation.Vertical -> intSize.height
            }

            @Composable
            fun Screen() {
                Text(
                    "Style",
                    style = TextStyle(lineHeightStyle = LineHeightStyle(alignment = Alignment.Center, trim = LineHeightStyle.Trim.None)),
                )
                println(Orientation.Horizontal.valueOf(IntSize(3, 4)))
                println(Orientation.Vertical.valueOf(Offset(5f, 6f)))
            }
        """.trimIndent()
        val errors = mutableListOf<RuntimeError>()
        val logs = mutableListOf<String>()
        val program = KotlinParser.parse(code).program
        val registry = Registry().apply { install(FoundationBindings, Material3Bindings, IconBindings) }
        val interpreter = Interpreter(program, registry, onError = { errors += it }, onLog = { logs += it })
        val scene = ImageComposeScene(400, 400) { interpreter.Render(program.functions.single { it.name == "Screen" }) }
        try {
            scene.render()
        } finally {
            scene.close()
        }
        assertEquals(emptyList(), errors.map { it.message })
        assertEquals(listOf("3", "6.0"), logs)
    }

    @Test
    fun projectSubclassesOfLibraryTypes() {
        val code = """
            class GlowBrush(private val color: Color) : ShaderBrush() {
                override fun createShader(size: Size): Shader = RadialGradientShader(
                    center = size.center.copy(y = size.height / 4),
                    colors = listOf(color, Color.Transparent),
                    radius = size.maxDimension / 2,
                    colorStops = listOf(0f, 0.9f),
                )
            }

            class TicketShape : Shape {
                override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
                    RoundedCornerShape(8.dp).createOutline(size, layoutDirection, density)
            }

            data class ThumbElement(val color: Color) : ModifierNodeElement<ThumbNode>() {
                override fun create(): ThumbNode = ThumbNode(color)

                override fun update(node: ThumbNode) {
                    node.color = color
                    node.invalidateDraw()
                }
            }

            class ThumbNode(var color: Color) : DrawModifierNode, Modifier.Node() {
                private val shape = RoundedCornerShape(4.dp)

                override fun ContentDrawScope.draw() {
                    drawOutline(shape.createOutline(size, layoutDirection, this), color = color)
                    drawContent()
                    println("drawn")
                }
            }

            @Composable
            fun Screen() {
                Column {
                    Box(Modifier.size(40.dp).background(GlowBrush(Color.Red)))
                    Box(Modifier.size(40.dp).clip(TicketShape()).background(Color.Blue))
                    Box(Modifier.size(40.dp) then ThumbElement(Color.Green)) { Text("T") }
                    val movable = remember { movableContentOf { Text("Movable") } }
                    movable()
                    val labeled = remember { movableContentOf { label: String -> Text(label) } }
                    labeled("Labeled")
                    val model = ImageRequest.Builder(null).data("https://example.com/a.png").crossfade(true).build()
                    println(model)
                }
            }
        """.trimIndent()
        val errors = mutableListOf<RuntimeError>()
        val logs = mutableListOf<String>()
        val program = KotlinParser.parse(code).program
        val registry = Registry().apply { install(FoundationBindings, Material3Bindings, IconBindings, CoilBindings) }
        val interpreter = Interpreter(program, registry, onError = { errors += it }, onLog = { logs += it })
        val scene = ImageComposeScene(400, 600) { interpreter.Render(program.functions.single { it.name == "Screen" }) }
        try {
            scene.render()
        } finally {
            scene.close()
        }
        assertEquals(emptyList(), errors.map { it.message })
        assertEquals(listOf("https://example.com/a.png", "drawn"), logs)
    }

    @Test
    fun commonDefaults() {
        val code = """
            @Composable
            fun Screen() {
                Column {
                    IconButton(onClick = {}, colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.Red)) { Text("I") }
                    IconToggleButton(
                        checked = true,
                        onCheckedChange = {},
                        colors = IconButtonDefaults.iconToggleButtonColors(checkedContentColor = Color.Blue),
                    ) { Text("T") }
                    FilledTonalButton(
                        onClick = {},
                        colors = ButtonDefaults.filledTonalButtonColors(),
                        elevation = ButtonDefaults.filledTonalButtonElevation(defaultElevation = 2.dp),
                        contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                    ) { Text("Tonal") }
                    OutlinedButton(onClick = {}, border = ButtonDefaults.outlinedButtonBorder(enabled = true), shape = ButtonDefaults.outlinedShape) {
                        Text("Outlined")
                    }
                    ElevatedCard(elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)) { Text("Card") }
                    OutlinedCard(border = CardDefaults.outlinedCardBorder()) { Text("Outlined card") }
                    NavigationBar(containerColor = NavigationBarDefaults.containerColor) {
                        NavigationBarItem(
                            selected = true,
                            onClick = {},
                            icon = { Text("1") },
                            colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Green),
                        )
                    }
                    NavigationDrawerItem(
                        label = { Text("Drawer") },
                        selected = true,
                        onClick = {},
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                        colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = Color.Yellow),
                    )
                    ListItem(
                        headlineContent = { Text("List") },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent, headlineColor = Color.Red),
                    )
                    FilterChip(
                        selected = true,
                        onClick = {},
                        label = { Text("Filter") },
                        colors = FilterChipDefaults.filterChipColors(iconColor = Color.Red),
                        border = FilterChipDefaults.filterChipBorder(enabled = true, selected = true),
                    )
                    AssistChip(
                        onClick = {},
                        label = { Text("Assist") },
                        colors = AssistChipDefaults.assistChipColors(),
                        border = AssistChipDefaults.assistChipBorder(enabled = true),
                    )
                    HorizontalDivider(thickness = DividerDefaults.Thickness, color = DividerDefaults.color)
                    LinearProgressIndicator(color = ProgressIndicatorDefaults.linearColor, trackColor = ProgressIndicatorDefaults.linearTrackColor)
                    FloatingActionButton(
                        onClick = {},
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp),
                        shape = FloatingActionButtonDefaults.smallShape,
                    ) { Text("+") }
                    DropdownMenuItem(text = { Text("Menu") }, onClick = {}, colors = MenuDefaults.itemColors(textColor = Color.Red))
                    Surface(color = AlertDialogDefaults.containerColor, shape = AlertDialogDefaults.shape) {
                        Text("Dialog", color = AlertDialogDefaults.titleContentColor)
                    }
                    Snackbar(containerColor = SnackbarDefaults.color, action = { Text("Undo") }) { Text("Snack") }
                    println("done")
                }
            }
        """.trimIndent()
        val errors = mutableListOf<RuntimeError>()
        val logs = mutableListOf<String>()
        val program = KotlinParser.parse(code).program
        val registry = Registry().apply { install(FoundationBindings, Material3Bindings, IconBindings) }
        val interpreter = Interpreter(program, registry, onError = { errors += it }, onLog = { logs += it })
        val scene = ImageComposeScene(800, 2400) { interpreter.Render(program.functions.single()) }
        try {
            scene.render()
        } finally {
            scene.close()
        }
        assertEquals(emptyList(), errors.map { it.message })
        assertEquals(listOf("done"), logs)
    }

    @Test
    fun timeScrollWithFramesBetweenEffects() {
        // Like compose-cli: the scene's effects run on its own thread between frames, not during measure.
        val code = """
            @Composable
            fun Screen() {
                val time = rememberTimePickerState(initialHour = 9, initialMinute = 30, is24Hour = true)
                Column {
                    TimeScroll(state = time, shapes = TimePickerDefaults.shapes())
                    TimeScroll(time, TimePickerDefaults.shapes(), { Text("Toggle") })
                }
            }
        """.trimIndent()
        val errors = mutableListOf<RuntimeError>()
        val program = KotlinParser.parse(code).program
        val registry = Registry().apply { install(FoundationBindings, Material3Bindings, IconBindings) }
        val interpreter = Interpreter(program, registry, onError = { errors += it })
        val executor = Executors.newSingleThreadExecutor()
        val dispatcher = executor.asCoroutineDispatcher()
        try {
            runBlocking(dispatcher) {
                val scene = ImageComposeScene(600, 800, Density(1f), dispatcher) { interpreter.Render(program.functions.single()) }
                try {
                    repeat(5) { frame ->
                        scene.render(frame * 16_000_000L)
                        delay(16)
                    }
                } finally {
                    scene.close()
                }
            }
        } finally {
            dispatcher.close()
        }
        assertEquals(emptyList(), errors.map { it.message })
    }

    @Test
    fun moreProjectSubclassesAndInteractionModifiers() {
        val code = """
            class Dot(private val color: Color) : Painter() {
                override val intrinsicSize: Size get() = Size(20f, 20f)

                override fun DrawScope.onDraw() {
                    drawCircle(color)
                    println("painted")
                }
            }

            class Upper : VisualTransformation {
                override fun filter(text: AnnotatedString): TransformedText =
                    TransformedText(AnnotatedString(text.text.uppercase()), OffsetMapping.Identity)
            }

            class BelowAnchor : PopupPositionProvider {
                override fun calculatePosition(
                    anchorBounds: IntRect,
                    windowSize: IntSize,
                    layoutDirection: LayoutDirection,
                    popupContentSize: IntSize,
                ): IntOffset = IntOffset(anchorBounds.left, anchorBounds.bottom)
            }

            object Corner : Alignment {
                override fun align(size: IntSize, space: IntSize, layoutDirection: LayoutDirection): IntOffset =
                    IntOffset(space.width - size.width, 0)
            }

            enum class Side { Start, End }

            @Composable
            fun Screen() {
                Column {
                    Image(painter = Dot(Color.Red), contentDescription = null)
                    TextField(value = "abc", onValueChange = {}, visualTransformation = Upper())
                    Box(Modifier.size(80.dp), contentAlignment = Corner) { Text("Corner") }
                    Box {
                        Text("Anchor")
                        Popup(popupPositionProvider = BelowAnchor()) { Text("Popup") }
                    }
                    var focused by remember { mutableStateOf(false) }
                    Box(
                        Modifier.size(40.dp)
                            .onFocusChanged { focused = it.isFocused }
                            .onFocusEvent { }
                            .focusProperties { canFocus = false }
                            .focusTarget()
                            .focusGroup()
                            .focusRestorer(),
                    )
                    val anchors = DraggableAnchors {
                        Side.Start at 0f
                        Side.End at 100f
                    }
                    val drag = remember { AnchoredDraggableState(Side.End, anchors) }
                    Box(Modifier.size(40.dp).anchoredDraggable(drag, Orientation.Horizontal))
                    println(drag.currentValue.name + " " + anchors.positionOf(Side.End))
                    Text("A long title that scrolls", Modifier.width(60.dp).basicMarquee(iterations = 2, spacing = MarqueeSpacing(8.dp)))
                    Box(Modifier.size(40.dp).dragAndDropSource { null }.dragAndDropTarget(shouldStartDragAndDrop = { true }, target = drag))
                }
            }
        """.trimIndent()
        val errors = mutableListOf<RuntimeError>()
        val logs = mutableListOf<String>()
        val program = KotlinParser.parse(code).program
        val registry = Registry().apply { install(FoundationBindings, Material3Bindings, IconBindings) }
        val interpreter = Interpreter(program, registry, onError = { errors += it }, onLog = { logs += it })
        val scene = ImageComposeScene(400, 800) { interpreter.Render(program.functions.single { it.name == "Screen" }) }
        try {
            scene.render()
        } finally {
            scene.close()
        }
        assertEquals(emptyList(), errors.map { it.message })
        assertEquals(listOf("End 100.0", "painted"), logs)
    }

    @Test
    fun tabContentTabPositionsSharedAtAndDrawerSheetState() {
        val code = """
            @Composable
            fun Screen() {
                Column {
                    val spec = keyframes {
                        durationMillis = 300
                        0.5f at 100 using LinearEasing
                    }
                    val anchors = DraggableAnchors { "a" at 0f }
                    println("anchors " + anchors.size)
                    TabRow(
                        selectedTabIndex = 0,
                        indicator = { tabPositions ->
                            println("positions " + tabPositions.size)
                            TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(tabPositions[0]))
                        },
                    ) {
                        Tab(selected = true, onClick = {}, modifier = Modifier.heightIn(min = 48.dp)) {
                            println("tab content")
                            Text("Topics")
                        }
                    }
                    ModalDrawerSheet(drawerState = rememberDrawerState(DrawerValue.Open)) {
                        println("drawer")
                    }
                }
            }
        """.trimIndent()
        val errors = mutableListOf<RuntimeError>()
        val logs = mutableListOf<String>()
        val program = KotlinParser.parse(code).program
        val registry = Registry().apply { install(FoundationBindings, Material3Bindings, IconBindings) }
        val interpreter = Interpreter(program, registry, onError = { errors += it }, onLog = { logs += it })
        val scene = ImageComposeScene(400, 800) { interpreter.Render(program.functions.single { it.name == "Screen" }) }
        try {
            scene.render()
        } finally {
            scene.close()
        }
        assertEquals(emptyList(), errors.map { it.message })
        assertEquals(setOf("anchors 1", "tab content", "positions 1", "drawer"), logs.toSet())
    }
}
