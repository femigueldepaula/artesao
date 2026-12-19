# Briefing de Produto & UX — Aplicativo Android **Artesão**

> **Objetivo deste documento:** apresentar o estado atual do aplicativo **Artesão** (telas reais, fluxos, arquitetura de informação, design system e modelo de dados) para revisão e evolução por um **especialista em UX / Product Design**.

---

## 1. Visão do Produto & Persona

- **Nome do aplicativo:** Artesão
- **Plataforma:** Android nativo (Kotlin + Jetpack Compose + Material Design 3, API 26+, 100% offline com banco local SQLite/Room)
- **Público-alvo / Persona principal:** Artesã independente que produz peças sob encomenda (ex.: toalhas bordadas, guirlandas, pingentes de Natal, itens decorativos) e gerencia encomendas no dia a dia pelo celular — muitas vezes atendendo clientes pelo WhatsApp enquanto trabalha no ateliê.
- **Principais tarefas (Jobs-to-be-Done):**
  1. Anotar rapidamente um novo pedido com um ou mais produtos enquanto conversa com a cliente.
  2. Consultar o que está **pendente / em preparação** e quais entregas estão mais próximas ou atrasadas.
  3. Atualizar o andamento de um pedido (`Pendente` → `Em preparação` → `Pronto` → `Entregue` ou `Cancelado`).
  4. Manter um cadastro simples de clientes e catálogo de peças com preços.

---

## 2. Capturas de Tela Atuais (App Real no Emulador)

As capturas estão salvas na pasta `docs/ux-screenshots/` (envie/anexe junto com este documento):

| # | Arquivo | O que mostra |
|---|---|---|
| 1 | `docs/ux-screenshots/01_pedidos.png` | Tela principal **Pedidos**: card de resumo financeiro/em aberto, filtros por status, lista de pedidos (incluindo pedido com múltiplos produtos e data prevista de entrega) e FAB `+ Novo Pedido`. |
| 2 | `docs/ux-screenshots/02_editar_pedido_modal.png` | Modal (`ModalBottomSheet`) de **Editar Pedido**: chips de status, dropdown de cliente, dropdown para adicionar produtos, cards de itens selecionados com stepper `-`/`+` e remover, campo de data prevista de entrega (abre `DatePickerDialog`), observações, barra de total e botões de ação. |
| 3 | `docs/ux-screenshots/03_clientes.png` | Tela **Clientes**: campo de busca, cards com nome, telefone, endereço (opcional) e ações de editar/excluir + FAB `+`. |
| 4 | `docs/ux-screenshots/04_produtos.png` | Tela **Produtos**: campo de busca, cards com nome, badge de categoria, preço em R$ e ações de editar/excluir + FAB `+`. |

---

## 3. Arquitetura de Informação e Fluxos

```mermaid
flowchart TD
    App["Artesão (Bottom Navigation Bar)"]
    App --> Pedidos["Aba 1: Pedidos (Home)"]
    App --> Clientes["Aba 2: Clientes"]
    App --> Produtos["Aba 3: Produtos"]

    Pedidos --> Resumo["Card Resumo: Em aberto + Total ativo"]
    Pedidos --> Filtros["Chips: Todos | Pendente | Em preparação | Pronto | Entregue | Cancelado"]
    Pedidos --> CardPedido["Card de Pedido"]
    CardPedido --> StatusMenu["Menu rápido de Status (tap no selo)"]
    CardPedido --> ModalPedido["Modal: Criar / Editar Pedido"]
    CardPedido --> ConfirmDelPedido["Diálogo: Confirmar Exclusão"]
    Pedidos --> FABPedido["FAB: + Novo Pedido"] --> ModalPedido

    ModalPedido --> SelectCliente["Dropdown Cliente (ou atalho p/ aba Clientes)"]
    ModalPedido --> SelectProduto["Dropdown Adicionar Produto (ou atalho p/ aba Produtos)"]
    ModalPedido --> ListaItens["Itens do Pedido (- / + / remover)"]
    ModalPedido --> DatePicker["Material 3 DatePickerDialog (Data prevista)"]

    Clientes --> BuscaCli["Campo de Busca"]
    Clientes --> ModalCli["Modal: Criar / Editar Cliente"]
    Clientes --> ConfirmDelCli["Diálogo: Confirmar Exclusão"]

    Produtos --> BuscaProd["Campo de Busca"]
    Produtos --> ModalProd["Modal: Criar / Editar Produto"]
    Produtos --> ConfirmDelProd["Diálogo: Confirmar Exclusão"]
```

---

## 4. Inventário Detalhado das Telas

