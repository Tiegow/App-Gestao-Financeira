package br.ufrn.gerfin.app.data

import br.ufrn.gerfin.app.domain.error.AuthFailure
import br.ufrn.gerfin.app.domain.error.LancamentoFailure
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.exceptions.SupabaseEncodingException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

private const val HTTP_CLIENT_ERROR_MIN = 400
private const val HTTP_SERVER_ERROR_MIN = 500

private fun Throwable.isSemConexao(): Boolean = this is HttpRequestTimeoutException || this is IOException

private fun Throwable.isRespostaInvalida(): Boolean =
    this is RestException ||
        this is ResponseException ||
        this is SerializationException ||
        this is SupabaseEncodingException

internal fun Throwable.toLancamentoFailure(): Throwable =
    when {
        isSemConexao() -> LancamentoFailure.SemConexao(this)
        isRespostaInvalida() -> LancamentoFailure.RespostaInvalida(this)
        else -> this
    }

internal fun Throwable.toAuthFailure(): Throwable =
    when {
        isSemConexao() -> AuthFailure.SemConexao(this)
        this is AuthRestException && statusCode in HTTP_CLIENT_ERROR_MIN until HTTP_SERVER_ERROR_MIN ->
            AuthFailure.CredenciaisInvalidas(this)
        isRespostaInvalida() -> AuthFailure.RespostaInvalida(this)
        else -> this
    }

internal suspend fun <T> withMappedFailure(
    mapper: (Throwable) -> Throwable,
    block: suspend () -> T,
): T =
    try {
        block()
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        throw mapper(exception)
    }
