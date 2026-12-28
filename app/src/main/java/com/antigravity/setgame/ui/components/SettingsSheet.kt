package com.antigravity.setgame.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.setgame.model.BestStats
import com.antigravity.setgame.model.GameMode
import com.antigravity.setgame.model.ThemePreference
import com.antigravity.setgame.model.UserSettings
import com.antigravity.setgame.ui.theme.LocalSetPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settings: UserSettings,
    stats: BestStats,
    onSelectGameMode: (GameMode) -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    onToggleColorblind: (Boolean) -> Unit,
    onToggleAutoDeal: (Boolean) -> Unit,
    onToggleShowSetCount: (Boolean) -> Unit,
    onResetStats: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalSetPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.hudSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Settings",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )

            // Game Mode section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("Game Mode (starts new game)")
                GameMode.entries.forEach { mode ->
                    val selected = settings.gameMode == mode
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) palette.selectedTint else palette.tableBackground,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) palette.selectedBorder else palette.cardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(role = Role.RadioButton) {
                                if (!selected) onSelectGameMode(mode)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mode.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = mode.subtitle,
                                    fontSize = 12.sp,
                                    color = palette.textSecondary
                                )
                            }
                            if (selected) {
                                Text(
                                    text = "Active",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.selectedBorder
                                )
                            }
                        }
                    }
                }
            }

            // Theme section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("Appearance")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemePreference.entries.forEach { pref ->
                        val selected = settings.themePreference == pref
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) palette.selectedTint else palette.tableBackground,
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) palette.selectedBorder else palette.cardBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(role = Role.RadioButton) { onSelectTheme(pref) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = pref.label,
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) palette.selectedBorder else palette.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Toggles section
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.tableBackground,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                    ToggleRow(
                        title = "Colorblind-friendly colors",
                        subtitle = "Orange, Blue, and Magenta palette",
                        checked = settings.colorblindPalette,
                        onCheckedChange = onToggleColorblind
                    )
                    ToggleRow(
                        title = "Auto-deal +3 when no Set",
                        subtitle = "Automatically expand when stuck",
                        checked = settings.autoDealWhenNoSet,
                        onCheckedChange = onToggleAutoDeal
                    )
                    ToggleRow(
                        title = "Show available Set count",
                        subtitle = "Display how many Sets are on board",
                        checked = settings.showSetCount,
                        onCheckedChange = onToggleShowSetCount
                    )
                }
            }

            // Stats section
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.tableBackground,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionLabel("Stats & Best Times")
                        TextButton(onClick = onResetStats) {
                            Text("Reset", fontSize = 12.sp)
                        }
                    }
                    StatLine(
                        label = "Classic Best",
                        value = stats.classicBestSeconds?.let(::formatElapsedTime) ?: "—"
                    )
                    StatLine(
                        label = "Quick Best",
                        value = stats.quickBestSeconds?.let(::formatElapsedTime) ?: "—"
                    )
                    StatLine(
                        label = "Games Completed",
                        value = stats.totalGamesCompleted.toString()
                    )
                    StatLine(
                        label = "Total Sets Found",
                        value = stats.totalSetsFound.toString()
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Done", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    val palette = LocalSetPalette.current
    Text(
        text = text.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        color = palette.textSecondary
    )
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalSetPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = palette.textPrimary
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = palette.textSecondary
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    val palette = LocalSetPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = palette.textSecondary)
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary
        )
    }
}
