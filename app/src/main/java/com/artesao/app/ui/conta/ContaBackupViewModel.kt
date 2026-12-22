package com.artesao.app.ui.conta

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.artesao.app.data.backup.BackupService
import com.artesao.app.data.preferences.ThemePreferences
import com.artesao.app.domain.model.BackupResumo
import com.artesao.app.domain.model.BackupSnapshotInfo
import com.artesao.app.domain.model.Usuario
import com.artesao.app.domain.repository.AuthRepository
import com.artesao.app.ui.theme.AppLayoutTheme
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
    val processando: Boolean = false,
    val temaAtual: AppLayoutTheme = AppLayoutTheme.AMEIXA_ROSE
)

class ContaBackupViewModel(
    private val authRepository: AuthRepository,
    private val backupService: BackupService,
    private val themePreferences: ThemePreferences
) : ViewModel() {

    private val _processando = MutableStateFlow(false)

    val uiState: StateFlow<ContaBackupUiState> = combine(
        authRepository.observarUsuarioLogado(),
        backupService.resumo,
        backupService.historicoLocal,
        _processando,
        themePreferences.temaAtual
    ) { usuario, resumo, historico, processando, temaAtual ->
        ContaBackupUiState(
            usuario = usuario,
            resumo = resumo,
            historicoLocal = historico,
            processando = processando,
            temaAtual = temaAtual
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = ContaBackupUiState(temaAtual = themePreferences.temaAtual.value)
    )

    fun selecionarTema(tema: AppLayoutTheme) {
        themePreferences.selecionarTema(tema)
    }

    fun executarBackupAgora(aoConcluir: (String) -> Unit) {
        viewModelScope.launch {
            _processando.value = true
            val resultado = backupService.executarBackupAgora()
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
            val resultado = backupService.executarBackupAgora()
            _processando.value = false
            resultado.onSuccess { resumo ->
                val arquivo = backupService.obterArquivoBackupMaisRecente()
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
            val resultado = backupService.configurarPastaExterna(treeUri)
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
        backupService.removerPastaExterna()
        aoConcluir("Google Drive / pasta desvinculada")
    }

    fun salvarEmailBackup(email: String, aoConcluir: (String) -> Unit) {
        backupService.salvarEmailBackup(email)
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
            val resultado = backupService.restaurarDeUri(uri)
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
            val resultado = backupService.restaurarDeArquivoLocal(caminho)
            _processando.value = false
            resultado.onSuccess { resumo ->
                aoConcluir(
                    "Versão restaurada: ${resumo.totalClientes} cliente(s), " +
                        "${resumo.totalProdutos} produto(s), ${resumo.totalPedidos} pedido(s)"
                )
            }.onFailure { erro ->
                aoConcluir("Erro ao restaurar cópia: ${erro.message ?: "tente novamente"}")
            }
        }
    }

    fun sair() {
        viewModelScope.launch {
            authRepository.sair()
        }
    }
}
