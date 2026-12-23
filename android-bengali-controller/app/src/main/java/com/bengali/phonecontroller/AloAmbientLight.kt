package com.bengali.phonecontroller

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator

class AloAmbientLight @JvmOverloads constructor(
    ctx: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(ctx, attrs, defStyleAttr) {

    enum class State { IDLE, WAKE, LISTENING, PROCESSING, SPEAKING }

    private var state = State.IDLE
    private var drawAlpha = 0f
    private var waveShift = 0f
    private var pulseAnim: ValueAnimator? = null
    private var waveAnim: ValueAnimator? = null
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    private fun stateColor(s: State): Int = when (s) {
        State.IDLE -> Color.TRANSPARENT
        State.WAKE -> Color.WHITE
        State.LISTENING -> 0xFF1E90FF.toInt()
        State.PROCESSING -> 0xFF9B59B6.toInt()
        State.SPEAKING -> 0xFF27AE60.toInt()
    }

    fun setState(newState: State) {
        if (state == newState) return
        state = newState
        setupAnimation()
    }

    private fun setupAnimation() {
        pulseAnim?.cancel()
        waveAnim?.cancel()

        if (state == State.IDLE) {
            ValueAnimator.ofFloat(drawAlpha, 0f).apply {
                duration = 400
                addUpdateListener { drawAlpha = it.animatedValue as Float; invalidate() }
                start()
            }
            return
        }

        val (dur, minA) = when (state) {
            State.WAKE -> 300L to 0.6f
            State.LISTENING -> 650L to 0.4f
            State.PROCESSING -> 350L to 0.5f
            State.SPEAKING -> 280L to 0.65f
            else -> 1000L to 0.3f
        }

        pulseAnim = ValueAnimator.ofFloat(minA, 1.0f).apply {
            duration = dur
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            addUpdateListener { drawAlpha = it.animatedValue as Float; invalidate() }
            start()
        }

        if (state == State.PROCESSING) {
            waveAnim = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 1200
                repeatCount = ValueAnimator.INFINITE
                interpolator = LinearInterpolator()
                addUpdateListener { waveShift = it.animatedValue as Float }
                start()
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        if (state == State.IDLE || drawAlpha <= 0f || width == 0) return
        val c = stateColor(state)
        if (c == Color.TRANSPARENT) return

        val alpha = (drawAlpha * 255).toInt().coerceIn(0, 255)
        val mainColor = Color.argb(alpha, Color.red(c), Color.green(c), Color.blue(c))

        val gradient = if (state == State.PROCESSING) {
            val x = width * waveShift
            LinearGradient(x, 0f, x + width, 0f,
                intArrayOf(Color.TRANSPARENT, mainColor, mainColor, Color.TRANSPARENT),
                floatArrayOf(0f, 0.3f, 0.7f, 1f),
                Shader.TileMode.MIRROR)
        } else {
            LinearGradient(0f, 0f, width.toFloat(), 0f,
                intArrayOf(Color.TRANSPARENT, mainColor, mainColor, Color.TRANSPARENT),
                floatArrayOf(0f, 0.15f, 0.85f, 1f),
                Shader.TileMode.CLAMP)
        }
        paint.shader = gradient
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        pulseAnim?.cancel()
        waveAnim?.cancel()
    }
}
