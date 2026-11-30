package br.ufrn.gerfin.app.presentation.screens

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import br.ufrn.gerfin.app.fixtures.transacaoFake
import br.ufrn.gerfin.app.presentation.components.LancamentosContent
import br.ufrn.gerfin.app.presentation.state.LancamentosUiState
import br.ufrn.gerfin.app.presentation.theme.GestFinTheme
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DashboardScreenTest {
    @Test
    fun `exibe mensagem quando lista esta vazia`() =
        runComposeUiTest {
            setContent {
                LancamentosContent(
                    state = LancamentosUiState.Vazio,
                    onTentarNovamente = {},
                )
            }

            onNodeWithText("Nenhum lançamento encontrado")
                .assertIsDisplayed()
        }

    @Test
    fun `exibe erro e permite tentar novamente`() =
        runComposeUiTest {
            var tentouNovamente = false

            setContent {
                LancamentosContent(
                    state =
                        LancamentosUiState.Erro(
                            "Não foi possível carregar os lançamentos.",
                        ),
                    onTentarNovamente = {
                        tentouNovamente = true
                    },
                )
            }

            onNodeWithText("Não foi possível carregar os lançamentos.")
                .assertIsDisplayed()

            onNodeWithText("Tentar novamente").performClick()
            waitForIdle()

            assertTrue(tentouNovamente)
        }

    @Test
    fun `exibe aviso de dados desatualizados e permite atualizar`() =
        runComposeUiTest {
            var clicouAtualizar = false

            setContent {
                GestFinTheme {
                    DashboardScreen(
                        uiState =
                            LancamentosUiState.Sucesso(
                                transacoes = listOf(transacaoFake()),
                                isDesatualizado = true,
                            ),
                        mesAtualNome = "Outubro 2026",
                        onMesAnterior = {},
                        onProximoMes = {},
                        onTentarNovamente = { clicouAtualizar = true },
                        onNovaTransacao = {},
                        isDadosDesatualizados = true,
                    )
                }
            }

            onNodeWithText("Sem conexão. Exibindo dados salvos que podem estar desatualizados.")
                .assertIsDisplayed()

            onNodeWithText("Atualizar").performClick()
            waitForIdle()

            assertTrue(clicouAtualizar)
        }
}
