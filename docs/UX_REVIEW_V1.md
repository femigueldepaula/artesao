# Pacote de Revisão UX — Novas Telas da **v1.0.0** (Artesão)

> **Contexto:** Após a aprovação do tema **Ameixa & Rosé** (Fase 3) e a implementação da **Fase 4** (seletores pesquisáveis, chips de data, personalização de preço e fontes Fraunces + Plus Jakarta Sans) + recursos da **v1 utilizável** (**Login**, **Cadastro de Usuário** e **Menu de Backup e Conta** com Google Drive SAF, E-mail e Restauração), este documento reúne todas as **telas e modais novos** para revisão de UX/UI.

---

## 1. Novas Capturas para Revisão (`docs/ux-screenshots/`)

### Fluxo de Autenticação (Novas telas)
| Arquivo | Tela | O que avaliar |
|---|---|---|
| `07a_login.png` | **Login (`Entrar`)** | Hierarquia, equilíbrio vertical, contraste do banner de backup no rodapé, clareza de entrada e alternância para cadastro. |
| `07b_cadastro.png` | **Cadastro (`Criar conta`)** | Densidade dos 4 campos no card, legibilidade, feedback de validação e percepção de confiança/segurança offline. |

### Fluxo de Conta & Configuração de Backup (Nova tela)
| Arquivo | Tela | O que avaliar |
|---|---|---|
| `08_config_backup.png` | **Backup e Conta (parte superior)** | Card de perfil + `Sair`, Card degradê `Backup automático` (`Ativo` + resumo + `Fazer backup completo agora`) e Card `Google Drive / Pasta` (`Não conectado` / `Conectado`, botão conectar pasta + enviar cópia). |
| `08b_config_backup_inferior.png` | **Backup e Conta (parte inferior)** | Card `Backup por E-mail` (note que o botão `Salvar e-mail` quebra em 2 linhas ao lado de `Enviar agora`), Card `Restaurar dados` (texto do botão `Importar backup (.json)...` também quebra em 2 linhas) e lista dos últimos snapshots automáticos. |

### Fluxo de Seleção e Personalização no Pedido (Novos modais)
| Arquivo | Tela | O que avaliar |
|---|---|---|
| `05_seletor_cliente.png` | **Selecionar Cliente** | Busca, botão `Novo cliente` no topo, avatares alternando ameixa/rosé e destaque do item selecionado. |
| `05b_novo_cliente_inline.png` | **Novo Cliente (inline)** | Espaço vazio no meio do dialog (altura fixa `0.80f` com apenas 3 campos) e clareza dos botões `Cancelar` / `Salvar e selecionar`. |
| `06_seletor_produtos.png` | **Selecionar Produtos** | Busca, chips de categoria, steppers `- / +` inline (`36.dp` em `48.dp`) e rodapé fixo com total e `Concluir`. |
| `06b_personalizar_preco.png` | **Personalizar preço (Dialog)** | Clareza do preço padrão do catálogo vs preço editado neste pedido, hierarquia dos botões e microcopy. |

### Telas Principais Atualizadas (Revalidação Fase 3 + Fase 4)
- `01_pedidos.png` e `01b_pedidos_fab_recolhido.png` (Tema Ameixa & Rosé, avatar de conta no topo, FAB retrátil ao rolar)
- `02_editar_pedido_modal.png` (campos pesquisáveis, lápis de preço unitário, chips rápidos de data e stepper leve)
- `03_clientes.png` (atalho rápido WhatsApp em `tertiary` + ícone de nuvem Backup/Conta no topo)
- `04_produtos.png` (badges rosé, ícone verde-água + ícone de nuvem Backup/Conta no topo)

---

## 2. Prompt Pronto para Enviar ao Agente de UX

> Copie e cole o texto abaixo junto com este arquivo (`docs/UX_REVIEW_V1.md`) e as imagens da pasta `docs/ux-screenshots/`:

```text
Você é um especialista sênior em UX/UI Design para aplicativos Android (Jetpack Compose + Material Design 3 — Tema Ameixa & Rosé).

Finalizamos a v1.0.0 do aplicativo "Artesão" aplicando o tema Ameixa & Rosé, os seletores pesquisáveis da Fase 4 e os fluxos de Autenticação (Login/Cadastro) e Backup Automático (Google Drive SAF + E-mail + Restauração).

Analise o documento anexo (docs/UX_REVIEW_V1.md) e as capturas reais em docs/ux-screenshots/ — especialmente as telas novas (07a_login.png, 07b_cadastro.png, 08_config_backup.png, 08b_config_backup_inferior.png, 05_seletor_cliente.png, 05b_novo_cliente_inline.png, 06_seletor_produtos.png e 06b_personalizar_preco.png) — e entregue:

1. Diagnóstico objetivo de cada tela nova (quebras de texto em botões, proporção/altura de modais, densidade de informação, clareza do fluxo de backup para uma artesã não-técnica e consistência com o tema Ameixa & Rosé).
2. Lista priorizada de melhorias práticas (Quick Wins de polimento + melhorias de microcopy/fluxo) pronta para eu repassar ao desenvolvedor Android implementar antes de distribuir a v1.0.1 para os primeiros testes reais.
```
