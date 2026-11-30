package br.ufrn.gerfin.app.data

import br.ufrn.gerfin.app.data.local.LancamentoLocalDataSource
import br.ufrn.gerfin.app.domain.repository.AuthRepository
import br.ufrn.gerfin.app.domain.validation.validarLogin
import br.ufrn.gerfin.app.domain.validation.validarRegistro
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email

class SupabaseAuthRepository(
    private val client: SupabaseClient = supabase,
    private val localDataSource: LancamentoLocalDataSource? = null,
) : AuthRepository {
    private var ultimoUsuarioIdCache: String? = null

    override suspend fun login(
        email: String,
        senha: String,
    ) {
        validarLogin(email, senha)

        withMappedFailure(Throwable::toAuthFailure) {
            client.auth.signInWith(Email) {
                this.email = email
                this.password = senha
            }
            client.auth.currentUserOrNull()?.id?.let { id ->
                ultimoUsuarioIdCache = id
                localDataSource?.salvarUltimoUsuarioId(id)
            }
        }
    }

    override suspend fun registrar(
        email: String,
        senha01: String,
        senha02: String,
    ) {
        validarRegistro(email, senha01, senha02)

        withMappedFailure(Throwable::toAuthFailure) {
            client.auth.signUpWith(Email) {
                this.email = email
                this.password = senha01
            }
        }
    }

    override fun usuarioAtualId(): String? = client.auth.currentUserOrNull()?.id ?: ultimoUsuarioIdCache

    override fun tokenAcesso(): String? = client.auth.currentAccessTokenOrNull()

    override suspend fun aguardarSessaoAtiva(): String? {
        client.auth.awaitInitialization()
        val id = client.auth.currentUserOrNull()?.id ?: localDataSource?.obterUltimoUsuarioId()
        ultimoUsuarioIdCache = id
        return id
    }
}
