package com.example.versin11proyecto.acceso

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation

@Composable
fun PantallaRegistro(
    cargando: Boolean,
    mensajeError: String?,
    onRegistrar: (correo: String, contrasena: String) -> Unit,
    onVolver: () -> Unit
) {
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var repetir by remember { mutableStateOf("") }

    var intentoRegistrar by remember { mutableStateOf(false) }

    val errorCorreo = when {
        correo.isBlank() -> "El correo es obligatorio"
        !correoValido(correo.trim()) -> "El correo no tiene un formato válido"
        else -> null
    }
    val errorContrasena = when {
        contrasena.isBlank() -> "La contraseña es obligatoria"
        contrasena.length < 6 -> "Debe tener al menos 6 caracteres"
        else -> null
    }
    val errorRepetir = when {
        repetir.isBlank() -> "Repite la contraseña"
        repetir != contrasena -> "Las contraseñas no coinciden"
        else -> null
    }

    FondoAcceso {
        FlechaVolver(onVolver)
        CabeceraAcceso("Crea tu cuenta")

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo electrónico") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = intentoRegistrar && errorCorreo != null,
            supportingText = {
                if (intentoRegistrar && errorCorreo != null) Text(errorCorreo)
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
            isError = intentoRegistrar && errorContrasena != null,
            supportingText = {
                if (intentoRegistrar && errorContrasena != null) Text(errorContrasena)
            },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = repetir,
            onValueChange = { repetir = it },
            label = { Text("Repetir contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = intentoRegistrar && errorRepetir != null,
            supportingText = {
                if (intentoRegistrar && errorRepetir != null) Text(errorRepetir)
            },
            modifier = Modifier.fillMaxWidth()
        )

        MensajeAcceso(mensajeError, esError = true)

        BotonAcceso("Crear cuenta", cargando) {
            intentoRegistrar = true
            if (errorCorreo == null && errorContrasena == null && errorRepetir == null) {
                onRegistrar(correo.trim(), contrasena)
            }
        }

        TextButton(onClick = onVolver) {
            Text("Ya tengo cuenta, iniciar sesión")
        }
    }
}