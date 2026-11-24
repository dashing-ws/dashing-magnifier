package com.dashingmagnifier.app.ui.components

import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow

/**
 * Maps the zoom slider's track position (0..1) to on-screen zoom and back.
 *
 * All zoom values here are on-screen zoom (see ScreenZoom.kt): how big a thing looks on
 * the screen next to its real size. That makes the track feel the same on every phone,
 * whatever its lens and screen.
 *
 * People use this app to read a menu or a label, so they live just above life size
 * (around [COMFORT_ZOOM]) and rarely go far past it. A linear track gives that whole
 * reading range a few millimetres. This scale spends the first half of the track on it
 * and speeds up towards the far end:
 *
 *     ln(zoom / base) = span · (a·t + (1 − a)·t⁴)
 *
 * `a` is solved so that [COMFORT_ZOOM] sits at [COMFORT_POSITION] of the track. With a
 * 1x–10x range the track reads:
 *
 *     position  0%   20%    40%    50%   60%   70%   80%   90%   100%
 *     zoom      1.0  1.06   1.17   1.3   1.5   2.0   2.9   4.8   10
 *
 * Zoom below life size (a wide lens, a small screen) is squeezed into the first
 * [WIDE_SHARE] of the track, ahead of the curve.
 */
internal class ZoomScale(private val minZoom: Float, maxZoom: Float) {

    private val maxZoom = maxZoom.coerceAtLeast(minZoom)

    /** Where the curve starts: life size, or the nearest zoom this phone can do. */
    private val base = 1f.coerceIn(minZoom, this.maxZoom)

    private val wideSpan = ln(base.toDouble() / minZoom)
    private val curveSpan = ln(this.maxZoom.toDouble() / base)

    /** A full halving below life size takes [WIDE_SHARE]; a smaller range takes less. */
    private val wideShare = when {
        wideSpan == 0.0 -> 0.0
        curveSpan == 0.0 -> 1.0
        else -> (WIDE_SHARE * wideSpan / ln(2.0)).coerceAtMost(WIDE_SHARE)
    }

    /** The `a` in the formula: the share of the curve that is plain logarithmic. */
    private val linearShare: Double = run {
        if (curveSpan == 0.0) return@run 1.0
        val t = ((COMFORT_POSITION - wideShare) / (1 - wideShare)).coerceIn(0.05, 0.95)
        val u = ln(COMFORT_ZOOM / base) / curveSpan
        val tn = t.pow(CURVE_POWER)
        ((u - tn) / (t - tn)).coerceIn(MIN_LINEAR_SHARE, 1.0)
    }

    fun zoomAt(position: Float): Float {
        val p = position.coerceIn(0f, 1f).toDouble()
        val zoom = when {
            p < wideShare -> minZoom * exp(wideSpan * p / wideShare)
            curveSpan == 0.0 -> base.toDouble()
            else -> base * exp(curveSpan * curve((p - wideShare) / (1 - wideShare)))
        }
        return zoom.toFloat().coerceIn(minZoom, maxZoom)
    }

    fun positionOf(zoom: Float): Float {
        val z = zoom.coerceIn(minZoom, maxZoom).toDouble()
        val position = when {
            z < base -> wideShare * ln(z / minZoom) / wideSpan
            curveSpan == 0.0 -> wideShare
            else -> wideShare + (1 - wideShare) * curveInverse(ln(z / base) / curveSpan)
        }
        return position.toFloat().coerceIn(0f, 1f)
    }

    /** 0..1 → 0..1. Slow at the start, fast at the end. */
    private fun curve(t: Double): Double =
        linearShare * t + (1 - linearShare) * t.pow(CURVE_POWER)

    /** [curve] only grows, so halving the interval finds the one answer. */
    private fun curveInverse(u: Double): Double {
        var low = 0.0
        var high = 1.0
        repeat(40) {
            val mid = (low + high) / 2
            if (curve(mid) < u) low = mid else high = mid
        }
        return (low + high) / 2
    }

    private companion object {
        /** The on-screen zoom most people read at, and where on the track (0..1) it sits. */
        const val COMFORT_ZOOM = 1.3
        const val COMFORT_POSITION = 0.5

        /** Higher = more of the track for the reading range, and a faster far end. */
        const val CURVE_POWER = 4

        /** Share of the track for zoom below life size, on phones that have it. */
        const val WIDE_SHARE = 0.1

        /** Keeps the start of the track from going flat when the range is very long. */
        const val MIN_LINEAR_SHARE = 0.1
    }
}
