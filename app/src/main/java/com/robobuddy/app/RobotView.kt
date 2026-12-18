package com.robobuddy.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Color
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import kotlin.math.sin

class RobotView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var tick = 0
    private var waveUntil = 0
    private var downX = 0f
    private var downY = 0f
    private var startX = 0
    private var startY = 0
    private var dragging = false
    private var manager: WindowManager? = null
    private var params: WindowManager.LayoutParams? = null

    init { setLayerType(View.LAYER_TYPE_SOFTWARE, null) }

    fun setWindowHost(wm: WindowManager, lp: WindowManager.LayoutParams) {
        manager = wm
        params = lp
        post(object : Runnable {
            override fun run() {
                tick++
                invalidate()
                postDelayed(this, 55)
            }
        })
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(150, 180)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val bob = sin(tick / 5.0).toFloat() * 4f
        val cx = 75f
        // shadow
        paint.color = Color.argb(65, 0, 0, 0)
        canvas.drawOval(RectF(28f, 158f, 122f, 174f), paint)
        // antenna
        paint.color = Color.rgb(180, 220, 255)
        paint.strokeWidth = 5f
        canvas.drawLine(cx, 22f + bob, cx, 9f + bob, paint)
        paint.color = Color.rgb(40, 160, 255)
        canvas.drawCircle(cx, 8f + bob, 6f, paint)
        // ears
        paint.color = Color.rgb(35, 105, 190)
        canvas.drawRoundRect(RectF(20f, 55f + bob, 37f, 105f + bob), 8f, 8f, paint)
        canvas.drawRoundRect(RectF(113f, 55f + bob, 130f, 105f + bob), 8f, 8f, paint)
        // head
        paint.color = Color.rgb(238, 246, 255)
        canvas.drawRoundRect(RectF(31f, 24f + bob, 119f, 111f + bob), 27f, 27f, paint)
        // face screen
        paint.color = Color.rgb(8, 28, 58)
        canvas.drawRoundRect(RectF(40f, 38f + bob, 110f, 96f + bob), 18f, 18f, paint)
        // glowing eyes
        paint.color = Color.rgb(55, 190, 255)
        canvas.drawOval(RectF(52f, 53f + bob, 66f, 72f + bob), paint)
        canvas.drawOval(RectF(84f, 53f + bob, 98f, 72f + bob), paint)
        // smile
        paint.color = Color.rgb(105, 220, 255)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        canvas.drawArc(RectF(63f, 68f + bob, 87f, 86f + bob), 15f, 150f, false, paint)
        paint.style = Paint.Style.FILL
        // body
        paint.color = Color.rgb(220, 235, 250)
        canvas.drawRoundRect(RectF(42f, 115f + bob, 108f, 157f + bob), 15f, 15f, paint)
        paint.color = Color.rgb(35, 125, 220)
        canvas.drawRoundRect(RectF(60f, 124f + bob, 90f, 145f + bob), 7f, 7f, paint)
        // arms wave when tapped
        paint.color = Color.rgb(205, 225, 245)
        paint.strokeWidth = 10f
        val armLift = if (tick < waveUntil) -18f else 0f
        canvas.drawLine(43f, 124f + bob, 25f, 142f + bob + armLift, paint)
        canvas.drawLine(107f, 124f + bob, 125f, 142f + bob, paint)
        // feet alternate
        val step = sin(tick / 2.0).toFloat() * 5f
        canvas.drawRoundRect(RectF(48f, 151f + bob, 68f, 169f + bob + step), 7f, 7f, paint)
        canvas.drawRoundRect(RectF(82f, 151f + bob - step, 102f, 169f + bob), 7f, 7f, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val lp = params ?: return true
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.rawX; downY = event.rawY
                startX = lp.x; startY = lp.y
                dragging = false
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = (event.rawX - downX).toInt()
                val dy = (event.rawY - downY).toInt()
                if (kotlin.math.abs(dx) > 8 || kotlin.math.abs(dy) > 8) dragging = true
                if (dragging) {
                    lp.x = startX + dx; lp.y = startY + dy
                    manager?.updateViewLayout(this, lp)
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (!dragging) {
                    waveUntil = tick + 28
                    performClick()
                }
                return true
            }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
