package com.crossah.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.crossah.app.R
import com.crossah.app.data.PuzzleCatalog
import com.crossah.app.data.PuzzleProgress
import com.crossah.app.engine.Difficulty
import com.crossah.app.engine.GameState
import com.crossah.app.engine.PuzzleDefinition
import com.crossah.app.engine.RuleViolation
import com.crossah.app.engine.SolutionResult
import com.crossah.app.ui.theme.CrossahColors
import com.crossah.app.ui.theme.badgeColors
import kotlin.random.Random

@Composable
fun DifficultyPromptOverlay(
    progressByPuzzleId: Map<String, PuzzleProgress>,
    onSelectDifficulty: (Difficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    val descriptions = mapOf(
        Difficulty.EASY to "Quick warm-up crossings",
        Difficulty.MEDIUM to "Classic multi-step logic",
        Difficulty.HARD to "Tough rules & island twists"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CrossahColors.Background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
                        contentDescription = "Crossah icon",
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(1.42f)
                    )
                }
                Text(
                    text = "Crossah",
                    color = CrossahColors.TextPrimary,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Choose a difficulty",
                color = CrossahColors.TextSecondary,
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (difficulty in Difficulty.entries) {
                    val puzzles = PuzzleCatalog.byDifficulty(difficulty)
                    val solved = puzzles.count { progressByPuzzleId[it.id]?.solved == true }
                    val (_, fg) = difficulty.badgeColors()

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectDifficulty(difficulty) },
                        shape = RoundedCornerShape(18.dp),
                        color = CrossahColors.Surface,
                        border = BorderStroke(1.dp, CrossahColors.Hairline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    DifficultyBadge(difficulty = difficulty)
                                    Text(
                                        text = "$solved / ${puzzles.size}",
                                        color = CrossahColors.TextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    text = descriptions[difficulty].orEmpty(),
                                    color = CrossahColors.TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = fg,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DifficultyBadge(
    difficulty: Difficulty,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = difficulty.badgeColors()
    Surface(
        modifier = modifier.then(
            if (onClick != null) Modifier.clip(RoundedCornerShape(999.dp)).clickable(onClick = onClick)
            else Modifier
        ),
        shape = RoundedCornerShape(999.dp),
        color = bg
    ) {
        Text(
            text = difficulty.label.uppercase(),
            color = fg,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.8.sp,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ViolationOverlayCard(
    violation: RuleViolation,
    onUndo: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x880F172A)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            shape = RoundedCornerShape(24.dp),
            color = CrossahColors.Surface,
            shadowElevation = 18.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(CrossahColors.DangerSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = "Rule broken",
                        tint = CrossahColors.DangerRed,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Oops!",
                    color = CrossahColors.TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = violation.message,
                    color = CrossahColors.TextSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onReset,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, CrossahColors.Hairline)
                    ) {
                        Text("Restart", color = CrossahColors.TextPrimary)
                    }

                    Button(
                        onClick = onUndo,
                        modifier = Modifier.weight(1.3f),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrossahColors.Primary,
                            contentColor = Color(0xFF082F49)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Undo", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private data class ConfettiParticle(
    val xFraction: Float,
    val startY: Float,
    val speed: Float,
    val radius: Float,
    val color: Color
)

@Composable
fun VictoryOverlayCard(
    puzzle: PuzzleDefinition,
    gameState: GameState,
    optimalSolution: SolutionResult,
    earnedStars: Int,
    onReplay: () -> Unit,
    onNextPuzzle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val particles = remember(puzzle.id, gameState.moves) {
        val colors = listOf(
            CrossahColors.EasyFg,
            CrossahColors.HintGold,
            CrossahColors.Primary,
            Color(0xFFF43F5E),
            Color(0xFF8B5CF6)
        )
        List(38) {
            ConfettiParticle(
                xFraction = Random.nextFloat(),
                startY = Random.nextFloat(),
                speed = 0.5f + Random.nextFloat() * 0.85f,
                radius = 5f + Random.nextFloat() * 6f,
                color = colors[it % colors.size]
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "confetti")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confettiFall"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x880F172A)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            for (p in particles) {
                val y = ((p.startY + progress * p.speed) % 1f) * size.height
                val x = p.xFraction * size.width
                drawCircle(
                    color = p.color.copy(alpha = 0.9f),
                    radius = p.radius,
                    center = Offset(x, y)
                )
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            shape = RoundedCornerShape(26.dp),
            color = CrossahColors.Surface,
            shadowElevation = 20.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DifficultyBadge(difficulty = puzzle.difficulty)
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Solved!",
                    color = CrossahColors.TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = puzzle.title,
                    color = CrossahColors.TextSecondary,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 1..3) {
                        Icon(
                            imageVector = if (i <= earnedStars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = null,
                            tint = if (i <= earnedStars) CrossahColors.HintGold else CrossahColors.Hairline,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                val statSummary = buildString {
                    append("${gameState.moves} moves")
                    if (optimalSolution.isSolvable) append(" (par ${optimalSolution.optimalMoves})")
                    if (puzzle.usesTime && puzzle.maxTime != null) {
                        append("  ·  ${gameState.elapsedTime}m / ${puzzle.maxTime}m")
                    }
                }
                Text(
                    text = statSummary,
                    color = CrossahColors.TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onReplay,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, CrossahColors.Hairline)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = CrossahColors.TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Replay", color = CrossahColors.TextPrimary)
                    }

                    Button(
                        onClick = onNextPuzzle,
                        modifier = Modifier.weight(1.4f),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrossahColors.EasyFg,
                            contentColor = Color(0xFF022C22)
                        )
                    ) {
                        Text("Next", fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RulesDialog(
    puzzle: PuzzleDefinition,
    optimalSolution: SolutionResult,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CrossahColors.Surface,
            shadowElevation = 16.dp
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DifficultyBadge(difficulty = puzzle.difficulty)
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = CrossahColors.TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = puzzle.title,
                    color = CrossahColors.TextPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = puzzle.story,
                    color = CrossahColors.TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                for (rule in puzzle.rulesSummary) {
                    Row(
                        modifier = Modifier.padding(vertical = 3.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("• ", color = CrossahColors.Primary, fontWeight = FontWeight.Bold)
                        Text(
                            text = rule,
                            color = CrossahColors.TextPrimary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }

                if (optimalSolution.isSolvable) {
                    Spacer(modifier = Modifier.height(12.dp))
                    val target = if (puzzle.usesTime && optimalSolution.optimalTime != null) {
                        "Par: ${optimalSolution.optimalMoves} moves · Best: ${optimalSolution.optimalTime}m"
                    } else {
                        "Par: ${optimalSolution.optimalMoves} moves"
                    }
                    Text(
                        text = target,
                        color = CrossahColors.EasyFg,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = null,
                        tint = CrossahColors.TextSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Tap ? anytime to view rules",
                        color = CrossahColors.TextSecondary,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrossahColors.Primary,
                        contentColor = Color(0xFF082F49)
                    )
                ) {
                    Text("Play", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PuzzleCatalogSheet(
    currentPuzzleId: String,
    progressByPuzzleId: Map<String, PuzzleProgress>,
    onSelectPuzzle: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CrossahColors.Surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
        ) {
            val totalSolved = progressByPuzzleId.values.count { it.solved }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Puzzles",
                    color = CrossahColors.TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "$totalSolved / 30 solved",
                    color = CrossahColors.EasyFg,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (difficulty in Difficulty.entries) {
                    val puzzles = PuzzleCatalog.byDifficulty(difficulty)
                    val solvedInGroup = puzzles.count { progressByPuzzleId[it.id]?.solved == true }
                    item(key = "header_${difficulty.name}") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp, bottom = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DifficultyBadge(difficulty = difficulty)
                            Text(
                                text = "$solvedInGroup/${puzzles.size}",
                                color = CrossahColors.TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    items(puzzles, key = { it.id }) { puzzle ->
                        val progress = progressByPuzzleId[puzzle.id]
                        val isCurrent = puzzle.id == currentPuzzleId
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectPuzzle(puzzle.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isCurrent) CrossahColors.SurfaceMuted else CrossahColors.Background,
                            border = if (isCurrent) BorderStroke(1.5.dp, CrossahColors.Primary) else null
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = puzzle.title,
                                        color = CrossahColors.TextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (progress?.solved == true) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Solved",
                                            tint = CrossahColors.EasyFg,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                if (progress?.solved == true) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                        for (i in 1..3) {
                                            Icon(
                                                imageVector = if (i <= progress.stars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                                contentDescription = null,
                                                tint = if (i <= progress.stars) CrossahColors.HintGold else CrossahColors.Hairline,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
