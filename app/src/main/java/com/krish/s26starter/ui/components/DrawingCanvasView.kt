package com.krish.s26starter.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.krish.s26starter.data.CanvasPaperStyle
import com.krish.s26starter.data.DrawingStroke
import com.krish.s26starter.data.DrawingTool
import com.krish.s26starter.data.StrokePoint
import com.krish.s26starter.ui.theme.LocalIsLaylaDark
import com.krish.s26starter.ui.theme.resolveInkColor
import kotlin.math.hypot

@Composable
fun DrawingThumbnailCanvas(
    strokes: List<DrawingStroke>,
    paperStyle: CanvasPaperStyle,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsLaylaDark.current
    val guideColor = if (isDark) Color(0xFFE6E0D6).copy(alpha = 0.09f) else Color(0xFF2D2A26).copy(alpha = 0.08f)

    Canvas(
        modifier = modifier
            .background(backgroundColor)
            .clipToBounds(),
    ) {
        drawPaperGuides(paperStyle, guideColor, dense = true)
        strokes.forEach { stroke ->
            drawSmoothStroke(stroke, isDark)
        }
    }
}

@Composable
fun InteractiveDrawingCanvas(
    strokes: List<DrawingStroke>,
    activeTool: DrawingTool,
    activeColorId: String,
    strokeWidthFraction: Float,
    paperStyle: CanvasPaperStyle,
    backgroundColor: Color,
    onStrokeAdded: (DrawingStroke) -> Unit,
    onStrokesErased: (List<DrawingStroke>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsLaylaDark.current
    val guideColor = if (isDark) Color(0xFFE6E0D6).copy(alpha = 0.11f) else Color(0xFF2D2A26).copy(alpha = 0.09f)

    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var inProgressStroke by remember { mutableStateOf<DrawingStroke?>(null) }

    val latestStrokes by rememberUpdatedState(strokes)
    val latestTool by rememberUpdatedState(activeTool)
    val latestColorId by rememberUpdatedState(activeColorId)
    val latestWidth by rememberUpdatedState(strokeWidthFraction)

    fun toNormalized(offset: Offset): StrokePoint? {
        if (canvasSize.width <= 0 || canvasSize.height <= 0) return null
        return StrokePoint(
            x = (offset.x / canvasSize.width.toFloat()).coerceIn(0f, 1f),
            y = (offset.y / canvasSize.height.toFloat()).coerceIn(0f, 1f),
        )
    }

    fun eraseNear(point: StrokePoint) {
        val eraseRadius = 0.045f
        val remaining = latestStrokes.filterNot { stroke ->
            stroke.points.any { pt -> hypot(pt.x - point.x, pt.y - point.y) <= eraseRadius }
        }
        if (remaining.size != latestStrokes.size) {
            onStrokesErased(remaining)
        }
    }

    Box(
        modifier = modifier
            .background(backgroundColor)
            .clipToBounds()
            .onSizeChanged { canvasSize = it }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val pt = toNormalized(offset) ?: return@detectTapGestures
                    if (latestTool == DrawingTool.ERASER) {
                        eraseNear(pt)
                    } else {
                        val dotStroke = DrawingStroke(
                            points = listOf(pt, StrokePoint((pt.x + 0.001f).coerceAtMost(1f), pt.y)),
                            colorId = latestColorId,
                            widthFraction = if (latestTool == DrawingTool.HIGHLIGHTER) latestWidth * 2.4f else latestWidth,
                            isHighlighter = latestTool == DrawingTool.HIGHLIGHTER,
                        )
                        onStrokeAdded(dotStroke)
                    }
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { startOffset ->
                        val pt = toNormalized(startOffset) ?: return@detectDragGestures
                        if (latestTool == DrawingTool.ERASER) {
                            eraseNear(pt)
                        } else {
                            inProgressStroke = DrawingStroke(
                                points = listOf(pt),
                                colorId = latestColorId,
                                widthFraction = if (latestTool == DrawingTool.HIGHLIGHTER) latestWidth * 2.4f else latestWidth,
                                isHighlighter = latestTool == DrawingTool.HIGHLIGHTER,
                            )
                        }
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val pt = toNormalized(change.position) ?: return@detectDragGestures
                        if (latestTool == DrawingTool.ERASER) {
                            eraseNear(pt)
                        } else {
                            val current = inProgressStroke ?: return@detectDragGestures
                            val last = current.points.lastOrNull()
                            if (last == null || hypot(pt.x - last.x, pt.y - last.y) >= 0.003f) {
                                inProgressStroke = current.copy(points = current.points + pt)
                            }
                        }
                    },
                    onDragEnd = {
                        inProgressStroke?.let { finished ->
                            if (finished.points.isNotEmpty()) {
                                onStrokeAdded(finished)
                            }
                        }
                        inProgressStroke = null
                    },
                    onDragCancel = {
                        inProgressStroke = null
                    },
                )
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawPaperGuides(paperStyle, guideColor, dense = false)
            strokes.forEach { stroke ->
                drawSmoothStroke(stroke, isDark)
            }
            inProgressStroke?.let { active ->
                drawSmoothStroke(active, isDark)
            }
        }
    }
}

private fun DrawScope.drawPaperGuides(
    style: CanvasPaperStyle,
    guideColor: Color,
    dense: Boolean,
) {
    when (style) {
        CanvasPaperStyle.BLANK -> Unit
        CanvasPaperStyle.DOTTED -> {
            val step = if (dense) 14.dp.toPx() else 24.dp.toPx()
            val dotRadius = if (dense) 1.dp.toPx() else 1.4.dp.toPx()
            var y = step
            while (y < size.height) {
                var x = step
                while (x < size.width) {
                    drawCircle(color = guideColor, radius = dotRadius, center = Offset(x, y))
                    x += step
                }
                y += step
            }
        }
        CanvasPaperStyle.LINED -> {
            val step = if (dense) 18.dp.toPx() else 32.dp.toPx()
            var y = step
            while (y < size.height) {
                drawLine(
                    color = guideColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                )
                y += step
            }
        }
    }
}

private fun DrawScope.drawSmoothStroke(
    stroke: DrawingStroke,
    isDark: Boolean,
) {
    if (stroke.points.isEmpty()) return

    val baseColor = resolveInkColor(stroke.colorId, isDark)
    val drawColor = if (stroke.isHighlighter) baseColor.copy(alpha = 0.34f) else baseColor
    val pxWidth = (stroke.widthFraction * size.minDimension).coerceAtLeast(1.8f)

    if (stroke.points.size == 1) {
        val p = stroke.points.first()
        drawCircle(
            color = drawColor,
            radius = pxWidth / 2f,
            center = Offset(p.x * size.width, p.y * size.height),
        )
        return
    }

    val path = Path()
    val first = stroke.points.first()
    var prevX = first.x * size.width
    var prevY = first.y * size.height
    path.moveTo(prevX, prevY)

    for (i in 1 until stroke.points.size) {
        val curr = stroke.points[i]
        val currX = curr.x * size.width
        val currY = curr.y * size.height
        val midX = (prevX + currX) / 2f
        val midY = (prevY + currY) / 2f
        path.quadraticTo(prevX, prevY, midX, midY)
        prevX = currX
        prevY = currY
    }
    path.lineTo(prevX, prevY)

    drawPath(
        path = path,
        color = drawColor,
        style = Stroke(
            width = pxWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        ),
    )
}
