package com.antigravity.setgame.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.setgame.model.GameState
import com.antigravity.setgame.ui.theme.LocalSetPalette

@Composable
fun GameCompleteDialog(
    state: GameState,
    onPlayAgain: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalSetPalette.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.hudSurface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Deck Complete!",
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
                if (state.isNewBestTime) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.validTint,
                        border = BorderStroke(1.dp, palette.validBorder)
                    ) {
                        Text(
                            text = "NEW BEST TIME",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.validBorder,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        },
        text = {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.tableBackground,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryRow("Mode", state.mode.title)
                    SummaryRow("Time", formatElapsedTime(state.elapsedSeconds))
                    SummaryRow("Sets Found", state.setsFound.toString())
                    SummaryRow("Hints Used", state.hintsUsed.toString())
                    SummaryRow("Mistakes", state.mistakes.toString())
                    SummaryRow("Cards Left", state.board.size.toString())
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onPlayAgain,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Play Again", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("View Board")
            }
        }
    )
}

@Composable
private fun SummaryRow(label: String, value: String) {
    val palette = LocalSetPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 14.sp, color = palette.textSecondary)
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary
        )
    }
}
