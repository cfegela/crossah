package com.crossah.app.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.crossah.app.engine.GameStatus
import com.crossah.app.ui.components.DifficultyBadge
import com.crossah.app.ui.components.DifficultyPromptOverlay
import com.crossah.app.ui.components.PuzzleCatalogSheet
import com.crossah.app.ui.components.RiverBoard
import com.crossah.app.ui.components.RulesDialog
import com.crossah.app.ui.components.VictoryOverlayCard
import com.crossah.app.ui.components.ViolationOverlayCard
import com.crossah.app.ui.theme.CrossahColors

@Composable
fun CrossahScreen(
    viewModel: GameViewModel = viewModel()
) {
    val ui by viewModel.uiState.collectAsState()
    val puzzle = ui.currentPuzzle
    var showFilterMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CrossahColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. ULTRA-CLEAN SINGLE-ROW HEADER
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CrossahColors.Background)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box {
                        DifficultyBadge(
                            difficulty = puzzle.difficulty,
                            onClick = { showFilterMenu = true }
                        )
                        DropdownMenu(
                            expanded = showFilterMenu,
                            onDismissRequest = { showFilterMenu = false },
                            containerColor = CrossahColors.Surface
                        ) {
                            for (f in DifficultyFilter.entries) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (f == DifficultyFilter.ALL) "Random (All 30)" else "${f.label} Only",
                                            color = CrossahColors.TextPrimary,
                                            fontWeight = if (ui.filter == f) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    trailingIcon = {
                                        if (ui.filter == f) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = CrossahColors.Primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    },
                                    onClick = {
                                        showFilterMenu = false
                                        viewModel.selectDifficultyFilter(f)
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        text = puzzle.title,
                        color = CrossahColors.TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable { viewModel.toggleRulesDialog(true) }
                    )
                }

                IconButton(
                    onClick = { viewModel.toggleRulesDialog(true) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = "Rules",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // 2. FULL-BLEED DRAG-AND-DROP RIVER STAGE
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                RiverBoard(
                    puzzle = puzzle,
                    gameState = ui.gameState,
                    activeHint = ui.activeHint,
                    onBoardCharacter = viewModel::boardCharacter,
                    onUnboardCharacter = viewModel::unboardCharacter,
                    onCrossTo = viewModel::crossTo,
                    modifier = Modifier.fillMaxSize()
                )

                // Floating non-shifting feedback/hint pill
                val bannerMessage = ui.feedbackBanner ?: ui.activeHint?.message
                val isHint = ui.feedbackBanner == null && ui.activeHint != null
                androidx.compose.animation.AnimatedVisibility(
                    visible = bannerMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp, start = 16.dp, end = 16.dp)
                ) {
                    if (bannerMessage != null) {
                        Surface(
                            modifier = Modifier.clickable {
                                viewModel.dismissFeedback()
                                viewModel.dismissHint()
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = if (isHint) Color(0xFF3A2E0B) else Color(0xFF451414),
                            border = BorderStroke(
                                1.dp,
                                if (isHint) CrossahColors.HintGold else CrossahColors.DangerRed
                            ),
                            shadowElevation = 6.dp
                        ) {
                            Text(
                                text = bannerMessage,
                                color = CrossahColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // 3. MINIMAL BORDERLESS BOTTOM BAR
            Surface(
                color = CrossahColors.Surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = CrossahColors.Hairline, thickness = 1.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CleanIconAction(
                            icon = Icons.AutoMirrored.Rounded.Undo,
                            label = "Undo",
                            enabled = ui.canUndo,
                            onClick = viewModel::undo
                        )
                        CleanIconAction(
                            icon = Icons.Rounded.Refresh,
                            label = "Reset",
                            enabled = ui.gameState.moves > 0 || ui.gameState.boatPassengers.isNotEmpty(),
                            onClick = viewModel::resetPuzzle
                        )
                        CleanIconAction(
                            icon = Icons.Rounded.Lightbulb,
                            label = "Hint",
                            enabled = ui.gameState.status == GameStatus.PLAYING,
                            onClick = viewModel::requestHint
                        )
                        CleanIconAction(
                            icon = Icons.Rounded.GridView,
                            label = "Puzzles",
                            enabled = true,
                            onClick = { viewModel.toggleCatalogSheet(true) }
                        )
                        CleanIconAction(
                            icon = Icons.Rounded.SkipNext,
                            label = "Skip",
                            enabled = true,
                            onClick = viewModel::skipToNextPuzzle
                        )
                    }
                }
            }
        }

        // OVERLAYS
        val status = ui.gameState.status
        if (status is GameStatus.VIOLATION) {
            ViolationOverlayCard(
                violation = status.violation,
                onUndo = viewModel::undo,
                onReset = viewModel::resetPuzzle
            )
        } else if (status == GameStatus.WON) {
            VictoryOverlayCard(
                puzzle = ui.currentPuzzle,
                gameState = ui.gameState,
                optimalSolution = ui.optimalSolution,
                earnedStars = ui.lastEarnedStars,
                onReplay = viewModel::resetPuzzle,
                onNextPuzzle = viewModel::skipToNextPuzzle
            )
        }

        if (ui.showRulesDialog) {
            RulesDialog(
                puzzle = ui.currentPuzzle,
                optimalSolution = ui.optimalSolution,
                onDismiss = { viewModel.toggleRulesDialog(false) }
            )
        }

        if (ui.showCatalogSheet) {
            PuzzleCatalogSheet(
                currentPuzzleId = ui.currentPuzzle.id,
                progressByPuzzleId = ui.progressByPuzzleId,
                onSelectPuzzle = viewModel::selectPuzzleById,
                onDismiss = { viewModel.toggleCatalogSheet(false) }
            )
        }

        if (ui.showDifficultyPrompt) {
            DifficultyPromptOverlay(
                progressByPuzzleId = ui.progressByPuzzleId,
                onSelectDifficulty = viewModel::startWithDifficulty
            )
        }
    }
}

@Composable
private fun CleanIconAction(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val tint = if (enabled) CrossahColors.TextPrimary else CrossahColors.TextSecondary.copy(alpha = 0.35f)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
