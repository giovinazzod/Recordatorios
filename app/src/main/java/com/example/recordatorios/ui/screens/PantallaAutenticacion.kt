package com.example.recordatorios.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.recordatorios.ui.viewmodel.AutenticacionUiState

@Composable
fun PantallaAutenticacion(
    estado: AutenticacionUiState,
    onEmailChange: (String) -> Unit,
    onClaveChange: (String) -> Unit,
    onAutenticar: () -> Unit,
    onCambiarModo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val esRegistro = estado.crearCuenta

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (esRegistro) "Crear cuenta" else "Iniciar sesión",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = estado.email,
            onValueChange = onEmailChange,
            label = { Text("Correo electrónico") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            enabled = !estado.cargando,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = estado.clave,
            onValueChange = onClaveChange,
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            enabled = !estado.cargando,
            modifier = Modifier.fillMaxWidth()
        )

        estado.error?.let { mensaje ->
            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Button(
            onClick = onAutenticar,
            enabled = !estado.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (estado.cargando) {
                CircularProgressIndicator()
            } else {
                Text(if (esRegistro) "Crear cuenta" else "Ingresar")
            }
        }

        TextButton(
            onClick = onCambiarModo,
            enabled = !estado.cargando
        ) {
            Text(
                if (esRegistro) {
                    "¿Ya tenés una cuenta? Iniciá sesión"
                } else {
                    "¿No tenés cuenta? Registrate"
                }
            )
        }
    }
}