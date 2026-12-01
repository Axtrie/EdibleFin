package com.ediblefin.app.ui.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Handles CameraX preview binding, single-frame photo capture, and upright 224x224 RGB [-1, 1]
 * image transformations required by on-device TFLite inference (docs/CONTRACTS.md).
 */
class CameraHandler(private val context: Context) {

    private var cameraProvider: ProcessCameraProvider? = null
    private var imageCapture: ImageCapture? = null
    private var captureExecutor: ExecutorService? = null

    private fun getOrCreateCaptureExecutor(): ExecutorService {
        val current = captureExecutor
        if (current != null && !current.isShutdown) return current
        return Executors.newSingleThreadExecutor().also { captureExecutor = it }
    }

    fun bindPreview(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        onError: (String) -> Unit
    ) {
        val mainExecutor = ContextCompat.getMainExecutor(context)
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            runCatching {
                val provider = providerFuture.get()
                val preview = Preview.Builder().build().apply {
                    surfaceProvider = previewView.surfaceProvider
                }
                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()

                provider.unbindAll()
                provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    capture
                )
                cameraProvider = provider
                imageCapture = capture
            }.onFailure { err ->
                onError(err.message ?: "Unable to start CameraX preview.")
            }
        }, mainExecutor)
    }

    fun capturePhoto(
        onBitmapCaptured: (Bitmap) -> Unit,
        onError: (String) -> Unit
    ) {
        val capture = imageCapture
        if (capture == null) {
            onError("Camera is still initializing. Please try again.")
            return
        }

        val mainExecutor = ContextCompat.getMainExecutor(context)
        capture.takePicture(
            getOrCreateCaptureExecutor(),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    runCatching { imageProxyToUprightBitmap(image) }
                        .onSuccess { upright ->
                            mainExecutor.execute { onBitmapCaptured(upright) }
                        }
                        .onFailure { err ->
                            mainExecutor.execute {
                                onError(err.message ?: "Unable to process captured image.")
                            }
                        }
                }

                override fun onError(exception: ImageCaptureException) {
                    mainExecutor.execute {
                        onError(exception.message ?: "Photo capture failed.")
                    }
                }
            }
        )
    }

    fun unbind() {
        runCatching { cameraProvider?.unbindAll() }
        imageCapture = null
    }

    fun release() {
        unbind()
        runCatching { captureExecutor?.shutdown() }
        captureExecutor = null
    }

    companion object {
        // Locked in docs/CONTRACTS.md: 224x224 RGB Float32 normalized to [-1.0, 1.0]
        const val TFLITE_INPUT_SIZE = 224

        fun imageProxyToUprightBitmap(image: ImageProxy): Bitmap {
            return try {
                val raw = image.toBitmap()
                val rotation = image.imageInfo.rotationDegrees.toFloat()
                if (rotation == 0f) {
                    raw
                } else {
                    val matrix = Matrix().apply { postRotate(rotation) }
                    val rotated = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
                    if (rotated !== raw) raw.recycle()
                    rotated
                }
            } finally {
                image.close()
            }
        }

        fun centerCropAndResizeForTflite(
            source: Bitmap,
            targetSize: Int = TFLITE_INPUT_SIZE
        ): Bitmap {
            val readable = ensureSoftwareArgb8888(source)
            val side = minOf(readable.width, readable.height)
            val xOffset = (readable.width - side) / 2
            val yOffset = (readable.height - side) / 2
            val square = Bitmap.createBitmap(readable, xOffset, yOffset, side, side)
            val scaled = Bitmap.createScaledBitmap(square, targetSize, targetSize, true)
            if (square !== readable && square !== scaled) {
                square.recycle()
            }
            if (readable !== source && readable !== scaled) {
                readable.recycle()
            }
            return scaled
        }

        fun bitmapToNormalizedTfliteBuffer(
            source: Bitmap,
            targetSize: Int = TFLITE_INPUT_SIZE
        ): ByteBuffer {
            val resized = if (
                source.width == targetSize &&
                source.height == targetSize &&
                source.config == Bitmap.Config.ARGB_8888
            ) {
                source
            } else {
                centerCropAndResizeForTflite(source, targetSize)
            }

            val buffer = ByteBuffer.allocateDirect(4 * targetSize * targetSize * 3)
            buffer.order(ByteOrder.nativeOrder())
            val pixels = IntArray(targetSize * targetSize)
            resized.getPixels(pixels, 0, targetSize, 0, 0, targetSize, targetSize)
            for (px in pixels) {
                // RGB channel order -> [-1.0, 1.0]
                buffer.putFloat(((px shr 16) and 0xFF) / 127.5f - 1.0f)
                buffer.putFloat(((px shr 8) and 0xFF) / 127.5f - 1.0f)
                buffer.putFloat((px and 0xFF) / 127.5f - 1.0f)
            }
            if (resized !== source) {
                resized.recycle()
            }
            buffer.rewind()
            return buffer
        }

        private fun ensureSoftwareArgb8888(bitmap: Bitmap): Bitmap {
            return if (bitmap.config == Bitmap.Config.ARGB_8888) {
                bitmap
            } else {
                bitmap.copy(Bitmap.Config.ARGB_8888, false)
            }
        }
    }
}

@Composable
fun rememberCameraHandler(): CameraHandler {
    val context = LocalContext.current
    val handler = remember(context) { CameraHandler(context.applicationContext) }
    DisposableEffect(handler) {
        onDispose { handler.release() }
    }
    return handler
}

@Composable
fun CameraXPreview(
    cameraHandler: CameraHandler,
    onCameraError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }.also { previewView ->
                cameraHandler.bindPreview(
                    lifecycleOwner = lifecycleOwner,
                    previewView = previewView,
                    onError = onCameraError
                )
            }
        },
        modifier = modifier.fillMaxSize()
    )
}
