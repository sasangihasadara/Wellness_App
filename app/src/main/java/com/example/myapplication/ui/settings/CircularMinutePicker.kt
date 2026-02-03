package com.example.myapplication.ui.settings

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.*

class CircularMinutePicker @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    var maxMinutes = 120
    var minMinutes = 5
    var selectedMinutes = 60
        set(value) {
            field = value.coerceIn(minMinutes, maxMinutes)
            invalidate()
        }

    private val paintCircle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.LTGRAY
        style = Paint.Style.STROKE
        strokeWidth = 40f
    }

    private val paintHandle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLUE
        style = Paint.Style.FILL
    }

    private val paintText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textSize = 80f
        textAlign = Paint.Align.CENTER
    }

    private var radius = 0f
    private var centerX = 0f
    private var centerY = 0f

    var onMinuteChanged: ((Int) -> Unit)? = null

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        centerX = w / 2f
        centerY = h / 2f
        radius = min(w, h) / 2f - 60
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        // Draw circle
        canvas.drawCircle(centerX, centerY, radius, paintCircle)

        // Draw handle
        val angle = (selectedMinutes.toFloat() / maxMinutes) * 360f - 90f
        val rad = Math.toRadians(angle.toDouble())
        val handleX = centerX + radius * cos(rad).toFloat()
        val handleY = centerY + radius * sin(rad).toFloat()
        canvas.drawCircle(handleX, handleY, 40f, paintHandle)

        // Draw text in center
        canvas.drawText("$selectedMinutes min", centerX, centerY + 30f, paintText)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val dx = event.x - centerX
        val dy = event.y - centerY
        val angle = (atan2(dy.toDouble(), dx.toDouble()) * 180 / Math.PI + 90).let { if (it < 0) it + 360 else it }
        val newMinute = (angle / 360 * maxMinutes).roundToInt().coerceAtLeast(minMinutes)
        selectedMinutes = newMinute
        onMinuteChanged?.invoke(selectedMinutes)
        return true
    }
}
