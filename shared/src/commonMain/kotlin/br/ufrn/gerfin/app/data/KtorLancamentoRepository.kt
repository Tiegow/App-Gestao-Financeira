package br.ufrn.gerfin.app.data

import br.ufrn.gerfin.app.data.local.LancamentoLocalDataSource
import br.ufrn.gerfin.app.domain.error.LancamentoFailure
import br.ufrn.gerfin.app.domain.model.Categoria
import br.ufrn.gerfin.app.domain.model.ResultadoLancamentos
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
    private val localDataSource: LancamentoLocalDataSource? = null,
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

    override suspend fun listar(usuarioId: String): ResultadoLancamentos =
        try {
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

                val transacoes = lancamentosDto.map { it.toTransacao(categoriasDto) }
                localDataSource?.salvarCategorias(categoriasDto.map { it.toDomain() })
                localDataSource?.salvarLancamentos(usuarioId, transacoes)
                ResultadoLancamentos(transacoes = transacoes, isDesatualizado = false)
            }
        } catch (falha: LancamentoFailure.SemConexao) {
            val cache = localDataSource?.obterLancamentos(usuarioId) ?: throw falha
            ResultadoLancamentos(transacoes = cache, isDesatualizado = true)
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

            val salva = inseridos.first().toTransacao(categoriasDto)
            localDataSource?.let { local ->
                val atuais = local.obterLancamentos(usuarioId).orEmpty()
                local.salvarLancamentos(
                    usuarioId,
                    listOf(salva) + atuais.filterNot { it.id == salva.id },
                )
            }
            salva
        }

    override suspend fun categorias(): List<Categoria> =
        try {
            withMappedFailure(Throwable::toLancamentoFailure) {
                val categorias = buscarCategoriasDto().map { it.toDomain() }
                localDataSource?.salvarCategorias(categorias)
                categorias
            }
        } catch (falha: LancamentoFailure.SemConexao) {
            localDataSource?.obterCategorias() ?: throw falha
        }
}
