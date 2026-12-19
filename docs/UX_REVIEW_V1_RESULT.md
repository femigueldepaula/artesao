# Revisão de UX/UI — Novas Telas da **v1.0.0** & Checklist **v1.0.1** (Artesão)

> **Referências analisadas:** `docs/UX_REVIEW_V1.md` e capturas reais (`07a_login.png`, `07b_cadastro.png`, `08_config_backup.png`, `08b_config_backup_inferior.png`, `05_seletor_cliente.png`, `05b_novo_cliente_inline.png`, `06_seletor_produtos.png` e `06b_personalizar_preco.png`).
> **Status atual:** **Aprovado e concluído para release `v1.0.1`** — todas as melhorias P0, P1 e P2 foram implementadas e validadas visualmente no emulador (`Artesao_Pixel`).
> **Tema:** Ameixa & Rosé (`Fraunces` + `Plus Jakarta Sans`).
> **Objetivo:** Polimentos cirúrgicos de layout, microcopy não-técnica e prevenção de fricção antes dos primeiros testes reais com a artesã (`v1.0.1`).

---

## 1. Diagnóstico Objetivo por Tela Nova

### 1.1 Autenticação (`07a_login.png` e `07b_cadastro.png`)
- **Pontos fortes:** Excelente consistência com o tema Ameixa & Rosé, logo e ícone com personalidade artesanal, ótima hierarquia e contraste no card principal.
- **Oportunidades de melhoria:**
  1. **Jargão técnico no banner inferior:** `"Banco local offline com backup completo automático..."` soa técnico demais para a persona.
  2. **`Confirmar senha *` sem ícone de visibilidade** (`07b_cadastro.png`): `Senha *` tem ícone de olho, mas a confirmação não, aumentando erros de digitação.
  3. **Recuperação de senha local** (`07a_login.png`): Falta um atalho `"Esqueci minha senha"` com fluxo local seguro para evitar que a artesã fique bloqueada fora do próprio app offline.

### 1.2 Backup e Conta (`08_config_backup.png` e `08b_config_backup_inferior.png`)
- **Pontos fortes:** Card degradê `Backup automático` (`Ativo` + resumo de registros + data/hora) transmite confiança imediata; agrupamento lógico de perfil, Drive, e-mail e restauração.
- **Oportunidades de melhoria:**
  1. **Quebra de linha em 2 botões** (`08b_config_backup_inferior.png`):
     - `Salvar e-mail` quebra em 2 linhas e fica mais alto que `Enviar agora`.
     - `Importar backup (.json) do Drive ou aparelho` quebra em 2 linhas e estica a pílula.
  2. **Vocabulário técnico excessivo:** Termos como `"todas as tabelas"`, `"arquivo artesao_backup_completo.json a cada alteração no banco"`, `"cópia completa (.json) do seu banco de dados"` e `"Últimos snapshots automáticos"` afastam usuárias não-técnicas.
  3. **Cor semântica do selo `Não conectado`** (`08_config_backup.png`): Usa lilás (`primaryContainer`), que no restante do app indica estado ativo/selecionado.
  4. **Segurança emocional ao tocar em `Sair`:** Confirmar diálogo tranquilizador deixando claro que os dados continuam salvos no aparelho.

### 1.3 Seletor de Cliente e Novo Cliente Inline (`05_seletor_cliente.png` e `05b_novo_cliente_inline.png`)
- **Pontos fortes:** Busca rápida, avatares alternando lilás/rosé e fluxo inline que preserva o rascunho do pedido.
- **Oportunidades de melhoria:**
  1. **Espaço vazio excessivo em `05b_novo_cliente_inline.png`:** A altura fixa `0.80f` deixa ~40% de área branca vazia com apenas 3 campos.
  2. **Risco de quebra em fontes maiores:** `"Salvar e selecionar"` pode quebrar em 2 linhas quando o Android estiver com `fontScale >= 1.15`.
  3. **Saídas redundantes:** `←`, `X` e `Cancelar` convivem juntas; renomear `Cancelar` para `Voltar` clarifica o retorno à lista de clientes.

### 1.4 Seletor de Produtos e Personalizar Preço (`06_seletor_produtos.png` e `06b_personalizar_preco.png`)
- **Pontos fortes:** `06_seletor_produtos.png` está pronto para produção (busca, categorias, steppers proporcionais e rodapé fixo). `06b_personalizar_preco.png` exibe claramente o produto e o preço padrão do catálogo.
- **Oportunidades de melhoria:**
  1. **`R$` dentro do texto editável** (`06b_personalizar_preco.png`): Deve virar `prefix = { Text("R$ ") }` mantendo apenas o valor numérico (`250,00`) editável.
  2. **Microcopy tranquilizadora:** Explicar em 1 linha que a alteração afeta apenas o pedido atual (o catálogo não muda).
  3. **Layout do "Restaurar preço padrão":** Exibir em linha própria acima de `Cancelar` / `Aplicar` quando o preço estiver personalizado, evitando 3 botões apertados na mesma linha.

---

## 2. Checklist Priorizado de Implementação — **v1.0.1** (Concluído)

### P0 — Correções de Layout e Botões (Quebras e Altura de Modal)
- [x] **1. Botões de 1 linha na tela `Backup e Conta` (`08b_config_backup_inferior.png`):**
  - Card **Backup por E-mail**: trocar `Salvar e-mail` por `Salvar` (`maxLines = 1`, `softWrap = false`, `weight(0.85f)`) ao lado de `Enviar agora` (`maxLines = 1`, `weight(1.15f)`), com mesma altura.
  - Card **Restaurar dados**: trocar `Importar backup (.json) do Drive ou aparelho` por `Importar arquivo de backup` (`maxLines = 1`), movendo `"Escolha um arquivo .json salvo no Google Drive ou no celular."` para texto auxiliar discreto acima do botão.
