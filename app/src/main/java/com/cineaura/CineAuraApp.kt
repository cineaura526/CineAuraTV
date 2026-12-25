package com.cineaura

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.bitmapConfig
import coil3.request.crossfade
import coil3.request.transitionFactory
import coil3.size.Precision
import coil3.transition.Transition
import com.cineaura.app.plugin.PluginRepositoryService
import com.cineaura.core.network.DohDns
import com.cineaura.core.registry.PluginRegistry
import com.cineaura.core.util.AppSessionManager
import com.cineaura.data.preferences.PreferencesRepository
import com.cineaura.ui.util.NetworkOnlyCrossfadeFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import okio.Path.Companion.toOkioPath
import java.util.concurrent.TimeUnit

class CineAuraApp : Application(), SingletonImageLoader.Factory {
    override fun onCreate() {
        super.onCreate()
        val prefs = getSharedPreferences("cineaura_session", Context.MODE_PRIVATE)
        val lastIndex = prefs.getInt("launch_session_index", 0)
        val nextIndex = lastIndex + 1
        prefs.edit().putInt("launch_session_index", nextIndex).apply()
        AppSessionManager.initialize(nextIndex)

        // Initialize 50MB HTTP disk cache and connection pool
        DohDns.initHttpCache(cacheDir)

        // Immediately pre-warm DNS in parallel for all critical metadata & image hosts on startup
        DohDns.DEFAULT.prefetch(
            "cineaura-vault.sehgalvansh716.workers.dev",
            "image.tmdb.org",
            "api.themoviedb.org",
            "graphql.anilist.co",
            "www.omdbapi.com"
        )

        // Synchronously initialize JsPluginStorage, AddonRepository, and P2P engine instances
        com.cineaura.core.js.JsPluginStorage.getInstance(this)
        com.cineaura.core.addons.AddonRepository.getInstance(this)
        com.cineaura.core.p2p.P2pStreamingEngine.initialize(this)
        com.cineaura.core.p2p.P2pSettingsRepository.initialize(this)
        com.cineaura.core.browser.HeadlessWebResolver.getInstance(this)

        val appScope = CoroutineScope(Dispatchers.IO)

        // One-time update override: switch existing TV users to AMOLED Black (faster/less lag)
        val migrationPrefs = getSharedPreferences("cineaura_migrations", Context.MODE_PRIVATE)
        if (!migrationPrefs.getBoolean("amoled_default_override_v044", false)) {
            appScope.launch {
                try {
                    PreferencesRepository.getInstance(this@CineAuraApp).setAmoledMode(true)
                    migrationPrefs.edit().putBoolean("amoled_default_override_v044", true).apply()
                } catch (_: Exception) {}
            }
        }

        // Critical startup path: initialize plugins, restore active provider, and start TV Companion immediately
        appScope.launch {
            try {
                com.cineaura.core.js.JsPluginStorage.getInstance(this@CineAuraApp).initialize()
                com.cineaura.core.addons.AddonRepository.getInstance(this@CineAuraApp).initialize()
            } catch (_: Exception) {}

            try {
                val savedProvider = PreferencesRepository.getInstance(this@CineAuraApp).activeProvider.first()
                if (savedProvider.isNotBlank()) {
                    PluginRegistry.Default.setActivePlugin(savedProvider)
                }
            } catch (_: Exception) {}

            try {
                PluginRepositoryService.getInstance(this@CineAuraApp).initializePlugins()
            } catch (_: Exception) {}

            try {
                val prefsRepo = PreferencesRepository.getInstance(this@CineAuraApp)
                val savedProvider = prefsRepo.activeProvider.first()
                if (savedProvider.isNotBlank() && PluginRegistry.Default.getPlugin(savedProvider) != null) {
                    PluginRegistry.Default.setActivePlugin(savedProvider)
                } else {
                    val firstPublic = PluginRepositoryService.getInstance(this@CineAuraApp)
                        .getInstalledPublicPlugins()
                        .firstOrNull { it.isEnabled }
                    if (firstPublic != null) {
                        PluginRegistry.Default.setActivePlugin(firstPublic.name)
                        prefsRepo.setActiveProvider(firstPublic.name)
                    }
                }
            } catch (_: Exception) {}

            launch {
                try {
                    com.cineaura.tv.ecosystem.TvEcosystemCompanionManager.getInstance(this@CineAuraApp)
                        .startIfEnabled()
                } catch (_: Exception) {}
            }

            // Non-blocking plugin auto-update check after startup settles
            launch {
                delay(6_000L)
                try {
                    val updated = PluginRepositoryService.getInstance(this@CineAuraApp)
                        .checkAndAutoUpdatePlugins(installNewFromRepos = false)
                    if (updated > 0) {
                        android.util.Log.i("CineAuraApp", "Auto-updated $updated provider plugin(s) on launch")
                    }
                } catch (e: Exception) {
                    android.util.Log.w("CineAuraApp", "Startup plugin auto-update error: ${e.message}")
                }
            }
        }

        // Independent preference observers (P2P policy & Debrid) — never block plugin init
        appScope.launch {
            try {
                val prefsRepo = PreferencesRepository.getInstance(this@CineAuraApp)
                launch {
                    prefsRepo.p2pStreamsEnabled.collect { enabled ->
                        com.cineaura.core.p2p.P2pSettingsRepository.setP2pEnabled(enabled)
                    }
                }
                launch {
                    kotlinx.coroutines.flow.combine(
                        prefsRepo.debridEnabled,
                        prefsRepo.activeDebridProvider,
                        prefsRepo.realDebridApiKey,
                        prefsRepo.allDebridApiKey,
                        prefsRepo.torBoxApiKey
                    ) { enabled, provider, rdKey, adKey, tbKey ->
                        if (!enabled) {
                            com.cineaura.core.debrid.DebridManager.getInstance().setActiveProviders(emptyList())
                            return@combine
                        }
                        val pType = com.cineaura.core.debrid.DebridProviderType.fromId(provider)
                        val key = when (pType) {
                            com.cineaura.core.debrid.DebridProviderType.REAL_DEBRID -> rdKey
                            com.cineaura.core.debrid.DebridProviderType.ALL_DEBRID -> adKey
                            com.cineaura.core.debrid.DebridProviderType.TORBOX -> tbKey
                            com.cineaura.core.debrid.DebridProviderType.NONE -> ""
                        }
                        if (pType != com.cineaura.core.debrid.DebridProviderType.NONE && key.isNotBlank()) {
                            com.cineaura.core.debrid.DebridManager.getInstance().setActiveProviders(
                                listOf(com.cineaura.core.debrid.DebridManager.ActiveDebridProvider(pType, true))
                            )
                        } else {
                            com.cineaura.core.debrid.DebridManager.getInstance().setActiveProviders(emptyList())
                        }
                    }.collect { }
                }
            } catch (_: Exception) {}
        }

        // Deferred smart cache maintenance: runs well after Home catalog & posters finish hydrating
        // so it NEVER competes with startup disk I/O or network fetches.
        appScope.launch {
            delay(20_000L)
            try {
                com.cineaura.data.cache.AppCacheManager.runAutomaticMaintenance(this@CineAuraApp)
            } catch (_: Exception) {}
        }
    }

