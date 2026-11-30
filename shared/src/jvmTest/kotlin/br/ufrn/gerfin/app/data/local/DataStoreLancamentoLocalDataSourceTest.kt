package br.ufrn.gerfin.app.data.local

import br.ufrn.gerfin.app.domain.model.Categoria
import br.ufrn.gerfin.app.domain.model.TipoCategoria
import br.ufrn.gerfin.app.fixtures.transacaoFake
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class DataStoreLancamentoLocalDataSourceTest {
    @Test
    fun `persiste lancamentos categorias e usuario no DataStore em disco`() =
        runTest {
            val tempDir = Files.createTempDirectory("gerfin-datastore-test").toFile()
            try {
                val dataStore = createGerfinDataStore(tempDir.absolutePath)
                val localDataSource = DataStoreLancamentoLocalDataSource(dataStore)

                assertNull(localDataSource.obterLancamentos("user-1"))

                val transacoes = listOf(transacaoFake(id = "42", valor = "150,00", isReceita = true))
                val categorias = listOf(Categoria(id = 1, nome = "Salário", tipo = TipoCategoria.RECEITA))

                localDataSource.salvarLancamentos("user-1", transacoes)
                localDataSource.salvarCategorias(categorias)

                val lidas = localDataSource.obterLancamentos("user-1")
                assertNotNull(lidas)
                assertEquals(transacoes, lidas)
                assertEquals(categorias, localDataSource.obterCategorias())
                assertEquals("user-1", localDataSource.obterUltimoUsuarioId())
            } finally {
                tempDir.deleteRecursively()
            }
        }
}
