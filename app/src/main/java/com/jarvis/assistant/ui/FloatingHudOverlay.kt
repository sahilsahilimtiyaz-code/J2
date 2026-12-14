package com.jarvis.assistant.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.assistant.service.FloatingHudDisplayMode
import com.jarvis.assistant.service.FloatingHudSnapshot
import com.jarvis.assistant.service.FloatingHudVisualState
import com.jarvis.assistant.ui.components.HudGlyph
import com.jarvis.assistant.ui.components.HudIcon
import com.jarvis.assistant.ui.components.StatusDot
import com.jarvis.assistant.ui.components.VoiceWave
import com.jarvis.assistant.ui.theme.JarvisPalette
import com.jarvis.assistant.ui.theme.JarvisTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Callbacks bridged from the Compose floating HUD surface into [com.jarvis.assistant.service.JarvisFloatingHudService].
 */
data class FloatingHudCallbacks(
    val onTapOrb: () -> Unit,
    val onLongPressOrb: () -> Unit,
    val onDragStart: (localX: Float, localY: Float) -> Unit,
    val onDragMove: (localX: Float, localY: Float) -> Unit,
    val onDragEnd: () -> Unit,
    val onCollapseToOrb: () -> Unit,
    val onTogglePin: () -> Unit,
    val onToggleQuickInput: () -> Unit,
    val onSubmitText: (String) -> Unit,
    val onPrimaryVoiceAction: () -> Unit,
    val onToggleBackgroundWake: () -> Unit,
    val onApproveConfirmation: () -> Unit,
    val onRejectConfirmation: () -> Unit,
    val onOpenFullApp: () -> Unit,
    val onCloseHud: () -> Unit,
)

/**
 * Root Jetpack Compose tree rendered inside the system overlay WindowManager surface.
 * Matches the Iron Man 3 J.A.R.V.I.S. Second Screen palette, typography, and motion language.
 */
@Composable
fun FloatingHudOverlayRoot(
    snapshot: FloatingHudSnapshot,
    callbacks: FloatingHudCallbacks,
) {
    JarvisTheme(colorTheme = snapshot.colorTheme) {
        AnimatedContent(
            targetState = snapshot.displayMode == FloatingHudDisplayMode.DOCKED_ORB,
            transitionSpec = {
                (fadeIn(tween(180)) + scaleIn(
                    initialScale = 0.86f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                )) togetherWith (fadeOut(tween(140)) + scaleOut(targetScale = 0.88f))
            },
            label = "floating hud mode",
        ) { isDockedOrb ->
            if (isDockedOrb) {
                DockedFloatingOrb(
                    snapshot = snapshot,
                    callbacks = callbacks,
                )
            } else {
                ExpandedFloatingHudCard(
                    snapshot = snapshot,
                    callbacks = callbacks,
                )
            }
        }
    }
}

