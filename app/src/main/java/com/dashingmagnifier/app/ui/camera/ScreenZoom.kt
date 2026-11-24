package com.dashingmagnifier.app.ui.camera

import android.hardware.camera2.CameraCharacteristics
import android.util.DisplayMetrics
import androidx.annotation.OptIn
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.CameraInfo
import androidx.camera.core.ResolutionInfo
import androidx.compose.ui.unit.IntSize
import kotlin.math.max

/**
 * "On-screen zoom" is what the person sees: the size of a thing on the screen divided by
 * its real size, with the page [REFERENCE_DISTANCE_MM] in front of the lens. 1.0 means the
 * letters on the screen are as big as the letters on the paper.
 *
 * The camera's own zoom ratio says nothing about that. The same "1x" looks bigger on a
 * large screen and smaller behind a wide lens. The slider and its label work in on-screen
 * zoom, so they feel the same on every phone:
 *
 *     on-screen zoom = camera zoom ratio × screenZoomFactor
 *
 * The phone cannot measure how far the page is, so the number is exact only at the
 * reference distance. Closer looks bigger, further looks smaller.
 */
const val REFERENCE_DISTANCE_MM = 100f

/**
 * The on-screen zoom at camera zoom ratio 1.0.
 *
 * The lens draws the page on the sensor at `focal length ÷ distance` of its real size.
 * The preview then stretches the sensor picture until it fills the view (FILL_CENTER).
 *
 * @param sensorWidthMm long side of the sensor area that zoom 1.0 uses
 * @param sensorHeightMm short side of that area
 * @param streamAspect width ÷ height of the preview stream, in the sensor's orientation
 * @param rotated true when the sensor's long side runs down the screen (portrait phone)
 * @param pixelsPerMm physical density of the screen
 */
internal fun screenZoomFactor(
    focalLengthMm: Float,
    sensorWidthMm: Float,
    sensorHeightMm: Float,
    streamAspect: Float,
    rotated: Boolean,
    viewWidthPx: Int,
    viewHeightPx: Int,
    pixelsPerMm: Float,
): Float {
    // The stream is the largest centred cut of the sensor area with the stream's shape.
    val streamWidthMm: Float
    val streamHeightMm: Float
    if (streamAspect > sensorWidthMm / sensorHeightMm) {
        streamWidthMm = sensorWidthMm
        streamHeightMm = sensorWidthMm / streamAspect
    } else {
        streamWidthMm = sensorHeightMm * streamAspect
        streamHeightMm = sensorHeightMm
    }
    val acrossMm = if (rotated) streamHeightMm else streamWidthMm
    val downMm = if (rotated) streamWidthMm else streamHeightMm

    // FILL_CENTER: the picture grows until both sides of the view are covered.
    val viewPxPerSensorMm = max(viewWidthPx / acrossMm, viewHeightPx / downMm)
    val screenMmPerSensorMm = viewPxPerSensorMm / pixelsPerMm
    return focalLengthMm / REFERENCE_DISTANCE_MM * screenMmPerSensorMm
}

/**
 * Reads the lens, sensor and screen of this phone and returns its [screenZoomFactor].
 * Returns null when the phone does not report what is needed; the caller then keeps 1.0.
 */
@OptIn(ExperimentalCamera2Interop::class)
internal fun screenZoomFactor(
    cameraInfo: CameraInfo,
    stream: ResolutionInfo?,
    viewSize: IntSize,
    metrics: DisplayMetrics,
): Float? {
    if (viewSize.width <= 0 || viewSize.height <= 0) return null

    val camera2 = runCatching { Camera2CameraInfo.from(cameraInfo) }.getOrNull() ?: return null
    val focalLengthMm = camera2
        .getCameraCharacteristic(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
        ?.firstOrNull() ?: return null
    val physicalSize = camera2
        .getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE) ?: return null

    // The physical size covers the whole pixel array; zoom 1.0 uses the active part of it.
    val pixelArray = camera2
        .getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_PIXEL_ARRAY_SIZE)
    val activeArray = camera2
        .getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_ACTIVE_ARRAY_SIZE)
    var sensorWidthMm = physicalSize.width
    var sensorHeightMm = physicalSize.height
    if (pixelArray != null && activeArray != null && pixelArray.width > 0 && pixelArray.height > 0) {
        sensorWidthMm *= activeArray.width().toFloat() / pixelArray.width
        sensorHeightMm *= activeArray.height().toFloat() / pixelArray.height
    }
    if (focalLengthMm <= 0f || sensorWidthMm <= 0f || sensorHeightMm <= 0f) return null

    val streamAspect = stream?.resolution
        ?.takeIf { it.width > 0 && it.height > 0 }
        ?.let { it.width.toFloat() / it.height }
        ?: (sensorWidthMm / sensorHeightMm)
    // A phone held upright shows the sensor picture turned by 90°.
    val rotated = (stream?.rotationDegrees ?: cameraInfo.sensorRotationDegrees) % 180 != 0

    // Some phones report a made-up xdpi. Trust it only when it is near the density bucket.
    val xdpi = metrics.xdpi
    val dpi = if (xdpi > 0f && xdpi / metrics.densityDpi in 0.6f..1.6f) xdpi else metrics.densityDpi.toFloat()

    return screenZoomFactor(
        focalLengthMm = focalLengthMm,
        sensorWidthMm = sensorWidthMm,
        sensorHeightMm = sensorHeightMm,
        streamAspect = streamAspect,
        rotated = rotated,
        viewWidthPx = viewSize.width,
        viewHeightPx = viewSize.height,
        pixelsPerMm = dpi / 25.4f,
    ).takeIf { it.isFinite() && it > 0f }
}
