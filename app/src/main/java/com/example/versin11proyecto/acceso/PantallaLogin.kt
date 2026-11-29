package com.example.versin11proyecto.acceso

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun PantallaLogin(
    cargando: Boolean,
    mensajeError: String?,
    mensajeExito: String?,
    onEntrar: (correo: String, contrasena: String) -> Unit,
    onIrRegistro: () -> Unit,
    onIrRecuperar: () -> Unit
) {
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }

    var intentoEntrar by remember { mutableStateOf(false) }

    val errorCorreo = when {
        correo.isBlank() -> "El correo es obligatorio"
        !correoValido(correo.trim()) -> "El correo no tiene un formato válido"
        else -> null
    }
    val errorContrasena = if (contrasena.isBlank()) "La contraseña es obligatoria" else null

    FondoAcceso {
        Spacer(modifier = Modifier.height(40.dp))
        CabeceraAcceso("Inicia sesión")

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo electrónico") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = intentoEntrar && errorCorreo != null,
            supportingText = {
                if (intentoEntrar && errorCorreo != null) Text(errorCorreo)
            },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = contrasena,
            onValueChange = { contrasena = it },
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = intentoEntrar && errorContrasena != null,
            supportingText = {
                if (intentoEntrar && errorContrasena != null) Text(errorContrasena)
            },
            modifier = Modifier.fillMaxWidth()
        )

        TextButton(
            onClick = onIrRecuperar,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("¿Has olvidado tu contraseña?")
        }

        MensajeAcceso(mensajeExito, esError = false)
        MensajeAcceso(mensajeError, esError = true)

        BotonAcceso("Entrar", cargando) {
            intentoEntrar = true
            if (errorCorreo == null && errorContrasena == null) {
                onEntrar(correo.trim(), contrasena)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "¿No tienes cuenta?",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onIrRegistro) {
                Text("Regístrate", color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}