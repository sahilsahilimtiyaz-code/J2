package com.jarvis.assistant.service

import com.jarvis.assistant.core.ChatAuthor
import com.jarvis.assistant.core.CoreState
import com.jarvis.assistant.core.PendingConfirmation
import com.jarvis.assistant.settings.HudColorTheme
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Presentation states of the floating J.A.R.V.I.S. HUD overlay window.
 */
enum class FloatingHudDisplayMode {
    /** Compact animated Iron Man 3 Arc Reactor orb docked along the screen edge. */
    DOCKED_ORB,

    /** Expanded glassmorphic Stark HUD card showing live waveform, transcript & reply. */
    EXPANDED_CARD,

    /** Expanded card with focusable inline keyboard input enabled over the active app. */
    QUICK_INPUT,
}

enum class FloatingHudDockEdge {
    LEFT,
    RIGHT,
}

/**
 * Real-time operational state rendered by the floating orb & glassmorphic window.
 */
enum class FloatingHudVisualState(val badge: String) {
    STANDBY("STANDBY"),
    WAKE_ARMED("WAKE ARMED"),
    LISTENING("LISTENING"),
    THINKING("PROCESSING"),
    SPEAKING("SPEAKING"),
    TOOL_ACTIVE("EXECUTING"),
    CONFIRMATION("CONFIRM"),
    MUTED("MIC PAUSED"),
    ERROR("ATTENTION"),
}

/**
 * Immutable snapshot consumed by the Compose floating HUD overlay.
 */
data class FloatingHudSnapshot(
    val displayMode: FloatingHudDisplayMode = FloatingHudDisplayMode.DOCKED_ORB,
    val visualState: FloatingHudVisualState = FloatingHudVisualState.STANDBY,
    val dockEdge: FloatingHudDockEdge = FloatingHudDockEdge.RIGHT,
    val colorTheme: HudColorTheme = HudColorTheme.IM3_SEAFOAM,
    val wakeWord: String = "Jarvis",
    val ownerTitle: String = "sir",
    val backgroundWakeEnabled: Boolean = false,
    val hasMicPermission: Boolean = true,
    val audioLevel: Float = 0f,
    val partialTranscript: String = "",
    val lastUserPrompt: String = "",
    val liveReplyText: String = "",
    val toolActivity: String? = null,
    val errorText: String? = null,
    val pendingConfirmation: PendingConfirmation? = null,
    val pinnedOpen: Boolean = false,
    val isDragging: Boolean = false,
    val dismissZoneHot: Boolean = false,
    val screenInteractive: Boolean = true,
)

/**
 * Pure geometry and gesture helpers for floating window placement, edge-snapping,
 * and magnetic drag-to-dismiss hit testing.
 */
object FloatingHudGeometry {

    const val AUTO_COLLAPSE_LINGER_MS = 6_000L

    fun isTap(dx: Float, dy: Float, slopPx: Float): Boolean =
        abs(dx) <= slopPx && abs(dy) <= slopPx

    /**
     * Snaps the floating orb horizontally to the nearest screen edge while keeping
     * a crisp visual margin from the bezel.
     */
    fun computeEdgeSnapX(
        currentX: Int,
        viewWidth: Int,
        screenWidth: Int,
        marginPx: Int,
    ): Pair<Int, FloatingHudDockEdge> {
        val safeWidth = screenWidth.coerceAtLeast(viewWidth + marginPx * 2)
        val centerX = currentX + viewWidth / 2
        return if (centerX < safeWidth / 2) {
            marginPx to FloatingHudDockEdge.LEFT
        } else {
            (safeWidth - viewWidth - marginPx).coerceAtLeast(marginPx) to FloatingHudDockEdge.RIGHT
        }
    }

    /**
     * Keeps the floating window safely inside vertical bounds (below status bar,
     * above navigation gesture area).
     */
    fun clampY(
        y: Int,
        viewHeight: Int,
        screenHeight: Int,
        topInsetPx: Int,
        bottomInsetPx: Int,
    ): Int {
        val minY = topInsetPx.coerceAtLeast(0)
        val maxY = (screenHeight - viewHeight - bottomInsetPx).coerceAtLeast(minY)
        return y.coerceIn(minY, maxY)
    }

    /**
     * Centers the expanded glassmorphic HUD card horizontally on screen.
     */
    fun computeExpandedWindowX(
        screenWidth: Int,
        expandedWidth: Int,
        marginPx: Int,
    ): Int {
        val maxAvailable = (screenWidth - marginPx * 2).coerceAtLeast(0)
        val targetWidth = expandedWidth.coerceAtMost(maxAvailable)
        return ((screenWidth - targetWidth) / 2).coerceAtLeast(marginPx)
    }

