package ma7moud3ly.fast.compose.bindings.foundation

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.invalidateMeasurement
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.PopupPositionProvider
import ma7moud3ly.fast.compose.interpreter.ErrorValue
import ma7moud3ly.fast.compose.interpreter.InterpretedObject
import ma7moud3ly.fast.compose.interpreter.Registry

/**
 * Objects of project classes that extend library types, passed where Compose takes those types: a `ShaderBrush`
 * (`createShader`), a `Shape` (`createOutline`), a `ModifierNodeElement` whose node draws (`ContentDrawScope.draw()`)
 * or measures (`MeasureScope.measure(…)`), a `Painter` (`DrawScope.onDraw()`, `intrinsicSize`), a
 * `VisualTransformation` (`filter`) with its `OffsetMapping`, a `PopupPositionProvider` (`calculatePosition`) and an
 * `Alignment` (`align`). Each becomes an instance of the library type that calls the object's members.
 */
internal fun Registry.projectSubclasses() {
    adapter("ShaderBrush") { InterpretedShaderBrush(it) }
    adapter("Shape") { InterpretedShape(it) }
    adapter("ModifierNodeElement") { InterpretedElement(it) }
    adapter("Painter") { InterpretedPainter(it) }
    adapter("VisualTransformation") { InterpretedVisualTransformation(it) }
    adapter("OffsetMapping") { InterpretedOffsetMapping(it) }
    adapter("PopupPositionProvider") { InterpretedPopupPositionProvider(it) }
    adapter("Alignment") { InterpretedAlignment(it) }
    textTransformations()
    type<IntRect>("IntRect")
    properties<IntRect>(
        "left" to { it.left },
        "top" to { it.top },
        "right" to { it.right },
        "bottom" to { it.bottom },
        "width" to { it.width },
        "height" to { it.height },
        "size" to { it.size },
        "center" to { it.center },
        "topLeft" to { it.topLeft },
        "topCenter" to { it.topCenter },
        "topRight" to { it.topRight },
        "bottomLeft" to { it.bottomLeft },
        "bottomCenter" to { it.bottomCenter },
        "bottomRight" to { it.bottomRight },
    )
    function("IntRect(left, top, right, bottom)") { a -> IntRect(a.int("left", 0), a.int("top", 0), a.int("right", 0), a.int("bottom", 0)) }
    member<DrawModifierNode>("invalidateDraw()") { node, _ -> node.invalidateDraw() }
    member<LayoutModifierNode>("invalidateMeasurement()") { node, _ -> node.invalidateMeasurement() }
    properties<Modifier.Node>("coroutineScope" to { it.coroutineScope }, "isAttached" to { it.isAttached })
}

/** `TransformedText`, `OffsetMapping.Identity` and `VisualTransformation { text -> … }`, for project transformations. */
// `VisualTransformation` is deprecated in Compose 1.13; preview code still uses it.
@Suppress("DEPRECATION")
private fun Registry.textTransformations() {
    type<TransformedText>("TransformedText")
    function("TransformedText(text, offsetMapping)") { a ->
        val text = a["text"].let { it as? AnnotatedString ?: AnnotatedString(it?.toString().orEmpty()) }
        TransformedText(text, a.typed<OffsetMapping>("offsetMapping", OffsetMapping.Identity))
    }
    properties<TransformedText>("text" to { it.text }, "offsetMapping" to { it.offsetMapping })
    type<OffsetMapping>("OffsetMapping")
    value("OffsetMapping", OffsetMappings)
    constants<OffsetMappings>("Identity" to OffsetMapping.Identity)
    member<OffsetMapping>("originalToTransformed(offset)") { mapping, a -> mapping.originalToTransformed(a.int("offset", 0)) }
    member<OffsetMapping>("transformedToOriginal(offset)") { mapping, a -> mapping.transformedToOriginal(a.int("offset", 0)) }
    // `VisualTransformation { text -> … }` builds one from a lambda.
    function("VisualTransformation(filter)") { a ->
        val filter = a.function1("filter")
        VisualTransformation { text -> filter(text) as? TransformedText ?: TransformedText(text, OffsetMapping.Identity) }
    }
}

/** `OffsetMapping` as a name, for `OffsetMapping.Identity`. */
private object OffsetMappings

/** A project `ShaderBrush`; a failing `createShader` draws nothing. */
private class InterpretedShaderBrush(private val brush: InterpretedObject) : ShaderBrush() {
    override fun createShader(size: Size): Shader =
        brush.call("createShader", listOf(size)) as? Shader
            ?: LinearGradientShader(Offset.Zero, Offset(size.width, 0f), listOf(Color.Transparent, Color.Transparent))

    override fun equals(other: Any?): Boolean = other is InterpretedShaderBrush && other.brush.value == brush.value

    override fun hashCode(): Int = brush.value.hashCode()
}