    private val imageHttpClient by lazy {
        DohDns.sharedBaseClient.newBuilder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .dispatcher(
                okhttp3.Dispatcher().apply {
                    maxRequests = 64
                    maxRequestsPerHost = 20
                }
            )
            .addInterceptor { chain ->
                val orig = chain.request()
                val req = if (orig.header("User-Agent") == null) {
                    orig.newBuilder()
                        .header(
                            "User-Agent",
                            "Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
                        )
                        .build()
                } else {
                    orig
                }
                try {
                    val response = chain.proceed(req)
                    if (!response.isSuccessful && (response.code == 429 || response.code in 500..599)) {
                        response.close()
                        chain.proceed(req)
                    } else {
                        response
                    }
                } catch (e: java.io.IOException) {
                    if (chain.call().isCanceled()) throw e
                    chain.proceed(req)
                }
            }
            .build()
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        return ImageLoader.Builder(context)
            .components {
                add(
                    OkHttpNetworkFetcherFactory(
                        callFactory = { imageHttpClient }
                    )
                )
            }
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizePercent(context, if ((context.getSystemService(android.app.ActivityManager::class.java)?.memoryClass ?: 256) <= 192) 0.15 else 0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache").toOkioPath())
                    .maxSizeBytes(com.cineaura.data.cache.AppCacheManager.getCoilDiskCacheCapBytes(this))
                    .build()
            }
            .bitmapConfig(Bitmap.Config.HARDWARE)
            .precision(Precision.INEXACT)
            .transitionFactory(NetworkOnlyCrossfadeFactory(180))
            .build()
    }

    @Suppress("DEPRECATION")
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        // Coil 3 trims memory proportionally on routine trim events.
        // Only clear the entire bitmap cache under extreme background eviction pressure
        // so browsing between Home, Details, Search, and Library never forces poster reloads.
        if (level >= android.content.ComponentCallbacks2.TRIM_MEMORY_COMPLETE) {
            runCatching {
                coil3.SingletonImageLoader.get(this).memoryCache?.clear()
            }
        }
    }
}
