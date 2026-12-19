# Proposta de Melhoria de UX/UI & Plano de Implementação — Aplicativo **Artesão**

> **Referências:** `docs/UX_BRIEFING.md`, capturas atuais (`docs/ux-screenshots/01_pedidos.png` a `08b_config_backup_inferior.png`), conceito visual aprovado (`docs/ux-concepts/opcao2_atelie_ameixa_rose.jpg`) e revisão da v1 (`docs/UX_REVIEW_V1_RESULT.md`).
> **Público-alvo:** Artesã independente usando Android (Jetpack Compose + Material Design 3, 100% offline com Room v4).
> **Status atual:** **Fases 1, 2, 3, 4 e polimentos UX da `v1.0.1` concluídos e aprovados** — pronto para testes reais com a artesã.

---

## 1. Resumo das Etapas

| Fase | Escopo | Status |
|---|---|---|
| **Fase 1** | Quick Wins: rodapé fixo no modal, contraste dos cards, busca em 1 linha, pluralização, máscara de telefone e menu `⋮` | **Concluída** |
| **Fase 2** | Produtividade no ateliê: novo card de pedido, WhatsApp com resumo, busca/ordenação por entrega, contadores nos filtros, `SnackbarHost`, avatares com iniciais e filtros de categoria | **Concluída** |
| **Fase 3** | Polimentos + Escalabilidade + Tipografia: stepper leve (`36.dp` em alvo `48.dp`), atalho WhatsApp em Clientes, FAB retrátil, `SeletorClienteDialog` (com `+ Novo cliente` inline), `SeletorProdutosDialog` (busca, categoria e `- / +`), atalhos de data, edição pontual de preço unitário e fontes offline `Fraunces` + `Plus Jakarta Sans` (`tnum`) | **Concluída** |
| **Fase 4** | Aplicação do Novo Tema Visual "Ameixa & Rosé" (Light + Dark + Template Boutique em todas as telas e diálogos) | **Concluída** |
| **v1.0.0** | Fluxos de Autenticação (Login/Cadastro local) e Backup Automático (snapshots locais, Google Drive SAF, E-mail e Restauração `.json`) | **Concluída** |
| **v1.0.1** | Polimentos UX pós-revisão (`docs/UX_REVIEW_V1_RESULT.md`): botões em 1 linha, altura do modal Novo Cliente inline, prefixo `R$` em Personalizar preço, microcopy humanizada, selo `Não conectado` em pêssego, olho em `Confirmar senha`, `Esqueci minha senha` local e confirmação ao sair | **Concluída e Aprovada** |

---

## 2. Design System Aprovado — Tema **Ameixa & Rosé** (Material 3 / Compose)

> **Referência visual obrigatória:** `docs/ux-concepts/opcao2_atelie_ameixa_rose.jpg`
> **Tipografia mantida:** Manter intactas as fontes offline já implementadas (`Fraunces` + `Plus Jakarta Sans` com `tnum`) — elas harmonizam perfeitamente com a estética boutique da paleta Ameixa & Rosé.

### 2.1 Tokens de Cor (`Theme.kt`)

