package com.artesao.app.ui.clientes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.artesao.app.domain.model.Cliente
import com.artesao.app.domain.repository.ClienteRepository
import com.artesao.app.ui.components.extrairDigitosTelefone
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ClientesViewModel(
    private val clienteRepository: ClienteRepository
) : ViewModel() {

    private val _termoBusca = MutableStateFlow("")
    private val _exibirFormulario = MutableStateFlow(false)
    private val _formulario = MutableStateFlow(ClienteFormState())
    private val _clienteParaExcluir = MutableStateFlow<Cliente?>(null)

    val uiState: StateFlow<ClientesUiState> = combine(
        clienteRepository.observarTodos(),
        _termoBusca,
        _exibirFormulario,
        _formulario,
        _clienteParaExcluir
    ) { clientes, termoBusca, exibirFormulario, formulario, clienteParaExcluir ->
        ClientesUiState(
            clientes = clientes,
            termoBusca = termoBusca,
            exibirFormulario = exibirFormulario,
            formulario = formulario,
            clienteParaExcluir = clienteParaExcluir
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = ClientesUiState()
    )

    fun aoAlterarBusca(termo: String) {
        _termoBusca.value = termo
    }

    fun abrirNovoCliente() {
        _formulario.value = ClienteFormState()
        _exibirFormulario.value = true
    }

    fun abrirEdicaoCliente(cliente: Cliente) {
        _formulario.value = ClienteFormState(
            id = cliente.id,
            nome = cliente.nome,
            telefone = extrairDigitosTelefone(cliente.telefone),
            endereco = cliente.endereco
        )
        _exibirFormulario.value = true
    }

    fun fecharFormulario() {
        _exibirFormulario.value = false
    }

    fun aoAlterarNome(nome: String) {
        _formulario.update { it.copy(nome = nome, erroNome = null) }
    }

    fun aoAlterarTelefone(telefone: String) {
        _formulario.update {
            it.copy(
                telefone = extrairDigitosTelefone(telefone),
                erroTelefone = null
            )
        }
    }

    fun aoAlterarEndereco(endereco: String) {
        _formulario.update { it.copy(endereco = endereco) }
    }

    fun salvarCliente(aoConcluir: (String) -> Unit = {}) {
        val form = _formulario.value
        val erroNome = if (form.nome.isBlank()) "Informe o nome do cliente" else null
        val erroTelefone = if (form.telefone.isBlank()) "Informe o telefone" else null

        if (erroNome != null || erroTelefone != null) {
            _formulario.update {
                it.copy(
                    erroNome = erroNome,
                    erroTelefone = erroTelefone
                )
            }
            return
        }

        val mensagem = if (form.emEdicao) "Cliente atualizado" else "Cliente cadastrado"
        viewModelScope.launch {
            clienteRepository.salvar(
                Cliente(
                    id = form.id,
                    nome = form.nome.trim(),
                    telefone = form.telefone.trim(),
                    endereco = form.endereco.trim()
                )
            )
            _exibirFormulario.value = false
            _formulario.value = ClienteFormState()
            aoConcluir(mensagem)
        }
    }

    fun solicitarExclusao(cliente: Cliente) {
        _clienteParaExcluir.value = cliente
    }

    fun cancelarExclusao() {
        _clienteParaExcluir.value = null
    }

    fun confirmarExclusao(aoConcluir: (String) -> Unit = {}) {
        val cliente = _clienteParaExcluir.value ?: return
        viewModelScope.launch {
            clienteRepository.excluir(cliente)
            _clienteParaExcluir.value = null
            aoConcluir("Cliente excluído")
        }
    }
}
