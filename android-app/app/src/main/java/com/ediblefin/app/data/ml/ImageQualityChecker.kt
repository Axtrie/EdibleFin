package com.ediblefin.app.data.ml

import android.graphics.Bitmap
import kotlin.math.min

/**
 * Lightweight pre-inference quality check for dimensions, extreme exposure, and blur.
 * Thresholds marked VERIFY for calibration on physical Android device photos in PHASE-4.
 */
class ImageQualityChecker {

    fun check(bitmap: Bitmap): String? {
        if (bitmap.width < MIN_DIMENSION_PX || bitmap.height < MIN_DIMENSION_PX) {
            return "Image resolution is low (${bitmap.width}x${bitmap.height}). Try capturing closer."
        }

        // Downsample to 112x112 for fast O(1) quality check
        val sample = Bitmap.createScaledBitmap(bitmap, SAMPLE_SIZE, SAMPLE_SIZE, true)
        val pixels = IntArray(SAMPLE_SIZE * SAMPLE_SIZE)
        sample.getPixels(pixels, 0, SAMPLE_SIZE, 0, 0, SAMPLE_SIZE, SAMPLE_SIZE)

        val luma = DoubleArray(pixels.size)
        var sumLuma = 0.0
        for (i in pixels.indices) {
            val px = pixels[i]
            val r = (px shr 16) and 0xFF
            val g = (px shr 8) and 0xFF
            val b = px and 0xFF
            val y = 0.299 * r + 0.587 * g + 0.114 * b
            luma[i] = y
            sumLuma += y
        }

        val meanLuma = sumLuma / pixels.size
        if (meanLuma < MIN_LUMA) {
            return "Photo looks too dark. Try brighter lighting for better accuracy."
        }
        if (meanLuma > MAX_LUMA) {
            return "Photo looks overexposed or washed out by glare."
        }

        val laplacianVariance = computeLaplacianVariance(luma, SAMPLE_SIZE, SAMPLE_SIZE)
        if (laplacianVariance < MIN_LAPLACIAN_VARIANCE) {
            return "Photo appears blurry. Hold steady or tap Retake if needed."
        }
        return null
    }

    private fun computeLaplacianVariance(luma: DoubleArray, width: Int, height: Int): Double {
        var sum = 0.0
        var sumSq = 0.0
        var count = 0
        for (y in 1 until min(height - 1, SAMPLE_SIZE - 1)) {
            for (x in 1 until min(width - 1, SAMPLE_SIZE - 1)) {
                val center = luma[y * width + x]
                val lap = (
                    luma[(y - 1) * width + x] +
                        luma[(y + 1) * width + x] +
                        luma[y * width + (x - 1)] +
                        luma[y * width + (x + 1)] -
                        4.0 * center
                    )
                sum += lap
                sumSq += lap * lap
                count++
            }
        }
        if (count == 0) return Double.MAX_VALUE
        val mean = sum / count
        return (sumSq / count) - (mean * mean)
    }

    companion object {
        private const val MIN_DIMENSION_PX = 224
        private const val SAMPLE_SIZE = 112
        private const val MIN_LUMA = 30.0               // VERIFY on physical device
        private const val MAX_LUMA = 240.0              // VERIFY on physical device
        private const val MIN_LAPLACIAN_VARIANCE = 60.0 // VERIFY on physical device
    }
}
