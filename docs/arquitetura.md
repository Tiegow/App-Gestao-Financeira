# Arquitetura do GestFin

Este documento descreve a organização arquitetural do aplicativo **GestFin** (Kotlin Multiplatform + Compose Multiplatform), o caminho dos dados do backend até a tela e as justificativas para gerenciamento de estado, injeção de dependências e persistência local.

---

## 1. Camadas do Projeto

O código compartilhado em `shared/src/commonMain/kotlin/br/ufrn/gerfin/app/` segue uma **Arquitetura em Camadas** com **Inversão de Dependência (DIP)**: `presentation` e `data` dependem de `domain`, e `domain` não importa bibliotecas de UI, rede, serialização nem persistência.

```text
+-------------------------------------------------------------------+
|  App.kt (NavHost + GestFinTheme)  <--->  di/AppContainer.kt       |
+-------------------------------------------------------------------+
                 |                                      |
                 v                                      v
+-----------------------------------+   +---------------------------+
| presentation/                     |   | data/                     |
| - screens/ e components/          |   | - KtorLancamentoRepository|
| - state/ (UiState selados)        |   | - SupabaseAuthRepository  |
| - viewmodel/ (Auth, Lancamentos)  |   | - DTOs e Mappers          |
| - navigation/ e theme/            |   | - local/ (DataStore)      |
+-----------------------------------+   +---------------------------+
                 |                                      |
                 +------------------+-------------------+
                                    v
             +---------------------------------------------+
             | domain/ (Kotlin puro)                       |
             | - model/ (Transacao, Categoria, Enums)      |
             | - repository/ (interfaces dos repositórios) |
             | - validation/ e error/ (falhas nomeadas)    |
             +---------------------------------------------+
```

### Responsabilidade de cada pacote

| Pacote | Responsabilidade | Regra de dependência |
|---|---|---|
| `domain/` | Entidades (`Transacao`, `Categoria`, `ResultadoLancamentos`), validações (`validarLogin`, `validarRegistro`), falhas nomeadas (`LancamentoFailure`, `AuthFailure`, `CadastroException`) e interfaces de repositório (`LancamentoRepository`, `AuthRepository`). | **Kotlin puro.** Sem imports de Compose, Ktor, Supabase, DataStore, Okio ou `kotlinx.serialization`. |
| `data/` | Acesso remoto ao Supabase via **Ktor Client** (`KtorLancamentoRepository`, `KtorClientProvider`), autenticação (`SupabaseAuthRepository`), DTOs `@Serializable`, mapeadores (`TransacaoMapper`, `LancamentoFailureMapper`) e cache local (`local/DataStoreLancamentoLocalDataSource`). | Depende de `domain` e infraestrutura. DTOs nunca vazam para fora de `data/`. |
| `presentation/` | Telas `@Composable` (`LoginScreen`, `RegisterScreen`, `DashboardScreen`, `NovaTransacaoScreen`, `RelatorioAnualScreen`), componentes, rotas tipadas, tema claro/escuro, `UiState`s e `ViewModel`s. | Depende apenas de `domain` e Compose/Lifecycle. Telas recebem estado e disparam eventos. |
| `di/` | Montagem única das dependências em `AppContainer` / `DefaultAppContainer`, injetando repositórios e fonte local nos `ViewModel`s pelo construtor. | Liga as camadas num único ponto e facilita substituição por dublês em `AppContainerTest`. |
| `Platform.kt` (`expect`/`actual`) | Fornece `backendBaseUrl()`, `backendApiKey()` e `localDataDirectory()` específicos de Android, Desktop (JVM) e iOS. | Isola detalhes de sistema operacional das regras compartilhadas. |

---

## 2. Caminho de um Dado do Backend até a Tela

Fluxo principal ao abrir a `DashboardScreen` (ou clicar em **Atualizar**):

1. **Disparo na UI:** `App.kt` aciona `LancamentosViewModel.carregarSeNecessario(usuarioId)` (ou `listarLancamentos(usuarioId)`), que emite `LancamentosUiState.Carregando` no `StateFlow`.
2. **Requisição HTTP (Ktor Client):** `KtorLancamentoRepository` consulta `GET /rest/v1/categorias` e `GET /rest/v1/Lancamentos` usando o `HttpClient` de `KtorClientProvider`, configurado com `expectSuccess = true` (4xx/5xx viram exceção) e `Json { ignoreUnknownKeys = true }` (campos novos no JSON não quebram o app).
3. **Mapeamento e Cache Local:** os DTOs (`CategoriaDto`, `LancamentoDto`) são convertidos para modelos de domínio (`Categoria`, `Transacao`) por `TransacaoMapper`. Em caso de sucesso, `DataStoreLancamentoLocalDataSource` grava os lançamentos e categorias no aparelho e o repositório retorna `ResultadoLancamentos(transacoes, isDesatualizado = false)`.
4. **Cálculo no ViewModel:** `LancamentosViewModel` filtra as transações pelo mês/ano selecionados, consolida o resumo mensal e o relatório anual dos 12 meses e publica o novo estado imutável (`Sucesso` ou `Vazio`).
5. **Renderização na Tela:** `DashboardScreen` e `RelatorioAnualScreen` observam o `StateFlow` via `collectAsStateWithLifecycle()` e renderizam o estado com um `when` exaustivo (sem `else`).

