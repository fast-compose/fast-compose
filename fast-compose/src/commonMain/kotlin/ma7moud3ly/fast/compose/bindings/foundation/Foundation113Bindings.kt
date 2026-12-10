package ma7moud3ly.fast.compose.bindings.foundation

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.shape.AbsoluteCutCornerShape
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CornerRounding
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.MorphPolygonShape
import androidx.compose.foundation.shape.PolygonShape
import androidx.compose.foundation.shape.PolygonShapeGeometry
import androidx.compose.foundation.shape.PolygonShapeScope
import androidx.compose.foundation.shape.PolygonShapeTransformScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.toPolygonShape
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.input.maxLengthReject
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.then
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.HorizontalAlignmentLine
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.Measured
import androidx.compose.ui.layout.VerticalAlignmentLine
import androidx.compose.ui.unit.dp
import ma7moud3ly.fast.compose.interpreter.Args
import ma7moud3ly.fast.compose.interpreter.Registry

/**
 * Baseline alignment in rows and columns (`alignByBaseline`, `alignBy`), `WindowInsetsSides` and
 * `WindowInsets.only`, input length limits, and polygon shapes (`PolygonShape`, `MorphPolygonShape`,
 * `toPolygonShape()`).
 */
internal fun Registry.foundation113() {
    alignmentLines()
    insetSides()
    inputLimits()
    polygonShapes()
}

private fun Registry.alignmentLines() {
    type<AlignmentLine>("AlignmentLine")
    value("FirstBaseline", FirstBaseline)
    value("LastBaseline", LastBaseline)
    type<Measured>("Measured")
    properties<Measured>("measuredWidth" to { it.measuredWidth }, "measuredHeight" to { it.measuredHeight })
    member<Measured>("get(alignmentLine)") { measured, a ->
        a.typedOrNull<AlignmentLine>("alignmentLine")?.let { measured[it] } ?: AlignmentLine.Unspecified
    }
    member<Modifier>("alignByBaseline") { m, a ->
        when (val scope = a.receivers.firstOrNull { it is RowScope }) {
            is RowScope -> with(scope) { m.alignByBaseline() }
            else -> m.also { a.warn("Modifier.alignByBaseline is only available in Row; it is left out") }
        }
    }
    member<Modifier>("alignBy(alignmentLine: AlignmentLine)") { m, a ->
        val line = a.typedOrNull<AlignmentLine>("alignmentLine")
        when (val scope = a.receivers.firstOrNull { it is RowScope || it is ColumnScope }) {
            is RowScope -> (line as? HorizontalAlignmentLine)?.let { with(scope) { m.alignBy(it) } } ?: m
            is ColumnScope -> (line as? VerticalAlignmentLine)?.let { with(scope) { m.alignBy(it) } } ?: m
            else -> m.also { a.warn("Modifier.alignBy is only available in Row or Column; it is left out") }
        }
    }
    member<Modifier>("alignBy(alignmentLineBlock)") { m, a ->
        val block = a.function1("alignmentLineBlock")
        val line: (Measured) -> Int = { (block(it) as? Number)?.toInt() ?: 0 }
        when (val scope = a.receivers.firstOrNull { it is RowScope || it is ColumnScope }) {
            is RowScope -> with(scope) { m.alignBy(line) }
            is ColumnScope -> with(scope) { m.alignBy(line) }
            else -> m.also { a.warn("Modifier.alignBy is only available in Row or Column; it is left out") }
        }
    }
}

private fun Registry.insetSides() {
    type<WindowInsetsSides>("WindowInsetsSides")
    value("WindowInsetsSides", WindowInsetsSides.Companion)
    constants<WindowInsetsSides.Companion>(
        "Start" to WindowInsetsSides.Start,
        "End" to WindowInsetsSides.End,
        "Top" to WindowInsetsSides.Top,
        "Bottom" to WindowInsetsSides.Bottom,
        "Left" to WindowInsetsSides.Left,
        "Right" to WindowInsetsSides.Right,
        "Horizontal" to WindowInsetsSides.Horizontal,
        "Vertical" to WindowInsetsSides.Vertical,
    )
    member<WindowInsetsSides>("plus(sides)") { sides, a -> sides + a.typed("sides", sides) }
    member<WindowInsets>("only(sides)") { insets, a ->
        insets.only(a.typed("sides", WindowInsetsSides.Horizontal + WindowInsetsSides.Vertical))
    }
}

