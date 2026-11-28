package br.ufrn.gerfin.app.data

import br.ufrn.gerfin.app.domain.model.TipoCategoria
import io.ktor.client.engine.HttpClientEngineBase
import io.ktor.client.engine.HttpClientEngineConfig
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpProtocolVersion
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.util.date.GMTDate
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.InternalAPI
import kotlinx.coroutines.Job
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

private class FakeHttpClientEngine(
    private val handler: (HttpRequestData) -> HttpResponseData,
) : HttpClientEngineBase("fake") {
    override val config: HttpClientEngineConfig = HttpClientEngineConfig()

    @OptIn(InternalAPI::class)
    override suspend fun execute(data: HttpRequestData): HttpResponseData = handler(data)
}

private fun jsonResponse(
    body: String,
    status: HttpStatusCode = HttpStatusCode.OK,
): HttpResponseData =
    HttpResponseData(
        statusCode = status,
        requestTime = GMTDate(),
        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
        version = HttpProtocolVersion.HTTP_1_1,
        body = ByteReadChannel(body),
        callContext = Job(),
    )

class KtorLancamentoRepositoryTest {
    @Test
    fun `listar deve retornar transacoes mapeadas e ignorar campos desconhecidos`() =
        runTest {
            val engine =
                FakeHttpClientEngine { request ->
                    when (request.url.encodedPath) {
                        "/rest/v1/categorias" ->
                            jsonResponse(
                                body =
                                    """
                                    [
                                      {"id": 1, "nome": "Alimentação", "tipo": "despesa", "campo_extra": "ignorar"}
                                    ]
                                    """.trimIndent(),
                            )

                        "/rest/v1/Lancamentos" ->
                            jsonResponse(
                                body =
                                    """
                                    [
                                      {
                                        "id": 10,
                                        "valor": 2550,
                                        "lancamento_id": null,
                                        "faturavel": true,
                                        "recorrente": false,
                                        "data_competencia": "2026-11-28T00:00:00Z",
                                        "pago": true,
                                        "pessoa_id": "user-123",
                                        "tipo": "despesa_simples",
                                        "forma_pagamento": "pix",
                                        "categoria_id": 1,
                                        "descricao": "Almoço",
                                        "campo_desconhecido": 999
                                      }
                                    ]
                                    """.trimIndent(),
                            )

                        else -> error("Rota inesperada: ${request.url.encodedPath}")
                    }
                }

            val client = createGerfinHttpClient(engine)
            try {
                val repository =
                    KtorLancamentoRepository(
                        httpClient = client,
                        baseUrl = "https://exemplo.supabase.co",
                        apiKey = "chave-teste",
                    )

                val resultado = repository.listar("user-123")

                assertEquals(1, resultado.size)
                val transacao = resultado.first()
                assertEquals("10", transacao.id)
                assertEquals("Alimentação", transacao.categoria)
                assertEquals("Pix", transacao.formaPagamento)
                assertEquals("Almoço", transacao.observacoes)
                assertTrue(!transacao.isReceita)
                assertTrue(transacao.isPago)
            } finally {
                client.close()
            }
        }

    @Test
    fun `categorias deve converter dto para modelo de dominio`() =
        runTest {
            val engine =
                FakeHttpClientEngine { _ ->
                    jsonResponse(
                        body =
                            """
                            [
                              {"id": 2, "nome": "Salário", "tipo": "receita"}
                            ]
                            """.trimIndent(),
                    )
                }

            val client = createGerfinHttpClient(engine)
            try {
                val repository =
                    KtorLancamentoRepository(
                        httpClient = client,
                        baseUrl = "https://exemplo.supabase.co",
                        apiKey = "chave-teste",
                    )

                val categorias = repository.categorias()

                assertEquals(1, categorias.size)
                assertEquals(2, categorias.first().id)
                assertEquals("Salário", categorias.first().nome)
                assertEquals(TipoCategoria.RECEITA, categorias.first().tipo)
            } finally {
                client.close()
            }
        }

    @Test
    fun `listar deve falhar quando backend retorna erro 500 com expectSuccess ativo`() =
        runTest {
            val engine =
                FakeHttpClientEngine { _ ->
                    jsonResponse(
                        body = """{"message":"erro interno"}""",
                        status = HttpStatusCode.InternalServerError,
                    )
                }

            val client = createGerfinHttpClient(engine)
            try {
                val repository =
                    KtorLancamentoRepository(
                        httpClient = client,
                        baseUrl = "https://exemplo.supabase.co",
                        apiKey = "chave-teste",
                    )

                assertFailsWith<Throwable> {
                    repository.listar("user-123")
                }
            } finally {
                client.close()
            }
        }
}
