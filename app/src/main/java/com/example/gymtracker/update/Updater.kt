package com.example.gymtracker.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.gymtracker.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** Una versión publicada en GitHub más nueva que la instalada. */
data class AppUpdate(val versionName: String, val apkUrl: String)

/**
 * Actualizaciones desde las Releases de GitHub. Cada Release se llama "v<versionCode>"
 * y lleva el APK firmado (ver .github/workflows/release.yml).
 */
object Updater {

    /** La versión nueva, o null si no hay, si no hay conexión o si es una compilación hecha a mano. */
    suspend fun check(): AppUpdate? = withContext(Dispatchers.IO) {
        val repo = BuildConfig.UPDATE_REPO
        if (repo.isBlank()) return@withContext null
        runCatching {
            val json = JSONObject(get("https://api.github.com/repos/$repo/releases/latest"))
            val code = json.getString("tag_name").removePrefix("v").toIntOrNull() ?: return@runCatching null
            if (code <= BuildConfig.VERSION_CODE) return@runCatching null
            val assets = json.getJSONArray("assets")
            val apk = (0 until assets.length()).map { assets.getJSONObject(it) }
                .firstOrNull { it.getString("name").endsWith(".apk") } ?: return@runCatching null
            AppUpdate(json.optString("name").removePrefix("GymTracker ").ifBlank { "nueva" }, apk.getString("browser_download_url"))
        }.getOrNull()
    }

    /** Descarga el APK a la caché y devuelve el archivo. */
    suspend fun download(context: Context, update: AppUpdate): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val file = File(dir, "GymTracker.apk")
        open(update.apkUrl).inputStream.use { input -> file.outputStream().use { input.copyTo(it) } }
        file
    }

    /** Si Android ya deja a la app instalar actualizaciones. */
    fun canInstall(context: Context): Boolean = context.packageManager.canRequestPackageInstalls()

    /** Ajuste de Android para permitir que GymTracker instale actualizaciones (solo hace falta una vez). */
    fun openInstallPermission(context: Context) {
        context.startActivity(
            Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    /** Abre el instalador de Android con el APK descargado. */
    fun install(context: Context, apk: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", apk)
        context.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    private fun get(url: String): String = open(url).inputStream.bufferedReader().use { it.readText() }

    private fun open(url: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 30_000
            setRequestProperty("Accept", "application/vnd.github+json")
            instanceFollowRedirects = true
        }.also {
            if (it.responseCode !in 200..299) error("HTTP ${it.responseCode}")
        }
}
