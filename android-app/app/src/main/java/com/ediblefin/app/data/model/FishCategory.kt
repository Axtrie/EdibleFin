package com.ediblefin.app.data.model

import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents a document in the `fish_categories` Cloud Firestore collection
 * (and corresponding seed/cached JSON entry) locked in docs/CONTRACTS.md.
 */
@Serializable
data class FishCategory(
    val id: String = "",
    @SerialName("name_en")
    @get:PropertyName("name_en")
    val nameEn: String = "",
    @SerialName("name_ceb")
    @get:PropertyName("name_ceb")
    val nameCeb: String = "",
    @SerialName("description_en")
    @get:PropertyName("description_en")
    val descriptionEn: String = "",
    @SerialName("description_ceb")
    @get:PropertyName("description_ceb")
    val descriptionCeb: String = ""
) {
    fun localizedName(isCebuano: Boolean): String =
        if (isCebuano && nameCeb.isNotBlank()) nameCeb else nameEn

    fun localizedDescription(isCebuano: Boolean): String =
        if (isCebuano && descriptionCeb.isNotBlank()) descriptionCeb else descriptionEn
}
