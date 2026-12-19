package com.artesao.app.ui.conta

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.artesao.app.data.backup.BackupManager
import com.artesao.app.domain.model.BackupResumo
import com.artesao.app.domain.model.BackupSnapshotInfo
import com.artesao.app.domain.model.Usuario
import com.artesao.app.domain.repository.AuthRepository
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ContaBackupUiState(
    val usuario: Usuario? = null,
    val resumo: BackupResumo = BackupResumo(),
    val historicoLocal: List<BackupSnapshotInfo> = emptyList(),
    val processando: Boolean = false
)

class ContaBackupViewModel(
    private val authRepository: AuthRepository,
    private val backupManager: BackupManager
) : ViewModel() {

    private val _processando = MutableStateFlow(false)

    val uiState: StateFlow<ContaBackupUiState> = combine(
        authRepository.observarUsuarioLogado(),
        backupManager.resumo,
        backupManager.historicoLocal,
        _processando
    ) { usuario, resumo, historico, processando ->
        ContaBackupUiState(
            usuario = usuario,
            resumo = resumo,
            historicoLocal = historico,
            processando = processando
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = ContaBackupUiState()
    )

    fun executarBackupAgora(aoConcluir: (String) -> Unit) {
        viewModelScope.launch {
            _processando.value = true
            val resultado = backupManager.executarBackupAgora()
            _processando.value = false
            resultado.onSuccess { resumo ->
                val sufixo = if (resumo.pastaExternaConfigurada && resumo.ultimoErroPastaExterna == null) {
                    " e salvo na pasta configurada"
                } else {
                    ""
                }
                aoConcluir("Backup completo atualizado$sufixo")
            }.onFailure { erro ->
                aoConcluir("Erro ao gerar backup: ${erro.message ?: "tente novamente"}")
            }
        }
    }

    fun prepararBackupParaEnvio(
        aoPronto: (File, BackupResumo) -> Unit,
        aoErro: (String) -> Unit
    ) {
        viewModelScope.launch {
            _processando.value = true
            val resultado = backupManager.executarBackupAgora()
            _processando.value = false
            resultado.onSuccess { resumo ->
                val arquivo = backupManager.obterArquivoBackupMaisRecente()
                if (arquivo != null) {
                    aoPronto(arquivo, resumo)
                } else {
                    aoErro("Arquivo de backup não encontrado")
                }
            }.onFailure { erro ->
                aoErro("Não foi possível preparar o backup: ${erro.message ?: "erro interno"}")
            }
        }
    }

    fun configurarPastaExterna(treeUri: Uri, aoConcluir: (String) -> Unit) {
        viewModelScope.launch {
            _processando.value = true
            val resultado = backupManager.configurarPastaExterna(treeUri)
            _processando.value = false
            resultado.onSuccess { resumo ->
                if (resumo.ultimoErroPastaExterna != null) {
                    aoConcluir(resumo.ultimoErroPastaExterna)
                } else {
                    aoConcluir("Pasta vinculada! Todo backup será salvo nela automaticamente.")
                }
            }.onFailure { erro ->
                aoConcluir("Não foi possível vincular a pasta: ${erro.message ?: "tente novamente"}")
            }
        }
    }

    fun removerPastaExterna(aoConcluir: (String) -> Unit) {
        backupManager.removerPastaExterna()
        aoConcluir("Google Drive / pasta desvinculada")
    }

    fun salvarEmailBackup(email: String, aoConcluir: (String) -> Unit) {
        backupManager.salvarEmailBackup(email)
            .onSuccess { salvo ->
                if (salvo.isBlank()) {
                    aoConcluir("E-mail de backup limpo (usará o e-mail da conta)")
                } else {
                    aoConcluir("E-mail de backup salvo: $salvo")
                }
            }
            .onFailure { erro ->
                aoConcluir(erro.message ?: "E-mail inválido")
            }
    }

    fun restaurarDeUri(uri: Uri, aoConcluir: (String) -> Unit) {
        viewModelScope.launch {
            _processando.value = true
            val resultado = backupManager.restaurarDeUri(uri)
            _processando.value = false
            resultado.onSuccess { resumo ->
                aoConcluir(
                    "Backup restaurado: ${resumo.totalClientes} cliente(s), " +
                        "${resumo.totalProdutos} produto(s), ${resumo.totalPedidos} pedido(s)"
                )
            }.onFailure { erro ->
                aoConcluir("Erro ao restaurar arquivo: ${erro.message ?: "arquivo inválido"}")
            }
        }
    }

    fun restaurarDeArquivoLocal(caminho: String, aoConcluir: (String) -> Unit) {
        viewModelScope.launch {
            _processando.value = true
            val resultado = backupManager.restaurarDeArquivoLocal(caminho)
            _processando.value = false
            resultado.onSuccess { resumo ->
                aoConcluir(
                    "Versão restaurada: ${resumo.totalClientes} cliente(s), " +
                        "${resumo.totalProdutos} produto(s), ${resumo.totalPedidos} pedido(s)"
                )
            }.onFailure { erro ->
                aoConcluir("Erro ao restaurar snapshot: ${erro.message ?: "tente novamente"}")
            }
        }
    }

    fun sair() {
        viewModelScope.launch {
            authRepository.sair()
        }
    }
}
