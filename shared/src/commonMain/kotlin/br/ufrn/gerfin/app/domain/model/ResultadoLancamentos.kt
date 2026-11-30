package br.ufrn.gerfin.app.domain.model

data class ResultadoLancamentos(
    val transacoes: List<Transacao>,
    val isDesatualizado: Boolean = false,
)
