package br.ufrn.gerfin.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ufrn.gerfin.app.domain.error.AuthFailure
import br.ufrn.gerfin.app.domain.error.CadastroException
import br.ufrn.gerfin.app.domain.repository.AuthRepository
import br.ufrn.gerfin.app.presentation.state.AuthUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class AuthViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun entrar(
        email: String,
        senha: String,
    ) {
        executarAuth(
            fallbackMensagem = "Não foi possível realizar o login!",
            onSucesso = { copy(isCarregando = false, loginConcluido = true) },
        ) {
            authRepository.login(email, senha)
        }
    }

    fun registrar(
        email: String,
        senha01: String,
        senha02: String,
    ) {
        executarAuth(
            fallbackMensagem = "Não foi possível realizar o cadastro!",
            onSucesso = { copy(isCarregando = false, cadastroConcluido = true) },
        ) {
            authRepository.registrar(email, senha01, senha02)
        }
    }

    private fun executarAuth(
        fallbackMensagem: String,
        onSucesso: AuthUiState.() -> AuthUiState,
        acao: suspend () -> Unit,
    ) {
        viewModelScope.launch {
            _state.update { it.copy(isCarregando = true, mensagemErro = null) }
            try {
                acao()
                _state.update(onSucesso)
            } catch (e: CancellationException) {
                throw e
            } catch (e: CadastroException) {
                _state.update { it.copy(isCarregando = false, mensagemErro = e.message) }
            } catch (e: AuthFailure) {
                _state.update { it.copy(isCarregando = false, mensagemErro = e.message) }
            } catch (_: Exception) {
                _state.update { it.copy(isCarregando = false, mensagemErro = fallbackMensagem) }
            }
        }
    }

    fun verificarSessaoAtiva() {
        viewModelScope.launch {
            val usuarioId = authRepository.aguardarSessaoAtiva()
            if (usuarioId != null) {
                _state.update { it.copy(loginConcluido = true) }
            }
        }
    }

    fun limparErro() {
        _state.update { it.copy(mensagemErro = null) }
    }

    fun consumirLoginConcluido() {
        _state.update { it.copy(loginConcluido = false) }
    }

    fun consumirCadastroConcluido() {
        _state.update { it.copy(cadastroConcluido = false) }
    }

    fun usuarioAtualId(): String? = authRepository.usuarioAtualId()
}