- [x] **2. Altura proporcional do modal `Novo Cliente` inline (`05b_novo_cliente_inline.png`):**
  - Remover `fillMaxHeight(0.80f)` no modo cadastro inline e usar `wrapContentHeight()` + `heightIn(max = 580.dp)` + `animateContentSize()` + `imePadding()`.
  - Ajustar os botões inferiores para `Voltar` (`weight(0.85f)`) e `Salvar e selecionar` ou `Cadastrar` (`weight(1.35f)`), ambos com `maxLines = 1`.
- [x] **3. Input de preço em `Personalizar preço` (`06b_personalizar_preco.png`):**
  - Usar `prefix = { Text("R$ ") }` no `OutlinedTextField`, deixando apenas o número (`250,00`) no valor editável (`KeyboardType.Decimal`).
  - Adicionar texto auxiliar: `"Altera o preço apenas neste pedido (o catálogo não muda)."`
  - Quando o preço diferir do catálogo, exibir `"Restaurar preço padrão"` em linha própria acima de `Cancelar` / `Aplicar`.

### P1 — Humanização da Linguagem (Microcopy Não-Técnica)
- [x] **4. Simplificar textos técnicos em Login, Cadastro e Backup:**
  - **Banner Login/Cadastro (`07a` / `07b`):** `"Funciona mesmo sem internet. Seus pedidos ficam salvos no aparelho com cópia para Drive ou e-mail."`
  - **Card `Backup automático` (`08`):** substituir `"todas as tabelas"` por `"seus clientes, produtos e pedidos"`.
  - **Card `Google Drive / Pasta` (`08`):** `"Escolha uma pasta do Google Drive (ou do celular) para salvar automaticamente uma cópia atualizada sempre que você fizer uma alteração."` e botão secundário `"Compartilhar cópia agora"` (ou `"Enviar cópia pelo WhatsApp / Drive"`).
  - **Card `Backup por E-mail` (`08b`):** substituir `"cópia completa (.json) do seu banco de dados"` por `"cópia de segurança dos seus dados"`.
  - **Lista de restauração (`08b`):** substituir `"Últimos snapshots automáticos (N)"` por `"Cópias salvas no aparelho (N)"`.
- [x] **5. Contraste semântico do selo `Não conectado` (`08_config_backup.png`):**
  - Aplicar tom neutro (`surfaceVariant` / `onSurfaceVariant`) ou pêssego suave (`#FFE8DF` / `#A84426`) para `Não conectado`, mantendo verde-água (`#E0F5EE` / `#176951`) para `Conectado` / `Ativo`.

### P2 — Segurança e Prevenção de Fricção na Autenticação
- [x] **6. Refinar Cadastro, Login e Sair:**
  - Adicionar ícone de visibilidade (olho) também no campo `Confirmar senha *` e texto auxiliar de tamanho mínimo da senha em `Criar conta` (`07b`).
  - Adicionar link discreto `"Esqueci minha senha"` em `Entrar` (`07a`) com fluxo local simples de redefinição (validando o e-mail da conta local para definir nova senha, sem apagar dados).
  - Garantir diálogo de confirmação tranquilizador ao tocar em `Sair` (`08`): `"Seus clientes, produtos e pedidos continuam salvos neste aparelho. Deseja sair?"`.

---

## 3. Validação Visual Pós-Implementação (`v1.0.1`) — **Aprovada**

Todas as 6 capturas foram recapturadas no emulador (`Artesao_Pixel`), conferidas visualmente e aprovadas na revisão de UX (junto à verificação dos diálogos no código e no emulador):

- [x] `docs/ux-screenshots/07a_login.png` — atalho `"Esqueci minha senha"` alinhado sob o campo de senha (diálogo local de redefinição validado no emulador) e banner inferior humanizado.
- [x] `docs/ux-screenshots/07b_cadastro.png` — ícone de visibilidade independente nos dois campos de senha, texto auxiliar `"Use pelo menos 6 caracteres"` e banner inferior atualizado.
- [x] `docs/ux-screenshots/08_config_backup.png` — selo `Não conectado` em pêssego suave (`#FFE8DF` / `#A84426`), microcopy não-técnica e botão `"Compartilhar cópia agora"`.
- [x] `docs/ux-screenshots/08b_config_backup_inferior.png` — botões `Salvar` e `Enviar agora` em 1 linha com mesma altura, texto auxiliar + `Importar arquivo de backup` em 1 linha e `"Cópias salvas no aparelho (1)"`.
- [x] `docs/ux-screenshots/05b_novo_cliente_inline.png` — altura compacta ajustada ao conteúdo (sem espaço vazio excessivo) e botões `Voltar` / `Salvar e selecionar` em 1 linha.
- [x] `docs/ux-screenshots/06b_personalizar_preco.png` — prefixo `R$` separado visualmente do valor numérico, rótulo limpo, texto auxiliar `"Altera o preço apenas neste pedido (o catálogo não muda)."` e `"Restaurar preço padrão"` isolado em linha própria.
- [x] **Diálogos validados no emulador e no código:** confirmação tranquilizadora ao tocar em `Sair` e fluxo local de `Redefinir senha` (com pré-preenchimento de e-mail, olhos de visibilidade e mensagem de sucesso em verde-água).

### Backlog futuro (não bloqueante para `v1.0.1`)
- No diálogo local `Redefinir senha`, avaliar encurtar o botão `"Salvar nova senha"` para `"Salvar senha"` caso usuárias utilizem escala de fonte ampliada no Android (`fontScale >= 1.15`).
