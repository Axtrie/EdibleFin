package com.ediblefin.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FishCatalogSeed(
    @SerialName("schema_version") val schemaVersion: Int = 1,
    @SerialName("fish_categories") val fishCategories: List<FishCategory> = emptyList(),
    @SerialName("fish_species") val fishSpecies: List<FishSpecies> = emptyList()
)

data class PredictionCandidate(
    val modelLabel: String,
    val displayName: String,
    val confidence: Float
)

data class ClassificationUiState(
    val isLoading: Boolean = false,
    val primarySpecies: FishSpecies? = null,
    val primaryConfidence: Float = 0f,
    val isUnableToIdentify: Boolean = false,
    val top3: List<PredictionCandidate> = emptyList(),
    val hazardousInTop3Warning: Boolean = false,
    val hazardousCandidateName: String? = null,
    val qualityWarning: String? = null,
    val isOfflineMode: Boolean = false,
    val errorMessage: String? = null
)