### 4.1 Tela de Pedidos (`PedidosScreen.kt`) — Tela Inicial
- **Header (`TopAppBar`):** Título `Artesão` (cor primária) + subtítulo `Meus Pedidos`.
- **Card de Resumo:** Exibe à esquerda `Em aberto: X pedido(s)` (exclui `Entregue` e `Cancelado`) e à direita `Total ativo (X exibido(s)): R$ ...` (exclui `Cancelado`, exceto quando filtrado por `Cancelado`).
- **Barra de Filtros (`LazyRow` de `FilterChip`):** `Todos (N)`, `Pendente`, `Em preparação`, `Pronto`, `Entregue`, `Cancelado`.
- **Card de Pedido:**
  - Topo: Selo de status clicável (`Em preparação ▾` abre `DropdownMenu`), valor total, total de peças, botão Editar (lápis) e botão Excluir (lixeira).
  - Lista de itens: ícone + `Nx Nome do produto`, preço unitário (quando `N > 1`) e subtotal à direita.
  - Divisor horizontal.
  - Dados do cliente: nome, telefone e endereço (exibido apenas se preenchido).
  - Data prevista de entrega (quando preenchida): `Entrega prevista: dd/MM/aaaa`, destacando `(hoje)` em terracota ou `(atrasada)` em vermelho quando ainda em aberto.
  - Observações (quando preenchidas).
  - Rodapé: `Pedido em dd/MM/aaaa às HH:mm`.
- **Estado Vazio:** Ícone central, texto explicativo e CTA `Fazer pedido`.
- **FAB:** `ExtendedFloatingActionButton` com `+ Novo Pedido`.

### 4.2 Modal Criar / Editar Pedido (`FormularioPedidoContent`)
- Apresentado em `ModalBottomSheet` (rolável verticalmente).
- **Campos:**
  1. **Status do pedido** (exibido apenas no modo edição): `LazyRow` de `FilterChip` com os 5 status.
  2. **Cliente\*** (`ExposedDropdownMenuBox`): obrigatório. Se não houver clientes cadastrados, exibe cartão de aviso com atalho `Ir para Clientes`.
  3. **Adicionar produto ao pedido\*** (`ExposedDropdownMenuBox`): tocar em um produto adiciona na lista abaixo; tocar novamente no mesmo produto incrementa `+1`. Se não houver produtos, exibe atalho `Ir para Produtos`.
  4. **Itens selecionados:** Cards individuais com nome, preço unitário, stepper `-`/`+`, subtotal e botão `X` para remover.
  5. **Data prevista de entrega (opcional):** Campo somente leitura com ícone de calendário que abre `DatePickerDialog` Material 3 + botão `X` para limpar.
  6. **Observações (opcional):** Texto multilinha (2–3 linhas).
  7. **Barra de Valor Total:** Destaque em cor secundária mostrando total de peças e valor total em tempo real.
  8. **Ações:** `Cancelar` (OutlinedButton) e `Confirmar Pedido` / `Salvar Alterações` (Button).

### 4.3 Tela de Clientes (`ClientesScreen.kt`)
- **Header:** `Clientes` + contagem `N cadastrado(s)`.
- **Busca:** Filtra por nome, telefone ou endereço.
- **Card:** Avatar com ícone de pessoa, nome, telefone, endereço (se preenchido) e botões Editar / Excluir.
- **Modal Criar/Editar:** `Nome completo *`, `Telefone / WhatsApp *`, `Endereço (opcional)`.
- **Exclusão:** Alerta informando que pedidos vinculados ao cliente também serão removidos.

### 4.4 Tela de Produtos (`ProdutosScreen.kt`)
- **Header:** `Produtos` + contagem `N item(ns) no catálogo`.
- **Busca:** Filtra por nome, categoria ou descrição.
- **Card:** Ícone, nome, badge de categoria (se preenchida), preço unitário em R$, descrição (se preenchida) e botões Editar / Excluir.
- **Modal Criar/Editar:** `Nome do produto *`, `Preço unitário (R$)` (aceita `45,00` ou `45.00`), `Categoria (opcional)` com chips rápidos (`Toalhas`, `Guirlandas`, `Natal`, `Bordados`, `Decoração`, `Presentes`) e `Descrição / detalhes (opcional)`.

---

## 5. Design System Atual

### Paleta de Cores (Inspiração Artesanal: Terracota, Sálvia e Linho)
- **Light Theme:**
  - `primary` (Terracota): `#A64B2A` | `primaryContainer`: `#FFDBCF`
  - `secondary` (Verde Sálvia): `#5C7457` | `secondaryContainer`: `#DFECCD`
  - `tertiary` (Âmbar): `#8C5D18` | `tertiaryContainer`: `#FFDEA8`
  - `background` / `surface` (Linho Quente): `#FBF8F4`
  - `surfaceVariant`: `#F3E7DF` (usado nos cards com `alpha = 0.55f`)
- **Dark Theme:** Configurado em `Theme.kt` (`#181210` fundo, `#FFB59D` primária, `#C3DFB9` secundária).
- **Cores dos Selos de Status:**
  - `Pendente`: fundo `#FFE8CC` / texto `#8C4A00`
  - `Em preparação`: fundo `#D6E4FF` / texto `#1D4ED8`
  - `Pronto`: fundo `#E2F5D8` / texto `#2B6A1F`
  - `Entregue`: fundo `#E5E7EB` / texto `#374151`
  - `Cancelado`: fundo `#FEE2E2` / texto `#B91C1C`

