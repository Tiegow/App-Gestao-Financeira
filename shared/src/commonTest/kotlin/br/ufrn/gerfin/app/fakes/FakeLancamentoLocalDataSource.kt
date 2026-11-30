package br.ufrn.gerfin.app.fakes

import br.ufrn.gerfin.app.data.local.LancamentoLocalDataSource
import br.ufrn.gerfin.app.domain.model.Categoria
import br.ufrn.gerfin.app.domain.model.Transacao

class FakeLancamentoLocalDataSource(
    lancamentosIniciais: Map<String, List<Transacao>> = emptyMap(),
    categoriasIniciais: List<Categoria>? = null,
) : LancamentoLocalDataSource {
    private val lancamentosPorUsuario = lancamentosIniciais.toMutableMap()
    private var categoriasSalvas: List<Categoria>? = categoriasIniciais
    private var ultimoUsuarioId: String? = null

    override suspend fun salvarLancamentos(
        usuarioId: String,
        transacoes: List<Transacao>,
    ) {
        lancamentosPorUsuario[usuarioId] = transacoes
        ultimoUsuarioId = usuarioId
    }

    override suspend fun obterLancamentos(usuarioId: String): List<Transacao>? = lancamentosPorUsuario[usuarioId]

    override suspend fun salvarCategorias(categorias: List<Categoria>) {
        categoriasSalvas = categorias
    }

    override suspend fun obterCategorias(): List<Categoria>? = categoriasSalvas

    override suspend fun salvarUltimoUsuarioId(usuarioId: String) {
        ultimoUsuarioId = usuarioId
    }

    override suspend fun obterUltimoUsuarioId(): String? = ultimoUsuarioId
}
