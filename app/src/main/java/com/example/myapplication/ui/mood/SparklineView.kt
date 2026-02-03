package com.example.myapplication.ui.mood

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import kotlin.math.max
import kotlin.math.min

class CreativeSparklineView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyle: Int = 0
) : View(context, attrs, defStyle) {

    private var values: List<Float> = emptyList()
    private var labels: List<String> = emptyList()
    private var animProgress: Float = 1f

    // ===== Colors (graph background is white as requested) =====
    private val bgColor   = Color.WHITE                    // WHITE background for the graph
    private val gridColor = Color.parseColor("#E5E7EB")    // light gray grid
    private val axisColor = Color.parseColor("#1F2937")    // dark axis
    private val lineStart = Color.parseColor("#7CD4FF")
    private val lineEnd   = Color.parseColor("#E1F5FE")
    private val fillColor = Color.parseColor("#5539C6FF")
    private val dotColor  = Color.parseColor("#2563EB")
    private val xLabelColor= Color.parseColor("#374151")   // bottom (day) labels
    private val yLabelColor= Color.parseColor("#374151")   // y-axis labels

    // ===== Paints =====
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = gridColor; style = Paint.Style.STROKE; strokeWidth = dp(1f)
        pathEffect = DashPathEffect(floatArrayOf(dp(4f), dp(4f)), 0f)
    }
    private val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = axisColor; style = Paint.Style.STROKE; strokeWidth = dp(1.2f)
    }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = dp(2f)
        strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = fillColor
    }
    private val dotPaint  = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = dotColor
    }
    private val xLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = xLabelColor; textSize = sp(11f); textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        setShadowLayer(2f, 0f, 1f, 0x22000000.toInt())
    }
    private val yLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = yLabelColor; textSize = sp(11f); textAlign = Paint.Align.RIGHT
    }

    // ===== Paths =====
    private val linePath = Path()
    private val fillPath = Path()

    // ===== Layout insets =====
    // Base paddings (we add view XML padding on top). Left pad grows dynamically to fit Y-labels.
    private val baseRightPad  = 24f
    private val baseTopPad    = 24f
    private val baseBottomPad = 170f   // room for day labels (above nav)
    private val yTickLength   = dp(6f)
    private val yAxisLabelPad = dp(6f)
    private val yTicks        = 5      // 5 horizontal grid lines including top/bottom

    // ===== Public API =====
    fun setData(points: List<Float>, dayLabels: List<String>) {
        values = points
        labels = dayLabels
        startAnim()
    }

    private fun startAnim() {
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 900
            addUpdateListener {
                animProgress = it.animatedValue as Float
                invalidate()
            }
        }.start()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // --- Background (graph only) ---
        canvas.drawColor(bgColor)

        if (values.isEmpty()) return

        val w = width.toFloat()
        val h = height.toFloat()

        // Determine label width to reserve space at left
        val (minV, maxV) = dataMinMax()
        val range = max(0.0001f, maxV - minV)
        val sampleLabel = valueLabel(maxV, minV, maxV) // worst-case width near top value
        val yLabelMaxWidth = yLabelPaint.measureText(sampleLabel)

        // Effective paddings = base + XML padding (+ dynamic y-label width)
        val leftPad   = paddingLeft + yLabelMaxWidth + yAxisLabelPad + yTickLength + dp(6f)
        val rightPad  = paddingRight + baseRightPad
        val topPad    = paddingTop + baseTopPad
        val bottomPad = paddingBottom + baseBottomPad

        val usableW = max(1f, w - leftPad - rightPad)
        val usableH = max(1f, h - topPad - bottomPad)

        // --- Grid & Y-axis ---
        drawYAxisAndGrid(canvas, leftPad, topPad, bottomPad, w, usableH, minV, maxV)

        // --- Line gradient shader ---
        linePaint.shader = LinearGradient(
            leftPad, topPad, w - rightPad, h - bottomPad,
            lineStart, lineEnd, Shader.TileMode.CLAMP
        )

        // --- Animated path building ---
        val count = values.size
        val lastIndexToDraw = max(0, min(count - 1, (animProgress * (count - 1)).toInt()))
        val partialFactor = (animProgress * (count - 1)) - lastIndexToDraw

        fun pointAt(index: Int): Pair<Float, Float> {
            val x = leftPad + (index / max(1, count - 1).toFloat()) * usableW
            val norm = (values[index] - minV) / range
            val y = topPad + (1f - norm) * usableH
            return x to y
        }

        linePath.reset()
        fillPath.reset()

        // Start
        val (sx, sy) = pointAt(0)
        linePath.moveTo(sx, sy)
        fillPath.moveTo(sx, h - bottomPad)
        fillPath.lineTo(sx, sy)

        // Full segments
        for (i in 1..lastIndexToDraw) {
            val (x, y) = pointAt(i)
            linePath.lineTo(x, y)
            fillPath.lineTo(x, y)
        }

        // Partial to next
        if (lastIndexToDraw < count - 1) {
            val (x1, y1) = pointAt(lastIndexToDraw)
            val (x2, y2) = pointAt(lastIndexToDraw + 1)
            val px = x1 + (x2 - x1) * partialFactor
            val py = y1 + (y2 - y1) * partialFactor
            linePath.lineTo(px, py)
            fillPath.lineTo(px, py)
        }

        // Close fill to baseline
        val endX = if (lastIndexToDraw < count - 1) {
            val (x1, _) = pointAt(lastIndexToDraw)
            val (x2, _) = pointAt(lastIndexToDraw + 1)
            x1 + (x2 - x1) * partialFactor
        } else pointAt(lastIndexToDraw).first

        fillPath.lineTo(endX, h - bottomPad)
        fillPath.close()

        // Draw fill + line
        canvas.drawPath(fillPath, fillPaint)
        canvas.drawPath(linePath, linePaint)

        // Dots
        val dotRadius = dp(3f)
        for (i in 0..lastIndexToDraw) {
            val (x, y) = pointAt(i)
            canvas.drawCircle(x, y, dotRadius, dotPaint)
        }
        if (lastIndexToDraw < count - 1) {
            val (x1, y1) = pointAt(lastIndexToDraw)
            val (x2, y2) = pointAt(lastIndexToDraw + 1)
            val px = x1 + (x2 - x1) * partialFactor
            val py = y1 + (y2 - y1) * partialFactor
            canvas.drawCircle(px, py, dotRadius, dotPaint)
        }

        // Bottom (day) labels kept safely above nav
        if (labels.isNotEmpty()) {
            val labelY = h - bottomPad * 0.55f
            for (i in values.indices) {
                val x = leftPad + (i / max(1, count - 1).toFloat()) * usableW
                canvas.drawText(labels.getOrNull(i) ?: "", x, labelY, xLabelPaint)
            }
        }
    }

    // ===== Axis & grid drawing =====
    private fun drawYAxisAndGrid(
        canvas: Canvas,
        leftPad: Float,
        topPad: Float,
        bottomPad: Float,
        width: Float,
        usableH: Float,
        minV: Float,
        maxV: Float
    ) {
        val axisX = leftPad - yTickLength // axis sits where ticks start
        val bottom = height.toFloat() - bottomPad
        val top = topPad

        // Y axis line
        canvas.drawLine(axisX, top, axisX, bottom, axisPaint)

        val range = max(0.0001f, maxV - minV)

        for (i in 0..yTicks) {
            val t = i / yTicks.toFloat()   // 0..1
            val y = top + t * usableH

            // grid line (full width area to the right of axis)
            canvas.drawLine(leftPad, y, width - (paddingRight + baseRightPad), y, gridPaint)

            // tick
            canvas.drawLine(axisX, y, axisX + yTickLength, y, axisPaint)

            // label (aligned to the left of tick start)
            val value = minV + range * t
            val label = valueLabel(value, minV, maxV)
            val textX = axisX - yAxisLabelPad
            val textY = y + yLabelPaint.textSize * 0.35f
            canvas.drawText(label, textX, textY, yLabelPaint)
        }
    }

    // ===== Helpers =====
    private fun dataMinMax(): Pair<Float, Float> {
        var minV = Float.POSITIVE_INFINITY
        var maxV = Float.NEGATIVE_INFINITY
        for (v in values) {
            minV = min(minV, v)
            maxV = max(maxV, v)
        }
        if (minV == Float.POSITIVE_INFINITY) minV = 0f
        if (maxV == Float.NEGATIVE_INFINITY) maxV = 1f
        if (maxV - minV < 1e-6f) {
            // Avoid a flat range by expanding slightly around the single value
            val mid = minV
            minV = mid - 0.5f
            maxV = mid + 0.5f
        }
        return minV to maxV
    }

    private fun valueLabel(v: Float, minV: Float, maxV: Float): String {
        val range = max(1e-6f, maxV - minV)
        val decimals = when {
            range >= 100f -> 0
            range >= 10f  -> 1
            else          -> 2
        }
        return "%.${decimals}f".format(v)
    }

    private fun dp(v: Float): Float = v * resources.displayMetrics.density
    private fun sp(v: Float): Float = v * resources.displayMetrics.scaledDensity
}
