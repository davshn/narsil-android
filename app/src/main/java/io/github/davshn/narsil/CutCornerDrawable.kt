package io.github.davshn.narsil

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.drawable.Drawable

// A ground cut at its top left and bottom right corners, with an edge of its own: Narsil Mastermind's buttons.
class CutCornerDrawable(fill: Int, edge: Int, private val cut: Float, private val edgeWidth: Float) : Drawable() {
    private val fillColor = fill
    private val edgeColor = edge
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = fill }
    private val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = edgeWidth; color = edge }
    private val path = Path()

    override fun onBoundsChange(bounds: Rect) {
        val inset = edgeWidth / 2
        val left = bounds.left + inset
        val top = bounds.top + inset
        val right = bounds.right - inset
        val bottom = bounds.bottom - inset
        path.rewind()
        path.moveTo(left + cut, top)
        path.lineTo(right, top)
        path.lineTo(right, bottom - cut)
        path.lineTo(right - cut, bottom)
        path.lineTo(left, bottom)
        path.lineTo(left, top + cut)
        path.close()
    }

    override fun draw(canvas: Canvas) {
        canvas.drawPath(path, fillPaint)
        if (edgeWidth > 0) canvas.drawPath(path, edgePaint)
    }

    override fun setAlpha(alpha: Int) {
        fillPaint.alpha = Color.alpha(fillColor) * alpha / 255
        edgePaint.alpha = Color.alpha(edgeColor) * alpha / 255
        invalidateSelf()
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        fillPaint.colorFilter = colorFilter
        edgePaint.colorFilter = colorFilter
        invalidateSelf()
    }

    @Deprecated("Deprecated in Drawable")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
