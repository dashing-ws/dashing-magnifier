package com.dashingmagnifier.app.ui.camera

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import androidx.camera.core.CameraSelector
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CameraUiState(
    val zoomRatio: Float = 1f,
    val minZoomRatio: Float = 1f,
    val maxZoomRatio: Float = 10f,
    /** On-screen zoom at camera zoom ratio 1.0 on this phone. See ScreenZoom.kt. */
    val screenZoomFactor: Float = 1f,
    val exposureCompensation: Int = 0,
    val minExposureCompensation: Int = -12,
    val maxExposureCompensation: Int = 12,
    val isTorchOn: Boolean = false,
    val lensFacing: Int = CameraSelector.LENS_FACING_BACK,
    val isFocusLocked: Boolean = false,
    val snapshotBitmap: Bitmap? = null,
    /** When the snapshot was taken (epoch ms). Kept here so a recreated screen shows the same time. */
    val snapshotTakenAt: Long = 0L,
    val isCameraPermissionGranted: Boolean = false,
)

class CameraViewModel(application: Application) : AndroidViewModel(application) {

    private companion object {
        const val PREFS_NAME = "magnifier_prefs"
        const val KEY_ZOOM = "zoom_ratio"
        const val KEY_EXPOSURE = "exposure_compensation"
        const val KEY_TORCH = "torch_on"
        const val KEY_LENS_FACING = "lens_facing"
        const val KEY_FOCUS_LOCKED = "focus_locked"

        /** The slider stops at this on-screen zoom, or earlier if the camera cannot reach it. */
        const val MAX_SCREEN_ZOOM = 10f
    }

    /** The camera's own top zoom ratio, before the on-screen cap. */
    private var cameraMaxZoomRatio = 10f

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(
        CameraUiState(
            zoomRatio = prefs.getFloat(KEY_ZOOM, 1f),
            exposureCompensation = prefs.getInt(KEY_EXPOSURE, 0),
            isTorchOn = prefs.getBoolean(KEY_TORCH, false),
            lensFacing = prefs.getInt(KEY_LENS_FACING, CameraSelector.LENS_FACING_BACK),
            isFocusLocked = prefs.getBoolean(KEY_FOCUS_LOCKED, false),
        )
    )
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private fun persist() {
        val s = _uiState.value
        prefs.edit()
            .putFloat(KEY_ZOOM, s.zoomRatio)
            .putInt(KEY_EXPOSURE, s.exposureCompensation)
            .putBoolean(KEY_TORCH, s.isTorchOn)
            .putInt(KEY_LENS_FACING, s.lensFacing)
            .putBoolean(KEY_FOCUS_LOCKED, s.isFocusLocked)
            .apply()
    }

    fun setZoomRatio(ratio: Float) {
        _uiState.update { it.copy(zoomRatio = ratio.coerceIn(it.minZoomRatio, it.maxZoomRatio)) }
        persist()
    }

    /** The zoom ratios the bound camera can do. */
    fun setZoomRange(min: Float, max: Float) {
        cameraMaxZoomRatio = max
        _uiState.update { it.withZoomLimits(min, it.screenZoomFactor) }
    }

    fun setScreenZoomFactor(factor: Float) {
        _uiState.update { it.withZoomLimits(it.minZoomRatio, factor) }
    }

    private fun CameraUiState.withZoomLimits(min: Float, factor: Float): CameraUiState {
        val max = cameraMaxZoomRatio.coerceAtMost(MAX_SCREEN_ZOOM / factor).coerceAtLeast(min)
        return copy(
            minZoomRatio = min,
            maxZoomRatio = max,
            screenZoomFactor = factor,
            zoomRatio = zoomRatio.coerceIn(min, max),
        )
    }

    fun setExposureCompensation(value: Int) {
        _uiState.update {
            it.copy(
                exposureCompensation = value.coerceIn(
                    it.minExposureCompensation,
                    it.maxExposureCompensation,
                )
            )
        }
        persist()
    }

    fun resetExposure() {
        _uiState.update { it.copy(exposureCompensation = 0) }
        persist()
    }

    fun setExposureRange(min: Int, max: Int) {
        _uiState.update { it.copy(minExposureCompensation = min, maxExposureCompensation = max) }
    }

    fun toggleTorch() {
        _uiState.update { it.copy(isTorchOn = !it.isTorchOn) }
        persist()
    }

    fun flipCamera() {
        _uiState.update {
            it.copy(
                lensFacing = if (it.lensFacing == CameraSelector.LENS_FACING_BACK)
                    CameraSelector.LENS_FACING_FRONT
                else
                    CameraSelector.LENS_FACING_BACK,
                isTorchOn = false,
            )
        }
        persist()
    }

    fun toggleFocusLock() {
        _uiState.update { it.copy(isFocusLocked = !it.isFocusLocked) }
        persist()
    }

    fun resetAll() {
        _uiState.update {
            it.copy(
                zoomRatio = 1f,
                exposureCompensation = 0,
                isTorchOn = false,
                lensFacing = CameraSelector.LENS_FACING_BACK,
                isFocusLocked = false,
            )
        }
        persist()
    }

    fun setSnapshot(bitmap: Bitmap?) {
        _uiState.update {
            it.copy(snapshotBitmap = bitmap, snapshotTakenAt = System.currentTimeMillis())
        }
    }

    fun dismissSnapshot() {
        _uiState.update { it.copy(snapshotBitmap = null) }
    }

    fun setCameraPermissionGranted(granted: Boolean) {
        _uiState.update { it.copy(isCameraPermissionGranted = granted) }
    }
}
