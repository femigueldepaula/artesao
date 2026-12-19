package com.artesao.app.ui.clientes

import com.artesao.app.domain.model.Cliente

data class ClienteFormState(
    val id: Long = 0L,
    val nome: String = "",
    val telefone: String = "",
    val endereco: String = "",
    val erroNome: String? = null,
    val erroTelefone: String? = null
) {
    val emEdicao: Boolean get() = id != 0L
}

data class ClientesUiState(
    val clientes: List<Cliente> = emptyList(),
    val termoBusca: String = "",
    val exibirFormulario: Boolean = false,
    val formulario: ClienteFormState = ClienteFormState(),
    val clienteParaExcluir: Cliente? = null
) {
    val clientesFiltrados: List<Cliente>
        get() {
            val busca = termoBusca.trim()
            if (busca.isEmpty()) return clientes
            return clientes.filter { cliente ->
                cliente.nome.contains(busca, ignoreCase = true) ||
                    cliente.telefone.contains(busca, ignoreCase = true) ||
                    cliente.endereco.contains(busca, ignoreCase = true)
            }
        }
}
