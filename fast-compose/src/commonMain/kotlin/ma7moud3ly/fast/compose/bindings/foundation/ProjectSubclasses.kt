package ma7moud3ly.fast.compose.bindings.foundation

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
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.invalidateMeasurement
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import ma7moud3ly.fast.compose.interpreter.ErrorValue
import ma7moud3ly.fast.compose.interpreter.InterpretedObject
import ma7moud3ly.fast.compose.interpreter.Registry

/**
 * Objects of project classes that extend library types, passed where Compose takes those types: a `ShaderBrush`
 * (`createShader`), a `Shape` (`createOutline`) and a `ModifierNodeElement` whose node draws (`ContentDrawScope.draw()`)
 * or measures (`MeasureScope.measure(…)`). Each becomes an instance of the library type that calls the object's members.
 */
internal fun Registry.projectSubclasses() {
    adapter("ShaderBrush") { InterpretedShaderBrush(it) }
    adapter("Shape") { InterpretedShape(it) }
    adapter("ModifierNodeElement") { InterpretedElement(it) }
    member<DrawModifierNode>("invalidateDraw()") { node, _ -> node.invalidateDraw() }
    member<LayoutModifierNode>("invalidateMeasurement()") { node, _ -> node.invalidateMeasurement() }
    properties<Modifier.Node>("coroutineScope" to { it.coroutineScope }, "isAttached" to { it.isAttached })
}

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
