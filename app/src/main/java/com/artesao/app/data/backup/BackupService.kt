package com.artesao.app.data.backup

import android.net.Uri
import com.artesao.app.domain.model.BackupResumo
import com.artesao.app.domain.model.BackupSnapshotInfo
import java.io.File
import kotlinx.coroutines.flow.StateFlow

interface BackupService {
    val resumo: StateFlow<BackupResumo>
    val historicoLocal: StateFlow<List<BackupSnapshotInfo>>

    suspend fun executarBackupAgora(): Result<BackupResumo>
    fun salvarEmailBackup(email: String): Result<String>
    suspend fun configurarPastaExterna(treeUri: Uri): Result<BackupResumo>
    fun removerPastaExterna()
    suspend fun restaurarDeUri(uri: Uri): Result<BackupResumo>
    suspend fun restaurarDeArquivoLocal(caminho: String): Result<BackupResumo>
    fun obterArquivoBackupMaisRecente(): File?
}
