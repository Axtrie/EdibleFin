package com.ediblefin.app.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ediblefin.app.data.FishRepository
import com.ediblefin.app.data.local.CatalogLocalCache
import com.ediblefin.app.data.local.DataStoreCatalogCache
import com.ediblefin.app.data.local.LanguagePreferences
import com.ediblefin.app.data.local.ThemePreferences
import com.ediblefin.app.data.local.SeedCatalogLoader
import com.ediblefin.app.data.ml.ImageQualityChecker
import com.ediblefin.app.data.ml.TfliteFishClassifier
import com.ediblefin.app.data.remote.FirestoreDataSource
import com.ediblefin.app.ui.LanguageManager
import com.ediblefin.app.ui.LanguageViewModel
import com.ediblefin.app.ui.guide.GuideViewModel
import com.ediblefin.app.ui.identify.IdentifyViewModel

/**
 * Manual Dependency Injection contract (zero Hilt/kapt overhead).
 * Allows swapping implementations in tests while managing app-scoped singletons
 * and ViewModel factories cleanly in production.
 */
interface AppContainer {
    val languagePreferences: LanguagePreferences
    val themePreferences: ThemePreferences
    val languageManager: LanguageManager
    val fishRepository: FishRepository
    val tfliteClassifier: TfliteFishClassifier
    val imageQualityChecker: ImageQualityChecker

    fun createLanguageViewModel(): LanguageViewModel
    fun createIdentifyViewModel(): IdentifyViewModel
    fun createGuideViewModel(): GuideViewModel

    fun languageViewModelFactory(): ViewModelProvider.Factory
    fun identifyViewModelFactory(): ViewModelProvider.Factory
    fun guideViewModelFactory(): ViewModelProvider.Factory

    fun release()

    companion object {
        operator fun invoke(context: Context): AppContainer = DefaultAppContainer(context)
    }
}

/**
 * Default production implementation of [AppContainer] holding lazy app-scoped singletons
 * for [FishRepository], [TfliteFishClassifier], [ImageQualityChecker], and [LanguagePreferences].
 */
class DefaultAppContainer(
    context: Context,
    private val firestoreDataSourceProvider: (Context) -> FirestoreDataSource = { FirestoreDataSource(it) },
    private val localCacheProvider: (Context) -> CatalogLocalCache = { DataStoreCatalogCache(it) },
    private val seedLoaderProvider: (Context) -> SeedCatalogLoader = { SeedCatalogLoader(it) },
    private val classifierProvider: (Context) -> TfliteFishClassifier = { TfliteFishClassifier(it) }
) : AppContainer {

    private val appContext = context.applicationContext

    override val languagePreferences: LanguagePreferences by lazy {
        LanguagePreferences(appContext)
    }

    override val themePreferences: ThemePreferences by lazy {
        ThemePreferences(appContext)
    }

    override val languageManager: LanguageManager by lazy {
        LanguageManager(languagePreferences)
    }

    private val seedCatalogLoader: SeedCatalogLoader by lazy {
        seedLoaderProvider(appContext)
    }

    private val firestoreDataSource: FirestoreDataSource by lazy {
        firestoreDataSourceProvider(appContext)
    }

    private val catalogLocalCache: CatalogLocalCache by lazy {
        localCacheProvider(appContext)
    }

    override val fishRepository: FishRepository by lazy {
        FishRepository(
            context = appContext,
            firestoreDataSource = firestoreDataSource,
            seedLoader = seedCatalogLoader,
            localCache = catalogLocalCache
        )
    }

    override val tfliteClassifier: TfliteFishClassifier by lazy {
        classifierProvider(appContext)
    }

    override val imageQualityChecker: ImageQualityChecker by lazy {
        ImageQualityChecker()
    }

    override fun createLanguageViewModel(): LanguageViewModel =
        LanguageViewModel(languageManager = languageManager)

    override fun createIdentifyViewModel(): IdentifyViewModel =
        IdentifyViewModel(
            classifier = tfliteClassifier,
            repository = fishRepository,
            qualityChecker = imageQualityChecker
        )

    override fun createGuideViewModel(): GuideViewModel =
        GuideViewModel(repository = fishRepository)

    override fun languageViewModelFactory(): ViewModelProvider.Factory =
        singleViewModelFactory(LanguageViewModel::class.java) { createLanguageViewModel() }

    override fun identifyViewModelFactory(): ViewModelProvider.Factory =
        singleViewModelFactory(IdentifyViewModel::class.java) { createIdentifyViewModel() }

    override fun guideViewModelFactory(): ViewModelProvider.Factory =
        singleViewModelFactory(GuideViewModel::class.java) { createGuideViewModel() }

    override fun release() {
        tfliteClassifier.close()
    }

    private fun <VM : ViewModel> singleViewModelFactory(
        expectedClass: Class<VM>,
        creator: () -> VM
    ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (!modelClass.isAssignableFrom(expectedClass)) {
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
            return creator() as T
        }
    }
}
