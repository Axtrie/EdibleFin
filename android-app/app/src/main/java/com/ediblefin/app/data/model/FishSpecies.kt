package com.ediblefin.app.data.model

import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LocalNames(
    val ceb: List<String> = emptyList(),
    val tl: List<String> = emptyList(),
    val en: List<String> = emptyList()
)

/**
 * Represents a document in the `fish_species` Cloud Firestore collection
 * (and corresponding seed/cached JSON entry) locked in docs/CONTRACTS.md.
 */
@Serializable
data class FishSpecies(
    val id: String = "",
    @SerialName("common_name")
    @get:PropertyName("common_name")
    val commonName: String = "",
    @SerialName("local_names")
    @get:PropertyName("local_names")
    val localNames: LocalNames = LocalNames(),
    @SerialName("scientific_name")
    @get:PropertyName("scientific_name")
    val scientificName: String = "",
    @SerialName("description_en")
    @get:PropertyName("description_en")
    val descriptionEn: String = "",
    @SerialName("description_ceb")
    @get:PropertyName("description_ceb")
    val descriptionCeb: String = "",
    val habitat: String = "",
    @SerialName("habitat_en")
    @get:PropertyName("habitat_en")
    val habitatEn: String = "",
    @SerialName("habitat_ceb")
    @get:PropertyName("habitat_ceb")
    val habitatCeb: String = "",
    @SerialName("safety_info_en")
    @get:PropertyName("safety_info_en")
    val safetyInfoEn: String = "",
    @SerialName("safety_info_ceb")
    @get:PropertyName("safety_info_ceb")
    val safetyInfoCeb: String = "",
    val category: String = "",
    @SerialName("caution_label_en")
    @get:PropertyName("caution_label_en")
    val cautionLabelEn: String? = null,
    @SerialName("caution_label_ceb")
    @get:PropertyName("caution_label_ceb")
    val cautionLabelCeb: String? = null,
    @SerialName("model_label")
    @get:PropertyName("model_label")
    val modelLabel: String = "",
    @SerialName("image_asset")
    @get:PropertyName("image_asset")
    val imageAsset: String = "",
    @SerialName("verified_source")
    @get:PropertyName("verified_source")
    val verifiedSource: String = "",
    @SerialName("updated_at")
    @get:PropertyName("updated_at")
    val updatedAt: String = ""
) {
    @get:Exclude
    val isHazardous: Boolean
        get() = category == CATEGORY_HAZARDOUS

    @get:Exclude
    val hasCaution: Boolean
        get() = !cautionLabelEn.isNullOrBlank()

    fun localizedDescription(isCebuano: Boolean): String =
        if (isCebuano && descriptionCeb.isNotBlank()) descriptionCeb else descriptionEn

    fun localizedHabitat(isCebuano: Boolean): String =
        if (isCebuano && habitatCeb.isNotBlank()) habitatCeb else (if (habitatEn.isNotBlank()) habitatEn else habitat)

    fun localizedCautionLabel(isCebuano: Boolean): String? {
        val ceb = cautionLabelCeb
        val en = cautionLabelEn
        val raw = if (isCebuano && !ceb.isNullOrBlank()) ceb else en
        return when (raw?.trim()) {
            "Toxic risk", "Toxic" -> if (isCebuano) "Makahilo" else "Toxic"
            else -> raw
        }
    }

    fun localizedSafetyInfo(isCebuano: Boolean): String {
        val raw = if (isCebuano && safetyInfoCeb.isNotBlank()) safetyInfoCeb else safetyInfoEn
        return raw
            .removePrefix("NOT RECOMMENDED (HAZARDOUS): ")
            .removePrefix("NOT RECOMMENDED (HAZARDOUS):")
            .removePrefix("DILI IREKOMENDAR (DELIKADO): ")
            .removePrefix("DILI IREKOMENDAR (DELIKADO):")
            .trim()
    }

    companion object {
        const val CATEGORY_EDIBLE = "Edible"
        const val CATEGORY_HAZARDOUS = "Not Recommended (Hazardous)"
    }
}
