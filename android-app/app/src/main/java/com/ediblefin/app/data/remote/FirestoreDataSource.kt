package com.ediblefin.app.data.remote

import android.content.Context
import com.ediblefin.app.BuildConfig
import com.ediblefin.app.data.model.FishCategory
import com.ediblefin.app.data.model.FishSpecies
import com.ediblefin.app.data.model.LocalNames
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import kotlinx.coroutines.tasks.await

/**
 * Read-only Cloud Firestore data source (zero FirebaseAuth).
 * Safely returns empty if google-services.json is not yet configured so offline fallback takes over.
 */
class FirestoreDataSource(private val context: Context) {

    private fun getFirestoreOrNull(): FirebaseFirestore? {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        return FirebaseFirestore.getInstance().apply {
            firestoreSettings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                .build()
        }
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun fetchAllSpecies(): List<FishSpecies> {
        val db = getFirestoreOrNull() ?: return emptyList()
        val snapshot = db.collection(BuildConfig.FIRESTORE_COLLECTION_SPECIES).get().await()
        return snapshot.documents.mapNotNull { doc ->
            val data = doc.data ?: return@mapNotNull null
            val localMap = data["local_names"] as? Map<String, List<String>> ?: emptyMap()
            FishSpecies(
                id = data["id"] as? String ?: doc.id,
                commonName = data["common_name"] as? String ?: "",
                localNames = LocalNames(
                    ceb = localMap["ceb"] ?: emptyList(),
                    tl = localMap["tl"] ?: emptyList(),
                    en = localMap["en"] ?: emptyList()
                ),
                scientificName = data["scientific_name"] as? String ?: "",
                descriptionEn = data["description_en"] as? String ?: "",
                descriptionCeb = data["description_ceb"] as? String ?: "",
                habitat = data["habitat"] as? String ?: "",
                habitatEn = data["habitat_en"] as? String ?: data["habitat"] as? String ?: "",
                habitatCeb = data["habitat_ceb"] as? String ?: "",
                safetyInfoEn = data["safety_info_en"] as? String ?: "",
                safetyInfoCeb = data["safety_info_ceb"] as? String ?: "",
                category = data["category"] as? String ?: "",
                cautionLabelEn = data["caution_label_en"] as? String,
                cautionLabelCeb = data["caution_label_ceb"] as? String,
                modelLabel = data["model_label"] as? String ?: doc.id,
                imageAsset = data["image_asset"] as? String ?: "",
                verifiedSource = data["verified_source"] as? String ?: "",
                updatedAt = data["updated_at"] as? String ?: ""
            )
        }
    }

    suspend fun fetchCategories(): List<FishCategory> {
        val db = getFirestoreOrNull() ?: return emptyList()
        val snapshot = db.collection(BuildConfig.FIRESTORE_COLLECTION_CATEGORIES).get().await()
        return snapshot.documents.mapNotNull { doc ->
            val data = doc.data ?: return@mapNotNull null
            FishCategory(
                id = data["id"] as? String ?: doc.id,
                nameEn = data["name_en"] as? String ?: "",
                nameCeb = data["name_ceb"] as? String ?: "",
                descriptionEn = data["description_en"] as? String ?: "",
                descriptionCeb = data["description_ceb"] as? String ?: ""
            )
        }
    }
}
