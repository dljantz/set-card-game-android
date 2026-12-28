package com.antigravity.setgame.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.antigravity.setgame.model.FeedbackState
import com.antigravity.setgame.model.GameState
import com.antigravity.setgame.model.SetCard
import com.antigravity.setgame.ui.components.BottomActionBar
import com.antigravity.setgame.ui.components.GameCompleteDialog
import com.antigravity.setgame.ui.components.RulesSheet
import com.antigravity.setgame.ui.components.SetCardView
import com.antigravity.setgame.ui.components.SettingsSheet
import com.antigravity.setgame.ui.components.TopHudBar
import com.antigravity.setgame.ui.theme.LocalSetPalette
import kotlin.math.ceil

@Composable
fun SetGameScreen(
    viewModel: SetGameViewModel
) {
    val palette = LocalSetPalette.current
    val gameState by viewModel.gameState.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val haptic = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var showRules by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showNewGameConfirm by rememberSaveable { mutableStateOf(false) }
    var gameOverDialogDismissed by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(gameState.isGameOver) {
        if (!gameState.isGameOver) {
            gameOverDialogDismissed = false
        }
    }

    LaunchedEffect(showRules, showSettings, showNewGameConfirm) {
        viewModel.setOverlayOpen(showRules || showSettings || showNewGameConfirm)
    }

    DisposableEffect(haptic, viewModel) {
        viewModel.setHapticCallback { event ->
            when (event) {
                GameHapticEvent.TAP -> haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                GameHapticEvent.VALID_SET -> haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                GameHapticEvent.INVALID_SET -> haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
        onDispose {
            viewModel.setHapticCallback(null)
        }
    }

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.onLifecyclePaused()
                Lifecycle.Event.ON_RESUME -> viewModel.onLifecycleResumed()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val hintStage = gameState.hintCardIds.size
    val showDealMore = !settings.autoDealWhenNoSet

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.tableBackground)
            .safeDrawingPadding(),
        containerColor = palette.tableBackground,
        topBar = {
            TopHudBar(
                deckCount = gameState.deck.size,
                setsFound = gameState.setsFound,
                availableSetCount = gameState.availableSetCount,
                showSetCount = settings.showSetCount,
                elapsedSeconds = gameState.elapsedSeconds,
                isPaused = gameState.isPaused,
                isGameOver = gameState.isGameOver,
                isDarkTheme = palette.isDark,
                onTogglePause = viewModel::togglePause,
                onToggleTheme = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.toggleDarkMode(palette.isDark)
                },
                onOpenRules = { showRules = true },
                onOpenSettings = { showSettings = true }
            )
        },
        bottomBar = {
            BottomActionBar(
                hintStage = hintStage,
                showDealMore = showDealMore,
                canDealMore = gameState.deck.isNotEmpty(),
                controlsEnabled = !gameState.isPaused && !gameState.isGameOver,
                onHintClick = viewModel::onHintTapped,
                onDealThreeClick = viewModel::onDealThreeTapped,
                onNewGameClick = {
                    val inProgress = !gameState.isGameOver &&
                        (gameState.setsFound > 0 || gameState.elapsedSeconds > 10)
                    if (inProgress) {
                        showNewGameConfirm = true
                    } else {
                        viewModel.startNewGame()
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp)
        ) {
            FeedbackBanner(
                feedback = gameState.feedback,
                isGameOver = gameState.isGameOver,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                SetBoardGrid(
                    state = gameState,
                    onCardTapped = viewModel::onCardTapped
                )

                if (gameState.isPaused && !gameState.isGameOver) {
                    PausedOverlay(
                        onResume = viewModel::togglePause
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }

    if (showRules) {
        RulesSheet(onDismiss = { showRules = false })
    }

    if (showSettings) {
        SettingsSheet(
            settings = settings,
            stats = stats,
            onSelectGameMode = { mode ->
                viewModel.setGameMode(mode)
            },
            onSelectTheme = viewModel::setThemePreference,
            onToggleColorblind = viewModel::setColorblindPalette,
            onToggleAutoDeal = viewModel::setAutoDealWhenNoSet,
            onToggleShowSetCount = viewModel::setShowSetCount,
            onResetStats = viewModel::resetStats,
            onDismiss = { showSettings = false }
        )
    }

    if (showNewGameConfirm) {
        AlertDialog(
            onDismissRequest = { showNewGameConfirm = false },
            containerColor = palette.hudSurface,
            title = {
                Text(
                    text = "Start a new game?",
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
            },
            text = {
                Text(
                    text = "Your current progress will be reset.",
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNewGameConfirm = false
                        viewModel.startNewGame()
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("New Game")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewGameConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (gameState.isGameOver && !gameOverDialogDismissed) {
        GameCompleteDialog(
            state = gameState,
            onPlayAgain = {
                gameOverDialogDismissed = false
                viewModel.startNewGame()
            },
            onDismiss = { gameOverDialogDismissed = true }
        )
    }
}

@Composable
private fun FeedbackBanner(
    feedback: FeedbackState,
    isGameOver: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalSetPalette.current

    val effectiveFeedback = if (isGameOver && feedback is FeedbackState.None) {
        FeedbackState.Info("No more Sets remaining — tap New to play again!")
    } else {
        feedback
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = effectiveFeedback,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "feedbackBanner"
        ) { current ->
            when (current) {
                FeedbackState.None -> {
                    Spacer(modifier = Modifier.fillMaxSize())
                }

                is FeedbackState.ValidSet -> {
                    BannerPill(
                        text = current.message,
                        textColor = palette.validBorder,
                        containerColor = palette.validTint,
                        borderColor = palette.validBorder
                    )
                }

                is FeedbackState.InvalidSet -> {
                    BannerPill(
                        text = current.message,
                        textColor = palette.errorBorder,
                        containerColor = palette.errorTint,
                        borderColor = palette.errorBorder
                    )
                }

                is FeedbackState.Info -> {
                    BannerPill(
                        text = current.message,
                        textColor = palette.textPrimary,
                        containerColor = palette.hudSurface,
                        borderColor = palette.cardBorder
                    )
                }
            }
        }
    }
}

@Composable
private fun BannerPill(
    text: String,
    textColor: androidx.compose.ui.graphics.Color,
    containerColor: androidx.compose.ui.graphics.Color,
    borderColor: androidx.compose.ui.graphics.Color
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun SetBoardGrid(
    state: GameState,
    onCardTapped: (Int) -> Unit
) {
    val palette = LocalSetPalette.current

    if (state.board.isEmpty()) {
        Text(
            text = "All cards cleared!",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textSecondary
        )
        return
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val spacing = 10.dp
        val isLandscape = maxWidth > maxHeight
        val columns = if (isLandscape) 4 else 3
        val rows = ceil(state.board.size / columns.toFloat()).toInt().coerceAtLeast(1)

        val cellWidth = (maxWidth - spacing * (columns - 1)) / columns
        val naturalHeight = cellWidth / 1.44f
        val maxFittingHeight = (maxHeight - spacing * (rows - 1)) / rows
        val minReadableHeight = if (isLandscape) 66.dp else 78.dp
        val cardHeight = minOf(naturalHeight, maxFittingHeight).coerceAtLeast(minReadableHeight)

        val totalGridHeight = cardHeight * rows + spacing * (rows - 1)
        val needsScroll = totalGridHeight > maxHeight

        val validIds = (state.feedback as? FeedbackState.ValidSet)?.cardIds.orEmpty()
        val errorIds = (state.feedback as? FeedbackState.InvalidSet)?.cardIds.orEmpty()

        val gridModifier = if (needsScroll) {
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        } else {
            Modifier.fillMaxWidth()
        }

        Column(
            modifier = gridModifier,
            verticalArrangement = Arrangement.spacedBy(spacing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val chunkedRows: List<List<SetCard>> = state.board.chunked(columns)
            chunkedRows.forEach { rowCards ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing)
                ) {
                    rowCards.forEach { card ->
                        SetCardView(
                            card = card,
                            isSelected = card.id in state.selectedIds,
                            isHinted = card.id in state.hintCardIds,
                            isValidHighlight = card.id in validIds,
                            isErrorHighlight = card.id in errorIds,
                            onClick = if (state.isPaused || state.isGameOver) {
                                null
                            } else {
                                { onCardTapped(card.id) }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(cardHeight)
                        )
                    }
                    repeat(columns - rowCards.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PausedOverlay(
    onResume: () -> Unit
) {
    val palette = LocalSetPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.tableBackground.copy(alpha = 0.96f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = palette.hudSurface,
            border = BorderStroke(1.dp, palette.cardBorder),
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Game Paused",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
                Text(
                    text = "Cards are hidden while paused.",
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
                Button(
                    onClick = onResume,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Resume", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
