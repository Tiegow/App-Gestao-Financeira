package br.ufrn.gerfin.app

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect fun backendBaseUrl(): String

expect fun backendApiKey(): String

expect fun localDataDirectory(): String
