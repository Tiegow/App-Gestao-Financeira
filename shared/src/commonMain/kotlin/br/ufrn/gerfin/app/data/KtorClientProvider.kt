package br.ufrn.gerfin.app.data

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

fun createGerfinHttpClient(engine: HttpClientEngine? = null): HttpClient =
    if (engine != null) {
        HttpClient(engine) {
            configureGerfinHttpClient()
        }
    } else {
        HttpClient {
            configureGerfinHttpClient()
        }
    }

private fun HttpClientConfig<*>.configureGerfinHttpClient() {
    expectSuccess = true
    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                isLenient = true
            },
        )
    }
}
