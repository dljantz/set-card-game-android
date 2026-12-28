package com.antigravity.setgame.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.setgame.model.CardColor
import com.antigravity.setgame.model.CardCount
import com.antigravity.setgame.model.CardShading
import com.antigravity.setgame.model.CardShape
import com.antigravity.setgame.model.SetCard
import com.antigravity.setgame.ui.theme.LocalSetPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesSheet(
    onDismiss: () -> Unit
) {
    val palette = LocalSetPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val allDifferentSet = listOf(
        SetCard(1001, CardCount.ONE, CardShape.OVAL, CardShading.SOLID, CardColor.RED),
        SetCard(1002, CardCount.TWO, CardShape.DIAMOND, CardShading.STRIPED, CardColor.GREEN),
        SetCard(1003, CardCount.THREE, CardShape.SQUIGGLE, CardShading.OPEN, CardColor.PURPLE)
    )
    val mixedValidSet = listOf(
        SetCard(1004, CardCount.ONE, CardShape.DIAMOND, CardShading.SOLID, CardColor.PURPLE),
        SetCard(1005, CardCount.TWO, CardShape.DIAMOND, CardShading.STRIPED, CardColor.PURPLE),
        SetCard(1006, CardCount.THREE, CardShape.DIAMOND, CardShading.OPEN, CardColor.PURPLE)
    )
    val invalidExample = listOf(
        SetCard(1007, CardCount.ONE, CardShape.OVAL, CardShading.SOLID, CardColor.RED),
        SetCard(1008, CardCount.TWO, CardShape.DIAMOND, CardShading.SOLID, CardColor.RED),
        SetCard(1009, CardCount.THREE, CardShape.SQUIGGLE, CardShading.SOLID, CardColor.PURPLE)
    )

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "How to Play Set",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )

            Text(
                text = "Find groups of 3 cards where each of the 4 features is either ALL THE SAME or ALL DIFFERENT:",
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = palette.textSecondary
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.tableBackground,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FeatureRow("Count", "1, 2, or 3 symbols")
                    FeatureRow("Shape", "Oval, Diamond, or Squiggle")
                    FeatureRow("Shading", "Solid, Striped, or Open")
                    FeatureRow(
                        "Color",
                        "${palette.nameFor(CardColor.RED)}, ${palette.nameFor(CardColor.GREEN)}, or ${palette.nameFor(CardColor.PURPLE)}"
                    )
                }
            }

            RuleExampleCard(
                badge = "SET",
                badgeColor = palette.validBorder,
                badgeTint = palette.validTint,
                title = "All different",
                caption = "Count, Shape, Shading, and Color are all different.",
                cards = allDifferentSet,
                isValid = true
            )

            RuleExampleCard(
                badge = "SET",
                badgeColor = palette.validBorder,
                badgeTint = palette.validTint,
                title = "Same & different",
                caption = "Same Shape & Color; Count and Shading are all different.",
                cards = mixedValidSet,
                isValid = true
            )

            RuleExampleCard(
                badge = "NOT A SET",
                badgeColor = palette.errorBorder,
                badgeTint = palette.errorTint,
                title = "Two of one, one of another",
                caption = "Color fails: 2 ${palette.nameFor(CardColor.RED)}, 1 ${palette.nameFor(CardColor.PURPLE)}.",
                cards = invalidExample,
                isValid = false
            )

            Text(
                text = "Quick rule: \"If two are the same and one is different, it's not a Set!\"",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = palette.textSecondary
            )

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Got it", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun FeatureRow(label: String, values: String) {
    val palette = LocalSetPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary
        )
        Text(
            text = values,
            fontSize = 13.sp,
            color = palette.textSecondary
        )
    }
}

@Composable
private fun RuleExampleCard(
    badge: String,
    badgeColor: Color,
    badgeTint: Color,
    title: String,
    caption: String,
    cards: List<SetCard>,
    isValid: Boolean
) {
    val palette = LocalSetPalette.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.tableBackground,
        border = BorderStroke(1.dp, palette.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeTint,
                    border = BorderStroke(1.dp, badgeColor)
                ) {
                    Text(
                        text = badge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                cards.forEach { card ->
                    SetCardView(
                        card = card,
                        isSelected = false,
                        isHinted = false,
                        isValidHighlight = isValid,
                        isErrorHighlight = false,
                        onClick = null,
                        compact = true,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.48f)
                    )
                }
            }

            Text(
                text = caption,
                fontSize = 12.sp,
                color = palette.textSecondary
            )
        }
    }
}
