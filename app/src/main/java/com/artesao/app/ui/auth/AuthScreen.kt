package com.artesao.app.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.artesao.app.ui.theme.ResumoGradientEndDark
import com.artesao.app.ui.theme.ResumoGradientEndLight
import com.artesao.app.ui.theme.ResumoGradientStartDark
import com.artesao.app.ui.theme.ResumoGradientStartLight

@Composable
fun AuthScreen(
    uiState: AuthUiState,
    aoAlternarModo: (Boolean) -> Unit,
    aoAlterarNome: (String) -> Unit,
    aoAlterarEmail: (String) -> Unit,
    aoAlterarSenha: (String) -> Unit,
    aoAlterarConfirmarSenha: (String) -> Unit,
    aoEnviar: () -> Unit,
    aoAbrirRedefinirSenha: () -> Unit,
    aoFecharRedefinirSenha: () -> Unit,
    aoAlterarEmailRedefinicao: (String) -> Unit,
    aoAlterarNovaSenhaRedefinicao: (String) -> Unit,
    aoAlterarConfirmarNovaSenhaRedefinicao: (String) -> Unit,
    aoConfirmarRedefinirSenha: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    var senhaVisivel by remember { mutableStateOf(false) }
    var confirmarSenhaVisivel by remember { mutableStateOf(false) }

    val gradientColors = if (isDark) {
        listOf(ResumoGradientStartDark, MaterialTheme.colorScheme.background)
    } else {
        listOf(ResumoGradientStartLight, MaterialTheme.colorScheme.background)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(gradientColors))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Artesão",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Organize clientes, catálogo e pedidos do seu ateliê",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (uiState.modoCadastro) "Criar conta" else "Entrar",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = if (uiState.modoCadastro) {
                            "Configure seu acesso para proteger seus dados e ativar o backup automático."
                        } else {
                            "Acesse sua conta para gerenciar seus pedidos."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (uiState.modoCadastro) {
                        OutlinedTextField(
                            value = uiState.nome,
                            onValueChange = aoAlterarNome,
                            label = { Text("Seu nome ou nome do ateliê *") },
                            placeholder = { Text("Ex.: Ateliê da Vivi") },
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.Person, contentDescription = null)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = uiState.email,
                        onValueChange = aoAlterarEmail,
                        label = { Text("E-mail *") },
                        placeholder = { Text("seuemail@exemplo.com") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Email, contentDescription = null)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.senha,
                        onValueChange = aoAlterarSenha,
                        label = { Text("Senha *") },
                        placeholder = {
                            if (uiState.modoCadastro) Text("Mínimo 6 caracteres")
                        },
                        supportingText = if (uiState.modoCadastro) {
                            { Text("Use pelo menos 6 caracteres") }
                        } else {
                            null
                        },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Lock, contentDescription = null)
                        },
                        trailingIcon = {
                            IconButton(onClick = { senhaVisivel = !senhaVisivel }) {
                                Icon(
                                    imageVector = if (senhaVisivel) {
                                        Icons.Default.VisibilityOff
                                    } else {
                                        Icons.Default.Visibility
                                    },
                                    contentDescription = if (senhaVisivel) "Ocultar senha" else "Mostrar senha"
                                )
                            }
                        },
                        visualTransformation = if (senhaVisivel) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = if (uiState.modoCadastro) ImeAction.Next else ImeAction.Done
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (!uiState.modoCadastro) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            TextButton(
                                onClick = aoAbrirRedefinirSenha,
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    text = "Esqueci minha senha",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    if (uiState.modoCadastro) {
                        OutlinedTextField(
                            value = uiState.confirmarSenha,
                            onValueChange = aoAlterarConfirmarSenha,
                            label = { Text("Confirmar senha *") },
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.Lock, contentDescription = null)
                            },
                            trailingIcon = {
                                IconButton(onClick = { confirmarSenhaVisivel = !confirmarSenhaVisivel }) {
                                    Icon(
                                        imageVector = if (confirmarSenhaVisivel) {
                                            Icons.Default.VisibilityOff
                                        } else {
                                            Icons.Default.Visibility
                                        },
                                        contentDescription = if (confirmarSenhaVisivel) {
                                            "Ocultar confirmação de senha"
                                        } else {
                                            "Mostrar confirmação de senha"
                                        }
                                    )
                                }
                            },
                            visualTransformation = if (confirmarSenhaVisivel) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    uiState.sucessoMensagem?.let { sucesso ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = sucesso,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    uiState.erroMensagem?.let { erro ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = erro,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = aoEnviar,
                        enabled = !uiState.processando,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        if (uiState.processando) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(
                                text = if (uiState.modoCadastro) "Criar conta e entrar" else "Entrar",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (uiState.modoCadastro) "Já tem uma conta?" else "Ainda não tem conta?",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = { aoAlternarModo(!uiState.modoCadastro) }) {
                            Text(
                                text = if (uiState.modoCadastro) "Entrar" else "Cadastre-se",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            val badgeGradient = if (isDark) {
                listOf(ResumoGradientStartDark, ResumoGradientEndDark)
            } else {
                listOf(ResumoGradientStartLight, ResumoGradientEndLight)
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(badgeGradient))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Funciona mesmo sem internet. Seus pedidos ficam salvos no aparelho com cópia para Drive ou e-mail.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (uiState.dialogoRedefinirSenhaAberto) {
        DialogoRedefinirSenhaLocal(
            email = uiState.emailRedefinicao,
            novaSenha = uiState.novaSenhaRedefinicao,
            confirmarNovaSenha = uiState.confirmarNovaSenhaRedefinicao,
            erroMensagem = uiState.erroRedefinicao,
            processando = uiState.processandoRedefinicao,
            aoAlterarEmail = aoAlterarEmailRedefinicao,
            aoAlterarNovaSenha = aoAlterarNovaSenhaRedefinicao,
            aoAlterarConfirmarNovaSenha = aoAlterarConfirmarNovaSenhaRedefinicao,
            aoConfirmar = aoConfirmarRedefinirSenha,
            aoFechar = aoFecharRedefinirSenha
        )
    }
}

@Composable
private fun DialogoRedefinirSenhaLocal(
    email: String,
    novaSenha: String,
    confirmarNovaSenha: String,
    erroMensagem: String?,
    processando: Boolean,
    aoAlterarEmail: (String) -> Unit,
    aoAlterarNovaSenha: (String) -> Unit,
    aoAlterarConfirmarNovaSenha: (String) -> Unit,
    aoConfirmar: () -> Unit,
    aoFechar: () -> Unit
) {
    var novaSenhaVisivel by remember { mutableStateOf(false) }
    var confirmarVisivel by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!processando) aoFechar() },
        title = {
            Text(
                text = "Redefinir senha",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Informe o e-mail da conta cadastrada neste aparelho e escolha uma nova senha. Seus dados continuam salvos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = aoAlterarEmail,
                    label = { Text("E-mail cadastrado *") },
                    placeholder = { Text("seuemail@exemplo.com") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = novaSenha,
                    onValueChange = aoAlterarNovaSenha,
                    label = { Text("Nova senha *") },
                    supportingText = { Text("Use pelo menos 6 caracteres") },
                    trailingIcon = {
                        IconButton(onClick = { novaSenhaVisivel = !novaSenhaVisivel }) {
                            Icon(
                                imageVector = if (novaSenhaVisivel) {
                                    Icons.Default.VisibilityOff
                                } else {
                                    Icons.Default.Visibility
                                },
                                contentDescription = if (novaSenhaVisivel) "Ocultar nova senha" else "Mostrar nova senha"
                            )
                        }
                    },
                    visualTransformation = if (novaSenhaVisivel) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = confirmarNovaSenha,
                    onValueChange = aoAlterarConfirmarNovaSenha,
                    label = { Text("Confirmar nova senha *") },
                    trailingIcon = {
                        IconButton(onClick = { confirmarVisivel = !confirmarVisivel }) {
                            Icon(
                                imageVector = if (confirmarVisivel) {
                                    Icons.Default.VisibilityOff
                                } else {
                                    Icons.Default.Visibility
                                },
                                contentDescription = if (confirmarVisivel) {
                                    "Ocultar confirmação de nova senha"
                                } else {
                                    "Mostrar confirmação de nova senha"
                                }
                            )
                        }
                    },
                    visualTransformation = if (confirmarVisivel) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                erroMensagem?.let { erro ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = erro,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = aoConfirmar,
                enabled = !processando
            ) {
                if (processando) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Text("Salvar nova senha")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = aoFechar,
                enabled = !processando
            ) {
                Text("Cancelar")
            }
        }
    )
}