| Token Material 3 | Light (HEX) | Dark (HEX) | Papel principal na UI |
|---|---|---|---|
| `primary` | `#6E3B8E` | `#DABBF2` | Logo `Artesão`, FAB (`+ Novo Pedido` / `+`), botão primário, valores de destaque |
| `onPrimary` | `#FFFFFF` | `#3D1654` | Texto/ícone sobre `primary` |
| `primaryContainer` | `#EFE5F9` | `#552872` | Chip ativo, indicador ativo da `NavigationBar`, item selecionado no `SeletorClienteDialog`, avatares |
| `onPrimaryContainer` | `#3F1B57` | `#F2E5FC` | Texto/ícone sobre `primaryContainer` |
| `secondary` | `#B03A5B` | `#F5B2C2` | Acento rosé framboesa |
| `onSecondary` | `#FFFFFF` | `#591429` | Texto sobre `secondary` |
| `secondaryContainer` | `#FCE8EC` | `#7B243E` | Pílulas de quantidade (`1x`, `2x`), badges de categoria em Produtos |
| `onSecondaryContainer` | `#7A203B` | `#FFD9E2` | Texto sobre `secondaryContainer` |
| `tertiary` | `#176951` | `#8ADAC0` | Ações de WhatsApp, ícone de mensagem em Clientes e destaque positivo |
| `onTertiary` | `#FFFFFF` | `#083D2D` | Texto sobre `tertiary` |
| `tertiaryContainer` | `#E0F5EE` | `#125440` | Fundo do botão `WhatsApp`, ícone de produtos, botão `+ Novo cliente`, stepper `+` e item selecionado no `SeletorProdutosDialog` |
| `onTertiaryContainer` | `#0E4D3B` | `#C7F2E4` | Texto/ícone sobre `tertiaryContainer` |
| `background` / `surface` | `#F8F6FB` | `#15111A` | Fundo principal (Porcelana suave / Ameixa noturna) |
| `onBackground` / `onSurface` | `#1E1824` | `#ECE6F2` | Texto principal |
| `surfaceVariant` | `#EFEAF5` | `#2A2233` | Superfície secundária sutil |
| `onSurfaceVariant` | `#5B5266` | `#C7BDD2` | Subtítulos, labels e ícones secundários |
| `outline` | `#8A7E96` | `#9387A0` | Bordas de inputs |
| `outlineVariant` | `#E8E0F0` | `#382F44` | Borda `1.dp` dos cards, divisores e topo da `NavigationBar` |
| `surfaceContainerLowest` | `#FFFFFF` | `#100C14` | **Cards principais** e `NavigationBar` (no Light) |
| `surfaceContainerLow` | `#FAF8FD` | `#1D1724` | `ModalBottomSheet` (e `NavigationBar` no Dark) |
| `surfaceContainer` | `#F3EEF8` | `#221C2A` | `DropdownMenu` |
| `surfaceContainerHigh` | `#EFE8F6` | `#2C2436` | `Dialog` (`SeletorClienteDialog`, `SeletorProdutosDialog`, `DialogoEditarPrecoItem`, `DatePickerDialog`) |
| `surfaceContainerHighest` | `#E7DEF1` | `#362D42` | Sub-cards internos / botão `-` desabilitado |
| `error` | `#C62828` | `#F2B8B5` | Ações destrutivas e pedidos atrasados |
| `errorContainer` | `#FDE8E8` | `#8C1D18` | Fundo de alerta/atraso |
| `onErrorContainer` | `#8E1C1C` | `#F9DEDC` | Texto de alerta/atraso |

### 2.2 Cores Semânticas dos Status (Card + Modal)
Aplicar o mesmo par de cores tanto no selo clicável do card quanto no estado selecionado dos `FilterChip` no modal de edição:

| Status | Fundo Light (HEX) | Texto Light (HEX) |
|---|---|---|
| `Pendente` | `#FFE8DF` | `#A84426` |
| `Em preparação` | `#E3ECFF` | `#2652B8` |
| `Pronto` | `#E0F5EE` | `#176951` |
| `Entregue` | `#ECEAF0` | `#4B4554` |
| `Cancelado` | `#FDE8E8` | `#B91C1C` |

---

## 3. Especificação da Fase 4 — Concluída

> **Objetivo:** Trocar a paleta Terracota/Linho pelo tema aprovado **Ameixa & Rosé** (`docs/ux-concepts/opcao2_atelie_ameixa_rose.jpg`), preservando 100% das funcionalidades, diálogos e tipografia já implementados nas Fases 1, 2 e 3.

- [x] **4.1 Atualizar `Theme.kt` (Light + Dark) e cores semânticas dos status:**
  - Aplicar integralmente os tokens da Seção 2.1 e Seção 2.2.
  - Garantir zero cores hardcoded da paleta antiga (terracota `#A64B2A`, pêssego `#FFDBCF`, linho `#F7F2EC`, sálvia `#DFECCD`) espalhadas nos composables.
