package com.utxicotepec.proyecto_integrador_android_studio

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

data class DonutSlice(
    val percentage: Float,
    val color: Int
)

class DonutChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var slices: List<DonutSlice> = emptyList()

    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.BUTT
    }

    private val separatorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = ContextCompat.getColor(context, R.color.card_gray_bg)
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    private val arcRect = RectF()

    init {
        val blue = runCatching { ContextCompat.getColor(context, R.color.chart_blue) }.getOrDefault(Color.parseColor("#1570EF"))
        val cyan = runCatching { ContextCompat.getColor(context, R.color.chart_cyan) }.getOrDefault(Color.parseColor("#1EC7C3"))
        val purple = runCatching { ContextCompat.getColor(context, R.color.chart_purple) }.getOrDefault(Color.parseColor("#6941C6"))
        val navy = runCatching { ContextCompat.getColor(context, R.color.chart_navy) }.getOrDefault(Color.parseColor("#182C5C"))

        slices = listOf(
            DonutSlice(36f, blue),
            DonutSlice(31f, cyan),
            DonutSlice(26f, purple),
            DonutSlice(7f, navy)
        )

        val separatorColor = runCatching { ContextCompat.getColor(context, R.color.card_gray_bg) }.getOrDefault(Color.parseColor("#EBEEF5"))
        separatorPaint.color = separatorColor
    }

    fun setSlices(newSlices: List<DonutSlice>) {
        slices = newSlices
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (slices.isEmpty()) return

        val total = slices.sumOf { it.percentage.toDouble() }.toFloat()
        if (total <= 0f) return

        val size = min(width - paddingLeft - paddingRight, height - paddingTop - paddingBottom).toFloat()
        if (size <= 0f) return

        val strokeWidth = size * 0.27f
        arcPaint.strokeWidth = strokeWidth
        separatorPaint.strokeWidth = size * 0.012f
        textPaint.textSize = size * 0.092f

        val radius = (size - strokeWidth) / 2f
        val cx = width / 2f
        val cy = height / 2f
        arcRect.set(cx - radius, cy - radius, cx + radius, cy + radius)

        var startAngle = -84f
        val angles = mutableListOf<Float>()

        for (slice in slices) {
            val sweepAngle = (slice.percentage / total) * 360f
            arcPaint.color = slice.color
            canvas.drawArc(arcRect, startAngle, sweepAngle, false, arcPaint)
            angles.add(startAngle)
            startAngle += sweepAngle
        }

        // Subtle radial separators between slices
        val innerR = radius - strokeWidth / 2f
        val outerR = radius + strokeWidth / 2f
        for (angle in angles) {
            val rad = Math.toRadians(angle.toDouble())
            val sx = cx + (innerR * cos(rad)).toFloat()
            val sy = cy + (innerR * sin(rad)).toFloat()
            val ex = cx + (outerR * cos(rad)).toFloat()
            val ey = cy + (outerR * sin(rad)).toFloat()
            canvas.drawLine(sx, sy, ex, ey, separatorPaint)
        }

        // Percentage labels centered inside each arc segment
        var labelStart = -84f
        val textOffsetY = (textPaint.descent() + textPaint.ascent()) / 2f
        for (slice in slices) {
            val sweepAngle = (slice.percentage / total) * 360f
            if (slice.percentage >= 5f) {
                val midAngleRad = Math.toRadians((labelStart + sweepAngle / 2f).toDouble())
                val tx = cx + (radius * cos(midAngleRad)).toFloat()
                val ty = cy + (radius * sin(midAngleRad)).toFloat() - textOffsetY
                val label = "${slice.percentage.toInt()}%"
                canvas.drawText(label, tx, ty, textPaint)
            }
            labelStart += sweepAngle
        }
    }
}
