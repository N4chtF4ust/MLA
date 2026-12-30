package com.mla

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.allowHardware
import coil3.request.bitmapConfig
import coil3.request.crossfade
import com.mla.app.plugin.PluginRepositoryService
import com.mla.core.network.DohDns
import com.mla.core.registry.PluginRegistry
import com.mla.core.util.AppSessionManager
import com.mla.data.preferences.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import okio.Path.Companion.toOkioPath
import java.util.concurrent.TimeUnit

class MlaApp : Application(), SingletonImageLoader.Factory {
    override fun onCreate() {
        super.onCreate()
        com.mla.data.gifts.OfficialVaultBootstrap.registerIfPresent(this)
        // Lightweight non-blocking reference wiring on main thread
        com.mla.core.util.TmdbBridge.initDiskCache(cacheDir)
        com.mla.core.util.TmdbBridge.configureStaticCatalog(com.mla.core.BuildConfig.STATIC_CATALOG_BASE_URL)
        com.mla.core.js.JsPluginStorage.getInstance(this)
        com.mla.core.addons.AddonRepository.getInstance(this)
        com.mla.core.p2p.P2pStreamingEngine.initialize(this)
        com.mla.core.browser.HeadlessWebResolver.getInstance(this)

        val appScope = CoroutineScope(Dispatchers.IO)

        // Offload blocking SharedPreferences, 50MB OkHttp disk cache creation, DNS prefetch,
        // and companion network callback registration off the cold-start UI thread
        appScope.launch {
            try {
                val prefs = getSharedPreferences("euthopiar_session", Context.MODE_PRIVATE)
                val nextIndex = prefs.getInt("launch_session_index", 0) + 1
                prefs.edit().putInt("launch_session_index", nextIndex).apply()
                AppSessionManager.initialize(nextIndex)
            } catch (_: Exception) {}

            try {
                DohDns.initHttpCache(cacheDir)
                DohDns.DEFAULT.prefetch(
                    "euthopiar-vault.sehgalvansh716.workers.dev",
                    "thearcreactorguy.github.io",
                    "image.tmdb.org",
                    "api.themoviedb.org",
                    "graphql.anilist.co"
                )
            } catch (_: Exception) {}

            try {
                com.mla.core.p2p.P2pSettingsRepository.initialize(this@MlaApp)
            } catch (_: Exception) {}

            try {
                com.mla.data.tv.TvCompanionManager.getInstance(this@MlaApp)
            } catch (_: Exception) {}
        }

        // Critical startup path: initialize plugins & restore active provider immediately
        appScope.launch {
            try {
                com.mla.core.js.JsPluginStorage.getInstance(this@MlaApp).initialize()
                com.mla.core.addons.AddonRepository.getInstance(this@MlaApp).initialize()
            } catch (_: Exception) {}

            try {
                val savedProvider = PreferencesRepository.getInstance(this@MlaApp).activeProvider.first()
                if (savedProvider.isNotBlank()) {
                    PluginRegistry.Default.setActivePlugin(savedProvider)
                }
            } catch (_: Exception) {}

            try {
                PluginRepositoryService.getInstance(this@MlaApp).initializePlugins()
            } catch (_: Exception) {}

            try {
                val prefsRepo = PreferencesRepository.getInstance(this@MlaApp)
                val savedProvider = prefsRepo.activeProvider.first()
                if (savedProvider.isNotBlank() && PluginRegistry.Default.getPlugin(savedProvider) != null) {
                    PluginRegistry.Default.setActivePlugin(savedProvider)
                } else {
                    val firstPublic = PluginRepositoryService.getInstance(this@MlaApp)
                        .getInstalledPublicPlugins()
                        .firstOrNull { it.isEnabled }
                    if (firstPublic != null) {
                        PluginRegistry.Default.setActivePlugin(firstPublic.name)
                        prefsRepo.setActiveProvider(firstPublic.name)
                    }
                }
            } catch (_: Exception) {}

        }

        // Independent preference observers (P2P policy & Debrid) — never block plugin init
        appScope.launch {
            try {
                val prefsRepo = PreferencesRepository.getInstance(this@MlaApp)
                launch {
                    prefsRepo.p2pStreamsEnabled.collect { enabled ->
                        com.mla.core.p2p.P2pSettingsRepository.setP2pEnabled(enabled)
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
                            com.mla.core.debrid.DebridManager.getInstance().setActiveProviders(emptyList())
                            return@combine
                        }
                        val pType = com.mla.core.debrid.DebridProviderType.fromId(provider)
                        val key = when (pType) {
                            com.mla.core.debrid.DebridProviderType.REAL_DEBRID -> rdKey
                            com.mla.core.debrid.DebridProviderType.ALL_DEBRID -> adKey
                            com.mla.core.debrid.DebridProviderType.TORBOX -> tbKey
                            com.mla.core.debrid.DebridProviderType.NONE -> ""
                        }
                        if (pType != com.mla.core.debrid.DebridProviderType.NONE && key.isNotBlank()) {
                            com.mla.core.debrid.DebridManager.getInstance().setActiveProviders(
                                listOf(com.mla.core.debrid.DebridManager.ActiveDebridProvider(pType, true))
                            )
                        } else {
                            com.mla.core.debrid.DebridManager.getInstance().setActiveProviders(emptyList())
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
                com.mla.data.cache.AppCacheManager.runAutomaticMaintenance(this@MlaApp)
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
                    .maxSizePercent(context, 0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache").toOkioPath())
                    .maxSizeBytes(com.mla.data.cache.AppCacheManager.getCoilDiskCacheCapBytes(this))
                    .build()
            }
            .apply {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    allowHardware(true)
                } else {
                    bitmapConfig(Bitmap.Config.ARGB_8888)
                    allowHardware(false)
                }
            }
            .crossfade(220)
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
