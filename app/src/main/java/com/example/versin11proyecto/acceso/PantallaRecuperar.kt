package com.example.versin11proyecto.acceso

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun PantallaRecuperar(
    cargando: Boolean,
    mensajeError: String?,
    mensajeExito: String?,
    onEnviar: (correo: String) -> Unit,
    onVolver: () -> Unit
) {
    var correo by remember { mutableStateOf("") }

    var intentoEnviar by remember { mutableStateOf(false) }

    val errorCorreo = when {
        correo.isBlank() -> "El correo es obligatorio"
        !correoValido(correo.trim()) -> "El correo no tiene un formato válido"
        else -> null
    }

    FondoAcceso {
        FlechaVolver(onVolver)
        CabeceraAcceso("Recuperar contraseña")

        Text(
            "Escribe el correo de tu cuenta y te enviaremos un enlace para crear una contraseña nueva.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo electrónico") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = intentoEnviar && errorCorreo != null,
            supportingText = {
                if (intentoEnviar && errorCorreo != null) Text(errorCorreo)
            },
            modifier = Modifier.fillMaxWidth()
        )

        MensajeAcceso(mensajeExito, esError = false)
        MensajeAcceso(mensajeError, esError = true)

        BotonAcceso("Enviar enlace", cargando) {
            intentoEnviar = true
            if (errorCorreo == null) {
                onEnviar(correo.trim())
            }
        }

        TextButton(onClick = onVolver) {
            Text("Volver a iniciar sesión")
        }
    }
}