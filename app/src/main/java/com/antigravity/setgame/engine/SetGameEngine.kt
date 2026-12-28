package com.antigravity.setgame.engine

import com.antigravity.setgame.model.CardColor
import com.antigravity.setgame.model.CardCount
import com.antigravity.setgame.model.CardShading
import com.antigravity.setgame.model.CardShape
import com.antigravity.setgame.model.GameMode
import com.antigravity.setgame.model.MismatchDetail
import com.antigravity.setgame.model.SetCard
import kotlin.random.Random

data class DealResult(
    val board: List<SetCard>,
    val deck: List<SetCard>,
    val autoDealtCount: Int,
    val availableSetCount: Int
)

data class BoardUpdateResult(
    val board: List<SetCard>,
    val deck: List<SetCard>,
    val autoDealtCount: Int,
    val availableSetCount: Int,
    val isGameOver: Boolean
)

object SetGameEngine {
    const val STANDARD_BOARD_SIZE = 12
    const val SET_SIZE = 3

    fun createDeck(mode: GameMode, random: Random = Random.Default): List<SetCard> {
        val shadings = if (mode == GameMode.QUICK) {
            listOf(CardShading.SOLID)
        } else {
            CardShading.entries
        }
        val cards = mutableListOf<SetCard>()
        var nextId = 0
        for (count in CardCount.entries) {
            for (shape in CardShape.entries) {
                for (shading in shadings) {
                    for (color in CardColor.entries) {
                        cards.add(
                            SetCard(
                                id = nextId++,
                                count = count,
                                shape = shape,
                                shading = shading,
                                color = color
                            )
                        )
                    }
                }
            }
        }
        return cards.shuffled(random)
    }

    fun isValidSet(a: SetCard, b: SetCard, c: SetCard): Boolean {
        if (a.id == b.id || b.id == c.id || a.id == c.id) return false
        return isAttributeValid(a.count.ordinal, b.count.ordinal, c.count.ordinal) &&
            isAttributeValid(a.shape.ordinal, b.shape.ordinal, c.shape.ordinal) &&
            isAttributeValid(a.shading.ordinal, b.shading.ordinal, c.shading.ordinal) &&
            isAttributeValid(a.color.ordinal, b.color.ordinal, c.color.ordinal)
    }

    private fun isAttributeValid(x: Int, y: Int, z: Int): Boolean = (x + y + z) % 3 == 0

    fun findMismatchReasons(
        a: SetCard,
        b: SetCard,
        c: SetCard,
        colorNames: Map<CardColor, String>? = null
    ): List<MismatchDetail> {
        val reasons = mutableListOf<MismatchDetail>()
        checkAttribute(
            name = "Count",
            values = listOf(a.count.label, b.count.label, c.count.label)
        )?.let(reasons::add)

        checkAttribute(
            name = "Shape",
            values = listOf(a.shape.label, b.shape.label, c.shape.label)
        )?.let(reasons::add)

        checkAttribute(
            name = "Shading",
            values = listOf(a.shading.label, b.shading.label, c.shading.label)
        )?.let(reasons::add)

        val resolveColor: (CardColor) -> String = { color -> colorNames?.get(color) ?: color.label }
        checkAttribute(
            name = "Color",
            values = listOf(resolveColor(a.color), resolveColor(b.color), resolveColor(c.color))
        )?.let(reasons::add)

        return reasons
    }

    private fun checkAttribute(name: String, values: List<String>): MismatchDetail? {
        val counts = values.groupingBy { it }.eachCount()
        if (counts.size == 1 || counts.size == 3) return null
        val description = counts.entries
            .sortedByDescending { it.value }
            .joinToString(", ") { (label, freq) -> "$freq $label" }
        return MismatchDetail(attributeName = name, description = description)
    }

    fun formatMismatchMessage(reasons: List<MismatchDetail>): String {
        return when {
            reasons.isEmpty() -> "Not a Set"
            reasons.size == 1 -> "Not a Set — ${reasons[0].attributeName} (${reasons[0].description})"
            else -> "Not a Set — check ${reasons.joinToString(", ") { it.attributeName }}"
        }
    }

