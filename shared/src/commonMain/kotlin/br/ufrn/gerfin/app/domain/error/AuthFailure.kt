package br.ufrn.gerfin.app.domain.error

sealed class AuthFailure(
    message: String,
    cause: Throwable,
) : Exception(message, cause) {
    class SemConexao(
        cause: Throwable,
    ) : AuthFailure("Sem conexão. Verifique sua internet e tente novamente.", cause)

    class CredenciaisInvalidas(
        cause: Throwable,
    ) : AuthFailure("E-mail ou senha inválidos.", cause)

    class RespostaInvalida(
        cause: Throwable,
    ) : AuthFailure("O servidor retornou uma resposta inválida. Tente novamente.", cause)
}