- [x] **4.2 Aplicar o Template Boutique em `PedidosScreen.kt`:**
  - **Card de Resumo:** Degradê horizontal suave lilás → rosé (`Brush.horizontalGradient(listOf(Color(0xFFF3EAF9), Color(0xFFFBEAF0)))` no Light; `listOf(Color(0xFF2A1F36), Color(0xFF36202B))` no Dark) com borda `1.dp` em `outlineVariant`, textos em `onPrimaryContainer` / `primary`.
  - **Cards de Pedido:** `containerColor = surfaceContainerLowest` (`#FFFFFF` no Light), `shape = RoundedCornerShape(18.dp)` e `BorderStroke(1.dp, outlineVariant)`.
  - **Pílulas de quantidade (`1x`, `2x`):** `secondaryContainer` (`#FCE8EC`) com texto `onSecondaryContainer` (`#7A203B`).
  - **Botão `WhatsApp`:** `tertiaryContainer` (`#E0F5EE`) com texto/ícone `onTertiaryContainer` (`#0E4D3B`), formato pill (`RoundedCornerShape(50)`).
  - **FAB (`+ Novo Pedido` / `+`):** `primary` (`#6E3B8E`) com conteúdo `onPrimary` (`#FFFFFF`).
- [x] **4.3 Atualizar `NavigationBar`:**
  - Fundo `surfaceContainerLowest` (`#FFFFFF` no Light / `surfaceContainerLow` `#1D1724` no Dark) com `HorizontalDivider(color = outlineVariant)` no topo, indicador ativo em `primaryContainer` (`#EFE5F9`) e ícone/label ativo em `primary` (`#6E3B8E`).
- [x] **4.4 Atualizar `ClientesScreen.kt` e `ProdutosScreen.kt`:**
  - **Cards:** `surfaceContainerLowest` + `RoundedCornerShape(18.dp)` + borda `outlineVariant`.
  - **Clientes:** Avatares com iniciais em `primaryContainer`/`primary` (ou alternando entre `primaryContainer` e `secondaryContainer`); ícone de telefone em `primary` ou `onSurfaceVariant`; atalho de WhatsApp em `tertiary` (`#176951`).
  - **Produtos:** Badges de categoria em `secondaryContainer`/`onSecondaryContainer`; ícone do produto em `tertiaryContainer`/`onTertiaryContainer`; preço em `primary`.
- [x] **4.5 Atualizar Modal de Pedido e Diálogos (`PedidosSeletores.kt`):**
  - `ModalBottomSheet` em `surfaceContainerLow` (`#FAF8FD` no Light); botões `Salvar Alterações` / `Concluir` em `primary`; stepper `+` em `tertiaryContainer`/`onTertiaryContainer` e `-` desabilitado em `surfaceContainerHighest`; lápis do preço editável em `primary`.
  - `SeletorClienteDialog`: botão `+ Novo cliente` em `tertiaryContainer`/`onTertiaryContainer`; cliente selecionado com fundo `primaryContainer.copy(alpha = 0.65f)` e borda `primary`; avatar com iniciais em `primaryContainer`/`primary`.
  - `SeletorProdutosDialog`: chips de filtro com selecionado em `primaryContainer`/`onPrimaryContainer`; produto selecionado com fundo `tertiaryContainer.copy(alpha = 0.45f)` e borda `tertiary`; total do rodapé em `primary`.

---

## 4. Critérios de Aceite & Validação Visual Pós-Implementação

Ao concluir a **Fase 4**, validar testes unitários e recapturar no emulador:
- `docs/ux-screenshots/01_pedidos.png`
- `docs/ux-screenshots/01b_pedidos_fab_recolhido.png`
- `docs/ux-screenshots/02_editar_pedido_modal.png`
- `docs/ux-screenshots/03_clientes.png`
- `docs/ux-screenshots/04_produtos.png`
- `docs/ux-screenshots/05_seletor_cliente.png`
- `docs/ux-screenshots/06_seletor_produtos.png`

Checklist final:
1. Paleta **Ameixa & Rosé** consistente em todas as 7 capturas (zero resquício de terracota/bege/marrom).
2. Card de resumo com degradê lilás-rosé, cards brancos `18.dp`, pílulas `1x`/`2x` em rosé pastel e `WhatsApp` em verde-água.
3. Fontes `Fraunces` + `Plus Jakarta Sans` (`tnum`) e todos os fluxos das Fases 1–3 intactos.
