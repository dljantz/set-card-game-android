package com.antigravity.setgame.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.antigravity.setgame.data.PreferencesStore
import com.antigravity.setgame.engine.SetGameEngine
import com.antigravity.setgame.model.BestStats
import com.antigravity.setgame.model.CardColor
import com.antigravity.setgame.model.FeedbackState
import com.antigravity.setgame.model.GameMode
import com.antigravity.setgame.model.GameState
import com.antigravity.setgame.model.SetCard
import com.antigravity.setgame.model.ThemePreference
import com.antigravity.setgame.model.UserSettings
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class GameHapticEvent {
    TAP,
    VALID_SET,
    INVALID_SET
}

class SetGameViewModel(
    private val store: PreferencesStore
) : ViewModel() {

    private val _settings = MutableStateFlow(store.loadSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private val _stats = MutableStateFlow(store.loadStats())
    val stats: StateFlow<BestStats> = _stats.asStateFlow()

    private val _gameState = MutableStateFlow(createNewGameState(_settings.value.gameMode))
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private var timerJob: Job? = null
    private var resolveJob: Job? = null
    private var clearErrorSelectionJob: Job? = null
    private var clearFeedbackJob: Job? = null
    private var pausedByOverlay = false
    private var pausedByLifecycle = false

    private var onHapticEvent: ((GameHapticEvent) -> Unit)? = null

    init {
        startTimerLoop()
    }

    fun setHapticCallback(callback: ((GameHapticEvent) -> Unit)?) {
        onHapticEvent = callback
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _gameState.value
                if (!current.isPaused && !current.isGameOver && !pausedByOverlay && !pausedByLifecycle) {
                    _gameState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                }
            }
        }
    }

    private fun createNewGameState(mode: GameMode): GameState {
        val deck = SetGameEngine.createDeck(mode)
        val deal = SetGameEngine.dealInitialBoard(
            deck = deck,
            autoDealWhenNoSet = _settings.value.autoDealWhenNoSet
        )
        val feedback = if (deal.autoDealtCount > 0) {
            FeedbackState.Info("No Set in 12 cards — dealt +${deal.autoDealtCount} automatically")
        } else {
            FeedbackState.None
        }
        return GameState(
            board = deal.board,
            deck = deal.deck,
            availableSetCount = deal.availableSetCount,
            feedback = feedback,
            mode = mode
        )
    }

    private fun cancelTransientJobs() {
        resolveJob?.cancel()
        clearErrorSelectionJob?.cancel()
        clearFeedbackJob?.cancel()
    }

    private fun scheduleInfoClear(delayMs: Long = INFO_BANNER_DURATION_MS) {
        clearFeedbackJob?.cancel()
        clearFeedbackJob = viewModelScope.launch {
            delay(delayMs)
            _gameState.update { state ->
                if (state.feedback is FeedbackState.Info) {
                    state.copy(feedback = FeedbackState.None)
                } else {
                    state
                }
            }
        }
    }

    private fun colorNamesForCurrentPalette(): Map<CardColor, String>? {
        return if (_settings.value.colorblindPalette) {
            mapOf(
                CardColor.RED to "Orange",
                CardColor.GREEN to "Blue",
                CardColor.PURPLE to "Magenta"
            )
        } else {
            null
        }
    }

    fun onCardTapped(cardId: Int) {
        val state = _gameState.value
        if (state.isPaused || state.isGameOver) return
        if (state.feedback is FeedbackState.ValidSet) return
        if (state.board.none { it.id == cardId }) return

        val currentSelection = if (state.feedback is FeedbackState.InvalidSet) {
            clearErrorSelectionJob?.cancel()
            clearFeedbackJob?.cancel()
            emptySet()
        } else {
            state.selectedIds
        }

        val updatedSelection = if (cardId in currentSelection) {
            currentSelection - cardId
        } else {
            currentSelection + cardId
        }

        if (updatedSelection.size < SetGameEngine.SET_SIZE) {
            onHapticEvent?.invoke(GameHapticEvent.TAP)
            _gameState.update {
                it.copy(
                    selectedIds = updatedSelection,
                    feedback = if (it.feedback is FeedbackState.InvalidSet) {
                        FeedbackState.None
                    } else {
                        it.feedback
                    }
                )
            }
            return
        }

        val selectedCards = state.board.filter { it.id in updatedSelection }
        if (selectedCards.size != SetGameEngine.SET_SIZE) return

        val (a, b, c) = selectedCards
        if (SetGameEngine.isValidSet(a, b, c)) {
            handleValidSet(selectedCards, updatedSelection)
        } else {
            handleInvalidSet(a, b, c, updatedSelection)
        }
    }

    private fun handleValidSet(selectedCards: List<SetCard>, matchedIds: Set<Int>) {
        onHapticEvent?.invoke(GameHapticEvent.VALID_SET)
        clearFeedbackJob?.cancel()
        clearErrorSelectionJob?.cancel()

        _gameState.update {
            it.copy(
                selectedIds = matchedIds,
                feedback = FeedbackState.ValidSet(cardIds = matchedIds, message = "Set!")
            )
        }

        resolveJob?.cancel()
        resolveJob = viewModelScope.launch {
            delay(VALID_SET_DELAY_MS)
            val current = _gameState.value
            val update = SetGameEngine.applyValidSet(
                board = current.board,
                deck = current.deck,
                matchedIds = matchedIds,
                mode = current.mode,
                autoDealWhenNoSet = _settings.value.autoDealWhenNoSet
            )

            store.incrementTotalSetsFound()
            var isNewBest = false
            if (update.isGameOver) {
                val (updatedStats, bestFlag) = store.recordGameCompleted(
                    mode = current.mode,
                    elapsedSeconds = current.elapsedSeconds
                )
                _stats.value = updatedStats
                isNewBest = bestFlag
            } else {
                _stats.value = store.loadStats()
            }

            val nextFeedback = when {
                update.isGameOver -> FeedbackState.None
                update.autoDealtCount > 0 ->
                    FeedbackState.Info("No Set on board — dealt +${update.autoDealtCount} cards")
                else -> FeedbackState.None
            }

            _gameState.update {
                it.copy(
                    board = update.board,
                    deck = update.deck,
                    selectedIds = emptySet(),
                    hintCardIds = emptySet(),
                    activeHintTriple = emptyList(),
                    setsFound = it.setsFound + 1,
                    foundSetsHistory = it.foundSetsHistory + listOf(selectedCards),
                    isGameOver = update.isGameOver,
                    isNewBestTime = isNewBest,
                    availableSetCount = update.availableSetCount,
                    feedback = nextFeedback
                )
            }

            if (nextFeedback is FeedbackState.Info) {
                scheduleInfoClear()
            }
        }
    }

    private fun handleInvalidSet(
        a: SetCard,
        b: SetCard,
        c: SetCard,
        selectedIds: Set<Int>
    ) {
        onHapticEvent?.invoke(GameHapticEvent.INVALID_SET)
        val reasons = SetGameEngine.findMismatchReasons(
            a = a,
            b = b,
            c = c,
            colorNames = colorNamesForCurrentPalette()
        )
        val message = SetGameEngine.formatMismatchMessage(reasons)

        _gameState.update {
            it.copy(
                selectedIds = selectedIds,
                mistakes = it.mistakes + 1,
                feedback = FeedbackState.InvalidSet(cardIds = selectedIds, message = message)
            )
        }

        clearErrorSelectionJob?.cancel()
        clearErrorSelectionJob = viewModelScope.launch {
            delay(INVALID_SELECTION_CLEAR_MS)
            _gameState.update { state ->
                if (state.feedback is FeedbackState.InvalidSet && state.selectedIds == selectedIds) {
                    state.copy(selectedIds = emptySet())
                } else {
                    state
                }
            }
        }

        clearFeedbackJob?.cancel()
        clearFeedbackJob = viewModelScope.launch {
            delay(INVALID_BANNER_CLEAR_MS)
            _gameState.update { state ->
                if (state.feedback is FeedbackState.InvalidSet) {
                    state.copy(feedback = FeedbackState.None)
                } else {
                    state
                }
            }
        }
    }

    fun onHintTapped() {
        val state = _gameState.value
        if (state.isPaused || state.isGameOver) return
        if (state.feedback is FeedbackState.ValidSet) return

        val boardIds = state.board.map { it.id }.toSet()
        val existingTripleValid = state.activeHintTriple.size == SetGameEngine.SET_SIZE &&
            state.activeHintTriple.all { it in boardIds }

        val targetTriple = if (existingTripleValid) {
            state.activeHintTriple
        } else {
            val firstSet = SetGameEngine.findAllSets(state.board).firstOrNull()
            if (firstSet == null) {
                _gameState.update {
                    it.copy(
                        feedback = FeedbackState.Info("No Sets on board — tap +3 to deal more cards!")
                    )
                }
                scheduleInfoClear()
                return
            }
            listOf(firstSet.first.id, firstSet.second.id, firstSet.third.id)
        }

        val currentRevealCount = state.hintCardIds.count { it in targetTriple }
        val nextRevealCount = (currentRevealCount + 1).coerceAtMost(SetGameEngine.SET_SIZE)
        val nextHints = targetTriple.take(nextRevealCount).toSet()
        val incrementedHintsUsed = if (currentRevealCount == 0) state.hintsUsed + 1 else state.hintsUsed

        val infoMessage = when (nextRevealCount) {
            1 -> "Hint 1/3 — tap Hint again to reveal another card"
            2 -> "Hint 2/3 — one more card completes the Set"
            else -> "Hint 3/3 — these 3 highlighted cards form a Set"
        }

        _gameState.update {
            it.copy(
                activeHintTriple = targetTriple,
                hintCardIds = nextHints,
                hintsUsed = incrementedHintsUsed,
                feedback = FeedbackState.Info(infoMessage)
            )
        }
        scheduleInfoClear()
    }

    fun onDealThreeTapped() {
        val state = _gameState.value
        if (state.isPaused || state.isGameOver) return
        if (state.feedback is FeedbackState.ValidSet) return

        if (state.deck.isEmpty()) {
            _gameState.update { it.copy(feedback = FeedbackState.Info("No cards left in deck")) }
            scheduleInfoClear()
            return
        }

        if (state.availableSetCount > 0) {
            _gameState.update {
                it.copy(feedback = FeedbackState.Info("There's still a Set on the board!"))
            }
            scheduleInfoClear()
            return
        }

        val (newBoard, newDeck) = SetGameEngine.dealThreeMore(state.board, state.deck)
        val newSetCount = SetGameEngine.findAllSets(newBoard).size
        _gameState.update {
            it.copy(
                board = newBoard,
                deck = newDeck,
                availableSetCount = newSetCount,
                activeHintTriple = emptyList(),
                hintCardIds = emptySet(),
                feedback = FeedbackState.Info("Dealt +3 cards")
            )
        }
        scheduleInfoClear()
    }

    fun startNewGame(mode: GameMode = _settings.value.gameMode) {
        cancelTransientJobs()
        val newState = createNewGameState(mode)
        _gameState.value = newState
        if (newState.feedback is FeedbackState.Info) {
            scheduleInfoClear()
        }
    }

    fun togglePause() {
        val state = _gameState.value
        if (state.isGameOver) return
        _gameState.update { it.copy(isPaused = !it.isPaused) }
    }

    fun onLifecyclePaused() {
        pausedByLifecycle = true
    }

    fun onLifecycleResumed() {
        pausedByLifecycle = false
    }

    fun setOverlayOpen(open: Boolean) {
        pausedByOverlay = open
    }

    fun setGameMode(mode: GameMode) {
        val updated = _settings.value.copy(gameMode = mode)
        _settings.value = updated
        store.saveSettings(updated)
        startNewGame(mode)
    }

    fun setThemePreference(preference: ThemePreference) {
        val updated = _settings.value.copy(themePreference = preference)
        _settings.value = updated
        store.saveSettings(updated)
    }

    fun toggleDarkMode(currentlyDark: Boolean) {
        setThemePreference(if (currentlyDark) ThemePreference.LIGHT else ThemePreference.DARK)
    }

    fun setColorblindPalette(enabled: Boolean) {
        val updated = _settings.value.copy(colorblindPalette = enabled)
        _settings.value = updated
        store.saveSettings(updated)
    }

    fun setAutoDealWhenNoSet(enabled: Boolean) {
        val updated = _settings.value.copy(autoDealWhenNoSet = enabled)
        _settings.value = updated
        store.saveSettings(updated)

        if (enabled) {
            val state = _gameState.value
            if (!state.isGameOver && state.availableSetCount == 0 && state.deck.size >= SetGameEngine.SET_SIZE) {
                var board = state.board
                var deck = state.deck
                var dealt = 0
                while (SetGameEngine.findAllSets(board).isEmpty() && deck.size >= SetGameEngine.SET_SIZE) {
                    val result = SetGameEngine.dealThreeMore(board, deck)
                    board = result.first
                    deck = result.second
                    dealt += SetGameEngine.SET_SIZE
                }
                if (dealt > 0) {
                    _gameState.update {
                        it.copy(
                            board = board,
                            deck = deck,
                            availableSetCount = SetGameEngine.findAllSets(board).size,
                            feedback = FeedbackState.Info("Auto-dealt +$dealt cards")
                        )
                    }
                    scheduleInfoClear()
                }
            }
        }
    }

    fun setShowSetCount(enabled: Boolean) {
        val updated = _settings.value.copy(showSetCount = enabled)
        _settings.value = updated
        store.saveSettings(updated)
    }

    fun resetStats() {
        _stats.value = store.resetStats()
    }

    companion object {
        private const val VALID_SET_DELAY_MS = 340L
        private const val INVALID_SELECTION_CLEAR_MS = 550L
        private const val INVALID_BANNER_CLEAR_MS = 2200L
        private const val INFO_BANNER_DURATION_MS = 2600L

        fun factory(store: PreferencesStore): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(SetGameViewModel::class.java)) {
                        return SetGameViewModel(store) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
                }
            }
        }
    }
}
