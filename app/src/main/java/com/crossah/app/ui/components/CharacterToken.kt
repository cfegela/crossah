package com.crossah.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crossah.app.engine.CharacterDef
import com.crossah.app.ui.theme.CrossahColors

@Composable
fun CharacterToken(
    character: CharacterDef,
    showWeight: Boolean,
    showTime: Boolean,
    showRowerBadge: Boolean,
    isDraggable: Boolean,
    isBeingDragged: Boolean = false,
    isFloatingGhost: Boolean = false,
    isHintHighlighted: Boolean = false,
    isViolating: Boolean = false,
    onDarkSurface: Boolean = false,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val accent = Color(character.accentColorHex)

    val pulseTransition = rememberInfiniteTransition(label = "tokenPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(620),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val circleSize = if (compact) 44.dp else 50.dp
    val ringColor = when {
        isViolating -> CrossahColors.DangerRed
        isHintHighlighted -> CrossahColors.HintGold
        isFloatingGhost -> CrossahColors.DropGlow
        isDraggable -> accent
        else -> accent.copy(alpha = 0.5f)
    }

    val ringWidth = when {
        isViolating || isHintHighlighted || isFloatingGhost -> 3.dp
        else -> 2.dp
    }

    val visualScale = when {
        isFloatingGhost -> 1.15f
        isHintHighlighted || isViolating -> pulseScale
        else -> 1f
    }

    val visualAlpha = when {
        isBeingDragged -> 0.2f
        !isDraggable && !isFloatingGhost && !isViolating -> 0.72f
        else -> 1f
    }

    val labelColor = if (onDarkSurface) Color.White else CrossahColors.SandShoreText
    val subLabelColor = if (onDarkSurface) Color(0xFFFDE68A) else CrossahColors.SandShoreLabel

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .scale(visualScale)
            .alpha(visualAlpha)
            .widthIn(min = if (compact) 56.dp else 64.dp, max = if (compact) 74.dp else 82.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(circleSize)
                    .shadow(
                        elevation = if (isFloatingGhost) 12.dp else if (isDraggable) 4.dp else 1.dp,
                        shape = CircleShape
                    )
                    .clip(CircleShape)
                    .background(
                        if (isViolating) CrossahColors.DangerSoft else Color.White
                    )
                    .border(ringWidth, ringColor, CircleShape)
            ) {
                Text(
                    text = character.glyph,
                    fontSize = if (compact) 21.sp else 24.sp
                )
            }

            if (showRowerBadge && character.canRow) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-3).dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(CrossahColors.WaterDeep)
                        .border(1.5.dp, Color.White, CircleShape)
                ) {
                    Text(text = "🚣", fontSize = 10.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = character.name,
            color = labelColor,
            fontSize = if (compact) 10.sp else 11.sp,
            lineHeight = if (compact) 12.sp else 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )

        val statLabel = when {
            showWeight -> "${character.weight} kg"
            showTime -> "${character.crossTime}m"
            else -> null
        }
        if (statLabel != null) {
            Text(
                text = statLabel,
                color = subLabelColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}
