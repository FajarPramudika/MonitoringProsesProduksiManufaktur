package com.example.monitoringprosesproduksimanufaktur.ui.components

import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Error
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Outline
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Primary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.Surface
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextDisabled
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextPrimary
import com.example.monitoringprosesproduksimanufaktur.ui.theme.TextSecondary

/** Text field colors shared by forms so entered values stay readable in both themes. */
@Composable
fun mesTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    disabledTextColor = TextDisabled,
    errorTextColor = TextPrimary,
    cursorColor = Primary,
    errorCursorColor = Error,
    focusedContainerColor = Surface,
    unfocusedContainerColor = Surface,
    disabledContainerColor = Surface,
    errorContainerColor = Surface,
    focusedBorderColor = Primary,
    unfocusedBorderColor = Outline,
    disabledBorderColor = Outline,
    errorBorderColor = Error,
    focusedLabelColor = Primary,
    unfocusedLabelColor = TextSecondary,
    disabledLabelColor = TextSecondary,
    errorLabelColor = Error,
    focusedPlaceholderColor = TextSecondary,
    unfocusedPlaceholderColor = TextSecondary,
    focusedTrailingIconColor = Primary,
    unfocusedTrailingIconColor = TextSecondary,
    focusedLeadingIconColor = Primary,
    unfocusedLeadingIconColor = TextSecondary
)
