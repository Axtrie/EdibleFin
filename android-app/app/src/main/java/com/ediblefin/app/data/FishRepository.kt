package com.ediblefin.app.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.ediblefin.app.data.local.CatalogLocalCache
import com.ediblefin.app.data.local.DataStoreCatalogCache
import com.ediblefin.app.data.local.SeedCatalogLoader
import com.ediblefin.app.data.model.FishCategory
import com.ediblefin.app.data.model.FishSpecies
import com.ediblefin.app.data.remote.FirestoreDataSource
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Offline-first read-only repository backed by Jetpack DataStore caching.
 * Resolution order:
 *   1. Session memory cache (unless forceRefresh = true)
 *   2. Cloud Firestore (when network is available and Firebase is configured);
 *      successful fetches are persisted to DataStore for future offline launches
 *   3. DataStore persisted cache (previously synced Firestore data, zero internet required)
 *   4. Local bundled JSON asset fallback (if no prior Firestore sync exists yet)
 *
 * Updates [isOfflineMode] whenever data is served from DataStore or bundled JSON fallback.
 */
class FishRepository(
    private val context: Context,
    private val firestoreDataSource: FirestoreDataSource,
    private val localCache: CatalogLocalCache,
    private val seedLoader: SeedCatalogLoader,
    private val isNetworkAvailable: () -> Boolean
) {
    constructor(
        context: Context,
        firestoreDataSource: FirestoreDataSource,
        seedLoader: SeedCatalogLoader,
        localCache: CatalogLocalCache = DataStoreCatalogCache(context.applicationContext)
    ) : this(
        context = context,
        firestoreDataSource = firestoreDataSource,
        localCache = localCache,
        seedLoader = seedLoader,
        isNetworkAvailable = { checkNetworkAvailable(context.applicationContext) }
    )

    private val mutex = Mutex()
    private var cachedSpecies: List<FishSpecies> = emptyList()
    private var cachedCategories: List<FishCategory> = emptyList()

    private val _isOfflineMode = MutableStateFlow(false)
    val isOfflineMode: StateFlow<Boolean> = _isOfflineMode.asStateFlow()

    suspend fun getAllSpecies(forceRefresh: Boolean = false): List<FishSpecies> = mutex.withLock {
        if (cachedSpecies.isNotEmpty() && !forceRefresh) return@withLock cachedSpecies

        val remoteSpecies = if (isNetworkAvailable() && FirebaseApp.getApps(context).isNotEmpty()) {
            try {
                withTimeoutOrNull(REMOTE_FETCH_TIMEOUT_MS) {
                    firestoreDataSource.fetchAllSpecies().takeIf { it.isNotEmpty() }
                }
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }

        val resolved = if (remoteSpecies != null) {
            runCatching {
                localCache.saveSpecies(remoteSpecies)
                localCache.saveCatalogVersion(CURRENT_CATALOG_VERSION)
            }
            _isOfflineMode.value = false
            remoteSpecies
        } else {
            _isOfflineMode.value = true
            val seedSpecies = withContext(Dispatchers.IO) { seedLoader.loadSeedSpecies() }
            val cachedVersion = runCatching { localCache.readCatalogVersion() }.getOrDefault(0)
            val persisted = runCatching { localCache.readSpecies() }
                .getOrDefault(emptyList())
            if (cachedVersion >= CURRENT_CATALOG_VERSION && persisted.isNotEmpty() && persisted.size == seedSpecies.size) {
                persisted
            } else {
                runCatching {
                    localCache.saveSpecies(seedSpecies)
                    localCache.saveCatalogVersion(CURRENT_CATALOG_VERSION)
                }
                seedSpecies
            }
        }

        cachedSpecies = resolved
        return@withLock resolved
    }

    suspend fun getCategories(forceRefresh: Boolean = false): List<FishCategory> = mutex.withLock {
        if (cachedCategories.isNotEmpty() && !forceRefresh) return@withLock cachedCategories

        val remoteCategories = if (isNetworkAvailable() && FirebaseApp.getApps(context).isNotEmpty()) {
            try {
                withTimeoutOrNull(REMOTE_FETCH_TIMEOUT_MS) {
                    firestoreDataSource.fetchCategories().takeIf { it.isNotEmpty() }
                }
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }

        val resolved = if (remoteCategories != null) {
            runCatching { localCache.saveCategories(remoteCategories) }
            _isOfflineMode.value = false
            remoteCategories
        } else {
            _isOfflineMode.value = true
            val seedCategories = withContext(Dispatchers.IO) { seedLoader.loadSeedCategories() }
            val persisted = runCatching { localCache.readCategories() }
                .getOrDefault(emptyList())
            if (persisted.isNotEmpty() && persisted.size == seedCategories.size) {
                persisted
            } else {
                runCatching { localCache.saveCategories(seedCategories) }
                seedCategories
            }
        }

        cachedCategories = resolved
        return@withLock resolved
    }

    suspend fun getByModelLabel(modelLabel: String): FishSpecies? =
        getAllSpecies().firstOrNull { it.modelLabel == modelLabel || it.id == modelLabel }

    companion object {
        const val CURRENT_CATALOG_VERSION = 2
        private const val REMOTE_FETCH_TIMEOUT_MS = 500L

        private fun checkNetworkAvailable(context: Context): Boolean {
            val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val activeNetwork = manager.activeNetwork ?: return false
            val capabilities = manager.getNetworkCapabilities(activeNetwork) ?: return false
            return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }
    }
}