private fun Registry.inputLimits() {
    value("InputTransformation", InputTransformation.Companion)
    // Deprecated in Compose 1.13, still used by apps.
    @Suppress("DEPRECATION")
    member<InputTransformation>("maxLength(maxLength)") { t, a -> t.maxLength(a.int("maxLength", Int.MAX_VALUE)) }
    member<InputTransformation>("maxLengthTrim(maxLength)") { t, a -> t.maxLengthTrim(a.int("maxLength", Int.MAX_VALUE)) }
    member<InputTransformation>("maxLengthReject(maxLength)") { t, a -> t.maxLengthReject(a.int("maxLength", Int.MAX_VALUE)) }
    member<InputTransformation>("then(next)") { t, a -> a.typedOrNull<InputTransformation>("next")?.let { t.then(it) } ?: t }
}

private fun Registry.polygonShapes() {
    type<CornerRounding>("CornerRounding")
    value("CornerRounding", CornerRounding.Companion)
    constants<CornerRounding.Companion>("Unrounded" to CornerRounding.Unrounded)
    member<CornerRounding.Companion>("dp(radius, smoothing)") { _, a ->
        CornerRounding.dp(a.dp("radius", 0.dp), a.float("smoothing", 0f))
    }
    member<CornerRounding.Companion>("fraction(fraction, smoothing)") { _, a ->
        CornerRounding.fraction(a.float("fraction", 0f), a.float("smoothing", 0f))
    }

    type<PolygonShape>("PolygonShape")
    value("PolygonShape", PolygonShape.Companion)
    member<PolygonShape.Companion>("circle(numVertices)") { _, a -> PolygonShape.circle(a.int("numVertices", 8)) }
    member<PolygonShape.Companion>("pill(smoothing)") { _, a -> PolygonShape.pill(a.float("smoothing", 0f)) }
    member<PolygonShape.Companion>("regularPolygon(numVertices, rounding)") { _, a ->
        PolygonShape.regularPolygon(a.int("numVertices", 3), a.rounding("rounding"))
    }
    member<PolygonShape.Companion>("star(numPoints, innerRadiusRatio, outerRounding, innerRounding)") { _, a ->
        val outer = a.rounding("outerRounding")
        PolygonShape.star(a.int("numPoints", 5), a.float("innerRadiusRatio", 0.5f), outer, a.typed("innerRounding", outer))
    }
    member<PolygonShape.Companion>(
        "pillStar(numPoints, innerRadiusRatio, vertexSpacing, startLocation, outerRounding, innerRounding)",
    ) { _, a ->
        val outer = a.rounding("outerRounding")
        PolygonShape.pillStar(
            numPoints = a.int("numPoints", 8),
            innerRadiusRatio = a.float("innerRadiusRatio", 0.5f),
            vertexSpacing = a.float("vertexSpacing", 0.5f),
            startLocation = a.float("startLocation", 0f),
            outerRounding = outer,
            innerRounding = a.typed("innerRounding", outer),
        )
    }
    member<PolygonShape.Companion>("rectangle(rounding)") { _, a ->
        a.typedOrNull<CornerRounding>("rounding")?.let { PolygonShape.rectangle(it) } ?: PolygonShape.rectangle()
    }
    member<PolygonShape.Companion>("rectangle(topStartRounding, topEndRounding, bottomEndRounding, bottomStartRounding)") { _, a ->
        PolygonShape.rectangle(
            a.rounding("topStartRounding"),
            a.rounding("topEndRounding"),
            a.rounding("bottomEndRounding"),
            a.rounding("bottomStartRounding"),
        )
    }
    member<PolygonShape.Companion>("absoluteRectangle(topLeftRounding, topRightRounding, bottomRightRounding, bottomLeftRounding)") { _, a ->
        PolygonShape.absoluteRectangle(
            a.rounding("topLeftRounding"),
            a.rounding("topRightRounding"),
            a.rounding("bottomRightRounding"),
            a.rounding("bottomLeftRounding"),
        )
    }
    function("MorphPolygonShape(start, end, progress)") { a ->
        val progress = a.calculation("progress")
        MorphPolygonShape(
            a.typed("start", PolygonShape.circle()),
            a.typed("end", PolygonShape.circle()),
        ) { (progress() as? Number)?.toFloat() ?: 0f }
    }
    polygonBuilder()
    member<RoundedCornerShape>("toPolygonShape") { shape, _ -> shape.toPolygonShape() }
    member<CutCornerShape>("toPolygonShape") { shape, _ -> shape.toPolygonShape() }
    member<AbsoluteRoundedCornerShape>("toPolygonShape") { shape, _ -> shape.toPolygonShape() }
    member<AbsoluteCutCornerShape>("toPolygonShape") { shape, _ -> shape.toPolygonShape() }
}

private fun Args.rounding(name: String): CornerRounding = typed(name, CornerRounding.Unrounded)

