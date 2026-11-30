package br.ufrn.gerfin.app

import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUserDomainMask
import platform.UIKit.UIDevice

class IOSPlatform : Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
}

actual fun getPlatform(): Platform = IOSPlatform()

actual fun backendBaseUrl(): String = "https://camrvlqvziwgutazhpqz.supabase.co"

actual fun backendApiKey(): String = "sb_publishable_h29grU9nQDVSRrPij9PBeQ_NcQ-bGAo"

actual fun localDataDirectory(): String =
    NSSearchPathForDirectoriesInDomains(
        NSDocumentDirectory,
        NSUserDomainMask,
        true,
    ).firstOrNull() as? String ?: NSTemporaryDirectory()
