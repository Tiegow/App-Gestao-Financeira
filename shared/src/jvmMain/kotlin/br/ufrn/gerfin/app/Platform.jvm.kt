package br.ufrn.gerfin.app

import java.io.File

class JVMPlatform : Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
}

actual fun getPlatform(): Platform = JVMPlatform()

actual fun backendBaseUrl(): String = "https://camrvlqvziwgutazhpqz.supabase.co"

actual fun backendApiKey(): String = "sb_publishable_h29grU9nQDVSRrPij9PBeQ_NcQ-bGAo"

actual fun localDataDirectory(): String {
    val dir = File(System.getProperty("user.home"), ".gerfin")
    if (!dir.exists()) {
        dir.mkdirs()
    }
    return dir.absolutePath
}
