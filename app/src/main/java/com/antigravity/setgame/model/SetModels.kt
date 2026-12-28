package com.antigravity.setgame.model

enum class CardCount(val value: Int, val label: String) {
    ONE(1, "1"),
    TWO(2, "2"),
    THREE(3, "3")
}

enum class CardShape(val label: String) {
    OVAL("Oval"),
    DIAMOND("Diamond"),
    SQUIGGLE("Squiggle")
}

enum class CardShading(val label: String) {
    SOLID("Solid"),
    STRIPED("Striped"),
    OPEN("Open")
}

enum class CardColor(val label: String) {
    RED("Red"),
    GREEN("Green"),
    PURPLE("Purple")
}

data class SetCard(
    val id: Int,
    val count: CardCount,
    val shape: CardShape,
    val shading: CardShading,
    val color: CardColor
)

enum class GameMode(val title: String, val subtitle: String) {
    CLASSIC("Classic", "Full 81-card deck"),
    QUICK("Quick", "27 solid cards — great warmup"),
    ENDLESS("Endless", "Found sets reshuffle into deck")
}

enum class ThemePreference(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

data class UserSettings(
    val gameMode: GameMode = GameMode.CLASSIC,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val colorblindPalette: Boolean = false,
    val autoDealWhenNoSet: Boolean = true,
    val showSetCount: Boolean = false
)

data class BestStats(
    val classicBestSeconds: Int? = null,
    val quickBestSeconds: Int? = null,
    val totalGamesCompleted: Int = 0,
    val totalSetsFound: Int = 0
)

data class MismatchDetail(
    val attributeName: String,
    val description: String
)

sealed interface FeedbackState {
    data object None : FeedbackState
    data class ValidSet(val cardIds: Set<Int>, val message: String = "Set!") : FeedbackState
    data class InvalidSet(val cardIds: Set<Int>, val message: String) : FeedbackState
    data class Info(val message: String) : FeedbackState
}

data class GameState(
    val board: List<SetCard> = emptyList(),
    val deck: List<SetCard> = emptyList(),
    val selectedIds: Set<Int> = emptySet(),
    val hintCardIds: Set<Int> = emptySet(),
    val activeHintTriple: List<Int> = emptyList(),
    val setsFound: Int = 0,
    val foundSetsHistory: List<List<SetCard>> = emptyList(),
    val hintsUsed: Int = 0,
    val mistakes: Int = 0,
    val elapsedSeconds: Int = 0,
    val isPaused: Boolean = false,
    val isGameOver: Boolean = false,
    val isNewBestTime: Boolean = false,
    val availableSetCount: Int = 0,
    val feedback: FeedbackState = FeedbackState.None,
    val mode: GameMode = GameMode.CLASSIC
)