### Tipografia e Geometria
- Família padrão `FontFamily.SansSerif` (`headlineMedium` 24sp Bold, `titleLarge` 20sp SemiBold, `titleMedium` 16sp SemiBold, `bodyLarge` 16sp, `bodyMedium` 14sp, `labelMedium` 12sp).
- Raios de borda: Cards `16.dp`, campos de busca `14.dp`, badges/sub-cards `12.dp` e `8.dp`, pills de status `20.dp`.

---

## 6. Modelo de Dados Local (Room v3)

```mermaid
erDiagram
    CLIENTES ||--o{ PEDIDOS : "faz"
    PEDIDOS ||--|{ ITENS_PEDIDO : "contém"
    PRODUTOS ||--o{ ITENS_PEDIDO : "referenciado em"

    CLIENTES {
        long id PK
        string nome
        string telefone
        string endereco
    }

    PRODUTOS {
        long id PK
        string nome
        string categoria
        double preco_unitario
        string descricao
    }

    PEDIDOS {
        long id PK
        long cliente_id FK
        string status
        long data_entrega_prevista_millis "nullable"
        string observacoes
        long data_criacao_millis
    }

    ITENS_PEDIDO {
        long id PK
        long pedido_id FK
        long produto_id FK
        int quantidade
        double preco_unitario_registrado
    }
```

---

## 7. Pontos de Atenção já Observados nas Capturas Atuais

Estes pontos já foram notados durante os testes visuais e servem como ponto de partida para o especialista em UX:

1. **Modal de Criar/Editar Pedido (`02_editar_pedido_modal.png`):** Os botões `Cancelar` e `Salvar Alterações` ficam muito próximos/cortados pela barra de navegação do sistema; ideal usar rodapé fixo (sticky footer) com `navigationBarsPadding()` + valor total sempre visível.
2. **Contraste da Barra de Navegação Inferior (`NavigationBar`):** Atualmente herda o tom padrão lavanda/lilás do Material 3 (`surfaceContainer`), destoando da paleta quente linho/terracota.
3. **Hierarquia e Densidade do Card de Pedido (`01_pedidos.png`):**
   - Os ícones de **Editar** e **Excluir** ficam diretamente ao lado do preço no topo do card (risco de toque acidental em Excluir; possível mover para um menu `⋮` ou tela de detalhe do pedido).
   - O telefone é exibido sem máscara `(11) 96210-6385` e sem ação direta (ex.: abrir WhatsApp ou enviar resumo do pedido).
   - Falta busca e ordenação na tela de Pedidos (ex.: ordenar por **data de entrega mais próxima** além de data de criação).
4. **Campo de Busca na Tela de Clientes (`03_clientes.png`):** O placeholder longo quebra em 2 linhas, deixando o campo mais alto e inconsistente em relação ao campo de busca de Produtos (`04_produtos.png`).
5. **Escalabilidade do Formulário de Pedido:** Os seletores de Cliente e Produto usam dropdown simples (`ExposedDropdownMenuBox`). Quando a artesã tiver 50+ clientes ou produtos, um seletor com busca ou chips/lista filtrável será muito mais rápido.
6. **Identidade Visual & Tipografia:** Ainda usa tipografia genérica (`SansSerif`) e ícones repetidos em cada linha de produto; há espaço para dar mais personalidade artesanal e clareza escaneável.

---

## 8. Prompt Pronto para Enviar ao Agente Especialista em UX

> Copie e cole o texto abaixo junto com este arquivo (`UX_BRIEFING.md`) e as 4 imagens da pasta `docs/ux-screenshots/`:

```text
Você é um especialista sênior em UX/UI Design para aplicativos mobile Android (Material Design 3 / Jetpack Compose).

Estou desenvolvendo o aplicativo "Artesão" para uma artesã gerenciar clientes, catálogo de produtos e pedidos com múltiplos itens, status e data prevista de entrega.

Analise o briefing anexo (UX_BRIEFING.md) e as 4 capturas reais do aplicativo atual (01_pedidos.png, 02_editar_pedido_modal.png, 03_clientes.png e 04_produtos.png) e me entregue uma proposta prática e priorizada de melhoria de UX/UI contendo:

1. Diagnóstico crítico das 4 telas atuais (hierarquia visual, espaçamento, usabilidade com uma mão, risco de erros e consistência visual).
2. Recomendações concretas de Design System (ajustes na paleta terracota/linho/sálvia, surface containers, tipografia, elevação, estados de status e ícones) compatíveis com Jetpack Compose + Material 3.
3. Redesenho sugerido dos fluxos principais:
   - Card de Pedido e listagem/ordenação (priorizando entregas próximas/atrasadas).
   - Fluxo de Criar/Editar Pedido com múltiplos produtos (redução de fricção e rodapé fixo).
   - Ações de alto valor para uma artesã (ex.: máscara de telefone, envio rápido de resumo pelo WhatsApp, feedback visual/snackbar).
4. Um plano de implementação em fases (Quick Wins de alto impacto primeiro, depois evoluções maiores), escrito de forma clara para eu repassar diretamente ao agente desenvolvedor Android implementar no código.
```
