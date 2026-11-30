package br.ufrn.gerfin.app.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import br.ufrn.gerfin.app.data.TipoCategoriaDto
import br.ufrn.gerfin.app.domain.model.Categoria
import br.ufrn.gerfin.app.domain.model.TipoCategoria
import br.ufrn.gerfin.app.domain.model.Transacao
import br.ufrn.gerfin.app.localDataDirectory
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okio.Path.Companion.toPath

@Serializable
private data class TransacaoCacheDto(
    val id: String,
    val valor: String,
    val isReceita: Boolean,
    val data: String,
    val categoria: String,
    val formaPagamento: String,
    val observacoes: String,
    val isPago: Boolean = false,
)

@Serializable
private data class CategoriaCacheDto(
    val id: Int,
    val nome: String,
    val tipo: TipoCategoriaDto,
)

private fun Transacao.toCacheDto(): TransacaoCacheDto =
    TransacaoCacheDto(
        id = id,
        valor = valor,
        isReceita = isReceita,
        data = data,
        categoria = categoria,
        formaPagamento = formaPagamento,
        observacoes = observacoes,
        isPago = isPago,
    )

private fun TransacaoCacheDto.toDomain(): Transacao =
    Transacao(
        id = id,
        valor = valor,
        isReceita = isReceita,
        data = data,
        categoria = categoria,
        formaPagamento = formaPagamento,
        observacoes = observacoes,
        isPago = isPago,
    )

private fun Categoria.toCacheDto(): CategoriaCacheDto =
    CategoriaCacheDto(
        id = id,
        nome = nome,
        tipo =
            when (tipo) {
                TipoCategoria.RECEITA -> TipoCategoriaDto.RECEITA
                TipoCategoria.DESPESA -> TipoCategoriaDto.DESPESA
            },
    )

private fun CategoriaCacheDto.toDomain(): Categoria =
    Categoria(
        id = id,
        nome = nome,
        tipo =
            when (tipo) {
                TipoCategoriaDto.RECEITA -> TipoCategoria.RECEITA
                TipoCategoriaDto.DESPESA -> TipoCategoria.DESPESA
            },
    )

interface LancamentoLocalDataSource {
    suspend fun salvarLancamentos(
        usuarioId: String,
        transacoes: List<Transacao>,
    )

    suspend fun obterLancamentos(usuarioId: String): List<Transacao>?

    suspend fun salvarCategorias(categorias: List<Categoria>)

    suspend fun obterCategorias(): List<Categoria>?

    suspend fun salvarUltimoUsuarioId(usuarioId: String)

    suspend fun obterUltimoUsuarioId(): String?
}

private val cacheJson =
    Json {
        ignoreUnknownKeys = true
    }

private const val DATASTORE_FILE_NAME = "gerfin_cache.preferences_pb"

fun createGerfinDataStore(directoryPath: String): DataStore<Preferences> {
    val separador = if (directoryPath.endsWith("/") || directoryPath.endsWith("\\")) "" else "/"
    val fullPath = "$directoryPath$separador$DATASTORE_FILE_NAME"
    return PreferenceDataStoreFactory.createWithPath(
        produceFile = { fullPath.toPath() },
    )
}

internal val sharedGerfinDataStore: DataStore<Preferences> by lazy {
    createGerfinDataStore(localDataDirectory())
}

class DataStoreLancamentoLocalDataSource(
    private val dataStore: DataStore<Preferences> = sharedGerfinDataStore,
) : LancamentoLocalDataSource {
    private val categoriasKey = stringPreferencesKey("categorias_cache")
    private val ultimoUsuarioKey = stringPreferencesKey("ultimo_usuario_id")

    private fun lancamentosKey(usuarioId: String) = stringPreferencesKey("lancamentos_$usuarioId")

    override suspend fun salvarLancamentos(
        usuarioId: String,
        transacoes: List<Transacao>,
    ) {
        val encoded = cacheJson.encodeToString(transacoes.map { it.toCacheDto() })
        dataStore.edit { prefs ->
            prefs[lancamentosKey(usuarioId)] = encoded
            prefs[ultimoUsuarioKey] = usuarioId
        }
    }

    override suspend fun obterLancamentos(usuarioId: String): List<Transacao>? {
        val raw = dataStore.data.first()[lancamentosKey(usuarioId)] ?: return null
        return runCatching {
            cacheJson.decodeFromString<List<TransacaoCacheDto>>(raw).map { it.toDomain() }
        }.getOrNull()
    }

    override suspend fun salvarCategorias(categorias: List<Categoria>) {
        val encoded = cacheJson.encodeToString(categorias.map { it.toCacheDto() })
        dataStore.edit { prefs ->
            prefs[categoriasKey] = encoded
        }
    }

    override suspend fun obterCategorias(): List<Categoria>? {
        val raw = dataStore.data.first()[categoriasKey] ?: return null
        return runCatching {
            cacheJson.decodeFromString<List<CategoriaCacheDto>>(raw).map { it.toDomain() }
        }.getOrNull()
    }

    override suspend fun salvarUltimoUsuarioId(usuarioId: String) {
        dataStore.edit { prefs ->
            prefs[ultimoUsuarioKey] = usuarioId
        }
    }

    override suspend fun obterUltimoUsuarioId(): String? = dataStore.data.first()[ultimoUsuarioKey]
}
