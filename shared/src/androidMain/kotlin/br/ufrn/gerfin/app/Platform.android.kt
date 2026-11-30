package br.ufrn.gerfin.app

import android.content.Context
import android.os.Build

private var appFilesDirectory: String? = null

fun initLocalStorage(context: Context) {
    appFilesDirectory = context.filesDir.absolutePath
}

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

actual fun getPlatform(): Platform = AndroidPlatform()

actual fun backendBaseUrl(): String = "https://camrvlqvziwgutazhpqz.supabase.co"

actual fun backendApiKey(): String = "sb_publishable_h29grU9nQDVSRrPij9PBeQ_NcQ-bGAo"

actual fun localDataDirectory(): String = appFilesDirectory ?: System.getProperty("java.io.tmpdir") ?: "."
