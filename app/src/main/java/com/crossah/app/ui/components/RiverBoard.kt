package com.crossah.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.crossah.app.engine.Bank
import com.crossah.app.engine.CharacterDef
import com.crossah.app.engine.GameEngine
import com.crossah.app.engine.GameState
import com.crossah.app.engine.GameStatus
import com.crossah.app.engine.PuzzleDefinition
import com.crossah.app.ui.HintDisplay
import com.crossah.app.ui.theme.CrossahColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private data class ActiveDrag(
    val character: CharacterDef,
    val fromBoat: Boolean,
    val pointerInRoot: Offset
)

@Composable
fun RiverBoard(
    puzzle: PuzzleDefinition,
    gameState: GameState,
    activeHint: HintDisplay?,
    onBoardCharacter: (String) -> Unit,
    onUnboardCharacter: (String) -> Unit,
    onCrossTo: (Bank) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val dropPaddingPx = with(density) { 30.dp.toPx() }
    val boatCommitThresholdPx = with(density) { 44.dp.toPx() }
    val ghostHalfW = with(density) { 32.dp.toPx() }
    val ghostHalfH = with(density) { 32.dp.toPx() }

    var stageTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }
    var riverBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var boatRestBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    val bankBoundsInRoot = remember { mutableStateMapOf<Bank, Rect>() }

    var activeDrag by remember(puzzle.id, gameState.moves, gameState.boatBank) {
        mutableStateOf<ActiveDrag?>(null)
    }
    var isDraggingBoat by remember(puzzle.id, gameState.moves, gameState.boatBank) {
        mutableStateOf(false)
    }
    var boatDragOffsetY by remember(puzzle.id, gameState.moves, gameState.boatBank) {
        mutableFloatStateOf(0f)
    }

    val scope = rememberCoroutineScope()
    val twoBankBoatFraction = remember(puzzle.id) {
        Animatable(if (gameState.boatBank == Bank.RIGHT) 1f else 0f)
    }
    var twoBankTravelPx by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(puzzle.id, gameState.boatBank) {
        if (!puzzle.hasIsland) {
            val target = if (gameState.boatBank == Bank.RIGHT) 1f else 0f
            twoBankBoatFraction.animateTo(
                targetValue = target,
                animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
            )
        }
    }

    val animatedIslandDragY by animateFloatAsState(
        targetValue = boatDragOffsetY,
        animationSpec = if (isDraggingBoat) {
            tween(durationMillis = 0)
        } else {
            tween(durationMillis = 180, easing = FastOutSlowInEasing)
        },
        label = "islandBoatDrag"
    )

    val violation = (gameState.status as? GameStatus.VIOLATION)?.violation
    val hintPassengerIds = activeHint?.move?.passengers ?: emptySet()
    val hintTargetBank = activeHint?.move?.to
    val isPlaying = gameState.status == GameStatus.PLAYING

    fun resolveBoatTarget(currentOffsetY: Float): Bank? {
        val otherBanks = puzzle.availableBanks.filter { it != gameState.boatBank }
        if (!puzzle.hasIsland) {
            val target = otherBanks.firstOrNull() ?: return null
            val draggedRightDirection =
                (gameState.boatBank == Bank.LEFT && currentOffsetY >= boatCommitThresholdPx) ||
                    (gameState.boatBank == Bank.RIGHT && currentOffsetY <= -boatCommitThresholdPx)
            return if (draggedRightDirection) target else null
        } else {
            if (abs(currentOffsetY) < boatCommitThresholdPx) return null
            val draggedCenterY = boatRestBoundsInRoot.center.y + currentOffsetY
            return otherBanks.minByOrNull { bank ->
                val rect = bankBoundsInRoot[bank] ?: return@minByOrNull Float.MAX_VALUE
                abs(draggedCenterY - rect.center.y)
            }
        }
    }

    // Determine which destination bank the dragged boat is currently targeting
    val hoveredBoatTarget: Bank? = if (isDraggingBoat) resolveBoatTarget(boatDragOffsetY) else null

    val isHoveringBoat = activeDrag?.let { drag ->
        !drag.fromBoat && boatRestBoundsInRoot.inflate(dropPaddingPx).contains(drag.pointerInRoot)
    } == true

    val isHoveringActiveBank = activeDrag?.let { drag ->
        drag.fromBoat && !boatRestBoundsInRoot.contains(drag.pointerInRoot)
    } == true

    val compactTokens = puzzle.characters.size >= 6

    val onBoatDragStart: () -> Unit = {
        if (isPlaying) {
            isDraggingBoat = true
            boatDragOffsetY = 0f
        }
    }
    val onBoatDragDelta: (Float) -> Unit = { dy ->
        if (isDraggingBoat) {
            if (!puzzle.hasIsland) {
                val baseFraction = if (gameState.boatBank == Bank.RIGHT) 1f else 0f
                val travel = twoBankTravelPx.coerceAtLeast(1f)
                val minOffset = -baseFraction * travel
                val maxOffset = (1f - baseFraction) * travel
                boatDragOffsetY = (boatDragOffsetY + dy).coerceIn(minOffset, maxOffset)
                val nextFraction = (baseFraction + boatDragOffsetY / travel).coerceIn(0f, 1f)
                scope.launch { twoBankBoatFraction.snapTo(nextFraction) }
            } else {
                val minOffset = (riverBoundsInRoot.top - boatRestBoundsInRoot.top - dropPaddingPx).coerceAtMost(0f)
                val maxOffset = (riverBoundsInRoot.bottom - boatRestBoundsInRoot.bottom + dropPaddingPx).coerceAtLeast(0f)
                boatDragOffsetY = (boatDragOffsetY + dy).coerceIn(minOffset, maxOffset)
            }
        }
    }
    val onBoatDragEnd: () -> Unit = {
        val target = resolveBoatTarget(boatDragOffsetY)
        val baseFraction = if (gameState.boatBank == Bank.RIGHT) 1f else 0f
        isDraggingBoat = false
        boatDragOffsetY = 0f
        if (target != null) {
            onCrossTo(target)
        }
        if (!puzzle.hasIsland) {
            // If crossing was blocked or didn't commit, smoothly settle back without bounce
            scope.launch {
                val desired = if (target != null &&
                    GameEngine.validateBoatForCrossing(puzzle, gameState, target) == null
                ) {
                    if (target == Bank.RIGHT) 1f else 0f
                } else {
                    baseFraction
                }
                twoBankBoatFraction.animateTo(
                    targetValue = desired,
                    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
                )
            }
        }
    }
    val onBoatDragCancel: () -> Unit = {
        val baseFraction = if (gameState.boatBank == Bank.RIGHT) 1f else 0f
        isDraggingBoat = false
        boatDragOffsetY = 0f
        if (!puzzle.hasIsland) {
            scope.launch {
                twoBankBoatFraction.animateTo(
                    targetValue = baseFraction,
                    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                stageTopLeftInRoot = coords.positionInRoot()
            }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. START SHORE (TOP)
            ShoreBank(
                isTopShore = true,
                characters = gameState.charactersOnBank(Bank.LEFT)
                    .mapNotNull { puzzle.characterMap[it] },
                puzzle = puzzle,
                isBoatDockedHere = gameState.boatBank == Bank.LEFT,
                isPlaying = isPlaying,
                isDropHighlight = (isHoveringActiveBank && gameState.boatBank == Bank.LEFT) ||
                    hoveredBoatTarget == Bank.LEFT,
                isBoatDropLabel = hoveredBoatTarget == Bank.LEFT,
                isHintTarget = hintTargetBank == Bank.LEFT,
                violatingIds = if (violation?.bank == Bank.LEFT) violation.involvedIds else emptySet(),
                hintIds = if (gameState.boatBank == Bank.LEFT) hintPassengerIds else emptySet(),
                draggingCharId = activeDrag?.character?.id,
                compact = compactTokens,
                onBoundsChanged = { bankBoundsInRoot[Bank.LEFT] = it },
                onStartDrag = { char, rootPos ->
                    activeDrag = ActiveDrag(char, fromBoat = false, pointerInRoot = rootPos)
                },
                onDragDelta = { delta ->
                    activeDrag = activeDrag?.let { it.copy(pointerInRoot = it.pointerInRoot + delta) }
                },
                onEndDrag = {
                    val drag = activeDrag
                    activeDrag = null
                    if (drag != null && boatRestBoundsInRoot.inflate(dropPaddingPx).contains(drag.pointerInRoot)) {
                        onBoardCharacter(drag.character.id)
                    }
                },
                onCancelDrag = { activeDrag = null }
            )

            // 2. OPEN RIVER (MIDDLE)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .onGloballyPositioned { riverBoundsInRoot = it.boundsInRoot() }
            ) {
                AnimatedRiverWater(modifier = Modifier.fillMaxSize())

                if (puzzle.hasIsland) {
                    // Guaranteed non-overlapping 3-lane Column for Island puzzles
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 10.dp, horizontal = 14.dp)
                            .animateContentSize(
                                animationSpec = tween(
                                    durationMillis = 180,
                                    easing = FastOutSlowInEasing
                                )
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top water lane (Boat docks here when at Start Bank)
                        if (gameState.boatBank == Bank.LEFT) {
                            SculptedBoat(
                                puzzle = puzzle,
                                gameState = gameState,
                                isPlaying = isPlaying,
                                isDraggingFromBank = activeDrag?.fromBoat == false,
                                isHoveringBoat = isHoveringBoat,
                                isDraggingBoat = isDraggingBoat,
                                boatDragOffsetY = animatedIslandDragY,
                                draggingCharId = activeDrag?.character?.id,
                                onBoatRestBoundsChanged = { boatRestBoundsInRoot = it },
                                onStartDragFromBoat = { char, rootPos ->
                                    activeDrag = ActiveDrag(char, fromBoat = true, pointerInRoot = rootPos)
                                },
                                onDragDelta = { delta ->
                                    activeDrag = activeDrag?.let {
                                        it.copy(pointerInRoot = it.pointerInRoot + delta)
                                    }
                                },
                                onEndDragFromBoat = {
                                    val drag = activeDrag
                                    activeDrag = null
                                    if (drag != null && !boatRestBoundsInRoot.contains(drag.pointerInRoot)) {
                                        onUnboardCharacter(drag.character.id)
                                    }
                                },
                                onCancelCharDrag = { activeDrag = null },
                                onBoatDragStart = onBoatDragStart,
                                onBoatDragDelta = onBoatDragDelta,
                                onBoatDragEnd = onBoatDragEnd,
                                onBoatDragCancel = onBoatDragCancel
                            )
                        } else {
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        // Center Island — ALWAYS 100% visible, NEVER covered by docked boat
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            MidRiverIsland(
                                characters = gameState.charactersOnBank(Bank.ISLAND)
                                    .mapNotNull { puzzle.characterMap[it] },
                                puzzle = puzzle,
                                isBoatDockedHere = gameState.boatBank == Bank.ISLAND,
                                isPlaying = isPlaying,
                                isDropHighlight = (isHoveringActiveBank && gameState.boatBank == Bank.ISLAND) ||
                                    hoveredBoatTarget == Bank.ISLAND,
                                isBoatDropLabel = hoveredBoatTarget == Bank.ISLAND,
                                isHintTarget = hintTargetBank == Bank.ISLAND,
                                violatingIds = if (violation?.bank == Bank.ISLAND) violation.involvedIds else emptySet(),
                                hintIds = if (gameState.boatBank == Bank.ISLAND) hintPassengerIds else emptySet(),
                                draggingCharId = activeDrag?.character?.id,
                                onBoundsChanged = { bankBoundsInRoot[Bank.ISLAND] = it },
                                onStartDrag = { char, rootPos ->
                                    activeDrag = ActiveDrag(char, fromBoat = false, pointerInRoot = rootPos)
                                },
                                onDragDelta = { delta ->
                                    activeDrag = activeDrag?.let {
                                        it.copy(pointerInRoot = it.pointerInRoot + delta)
                                    }
                                },
                                onEndDrag = {
                                    val drag = activeDrag
                                    activeDrag = null
                                    if (drag != null && boatRestBoundsInRoot.inflate(dropPaddingPx)
                                            .contains(drag.pointerInRoot)
                                    ) {
                                        onBoardCharacter(drag.character.id)
                                    }
                                },
                                onCancelDrag = { activeDrag = null }
                            )

                            if (gameState.boatBank == Bank.ISLAND) {
                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .height(10.dp)
                                        .background(CrossahColors.BoatWood)
                                )
                                SculptedBoat(
                                    puzzle = puzzle,
                                    gameState = gameState,
                                    isPlaying = isPlaying,
                                    isDraggingFromBank = activeDrag?.fromBoat == false,
                                    isHoveringBoat = isHoveringBoat,
                                    isDraggingBoat = isDraggingBoat,
                                    boatDragOffsetY = animatedIslandDragY,
                                    draggingCharId = activeDrag?.character?.id,
                                    onBoatRestBoundsChanged = { boatRestBoundsInRoot = it },
                                    onStartDragFromBoat = { char, rootPos ->
                                        activeDrag = ActiveDrag(char, fromBoat = true, pointerInRoot = rootPos)
                                    },
                                    onDragDelta = { delta ->
                                        activeDrag = activeDrag?.let {
                                            it.copy(pointerInRoot = it.pointerInRoot + delta)
                                        }
                                    },
                                    onEndDragFromBoat = {
                                        val drag = activeDrag
                                        activeDrag = null
                                        if (drag != null && !boatRestBoundsInRoot.contains(drag.pointerInRoot)) {
                                            onUnboardCharacter(drag.character.id)
                                        }
                                    },
                                    onCancelCharDrag = { activeDrag = null },
                                    onBoatDragStart = onBoatDragStart,
                                    onBoatDragDelta = onBoatDragDelta,
                                    onBoatDragEnd = onBoatDragEnd,
                                    onBoatDragCancel = onBoatDragCancel
                                )
                            }
                        }

                        // Bottom water lane (Boat docks here when at Goal Bank)
                        if (gameState.boatBank == Bank.RIGHT) {
                            SculptedBoat(
                                puzzle = puzzle,
                                gameState = gameState,
                                isPlaying = isPlaying,
                                isDraggingFromBank = activeDrag?.fromBoat == false,
                                isHoveringBoat = isHoveringBoat,
                                isDraggingBoat = isDraggingBoat,
                                boatDragOffsetY = animatedIslandDragY,
                                draggingCharId = activeDrag?.character?.id,
                                onBoatRestBoundsChanged = { boatRestBoundsInRoot = it },
                                onStartDragFromBoat = { char, rootPos ->
                                    activeDrag = ActiveDrag(char, fromBoat = true, pointerInRoot = rootPos)
                                },
                                onDragDelta = { delta ->
                                    activeDrag = activeDrag?.let {
                                        it.copy(pointerInRoot = it.pointerInRoot + delta)
                                    }
                                },
                                onEndDragFromBoat = {
                                    val drag = activeDrag
                                    activeDrag = null
                                    if (drag != null && !boatRestBoundsInRoot.contains(drag.pointerInRoot)) {
                                        onUnboardCharacter(drag.character.id)
                                    }
                                },
                                onCancelCharDrag = { activeDrag = null },
                                onBoatDragStart = onBoatDragStart,
                                onBoatDragDelta = onBoatDragDelta,
                                onBoatDragEnd = onBoatDragEnd,
                                onBoatDragCancel = onBoatDragCancel
                            )
                        } else {
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                } else {
                    // Open 2-bank river: Boat smoothly glides top <-> bottom AND drags with finger (zero bounce)
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        val boatHeight = 90.dp
                        val travel = (maxHeight - boatHeight).coerceAtLeast(0.dp)
                        twoBankTravelPx = with(density) { travel.toPx() }.coerceAtLeast(1f)
                        SculptedBoat(
                            puzzle = puzzle,
                            gameState = gameState,
                            isPlaying = isPlaying,
                            isDraggingFromBank = activeDrag?.fromBoat == false,
                            isHoveringBoat = isHoveringBoat,
                            isDraggingBoat = isDraggingBoat,
                            boatDragOffsetY = 0f,
                            draggingCharId = activeDrag?.character?.id,
                            onBoatRestBoundsChanged = { boatRestBoundsInRoot = it },
                            onStartDragFromBoat = { char, rootPos ->
                                activeDrag = ActiveDrag(char, fromBoat = true, pointerInRoot = rootPos)
                            },
                            onDragDelta = { delta ->
                                activeDrag = activeDrag?.let {
                                    it.copy(pointerInRoot = it.pointerInRoot + delta)
                                }
                            },
                            onEndDragFromBoat = {
                                val drag = activeDrag
                                activeDrag = null
                                if (drag != null && !boatRestBoundsInRoot.contains(drag.pointerInRoot)) {
                                    onUnboardCharacter(drag.character.id)
                                }
                            },
                            onCancelCharDrag = { activeDrag = null },
                            onBoatDragStart = onBoatDragStart,
                            onBoatDragDelta = onBoatDragDelta,
                            onBoatDragEnd = onBoatDragEnd,
                            onBoatDragCancel = onBoatDragCancel,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = travel * twoBankBoatFraction.value)
                        )
                    }
                }
            }

            // 3. GOAL SHORE (BOTTOM)
            val goalChars = gameState.charactersOnBank(Bank.RIGHT)
                .mapNotNull { puzzle.characterMap[it] }
            ShoreBank(
                isTopShore = false,
                characters = goalChars,
                puzzle = puzzle,
                isBoatDockedHere = gameState.boatBank == Bank.RIGHT,
                isPlaying = isPlaying,
                isDropHighlight = (isHoveringActiveBank && gameState.boatBank == Bank.RIGHT) ||
                    hoveredBoatTarget == Bank.RIGHT,
                isBoatDropLabel = hoveredBoatTarget == Bank.RIGHT,
                isHintTarget = hintTargetBank == Bank.RIGHT,
                violatingIds = if (violation?.bank == Bank.RIGHT) violation.involvedIds else emptySet(),
                hintIds = if (gameState.boatBank == Bank.RIGHT) hintPassengerIds else emptySet(),
                draggingCharId = activeDrag?.character?.id,
                compact = compactTokens,
                onBoundsChanged = { bankBoundsInRoot[Bank.RIGHT] = it },
                onStartDrag = { char, rootPos ->
                    activeDrag = ActiveDrag(char, fromBoat = false, pointerInRoot = rootPos)
                },
                onDragDelta = { delta ->
                    activeDrag = activeDrag?.let { it.copy(pointerInRoot = it.pointerInRoot + delta) }
                },
                onEndDrag = {
                    val drag = activeDrag
                    activeDrag = null
                    if (drag != null && boatRestBoundsInRoot.inflate(dropPaddingPx).contains(drag.pointerInRoot)) {
                        onBoardCharacter(drag.character.id)
                    }
                },
                onCancelDrag = { activeDrag = null }
            )
        }

        // FLOATING CHARACTER DRAG GHOST
        val currentDrag = activeDrag
        if (currentDrag != null) {
            val localPos = currentDrag.pointerInRoot - stageTopLeftInRoot
            CharacterToken(
                character = currentDrag.character,
                showWeight = puzzle.usesWeight,
                showTime = puzzle.usesTime,
                showRowerBadge = puzzle.hasNonRowers,
                isDraggable = true,
                isFloatingGhost = true,
                compact = compactTokens,
                modifier = Modifier
                    .zIndex(50f)
                    .offset {
                        IntOffset(
                            (localPos.x - ghostHalfW).roundToInt(),
                            (localPos.y - ghostHalfH).roundToInt()
                        )
                    }
            )
        }
    }
}

