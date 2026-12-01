package com.ediblefin.app.ui.identify

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ediblefin.app.BuildConfig
import com.ediblefin.app.data.FishRepository
import com.ediblefin.app.data.ml.ImageQualityChecker
import com.ediblefin.app.data.ml.TfliteFishClassifier
import com.ediblefin.app.data.model.ClassificationUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class IdentifyViewModel(
    private val classifier: TfliteFishClassifier,
    private val repository: FishRepository,
    private val qualityChecker: ImageQualityChecker
) : ViewModel() {

    companion object {
        // Values locked in docs/CONTRACTS.md
        const val CONFIDENCE_THRESHOLD = 0.72f
        const val HAZARD_TOP3_THRESHOLD = 0.15f
        private const val UNKNOWN_LABEL = "unknown_not_in_dataset"
        val HAZARDOUS_LABELS = setOf("buliring", "stonefish", "lionfish")
    }

    private val _selectedBitmap = MutableStateFlow<Bitmap?>(null)
    val selectedBitmap: StateFlow<Bitmap?> = _selectedBitmap.asStateFlow()

    private val _uiState = MutableStateFlow(ClassificationUiState())
    val uiState: StateFlow<ClassificationUiState> = _uiState.asStateFlow()

    fun setBitmap(bitmap: Bitmap?) {
        _selectedBitmap.value = bitmap
        _uiState.value = ClassificationUiState(
            qualityWarning = bitmap?.let { qualityChecker.check(it) }
        )
    }

    fun loadFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val bitmap = classifier.decodeUprightBitmap(uri)
            setBitmap(bitmap)
        }
    }

    fun clearSelection() {
        _selectedBitmap.value = null
        _uiState.value = ClassificationUiState()
    }

    fun identifySelected(onComplete: () -> Unit) {
        val bitmap = _selectedBitmap.value ?: return
        viewModelScope.launch(Dispatchers.Default) {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            if (!classifier.isModelAvailable()) {
                _uiState.value = ClassificationUiState(
                    isLoading = false,
                    errorMessage = "Model file ${BuildConfig.TFLITE_MODEL_FILE} not yet bundled in assets/."
                )
                return@launch
            }

            val qualityMsg = qualityChecker.check(bitmap)
            val top3 = classifier.classify(bitmap)
            val top1 = top3.firstOrNull()

            val unable = top1 == null ||
                top1.modelLabel == UNKNOWN_LABEL ||
                top1.confidence < CONFIDENCE_THRESHOLD

            val species = if (!unable) {
                top1?.let { repository.getByModelLabel(it.modelLabel) }
            } else null

            val isUnable = unable || species == null

            val hazardHit = top3.firstOrNull {
                it.modelLabel in HAZARDOUS_LABELS && it.confidence >= HAZARD_TOP3_THRESHOLD
            }
            val showHazardWarning = hazardHit != null && species?.isHazardous != true

            _uiState.value = ClassificationUiState(
                isLoading = false,
                primarySpecies = species,
                primaryConfidence = top1?.confidence ?: 0f,
                isUnableToIdentify = isUnable,
                top3 = top3,
                hazardousInTop3Warning = showHazardWarning,
                hazardousCandidateName = hazardHit?.displayName,
                qualityWarning = qualityMsg,
                isOfflineMode = repository.isOfflineMode.value
            )
            withContext(Dispatchers.Main) { onComplete() }
        }
    }
}
