package com.example.zeroallergens

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import java.io.File
import java.util.concurrent.Executors

/**
 * Klasa Application konfigurująca współdzielony, ograniczony rozmiarowo cache obrazów Coil
 * (pamięć RAM + dysk) oraz lekkie czyszczenie starych plików tymczasowych w cacheDir.
 */
class ZeroAllergensApp : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        cleanupStaleTempFiles()
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.20) // Maks. 20% dostępnej pamięci RAM aplikacji
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(30L * 1024L * 1024L) // Limit 30 MB na dysku
                    .build()
            }
            .crossfade(true)
            .build()
    }

    private fun cleanupStaleTempFiles() {
        Executors.newSingleThreadExecutor().execute {
            try {
                val maxAgeMs = 7L * 24L * 60L * 60L * 1000L // 7 dni
                val now = System.currentTimeMillis()
                cacheDir.listFiles()?.forEach { file: File ->
                    val name = file.name
                    if (name != "image_cache" && name != "news_feed_cache.json" && file.isFile) {
                        if (now - file.lastModified() > maxAgeMs) {
                            file.delete()
                        }
                    }
                }
            } catch (_: Exception) {
                // Ignoruj błędy czyszczenia plików tymczasowych
            }
        }
    }
}
