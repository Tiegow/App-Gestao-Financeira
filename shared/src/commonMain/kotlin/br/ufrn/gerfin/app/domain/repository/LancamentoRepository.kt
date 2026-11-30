package br.ufrn.gerfin.app.domain.repository

import br.ufrn.gerfin.app.domain.model.Categoria
import br.ufrn.gerfin.app.domain.model.ResultadoLancamentos
import br.ufrn.gerfin.app.domain.model.Transacao

interface LancamentoRepository {
    suspend fun listar(usuarioId: String): ResultadoLancamentos

    suspend fun inserir(
        usuarioId: String,
        transacao: Transacao,
    ): Transacao

    suspend fun categorias(): List<Categoria>
}