@Composable
private fun DockedFloatingOrb(
    snapshot: FloatingHudSnapshot,
    callbacks: FloatingHudCallbacks,
) {
    val density = LocalDensity.current
    val slopPx = with(density) { 10.dp.toPx() }
    val scale by animateFloatAsState(
        targetValue = when {
            snapshot.dismissZoneHot -> 0.86f
            snapshot.isDragging -> 1.09f
            snapshot.visualState == FloatingHudVisualState.LISTENING -> 1.06f
            snapshot.visualState == FloatingHudVisualState.SPEAKING -> 1.05f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "orb drag scale",
    )

    val accent = accentColorFor(snapshot.visualState)

    Box(
        modifier = Modifier
            .size(82.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .pointerInput(callbacks) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downTime = System.currentTimeMillis()
                    var startLocalX = down.position.x
                    var startLocalY = down.position.y
                    var dragging = false
                    var longPressTriggered = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        if (!change.pressed) {
                            if (dragging) {
                                callbacks.onDragEnd()
                            } else if (!longPressTriggered) {
                                val elapsed = System.currentTimeMillis() - downTime
                                if (elapsed >= 520L) {
                                    callbacks.onLongPressOrb()
                                } else {
                                    callbacks.onTapOrb()
                                }
                            }
                            break
                        }

                        val dx = change.position.x - startLocalX
                        val dy = change.position.y - startLocalY
                        if (!dragging && (abs(dx) > slopPx || abs(dy) > slopPx)) {
                            dragging = true
                            callbacks.onDragStart(startLocalX, startLocalY)
                        }
                        if (dragging) {
                            change.consume()
                            callbacks.onDragMove(change.position.x, change.position.y)
                        } else if (!longPressTriggered && System.currentTimeMillis() - downTime >= 580L) {
                            longPressTriggered = true
                            callbacks.onLongPressOrb()
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        FloatingArcReactorOrb(
            visualState = snapshot.visualState,
            audioLevel = snapshot.audioLevel,
            animate = snapshot.screenInteractive,
            modifier = Modifier.size(72.dp),
        )

        // Subtle glowing bezel status jewel (top-right rim)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 10.dp, end = 10.dp)
                .size(12.dp)
                .clip(CircleShape)
                .background(JarvisPalette.Void)
                .border(1.2.dp, accent.copy(alpha = 0.9f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            StatusDot(
                color = accent,
                pulsing = snapshot.screenInteractive && snapshot.visualState != FloatingHudVisualState.STANDBY &&
                    snapshot.visualState != FloatingHudVisualState.MUTED,
                size = 6.dp,
            )
        }
    }
}

@Composable
private fun ExpandedFloatingHudCard(
    snapshot: FloatingHudSnapshot,
    callbacks: FloatingHudCallbacks,
) {
    val accent by animateColorAsState(
        targetValue = accentColorFor(snapshot.visualState),
        animationSpec = tween(260),
        label = "hud accent",
    )
    val density = LocalDensity.current
    val slopPx = with(density) { 8.dp.toPx() }
    val scrollState = rememberScrollState()
    var quickDraft by remember { mutableStateOf("") }

    LaunchedEffect(snapshot.liveReplyText, snapshot.partialTranscript) {
        if (scrollState.maxValue > 0) {
            runCatching { scrollState.animateScrollTo(scrollState.maxValue) }
        }
    }

    val shape = RoundedCornerShape(24.dp)
    val isBusy = snapshot.visualState == FloatingHudVisualState.LISTENING ||
        snapshot.visualState == FloatingHudVisualState.THINKING ||
        snapshot.visualState == FloatingHudVisualState.SPEAKING ||
        snapshot.visualState == FloatingHudVisualState.TOOL_ACTIVE

    Box(
        modifier = Modifier
            .width(326.dp)
            .padding(6.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        JarvisPalette.Panel.copy(alpha = 0.95f),
                        JarvisPalette.Deep.copy(alpha = 0.96f),
                        JarvisPalette.Void.copy(alpha = 0.97f),
                    ),
                ),
            )
            .border(
                width = 1.1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.62f),
                        JarvisPalette.Cyan.copy(alpha = 0.24f),
                        accent.copy(alpha = 0.14f),
                    ),
                ),
                shape = shape,
            )
            .drawBehind {
                // Luminous top Stark HUD horizon accent bar
                val barW = size.width * 0.44f
                val barX = (size.width - barW) / 2f
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, accent.copy(alpha = 0.9f), Color.Transparent),
                        startX = barX,
                        endX = barX + barW,
                    ),
                    start = Offset(barX, 1.5.dp.toPx()),
                    end = Offset(barX + barW, 1.5.dp.toPx()),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )

                // Subtle corner HUD reticles
                val inset = 9.dp.toPx()
                val arm = 10.dp.toPx()
                val reticleColor = accent.copy(alpha = 0.28f)
                val sw = 1.2.dp.toPx()
                drawLine(reticleColor, Offset(inset, inset), Offset(inset + arm, inset), sw)
                drawLine(reticleColor, Offset(inset, inset), Offset(inset, inset + arm), sw)
                drawLine(reticleColor, Offset(size.width - inset - arm, inset), Offset(size.width - inset, inset), sw)
                drawLine(reticleColor, Offset(size.width - inset, inset), Offset(size.width - inset, inset + arm), sw)
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // 1. Draggable Header Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(callbacks) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val startX = down.position.x
                            val startY = down.position.y
                            var dragging = false
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull() ?: break
                                if (!change.pressed) {
                                    if (dragging) callbacks.onDragEnd()
                                    break
                                }
                                if (!dragging && (abs(change.position.x - startX) > slopPx || abs(change.position.y - startY) > slopPx)) {
                                    dragging = true
                                    callbacks.onDragStart(startX, startY)
                                }
                                if (dragging) {
                                    change.consume()
                                    callbacks.onDragMove(change.position.x, change.position.y)
                                }
                            }
                        }
                    },
            ) {
                // Drag indicator pill
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(34.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(accent.copy(alpha = 0.40f)),
                )
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FloatingArcReactorOrb(
                        visualState = snapshot.visualState,
                        audioLevel = snapshot.audioLevel,
                        animate = snapshot.screenInteractive,
                        modifier = Modifier.size(38.dp),
                    )
                    Spacer(Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "J.A.R.V.I.S.",
                            style = MaterialTheme.typography.titleSmall,
                            color = JarvisPalette.Ice,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 3.2.sp,
                            maxLines = 1,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            StatusDot(
                                color = accent,
                                pulsing = snapshot.screenInteractive && snapshot.visualState != FloatingHudVisualState.MUTED,
                                size = 6.dp,
                            )
                            Text(
                                text = snapshot.visualState.badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                letterSpacing = 1.4.sp,
                                fontSize = 10.sp,
                                maxLines = 1,
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FloatingMiniIconButton(
                            glyph = HudGlyph.LOCK,
                            tint = if (snapshot.pinnedOpen) JarvisPalette.CyanBright else JarvisPalette.TextDim,
                            highlighted = snapshot.pinnedOpen,
                            onClick = callbacks.onTogglePin,
                        )
                        FloatingMiniIconButton(
                            glyph = HudGlyph.HOME,
                            tint = JarvisPalette.Ice,
                            highlighted = false,
                            onClick = callbacks.onOpenFullApp,
                        )
                        FloatingMiniIconButton(
                            glyph = HudGlyph.CHEVRON_RIGHT,
                            tint = JarvisPalette.CyanBright,
                            highlighted = false,
                            onClick = callbacks.onCollapseToOrb,
                        )
                        FloatingMiniIconButton(
                            glyph = HudGlyph.CLOSE,
                            tint = JarvisPalette.Danger.copy(alpha = 0.92f),
                            highlighted = false,
                            onClick = callbacks.onCloseHud,
                        )
                    }
                }
            }

            // 2. Live Holographic Voice Spectrum
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(JarvisPalette.Void.copy(alpha = 0.70f))
                    .border(1.dp, accent.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                VoiceWave(
                    active = snapshot.screenInteractive && (
                        snapshot.visualState == FloatingHudVisualState.LISTENING ||
                            snapshot.visualState == FloatingHudVisualState.SPEAKING ||
                            snapshot.visualState == FloatingHudVisualState.THINKING ||
                            snapshot.visualState == FloatingHudVisualState.TOOL_ACTIVE
                        ),
                    audioLevel = when (snapshot.visualState) {
                        FloatingHudVisualState.LISTENING,
                        FloatingHudVisualState.SPEAKING,
                        -> snapshot.audioLevel.coerceAtLeast(0.18f)
                        FloatingHudVisualState.THINKING,
                        FloatingHudVisualState.TOOL_ACTIVE,
                        -> 0.35f
                        FloatingHudVisualState.WAKE_ARMED -> (snapshot.audioLevel * 0.45f).coerceAtMost(0.22f)
                        else -> 0f
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp),
                    color = accent,
                    bars = 29,
                )
            }

            // 3. Live Transcript & Spoken Reply Viewport
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp, max = 138.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(JarvisPalette.PanelLight.copy(alpha = 0.38f))
                    .border(1.dp, JarvisPalette.Cyan.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                    .verticalScroll(scrollState)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val activePrompt = snapshot.partialTranscript.ifBlank { snapshot.lastUserPrompt }
                if (activePrompt.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = "YOU",
                            style = MaterialTheme.typography.labelSmall,
                            color = JarvisPalette.TextDim,
                            letterSpacing = 1.2.sp,
                            fontSize = 9.sp,
                            modifier = Modifier.padding(top = 2.dp, end = 6.dp),
                        )
                        Text(
                            text = activePrompt,
                            style = MaterialTheme.typography.bodySmall,
                            color = JarvisPalette.Ice.copy(alpha = 0.86f),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (snapshot.liveReplyText.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 3.dp, end = 8.dp)
                                .width(2.5.dp)
                                .height(18.dp)
                                .clip(RoundedCornerShape(50))
                                .background(accent),
                        )
                        Text(
                            text = snapshot.liveReplyText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = JarvisPalette.Ice,
                            lineHeight = 19.sp,
                        )
                    }
                } else if (snapshot.visualState == FloatingHudVisualState.THINKING) {
                    Text(
                        text = "Analyzing request, ${snapshot.ownerTitle}...",
                        style = MaterialTheme.typography.bodySmall,
                        color = accent,
                    )
                } else if (!snapshot.hasMicPermission) {
                    Text(
                        text = "Microphone permission needed for voice. Open Jarvis to grant it.",
                        style = MaterialTheme.typography.bodySmall,
                        color = JarvisPalette.Amber,
                    )
                } else if (activePrompt.isBlank()) {
                    val hint = if (snapshot.backgroundWakeEnabled) {
                        "Say \"${snapshot.wakeWord}, what are you doing now?\" anytime over any app."
                    } else {
                        "Tap Speak or enable Wake to call \"${snapshot.wakeWord}\" hands-free."
                    }
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = JarvisPalette.TextDim,
                        lineHeight = 17.sp,
                    )
                }

                if (!snapshot.errorText.isNullOrBlank()) {
                    Text(
                        text = snapshot.errorText,
                        style = MaterialTheme.typography.labelSmall,
                        color = JarvisPalette.Danger,
                        lineHeight = 15.sp,
                    )
                }
            }

            // 4. Inline Confirmation Safety Gate (when an action needs approval over another app)
            val confirmation = snapshot.pendingConfirmation
            AnimatedVisibility(
                visible = confirmation != null,
                enter = fadeIn(tween(150)) + expandVertically(),
                exit = fadeOut(tween(120)) + shrinkVertically(),
            ) {
                if (confirmation != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(JarvisPalette.Amber.copy(alpha = 0.12f))
                            .border(1.dp, JarvisPalette.Amber.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = confirmation.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = JarvisPalette.Ice,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (confirmation.detail.isNotBlank()) {
                            Text(
                                text = confirmation.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = JarvisPalette.TextDim,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FloatingActionPill(
                                label = "APPROVE",
                                glyph = HudGlyph.CHECK,
                                accent = JarvisPalette.Success,
                                filled = true,
                                onClick = callbacks.onApproveConfirmation,
                                modifier = Modifier.weight(1f),
                            )
                            FloatingActionPill(
                                label = "CANCEL",
                                glyph = HudGlyph.CLOSE,
                                accent = JarvisPalette.Danger,
                                filled = false,
                                onClick = callbacks.onRejectConfirmation,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // 5. Optional Inline Quick-Type Composer
            AnimatedVisibility(
                visible = snapshot.displayMode == FloatingHudDisplayMode.QUICK_INPUT,
                enter = fadeIn(tween(160)) + expandVertically(),
                exit = fadeOut(tween(120)) + shrinkVertically(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(JarvisPalette.Void.copy(alpha = 0.90f))
                        .border(1.dp, JarvisPalette.CyanBright.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (quickDraft.isEmpty()) {
                            Text(
                                text = "Ask J.A.R.V.I.S....",
                                style = MaterialTheme.typography.bodySmall,
                                color = JarvisPalette.TextDim.copy(alpha = 0.72f),
                            )
                        }
                        BasicTextField(
                            value = quickDraft,
                            onValueChange = { quickDraft = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(color = JarvisPalette.Ice),
                            cursorBrush = SolidColor(JarvisPalette.CyanBright),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    val msg = quickDraft.trim()
                                    if (msg.isNotEmpty()) {
                                        quickDraft = ""
                                        callbacks.onSubmitText(msg)
                                    }
                                },
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    FloatingMiniIconButton(
                        glyph = HudGlyph.SEND,
                        tint = JarvisPalette.CyanBright,
                        highlighted = quickDraft.isNotBlank(),
                        onClick = {
                            val msg = quickDraft.trim()
                            if (msg.isNotEmpty()) {
                                quickDraft = ""
                                callbacks.onSubmitText(msg)
                            }
                        },
                    )
                }
            }

            // 6. Bottom Tactile Control Dock
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FloatingActionPill(
                    label = if (isBusy) "STOP" else "SPEAK",
                    glyph = if (isBusy) HudGlyph.STOP else HudGlyph.MIC,
                    accent = if (isBusy) JarvisPalette.Danger else JarvisPalette.CyanBright,
                    filled = true,
                    onClick = callbacks.onPrimaryVoiceAction,
                    modifier = Modifier.weight(1.15f),
                )

                FloatingActionPill(
                    label = if (snapshot.backgroundWakeEnabled) "WAKE ON" else "WAKE OFF",
                    glyph = HudGlyph.WAVE,
                    accent = if (snapshot.backgroundWakeEnabled) JarvisPalette.Success else JarvisPalette.TextDim,
                    filled = snapshot.backgroundWakeEnabled,
                    onClick = callbacks.onToggleBackgroundWake,
                    modifier = Modifier.weight(1f),
                )

                FloatingMiniIconButton(
                    glyph = HudGlyph.TERMINAL,
                    tint = if (snapshot.displayMode == FloatingHudDisplayMode.QUICK_INPUT) {
                        JarvisPalette.CyanBright
                    } else {
                        JarvisPalette.Ice
                    },
                    highlighted = snapshot.displayMode == FloatingHudDisplayMode.QUICK_INPUT,
                    size = 36.dp,
                    onClick = callbacks.onToggleQuickInput,
                )
            }
        }
    }
}

/**
 * Bottom-center holographic magnetic dismiss target shown only while dragging the docked orb.
 */
@Composable
fun FloatingDismissDockOverlay(
    colorTheme: com.jarvis.assistant.settings.HudColorTheme,
    hot: Boolean,
) {
    JarvisTheme(colorTheme = colorTheme) {
        val scale by animateFloatAsState(
            targetValue = if (hot) 1.16f else 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
            label = "dismiss dock scale",
        )
        val borderColor by animateColorAsState(
            targetValue = if (hot) JarvisPalette.Danger else JarvisPalette.Cyan.copy(alpha = 0.55f),
            animationSpec = tween(160),
            label = "dismiss dock border",
        )
        Box(
            modifier = Modifier
                .padding(8.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(RoundedCornerShape(50))
                .background(
                    if (hot) JarvisPalette.Danger.copy(alpha = 0.24f)
                    else JarvisPalette.Void.copy(alpha = 0.88f),
                )
                .border(1.4.dp, borderColor, RoundedCornerShape(50))
                .padding(horizontal = 18.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HudIcon(
                    glyph = HudGlyph.CLOSE,
                    color = if (hot) JarvisPalette.Danger else JarvisPalette.Ice,
                    modifier = Modifier.size(16.dp),
                    weight = 2.dp,
                )
                Text(
                    text = if (hot) "RELEASE TO CLOSE" else "DRAG HERE TO CLOSE",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hot) JarvisPalette.Ice else JarvisPalette.TextDim,
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

/**
 * High-precision, lightweight Iron Man 3 Arc Reactor orb tailored for floating overlay FPS & battery.
 */
@Composable
fun FloatingArcReactorOrb(
    visualState: FloatingHudVisualState,
    audioLevel: Float,
    animate: Boolean,
    modifier: Modifier = Modifier,
) {
    val accent by animateColorAsState(
        targetValue = accentColorFor(visualState),
        animationSpec = tween(240),
        label = "orb accent",
    )
    val smoothAudio by animateFloatAsState(
        targetValue = audioLevel.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 90),
        label = "orb audio",
    )

    val outerRotation: Float
    val innerRotation: Float
    val pulse: Float

    if (animate) {
        val transition = rememberInfiniteTransition(label = "floating arc orb")
        val spinDuration = when (visualState) {
            FloatingHudVisualState.THINKING,
            FloatingHudVisualState.TOOL_ACTIVE,
            -> 2200
            FloatingHudVisualState.LISTENING,
            FloatingHudVisualState.SPEAKING,
            -> 4200
            FloatingHudVisualState.WAKE_ARMED -> 9000
            else -> 14000
        }
        outerRotation = transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = spinDuration, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "outer spin",
        ).value
        innerRotation = transition.animateFloat(
            initialValue = 360f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = (spinDuration * 0.72f).toInt().coerceAtLeast(1500), easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "inner spin",
        ).value
        pulse = transition.animateFloat(
            initialValue = 0.84f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (visualState == FloatingHudVisualState.LISTENING || visualState == FloatingHudVisualState.SPEAKING) 720 else 1850,
                    easing = FastOutSlowInEasing,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "orb breathe",
        ).value
    } else {
        outerRotation = 0f
        innerRotation = 0f
        pulse = 0.9f
    }

    val panelBg = JarvisPalette.Panel
    val voidBg = JarvisPalette.Void
    val ice = JarvisPalette.Ice

    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val c = Offset(size.width / 2f, size.height / 2f)
        val audioBoost = if (visualState == FloatingHudVisualState.LISTENING || visualState == FloatingHudVisualState.SPEAKING) {
            smoothAudio * 0.14f
        } else {
            0f
        }

        // 1. Soft atmospheric outer aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accent.copy(alpha = (0.36f * pulse + audioBoost).coerceIn(0f, 0.75f)),
                    accent.copy(alpha = 0.10f * pulse),
                    Color.Transparent,
                ),
                center = c,
                radius = r * (1.02f + audioBoost * 0.4f),
            ),
            radius = r,
            center = c,
        )

        // 2. Frosted obsidian glass disc body
        val bodyRadius = r * 0.84f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accent.copy(alpha = 0.24f),
                    panelBg.copy(alpha = 0.95f),
                    voidBg.copy(alpha = 0.98f),
                ),
                center = c,
                radius = bodyRadius,
            ),
            radius = bodyRadius,
            center = c,
        )

        // 3. Outer segmented telemetry ring (12 precision arcs rotating clockwise)
        val segRadius = r * 0.80f
        val segStroke = Stroke(width = (r * 0.065f).coerceAtLeast(1.3.dp.toPx()), cap = StrokeCap.Round)
        val segRect = Size(segRadius * 2f, segRadius * 2f)
        val segTopLeft = Offset(c.x - segRadius, c.y - segRadius)
        for (i in 0 until 12) {
            val start = outerRotation + i * 30f
            val alpha = if (i % 3 == 0) 0.92f else 0.44f
            drawArc(
                color = accent.copy(alpha = alpha),
                startAngle = start,
                sweepAngle = 15f,
                useCenter = false,
                topLeft = segTopLeft,
                size = segRect,
                style = segStroke,
            )
        }

        // 4. Counter-rotating inner orbital bracket ring (4 bright arcs)
        val midRadius = r * 0.64f
        val midStroke = Stroke(width = (r * 0.048f).coerceAtLeast(1.1.dp.toPx()), cap = StrokeCap.Round)
        val midRect = Size(midRadius * 2f, midRadius * 2f)
        val midTopLeft = Offset(c.x - midRadius, c.y - midRadius)
        for (i in 0 until 4) {
            drawArc(
                color = ice.copy(alpha = 0.72f),
                startAngle = innerRotation + i * 90f,
                sweepAngle = 44f,
                useCenter = false,
                topLeft = midTopLeft,
                size = midRect,
                style = midStroke,
            )
        }

        // 5. Iron Man 3 12-arch wave festoon ring
        val archPath = Path()
        val archSteps = 60
        val waveAmp = 0.06f + audioBoost * 0.45f
        for (i in 0..archSteps) {
            val theta = (i.toFloat() / archSteps) * 2f * PI.toFloat() + (outerRotation * PI.toFloat() / 180f)
            val ar = r * (0.45f + waveAmp * abs(sin(6f * theta)))
            val x = c.x + ar * cos(theta)
            val y = c.y + ar * sin(theta)
            if (i == 0) archPath.moveTo(x, y) else archPath.lineTo(x, y)
        }
        drawPath(
            path = archPath,
            color = accent.copy(alpha = 0.74f),
            style = Stroke(width = (r * 0.032f).coerceAtLeast(0.85.dp.toPx())),
        )

        // 6. Central geodesic crystal core + axial struts
        val coreR = r * (0.28f + audioBoost * 0.35f) * pulse
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.94f), accent.copy(alpha = 0.78f), Color.Transparent),
                center = c,
                radius = coreR * 1.4f,
            ),
            radius = coreR * 1.15f,
            center = c,
        )
        drawCircle(
            color = ice.copy(alpha = 0.95f),
            radius = coreR,
            center = c,
            style = Stroke(width = (r * 0.036f).coerceAtLeast(1.dp.toPx())),
        )
        val strutAngleOffset = innerRotation * PI.toFloat() / 180f
        for (k in 0 until 3) {
            val ang = strutAngleOffset + k * (PI.toFloat() / 3f)
            drawLine(
                color = ice.copy(alpha = 0.60f),
                start = Offset(c.x - coreR * cos(ang), c.y - coreR * sin(ang)),
                end = Offset(c.x + coreR * cos(ang), c.y + coreR * sin(ang)),
                strokeWidth = (r * 0.024f).coerceAtLeast(0.7.dp.toPx()),
            )
        }
    }
}

