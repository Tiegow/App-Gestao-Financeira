package br.ufrn.gerfin.app.data

import br.ufrn.gerfin.app.domain.model.Categoria
import br.ufrn.gerfin.app.domain.model.Transacao
import br.ufrn.gerfin.app.domain.repository.LancamentoRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType

class KtorLancamentoRepository(
    private val httpClient: HttpClient,
    private val baseUrl: String,
    private val apiKey: String,
    private val accessTokenProvider: () -> String? = { null },
) : LancamentoRepository {
    private fun HttpRequestBuilder.supabaseAuthHeaders() {
        val token = accessTokenProvider() ?: apiKey
        header("apikey", apiKey)
        header(HttpHeaders.Authorization, "Bearer $token")
    }

    private suspend fun buscarCategoriasDto(): List<CategoriaDto> =
        httpClient
            .get("$baseUrl/rest/v1/categorias") {
                supabaseAuthHeaders()
                parameter("select", "*")
                parameter("order", "nome.asc")
            }.body()

    override suspend fun listar(usuarioId: String): List<Transacao> =
        withMappedFailure(Throwable::toLancamentoFailure) {
            val categoriasDto = buscarCategoriasDto()
            val lancamentosDto: List<LancamentoDto> =
                httpClient
                    .get("$baseUrl/rest/v1/Lancamentos") {
                        supabaseAuthHeaders()
                        parameter("select", "*")
                        parameter("faturavel", "eq.true")
                        parameter("pessoa_id", "eq.$usuarioId")
                        parameter("order", "data_competencia.desc")
                    }.body()

            lancamentosDto.map { it.toTransacao(categoriasDto) }
        }

    override suspend fun inserir(
        usuarioId: String,
        transacao: Transacao,
    ): Transacao =
        withMappedFailure(Throwable::toLancamentoFailure) {
            val categoriasDto = buscarCategoriasDto()
            val insertDto = transacao.toInsertDto(usuarioId, categoriasDto)
            val inseridos: List<LancamentoDto> =
                httpClient
                    .post("$baseUrl/rest/v1/Lancamentos") {
                        supabaseAuthHeaders()
                        header("Prefer", "return=representation")
                        contentType(ContentType.Application.Json)
                        setBody(insertDto)
                    }.body()

            inseridos.first().toTransacao(categoriasDto)
        }

    override suspend fun categorias(): List<Categoria> =
        withMappedFailure(Throwable::toLancamentoFailure) {
            buscarCategoriasDto().map { it.toDomain() }
        }
}