/** A project `Shape`; a failing `createOutline` gives a rectangle. */
private class InterpretedShape(private val shape: InterpretedObject) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        shape.call("createOutline", listOf(size, layoutDirection, density)) as? Outline ?: Outline.Rectangle(size.toRect())

    override fun equals(other: Any?): Boolean = other is InterpretedShape && other.shape.value == shape.value

    override fun hashCode(): Int = shape.value.hashCode()
}

/** A project `Painter`; its `intrinsicSize` is unspecified unless it declares one. */
private class InterpretedPainter(private val painter: InterpretedObject) : Painter() {
    override val intrinsicSize: Size
        get() = if (painter.hasProperty("intrinsicSize")) painter.read("intrinsicSize") as? Size ?: Size.Unspecified else Size.Unspecified

    override fun DrawScope.onDraw() {
        painter.callOn("onDraw", this, emptyList())
    }

    override fun equals(other: Any?): Boolean = other is InterpretedPainter && other.painter.value == painter.value

    override fun hashCode(): Int = painter.value.hashCode()
}

/** A project `VisualTransformation`; a failing `filter` leaves the text as it is. */
@Suppress("DEPRECATION")
private class InterpretedVisualTransformation(private val transformation: InterpretedObject) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText =
        transformation.call("filter", listOf(text)) as? TransformedText ?: TransformedText(text, OffsetMapping.Identity)

    override fun equals(other: Any?): Boolean =
        other is InterpretedVisualTransformation && other.transformation.value == transformation.value

    override fun hashCode(): Int = transformation.value.hashCode()
}

/** A project `OffsetMapping`; a failing function keeps the offset. */
@Suppress("DEPRECATION")
private class InterpretedOffsetMapping(private val mapping: InterpretedObject) : OffsetMapping {
    override fun originalToTransformed(offset: Int): Int =
        (mapping.call("originalToTransformed", listOf(offset)) as? Number)?.toInt() ?: offset

    override fun transformedToOriginal(offset: Int): Int =
        (mapping.call("transformedToOriginal", listOf(offset)) as? Number)?.toInt() ?: offset
}

/** A project `PopupPositionProvider`; a failing `calculatePosition` places the popup at the window's top left. */
private class InterpretedPopupPositionProvider(private val provider: InterpretedObject) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset =
        provider.call("calculatePosition", listOf(anchorBounds, windowSize, layoutDirection, popupContentSize)) as? IntOffset
            ?: IntOffset.Zero
}

/** A project `Alignment`; a failing `align` places the content at the top start. */
private class InterpretedAlignment(private val alignment: InterpretedObject) : Alignment {
    override fun align(size: IntSize, space: IntSize, layoutDirection: LayoutDirection): IntOffset =
        alignment.call("align", listOf(size, space, layoutDirection)) as? IntOffset ?: IntOffset.Zero

    override fun equals(other: Any?): Boolean = other is InterpretedAlignment && other.alignment.value == alignment.value

    override fun hashCode(): Int = alignment.value.hashCode()
}

/** A project `ModifierNodeElement`: its `create()` gives the node and its `update(node)` updates it. */
private class InterpretedElement(private val element: InterpretedObject) : ModifierNodeElement<InterpretedNode>() {
    override fun create(): InterpretedNode = InterpretedNode(element.objectOf(element.call("create", emptyList())))

    override fun update(node: InterpretedNode) {
        node.interpreted?.let { element.call("update", listOf(it.value)) }
    }

    override fun equals(other: Any?): Boolean = other is InterpretedElement && other.element.value == element.value

    override fun hashCode(): Int = element.value.hashCode()
}

/**
 * The node of a project `ModifierNodeElement`. It draws and measures through the node's `draw` and `measure` when it
 * declares them, and otherwise draws and measures the content as it is. Members the node doesn't declare, such as
 * `invalidateDraw()`, run on this node.
 */
private class InterpretedNode(val interpreted: InterpretedObject?) : Modifier.Node(), DrawModifierNode, LayoutModifierNode {
    private val draws = interpreted?.hasFunction("draw") == true
    private val measures = interpreted?.hasFunction("measure") == true

    init {
        interpreted?.attach(this)
    }

    override fun ContentDrawScope.draw() {
        if (!draws || interpreted?.callOn("draw", this, emptyList()) is ErrorValue) drawContent()
    }

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val result = if (measures) interpreted?.callOn("measure", this, listOf(measurable, constraints)) as? MeasureResult else null
        return result ?: measurable.measure(constraints).let { placeable ->
            layout(placeable.width, placeable.height) { placeable.place(0, 0) }
        }
    }

    override fun onAttach() {
        if (interpreted?.hasFunction("onAttach") == true) interpreted.call("onAttach", emptyList())
    }

    override fun onDetach() {
        if (interpreted?.hasFunction("onDetach") == true) interpreted.call("onDetach", emptyList())
    }
}
