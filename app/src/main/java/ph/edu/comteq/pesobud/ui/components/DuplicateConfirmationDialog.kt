package ph.edu.comteq.pesobud.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import ph.edu.comteq.pesobud.ui.theme.GreenPrimary
import ph.edu.comteq.pesobud.ui.theme.TextSecondary

@Composable
fun DuplicateConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirmSave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Possible duplicate",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text("An identical expense already exists. Save anyway?")
        },
        confirmButton = {
            TextButton(onClick = onConfirmSave) {
                Text(
                    text = "Save anyway",
                    color = GreenPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    color = TextSecondary
                )
            }
        }
    )
}