    fun findAllSets(board: List<SetCard>): List<Triple<SetCard, SetCard, SetCard>> {
        val found = mutableListOf<Triple<SetCard, SetCard, SetCard>>()
        val n = board.size
        for (i in 0 until n - 2) {
            val a = board[i]
            for (j in i + 1 until n - 1) {
                val b = board[j]
                for (k in j + 1 until n) {
                    val c = board[k]
                    if (isValidSet(a, b, c)) {
                        found.add(Triple(a, b, c))
                    }
                }
            }
        }
        return found
    }

    fun dealInitialBoard(
        deck: List<SetCard>,
        autoDealWhenNoSet: Boolean
    ): DealResult {
        val initialCount = minOf(STANDARD_BOARD_SIZE, deck.size)
        val board = deck.take(initialCount).toMutableList()
        var remainingDeck = deck.drop(initialCount)
        var autoDealt = 0

        if (autoDealWhenNoSet) {
            while (findAllSets(board).isEmpty() && remainingDeck.size >= SET_SIZE) {
                board.addAll(remainingDeck.take(SET_SIZE))
                remainingDeck = remainingDeck.drop(SET_SIZE)
                autoDealt += SET_SIZE
            }
        }

        return DealResult(
            board = board,
            deck = remainingDeck,
            autoDealtCount = autoDealt,
            availableSetCount = findAllSets(board).size
        )
    }

    fun applyValidSet(
        board: List<SetCard>,
        deck: List<SetCard>,
        matchedIds: Set<Int>,
        mode: GameMode,
        autoDealWhenNoSet: Boolean,
        random: Random = Random.Default
    ): BoardUpdateResult {
        val matchedCards = board.filter { it.id in matchedIds }
        val mutableDeck = deck.toMutableList()

        if (mode == GameMode.ENDLESS) {
            mutableDeck.addAll(matchedCards)
            mutableDeck.shuffle(random)
        }

        val newBoard = if (board.size <= STANDARD_BOARD_SIZE && mutableDeck.size >= SET_SIZE) {
            // Replace the 3 matched cards strictly in-place so the other cards stay anchored.
            val replacements = mutableDeck.take(SET_SIZE)
            repeat(SET_SIZE) { mutableDeck.removeAt(0) }
            var repIdx = 0
            board.map { card ->
                if (card.id in matchedIds) replacements[repIdx++] else card
            }.toMutableList()
        } else if (board.size > STANDARD_BOARD_SIZE) {
            // Compact from e.g. 15 -> 12 by moving surviving overflow cards into vacated slots.
            val targetSize = board.size - SET_SIZE
            val survivorsInOverflow = board.drop(targetSize).filter { it.id !in matchedIds }
            var overflowIdx = 0
            val compacted = mutableListOf<SetCard>()
            for (i in 0 until targetSize) {
                val card = board[i]
                if (card.id in matchedIds) {
                    if (overflowIdx < survivorsInOverflow.size) {
                        compacted.add(survivorsInOverflow[overflowIdx++])
                    }
                } else {
                    compacted.add(card)
                }
            }
            while (overflowIdx < survivorsInOverflow.size) {
                compacted.add(survivorsInOverflow[overflowIdx++])
            }
            compacted
        } else {
            // Deck has fewer than 3 cards left: remove matched cards cleanly.
            board.filter { it.id !in matchedIds }.toMutableList()
        }

        var autoDealt = 0
        if (autoDealWhenNoSet) {
            while (findAllSets(newBoard).isEmpty() && mutableDeck.size >= SET_SIZE) {
                newBoard.addAll(mutableDeck.take(SET_SIZE))
                repeat(SET_SIZE) { mutableDeck.removeAt(0) }
                autoDealt += SET_SIZE
            }
        }

        val remainingSets = findAllSets(newBoard).size
        val isGameOver = (mode != GameMode.ENDLESS) && mutableDeck.isEmpty() && remainingSets == 0

        return BoardUpdateResult(
            board = newBoard,
            deck = mutableDeck,
            autoDealtCount = autoDealt,
            availableSetCount = remainingSets,
            isGameOver = isGameOver
        )
    }

    fun dealThreeMore(
        board: List<SetCard>,
        deck: List<SetCard>
    ): Pair<List<SetCard>, List<SetCard>> {
        if (deck.isEmpty()) return board to deck
        val count = minOf(SET_SIZE, deck.size)
        return (board + deck.take(count)) to deck.drop(count)
    }
}