@Composable
private fun FloatingMiniIconButton(
    glyph: HudGlyph,
    tint: Color,
    highlighted: Boolean,
    onClick: () -> Unit,
    size: Dp = 30.dp,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                if (highlighted) JarvisPalette.Cyan.copy(alpha = 0.22f)
                else JarvisPalette.Panel.copy(alpha = 0.85f),
            )
            .border(
                width = 1.dp,
                color = if (highlighted) JarvisPalette.CyanBright.copy(alpha = 0.65f)
                else JarvisPalette.Cyan.copy(alpha = 0.25f),
                shape = CircleShape,
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        HudIcon(
            glyph = glyph,
            color = tint,
            modifier = Modifier.size(size * 0.48f),
            weight = 1.6.dp,
        )
    }
}

@Composable
private fun FloatingActionPill(
    label: String,
    glyph: HudGlyph,
    accent: Color,
    filled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .height(36.dp)
            .clip(shape)
            .background(
                if (filled) accent.copy(alpha = 0.20f)
                else JarvisPalette.Panel.copy(alpha = 0.80f),
            )
            .border(
                width = 1.dp,
                color = accent.copy(alpha = if (filled) 0.62f else 0.28f),
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HudIcon(
            glyph = glyph,
            color = accent,
            modifier = Modifier.size(14.dp),
            weight = 1.8.dp,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (filled) JarvisPalette.Ice else accent,
            letterSpacing = 1.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

private fun accentColorFor(state: FloatingHudVisualState): Color = when (state) {
    FloatingHudVisualState.WAKE_ARMED -> JarvisPalette.Success
    FloatingHudVisualState.LISTENING -> JarvisPalette.CyanBright
    FloatingHudVisualState.THINKING,
    FloatingHudVisualState.TOOL_ACTIVE,
    FloatingHudVisualState.CONFIRMATION,
    -> JarvisPalette.Amber
    FloatingHudVisualState.SPEAKING -> JarvisPalette.Cyan
    FloatingHudVisualState.ERROR -> JarvisPalette.Danger
    FloatingHudVisualState.MUTED -> JarvisPalette.TextDim
    FloatingHudVisualState.STANDBY -> JarvisPalette.Cyan
}
