package br.ufrn.gerfin.app.di

import br.ufrn.gerfin.app.backendApiKey
import br.ufrn.gerfin.app.backendBaseUrl
import br.ufrn.gerfin.app.data.KtorLancamentoRepository
import br.ufrn.gerfin.app.data.SupabaseAuthRepository
import br.ufrn.gerfin.app.data.createGerfinHttpClient
import br.ufrn.gerfin.app.data.local.DataStoreLancamentoLocalDataSource
import br.ufrn.gerfin.app.data.local.LancamentoLocalDataSource
import br.ufrn.gerfin.app.domain.repository.AuthRepository
import br.ufrn.gerfin.app.domain.repository.LancamentoRepository
import br.ufrn.gerfin.app.presentation.viewmodel.AuthViewModel
import br.ufrn.gerfin.app.presentation.viewmodel.LancamentosViewModel

interface AppContainer {
    val authRepository: AuthRepository
    val lancamentoRepository: LancamentoRepository

    fun criarAuthViewModel(): AuthViewModel

    fun criarLancamentosViewModel(): LancamentosViewModel
}

private val defaultLocalDataSource: LancamentoLocalDataSource by lazy {
    DataStoreLancamentoLocalDataSource()
}

class DefaultAppContainer(
    private val localDataSource: LancamentoLocalDataSource = defaultLocalDataSource,
    override val authRepository: AuthRepository =
        SupabaseAuthRepository(localDataSource = localDataSource),
    override val lancamentoRepository: LancamentoRepository =
        KtorLancamentoRepository(
            httpClient = createGerfinHttpClient(),
            baseUrl = backendBaseUrl(),
            apiKey = backendApiKey(),
            accessTokenProvider = { authRepository.tokenAcesso() },
            localDataSource = localDataSource,
        ),
) : AppContainer {
    override fun criarAuthViewModel(): AuthViewModel = AuthViewModel(authRepository)

    override fun criarLancamentosViewModel(): LancamentosViewModel = LancamentosViewModel(lancamentoRepository)
}