### Tratamento de falhas e modo offline

* **Sem conexão (`IOException` / `HttpRequestTimeoutException` → `LancamentoFailure.SemConexao`):**
  * Se existir cache salvo no `DataStore` para o usuário, `KtorLancamentoRepository` devolve `ResultadoLancamentos(cache, isDesatualizado = true)`. A tela exibe os últimos dados salvos junto com o banner `AvisoDadosDesatualizados` e o botão **Atualizar**.
  * Se não houver nada salvo localmente, a falha é propagada e a tela exibe o estado `Erro` (`TipoFalhaLancamentos.CONEXAO`) com mensagem específica e botão **Tentar de novo**.
* **Resposta inválida (HTTP 4xx/5xx ou erro de serialização → `LancamentoFailure.RespostaInvalida`):**
  * A tela exibe o estado `Erro` (`TipoFalhaLancamentos.RESPOSTA_INVALIDA`) com mensagem distinta da falha de conexão.
* **Erro ao salvar novo lançamento:**
  * Os lançamentos já carregados na `DashboardScreen` são preservados e o usuário recebe um aviso via `SnackbarHost` (`avisoOperacao`).

---

## 3. Justificativa do Gerenciamento de Estado

Adotamos **MVVM com Fluxo Unidirecional de Dados (UDF)** usando **`ViewModel` multiplataforma**, **`StateFlow`** e **interfaces seladas (`sealed interface`)**:

* **Estado fora dos `@Composable`:** regras de negócio, filtros de período, cálculos de saldo e chamadas assíncronas ficam em `LancamentosViewModel` e `AuthViewModel`, com `MutableStateFlow` privado e `StateFlow` público imutável.
* **Segurança em compilação:** `LancamentosUiState` e `RelatorioAnualUiState` modelam explicitamente `Carregando`, `Vazio`, `Sucesso` e `Erro`. Como o `when` nas telas não tem `else`, o compilador garante que nenhum estado seja esquecido.
* **Injeção de dependências manual (`AppContainer`):** evita dependências extras de reflexão/DI mantendo a construção centralizada e permitindo injetar dublês (`FakeLancamentoRepository`, `FakeAuthRepository`) diretamente pelo construtor.
* **Testabilidade rápida:** permite testar todas as transições de estado e falhas sem rede usando `kotlinx-coroutines-test` (`StandardTestDispatcher`) e **Turbine**.

---

## 4. Justificativa da Persistência Local

Para a persistência local (**T7**), escolhemos **AndroidX DataStore Preferences multiplataforma** (`androidx.datastore:datastore-preferences-core`), persistindo os dados serializados em JSON (`kotlinx.serialization`) na pasta nativa de cada plataforma via `expect`/`actual`:

* **Android:** `context.filesDir` (inicializado em `MainActivity.onCreate` via `initLocalStorage(applicationContext)`).
* **Desktop (JVM):** `~/.gerfin/gerfin_cache.preferences_pb`.
* **iOS:** `NSDocumentDirectory`.

### Por que DataStore em vez de Room ou SQLDelight?
* **Adequado ao escopo do MVP:** o objetivo é guardar o último snapshot de lançamentos, categorias e usuário ativo para que o app abra e funcione em consulta offline sem crash.
* **Simplicidade multiplataforma:** `datastore-preferences-core` roda de forma uniforme em Android, JVM e iOS com escrita atômica e suporte nativo a corrotinas/Flow, sem a complexidade de KSP/Room ou arquivos `.sq` e migrações do SQLDelight.
* **Desacoplamento:** o DataStore fica encapsulado atrás de `LancamentoLocalDataSource` em `data/local/`, usando DTOs de cache próprios (`TransacaoCacheDto`, `CategoriaCacheDto`). Se o app evoluir para consultas SQL complexas offline, a implementação pode ser trocada sem alterar `domain` nem `presentation`.
