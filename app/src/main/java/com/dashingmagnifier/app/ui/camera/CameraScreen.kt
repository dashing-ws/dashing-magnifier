package com.dashingmagnifier.app.ui.camera

import android.Manifest
import android.graphics.Bitmap
import android.graphics.Matrix
import android.view.HapticFeedbackConstants
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.ResolutionInfo
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dashingmagnifier.app.ui.components.BrightnessSlider
import com.dashingmagnifier.app.ui.components.CaptureButton
import com.dashingmagnifier.app.ui.components.ToolbarIconButton
import com.dashingmagnifier.app.ui.components.ToolbarToggleButton
import com.dashingmagnifier.app.ui.components.ZoomSlider
import com.dashingmagnifier.app.ui.snapshot.SnapshotOverlay
import com.dashingmagnifier.app.util.MediaStoreHelper
import com.dashingmagnifier.app.util.SnapshotSharing
import java.util.concurrent.Executors
import kotlinx.coroutines.launch

@Composable
fun CameraScreen(
    viewModel: CameraViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    var camera by remember { mutableStateOf<Camera?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var previewStream by remember { mutableStateOf<ResolutionInfo?>(null) }
    var previewSize by remember { mutableStateOf(IntSize.Zero) }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        viewModel.setCameraPermissionGranted(granted)
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    LaunchedEffect(uiState.zoomRatio, camera) {
        camera?.cameraControl?.setZoomRatio(uiState.zoomRatio)
    }

    // The slider works in on-screen zoom. This is how this lens and this screen turn
    // the camera's zoom ratio into it.
    LaunchedEffect(camera, previewStream, previewSize) {
        val cameraInfo = camera?.cameraInfo ?: return@LaunchedEffect
        screenZoomFactor(cameraInfo, previewStream, previewSize, context.resources.displayMetrics)
            ?.let { viewModel.setScreenZoomFactor(it) }
    }

    LaunchedEffect(uiState.isTorchOn, camera) {
        camera?.cameraControl?.enableTorch(uiState.isTorchOn)
    }

    LaunchedEffect(uiState.exposureCompensation, camera) {
        camera?.cameraControl?.setExposureCompensationIndex(uiState.exposureCompensation)
    }

    DisposableEffect(Unit) {
        val activity = context as? android.app.Activity
        val originalBrightness = activity?.window?.attributes?.screenBrightness ?: -1f
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activity?.window?.attributes = activity?.window?.attributes?.apply {
                screenBrightness = originalBrightness
            }
            cameraExecutor.shutdown()
        }
    }

    if (uiState.snapshotBitmap != null) {
        SnapshotOverlay(
            bitmap = uiState.snapshotBitmap!!,
            takenAt = uiState.snapshotTakenAt,
            onDismiss = {
                view.performHapticFeedback(HapticFeedbackConstants.REJECT)
                viewModel.dismissSnapshot()
            },
            onSave = {
                view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                MediaStoreHelper.saveBitmap(context, uiState.snapshotBitmap!!)
            },
            onShare = {
                val snapshot = uiState.snapshotBitmap!!
                scope.launch { SnapshotSharing.share(context, snapshot) }
            },
            onFindText = {
                val snapshot = uiState.snapshotBitmap!!
                scope.launch { SnapshotSharing.openInGoogleLens(context, snapshot) }
            },
        )
        return
    }

    if (!uiState.isCameraPermissionGranted) {
        PermissionRequest(onRequestPermission = {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        })
        return
    }

    fun bindCamera(previewView: PreviewView) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(previewView.context)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }
            val capture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                .build()
            imageCapture = capture

            val selector = CameraSelector.Builder()
                .requireLensFacing(uiState.lensFacing)
                .build()

            try {
                cameraProvider.unbindAll()
                val cam = cameraProvider.bindToLifecycle(
                    lifecycleOwner, selector, preview, capture,
                )
                camera = cam
                previewStream = preview.resolutionInfo

                val zoomState = cam.cameraInfo.zoomState.value
                if (zoomState != null) {
                    viewModel.setZoomRange(
                        zoomState.minZoomRatio,
                        zoomState.maxZoomRatio,
                    )
                }

                val exposureState = cam.cameraInfo.exposureState
                if (exposureState.isExposureCompensationSupported) {
                    viewModel.setExposureRange(
                        exposureState.exposureCompensationRange.lower,
                        exposureState.exposureCompensationRange.upper,
                    )
                }

                val current = viewModel.uiState.value
                cam.cameraControl.setZoomRatio(current.zoomRatio)
                cam.cameraControl.enableTorch(current.isTorchOn)
                cam.cameraControl.setExposureCompensationIndex(current.exposureCompensation)
            } catch (_: Exception) {
            }
        }, ContextCompat.getMainExecutor(previewView.context))
    }

    LaunchedEffect(uiState.lensFacing) {
        previewViewRef?.let { bindCamera(it) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).also { previewView ->
                    previewView.implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                    previewViewRef = previewView
                    bindCamera(previewView)
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { previewSize = it }
                .pointerInput(uiState.isFocusLocked) {
                    if (!uiState.isFocusLocked) {
                        detectTapGestures { tapOffset ->
                            val pv = previewViewRef ?: return@detectTapGestures
                            val factory = pv.meteringPointFactory
                            val point = factory.createPoint(tapOffset.x, tapOffset.y)
                            val action = FocusMeteringAction.Builder(point).build()
                            camera?.cameraControl?.startFocusAndMetering(action)
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, _, zoom, _ ->
                        val newZoom = uiState.zoomRatio * zoom
                        viewModel.setZoomRatio(newZoom)
                    }
                },
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                        ),
                    )
                )
                .systemBarsPadding()
                .padding(bottom = 16.dp),
        ) {
            Column {
                val screenZoomFactor = uiState.screenZoomFactor
                ZoomSlider(
                    zoom = uiState.zoomRatio * screenZoomFactor,
                    minZoom = uiState.minZoomRatio * screenZoomFactor,
                    maxZoom = uiState.maxZoomRatio * screenZoomFactor,
                    onZoomChange = { screenZoom ->
                        viewModel.setZoomRatio(screenZoom / screenZoomFactor)
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    },
                )

                Spacer(modifier = Modifier.height(4.dp))

                BrightnessSlider(
                    exposureCompensation = uiState.exposureCompensation,
                    minExposure = uiState.minExposureCompensation,
                    maxExposure = uiState.maxExposureCompensation,
                    onExposureChange = { value ->
                        viewModel.setExposureCompensation(value)
                    },
                    onResetExposure = {
                        viewModel.resetExposure()
                        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                    },
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    ToolbarToggleButton(
                        icon = if (uiState.isTorchOn) Icons.Filled.FlashlightOn
                        else Icons.Filled.FlashlightOff,
                        label = "Flash",
                        checked = uiState.isTorchOn,
                        onCheckedChange = {
                            viewModel.toggleTorch()
                            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                        },
                    )

                    ToolbarIconButton(
                        icon = Icons.Filled.Cameraswitch,
                        label = "Flip",
                        onClick = {
                            viewModel.flipCamera()
                            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                        },
                    )

                    CaptureButton(
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                            imageCapture?.takePicture(
                                cameraExecutor,
                                object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        val bitmap = image.toBitmap()
                                        val rotation = image.imageInfo.rotationDegrees
                                        val rotated = if (rotation != 0) {
                                            val matrix = Matrix()
                                            matrix.postRotate(rotation.toFloat())
                                            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
                                        } else {
                                            bitmap
                                        }
                                        viewModel.setSnapshot(rotated)
                                        image.close()
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        // Capture failed silently
                                    }
                                },
                            )
                        },
                    )

                    ToolbarToggleButton(
                        icon = if (uiState.isFocusLocked) Icons.Filled.Lock
                        else Icons.Filled.LockOpen,
                        label = "Focus",
                        checked = uiState.isFocusLocked,
                        onCheckedChange = {
                            val willLock = !uiState.isFocusLocked
                            viewModel.toggleFocusLock()
                            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                            if (willLock) {
                                val pv = previewViewRef ?: return@ToolbarToggleButton
                                val factory = pv.meteringPointFactory
                                val center = factory.createPoint(
                                    pv.width / 2f, pv.height / 2f,
                                )
                                val action = FocusMeteringAction.Builder(center)
                                    .disableAutoCancel()
                                    .build()
                                camera?.cameraControl?.startFocusAndMetering(action)
                            } else {
                                camera?.cameraControl?.cancelFocusAndMetering()
                            }
                        },
                    )

                    ToolbarIconButton(
                        icon = Icons.Filled.RestartAlt,
                        label = "Reset",
                        onClick = {
                            viewModel.resetAll()
                            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                        },
                    )
                }

            }
        }

    }
}

@Composable
private fun PermissionRequest(onRequestPermission: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Camera permission is required",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(16.dp))
            androidx.compose.material3.Button(onClick = onRequestPermission) {
                Text("Grant Permission")
            }
        }
    }
}