@Composable
private fun AnimatedRiverWater(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "waterWaves")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    CrossahColors.WaterTop,
                    CrossahColors.WaterMid,
                    CrossahColors.WaterDeep
                )
            )
        )

        val rows = 6
        for (row in 0 until rows) {
            val yBase = size.height * (row + 0.5f) / rows
            val phaseOffset = wavePhase + row * 1.25f
            val path = Path()
            val step = 22f
            var x = 0f
            path.moveTo(0f, yBase + sin(phaseOffset) * 3.5f)
            while (x <= size.width + step) {
                val y = yBase + sin((x / 65f) + phaseOffset) * 3.5f
                path.lineTo(x, y)
                x += step
            }
            drawPath(
                path = path,
                color = CrossahColors.WaterRipple,
                style = Stroke(width = 2.5f, cap = StrokeCap.Round)
            )
        }
    }
}

private data class SandFleck(
    val xFrac: Float,
    val yFrac: Float,
    val radius: Float,
    val alpha: Float,
    val isDark: Boolean
)

private fun generateSandFlecks(seed: Int, count: Int): List<SandFleck> {
    val rng = Random(seed)
    return List(count) {
        SandFleck(
            xFrac = rng.nextFloat(),
            yFrac = rng.nextFloat(),
            radius = 1.4f + rng.nextFloat() * 2.4f,
            alpha = 0.16f + rng.nextFloat() * 0.24f,
            isDark = rng.nextFloat() < 0.72f
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShoreBank(
    isTopShore: Boolean,
    characters: List<CharacterDef>,
    puzzle: PuzzleDefinition,
    isBoatDockedHere: Boolean,
    isPlaying: Boolean,
    isDropHighlight: Boolean,
    isBoatDropLabel: Boolean,
    isHintTarget: Boolean,
    violatingIds: Set<String>,
    hintIds: Set<String>,
    draggingCharId: String?,
    compact: Boolean,
    onBoundsChanged: (Rect) -> Unit,
    onStartDrag: (CharacterDef, Offset) -> Unit,
    onDragDelta: (Offset) -> Unit,
    onEndDrag: () -> Unit,
    onCancelDrag: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            violatingIds.isNotEmpty() -> CrossahColors.DangerSoft
            isDropHighlight -> CrossahColors.SandShoreActive
            else -> CrossahColors.SandShore
        },
        label = "shoreBg"
    )

    val flecks = remember(isTopShore) {
        generateSandFlecks(seed = if (isTopShore) 101 else 202, count = 110)
    }

    val topOrBottomAccent = when {
        isDropHighlight -> CrossahColors.DropGlow
        isHintTarget -> CrossahColors.HintGold
        else -> Color.Transparent
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                val gradientColors = if (violatingIds.isNotEmpty()) {
                    listOf(bgColor, bgColor)
                } else if (isTopShore) {
                    listOf(bgColor, CrossahColors.SandShoreWarm)
                } else {
                    listOf(CrossahColors.SandShoreWarm, bgColor)
                }
                drawRect(brush = Brush.verticalGradient(gradientColors))

                // Subtle golden sand texture flecks
                for (f in flecks) {
                    drawCircle(
                        color = (if (f.isDark) CrossahColors.SandFleckDark else CrossahColors.SandFleckLight)
                            .copy(alpha = f.alpha),
                        radius = f.radius,
                        center = Offset(f.xFrac * size.width, f.yFrac * size.height)
                    )
                }

                // Wet-sand shoreline trim meeting the water
                val edgeY = if (isTopShore) size.height - 3f else 3f
                drawLine(
                    color = CrossahColors.SandShoreEdge,
                    start = Offset(0f, edgeY),
                    end = Offset(size.width, edgeY),
                    strokeWidth = 6f
                )
            }
            .then(
                if (topOrBottomAccent != Color.Transparent) {
                    Modifier.border(2.dp, topOrBottomAccent)
                } else Modifier
            )
            .onGloballyPositioned { onBoundsChanged(it.boundsInRoot()) }
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .heightIn(min = 86.dp)
    ) {
        if (characters.isEmpty()) {
            if (isBoatDropLabel) {
                Text(
                    text = "Release to dock",
                    color = CrossahColors.DropGlow,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            } else {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                )
            }
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (char in characters) {
                    val canDrag = isBoatDockedHere && isPlaying
                    DraggableTokenWrapper(
                        character = char,
                        canDrag = canDrag,
                        onStartDrag = onStartDrag,
                        onDragDelta = onDragDelta,
                        onEndDrag = onEndDrag,
                        onCancelDrag = onCancelDrag
                    ) {
                        CharacterToken(
                            character = char,
                            showWeight = puzzle.usesWeight,
                            showTime = puzzle.usesTime,
                            showRowerBadge = puzzle.hasNonRowers,
                            isDraggable = canDrag,
                            isBeingDragged = draggingCharId == char.id,
                            isHintHighlighted = char.id in hintIds,
                            isViolating = char.id in violatingIds,
                            compact = compact
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MidRiverIsland(
    characters: List<CharacterDef>,
    puzzle: PuzzleDefinition,
    isBoatDockedHere: Boolean,
    isPlaying: Boolean,
    isDropHighlight: Boolean,
    isBoatDropLabel: Boolean,
    isHintTarget: Boolean,
    violatingIds: Set<String>,
    hintIds: Set<String>,
    draggingCharId: String?,
    onBoundsChanged: (Rect) -> Unit,
    onStartDrag: (CharacterDef, Offset) -> Unit,
    onDragDelta: (Offset) -> Unit,
    onEndDrag: () -> Unit,
    onCancelDrag: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            violatingIds.isNotEmpty() -> CrossahColors.DangerSoft
            isDropHighlight -> CrossahColors.IslandSandActive
            else -> CrossahColors.IslandSand
        },
        label = "islandBg"
    )

    val borderColor = when {
        violatingIds.isNotEmpty() -> CrossahColors.DangerRed
        isDropHighlight -> CrossahColors.DropGlow
        isHintTarget -> CrossahColors.HintGold
        isBoatDockedHere -> CrossahColors.IslandEdge
        else -> CrossahColors.IslandEdge.copy(alpha = 0.55f)
    }

    val islandFlecks = remember { generateSandFlecks(seed = 303, count = 65) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { onBoundsChanged(it.boundsInRoot()) },
        shape = RoundedCornerShape(28.dp),
        color = bgColor,
        border = BorderStroke(
            width = if (isBoatDockedHere || isDropHighlight || isHintTarget) 2.5.dp else 1.5.dp,
            color = borderColor
        ),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .drawBehind {
                    for (f in islandFlecks) {
                        drawCircle(
                            color = (if (f.isDark) CrossahColors.SandFleckDark else CrossahColors.SandFleckLight)
                                .copy(alpha = f.alpha),
                            radius = f.radius,
                            center = Offset(f.xFrac * size.width, f.yFrac * size.height)
                        )
                    }
                }
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .heightIn(min = 76.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isBoatDropLabel) "RELEASE TO DOCK AT ISLAND" else "ISLAND",
                color = if (isBoatDropLabel) CrossahColors.DropGlow else CrossahColors.SandShoreLabel,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.1.sp
            )
            Spacer(modifier = Modifier.height(5.dp))
            if (characters.isEmpty()) {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (char in characters) {
                        val canDrag = isBoatDockedHere && isPlaying
                        DraggableTokenWrapper(
                            character = char,
                            canDrag = canDrag,
                            onStartDrag = onStartDrag,
                            onDragDelta = onDragDelta,
                            onEndDrag = onEndDrag,
                            onCancelDrag = onCancelDrag
                        ) {
                            CharacterToken(
                                character = char,
                                showWeight = puzzle.usesWeight,
                                showTime = puzzle.usesTime,
                                showRowerBadge = puzzle.hasNonRowers,
                                isDraggable = canDrag,
                                isBeingDragged = draggingCharId == char.id,
                                isHintHighlighted = char.id in hintIds,
                                isViolating = char.id in violatingIds,
                                compact = true
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SculptedBoat(
    puzzle: PuzzleDefinition,
    gameState: GameState,
    isPlaying: Boolean,
    isDraggingFromBank: Boolean,
    isHoveringBoat: Boolean,
    isDraggingBoat: Boolean,
    boatDragOffsetY: Float,
    draggingCharId: String?,
    onBoatRestBoundsChanged: (Rect) -> Unit,
    onStartDragFromBoat: (CharacterDef, Offset) -> Unit,
    onDragDelta: (Offset) -> Unit,
    onEndDragFromBoat: () -> Unit,
    onCancelCharDrag: () -> Unit,
    onBoatDragStart: () -> Unit,
    onBoatDragDelta: (Float) -> Unit,
    onBoatDragEnd: () -> Unit,
    onBoatDragCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val passengers = gameState.boatPassengers.mapNotNull { puzzle.characterMap[it] }
    val currentWeight = GameEngine.currentBoatWeight(puzzle, gameState.boatPassengers)
    val isOverWeight = puzzle.maxBoatWeight != null && currentWeight > puzzle.maxBoatWeight
    val tripTime = GameEngine.currentTripTime(puzzle, gameState.boatPassengers)
    val isOverTime = puzzle.maxTime != null && tripTime > 0 && (gameState.elapsedTime + tripTime > puzzle.maxTime)
    val canSail = puzzle.availableBanks
        .filter { it != gameState.boatBank }
        .any { GameEngine.validateBoatForCrossing(puzzle, gameState, it) == null }

    val rimColor by animateColorAsState(
        targetValue = when {
            isOverWeight || isOverTime -> CrossahColors.DangerRed
            isDraggingBoat || isHoveringBoat -> CrossahColors.DropGlow
            isDraggingFromBank -> CrossahColors.HintGold
            canSail -> Color(0xFFFDBA74)
            else -> CrossahColors.BoatRim
        },
        label = "boatRim"
    )

    val dragDirectionIcon = when {
        puzzle.hasIsland && gameState.boatBank == Bank.ISLAND -> Icons.Rounded.UnfoldMore
        gameState.boatBank == Bank.LEFT -> Icons.Rounded.KeyboardArrowDown
        else -> Icons.Rounded.KeyboardArrowUp
    }

    val latestBoatDragStart by rememberUpdatedState(onBoatDragStart)
    val latestBoatDragDelta by rememberUpdatedState(onBoatDragDelta)
    val latestBoatDragEnd by rememberUpdatedState(onBoatDragEnd)
    val latestBoatDragCancel by rememberUpdatedState(onBoatDragCancel)
    val isHighlightedHull = isHoveringBoat || isDraggingFromBank || isDraggingBoat

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .zIndex(if (isDraggingBoat) 30f else 1f)
            .onGloballyPositioned { coords ->
                if (!isDraggingBoat) {
                    onBoatRestBoundsChanged(coords.boundsInRoot())
                }
            }
            .offset { IntOffset(0, boatDragOffsetY.roundToInt()) }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .pointerInput(puzzle.id, gameState.boatBank, isPlaying) {
                    if (!isPlaying) return@pointerInput
                    detectDragGestures(
                        onDragStart = { latestBoatDragStart() },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            latestBoatDragDelta(dragAmount.y)
                        },
                        onDragEnd = { latestBoatDragEnd() },
                        onDragCancel = { latestBoatDragCancel() }
                    )
                }
                .drawBehind {
                    val w = size.width
                    val h = size.height
                    val midY = h / 2f
                    val prow = (h * 0.42f).coerceAtMost(w * 0.2f)

                    // Classic top-down wooden rowboat hull path
                    fun buildHullPath(inset: Float = 0f, dy: Float = 0f): Path {
                        val left = inset
                        val right = w - inset
                        val top = inset + dy
                        val bottom = h - inset + dy
                        val p = (prow - inset * 0.5f).coerceAtLeast(8f)
                        return Path().apply {
                            moveTo(left, midY + dy)
                            cubicTo(
                                left + p * 0.35f, top,
                                left + p * 1.15f, top,
                                left + p * 1.6f, top
                            )
                            lineTo(right - p * 1.6f, top)
                            cubicTo(
                                right - p * 1.15f, top,
                                right - p * 0.35f, top,
                                right, midY + dy
                            )
                            cubicTo(
                                right - p * 0.35f, bottom,
                                right - p * 1.15f, bottom,
                                right - p * 1.6f, bottom
                            )
                            lineTo(left + p * 1.6f, bottom)
                            cubicTo(
                                left + p * 1.15f, bottom,
                                left + p * 0.35f, bottom,
                                left, midY + dy
                            )
                            close()
                        }
                    }

                    // 1. Water drop shadow under hull
                    val shadowPath = buildHullPath(inset = 0f, dy = if (isDraggingBoat) 12f else 6f)
                    drawPath(path = shadowPath, color = Color(0x3D000000))

                    // 2. Outer wooden hull fill
                    val hullPath = buildHullPath(inset = 0f)
                    drawPath(
                        path = hullPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                CrossahColors.BoatWoodInner,
                                CrossahColors.BoatWood,
                                CrossahColors.BoatWoodDark
                            )
                        )
                    )

                    // 3. Wood planks, ribs, and bow/stern deck caps clipped inside hull
                    clipPath(hullPath) {
                        val plankCount = 5
                        for (i in 1 until plankCount) {
                            val py = h * i / plankCount
                            drawLine(
                                color = CrossahColors.BoatWoodDark.copy(alpha = 0.55f),
                                start = Offset(0f, py),
                                end = Offset(w, py),
                                strokeWidth = 2f
                            )
                        }
                        val innerDeck = buildHullPath(inset = 8f)
                        drawPath(
                            path = innerDeck,
                            color = CrossahColors.BoatWoodDark.copy(alpha = 0.32f)
                        )
                        drawRect(
                            color = CrossahColors.BoatWoodInner.copy(alpha = 0.65f),
                            topLeft = Offset(0f, 0f),
                            size = Size(prow * 1.1f, h)
                        )
                        drawRect(
                            color = CrossahColors.BoatWoodInner.copy(alpha = 0.65f),
                            topLeft = Offset(w - prow * 1.1f, 0f),
                            size = Size(prow * 1.1f, h)
                        )
                        drawLine(
                            color = CrossahColors.BoatWoodDark.copy(alpha = 0.7f),
                            start = Offset(prow * 1.1f, 0f),
                            end = Offset(prow * 1.1f, h),
                            strokeWidth = 2.5f
                        )
                        drawLine(
                            color = CrossahColors.BoatWoodDark.copy(alpha = 0.7f),
                            start = Offset(w - prow * 1.1f, 0f),
                            end = Offset(w - prow * 1.1f, h),
                            strokeWidth = 2.5f
                        )
                    }

                    // 4. Sculpted gunwale rim outline
                    drawPath(
                        path = hullPath,
                        color = rimColor,
                        style = Stroke(
                            width = if (isHighlightedHull) 7f else 5f,
                            join = StrokeJoin.Round
                        )
                    )
                }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = dragDirectionIcon,
                    contentDescription = "Drag boat",
                    tint = if (canSail) Color.White else Color(0x66FED7AA),
                    modifier = Modifier.size(18.dp)
                )

                for (slotIdx in 0 until puzzle.boatCapacity) {
                    val passenger = passengers.getOrNull(slotIdx)
                    if (passenger != null) {
                        SmartBoatPassengerWrapper(
                            character = passenger,
                            boatBank = gameState.boatBank,
                            canDrag = isPlaying,
                            onStartCharDrag = onStartDragFromBoat,
                            onCharDragDelta = onDragDelta,
                            onEndCharDrag = onEndDragFromBoat,
                            onCancelCharDrag = onCancelCharDrag,
                            onStartBoatDrag = onBoatDragStart,
                            onBoatDragDelta = onBoatDragDelta,
                            onEndBoatDrag = onBoatDragEnd,
                            onCancelBoatDrag = onBoatDragCancel
                        ) {
                            CharacterToken(
                                character = passenger,
                                showWeight = puzzle.usesWeight,
                                showTime = puzzle.usesTime,
                                showRowerBadge = puzzle.hasNonRowers,
                                isDraggable = isPlaying,
                                isBeingDragged = draggingCharId == passenger.id,
                                onDarkSurface = true,
                                compact = true
                            )
                        }
                    } else {
                        EmptyBoatSeat(isHovering = isHoveringBoat)
                    }
                }

                Icon(
                    imageVector = dragDirectionIcon,
                    contentDescription = "Drag boat",
                    tint = if (canSail) Color.White else Color(0x66FED7AA),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Subtle pill under the boat for weight/time puzzles
        val badgeText = when {
            puzzle.maxBoatWeight != null -> "${currentWeight} / ${puzzle.maxBoatWeight} kg"
            puzzle.maxTime != null -> if (tripTime > 0) {
                "${gameState.elapsedTime} + ${tripTime}m / ${puzzle.maxTime}m"
            } else {
                "${gameState.elapsedTime} / ${puzzle.maxTime}m"
            }
            else -> null
        }
        if (badgeText != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (isOverWeight || isOverTime) CrossahColors.DangerRed else Color(0xCC0F172A)
            ) {
                Text(
                    text = badgeText,
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyBoatSeat(isHovering: Boolean) {
    val strokeColor = if (isHovering) CrossahColors.DropGlow else Color(0x88FED7AA)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(46.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0x28000000),
                radius = size.minDimension / 2f
            )
            drawCircle(
                color = strokeColor,
                radius = size.minDimension / 2f - 2f,
                style = Stroke(
                    width = 3.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
            )
        }
    }
}

@Composable
private fun SmartBoatPassengerWrapper(
    character: CharacterDef,
    boatBank: Bank,
    canDrag: Boolean,
    onStartCharDrag: (CharacterDef, Offset) -> Unit,
    onCharDragDelta: (Offset) -> Unit,
    onEndCharDrag: () -> Unit,
    onCancelCharDrag: () -> Unit,
    onStartBoatDrag: () -> Unit,
    onBoatDragDelta: (Float) -> Unit,
    onEndBoatDrag: () -> Unit,
    onCancelBoatDrag: () -> Unit,
    content: @Composable () -> Unit
) {
    var topLeftInRoot by remember { mutableStateOf(Offset.Zero) }
    val latestStartCharDrag by rememberUpdatedState(onStartCharDrag)
    val latestCharDragDelta by rememberUpdatedState(onCharDragDelta)
    val latestEndCharDrag by rememberUpdatedState(onEndCharDrag)
    val latestCancelCharDrag by rememberUpdatedState(onCancelCharDrag)
    val latestStartBoatDrag by rememberUpdatedState(onStartBoatDrag)
    val latestBoatDragDelta by rememberUpdatedState(onBoatDragDelta)
    val latestEndBoatDrag by rememberUpdatedState(onEndBoatDrag)
    val latestCancelBoatDrag by rememberUpdatedState(onCancelBoatDrag)

    Box(
        modifier = Modifier
            .onGloballyPositioned { coords ->
                topLeftInRoot = coords.positionInRoot()
            }
            .pointerInput(character.id, boatBank, canDrag) {
                if (!canDrag) return@pointerInput
                var mode = 0 // 0 = undecided, 1 = dragging character out, 2 = dragging boat across
                var startRootOffset = Offset.Zero
                var accum = Offset.Zero

                detectDragGestures(
                    onDragStart = { localOffset ->
                        mode = 0
                        accum = Offset.Zero
                        startRootOffset = topLeftInRoot + localOffset
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        if (mode == 0) {
                            accum += dragAmount
                            if (abs(accum.y) > 8f || abs(accum.x) > 8f) {
                                val draggingIntoRiver = when (boatBank) {
                                    Bank.LEFT -> accum.y > 4f && abs(accum.y) >= abs(accum.x)
                                    Bank.RIGHT -> accum.y < -4f && abs(accum.y) >= abs(accum.x)
                                    Bank.ISLAND -> accum.y > 4f && abs(accum.y) >= abs(accum.x)
                                }
                                if (draggingIntoRiver) {
                                    mode = 2
                                    latestStartBoatDrag()
                                    latestBoatDragDelta(accum.y)
                                } else {
                                    mode = 1
                                    latestStartCharDrag(character, startRootOffset + accum)
                                }
                            }
                        } else if (mode == 1) {
                            latestCharDragDelta(dragAmount)
                        } else if (mode == 2) {
                            latestBoatDragDelta(dragAmount.y)
                        }
                    },
                    onDragEnd = {
                        when (mode) {
                            1 -> latestEndCharDrag()
                            2 -> latestEndBoatDrag()
                        }
                        mode = 0
                    },
                    onDragCancel = {
                        when (mode) {
                            1 -> latestCancelCharDrag()
                            2 -> latestCancelBoatDrag()
                        }
                        mode = 0
                    }
                )
            }
    ) {
        content()
    }
}

@Composable
private fun DraggableTokenWrapper(
    character: CharacterDef,
    canDrag: Boolean,
    onStartDrag: (CharacterDef, Offset) -> Unit,
    onDragDelta: (Offset) -> Unit,
    onEndDrag: () -> Unit,
    onCancelDrag: () -> Unit,
    content: @Composable () -> Unit
) {
    var topLeftInRoot by remember { mutableStateOf(Offset.Zero) }
    val latestStartDrag by rememberUpdatedState(onStartDrag)
    val latestDragDelta by rememberUpdatedState(onDragDelta)
    val latestEndDrag by rememberUpdatedState(onEndDrag)
    val latestCancelDrag by rememberUpdatedState(onCancelDrag)

    Box(
        modifier = Modifier
            .onGloballyPositioned { coords ->
                topLeftInRoot = coords.positionInRoot()
            }
            .pointerInput(character.id, canDrag) {
                if (!canDrag) return@pointerInput
                detectDragGestures(
                    onDragStart = { localOffset ->
                        latestStartDrag(character, topLeftInRoot + localOffset)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        latestDragDelta(dragAmount)
                    },
                    onDragEnd = { latestEndDrag() },
                    onDragCancel = { latestCancelDrag() }
                )
            }
    ) {
        content()
    }
}
