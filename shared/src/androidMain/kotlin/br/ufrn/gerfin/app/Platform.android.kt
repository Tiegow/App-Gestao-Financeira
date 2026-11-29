package br.ufrn.gerfin.app

import android.os.Build

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

actual fun getPlatform(): Platform = AndroidPlatform()

actual fun backendBaseUrl(): String = "https://camrvlqvziwgutazhpqz.supabase.co"

actual fun backendApiKey(): String = "sb_publishable_h29grU9nQDVSRrPij9PBeQ_NcQ-bGAo"
