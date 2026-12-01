package com.ediblefin.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ediblefin.app.BuildConfig
import com.ediblefin.app.data.model.FishCategory
import com.ediblefin.app.data.model.FishSpecies
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.catalogDataStore: DataStore<Preferences> by preferencesDataStore(
    name = BuildConfig.DATASTORE_CATALOG_NAME
)

/**
 * Local persistence abstraction for synced Firestore fish catalog records.
 */
interface CatalogLocalCache {
    suspend fun readSpecies(): List<FishSpecies>
    suspend fun saveSpecies(species: List<FishSpecies>)
    suspend fun readCategories(): List<FishCategory>
    suspend fun saveCategories(categories: List<FishCategory>)
    suspend fun readCatalogVersion(): Int
    suspend fun saveCatalogVersion(version: Int)
}

/**
 * Jetpack Preferences DataStore cache preserving synced Firestore species and categories
 * locally so the app runs 100% offline after the first successful sync (zero Room/SQLite needed).
 */
class DataStoreCatalogCache(private val context: Context) : CatalogLocalCache {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun readCatalogVersion(): Int {
        return context.catalogDataStore.data
            .map { prefs -> prefs[KEY_CATALOG_VERSION] ?: 0 }
            .first()
    }

    override suspend fun saveCatalogVersion(version: Int) {
        context.catalogDataStore.edit { prefs ->
            prefs[KEY_CATALOG_VERSION] = version
        }
    }

    override suspend fun readSpecies(): List<FishSpecies> {
        val raw = context.catalogDataStore.data
            .map { prefs -> prefs[KEY_SPECIES_JSON] }
            .first()
            ?: return emptyList()
        return runCatching { json.decodeFromString<List<FishSpecies>>(raw) }
            .getOrDefault(emptyList())
    }

    override suspend fun saveSpecies(species: List<FishSpecies>) {
        if (species.isEmpty()) return
        val encoded = json.encodeToString(species)
        context.catalogDataStore.edit { prefs ->
            prefs[KEY_SPECIES_JSON] = encoded
            prefs[KEY_LAST_SYNC_MS] = System.currentTimeMillis()
        }
    }

    override suspend fun readCategories(): List<FishCategory> {
        val raw = context.catalogDataStore.data
            .map { prefs -> prefs[KEY_CATEGORIES_JSON] }
            .first()
            ?: return emptyList()
        return runCatching { json.decodeFromString<List<FishCategory>>(raw) }
            .getOrDefault(emptyList())
    }

    override suspend fun saveCategories(categories: List<FishCategory>) {
        if (categories.isEmpty()) return
        val encoded = json.encodeToString(categories)
        context.catalogDataStore.edit { prefs ->
            prefs[KEY_CATEGORIES_JSON] = encoded
            prefs[KEY_LAST_SYNC_MS] = System.currentTimeMillis()
        }
    }

    companion object {
        private val KEY_CATALOG_VERSION = intPreferencesKey("cached_catalog_version")
        private val KEY_SPECIES_JSON = stringPreferencesKey("cached_fish_species_json")
        private val KEY_CATEGORIES_JSON = stringPreferencesKey("cached_fish_categories_json")
        private val KEY_LAST_SYNC_MS = longPreferencesKey("last_firestore_sync_ms")
    }
}
