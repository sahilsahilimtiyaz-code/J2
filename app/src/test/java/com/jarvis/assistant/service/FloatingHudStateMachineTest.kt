package com.jarvis.assistant.service

import com.jarvis.assistant.brain.OfflineNaturalEngine
import com.jarvis.assistant.core.ChatAuthor
import com.jarvis.assistant.core.CoreMessage
import com.jarvis.assistant.core.CoreState
import com.jarvis.assistant.core.PendingConfirmation
import com.jarvis.assistant.voice.WakeWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FloatingHudStateMachineTest {

    @Test
    fun edgeSnapSnapsToNearestBezel() {
        val (leftX, leftEdge) = FloatingHudGeometry.computeEdgeSnapX(
            currentX = 120,
            viewWidth = 200,
            screenWidth = 1080,
            marginPx = 24,
        )
        assertEquals(24, leftX)
        assertEquals(FloatingHudDockEdge.LEFT, leftEdge)

        val (rightX, rightEdge) = FloatingHudGeometry.computeEdgeSnapX(
            currentX = 620,
            viewWidth = 200,
            screenWidth = 1080,
            marginPx = 24,
        )
        assertEquals(1080 - 200 - 24, rightX)
        assertEquals(FloatingHudDockEdge.RIGHT, rightEdge)
    }

    @Test
    fun verticalClampRespectsStatusAndNavigationInsets() {
        assertEquals(
            80,
            FloatingHudGeometry.clampY(
                y = -40,
                viewHeight = 200,
                screenHeight = 2340,
                topInsetPx = 80,
                bottomInsetPx = 100,
            ),
        )
        assertEquals(
            2040,
            FloatingHudGeometry.clampY(
                y = 2500,
                viewHeight = 200,
                screenHeight = 2340,
                topInsetPx = 80,
                bottomInsetPx = 100,
            ),
        )
    }

    @Test
    fun expandedWindowCentersCleanlyWithinMargins() {
        val x = FloatingHudGeometry.computeExpandedWindowX(
            screenWidth = 1080,
            expandedWidth = 900,
            marginPx = 24,
        )
        assertEquals(90, x)
    }

    @Test
    fun dismissZoneDetectsBottomCenterMagneticTarget() {
        assertTrue(
            FloatingHudGeometry.isInDismissZone(
                orbCenterX = 540f,
                orbCenterY = 2160f,
                screenWidth = 1080,
                screenHeight = 2340,
                dismissRadiusPx = 180f,
                bottomOffsetPx = 180f,
            ),
        )
        assertFalse(
            FloatingHudGeometry.isInDismissZone(
                orbCenterX = 180f,
                orbCenterY = 900f,
                screenWidth = 1080,
                screenHeight = 2340,
                dismissRadiusPx = 180f,
                bottomOffsetPx = 180f,
            ),
        )
    }

    @Test
    fun passiveWakeArmedDoesNotAutoExpandOnIdleBackgroundAudio() {
        val core = CoreState(
            serviceActive = true,
            wakeWordArmed = true,
            micLocked = true,
            listening = false,
            wakeWordHeard = false,
        )
        val visual = FloatingHudStateMachine.deriveVisualState(core, hasMicPermission = true)
        assertEquals(FloatingHudVisualState.WAKE_ARMED, visual)
        assertFalse(FloatingHudStateMachine.shouldAutoExpand(visual, wakeWordHeard = false))
    }

    @Test
    fun wakeWordHeardOrActiveReplyAutoExpandsFloatingHud() {
        assertTrue(
            FloatingHudStateMachine.shouldAutoExpand(
                FloatingHudVisualState.WAKE_ARMED,
                wakeWordHeard = true,
            ),
        )
        assertTrue(
            FloatingHudStateMachine.shouldAutoExpand(
                FloatingHudVisualState.LISTENING,
                wakeWordHeard = false,
            ),
        )
        assertTrue(
            FloatingHudStateMachine.shouldAutoExpand(
                FloatingHudVisualState.THINKING,
                wakeWordHeard = false,
            ),
        )
        assertTrue(
            FloatingHudStateMachine.shouldAutoExpand(
                FloatingHudVisualState.SPEAKING,
                wakeWordHeard = false,
            ),
        )
        val confirmationState = FloatingHudStateMachine.deriveVisualState(
            CoreState(pendingConfirmation = PendingConfirmation(id = "1", title = "Call Alex?", detail = "Dial mobile")),
            hasMicPermission = true,
        )
        assertEquals(FloatingHudVisualState.CONFIRMATION, confirmationState)
        assertTrue(FloatingHudStateMachine.shouldAutoExpand(confirmationState, wakeWordHeard = false))
    }

    @Test
    fun autoCollapseRespectsPinAndQuickInputModes() {
        assertTrue(
            FloatingHudStateMachine.shouldScheduleAutoCollapse(
                displayMode = FloatingHudDisplayMode.EXPANDED_CARD,
                visualState = FloatingHudVisualState.WAKE_ARMED,
                pinnedOpen = false,
            ),
        )
        assertFalse(
            FloatingHudStateMachine.shouldScheduleAutoCollapse(
                displayMode = FloatingHudDisplayMode.EXPANDED_CARD,
                visualState = FloatingHudVisualState.WAKE_ARMED,
                pinnedOpen = true,
            ),
        )
        assertFalse(
            FloatingHudStateMachine.shouldScheduleAutoCollapse(
                displayMode = FloatingHudDisplayMode.QUICK_INPUT,
                visualState = FloatingHudVisualState.WAKE_ARMED,
                pinnedOpen = false,
            ),
        )
        assertFalse(
            FloatingHudStateMachine.shouldScheduleAutoCollapse(
                displayMode = FloatingHudDisplayMode.EXPANDED_CARD,
                visualState = FloatingHudVisualState.SPEAKING,
                pinnedOpen = false,
            ),
        )
    }

    @Test
    fun liveConversationPrefersLiveSpokenCaptionAndFiltersStaleMessages() {
        val now = 1_000_000L
        val state = CoreState(
            spokenCaption = "Standing by quietly in the background, sir.",
            partialTranscript = "what are you doing now",
            messages = listOf(
                CoreMessage(id = "old", author = ChatAuthor.JARVIS, text = "Old chat", createdAt = now - 60_000L),
                CoreMessage(id = "u1", author = ChatAuthor.USER, text = "what are you doing now", createdAt = now + 1_000L),
                CoreMessage(id = "j1", author = ChatAuthor.JARVIS, text = "Full stored reply", createdAt = now + 2_000L),
            ),
        )
        val (prompt, reply) = FloatingHudStateMachine.extractLiveConversation(state, sessionStartedAtMs = now)
        assertEquals("what are you doing now", prompt)
        assertEquals("Standing by quietly in the background, sir.", reply)
    }

    @Test
    fun wakeWordReliablyCapturesJarvisBackgroundQueryAndIgnoresUnrelatedAudio() {
        val direct = WakeWord.parse("Jarvis what are you doing now", wakeWord = "jarvis", requireWakeWord = true)
        assertTrue(direct.addressed)
        assertFalse(direct.summonsOnly)
        assertEquals("what are you doing now", direct.command)

        val polite = WakeWord.parse("Hey Jarvis, what are you doing now?", wakeWord = "jarvis", requireWakeWord = true)
        assertTrue(polite.addressed)
        assertEquals("what are you doing now?", polite.command)

        val phonetic = WakeWord.parse("Jervis what are you doing now", wakeWord = "jarvis", requireWakeWord = true)
        assertTrue(phonetic.addressed)
        assertEquals("what are you doing now", phonetic.command)

        val dotted = WakeWord.parse("J.A.R.V.I.S. open YouTube", wakeWord = "jarvis", requireWakeWord = true)
        assertTrue(dotted.addressed)
        assertEquals("open YouTube", dotted.command)

        val youtubeChatter = WakeWord.parse("Welcome back to the channel everyone", wakeWord = "jarvis", requireWakeWord = true)
        assertFalse(youtubeChatter.addressed)
    }

    @Test
    fun offlineEngineAnswersWhatAreYouDoingNowNaturally() {
        val reply = OfflineNaturalEngine.tryAnswerDeterministic(
            userText = "what are you doing now",
            ownerTitle = "sir",
            ownerName = "Sahil",
            modelDisplayName = "LFM2.5 350M",
            modelParameterBadge = "350M",
            modelSizeLabel = "240 MB",
            modelBestUse = "Fast offline chat",
            priorDialogue = emptyList(),
            memoryLookup = { null },
            allMemoriesSummary = { null },
        )
        assertNotNull(reply)
        assertTrue(reply!!.contains("sir", ignoreCase = true))
        assertTrue(reply.contains("background", ignoreCase = true))
    }
}
