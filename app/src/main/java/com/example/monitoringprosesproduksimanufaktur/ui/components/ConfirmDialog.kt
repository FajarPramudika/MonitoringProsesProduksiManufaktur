package com.example.monitoringprosesproduksimanufaktur.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Error
import com.example.monitoringprosesproduksimanufaktur.ui.theme.MonitoringTheme
import com.example.monitoringprosesproduksimanufaktur.ui.theme.OnPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Primary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Surface
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextSecondary

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    cancelText: String = "Batal",
    isDestructive: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = message,
                color = TextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) Error else Primary,
                    contentColor = OnPrimary
                )
            ) {
                Text(
                    text = confirmText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = cancelText,
                    color = TextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        shape = RoundedCornerShape(16.dp),
        containerColor = Surface,
        modifier = modifier
    )
}

@Preview
@Composable
fun ConfirmDialogPreview() {
    MonitoringTheme {
        ConfirmDialog(
            title = "Kembali ke pilih peran?",
            message = "Sesi saat ini akan diakhiri dan aplikasi kembali ke layar pemilihan peran awal.",
            confirmText = "Ya, Ganti Peran",
            onConfirm = {},
            onDismiss = {}
        )
    }
}
