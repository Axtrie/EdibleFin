package com.ediblefin.app.data.local

import android.content.Context
import android.util.Log
import com.ediblefin.app.BuildConfig
import com.ediblefin.app.data.model.FishCatalogSeed
import com.ediblefin.app.data.model.FishCategory
import com.ediblefin.app.data.model.FishSpecies
import kotlinx.serialization.json.Json

class SeedCatalogLoader(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    fun loadSeed(): FishCatalogSeed {
        val raw = context.assets.open(BuildConfig.SEED_CATALOG_ASSET_FILE)
            .bufferedReader()
            .use { it.readText() }
        val catalog = json.decodeFromString<FishCatalogSeed>(raw)
        validateCatalog(catalog)
        return catalog
    }

    private fun validateCatalog(catalog: FishCatalogSeed) {
        val seenIds = mutableSetOf<String>()
        val seenLabels = mutableSetOf<String>()

        catalog.fishSpecies.forEach { species ->
            if (!seenIds.add(species.id)) {
                Log.w(TAG, "Duplicate species ID: ${species.id}")
            }
            if (!seenLabels.add(species.modelLabel)) {
                Log.w(TAG, "Duplicate model_label: ${species.modelLabel}")
            }
            if (species.descriptionEn.isBlank() || species.safetyInfoEn.isBlank()) {
                Log.w(TAG, "Missing English text for: ${species.id}")
            }
            if (species.descriptionCeb.isBlank() || species.safetyInfoCeb.isBlank()) {
                Log.w(TAG, "Missing Cebuano text for: ${species.id}")
            }
            val resId = FishAssetMapper.resolveDrawableOrNull(context, species.imageAsset)
            if (resId == null) {
                Log.w(TAG, "Unresolved image asset '${species.imageAsset}' for species: ${species.id}")
            }
        }
    }

    fun loadSeedSpecies(): List<FishSpecies> = loadSeed().fishSpecies

    fun loadSeedCategories(): List<FishCategory> = loadSeed().fishCategories

    companion object {
        private const val TAG = "SeedCatalogLoader"
    }
}
