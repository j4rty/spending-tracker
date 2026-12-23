package com.spending.presentation.statistics

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.spending.R
import kotlin.math.min

class PieChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {

    data class Slice(val color: Int, val value: Int)

    var slices: List<Slice> = emptyList()
        set(value) {
            field = value
            invalidate()
        }

    var centerTitle: String = ""
        set(value) {
            field = value
            invalidate()
        }

    var centerSubtitle: String = ""
        set(value) {
            field = value
            invalidate()
        }

    private val density = resources.displayMetrics.density

    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 30 * density
        strokeCap = Paint.Cap.BUTT
    }

    private val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 30 * density
        color = context.getColor(R.color.card_border)
    }

    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.white)
        textSize = 24 * resources.displayMetrics.scaledDensity
        textAlign = Paint.Align.CENTER
        typeface = android.graphics.Typeface.DEFAULT_BOLD
    }

    private val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.text_gray)
        textSize = 13 * resources.displayMetrics.scaledDensity
        textAlign = Paint.Align.CENTER
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val stroke = arcPaint.strokeWidth
        val radius = min(width, height) / 2f - stroke / 2f - 2 * density
        if (radius <= 0f) return

        val cx = width / 2f
        val cy = height / 2f
        val total = slices.sumOf { it.value }

        if (total <= 0) {
            canvas.drawCircle(cx, cy, radius, emptyPaint)
        } else {
            var start = -90f
            slices.forEach { slice ->
                val sweep = slice.value * 360f / total
                arcPaint.color = slice.color
                canvas.drawArc(
                    cx - radius,
                    cy - radius,
                    cx + radius,
                    cy + radius,
                    start + 1.5f,
                    (sweep - 3f).coerceAtLeast(0.5f),
                    false,
                    arcPaint,
                )
                start += sweep
            }
        }

        val titleMetrics = titlePaint.fontMetrics
        val titleHeight = titleMetrics.descent - titleMetrics.ascent
        val gap = 6 * density
        val hasSubtitle = centerSubtitle.isNotEmpty()
        val subtitleMetrics = subtitlePaint.fontMetrics
        val subtitleHeight = if (hasSubtitle) subtitleMetrics.descent - subtitleMetrics.ascent else 0f
        val blockHeight = titleHeight + gap + subtitleHeight
        val top = cy - blockHeight / 2f

        canvas.drawText(centerTitle, cx, top - titleMetrics.ascent, titlePaint)
        if (hasSubtitle) {
            canvas.drawText(
                centerSubtitle,
                cx,
                top + titleHeight + gap - subtitleMetrics.ascent,
                subtitlePaint,
            )
        }
    }
}