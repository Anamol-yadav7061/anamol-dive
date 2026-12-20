package com.anamoldive.app.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Manages a small floating overlay showing the current agent step and a STOP button.
 * The overlay is draggable and uses FLAG_NOT_FOCUSABLE so it doesn't block touches outside it.
 */
class OverlayController(private val context: Context) {

    private val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var view: View? = null
    private var statusText: TextView? = null
    private var onStop: (() -> Unit)? = null

    fun show(initialStatus: String, onStop: () -> Unit) {
        if (view != null) { updateStatus(initialStatus); return }
        this.onStop = onStop

        val container = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            val pad = dp(10)
            setPadding(pad, pad, pad, pad)
            background = GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(0xEE1F1B2E.toInt())
            }
        }

        val label = TextView(context).apply {
            text = initialStatus
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 12f
            maxLines = 2
        }
        statusText = label

        val stop = TextView(context).apply {
            text = "  STOP  "
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 12f
            setPadding(dp(10), dp(6), dp(10), dp(6))
            background = GradientDrawable().apply {
                cornerRadius = dp(12).toFloat()
                setColor(0xFFDC2626.toInt())
            }
            setOnClickListener { this@OverlayController.onStop?.invoke() }
        }

        container.addView(label, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        container.addView(stop)

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(16)
            y = dp(120)
        }

        attachDrag(container, params)
        wm.addView(container, params)
        view = container
    }

    fun updateStatus(text: String) {
        statusText?.text = text
    }

    fun hide() {
        val v = view ?: return
        try { wm.removeView(v) } catch (_: Throwable) {}
        view = null
        statusText = null
    }

    fun isShowing(): Boolean = view != null

    private fun attachDrag(target: View, params: WindowManager.LayoutParams) {
        var downX = 0
        var downY = 0
        var startX = 0
        var startY = 0
        target.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX.toInt()
                    downY = event.rawY.toInt()
                    startX = params.x
                    startY = params.y
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (event.rawX.toInt() - downX)
                    params.y = startY + (event.rawY.toInt() - downY)
                    try { wm.updateViewLayout(view, params) } catch (_: Throwable) {}
                    true
                }
                else -> false
            }
        }
    }

    private fun dp(value: Int): Int = (value * context.resources.displayMetrics.density).toInt()
}
