package com.jarvis.assistant.service

import android.Manifest
import android.animation.ValueAnimator
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.view.animation.OvershootInterpolator
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.jarvis.assistant.MainActivity
import com.jarvis.assistant.R
import com.jarvis.assistant.core.JarvisCore
import com.jarvis.assistant.ui.FloatingDismissDockOverlay
import com.jarvis.assistant.ui.FloatingHudCallbacks
import com.jarvis.assistant.ui.FloatingHudOverlayRoot
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Premium Jetpack Compose Floating J.A.R.V.I.S. HUD Overlay Service.
 *
 * Floats an animated Iron Man 3 Arc Reactor orb & expandable glassmorphic Stark HUD
 * over any other Android app while keeping hands-free background wake-word listening
 * active ("Jarvis, what are you doing now?") so Jarvis hears, displays live captions,
 * and talks back aloud without leaving the current app.
 */
class JarvisFloatingHudService :
    LifecycleService(),
    SavedStateRegistryOwner,
    ViewModelStoreOwner {

    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    private val overlayViewModelStore = ViewModelStore()
    override val viewModelStore: ViewModelStore
        get() = overlayViewModelStore

    private lateinit var core: JarvisCore
    private var windowManager: WindowManager? = null
    private var mainComposeView: ComposeView? = null
    private var mainParams: WindowManager.LayoutParams? = null

    private var dismissComposeView: ComposeView? = null
    private var dismissParams: WindowManager.LayoutParams? = null
    private var dismissViewAttached = false

    private var snapAnimator: ValueAnimator? = null
    private var autoCollapseJob: Job? = null
    private val sessionStartedAtMs = System.currentTimeMillis()

    // Authoritative docked orb coordinates so collapsing returns to the owner's preferred bezel spot
    private var dockedOrbX = 0
    private var dockedOrbY = 0
    private var expandedCardY = 0

    // Jitter-free screen-space drag anchors
    private var dragStartWindowX = 0
    private var dragStartWindowY = 0
    private var dragStartScreenX = 0f
    private var dragStartScreenY = 0f
    private var wasDismissHot = false

    private val _snapshot = MutableStateFlow(FloatingHudSnapshot())

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> _snapshot.update { it.copy(screenInteractive = false) }
                Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT ->
                    _snapshot.update { it.copy(screenInteractive = true) }
            }
        }
    }
    private var screenReceiverRegistered = false

    override fun onCreate() {
        savedStateRegistryController.performAttach()
        savedStateRegistryController.performRestore(null)
        super.onCreate()

        core = JarvisCore.get(this)

        if (!Settings.canDrawOverlays(this)) {
            _isRunning.value = false
            stopSelf()
            return
        }

        createNotificationChannel()
        val promoted = promoteForeground()
        if (!promoted) {
            _isRunning.value = false
            stopSelf()
            return
        }

        _isRunning.value = true
        registerScreenStateReceiver()
        setupOverlayWindow()
        observeCoreRuntime()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }

            ACTION_EXPAND -> {
                setDisplayMode(FloatingHudDisplayMode.EXPANDED_CARD, pinOpen = true)
            }

            ACTION_SPEAK_NOW -> {
                setDisplayMode(FloatingHudDisplayMode.EXPANDED_CARD, pinOpen = false)
                core.startManualListening()
            }

            else -> {
                val shouldArmBackground = intent?.getBooleanExtra(EXTRA_ENABLE_BACKGROUND_WAKE, true) ?: true
                if (shouldArmBackground && hasMicPermission() && core.settings.value.masterEnabled) {
                    core.startBackgroundListening()
                }
            }
        }
        return START_STICKY
    }

    private fun promoteForeground(): Boolean {
        val notification = buildNotification(
            wakeArmed = hasMicPermission() && core.state.value.serviceActive,
        )
        val specialUseType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        val preferredType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && hasMicPermission()) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE or ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
        } else {
            specialUseType
        }

        return runCatching {
            ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, preferredType)
            true
        }.getOrElse {
            // If Android blocks the microphone FGS type from a non-foreground trigger,
            // fall back cleanly to specialUse so the floating overlay never crashes.
            runCatching {
                ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, specialUseType)
                true
            }.getOrDefault(false)
        }
    }

    private fun setupOverlayWindow() {
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val dm = resources.displayMetrics
        val orbSizePx = dpToPx(82)
        val marginPx = dpToPx(10)

        dockedOrbX = (dm.widthPixels - orbSizePx - marginPx).coerceAtLeast(marginPx)
        dockedOrbY = (dm.heightPixels * 0.28f).toInt()
        expandedCardY = dpToPx(72)

        val power = getSystemService(PowerManager::class.java)
        _snapshot.update { it.copy(screenInteractive = power?.isInteractive ?: true) }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dockedOrbX
            y = dockedOrbY
        }
        mainParams = params

        val callbacks = buildCallbacks()
        val view = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setViewTreeLifecycleOwner(this@JarvisFloatingHudService)
            setViewTreeSavedStateRegistryOwner(this@JarvisFloatingHudService)
            setViewTreeViewModelStoreOwner(this@JarvisFloatingHudService)
            setContent {
                val state by _snapshot.collectAsState()
                FloatingHudOverlayRoot(
                    snapshot = state,
                    callbacks = callbacks,
                )
            }
        }
        mainComposeView = view

        runCatching { windowManager?.addView(view, params) }
            .onFailure {
                android.util.Log.e("JarvisFloatingHud", "Failed to attach floating HUD window", it)
                stopSelf()
            }
    }

    private fun buildCallbacks(): FloatingHudCallbacks = FloatingHudCallbacks(
        onTapOrb = {
            val current = _snapshot.value
            if (current.visualState == FloatingHudVisualState.SPEAKING) {
                core.interruptSpeech()
                setDisplayMode(FloatingHudDisplayMode.EXPANDED_CARD, pinOpen = false)
            } else {
                setDisplayMode(FloatingHudDisplayMode.EXPANDED_CARD, pinOpen = false)
                if (hasMicPermission()) {
                    core.startManualListening()
                }
            }
        },
        onLongPressOrb = {
            performLightHaptic()
            openFullApp()
        },
        onDragStart = { localX, localY ->
            snapAnimator?.cancel()
            val params = mainParams ?: return@FloatingHudCallbacks
            dragStartWindowX = params.x
            dragStartWindowY = params.y
            dragStartScreenX = params.x + localX
            dragStartScreenY = params.y + localY
            wasDismissHot = false
            _snapshot.update { it.copy(isDragging = true, dismissZoneHot = false) }
            if (_snapshot.value.displayMode == FloatingHudDisplayMode.DOCKED_ORB) {
                showDismissDock()
            }
        },
        onDragMove = { localX, localY ->
            val params = mainParams ?: return@FloatingHudCallbacks
            val view = mainComposeView ?: return@FloatingHudCallbacks
            val dm = resources.displayMetrics
            val currentScreenX = params.x + localX
            val currentScreenY = params.y + localY
            val deltaX = (currentScreenX - dragStartScreenX).toInt()
            val deltaY = (currentScreenY - dragStartScreenY).toInt()

            val mode = _snapshot.value.displayMode
            val viewW = view.width.takeIf { it > 0 } ?: dpToPx(if (mode == FloatingHudDisplayMode.DOCKED_ORB) 82 else 326)
            val viewH = view.height.takeIf { it > 0 } ?: dpToPx(if (mode == FloatingHudDisplayMode.DOCKED_ORB) 82 else 220)

            val newX = if (mode == FloatingHudDisplayMode.DOCKED_ORB) {
                (dragStartWindowX + deltaX).coerceIn(-dpToPx(12), dm.widthPixels - viewW + dpToPx(12))
            } else {
                FloatingHudGeometry.computeExpandedWindowX(dm.widthPixels, viewW, dpToPx(10))
            }
            val newY = FloatingHudGeometry.clampY(
                y = dragStartWindowY + deltaY,
                viewHeight = viewH,
                screenHeight = dm.heightPixels,
                topInsetPx = dpToPx(36),
                bottomInsetPx = dpToPx(32),
            )
            params.x = newX
            params.y = newY
            if (mode == FloatingHudDisplayMode.DOCKED_ORB) {
                dockedOrbX = newX
                dockedOrbY = newY
                val hot = FloatingHudGeometry.isInDismissZone(
                    orbCenterX = newX + viewW / 2f,
                    orbCenterY = newY + viewH / 2f,
                    screenWidth = dm.widthPixels,
                    screenHeight = dm.heightPixels,
                    dismissRadiusPx = dpToPx(78).toFloat(),
                    bottomOffsetPx = dpToPx(76).toFloat(),
                )
                if (hot != wasDismissHot) {
                    wasDismissHot = hot
                    if (hot) performLightHaptic()
                    _snapshot.update { it.copy(dismissZoneHot = hot) }
                }
            } else {
                expandedCardY = newY
            }
            updateMainLayout()
        },
        onDragEnd = {
            val wasHot = _snapshot.value.dismissZoneHot
            val mode = _snapshot.value.displayMode
            hideDismissDock()
            _snapshot.update { it.copy(isDragging = false, dismissZoneHot = false) }
            if (mode == FloatingHudDisplayMode.DOCKED_ORB) {
                if (wasHot) {
                    performLightHaptic()
                    stopSelf()
                } else {
                    animateOrbEdgeSnap()
                }
            }
        },
        onCollapseToOrb = {
            setDisplayMode(FloatingHudDisplayMode.DOCKED_ORB, pinOpen = false)
        },
        onTogglePin = {
            val nextPinned = !_snapshot.value.pinnedOpen
            _snapshot.update { it.copy(pinnedOpen = nextPinned) }
            if (nextPinned) {
                autoCollapseJob?.cancel()
            } else {
                maybeScheduleAutoCollapse()
            }
        },
        onToggleQuickInput = {
            val nextMode = if (_snapshot.value.displayMode == FloatingHudDisplayMode.QUICK_INPUT) {
                FloatingHudDisplayMode.EXPANDED_CARD
            } else {
                FloatingHudDisplayMode.QUICK_INPUT
            }
            setDisplayMode(nextMode, pinOpen = nextMode == FloatingHudDisplayMode.QUICK_INPUT)
        },
        onSubmitText = { text ->
            hideSoftKeyboard()
            setDisplayMode(FloatingHudDisplayMode.EXPANDED_CARD, pinOpen = false)
            core.send(text)
        },
        onPrimaryVoiceAction = {
            val vs = _snapshot.value.visualState
            val isBusy = vs == FloatingHudVisualState.LISTENING ||
                vs == FloatingHudVisualState.THINKING ||
                vs == FloatingHudVisualState.SPEAKING ||
                vs == FloatingHudVisualState.TOOL_ACTIVE
            if (isBusy) {
                core.stopAll()
            } else if (hasMicPermission()) {
                core.startManualListening()
            } else {
                openFullApp()
            }
        },
        onToggleBackgroundWake = {
            if (core.state.value.serviceActive) {
                core.stopBackgroundListening()
            } else if (hasMicPermission()) {
                core.startBackgroundListening()
            } else {
                openFullApp()
            }
        },
        onApproveConfirmation = {
            core.approveConfirmation()
        },
        onRejectConfirmation = {
            core.rejectConfirmation()
        },
        onOpenFullApp = {
            openFullApp()
        },
        onCloseHud = {
            stopSelf()
        },
    )

    private fun observeCoreRuntime() {
        lifecycleScope.launch {
            combine(core.state, core.settings) { runtime, settings ->
                runtime to settings
            }.collect { (runtime, settings) ->
                val micGranted = hasMicPermission()
                val visualState = FloatingHudStateMachine.deriveVisualState(runtime, micGranted)
                val (promptText, replyText) = FloatingHudStateMachine.extractLiveConversation(
                    core = runtime,
                    sessionStartedAtMs = sessionStartedAtMs,
                )

                val prev = _snapshot.value
                val shouldAutoExpand = prev.displayMode == FloatingHudDisplayMode.DOCKED_ORB &&
                    !prev.isDragging &&
                    FloatingHudStateMachine.shouldAutoExpand(visualState, runtime.wakeWordHeard)

                _snapshot.update { current ->
                    current.copy(
                        visualState = visualState,
                        colorTheme = settings.persona.hudColorTheme,
                        wakeWord = settings.voice.wakeWord.ifBlank { "Jarvis" },
                        ownerTitle = settings.profile.title.ifBlank { "sir" },
                        backgroundWakeEnabled = runtime.serviceActive,
                        hasMicPermission = micGranted,
                        audioLevel = runtime.audioLevel,
                        partialTranscript = runtime.partialTranscript,
                        lastUserPrompt = promptText,
                        liveReplyText = replyText,
                        toolActivity = runtime.toolActivity,
                        errorText = runtime.error,
                        pendingConfirmation = runtime.pendingConfirmation,
                    )
                }

                if (shouldAutoExpand) {
                    setDisplayMode(FloatingHudDisplayMode.EXPANDED_CARD, pinOpen = false)
                }

                if (prev.backgroundWakeEnabled != runtime.serviceActive) {
                    val nm = getSystemService(NotificationManager::class.java)
                    nm?.notify(NOTIFICATION_ID, buildNotification(wakeArmed = runtime.serviceActive))
                }

                maybeScheduleAutoCollapse()
            }
        }
    }

    private fun setDisplayMode(mode: FloatingHudDisplayMode, pinOpen: Boolean) {
        val prevMode = _snapshot.value.displayMode
        if (mode != FloatingHudDisplayMode.QUICK_INPUT && prevMode == FloatingHudDisplayMode.QUICK_INPUT) {
            hideSoftKeyboard()
        }

        _snapshot.update {
            it.copy(
                displayMode = mode,
                pinnedOpen = if (mode == FloatingHudDisplayMode.DOCKED_ORB) false else pinOpen,
            )
        }

        val params = mainParams ?: return
        val dm = resources.displayMetrics
        when (mode) {
            FloatingHudDisplayMode.DOCKED_ORB -> {
                autoCollapseJob?.cancel()
                params.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                val orbSize = dpToPx(82)
                val (snapX, edge) = FloatingHudGeometry.computeEdgeSnapX(
                    currentX = dockedOrbX,
                    viewWidth = orbSize,
                    screenWidth = dm.widthPixels,
                    marginPx = dpToPx(10),
                )
                dockedOrbX = snapX
                dockedOrbY = FloatingHudGeometry.clampY(
                    y = dockedOrbY,
                    viewHeight = orbSize,
                    screenHeight = dm.heightPixels,
                    topInsetPx = dpToPx(42),
                    bottomInsetPx = dpToPx(52),
                )
                params.x = dockedOrbX
                params.y = dockedOrbY
                _snapshot.update { it.copy(dockEdge = edge) }
            }

            FloatingHudDisplayMode.EXPANDED_CARD -> {
                params.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                val cardWidth = dpToPx(326)
                params.x = FloatingHudGeometry.computeExpandedWindowX(dm.widthPixels, cardWidth, dpToPx(10))
                params.y = FloatingHudGeometry.clampY(
                    y = expandedCardY,
                    viewHeight = dpToPx(260),
                    screenHeight = dm.heightPixels,
                    topInsetPx = dpToPx(40),
                    bottomInsetPx = dpToPx(48),
                )
            }

            FloatingHudDisplayMode.QUICK_INPUT -> {
                autoCollapseJob?.cancel()
                params.flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                params.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN or
                    WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
                val cardWidth = dpToPx(326)
                params.x = FloatingHudGeometry.computeExpandedWindowX(dm.widthPixels, cardWidth, dpToPx(10))
                params.y = FloatingHudGeometry.clampY(
                    y = expandedCardY,
                    viewHeight = dpToPx(300),
                    screenHeight = dm.heightPixels,
                    topInsetPx = dpToPx(40),
                    bottomInsetPx = dpToPx(120),
                )
            }
        }
        updateMainLayout()
        maybeScheduleAutoCollapse()
    }

    private fun maybeScheduleAutoCollapse() {
        val current = _snapshot.value
        if (FloatingHudStateMachine.shouldScheduleAutoCollapse(
                displayMode = current.displayMode,
                visualState = current.visualState,
                pinnedOpen = current.pinnedOpen,
            )
        ) {
            if (autoCollapseJob?.isActive == true) return
            autoCollapseJob = lifecycleScope.launch {
                delay(FloatingHudGeometry.AUTO_COLLAPSE_LINGER_MS)
                val latest = _snapshot.value
                if (FloatingHudStateMachine.shouldScheduleAutoCollapse(
                        displayMode = latest.displayMode,
                        visualState = latest.visualState,
                        pinnedOpen = latest.pinnedOpen,
                    )
                ) {
                    setDisplayMode(FloatingHudDisplayMode.DOCKED_ORB, pinOpen = false)
                }
            }
        } else {
            autoCollapseJob?.cancel()
            autoCollapseJob = null
        }
    }

    private fun animateOrbEdgeSnap() {
        val params = mainParams ?: return
        val dm = resources.displayMetrics
        val orbSize = mainComposeView?.width?.takeIf { it > 0 } ?: dpToPx(82)
        val (targetX, edge) = FloatingHudGeometry.computeEdgeSnapX(
            currentX = params.x,
            viewWidth = orbSize,
            screenWidth = dm.widthPixels,
            marginPx = dpToPx(10),
        )
        _snapshot.update { it.copy(dockEdge = edge) }

        val startX = params.x
        snapAnimator?.cancel()
        snapAnimator = ValueAnimator.ofInt(startX, targetX).apply {
            duration = 280L
            interpolator = OvershootInterpolator(0.65f)
            addUpdateListener { anim ->
                val xVal = anim.animatedValue as Int
                params.x = xVal
                dockedOrbX = xVal
                updateMainLayout()
            }
            start()
        }
    }

    private fun showDismissDock() {
        if (dismissViewAttached) return
        val wm = windowManager ?: return
        val params = dismissParams ?: WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            y = dpToPx(44)
        }.also { dismissParams = it }

        val view = dismissComposeView ?: ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setViewTreeLifecycleOwner(this@JarvisFloatingHudService)
            setViewTreeSavedStateRegistryOwner(this@JarvisFloatingHudService)
            setViewTreeViewModelStoreOwner(this@JarvisFloatingHudService)
            setContent {
                val state by _snapshot.collectAsState()
                FloatingDismissDockOverlay(
                    colorTheme = state.colorTheme,
                    hot = state.dismissZoneHot,
                )
            }
        }.also { dismissComposeView = it }

        runCatching {
            wm.addView(view, params)
            dismissViewAttached = true
        }
    }

    private fun hideDismissDock() {
        if (!dismissViewAttached) return
        val view = dismissComposeView ?: return
        runCatching { windowManager?.removeView(view) }
        dismissViewAttached = false
    }

    private fun updateMainLayout() {
        val view = mainComposeView ?: return
        val params = mainParams ?: return
        if (view.isAttachedToWindow) {
            runCatching { windowManager?.updateViewLayout(view, params) }
        }
    }

    private fun openFullApp() {
        val appIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        runCatching { startActivity(appIntent) }
    }

    private fun hideSoftKeyboard() {
        val view = mainComposeView ?: return
        val imm = getSystemService(InputMethodManager::class.java)
        runCatching { imm?.hideSoftInputFromWindow(view.windowToken, 0) }
    }

    private fun performLightHaptic() {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(VibratorManager::class.java)
                vm?.defaultVibrator?.vibrate(
                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK),
                )
            } else {
                @Suppress("DEPRECATION")
                val v = getSystemService(Vibrator::class.java)
                v?.vibrate(VibrationEffect.createOneShot(18L, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
    }

    private fun hasMicPermission(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()

    private fun registerScreenStateReceiver() {
        if (screenReceiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(screenReceiver, filter, RECEIVER_NOT_EXPORTED)
            } else {
                registerReceiver(screenReceiver, filter)
            }
            screenReceiverRegistered = true
        }
    }

    override fun onDestroy() {
        _isRunning.value = false
        snapAnimator?.cancel()
        autoCollapseJob?.cancel()
        if (screenReceiverRegistered) {
            runCatching { unregisterReceiver(screenReceiver) }
            screenReceiverRegistered = false
        }
        hideDismissDock()
        mainComposeView?.let { view ->
            runCatching { windowManager?.removeView(view) }
        }
        mainComposeView = null
        dismissComposeView = null
        overlayViewModelStore.clear()
        val nm = getSystemService(NotificationManager::class.java)
        nm?.cancel(NOTIFICATION_ID)
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "J.A.R.V.I.S. Floating HUD",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Keeps the floating J.A.R.V.I.S. Arc Reactor window active over other apps."
            setShowBadge(false)
        }
        val nm = getSystemService(NotificationManager::class.java)
        nm?.createNotificationChannel(channel)
    }

    private fun buildNotification(wakeArmed: Boolean): Notification {
        val stopIntent = Intent(this, JarvisFloatingHudService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPi = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val speakIntent = Intent(this, JarvisFloatingHudService::class.java).apply {
            action = ACTION_SPEAK_NOW
        }
        val speakPi = PendingIntent.getService(
            this,
            3,
            speakIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val openIntent = Intent(this, MainActivity::class.java)
        val openPi = PendingIntent.getActivity(
            this,
            2,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val subtitle = if (wakeArmed) {
            "Listening for \"Jarvis\" in background • Tap orb anytime"
        } else {
            "Floating Arc Reactor active • Tap orb to speak anytime"
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_jarvis)
            .setContentTitle("J.A.R.V.I.S. Floating Window")
            .setContentText(subtitle)
            .setContentIntent(openPi)
            .addAction(android.R.drawable.ic_btn_speak_now, "Speak", speakPi)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Close HUD", stopPi)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "jarvis_floating_hud"
        const val NOTIFICATION_ID = 4040
        const val ACTION_START = "com.jarvis.assistant.action.START_FLOATING_HUD"
        const val ACTION_STOP = "com.jarvis.assistant.action.STOP_FLOATING_HUD"
        const val ACTION_EXPAND = "com.jarvis.assistant.action.EXPAND_FLOATING_HUD"
        const val ACTION_SPEAK_NOW = "com.jarvis.assistant.action.SPEAK_FLOATING_HUD"
        const val EXTRA_ENABLE_BACKGROUND_WAKE = "enable_background_wake"

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        fun start(
            context: Context,
            enableBackgroundListening: Boolean = true,
        ): Boolean {
            if (!Settings.canDrawOverlays(context)) {
                return false
            }
            val intent = Intent(context, JarvisFloatingHudService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_ENABLE_BACKGROUND_WAKE, enableBackgroundListening)
            }
            return runCatching {
                ContextCompat.startForegroundService(context, intent)
                true
            }.getOrElse {
                android.util.Log.w("JarvisFloatingHud", "Failed to start floating HUD service", it)
                false
            }
        }

        fun stop(context: Context) {
            runCatching {
                context.stopService(Intent(context, JarvisFloatingHudService::class.java))
            }
            _isRunning.value = false
        }
    }
}
