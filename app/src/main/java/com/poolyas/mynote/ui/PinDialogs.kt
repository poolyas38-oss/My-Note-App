package com.poolyas.mynote.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.poolyas.mynote.data.MAX_PIN_LENGTH
import com.poolyas.mynote.data.MIN_PIN_LENGTH

@Composable
private fun PinField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    isError: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> onChange(input.filter { it.isDigit() }.take(MAX_PIN_LENGTH)) },
        label = { Text(label) },
        singleLine = true,
        isError = isError,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun PinVerifyDialog(
    title: String,
    verify: (String) -> Boolean,
    onSuccess: () -> Unit,
    onDismiss: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                Text("Masukkan PIN Anda.")
                Spacer(Modifier.height(12.dp))
                PinField(
                    value = pin,
                    onChange = {
                        pin = it
                        error = false
                    },
                    label = "PIN",
                    isError = error
                )
                if (error) {
                    Text(
                        "PIN salah. Coba lagi.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = pin.length >= MIN_PIN_LENGTH,
                onClick = {
                    if (verify(pin)) {
                        onSuccess()
                    } else {
                        error = true
                        pin = ""
                    }
                }
            ) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun PinCreateDialog(
    title: String,
    onCreate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    val mismatch = confirm.length >= MIN_PIN_LENGTH && confirm != pin
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                Text("Buat PIN $MIN_PIN_LENGTH sampai $MAX_PIN_LENGTH angka. PIN tidak bisa dipulihkan jika lupa.")
                Spacer(Modifier.height(12.dp))
                PinField(value = pin, onChange = { pin = it }, label = "PIN baru")
                Spacer(Modifier.height(8.dp))
                PinField(
                    value = confirm,
                    onChange = { confirm = it },
                    label = "Ulangi PIN",
                    isError = mismatch
                )
                if (mismatch) {
                    Text(
                        "PIN tidak sama.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = pin.length >= MIN_PIN_LENGTH && pin == confirm,
                onClick = { onCreate(pin) }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
