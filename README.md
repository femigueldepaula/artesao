# Artesão — Aplicativo Android para Artesãs

Aplicativo Android desenvolvido em **Kotlin** com **Jetpack Compose (Material 3 — Tema Ameixa & Rosé)** e **Room (SQLite)** para auxiliar artesãs na gestão completa do ateliê, funcionando **100% offline** com **backup automático**.

## Funcionalidades (v1.0.0)

1. **Cadastro de Usuário e Login**
   - Criação de conta e autenticação local com hash seguro **PBKDF2WithHmacSHA256 + salt** e sessão persistida.
2. **Pedidos com Múltiplos Produtos**
   - Seletor pesquisável de clientes (com cadastro rápido **+ Novo cliente** inline sem perder o rascunho) e seletor multi-produto com filtro por categoria.
   - Edição completa do pedido, personalização pontual do preço unitário por item (sem alterar o catálogo), data prevista de entrega (com atalhos *Hoje*, *Amanhã*, *+7 dias* e calendário Material 3), observações e atualização de status (*Pendente*, *Em preparação*, *Pronto*, *Entregue*, *Cancelado*).
   - Busca, ordenação (*Entrega mais próxima*, *Mais recentes*, *Maior valor*) e envio do resumo pronto pelo **WhatsApp**.
3. **Cadastro de Clientes**
   - Nome, telefone com máscara brasileira `(XX) XXXXX-XXXX`, endereço opcional, avatar com iniciais, busca rápida e atalho direto para conversa no WhatsApp.
4. **Catálogo de Produtos**
   - Nome, preço unitário em R$, múltiplas categorias separadas por vírgula com filtro rápido e descrição.
5. **Backup Completo Automático & Restauração**
   - Monitora todas as tabelas do Room (`clientes`, `produtos`, `pedidos`, `itens_pedido`) e salva automaticamente um snapshot JSON completo a cada alteração (últimos 5 snapshots locais + sincronização automática em pasta conectada do **Google Drive / Documentos** via Android SAF).
   - Menu **Backup e Conta** para conectar pasta do Google Drive, definir e-mail de destino, enviar cópia por e-mail/Drive e restaurar backup `.json`.

## Download do APK (GitHub Actions / Releases)

O repositório conta com a esteira [android-ci.yml](.github/workflows/android-ci.yml) no **GitHub Actions**:
- Em todo `push` ou `pull_request` na `main`: executa os testes unitários (`testDebugUnitTest`), gera o APK e disponibiliza nos **Artifacts** da execução.
- Em toda tag `v*` (ex.: `v1.0.0`) ou execução manual informando `release_tag`: cria automaticamente uma **GitHub Release** com o arquivo **`Artesao-v1.0.0.apk`** pronto para baixar e instalar direto no celular Android.

## Como executar localmente

```bash
# Compilar e rodar os testes unitários
./gradlew assembleDebug testDebugUnitTest

# Abrir o emulador configurado (Artesao_Pixel)
./run-emulator.sh

# Compilar, instalar e abrir no emulador/dispositivo conectado
./run-app.sh
```
