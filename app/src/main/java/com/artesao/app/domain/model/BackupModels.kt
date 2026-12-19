package com.artesao.app.domain.model

data class BackupResumo(
    val ultimaAtualizacaoMillis: Long? = null,
    val totalClientes: Int = 0,
    val totalProdutos: Int = 0,
    val totalPedidos: Int = 0,
    val pastaExternaConfigurada: Boolean = false,
    val nomePastaExterna: String? = null,
    val ultimoErroPastaExterna: String? = null,
    val emailBackupConfigurado: String = "",
    val quantidadeHistoricoLocal: Int = 0
)

data class BackupSnapshotInfo(
    val nomeArquivo: String,
    val caminhoAbsoluto: String,
    val dataMillis: Long,
    val tamanhoBytes: Long
)
