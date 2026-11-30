# Registro de uso de IA

## Sprint 1 — sessões de 14 a 16/10/2026

Ferramenta: Codex (OpenAI). Integrante participante da conversa: Joab Urbano de Araujo.

### Apoio ao aprendizado

A IA explicou componentes Compose, estado com remember, callbacks de botões, navegação tipada, posicionamento com Box e Column e o uso do tema do sistema. Também explicou autenticação com Supabase, gerenciamento de sessão e o diagnóstico do erro de e-mail não confirmado. O integrante implementou manualmente as etapas de aprendizado; a IA forneceu exemplos.

### Alterações executadas pela IA

- Resolução do conflito entre autenticação e os temas claro/escuro em App.kt, integrando origin/master à branch de login (commit ee7b808).
- Correções de formatação em AuthRepository.kt, CadastroException.kt, LoginScreen.kt e RegisterScreen.kt para atender ao ktlint (commit 2d3158f).
- Preparação da documentação de entrega da Sprint 1, README e deste registro.

## Sprint 2 — sessões de 25 a 30/11/2026

Ferramenta: Antigravity (Google DeepMind / Gemini). Integrante participante da conversa: Tiego Rafael Belo da Rocha.

### Apoio ao aprendizado

A IA auxiliou no planejamento da Sprint 2 frente à rubrica da disciplina, na revisão técnica dos Pull Requests (#27, #32 e #33) e no tratamento de falhas de rede com Ktor/Supabase.

### Alterações executadas pela IA

- Finalização de pendências da T5/T6 nos PRs #32 e #33: remoção de `desktopApp/bin/`, permissão `INTERNET` no `AndroidManifest.xml`, `AuthFailure` no fluxo de autenticação, correção do `AppContainer.kt` com `KtorLancamentoRepository` e token JWT, e correção de condição de corrida que duplicava chaves na `LazyColumn` ao salvar lançamentos (commits `7afa0fe` e `e57ee15`).
- Elaboração de `docs/arquitetura.md` 
- Atualização do `README.md` para a entrega final 
- Atualização deste registro.