/** `PolygonShape { polygon(…) }`, `PolygonShapeGeometry(…)`, and `transform { … }` and `copy()` of a polygon shape. */
private fun Registry.polygonBuilder() {
    type<PolygonShapeScope>("PolygonShapeScope")
    type<PolygonShapeGeometry>("PolygonShapeGeometry")
    function("PolygonShape(builder)") { a ->
        val builder = a.scopedCalculation<PolygonShapeScope>("builder")
        PolygonShape { builder() as? PolygonShapeGeometry ?: polygon(numVertices = 4) }
    }
    properties<PolygonShapeScope>("size" to { it.size }, "layoutDirection" to { it.layoutDirection })
    member<PolygonShapeScope>("polygon(numVertices, radius, center, rounding)") { scope, a -> a.polygonGeometry(scope) }
    member<PolygonShapeScope>("polygon(numVertices, perVertexRounding, radius, center)") { scope, a -> a.polygonGeometry(scope) }
    member<PolygonShapeScope>("polygon(vertices, center, rounding)") { scope, a -> a.polygonGeometry(scope) }
    member<PolygonShapeScope>("polygon(vertices, perVertexRounding, center)") { scope, a -> a.polygonGeometry(scope) }
    function("PolygonShapeGeometry(vertices, center, rounding)") { a -> a.geometry() }
    function("PolygonShapeGeometry(vertices, perVertexRounding, center)") { a -> a.geometry() }

    member<PolygonShape>("copy") { shape, _ -> shape.copy() }
    member<PolygonShape>("transform(block)") { shape, a ->
        val block = a.scopedAction<PolygonShapeTransformScope>("block")
        shape.transform { block() }
    }
    type<PolygonShapeTransformScope>("PolygonShapeTransformScope")
    properties<PolygonShapeTransformScope>("size" to { it.size }, "layoutDirection" to { it.layoutDirection })
    member<PolygonShapeTransformScope>("rotate(degrees, pivot)") { scope, a ->
        scope.rotate(a.float("degrees", 0f), a.typed("pivot", Offset.Unspecified))
    }
    member<PolygonShapeTransformScope>("translate(x, y)") { scope, a -> scope.translate(a.float("x", 0f), a.float("y", 0f)) }
    member<PolygonShapeTransformScope>("scale(scaleX, scaleY, pivot)") { scope, a ->
        val scaleX = a.float("scaleX", 1f)
        scope.scale(scaleX, a.float("scaleY", scaleX), a.typed("pivot", Offset.Unspecified))
    }
    member<PolygonShapeTransformScope>("scaleToFit(contentScale, alignment)") { scope, a ->
        scope.scaleToFit(a.typed("contentScale", ContentScale.Fit), a.typed("alignment", Alignment.Center))
    }
    member<PolygonShapeTransformScope>("transform(matrix)") { scope, a -> a.typedOrNull<Matrix>("matrix")?.let { scope.transform(it) } }
}

/**
 * `polygon(…)` of a [PolygonShapeScope], by its arguments: a vertex count or a list of vertices, with one rounding or a
 * rounding per vertex. A list passed in place of the radius or center is the per-vertex rounding.
 */
private fun Args.polygonGeometry(scope: PolygonShapeScope): PolygonShapeGeometry {
    val first = this["numVertices"] ?: this["vertices"]
    val perVertex = listOf("perVertexRounding", "radius", "center").firstNotNullOfOrNull { this[it] as? List<*> }
        ?.filterIsInstance<CornerRounding>()
    val center = this["center"] as? Offset
    val rounding = rounding("rounding")
    if (first is List<*>) {
        val vertices = first.filterIsInstance<Offset>()
        return if (perVertex != null) {
            scope.polygon(vertices, perVertex, center ?: Offset.Unspecified)
        } else {
            scope.polygon(vertices, center ?: Offset.Unspecified, rounding)
        }
    }
    val numVertices = (first as? Number)?.toInt() ?: 4
    val radius = (this["radius"] as? Number)?.toFloat() ?: (scope.size.minDimension / 2f)
    return if (perVertex != null) {
        scope.polygon(numVertices, perVertex, radius, center ?: scope.size.center)
    } else {
        scope.polygon(numVertices, radius, center ?: scope.size.center, rounding)
    }
}

/** `PolygonShapeGeometry(vertices, …)` with one rounding or a rounding per vertex. */
private fun Args.geometry(): PolygonShapeGeometry {
    val vertices = (this["vertices"] as? List<*>).orEmpty().filterIsInstance<Offset>()
    val perVertex = (this["perVertexRounding"] as? List<*> ?: this["center"] as? List<*>)?.filterIsInstance<CornerRounding>()
    val center = this["center"] as? Offset ?: Offset.Unspecified
    return if (perVertex != null) PolygonShapeGeometry(vertices, perVertex, center)
    else PolygonShapeGeometry(vertices, center, rounding("rounding"))
}
