package com.gyroyaooo.eyecare.ui.plan.dialogs

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.gyroyaooo.eyecare.data.HEALTH_DISCLAIMER
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

@Composable
fun PlanDisclaimerDialog(
    onAccept: () -> Unit,
    onDismiss: () -> Unit
) {

    val strings = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.todayHealthDisclaimer) },
        text = { Text(strings.healthDisclaimerFull) },
        confirmButton = {
            TextButton(onClick = onAccept) {
                Text(strings.todayIUnderstand)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}
