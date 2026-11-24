package com.example.monitoringprosesproduksimanufaktur.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Error
import com.example.monitoringprosesproduksimanufaktur.ui.theme.MonitoringTheme
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Outline
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Primary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Surface
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextSecondary

@Composable
fun NumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    suffix: String? = null,
    enabled: Boolean = true
) {
    val isError = !errorMessage.isNullOrBlank()

    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = { input ->
                // Allow only digits
                if (input.all { it.isDigit() }) {
                    onValueChange(input)
                }
            },
            label = {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    color = if (isError) Error else TextSecondary
                )
            },
            suffix = if (suffix != null) {
                { Text(text = suffix, fontSize = 13.sp, color = TextSecondary) }
            } else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = isError,
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Surface,
                unfocusedContainerColor = Surface,
                focusedBorderColor = Primary,
                unfocusedBorderColor = Outline,
                errorBorderColor = Error,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )
        if (isError) {
            Text(
                text = errorMessage ?: "",
                color = Error,
                fontSize = 11.sp,
                modifier = Modifier.padding(start = 8.dp, top = 2.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NumberFieldPreview() {
    MonitoringTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            NumberField(label = "Produksi OK", value = "850", onValueChange = {}, suffix = "unit")
            NumberField(label = "Reject", value = "-5", onValueChange = {}, errorMessage = "Angka tidak boleh negatif")
        }
    }
}
