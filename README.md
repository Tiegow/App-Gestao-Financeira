# GestFin — Gestão Financeira Pessoal

Aplicativo **Kotlin Multiplatform (KMP)** com **Compose Multiplatform** voltado para o controle financeiro pessoal (receitas, despesas, agendamentos futuros, relatório mensal, relatório anual e consulta offline). O alvo principal da entrega é **Android**, com suporte compartilhado para **Desktop (JVM)** e **iOS**.

---

## Documentação e Entregas

- **Arquitetura (Sprint 2):** [docs/arquitetura.md](docs/arquitetura.md)
- **Proposta do produto e equipe:** [docs/proposta.md](docs/proposta.md)
- **Registro da Sprint 1:** [docs/sprint-1.md](docs/sprint-1.md)
- **Registro de uso de IA:** [docs/uso-de-ia.md](docs/uso-de-ia.md)
- **Integração Contínua (CI):** [GitHub Actions](https://github.com/Tiegow/App-Gestao-Financeira/actions)
- **APK de Debug (Release):** [GitHub Releases](https://github.com/Tiegow/App-Gestao-Financeira/releases)

### Vídeos de Apresentação
- **Sprint 2 (Entrega Final):** [Assistir no YouTube](https://youtu.be/3rVTce_CdkQ)
- **Sprint 1:** [Assistir no YouTube](https://www.youtube.com/watch?v=aF9qTKWK3j4)

---

## Pré-requisitos

Para compilar e executar o projeto localmente em menos de 15 minutos:

- **JDK 17** (Temurin ou equivalente)
- **Git**
- **Android Studio** (com Android SDK API 36 instalado) — necessário apenas para rodar no emulador/dispositivo Android ou gerar o APK
- *(Opcional para iOS)* macOS com **Xcode**

---

## Configuração do Backend (Supabase)

O aplicativo consome o backend **Supabase** (Auth + PostgREST via **Ktor Client**). O projeto já vem apontado para a instância de desenvolvimento do grupo, então não é obrigatório criar outro banco para testar.

Caso queira apontar para outra instância do Supabase, atualize a URL e a chave pública (`anon`/`publishable key`) nos arquivos abaixo:

1. **Chamadas REST via Ktor Client (`expect`/`actual` por plataforma):**
   - Android: `shared/src/androidMain/kotlin/br/ufrn/gerfin/app/Platform.android.kt` (`backendBaseUrl` e `backendApiKey`)
   - Desktop (JVM): `shared/src/jvmMain/kotlin/br/ufrn/gerfin/app/Platform.jvm.kt` (`backendBaseUrl` e `backendApiKey`)
   - iOS: `shared/src/iosMain/kotlin/br/ufrn/gerfin/app/Platform.ios.kt` (`backendBaseUrl` e `backendApiKey`)
2. **Cliente de Autenticação (`Supabase Auth`):**
   - `shared/src/commonMain/kotlin/br/ufrn/gerfin/app/data/SupabaseProvider.kt` (`supabaseUrl` e `supabaseKey`)

---

## Como Rodar o Aplicativo

Clone o repositório e execute os comandos a partir da raiz do projeto:

```bash
git clone https://github.com/Tiegow/App-Gestao-Financeira.git
cd App-Gestao-Financeira
```

### Android (alvo principal)
- **Gerar o APK de debug:**
  ```bash
  ./gradlew :androidApp:assembleDebug
  ```
  O APK gerado fica em `androidApp/build/outputs/apk/debug/androidApp-debug.apk`.
- **Rodar no emulador ou celular:** abra o projeto no Android Studio e execute a configuração `androidApp` (ou instale via `adb install androidApp/build/outputs/apk/debug/androidApp-debug.apk`).

### Desktop (JVM)
- **Execução padrão:**
  ```bash
  ./gradlew :desktopApp:run
  ```
- **Com hot reload:**
  ```bash
  ./gradlew :desktopApp:hotRun --auto
  ```

### iOS
- Abra a pasta `iosApp/` no Xcode e execute o app no simulador.

*(No Windows PowerShell, substitua `./gradlew` por `.\gradlew`.)*

---

## Como Rodar os Testes e Verificações de Qualidade

A suíte automatizada inclui testes de **ViewModel** (com Turbine e dublês), testes de **repositório Ktor** (`FakeHttpClientEngine` + cache local), testes de **persistência com DataStore**, testes de **DI (`AppContainerTest`)** e testes de **interface/navegação (`runComposeUiTest`)**:

```bash
# Formatação e análise estática
./gradlew ktlintCheck detekt

# Suíte completa de testes (ViewModel, repositório, DataStore, UI e navegação) no alvo JVM/Desktop
./gradlew :shared:jvmTest
```

*(Em ambientes Linux headless como o GitHub Actions, instale antes as bibliotecas gráficas do Compose Desktop: `sudo apt-get install -y libgl1 libegl1 libfontconfig1 libxtst6`.)*

---

## Modo Offline (Persistência Local)

Os últimos lançamentos e categorias carregados são salvos localmente com **AndroidX DataStore Preferences** (`filesDir` no Android, `~/.gerfin` no Desktop e `NSDocumentDirectory` no iOS). Para testar:

1. Abra o app com internet, faça login e aguarde a Dashboard carregar.
2. Feche o aplicativo completamente.
3. Desative a rede (Modo Avião) e abra o aplicativo novamente: a sessão e os últimos dados salvos serão exibidos com o banner de aviso de dados desatualizados e o botão **Atualizar**.
