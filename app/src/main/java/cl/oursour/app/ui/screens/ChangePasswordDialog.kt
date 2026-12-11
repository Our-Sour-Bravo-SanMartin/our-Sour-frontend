package cl.oursour.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.oursour.app.viewmodel.ChangePasswordViewModel

@Composable
fun ChangePasswordDialog(
    onDismiss: () -> Unit
) {
    val passwordViewModel: ChangePasswordViewModel = viewModel()

    var actual by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        passwordViewModel.limpiarResultado()
    }

    LaunchedEffect(passwordViewModel.successful) {
        if (passwordViewModel.successful) {
            actual = ""
            nueva = ""
            confirmacion = ""
        }
    }

    val busy = passwordViewModel.isSaving
    val successful = passwordViewModel.successful

    AlertDialog(
        onDismissRequest = {
            if (!busy) onDismiss()
        },
        title = {
            Text("Cambiar contraseña")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(
                    rememberScrollState()
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (successful) {
                    Text("Tu contraseña se actualizó correctamente.")
                } else {
                    OutlinedTextField(
                        value = actual,
                        onValueChange = { actual = it },
                        label = { Text("Contraseña actual") },
                        visualTransformation =
                            PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),
                        singleLine = true,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = nueva,
                        onValueChange = { nueva = it },
                        label = { Text("Nueva contraseña") },
                        supportingText = {
                            Text("Mínimo 8 caracteres")
                        },
                        visualTransformation =
                            PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),
                        singleLine = true,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = confirmacion,
                        onValueChange = { confirmacion = it },
                        label = { Text("Confirmar nueva contraseña") },
                        visualTransformation =
                            PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),
                        singleLine = true,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )

                    passwordViewModel.errorMessage?.let { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    if (busy) {
                        CircularProgressIndicator()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !busy,
                onClick = {
                    if (successful) {
                        onDismiss()
                    } else {
                        passwordViewModel.cambiarPassword(
                            actual = actual,
                            nueva = nueva,
                            confirmacion = confirmacion
                        )
                    }
                }
            ) {
                Text(if (successful) "Aceptar" else "Guardar")
            }
        },
        dismissButton = {
            if (!successful) {
                TextButton(
                    enabled = !busy,
                    onClick = onDismiss
                ) {
                    Text("Cancelar")
                }
            }
        }
    )
}