    /**
     * Returns true when the dragged orb's center enters the bottom-center magnetic
     * dismiss dock target.
     */
    fun isInDismissZone(
        orbCenterX: Float,
        orbCenterY: Float,
        screenWidth: Int,
        screenHeight: Int,
        dismissRadiusPx: Float,
        bottomOffsetPx: Float,
    ): Boolean {
        val targetX = screenWidth / 2f
        val targetY = screenHeight - bottomOffsetPx
        return hypot(orbCenterX - targetX, orbCenterY - targetY) <= dismissRadiusPx
    }
}

/**
 * Pure state derivation & auto-expand/auto-collapse rules for the floating HUD.
 */
object FloatingHudStateMachine {

    fun deriveVisualState(
        core: CoreState,
        hasMicPermission: Boolean,
    ): FloatingHudVisualState {
        return when {
            !core.poweredOn -> FloatingHudVisualState.MUTED
            core.pendingConfirmation != null -> FloatingHudVisualState.CONFIRMATION
            core.screenAutomationActive || !core.toolActivity.isNullOrBlank() ->
                FloatingHudVisualState.TOOL_ACTIVE
            core.speaking -> FloatingHudVisualState.SPEAKING
            core.generating -> FloatingHudVisualState.THINKING
            core.listening -> FloatingHudVisualState.LISTENING
            !core.error.isNullOrBlank() -> FloatingHudVisualState.ERROR
            !hasMicPermission -> FloatingHudVisualState.MUTED
            core.serviceActive && (core.wakeWordArmed || core.micLocked) ->
                FloatingHudVisualState.WAKE_ARMED
            else -> FloatingHudVisualState.STANDBY
        }
    }

    /**
     * Auto-expands from the docked orb ONLY when Jarvis is actively engaged with
     * the owner (wake word heard, direct listening, thinking, speaking, tool running,
     * or confirmation needed). Passive background noise while WAKE_ARMED never pops open!
     */
    fun shouldAutoExpand(
        visualState: FloatingHudVisualState,
        wakeWordHeard: Boolean,
    ): Boolean {
        if (wakeWordHeard) return true
        return when (visualState) {
            FloatingHudVisualState.LISTENING,
            FloatingHudVisualState.THINKING,
            FloatingHudVisualState.SPEAKING,
            FloatingHudVisualState.TOOL_ACTIVE,
            FloatingHudVisualState.CONFIRMATION,
            -> true

            FloatingHudVisualState.STANDBY,
            FloatingHudVisualState.WAKE_ARMED,
            FloatingHudVisualState.MUTED,
            FloatingHudVisualState.ERROR,
            -> false
        }
    }

    /**
     * Schedules a gentle auto-collapse back to the docked orb once Jarvis has
     * finished answering and returned to passive standby, unless the owner pinned
     * the card open or is actively typing in QUICK_INPUT mode.
     */
    fun shouldScheduleAutoCollapse(
        displayMode: FloatingHudDisplayMode,
        visualState: FloatingHudVisualState,
        pinnedOpen: Boolean,
    ): Boolean {
        if (pinnedOpen) return false
        if (displayMode != FloatingHudDisplayMode.EXPANDED_CARD) return false
        return when (visualState) {
            FloatingHudVisualState.STANDBY,
            FloatingHudVisualState.WAKE_ARMED,
            FloatingHudVisualState.MUTED,
            -> true

            FloatingHudVisualState.LISTENING,
            FloatingHudVisualState.THINKING,
            FloatingHudVisualState.SPEAKING,
            FloatingHudVisualState.TOOL_ACTIVE,
            FloatingHudVisualState.CONFIRMATION,
            FloatingHudVisualState.ERROR,
            -> false
        }
    }

    /**
     * Extracts the most relevant user prompt and Jarvis live caption/reply to display
     * inside the floating glassmorphic window without cluttering it with stale chat history.
     */
    fun extractLiveConversation(
        core: CoreState,
        sessionStartedAtMs: Long,
    ): Pair<String, String> {
        val recentMessages = core.messages.filter { it.createdAt >= sessionStartedAtMs - 15_000L }
        val lastUser = recentMessages.lastOrNull { it.author == ChatAuthor.USER }?.text.orEmpty()
        val lastJarvis = recentMessages.lastOrNull { it.author == ChatAuthor.JARVIS }?.text.orEmpty()

        val promptText = core.partialTranscript.trim().ifBlank { lastUser }
        val replyText = when {
            !core.spokenCaption.isNullOrBlank() -> core.spokenCaption.trim()
            lastJarvis.isNotBlank() -> lastJarvis.trim()
            !core.toolActivity.isNullOrBlank() -> core.toolActivity.trim()
            else -> ""
        }
        return promptText to replyText
    }
}
