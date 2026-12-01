package com.ediblefin.app.data.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.Uri
import android.graphics.BitmapFactory
import androidx.exifinterface.media.ExifInterface
import com.ediblefin.app.BuildConfig
import com.ediblefin.app.data.model.PredictionCandidate
import com.ediblefin.app.ui.camera.CameraHandler
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil

/**
 * 100% on-device TFLite Interpreter + Support Library wrapper.
 * Preprocessing follows docs/CONTRACTS.md verbatim:
 *   EXIF upright -> center-crop square -> bilinear resize 224x224 -> RGB Float32 [-1.0, 1.0]
 */
class TfliteFishClassifier(private val context: Context) {

    private var interpreter: Interpreter? = null
    private var labels: List<String> = emptyList()

    fun isModelAvailable(): Boolean = runCatching {
        context.assets.open(BuildConfig.TFLITE_MODEL_FILE).use { true }
    }.getOrDefault(false)

    @Synchronized
    fun initialize() {
        if (interpreter != null) return
        val modelBuffer = FileUtil.loadMappedFile(context, BuildConfig.TFLITE_MODEL_FILE)
        val options = Interpreter.Options().apply {
            setNumThreads(4)
        }
        interpreter = Interpreter(modelBuffer, options)
        labels = FileUtil.loadLabels(context, BuildConfig.TFLITE_LABELS_FILE)
    }

    fun classify(uprightBitmap: Bitmap): List<PredictionCandidate> {
        initialize()
        val inputBuffer = CameraHandler.bitmapToNormalizedTfliteBuffer(uprightBitmap)
        val output = Array(1) { FloatArray(labels.size) }

        interpreter?.run(inputBuffer, output)

        return output[0]
            .mapIndexed { idx, score ->
                val label = labels.getOrElse(idx) { UNKNOWN_LABEL }
                PredictionCandidate(
                    modelLabel = label,
                    displayName = label,
                    confidence = score
                )
            }
            .sortedByDescending { it.confidence }
            .take(3)
    }

    fun decodeUprightBitmap(uri: Uri): Bitmap? {
        val rawBitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: return null

        val orientation = context.contentResolver.openInputStream(uri)?.use { exifStream ->
            ExifInterface(exifStream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } ?: ExifInterface.ORIENTATION_NORMAL

        return rotateIfNeeded(rawBitmap, orientation)
    }

    private fun rotateIfNeeded(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    @Synchronized
    fun close() {
        interpreter?.close()
        interpreter = null
    }

    companion object {
        // Values locked in docs/CONTRACTS.md
        private const val UNKNOWN_LABEL = "unknown_not_in_dataset"
    }
}
