package com.antigravity.setgame

import com.antigravity.setgame.engine.SetGameEngine
import com.antigravity.setgame.model.CardColor
import com.antigravity.setgame.model.CardCount
import com.antigravity.setgame.model.CardShading
import com.antigravity.setgame.model.CardShape
import com.antigravity.setgame.model.GameMode
import com.antigravity.setgame.model.SetCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SetGameEngineTest {

    private fun card(
        count: Int,
        shape: Int,
        shading: Int,
        color: Int,
        id: Int = count * 27 + shape * 9 + shading * 3 + color
    ): SetCard = SetCard(
        id = id,
        count = CardCount.entries[count],
        shape = CardShape.entries[shape],
        shading = CardShading.entries[shading],
        color = CardColor.entries[color]
    )

    private val capSet20: List<SetCard> = listOf(
        card(0, 0, 0, 0),
        card(0, 0, 0, 2),
        card(0, 0, 1, 1),
        card(0, 0, 2, 1),
        card(0, 1, 1, 0),
        card(0, 1, 2, 2),
        card(0, 2, 1, 0),
        card(0, 2, 2, 2),
        card(1, 0, 1, 0),
        card(1, 0, 2, 2),
        card(1, 1, 1, 2),
        card(1, 1, 2, 0),
        card(1, 2, 1, 2),
        card(1, 2, 2, 0),
        card(2, 0, 1, 0),
        card(2, 0, 2, 2),
        card(2, 1, 1, 2),
        card(2, 1, 2, 0),
        card(2, 2, 1, 2),
        card(2, 2, 2, 0)
    )

    @Test
    fun createDeck_classicHas81UniqueCards() {
        val deck = SetGameEngine.createDeck(GameMode.CLASSIC, Random(42))
        assertEquals(81, deck.size)
        assertEquals(81, deck.map { it.id }.toSet().size)
        val signatures = deck.map { listOf(it.count, it.shape, it.shading, it.color) }.toSet()
        assertEquals(81, signatures.size)
    }

    @Test
    fun createDeck_quickHas27UniqueSolidCards() {
        val deck = SetGameEngine.createDeck(GameMode.QUICK, Random(42))
        assertEquals(27, deck.size)
        assertEquals(27, deck.map { it.id }.toSet().size)
        assertTrue(deck.all { it.shading == CardShading.SOLID })
    }

    @Test
    fun isValidSet_acceptsAllDifferentAndMixedValidSets() {
        val allDiffA = card(0, 0, 0, 0)
        val allDiffB = card(1, 1, 1, 1)
        val allDiffC = card(2, 2, 2, 2)
        assertTrue(SetGameEngine.isValidSet(allDiffA, allDiffB, allDiffC))

        val mixedA = card(0, 1, 0, 2)
        val mixedB = card(1, 1, 1, 2)
        val mixedC = card(2, 1, 2, 2)
        assertTrue(SetGameEngine.isValidSet(mixedA, mixedB, mixedC))
    }

    @Test
    fun isValidSet_rejectsDuplicateCards() {
        val same = card(0, 0, 0, 0)
        assertFalse(SetGameEngine.isValidSet(same, same, same))
    }

    @Test
    fun isValidSet_rejectsTwoVsOneOnEachAttribute() {
        // Count mismatch
        assertFalse(SetGameEngine.isValidSet(card(0, 0, 0, 0), card(0, 1, 1, 1), card(1, 2, 2, 2)))
        // Shape mismatch
        assertFalse(SetGameEngine.isValidSet(card(0, 0, 0, 0), card(1, 0, 1, 1), card(2, 1, 2, 2)))
        // Shading mismatch
        assertFalse(SetGameEngine.isValidSet(card(0, 0, 0, 0), card(1, 1, 0, 1), card(2, 2, 1, 2)))
        // Color mismatch
        assertFalse(SetGameEngine.isValidSet(card(0, 0, 0, 0), card(1, 1, 1, 0), card(2, 2, 2, 1)))
    }

    @Test
    fun findMismatchReasons_reportsSingleAndMultipleAttributesWithColorblindNames() {
        val reasons = SetGameEngine.findMismatchReasons(
            card(0, 0, 0, 0),
            card(1, 1, 1, 0),
            card(2, 2, 2, 2),
            colorNames = mapOf(
                CardColor.RED to "Orange",
                CardColor.GREEN to "Blue",
                CardColor.PURPLE to "Magenta"
            )
        )
        assertEquals(1, reasons.size)
        assertEquals("Color", reasons[0].attributeName)
        assertEquals("2 Orange, 1 Magenta", reasons[0].description)
        assertEquals(
            "Not a Set — Color (2 Orange, 1 Magenta)",
            SetGameEngine.formatMismatchMessage(reasons)
        )

        val multi = SetGameEngine.findMismatchReasons(
            card(0, 0, 0, 0),
            card(0, 0, 1, 1),
            card(1, 2, 2, 2)
        )
        assertEquals(2, multi.size)
        assertEquals(
            "Not a Set — check Count, Shape",
            SetGameEngine.formatMismatchMessage(multi)
        )
    }

    @Test
    fun findAllSets_capSet20HasZeroSetsAndEvery21stCardCreatesASet() {
        assertTrue(SetGameEngine.findAllSets(capSet20).isEmpty())

        val capIds = capSet20.map { it.id }.toSet()
        val fullDeck = SetGameEngine.createDeck(GameMode.CLASSIC, Random(1))
            .map { card(it.count.ordinal, it.shape.ordinal, it.shading.ordinal, it.color.ordinal) }
        val remaining = fullDeck.filter { it.id !in capIds }
        assertEquals(61, remaining.size)

        for (extra in remaining) {
            val board21 = capSet20 + extra
            assertTrue(
                "Adding card ${extra.id} to 20-cap set must create at least one Set",
                SetGameEngine.findAllSets(board21).isNotEmpty()
            )
        }
    }

    @Test
    fun applyValidSet_on12CardBoardReplacesInPlace() {
        val board = capSet20.take(12)
        val deck = capSet20.drop(12) // 8 remaining cards
        val matchedIds = setOf(board[1].id, board[5].id, board[9].id)
        val expectedNew = deck.take(3)

        val result = SetGameEngine.applyValidSet(
            board = board,
            deck = deck,
            matchedIds = matchedIds,
            mode = GameMode.CLASSIC,
            autoDealWhenNoSet = false
        )

        assertEquals(12, result.board.size)
        assertEquals(5, result.deck.size)
        for (i in board.indices) {
            if (board[i].id in matchedIds) {
                assertTrue(result.board[i] in expectedNew)
            } else {
                assertEquals(board[i], result.board[i])
            }
        }
    }

    @Test
    fun applyValidSet_on15CardBoardCompactsWithoutDealingFromDeck() {
        val board = capSet20.take(15)
        val deck = capSet20.drop(15)
        // Match two cards before index 12 and one card in overflow (index 13)
        val matchedIds = setOf(board[2].id, board[7].id, board[13].id)

        val result = SetGameEngine.applyValidSet(
            board = board,
            deck = deck,
            matchedIds = matchedIds,
            mode = GameMode.CLASSIC,
            autoDealWhenNoSet = false
        )

        assertEquals(12, result.board.size)
        assertEquals(deck, result.deck)
        assertTrue(result.board.none { it.id in matchedIds })
        // Surviving overflow cards (12 and 14) should fill slots 2 and 7 cleanly.
        assertEquals(board[12], result.board[2])
        assertEquals(board[14], result.board[7])
        // All untouched slots stay anchored.
        for (i in 0 until 12) {
            if (i != 2 && i != 7) {
                assertEquals(board[i], result.board[i])
            }
        }
    }

    @Test
    fun applyValidSet_emptyDeckTriggersGameOverWhenNoSetsRemain() {
        val setTriple = listOf(card(0, 0, 0, 0), card(1, 1, 1, 1), card(2, 2, 2, 2))
        val leftover = listOf(card(0, 0, 1, 0), card(0, 0, 1, 1))
        val board = setTriple + leftover

        val result = SetGameEngine.applyValidSet(
            board = board,
            deck = emptyList(),
            matchedIds = setTriple.map { it.id }.toSet(),
            mode = GameMode.CLASSIC,
            autoDealWhenNoSet = true
        )

        assertEquals(leftover, result.board)
        assertTrue(result.deck.isEmpty())
        assertEquals(0, result.availableSetCount)
        assertTrue(result.isGameOver)
    }

    @Test
    fun applyValidSet_endlessModeReshufflesMatchedCardsAndNeverEnds() {
        val board = capSet20.take(12)
        val matchedIds = setOf(board[0].id, board[1].id, board[2].id)

        val result = SetGameEngine.applyValidSet(
            board = board,
            deck = emptyList(),
            matchedIds = matchedIds,
            mode = GameMode.ENDLESS,
            autoDealWhenNoSet = false,
            random = Random(7)
        )

        assertEquals(12, result.board.size)
        assertTrue(result.deck.isEmpty())
        assertFalse(result.isGameOver)
        assertEquals(board.map { it.id }.toSet(), result.board.map { it.id }.toSet())
    }
}
