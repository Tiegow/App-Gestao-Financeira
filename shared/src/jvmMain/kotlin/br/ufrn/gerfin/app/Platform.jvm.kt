package br.ufrn.gerfin.app

class JVMPlatform : Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
}

actual fun getPlatform(): Platform = JVMPlatform()

actual fun backendBaseUrl(): String = "https://camrvlqvziwgutazhpqz.supabase.co"

actual fun backendApiKey(): String = "sb_publishable_h29grU9nQDVSRrPij9PBeQ_NcQ-bGAo"
