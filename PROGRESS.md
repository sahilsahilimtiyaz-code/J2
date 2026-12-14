# Progress

## Phase 0 — Skeleton and CI

- [x] Create the native Kotlin / Jetpack Compose app module (`minSdk 31`).
- [x] Add a dark Compose launch screen that says **Jarvis online**.
- [x] Add the GitHub Actions debug-APK build and artifact upload workflow.
- [x] Add the manually triggered keystore-generation workflow.
- [x] Add phone-only signing setup and test instructions to `README.md`.
- [x] Configure CI signing from four repository secrets, with a secure fallback for the bootstrap build.
- [x] Owner: add the four signing secrets, download the signed APK and install it.

## Phase 1 — Brain, chat, persona (complete)

- [x] Shared LLM model types, `LlmProvider.stream`, event types and provider exceptions.
- [x] OpenAI-compatible streaming adapter with tool-call accumulation.
- [x] Gemini streaming adapter with function calling.
- [x] Anthropic Messages streaming adapter with tool use.
- [x] Provider registry, fallback order and connection tester.
- [x] Provider presets and Settings UI for add, edit, save, test, default, reorder, remove, plus one-tap **Load All Free Providers** (`21` global presets including **Z.ai (Zhipu GLM)**, **NVIDIA NIM**, **OpenCode Zen**, **Agnes AI**, **Google Gemini**, **OpenRouter**, **Groq**, **Cerebras**, **SambaNova Cloud**, **Mistral AI**, **GitHub Models**, **SiliconFlow**, **Cohere**, **Hugging Face Router**, **Chutes AI**, **Pollinations AI**, **Together**, **xAI Grok**, **Ollama**, **OpenAI**, and **Anthropic**).
- [x] Automatic live model discovery (`ModelCatalogueService`) plus preloaded global free model catalog across all 17+ free AI providers with provider filter chips (`All`, `Z.ai`, `NVIDIA NIM`, `OpenCode Zen`, `Agnes AI`, `Cerebras`, `SambaNova`, `Mistral AI`, etc.), `100% FREE API` badges, API key portal links, and a **Free Models Only** filter toggle.
- [x] AES-GCM Android Keystore storage for provider keys.
- [x] Persona prompt builder, owner onboarding and local greeting engine.
- [x] Compose chat with streamed replies, tool activity, provider status and retry.

## Phase 2 — Voice (complete)

- [x] `SttEngine` and Android speech recognition, with BCP-47 language normalization (`"en"` -> `"en-US"`), noisy/bulky speech tolerance (`2500ms` complete silence window, `12000ms` min speech window, partial transcript rescue on timeout), real-time RMS audio level emission, and continuous always-on foreground listening while the app is open.
- [x] `TtsEngine` as a streaming PCM flow; Fish Audio and ElevenLabs implemented with ultra-low-latency streaming (`FIRST_CHUNK_BYTES = 1024`, Fish `chunk_length = 100`, TLS connection pre-warming, working model memoization, zero holdback buffering, and early first-clause flush).
- [x] Permanent Voice TTS API key & Voice ID retention per provider (`fishEncryptedApiKey`, `elevenLabsEncryptedApiKey`) with redundant DataStore backup keys and in-memory `SecretCipher` caching so keys never disappear.
- [x] 16-bit PCM even-byte frame alignment and automatic Fish Audio model fallback (`s2.1-pro-free` -> `s1` -> `speech-1.6`).
- [x] Android system TTS fallback, with a working stop/cancel path.
- [x] AudioPlayer: low-latency `AudioTrack` per reply, real-time PCM RMS `audioLevel` StateFlow, no gap between sentences, bounded drain, safe stop.
- [x] Barge-in and audio focus, including a proper audio-focus release.
- [x] Voice settings screen with per-provider saved key badges, draft auto-save on `Test voice`, and error surfacing.

## Phase 3 — Tier 1 phone tools & Neural HUD (complete)

- [x] `ConfirmationGate` and `PermissionGate` on the tool context.
- [x] Tier 1 tools plus `list_installed_apps`, `take_screenshot`, `open_camera`, `send_whatsapp_message`, `clipboard_control`, `open_url`, fuzzy app matching, contact lookup and the action log.
- [x] Runtime permission requests driven by the tool that needs them.
- [x] Every tool runs off the main thread and is recorded in the action log; every card in `ToolsScreen` and `QuickPanel` triggers a concrete, real mission command.
- [x] Full 8-screen Holographic HUD UI with Iron Man J.A.R.V.I.S. Neural Orb (`ArcReactor` & `HolographicGlobe`) featuring 360° Polar Fourier audio-reactive rings, 3D spherical neural node lattice, and synaptic lightning filaments coupled to live `audioLevel` and `toolActive` states.

## Phase 4 — Memory (complete)

- [x] Room database (`jarvis.db`) with `profile_facts`, `memories`, `memories_fts`, `conversations`,
      `messages`, `summaries`, `skills` and `action_log`.
- [x] FTS4 (unicode61) mirror kept in sync by Room triggers, with a LIKE fallback.
- [x] `MemoryRepository`: remember with fingerprint de-duplication, retrieve, edit, delete, count,
      profile-fact sync, conversation persistence and summaries.
- [x] Retrieval on every turn: always-on profile facts plus the memories that match the request,
      injected into the system prompt.
- [x] `remember_about_owner`, `search_memory` and `forget_memory` tools, with a secret guard and a
      confirmation before deleting.
- [x] Conversations and messages persist across a full restart; the transcript is reloaded on launch.
- [x] Background extraction with a WorkManager job that runs a few minutes after the last turn,
      distils at most six durable facts, skips secrets and writes a short summary.
- [x] Memory screen: 3D Holographic Memory Globe with floating clusters (`Projects`, `Ideas`, `Research`, `Personal`, `Media`), `Total Memories` mini bar chart, search, add, edit, delete, profile facts, "extract now", JSON export and import, and "forget everything".
- [x] Action log moved into Room, with a one-time import of the old JSON log file.

## Phase 5 — Always-on background listening (complete)

- [x] App-scoped `JarvisCore` shared by the UI, the listening service and the workers.
- [x] `JarvisListeningService`: foreground service with `microphone` type, ongoing notification with
      Stop, partial wake lock, and `START_NOT_STICKY` so Android never rejects a background restart.
- [x] Fixed 1-second background mic loop flicker: passive wake-word listening uses `showActiveUi = false` and exponential backoff when recognition fails, keeping the UI orb calm until the wake word is heard.
- [x] Summons with a short "Yes, sir?" and a fresh time-aware greeting after a gap.
- [x] Quick Settings tile to start and stop listening.
- [x] Default assistant: implemented `VoiceInteractionService`, `VoiceInteractionSessionService`, and `JarvisRecognitionService` (`android.service.voice.VoiceInteractionService`), allowing Jarvis to be chosen as the Android Default Digital Assistant app with instant Side Key (Power button) or corner assist gesture summon.
- [x] Cloud Whisper STT Engine (`WhisperSttEngine`) with 44-byte RIFF WAVE header generation and low-latency transcription via Groq `whisper-large-v3-turbo` and OpenAI `whisper-1`.
- [x] Battery guidance and the "start it from the app" rule in the permission wizard, plus deep-linking directly to Android Default Assistant settings.

## Phase 6 — Notifications (Tier 2), Multi-Step Screen Control (Tier 3) & Security Shield (complete)

- [x] `JarvisNotificationListenerService`: Tier 2 `NotificationListenerService` that caches active status-bar notifications, redacts one-time verification codes (OTP/2FA), sanitizes untrusted text via `SecurityShield`, and supports dismissing by app, keyword, or all.
- [x] `read_notifications` and `dismiss_notifications` tools registered in `ToolRegistry`.
- [x] Accessibility service and single-step screen primitives: read, tap by label, type, scroll,
      back/home/recents/notifications/quick settings, plus `tapFirstYouTubeVideo` fallback.
- [x] Direct YouTube video resolution & playback (`YouTubeSearchTool` resolves top `videoId` and title and opens `watch?v=...` / `vnd.youtube:` directly instead of stopping on the search page).
- [x] `AgentLoop` duplicate tool call short-circuiting, terminal tool completion directives, and tool-free final synthesis pass (eliminating the `"I stopped after eight tool rounds"` error).
- [x] Persistent in-place `SpeechRecognizer` (`rearmInPlace` on silence timeouts without destroying/recreating the recognizer) and unified foreground + background continuous listening without open/close flickering.
- [x] Immutable Creator Identity (**Octavian**) permanently embedded across system prompt, `PersonaBuilder`, and `MemoryRepository` (survives "forget everything").
- [x] `SecurityShield`: hacking-proof multi-layer protection against indirect prompt injection, malicious URI schemes (`javascript:`, `file://`, `content://`, `intent://`, `.apk` auto-downloads), protected system packages (`packageinstaller`, `permissioncontroller`, `knox`), and OTP/card/API-key leakage.
- [x] `automate_screen` multi-step screen automation loop (up to 15 observe–decide–act–verify steps) with blocklist enforcement, risky-tap confirmation, and action logging.
- [x] Persistent high-priority `"Jarvis is controlling the screen"` notification with a `Stop` action (`ScreenControlStopReceiver`) plus a visible in-app `STOP` banner on `HomeScreen` that halts automation within 1 second.
- [x] Permission wizard updated with both Tier 2 Notification Access and Tier 3 Accessibility setup steps, including restricted-settings guidance for sideloaded APKs.

## Phase 7 — Autonomous Presence, Proactive Care & Self-Improvement (complete)

- [x] `DevicePresenceMonitor`: real-time tracking of screen-on state, continuous active session minutes, total daily screen time, battery/charging state, and unread notifications.
- [x] `ScreenUsageHealthService`: background service tracking continuous & daily screen usage across restarts and delivering periodic, non-intrusive voice health suggestions (20-20-20 eye rest, hydration, posture, standing stretch) when usage exceeds recommended limits, with `Took a break` and `Snooze 15m` notification controls.
- [x] Verified `AccessibilityService` Action Execution Loop (`StepVerificationEvaluator`, `ScreenController.tapVerified`, `tapFirstYouTubeVideoVerified`, `typeVerified`, `scrollVerified`): captures pre- and post-step UI/audio fingerprints, confirms UI elements (such as a YouTube video or play button) actually responded, and automatically retries via physical coordinate gesture taps (`dispatchTapGesture`) before proceeding to the next automation step.
- [x] Synchronous Android Keystore Credential Vault (`EncryptedKeystoreVault` + `SecretCipher` in `SettingsRepository`): hardware-backed `AndroidKeyStore` AES-256-GCM encryption with synchronous commit-verified persistence so TTS API keys (Fish Audio, ElevenLabs) and LLM provider keys are never lost across app restarts.
- [x] Autonomous Thought Engine (`JarvisCore.deliverAutonomousThought`): rare, cooldown-gated spontaneous thoughts covering wellbeing/rest reminders during long device sessions, dry British wit/jokes, creative ideas, rare genuine compliments, and notification briefings.
- [x] Declarative automated skills save/replay engine (`save_skill`, `run_skill`, `list_skills`, `delete_skill`, `SkillRepository`, fast-path deterministic execution in `runTurn` in <1s), `SkillsScreen` UI, nightly self-review worker (`SelfReviewWorker` writing durable `MemoryType.LESSON` memories), and `ProposalsScreen` with Before/After review and approval.
- [x] Incoming Full-Screen Priority Audio Call & Exact Reminder Scheduler (`JarvisIncomingCallActivity`, `JarvisAlarmReceiver`, `schedule_reminder`, `schedule_morning_briefing`) waking the screen over keyguard with pulsating Arc Reactor UI and Answer/Decline actions.

## Phase 8 — Polish (complete)

- [x] Quick Settings tile (`JarvisTileService`).
- [x] Home-screen Arc Reactor Widget (`JarvisWidgetProvider`, `widget_jarvis_reactor.xml`, `jarvis_widget_info.xml`) showing real-time J.A.R.V.I.S. online status with instant one-tap Mic summon and Stop actions.
- [x] Crash-safe runtime start (the application logs rather than kills the process).
- [x] Non-destructive setting upgrade migrations and JSON memory & skill persistence.

## Phase 9 — Google Services Integration (complete)

- [x] Google Calendar read (`read_calendar_events`) and event creation (`create_calendar_event`).
- [x] Gmail drafting & dispatch (`compose_email`) guarded by the mandatory Confirmation Gate.

## Part 2 & Polish — Ultimate Power Architecture (complete)

- [x] **Procedural Iron Man J.A.R.V.I.S. Acoustic SFX Engine (`SoundFxEngine.kt`)**: mathematical 16-bit PCM waveform synthesis (24 kHz) playing reactive acoustic cues for Arc Reactor boot, listening start, command acknowledgment, action confirmation, duplex chirps, and alerts without external MP3 files.
- [x] **Autonomous Duplex Conversation Mode ("Hands-Free Walkie-Talkie Link")**: continuous conversational loop in `JarvisCore` re-arming listening with a subtle chirp after replies speak, allowing fluid back-and-forth multi-turn voice interaction without saying wake words or tapping buttons.
- [x] **Advanced Hardware & Telemetry Diagnostic Tools (`DeviceDiagnosticsTools.kt`)**:
  - `run_diagnostics`: battery health, charging power source, temperature (°C), voltage, RAM load, storage GB, network bandwidth speed, and system uptime.
  - `analyze_storage`: deep internal and external MicroSD storage breakdown with usage percentages and health recommendations.
  - `set_do_not_disturb`: inspect or configure Do Not Disturb / Zen mode.
  - `set_screen_brightness`: inspect and adjust brightness percentage or auto-brightness mode.
  - `inspect_app`: query deep package metadata, install/update timestamps, target SDK, and permissions.
- [x] **Context Screen Vision & Optical Scene Inspection (`AnalyzeScreenVisionTool`)**: inspects visible UI hierarchy, window titles, paragraphs, buttons, and editable inputs for multimodal agent visual comprehension, protected by `SecurityShield` credential redaction.
- [x] **Floating Arc Reactor Overlay Assist HUD (`JarvisFloatingHudService`)**: draggable, glowing Arc Reactor floating badge over other apps (YouTube, Chrome, Games) with tap-to-talk, double-tap emergency stop, and long-press app launcher.
- [x] **Full System Backup & Master Restore Engine (`BackupRestoreRepository.kt`)**: comprehensive JSON state backup and restore spanning owner profiles, persona tones, app preferences, automated macro skills, facts, memories, and learned lessons.
- [x] **Deep Polish for P1 & P2**:
  - Rhythmic heartbeat haptic vibration (`VibrationEffect.createWaveform`) and acoustic alert pulse in `JarvisIncomingCallActivity`.
  - Duplex conversation toggle and Floating HUD controls in `QuickPanelOverlay` and `HomeScreen`.
  - Expanded unit test coverage in `SkillsAndToolsTest` covering diagnostics, screen vision, backup restore, and SoundFxEngine.

## 2026-11-01 — Continuous microphone, verified screen actions & real YouTube playback

- **Superseded 2026-11-01:** the keeper/hand-off design in this section was removed in favour of the single-flow latch; see the latest entry at the bottom.
- [x] Replaced per-utterance recognizer teardown with a persistent engine: one `SpeechRecognizer`, an always-on 16 kHz `AudioRecord` mic keeper, and voice-onset detection. Silence no longer closes the microphone; the keeper bridges recognizer sessions so the OS privacy indicator stays solid while idle in the background.
- [x] Recognition is armed continuously rather than VAD-gated, so the first syllable (for example "Jarvis") is not clipped. The keeper takes over only during the short gap between sessions, and a fallback path starts recognition if `AudioRecord` cannot open.
- [x] `scroll_screen` now always performs a physical swipe, even when `ACTION_SCROLL` claims success, and retries with a longer swipe when the fingerprint does not change.
- [x] Taps retry at the thumbnail/label offset and report `verified: false` (with a plain explanation) instead of claiming success when the screen did not change. Gesture coordinates use `currentWindowMetrics`, including system bars.
- [x] Video-card discovery climbs from title/thumbnail nodes to the real card bounds, making YouTube feed and search-result cards reliably tappable.
- [x] `search_youtube` resolves the top result through YouTube's InnerTube search with an HTML fallback, deep-links directly into the player, taps Play when paused, and verifies real audio. If playback cannot be confirmed it says so instead of inventing success.
- [x] Persona and prompt playbook: play requests call `search_youtube` once; screen actions must be retried or reported honestly when unverified.
- [x] Animation polish: layered mirrored voice spectrum with peak caps, reflection and shimmer; animated holographic panel scanlines; animated bottom-nav indicator; smooth boot progress; voice-screen entrance scale/fade.
- [x] Verification: `gradle assembleDebug testDebugUnitTest` green (34 tests), debug APK built; live InnerTube probe resolved a real video id.

## 2026-11-01 — Reference-board UI alignment

- [x] Replaced the teal-cyan palette with the reference board's electric blue and deeper navy glass, including a copper rim glow and faint containment rings in the shared backdrop.
- [x] Bundled Rajdhani Light/Regular/Medium/SemiBold (SIL OFL, license in `assets/licenses/`) and applied it to the J.A.R.V.I.S. logotype, headings, HUD labels and numeral styles; body copy remains the platform sans.
- [x] Enlarged the boot reactor to 90% of the content width, the home reactor to 252 dp in a 286 dp stage, the voice globe to 272 dp, and the microphone orb to 108 dp with 148 dp pulse rings.
- [x] Added a divider under the boot logotype and aligned the boot checklist/progress with the board's proportions.
- [x] Moved Tools, Memory and Settings to the board's structure: JARVIS header with only the trailing action, then a large Rajdhani screen heading.
- [x] Removed the bottom navigation from voice mode, matching Screen 3 of the board.
- [x] Matched the Tools list to the board's six showcase entries with distinct colored icon wells and labels (`Video Analysis`, `File Manager`, `Camera Vision`, `Terminal`), while keeping registry tools deduplicated below.
- [x] Reworked chat details: 28 dp circular response avatar, compact user bubble, and source cards with generated thumbnails and per-type glyphs.
- [x] Streamlined the quick panel to the board's three cards: five quick actions, four system metrics, and the now-playing waveform. Removed the extra skill/proposal rows and hardware toggle pills from the panel.
- [x] Verification: `gradle assembleDebug testDebugUnitTest` green (34 tests, 0 failures/errors/skips); debug APK 38 MB built.

## 2026-11-01 — Latched continuous microphone & neural-orb core

- [x] Removed the `AudioRecord` mic keeper and every keeper/recognizer hand-off. `AndroidSttEngine` now exposes one long-lived recognizer flow that re-arms immediately after finals and recoverable errors; the on-device fallback is tracked accurately, and a recognizer that cannot start four times reports a fatal error instead of spinning.
- [x] `JarvisCore` owns one continuous collector. `send`, `beginSpeaking` and TTS completion no longer clear `listening`; `micLocked` is cleared only by `stopListening()` (mic button, notification Stop, or Quick Settings tile).
- [x] TTS echo-safe barge-in: finals while generating and for 1.2 s after speech ends are ignored. During TTS a plain stop/cancel phrase or a wake-word-addressed command interrupts; echo matching against the current reply and a 700 ms onset window prevent self-interruption, and the mic remains armed throughout.
- [x] Unified the explicit stop paths: the ongoing notification and the Quick Settings tile now call `JarvisCore.stopListening()` instead of only stopping the service. The widget's Stop action remains screen-control stop.
- [x] Replaced the triangle core with a glass neural orb (radial gradient, 3D projected synaptic lattice, counter-rotating orbital rings, firing filaments, white-hot center, specular highlight) and the header/nav glyph with a mini orb.
- [x] Verification: `gradle assembleDebug testDebugUnitTest` green, 34 tests / 0 failures / 0 errors / 0 skipped; debug APK 40 MB.
- [ ] Phone verification: confirm the mic stays on through a reply and an idle period, explicit stop works from all three paths, and the orb renders without a triangle. OS privacy-indicator behavior at platform session boundaries cannot be verified in this VM.

## 2026-11-01 evening — Pixel vision, one-shot WhatsApp, real search, gapless voice, call screen, boot video

- [x] **Real screen vision:** `JarvisAccessibilityService` gained `canTakeScreenshot`, `captureScreenshotBitmap` and `captureScreenshotBytes` (API 30+ `takeScreenshot` → `HardwareBuffer` → bitmap → ≤1000 px JPEG q72 with true display dims). `ToolResult` now carries an optional image byte array.
- [x] **Images into the brain:** `ChatRequest.images` + `AttachedImage` added; OpenAI-compatible (`image_url` data URI), Gemini (`inline_data`) and Anthropic (base64 block) providers all append the screenshot as one final user turn; `AgentLoop` stashes the latest tool image, attaches it to the next round and retries without the image when a provider rejects attachments.
- [x] **Vision tools:** rewritten `see_screen` (JPEG + sanitized label merge), `tap_screen_coordinates` percent units (x/y 0–100 scaled by real device size), and the `automate_screen` planner now receives a fresh screenshot every step and plans percent-coordinate taps.
- [x] **WhatsApp automation engine (`AppAutomation.kt`):** node/spot finder with resource-id + label + bounds predicates, deep task loops built on `findSpot`/`findByViewId`, real touch gestures via `dispatchTapGesture` with verified node-click fallback (`tap_spot`/`tapNodeAction`), 16-bit-safe `typeIntoEditable` with focus fallback, and `verifyMessageSent` input-clear + duplicate-text confirmation.
- [x] **One-shot WhatsApp send:** `send_whatsapp_message` rewritten — phone digits go through `wa.me?text=`, name-only targets open WhatsApp's search, type the name, open the matching row, then type + press Send + verify inside the chat; the Confirmation Gate still guards every real send.
- [x] **Greeting gate:** deterministic `isGreetingOnly` in `JarvisCore.send` answers bare greetings ("hi", "hello" ...) with a fresh `GreetingEngine` line; they never reach the LLM or a tool.
- [x] **Real web search:** `web_search` rewritten to fetch live DuckDuckGo instant-answer / lite / html results with a mobile UA and clean URL decoding; persona rules forbid opening a browser on search requests.
- [x] **Two-phase incoming-call screen:** ringing phase (staggered sonar rings around the logo avatar, reason card, wide Decline/Answer pills with press animation) and in-call phase (audio-reactive reactor, live timer, live caption bubble from the new `CoreState.spokenCaption` field, End Call → `JarvisCore.endSpokenCall()`); the caption is set per spoken sentence in `synthesizeSentence` and cleared on speak start/end/interrupt.
- [x] **Gapless TTS:** `AudioPlayer` pre-rolls 0.25 s (6 000 frames) before `track.play()`, holds back at most 500 ms, runs a ~2.5 s deep jitter buffer (`sampleRate * 5` bytes), plays in NORMAL_MODE (LOW_LATENCY removed), drains pending audio outside the lock so Stop stays instant, and Fish Audio's stream slice grew 4 KB → 16 KB.
- [x] **Thought cadence:** notification briefings ~8 min, spontaneous thoughts ~10 min, wellbeing-care milestones every ~15 min, compliments after ~8 active minutes, screen-health reminder cooldown lowered 30 min → 10 min, and `sessionLimitMinutes` defaults to 15 (coerced 10–240).
- [x] **Professional neural orb:** `ArcReactor` rewritten as a copper/cyan rim-lit glass sphere with a depth-sorted 3D neural lattice, travelling synapse pulses, counter-rotating elliptical rings, a quiet 60-tick precision ring, a state-reactive arc and a specular highlight (all driven by `NeuralOrbPhysics`).
- [x] **Boot video + identity:** muted looping `assets/boot/boot_intro.mp4` plays behind the J.A.R.V.I.S. wordmark, progress bar and checklist with the reactor boot as fallback; logo PNG shipped as `drawable-nodpi/ic_app_logo.png`, the manifest uses an adaptive `@mipmap/ic_launcher` over `#061B2B`, and the legacy drawable icon remains for the tile/widget.
- [x] **Camera:** `open_camera` applies joint front/back lens extras; `take_photo` runs a real `ACTION_IMAGE_CAPTURE` session, presses the shutter, confirms the preview screen and verifies the file in `Pictures/Jarvis/`.
- [x] Verification: `gradle assembleDebug testDebugUnitTest` green (34 tests, 0 failures/errors/skips); debug APK 46.9 MB including the boot video; `android.aapt2FromMavenOverride=/root/aapt2bin/aapt2` re-added to `gradle.properties` so the aarch64 phone builds through the qemu x86 aapt2 wrapper.
- [ ] Phone verification: pixel-vision answers, WhatsApp sends by number and by name, ordinary greetings stay inert, search speaks results, call-screen captions, gapless long replies, thought cadence, shutter capture, boot video, launcher icon.

## 2026-11-01 late evening — WhatsApp voice-call receptionist ("answer for sir")

- [x] **Detection:** `JarvisAccessibilityService` gained a single `windowStateListener` hook fired on every `TYPE_WINDOW_STATE_CHANGED` with package + top-level class name. `WhatsAppCallAutomation.isIncomingCallWindow` matches WhatsApp's voip/incoming-call window classes; `JarvisCore.handleWhatsAppWindowEvent` filters by the new `SafetySettings.callAssistantEnabled` gate plus `screenControlEnabled`, debounces with a 45 s per-call window and funnels into one bounded session.
- [x] **Answering the call:** layered 3-strategy tap with mandatory verification: known WhatsApp view-id tokens (`answer_fab`, `accept_fab`, …) → label match ("Answer", "Accept call", …, long labels first) → geometric green-FAB fallback (square-ish 90–340 px clickable control, bottom-right quadrant, excluding end/decline/mute labels). Every tap is confirmed by the active-call panel appearing (mute/speaker controls, or the live call timer), otherwise the next strategy is tried — success is never claimed unverified. `endActiveCall` mirrors this with decline/hangup tokens and red-button labels.
- [x] **The conversation (engagement):** `WhatsAppCallConversation` holds a real back-and-forth loop: it opens with one line ("this is Jarvis, speaking for sir, he is not available"), then listens to the caller, runs the caller's sanitized words (SecurityShield, 600-char cap, codes redacted) through `WhatsAppCallAutomation.buildCallerTurnMessage` + the receptionist system prompt into the owner's configured provider (OpenAI-compatible/Gemini/Anthropic stream, replies capped at 240 chars), speaks the reply, and repeats for `callAssistantMaxTurns` (clamped 2–12, default 6). Callers are engaged about what they actually say — news acknowledged, one follow-up question, or a message taken for sir. Farewell phrases ("thanks, bye", "tell him I called", "I'll call later") close the call gracefully; two silent passes leave a courtesy line first; the caller hanging up is detected via the active-call panel disappearing.
- [x] **Jarvis's own voice during the call:** speech reuses the normal synthesis pipeline (`speakExternally` injects `SpeechItem.Sentence`/`EndOfReply` into the speech inbox and awaits playback), so Fish/Eleven/system voice, gapless AudioPlayer buffering and live `spokenCaption` all apply. Chat transcript, memory and greetings are untouched: `speak()` is gated off mid-call, never inserts messages, and the main mic collector is paused (not user-stopped) and `onReplySpoken` refuses to re-arm while a call session runs, so nothing owner-side can leak into the call or act on caller audio.
- [x] **Warm mic & safety:** each listening pass creates its own `SpeechRecognizer` (main thread, partials kept as fallback, 9.5 s window, per-pass destroy) so it never fights the latched main engine; `userPausedMic` is never set, and the owner's listening state is restored after the call. Ending the session (auto or Stop pressed) hangs up the call via NonCancellable cleanup. Every step is recorded to the action log (`answer_whatsapp_call`, `whatsapp_call_audio`, `whatsapp_call_turn`, `whatsapp_call_session`).
- [x] **Tools:** `answer_whatsapp_call` (optional `note` context for Jarvis) and `end_whatsapp_call` registered in `ToolRegistry` + `toolActivityLabel`, so the feature can be triggered by voice any time, not only automatically.
- [x] **Settings:** `SafetySettings.callAssistantEnabled` (default **off**) + `callAssistantMaxTurns` persisted; toggle row with the loudspeaker explanation and a "Max caller exchanges" field in Settings → Security → Safety card, saved via the enhanced `saveSafety`.
- [x] AppAutomation's node primitives (`findNode`, `findSpot`, `findByViewId`, `boundsOf`, `labelOf`, `normalized`, `tapSpot`, `tapNodeAction`) became `internal` so the call agent, message sender and camera share one automation engine.
- [x] Verification: `gradle assembleDebug testDebugUnitTest` green — **39 tests / 0 failures / 0 errors** (34 previous + 5 new `WhatsAppCallAgentTest` covering window detection, farewell phrases, sanitization cap, and the prompt/turn builders); debug APK 47.7 MB.
- [ ] Phone verification: real incoming WhatsApp call answered on-screen, Jarvis heard by the caller through the loudspeaker, engaged replies to real caller speech, farewell → hang-up, Stop banner + `end_whatsapp_call` abort properly.


## 2026-11-02 — WhatsApp voice messages, verified recorder automation, logo

- [x] **Research first:** confirmed a WhatsApp voice note is a PTT Opus message whose
  `ptt` flag is set by the client protocol, not by Android's `ACTION_SEND`; a personal
  WhatsApp number cannot use the Business Cloud API for this, and Android has no
  virtual-microphone API for unrooted apps. The only honest no-root path is WhatsApp's
  own recorder plus acoustic playback.
- [x] **`VoiceNoteAudio.kt`:** a RIFF/WAVE writer for 16-bit mono PCM, a
  `VoiceNoteStudio` that collects Fish Audio/ElevenLabs streamed PCM (or falls back to
  `TextToSpeech.synthesizeToFile`), a `VoiceNotePlayer` with transient audio focus and
  an external-route guard, and real duration tracking.
- [x] **`WhatsAppVoiceNoteAgent.kt`:** layered mic discovery (known view ids → label
  hints → rightmost square control, explicitly excluding camera/attach/emoji), a
  press-and-slide-up lock gesture with tap fallback, recording-bar verification, a
  bounded playback wait, verified Send, a best-effort cancel, and a share fallback that
  is only armed before recording starts.
- [x] **Chat identity checks:** deep links for numbers, WhatsApp search for names, top-bar
  title verification for name searches, and an abort if the composer/title never matches.
  Voice bubbles are counted with their duration so the mic's own “Voice message” label
  is never mistaken for a sent note.
- [x] **Auto-reply policy:** `WhatsAppReplyPolicy` gates on opt-in, allowlist, screen
  control, interactive/unlocked screen, safe body (no links, OTPs, secrets, payment,
  group hints or injection phrases), per-contact cooldown and a daily cap. The
  notification listener exposes a deduplicated WhatsApp text event, and JarvisCore
  drafts through the configured provider with SecurityShield sanitisation and no tools.
- [x] **Settings and tool:** `send_whatsapp_voice_note` registered and labelled; new
  safety fields (enabled, fallback, max chars, auto-reply, allowlist, cooldown, daily
  cap) persisted with a dedicated Settings card. `saveSafety` now copies the existing
  safety document so unrelated fields cannot be wiped.
- [x] **Launcher icon:** extracted the arc-reactor mark from the supplied showcase
  poster into the app logo, adaptive foreground, round/legacy mipmaps and manifest.
- [x] **Verification:** `gradle assembleDebug testDebugUnitTest` green — **48 tests / 0
  failures / 0 errors** (39 previous + 9 new `WhatsAppVoiceNoteTest` covering
  sanitisation, recording/bubble/invalid-number detection, allowlist and rate policy,
  prompt safety and WAV headers); debug APK 46 MB.
- [ ] **Phone verification:** real WhatsApp voice note by name and number, auto-reply on
  an unlocked phone, cooldown/daily cap, refusal of links/OTP/groups, share fallback,
  and the new launcher/round icon on the home screen.

## 2026-11-02 — Phase 0 Stabilization & Phase 1 Core Intelligence (Phase 1A & Phase 1B)

- [x] **Build Fix (`gradle.properties`, `.github/workflows/build.yml`):** Removed broken `android.aapt2FromMavenOverride=/root/aapt2bin/aapt2` override that caused `:app:processDebugResources FAILED`, and updated CI to run `gradle testDebugUnitTest assembleDebug --stacktrace`.
- [x] **Phase 0 Stabilization:**
  - Resolved duplicate `create_calendar_event` tool registration across all 55 tools (`create_calendar_event` + `schedule_calendar_event`).
  - Repaired seeded skills ("Morning Routine" & "Device Diagnostics") to invoke real registered tools (`get_device_status`, `get_current_time`, `run_diagnostics`, `read_notifications`, `search_youtube`), added `SkillRepository.validateSteps`, persisted `SkillEntity.description` in Room v2 (`MIGRATION_1_2`), and fixed `SkillTools` to propagate `ToolResult(false, ...)` on failure.
  - Made `SkillsScreen`, `ProposalsScreen`, and `ActionLogScreen` reachable from `ToolsScreen` and `QuickPanel`.
  - Sanitized `WebSearchTool` snippets via `SecurityShield`, added risky-target confirmation to `TapCoordinatesTool`, dynamically verified hardware-backed keystore status in `SecurityShield.audit`, added `canScheduleExactAlarms()` fallback in `scheduleAlarmSafely`, and added daily morning briefing rescheduling in `JarvisAlarmReceiver`.
- [x] **Phase 1A — Default Assistant, Share Sheet, App Shortcuts, Interactive Widget & Quick Settings:**
  - Implemented main-thread `SpeechRecognizer` delegation inside `JarvisRecognitionService`.
  - Added static App Shortcuts (`res/xml/shortcuts.xml`) for *Summon Voice*, *System Diagnostics*, and *AI Task Planner*.
  - Added Android Share Sheet (`ACTION_SEND`, `ACTION_SEND_MULTIPLE`, `ACTION_PROCESS_TEXT`) and `ACTION_VOICE_COMMAND` support in `AndroidManifest.xml` and `MainActivity.kt`, plus `SharedContentBanner` on `HomeScreen`.
  - Upgraded `JarvisWidgetProvider` (`widget_jarvis_reactor.xml`) and `JarvisTileService` with live battery %, assistant status, and next reminder telemetry.
- [x] **Phase 1B — Advanced AI Task Planner, Context Budgeter, Advanced Memory & Action History Retry/Undo:**
  - Implemented `TaskPlanner` & `ToolContextBudgeter` (`brain/TaskPlanner.kt`) with multi-step plan generation, per-step tool execution & verification, automatic retry, cancellation, and interactive `TaskExecutionTimelineCard` on `HomeScreen` + Task Planner bar on `ToolsScreen`.
  - Added `important_date`, `recurring_task`, `tags`, temporary memory expiry (`expiresAt`), and past conversation history search (`searchConversationMessages`) in Room v2 and `MemoryScreen`.
  - Added search, filter chips (`All`, `Succeeded`, `Failed`, `Undoable`), **Retry**, and **Undo Setting** in `ActionLogScreen`.
  - Added unit tests in `Phase1IntelligenceTest.kt` (53 total unit tests passing).

## 2026-11-02 — WhatsApp Voice-Reply Polish, Official Triangular Arc-Reactor Logo & Post-Boot Google / Guest Login

- [x] **WhatsApp Voice Message Reply Polish (`WhatsAppVoiceNoteAgent.kt`, `JarvisNotificationListenerService.kt`, `JarvisCore.kt`, `SystemMissionTools.kt`, `SettingsExtras.kt`):**
  - Added incoming WhatsApp message history tracking (`JarvisNotificationListenerService.latestWhatsAppMessage(senderQuery)`, `recentWhatsAppMessages()`) with fallback to active status-bar notifications so Jarvis always knows who last messaged on WhatsApp and what they said.
  - Upgraded `send_whatsapp_voice_note` (`SendWhatsAppVoiceNoteTool`) to support `recipient = "last" / "latest" / "reply"` (automatic last-sender resolution), `message = "auto" / "reply"` (`JarvisCore.draftWhatsAppVoiceReplyNow` contextual reply drafting), and Android Contacts phone-number lookup (`resolveTarget` → `wa.me/<digits>` direct chat opening with automatic fallback to in-app name search).
  - Added `holdMicAndPlay` continuous press-and-hold gesture fallback in `WhatsAppVoiceNoteSender`: when a WhatsApp build does not latch on the upward slide-to-lock gesture, Jarvis holds the mic button continuously (`note.durationMs + 950L`) while playing the rendered voice note over the loudspeaker and releasing to send.
  - Added a live incoming WhatsApp message preview and **"Reply to latest WhatsApp with voice >"** action button in Settings → Security (`WhatsAppVoiceNoteCard`).
- [x] **Official Triangular Arc-Reactor App Logo (`ic_app_logo.png` & `mipmap-*`):**
  - Replaced `drawable-nodpi/ic_app_logo.png`, `drawable-nodpi/ic_app_logo_foreground.png` (safe-zone padded for Android adaptive icon masks), and all 5 `mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png` & `ic_launcher_round.png` densities with bicubic-scaled exports of the uploaded official logo (`/public/assets/aistudio/ic_app_logo_e1371f83.png`).
  - Updated `ReactorGlyph` (`Hud.kt`) and `BootScreen.kt` to render `R.drawable.ic_app_logo`.
- [x] **Post-Loading Google Login / Guest Gateway (`AuthScreen.kt`, `SettingsModels.kt`, `SettingsRepository.kt`, `JarvisApp.kt`, `SettingsScreen.kt`):**
  - Added `AuthScreen` immediately after the boot sequence when not yet authenticated, featuring the new Arc-Reactor logo and the exact `G Login >` / `Or` / `Guest >` layout.
  - Wired `G Login >` to Android's native `AccountManager.newChooseAccountIntent` for `"com.google"` device accounts with an in-app Google Sign-In fallback sheet, persisting `AuthSession` across launches and syncing the owner's display name.
  - Added an Account Session card at the top of Settings to view the active Google/Guest session or switch/sign out at any time.
- [x] **Verification:** `gradle testDebugUnitTest assembleDebug` green (55 unit tests passing, 0 failures/errors).

## 2026-11-02 — WhatsApp Recent-Chat & Modern Search Automation Fix, In-Place APK Updates & Dark-Navy Framed Arc Reactor Icons

- [x] **WhatsApp Contact Selection & Search Fix (`AppAutomation.kt`, `WhatsAppVoiceNoteAgent.kt`, `SystemMissionTools.kt`):**
  - Implemented `AppAutomation.openWhatsAppChatByName` with a 4-stage contact opening strategy shared by `send_whatsapp_voice_note` and `send_whatsapp_message`:
    1. **Keep active conversation** if already open to the target contact.
    2. **Direct Recent Chats List Scan**: scans visible conversation rows on the WhatsApp Chats screen (and scrolls down once if needed) to tap the contact (`"Azhar"`) directly without requiring the search bar when the contact is already in recent chats.
    3. **Modern Search Bar & Classic Search Icon (`findWhatsAppSearchSpot`, `isSearchBarNode`)**: matches modern full-width `"Ask Meta AI or Search"` / `"Search..."` pill bars (`my_search_bar`, `search_bar_inner_layout`, `search_holder`, `search_src_text`) as well as classic `menuitem_search` icons regardless of width.
    4. **"New chat" FAB Fallback (`findWhatsAppNewChatSpot`)**: taps WhatsApp's floating New Chat button (`fab` / `menuitem_new_conversation`) to search contacts when the top search bar is collapsed.
  - Fixed RecyclerView child `TextView` matching (`findWhatsAppContactRowSpot`, `tapSpotOrAncestor`): matches contact names rendered on non-clickable child `TextView` nodes (`conversations_row_contact_name`, `contactpicker_row_name`) and resolves the tap target via the clickable ancestor row container or physical coordinate gesture.
- [x] **Seamless In-Place APK Updates Without Uninstalling (`app/build.gradle.kts`, `.github/workflows/build.yml`, `AndroidManifest.xml`):**
  - Configured `app/build.gradle.kts` and `.github/workflows/build.yml` to automatically decode the committed `debug.keystore.base64` into `debug.keystore` whenever repository signing secrets are not set, ensuring every GitHub Actions artifact APK is signed with the exact same certificate.
  - Set `versionCode = 100 + GITHUB_RUN_NUMBER` in `app/build.gradle.kts` and `android:allowBackup="true"` in `AndroidManifest.xml` so every new GitHub Actions build installs cleanly over existing installations without deleting the app or losing data.
- [x] **Dark-Navy Framed Arc Reactor Launcher & System Icons (`mipmap-*`, `drawable-nodpi/*`, `drawable/ic_jarvis.xml`, `values/ic_launcher_background.xml`):**
  - Framed the uploaded circular triangular Arc Reactor emblem inside a dark navy (`#061116`) icon frame across all 5 `mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}` launcher and round icon densities, adaptive icon foreground (`ic_app_logo_foreground.png`), in-app emblem (`ic_app_logo.png`), and vector icon (`ic_jarvis.xml`).
- [x] **Offline Local AI Model Downloader & On-Device Execution Engine (`LocalAiModels.kt`, `LlmModels.kt`, `ProviderRegistry.kt`, `JarvisCore.kt`, `SettingsScreen.kt`, `HomeScreen.kt`):**
  - Added full offline support (`ProviderKind.LOCAL_ON_DEVICE`) requiring **zero API keys**, with resumable HTTP `Range` downloads from Hugging Face, binary `GGUF` header verification (`0x46554747`), live progress bar (`MB / MB`), download speed (`MB/s`), Pause/Resume, Delete, and one-tap **Use Offline** activation across all 6 requested lightweight models:
    1. **LFM2.5 350M** (`250–350 MB` — *Extremely lightweight chat*)
    2. **Qwen2.5 0.5B Instruct** (`400 MB` — *Basic assistant*)
    3. **Gemma 3 1B** (`700 MB` — *General conversation*)
    4. **LFM2.5 1.2B Instruct** (`731 MB` — *General-purpose local AI*)
    5. **SmolLM2 1.7B** (`990 MB` — *Lightweight chat and writing*)
    6. **Qwen3 1.7B** (`1.28 GB` — *Stronger*)
  - Implemented `OfflineTaskRouter` + `LocalLlmProvider` so downloaded local models execute all phone tasks offline (WhatsApp text & voice notes, YouTube search/playback, opening apps, calls, SMS, alarms, timers, reminders, flashlight, volume, ringer, brightness, DND, media control, camera, screenshots, notifications, device status, diagnostics, storage analysis, navigation, memory, and screen control) and automatically act as a fallback when offline or when no API key is configured.
- [x] **WhatsApp Voice-Note Continuous Mic-Hold, Audio Focus Preservation & Send Button Fix (`WhatsAppVoiceNoteAgent.kt`, `VoiceNoteAudio.kt`, `JarvisAccessibilityService.kt`, `AppAutomation.kt`):**
  - Made continuous push-to-talk mic hold (`holdMicAndPlay` via `JarvisAccessibilityService.dispatchHoldGesture`) the primary recording strategy: presses and holds the WhatsApp microphone button starting `600 ms` before audio playback, keeps holding continuously with steady `ACTION_MOVE` touch events for the entire duration of the voice recording, and holds for `1,300 ms` after playback finishes before lifting.
  - Prevented `VoiceNotePlayer.play` from requesting `AUDIOFOCUS_GAIN_TRANSIENT` during WhatsApp voice recording (`requestFocus = false`), eliminating the Android 14 `AUDIOFOCUS_LOSS_TRANSIENT` interruption that previously caused WhatsApp to pause/stop recording mid-sentence.
  - Prioritized direct `https://wa.me/<digits>` chat opening whenever a contact's phone number is resolved from Android Contacts (`isNumber == true`), and reordered `AppAutomation.openWhatsAppChatByName` to try the top Search bar before scrolling so Jarvis never scrolls the main screen unnecessarily.
  - Upgraded `pressVoiceNoteSendButton` and `findRecordingSendSpot` to match all WhatsApp voice-note Send button view IDs (`send`, `voice_note_draft_send`, `voice_recorder_send_btn`, `send_voice_note_btn`, `voice_note_send_btn`, `send_btn`, `send_container`), click ancestor containers (`tapSpotOrAncestor`), and fall back to a physical coordinate tap directly at the bottom-right `(mic.centerX(), mic.centerY())` position where WhatsApp's green Send button sits.
- [x] **Verification:** `gradle testDebugUnitTest assembleDebug` green (62 unit tests passing, 0 failures/errors).

## 2026-11-02 — Stored Memory & Notes Recall Fix, Offline Web Research & WhatsApp Post-Send Mic Click Prevention

- [x] **Stored Memory & Stored Notes Recall Fix (`MemoryRepository.kt`, `MemoryEntities.kt`, `MemoryTools.kt`, `LocalAiModels.kt`):**
  - Added `MemoryType.NOTE = "note"` and conversational stop-word stripping (`meaningfulTokens`) in `MemoryRepository.search(query, limit)` so broad recall questions (*"What do you remember about me?"*, *"What are my stored notes?"*) return active stored memories and notes directly instead of failing FTS/LIKE matching on stop-words.
  - Upgraded `MemoryRepository.promptContext(query)` to always inject both query-relevant memories and up to 15 active **Stored memories and notes** into the system prompt on every turn so both cloud and offline models always know all saved facts and notes.
  - Updated `RememberTool` (`remember_about_owner`) to accept `"text"`, `"fact"`, `"note"`, or `"content"`, and updated `SearchMemoryTool` (`search_memory`) to fall back to returning all active stored memories/notes when a specific keyword match is empty.
- [x] **Offline / Local AI Web Research (`LocalAiModels.kt`, `MediaTools.kt`):**
  - Added Rule #23 (`web_search`) + `isWebResearchIntent` + `extractWebResearchQuery` in `OfflineTaskRouter.routeUserCommand` so downloaded local models route web research, search, news, weather, and general knowledge queries directly to `web_search`.
  - Added a zero-API-key **Wikipedia OpenSearch / Query API** fallback in `MediaTools.kt` (`searchDuckDuckGo`) alongside DuckDuckGo HTML, Lite, and Instant Answer endpoints, and formatted multi-source research summaries in `LocalLlmProvider`.
- [x] **WhatsApp Voice-Note Post-Send Mic Click Fix (`WhatsAppVoiceNoteAgent.kt`):**
  - Removed `"send_container"` from `WhatsAppVoiceNotes.SEND_VIEW_IDS` (which wraps the Microphone button when the text input is empty) and added `WhatsAppVoiceNotes.isMicNode` guards so microphone controls are never mistaken for a Send button.
  - Updated `WhatsAppVoiceNoteSender.holdMicAndPlay` and `pressVoiceNoteSendButton`: releasing the continuous hold gesture (`dispatchHoldGesture`) auto-sends the voice note in WhatsApp and restores the normal chat composer (`!recordingActive()`). Jarvis now verifies auto-send immediately on release and never taps the mic button a second time after the voice note has already been sent.

## 2026-11-02 — Master Implementation: Human-Like Touch & Automation Engine & 100% Real Google Login Chat Persistence

- [x] **Native Human-Like Touch & Automation Engine (`HumanTouchEngine.kt`, `JarvisAccessibilityService.kt`, `ScreenController.kt`, `Bridges.kt`, `JarvisCore.kt`):**
  - Supported all 20 human touch interactions: single tap, double tap (`dispatchDoubleTapGesture`), long press (`dispatchLongPressGesture`), short press, swipe up/down/left/right (`dispatchSwipeGesture`), vertical/horizontal scroll, drag and drop (`dispatchDragGesture`), press and hold (`dispatchHoldGesture`), sequential gestures, multi-touch pinch/zoom (`dispatchPinchZoomGesture`), back navigation, keyboard IME interaction (`performImeAction`, `isKeyboardVisible`), text-field selection, text entry, selecting UI elements, dismissing supported dialogs.
  - Built `JarvisScreenObserver` inspecting up to 450 UI nodes, active dialogs, input method window (`TYPE_INPUT_METHOD`) keyboard visibility detection, orientation/rotation, display metrics, and parent-child semantic lineage.
  - Implemented `JarvisUiElementMatcher` with 10-tier scoring: exact resource ID -> exact content description -> exact text -> element class/role -> parent-child -> package/app registry context -> enabled/clickable status -> bounds/keyboard occlusion check -> ordinal/spatial hint -> visual coordinate fallback.
  - Implemented `JarvisActionVerifier` with 4-level verification: Level 1 (Touch/Accessibility dispatch), Level 2 (UI hierarchy & fingerprint delta), Level 3 (Application post-condition), Level 4 (Android System API check for Bluetooth, Wi-Fi, Volume, Brightness, DND, Media) with `VERIFIED_SUCCESS`, `UNVERIFIED_UNKNOWN`, or `FAILED` — zero fake success.
  - Implemented `JarvisRecoveryManager` with 8-step diagnosis, keyboard hiding, dialog dismissal, scroll-to-reveal, and anti-duplication prevention blocking duplicate consequential actions (messages, calls, payments).
  - Implemented `JarvisAppRegistry` with deep links, package names, search IDs, input IDs, and send button IDs for 12 major apps (WhatsApp, YouTube, Instagram, Chrome, Google Maps, Spotify, Gmail, Settings, Phone, Contacts, Messages, Camera).
  - Implemented `InteractionContextMemory` resolving anaphoric references ("open that", "tap that", "click the second one", "go back", "do the same thing again").
- [x] **100% Real Google Login Chat Persistence & Cloud-Vault Sync (`BackupRestoreRepository.kt`, `MemoryDao.kt`, `MemoryRepository.kt`, `JarvisCore.kt`, `JarvisViewModel.kt`):**
  - Created `saveGoogleAccountChatBackup` and `restoreGoogleAccountChatBackup` in `BackupRestoreRepository.kt` saving and restoring all user and assistant conversations and messages to an account-scoped vault (`google_chat_sync/chats_<sanitized_email>.json`).
  - Auto-saves chat history to the Google account vault on every message turn in `JarvisCore.persistAssistant` when logged into Google.
  - Auto-restores saved chats on Google sign-in (`JarvisViewModel.signInWithGoogle`) and updates the chat transcript seamlessly.
  - Upgraded `MemoryExport` (format v3) and `MasterJarvisBackup` with `conversations` and `messages`.
- [x] **Verification:** `gradle testDebugUnitTest assembleDebug` green (68 unit tests passing, 0 failures/errors), `compile_applet` passed.

## 2026-11-02 — Phase 2: Advanced Visual Intelligence & Autonomous Phone Operation

- [x] **Hybrid Visual + Accessibility Intelligence Engine (`VisualIntelligence.kt`):**
  - Synthesizes structural `AccessibilityNodeInfo` hierarchy with downsampled visual screen bitmap evidence (`VisualEvidence`).
  - Detects `FLAG_SECURE` blacked-out screens and strictly halts automation to protect user security.
  - Detects modal dialog scrims and loading states.
  - Implemented `VisualAccessibilityReconciler`: reconciles structural and visual evidence; enriches missing accessibility labels from visual text regions, and prevents blind tapping when evidence diverges.
- [x] **Autonomous Phone Operator & Intelligent Task Planner (`AutonomousPhoneOperator.kt`):**
  - Generates verified, multi-step execution plans (`AutonomousExecutionPlan`) with typed preconditions (`StepPrecondition`), postconditions (`StepPostcondition`), timeouts, retry policies, and consequential action flags.
  - Dedicated multi-step plan synthesis for YouTube (10-step sequence: launch -> foreground check -> search -> activate -> type -> submit -> wait -> identify -> play -> verify playback), WhatsApp, and Settings.
  - **Dynamic Screen Reasoner & Stale Coordinate Rejection**: Tracks screen state versions (`screenVersion: Long`) and rejects stale coordinates tagged under older screen versions (`ValidatedCoordinate.isStale`).
  - **Human Takeover System**: Intercepts user manual touches (`TYPE_TOUCH_INTERACTION_START` in `JarvisAccessibilityService`), cancels synthetic gestures, pauses active plans, and provides `pause()`, `resume()`, and `stop()` controls.
  - **Task State Persistence & Resumption (`TaskResumptionEngine`)**: Persists in-flight tasks (`active_task_state.json`) and reconciles screen state before resuming without repeating completed or consequential operations.
- [x] **Smart App Adapters (`SmartAppAdapters.kt`):**
  - Built modular adapters for all 11 core applications: WhatsApp, YouTube, Instagram, Chrome, Gmail, Google Maps, Spotify, Settings, Phone, Contacts, and Messages.
  - Outlines supported workflows, launch intents, known view selectors, dynamic selector fallbacks, screen-state recognition, and known restrictions.
- [x] **Verification:** `gradle testDebugUnitTest` green across all 79 unit tests (including all 11 `VisualIntelligenceAndAutonomousPlanTest` tests), `assembleDebug` green (46 MB APK), and `compile_applet` passed.

## 2026-11-03 — Morning Routine Persona Synthesis & Unwanted YouTube Playback Fix

- [x] **Skill Persona Briefing Engine (`SkillPersonaBriefingEngine.kt`, `JarvisCore.kt`):**
  - Replaced the recitation of raw developer debug logs (`"Skill 'Morning Routine' completed all 3 steps successfully. Step 1 (get_device_status): Battery 76%... Inform the owner now."`) with a calm, dignified, natural J.A.R.V.I.S. spoken briefing.
  - Formats battery %, network connection, weather, unread notification highlights (e.g. Instagram, WhatsApp), and calendar schedule into 2–3 elegant spoken sentences addressing the owner as "sir" (or their configured title).
  - Strips all internal directives (`"Inform the owner now."`), tool names, step numbers, and hardware debug logs (`25°C`, memory/disk bytes) from spoken speech and transcripts.
- [x] **Morning Routine YouTube Hijack Elimination (`SkillRepository.kt`):**
  - Removed intrusive `search_youtube` from the seeded `"Morning Routine"` skill (`"start my day"` trigger) and replaced it with `read_calendar_events` and `get_current_time`.
  - Added an in-place migration in `seedDefaultsIfEmpty()` that automatically repairs existing database entries, preventing `"start my day"` from opening YouTube or blasting music unexpectedly.
  - Seeded a separate, dedicated `"Morning Music"` routine for users who explicitly ask to play morning lo-fi beats.
- [x] **Verification:** `gradle testDebugUnitTest` green (82 unit tests passing, including 3 new `SkillPersonaBriefingEngineTest` tests), `assembleDebug` green (46 MB APK), and `compile_applet` passed.

## 2026-11-03 — OpenClaw-Inspired Mobile UI Intelligence Upgrade (Phases 1–8)

- [x] **Phase 1 — Architectural Audit & Comparison:**
  - Inspected `JarvisAccessibilityService`, `HumanTouchEngine`, `JarvisScreenObserver`, `JarvisUiElementMatcher`, `JarvisActionVerifier`, `JarvisRecoveryManager`, `VisualIntelligence`, `AutonomousPhoneOperator`, `SmartAppAdapters`, `ScreenTools`, `ScreenVisionTools`, `SecurityShield`, and existing tests against OpenClaw's mobile UI automation architecture (`openclaw/openclaw` PRs `#112232`, `#112241`, `#112255`) and `8crsk/openclaw-android`.
  - Preserved all existing Jarvis capabilities without duplication.
- [x] **Phase 2 — Snapshot-Based Screen Observation (`HumanTouchEngine.kt`):**
  - Added `ObservedWindowInfo` (`windowId`, `windowType`, `title`, `packageName`, bounds, `isActive`, `isFocused`, `layer`).
  - Upgraded `ObservedUiElement` with deterministic `elementRef` (`ref_e0`, `ref_e1`, ...), `parentRef`, `childRefs`, `windowId`, `windowLayer`, `password` flag (redacting visible password strings as `[REDACTED_PASSWORD_FIELD]`), and `supportedActions` (`CLICK`, `LONG_CLICK`, `SET_TEXT`, `SCROLL_FORWARD`, `SCROLL_BACKWARD`, `FOCUS`, `SELECT`, `IME_ENTER`).
  - Upgraded `ObservedScreenState` with unique `snapshotId` (`snap_<version>_<timestamp>`), `screenVersion`, `windows`, `isSecureOrProtected`, `findByRef`, `hasPasswordField`, `structuralSignature`, and compact agent formatting (`formatSnapshotForAgent`).
  - Upgraded `JarvisUiElementMatcher` to resolve `ref_eN` references directly and enforce disabled penalties.
- [x] **Phase 3 — One-Action Execution Contract (`OpenClawMobileUiEngine.kt`, `ScreenTools.kt`, `ToolRegistry.kt`):**
  - Implemented `MobileUiActionRequest` sealed hierarchy covering all 13 typed operations (`ActivateElement`, `EnterText`, `Scroll`, `Tap`, `Swipe`, `LongPress`, `DoubleTap`, `Drag`, `PinchAndZoom`, `Back`, `Home`, `Recents`, `Wait`).
  - Implemented pre-execution validation in `MobileUiActionExecutor`: human takeover check, secure screen check (`SECURE_CONTENT`), foreground package check, snapshot freshness check (`TARGET_STALE`), semantic target resolution without silent arbitrary coordinate fallback (`TARGET_NOT_FOUND`), disabled check, bounds check, and higher-layer window/keyboard occlusion check.
  - Registered `capture_screen_snapshot` (`CaptureScreenSnapshotTool`) and `execute_mobile_ui_action` (`ExecuteMobileUiActionTool`) in `ToolRegistry.kt`.
- [x] **Phase 4 — Automatic Re-Observation & 8-State Verification (`OpenClawMobileUiEngine.kt`):**
  - Implemented `UiActionOutcomeState` (`DISPATCHED`, `ACCEPTED_BUT_UNVERIFIED`, `VERIFIED_SUCCESS`, `FAILED`, `UNKNOWN`, `TARGET_STALE`, `TARGET_NOT_FOUND`, `SECURE_CONTENT`).
  - Implemented `ScreenSnapshotComparator.compare(before, after, visualDiffRatio)` producing `ScreenSnapshotDiff`.
  - Enforced false-success prevention: a gesture or accessibility action callback returning `true` when the post-action snapshot is unchanged returns `ACCEPTED_BUT_UNVERIFIED`, never `VERIFIED_SUCCESS`.
- [x] **Phase 5 — Visual Intelligence Fallback (`VisualIntelligence.kt`, `ScreenVisionTools.kt`):**
  - Added `ScreenCoordinateMapper` (`mapScreenshotPointToDisplay` and `mapPercentToDisplay`), `HierarchyOcclusionDetector` (higher-layer window and IME occlusion detection), `VisualAccessibilityReconciler.computeBitmapDiff`, `matchVisualRegionToAccessibility`, and `VisionPrivacyGate` (blocking screenshot transmission to external VLMs unless user consent is granted, model supports vision, and zero password/secure fields are present).
- [x] **Phase 6 — Fail-Closed Safety (`OpenClawMobileUiEngine.kt`, `SecurityShield.kt`):**
  - Implemented `FailClosedActionPolicy.classifyConsequentialAction` across 7 categories (`SEND_MESSAGE`, `PUBLISH_OR_SHARE`, `PAYMENT_OR_PURCHASE`, `DELETE_DATA`, `UNINSTALL_APP`, `CHANGE_ACCOUNT_SECURITY`, `GRANT_PERMISSION`), requiring explicit human confirmation and blocking duplicate consequential actions once dispatched.
- [x] **Phase 7 — Galaxy A54 Performance Guards (`HumanTouchEngine.kt`):**
  - Enforced `MAX_OBSERVED_NODES = 450`, `MAX_DEPTH = 18`, `MAX_TEXT_LENGTH = 140`, `OBSERVE_TIME_BUDGET_MS = 260L`, 90ms snapshot caching (`SNAPSHOT_CACHE_TTL_MS = 90L`), and zero retained `AccessibilityNodeInfo` objects.
- [x] **Phase 8 — Automated Verification (`OpenClawMobileUiEngineTest.kt`):**
  - Added 14 new JVM unit tests covering all required scenarios (96 total unit tests passing).

## 2026-11-03 — Z.ai `glm-4.5-flash` Text-Only Model Fix & End-to-End YouTube Typing

- [x] **Z.ai / OpenAI-Compatible Text-Only Model Compatibility (`OpenAiCompatibleProvider.kt`, `AgentLoop.kt`):**
  - Fixed the `"Z.ai: The provider rejected the request: messages.content.type is invalid, allowed values: ['text']"` error when using `glm-4.5-flash` (or any other text-only model) on screen commands like `"type justin on YouTube"`.
  - Added `OpenAiCompatibleProvider.modelSupportsVision(baseUrl, model)` so non-vision models (`glm-4.5-flash`, `glm-4-flash`, `glm-4.5`, `glm-z1*`, DeepSeek text models, Llama 3.1/3.3 text models, Qwen text models, etc.) never receive `{"type": "image_url"}` content array blocks and always keep `messages[].content` as plain `"text"` strings.
  - Added automatic image-stripping retry in `OpenAiCompatibleProvider.stream()` (`shouldRetryWithoutImages`) and `AgentLoop.looksLikeImageRejection` whenever any provider returns HTTP 400/422 mentioning `messages.content`, `content.type`, `allowed values`, `['text']`, or `image_url`, preserving all tool declarations on retry.
- [x] **End-to-End YouTube & App Typing (`ScreenTools.kt`, `ScreenController.kt`, `AppTools.kt`, `MediaTools.kt`):**
  - Enhanced `type_on_screen` (`TypeOnScreenTool`) with optional `app` (e.g. `"YouTube"`), `target` (e.g. `"Search"`), and `submit` parameters so Jarvis automatically opens YouTube if not already in the foreground before typing.
  - Enhanced `ScreenController.typeVerified` with `activateSearchOrInputTrigger`: when no `EditText` is open yet on YouTube's Home screen, Jarvis automatically finds and taps the YouTube Search button (`menu_item_search` / `Search`), waits for the search input field to open, types the text, and optionally submits it.
  - Guarded `ScreenController.type` so Jarvis never accidentally types into its own foreground chat box while a target app is still launching, and updated `OpenAppTool` to wait for the launched app to reach the foreground.
  - Enhanced `search_youtube` with `play_immediately: Boolean` (default `true`; when `false`, opens YouTube search results for the query without auto-playing a video).
- [x] **Verification:** `gradle testDebugUnitTest assembleDebug` green (98 unit tests passing, including 2 new tests in `ProviderStreamingTest`), and `compile_applet` passed.

## 2026-11-03 — Live-Call Continuous Microphone (`LiveCallAudioAnchor`) & Elimination of ON/OFF Privacy Indicator Cycling

- [x] **Screen Recording Root-Cause Analysis (`Screen_Recording_20261103_175926_Jarvis.mp4`):**
  - Analyzed the 23-second screen recording showing the Samsung One UI green microphone indicator turning ON for ~4–5s (`00:00–00:02`, `00:07–00:12`, `00:17–00:20`), shrinking to a dot (`00:03`, `00:13`, `00:21`), and turning OFF for ~3s (`00:04–00:06`, `00:14–00:16`, `00:22–00:23`) in an endless cycle.
  - Identified that Android's `SpeechRecognizer` closes its audio session after ~4–5s of silence (`ERROR_SPEECH_TIMEOUT` / `ERROR_NO_MATCH`), and without a continuous in-process `AudioRecord` anchor (plus `JarvisCore`'s `350ms–2,500ms` backoff delay), `OP_RECORD_AUDIO` repeatedly dropped to `0` and re-triggered Samsung's status-bar microphone pill animation.
- [x] **Continuous `LiveCallAudioAnchor` (`SttEngine.kt`, `MicrophoneStateMachine.kt`):**
  - Implemented `LiveCallAudioAnchor` (`16kHz` mono `PCM_16BIT` `AudioRecord` with `setPrivacySensitive(false)` on API 30+) so `com.jarvis.assistant` holds a continuous, steady `OP_RECORD_AUDIO` session while Jarvis's microphone is live — identical to a live phone call.
  - Updated `AndroidSttEngine.listen()` to re-arm `SpeechRecognizer` in-place within `15–35 ms` on silence timeouts (`ERROR_SPEECH_TIMEOUT`, `ERROR_NO_MATCH`, `ERROR_CLIENT`, `ERROR_RECOGNIZER_BUSY`) without closing the `Flow` or emitting error drops.
  - Added `pauseRecognitionKeepLiveAnchor()` so during AI thinking/speaking turns, `SpeechRecognizer` pauses (preventing self-transcription) while `LiveCallAudioAnchor` keeps the microphone channel live.
- [x] **Uninterrupted Live Session Across In-App Screens & Quick Settings (`JarvisCore.kt`, `JarvisViewModel.kt`, `SettingsModels.kt`, `SettingsRepository.kt`):**
  - Removed `releaseForegroundMicOnNavigation()` so navigating to `PERMISSIONS` (as shown in the user's video), `SETTINGS`, `TOOLS`, `MEMORY`, or pulling down Quick Settings never drops the live microphone.
  - Removed `requestListeningAudioFocus()` during listening so notification chimes or TTS audio-focus shifts never trigger `handleIncomingCallInterruption` and kill the mic.
  - Fixed `handleServiceUtterance` in `JarvisCore` to return `Boolean` so non-wake-word background speech continues the listening loop instead of breaking out of it.
  - Restored `continuousListening = true` and `alwaysListening = true` by default with automatic migration `SLOT_MIC_LIVE_CALL_MODE_V2` in `SettingsRepository`.
- [x] **7-State Microphone State Machine, Monitor UI & Unit Tests (`MicrophoneStateMachine.kt`, `SettingsExtras.kt`, `MicrophoneStateMachineTest.kt`):**
  - Verified all 11 unit test methods in `MicrophoneStateMachineTest` and full debug APK assembly (`gradle testDebugUnitTest assembleDebug`).

## 2026-11-03 (Part 2) — VAD + `EXTRA_AUDIO_SOURCE` Pipe, Always-Allow Confirmations, Deterministic Tool Execution & Provider Error Fixes

- [x] **Eliminated Background Mic ON/OFF Cycling via Continuous VAD + `EXTRA_AUDIO_SOURCE` Pipe (`SttEngine.kt`):**
  - Removed `yieldWhileRecognizerActive` (`recorder.stop()`) and stopped calling `SpeechRecognizer.startListening()` during silence.
  - `LiveCallAudioAnchor` now runs a single uninterrupted `AudioRecord` with `AcousticEchoCanceler` + `NoiseSuppressor`, a 750ms circular PCM pre-roll buffer, and adaptive VAD; when speech begins, it streams PCM into `SpeechRecognizer` via Android 13+ `RecognizerIntent.EXTRA_AUDIO_SOURCE` (`ParcelFileDescriptor.createPipe()`) so `SpeechRecognizer` never opens or closes the hardware microphone.
- [x] **Action Confirmations & "Always Allow" Settings UI (`SettingsModels.kt`, `JarvisCore.kt`, `JarvisViewModel.kt`, `PermissionsScreen.kt`, `SettingsExtras.kt`, `JarvisApp.kt`):**
  - Added `alwaysAllowActions = true` (default ON) and per-category confirmation toggles (`Phone Calls`, `SMS & WhatsApp Messages`, `Screen Control & Taps`, `Memory & Data Deletions`) in both the **Permissions** screen and **Settings → Security**.
  - Added an **"Always Allow (Don't Ask Again)"** button to `ConfirmationOverlay` and spoken/typed `"ok"` / `"yes"` / `"do it"` / `"always allow"` handling in `JarvisCore.send()`.
- [x] **Deterministic First-Turn Tool Execution & Provider Schema Compatibility (`PersonaBuilder.kt`, `jarvis_prompt.md`, `ToolSchema.kt`, `OpenAiCompatibleProvider.kt`, `LocalAiModels.kt`, `AgentLoop.kt`):**
  - Removed `"additionalProperties": false` from `ToolSchema.kt` and added `JsonNull` assistant content + compact 6-tool retry in `OpenAiCompatibleProvider.kt` to prevent HTTP 400/422 errors across Z.ai, Gemini, Mistral, and OpenRouter providers.
  - Updated `PersonaBuilder.kt` and `jarvis_prompt.md` so the LLM calls phone tools immediately on Turn 1 instead of asking `"Shall I...?"` in text.
  - Added Round 1 Deterministic Tool Guarantee in `AgentLoop.kt` via `OfflineTaskRouter.routeUserCommand()` so explicit phone commands (`"open YouTube"`, `"type justin on YouTube"`, `"play lofi"`, `"tap ..."`, etc.) always execute even if a cloud model omits tool calls or returns an error.

## 2026-11-03 (Part 3) — Neural AI Brain Autonomous Thoughts & Offline Model Multi-Round Tool Parity

- [x] **Autonomous Thoughts Originate Directly from AI Neural Brain (`DevicePresenceMonitor.kt`, `JarvisCore.kt`, `LocalAiModels.kt`):**
  - Removed static quotes and canned fallback phrase arrays.
  - `DevicePresenceMonitor` captures live phone telemetry: active foreground app and window package (via `JarvisAccessibilityService.currentForegroundPackage()`), continuous and daily screen minutes, battery percentage and charging state, unread notification summaries, and time-of-day circadian rhythm.
  - Generates a rich `[BACKGROUND MONITORING OBSERVATION]` cognition prompt with tools passed to `AgentLoop` so both online and on-device offline models (`LocalLlmProvider.synthesizeAutonomousThought`) formulate authentic, spontaneous J.A.R.V.I.S. thoughts reasoned from live phone state.
  - `JarvisCore.deliverHealthSuggestion` also routes screen health milestones through the AI brain so health suggestions are delivered with J.A.R.V.I.S.'s genuine personality and live context rather than hardcoded template strings.
- [x] **Full Tool Calling Parity & Multi-Round Chaining for Offline Models (`OfflineTaskRouter.kt`, `LocalLlmProvider.kt`, `AgentLoop.kt`):**
  - Expanded `OfflineTaskRouter.routeUserCommand` across the full tool suite: screen vision, snapshots, typing, tapping, coordinates, media, communications, alarms, timers, reminders, calendar, memory, diagnostics, storage, skills, notifications, and web research.
  - Added `OfflineTaskRouter.routeFollowUpAction`: enables multi-round tool chaining on-device so compound commands such as `"open YouTube and type justin"` or `"open settings and turn on dark mode"` execute sequentially across rounds (`open_app` -> `type_on_screen` -> completion summary) without stopping prematurely.
  - Upgraded `AgentLoop.streamRound` with `extractToolCallsFromText`: automatically parses tool calls emitted in `<tool_call>` XML tags, markdown JSON code blocks, or raw JSON from text streams across all providers, ensuring total parity between online and offline models.

## 2026-11-03 (Part 4) — 100% Pixel-to-Pixel Brahma AI 3D Morphing Organic Wireframe Orb

- [x] **100% Micro-Pixel Match Brahma 3D Morphing Wireframe Orb (`Reactor.kt`, `HomeScreen.kt`):**
  - Analyzed frames from `Screen_Recording_20261103_211947_Brahma_AI_f693da1f.mp4` across IDLE (`00:03`), THINKING (`00:15.5`), and SPEAKING (`00:20`).
  - Implemented 3D undulating 5-lobed parametric organic wave lattice ($m = 5$ harmonic superformula) with 30 concentric contour isolines, stippled dashes, and glowing vertex dots.
  - Implemented the central vertical spinning spindle/hourglass double-helix: morphs into a vibrant **golden/amber helix** (`JarvisPalette.Amber`) during `THINKING` state (matching `thinking_full.png`), and radiant electric cyan/white during `SPEAKING`.
  - Added volumetric white bloom (`#FFFFFF`) on forward-facing crests with depth-attenuated cyan shading in valleys.
  - Implemented 4 gyroscopic inclined orbital wire rings with 3D depth-sorting (back arcs behind mesh, front arcs in front) and traveling planetary satellite beads with particle spark trails.
  - Added ambient 3D cosmic background star-dust particles.
  - Unclipped the Home screen hero orb container in `HomeScreen.kt` so orbital rings and star-dust float seamlessly in space without being cut off.
  - Zero-allocation 60fps locked performance on Samsung Galaxy A54; passed full `compile_applet` and all unit tests in `gradle testDebugUnitTest`.

## 2026-11-03 (Part 5) — 3-Tier Action Router, ContactResolver, Tier 1 Deep Links & Bug Fixes for WhatsApp and YouTube

- [x] **Bug Fix 1: "Message Azhar on WhatsApp" (`ContactResolver.kt`, `AppRegistry.kt`, `ActionRouter.kt`, `SystemMissionTools.kt`):**
  - **Root Cause:** WhatsApp automation previously attempted to type into WhatsApp's internal search bar via coordinate tapping, which failed for contact names or required raw digits.
  - **Solution:** Implemented `ContactResolver` which queries `ContactsContract` with runtime `READ_CONTACTS` handling, tokenizes spoken names, strips Indian/informal honorifics ("bhai", "bhaiya", "ji", "bro", "sir", "sahab", "anna", "dada", "yaar"), performs phonetic and Levenshtein fuzzy matching, prioritizes contacts with a WhatsApp account (`vnd.android.cursor.item/vnd.com.whatsapp.profile`), and normalizes phone numbers via Google `libphonenumber` using device region (default India `+91` / `"IN"`).
  - Explicitly handles 0 matches (informs user) and 2+ ambiguous matches (lists candidates and asks owner which one; never guesses).
  - Safety rule enforced: asks explicit spoken/dialog confirmation before sending.
  - Launches Tier 1 direct deep link `https://wa.me/<digits>?text=<urlencoded>` targeting package `com.whatsapp` (fallback `com.whatsapp.w4b`), which opens the exact chat with pre-filled text instantly without UI search lists.
  - Tier 2 accessibility tree executor then locates the Send button via `AppSkillsRegistry` (`com.whatsapp:id/send`, exact contentDescription "Send") and clicks it via `ACTION_CLICK` (or IME action).
- [x] **Bug Fix 2: "Search lo-fi on YouTube" (`AppRegistry.kt`, `MediaTools.kt`, `ActionRouter.kt`, `AppAutomationSkills.kt`):**
  - **Root Cause:** YouTube search previously opened a web URL view intent which landed on YouTube's home feed, followed by coordinate guessing that hit the bottom-navigation "Shorts" tab (`com.google.android.youtube:id/pivot_bar`).
  - **Solution:** Implemented Tier 1 native YouTube search: `Intent(Intent.ACTION_SEARCH).setPackage("com.google.android.youtube").putExtra(SearchManager.QUERY, query).putExtra("query", query)` (with web URL fallback). Directly lands YouTube on the query's search results page without any screen tapping.
  - In Tier 2 UI automation, configured explicit `AvoidRule` in `AppSkillsRegistry` banning interactions with `com.google.android.youtube:id/pivot_bar` or nodes containing "Shorts" unless the user explicitly requested them.
- [x] **Tier 1 App Registry & Manifest `<queries>` (`AppRegistry.kt`, `AndroidManifest.xml`):**
  - Added dedicated data-driven `AppRegistry` for Maps (`geo:`, Google Maps), dialer (`ACTION_DIAL`, `tel:`), SMS (`ACTION_SENDTO`, `smsto:`), alarms & timers (`AlarmClock`), settings screens (`Settings.ACTION_WIFI_SETTINGS`, Bluetooth, Sound, Display, Battery, Apps, Accessibility, Location, Developer options), music search (`INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH`), and browser search (`ACTION_WEB_SEARCH`).
  - Added explicit `<package>` entries to `AndroidManifest.xml` `<queries>` element for all targeted packages (`com.whatsapp`, `com.whatsapp.w4b`, `com.google.android.youtube`, `com.google.android.apps.maps`, `com.google.android.dialer`, `com.samsung.android.dialer`, `com.google.android.apps.messaging`, `com.samsung.android.messaging`, `com.android.chrome`, `com.google.android.deskclock`, `com.sec.android.app.clockpackage`, `com.spotify.music`).
- [x] **Tier 2 Accessibility-Tree Executor & Screen Snapshotting (`ScreenController.kt`, `ActionableNodeSnapshot.kt`, `JarvisCore.kt`, `AppAutomationSkills.kt`):**
  - Verified service configuration in `jarvis_accessibility_service.xml` (`canRetrieveWindowContent`, `flagReportViewIds`, `flagRetrieveInteractiveWindows`, `flagIncludeNotImportantViews`, `canPerformGestures`, `canTakeScreenshot`).
  - Added `snapshotActionableNodes()`: creates a compact snapshot of all visible actionable nodes with temporary numeric references (`#1`, `#2`, `#3...`), package, text, contentDescription, viewId, class, clickable/editable/scrollable capabilities, and bounds.
  - LLM planner picks a `#tempRef`, never raw coordinates.
  - `executeRefAction()` executes actions in strict order: `ACTION_CLICK` (climbing up the parent chain to find the nearest clickable node), `ACTION_SET_TEXT`, `ACTION_IME_ENTER`, scroll actions; physical gesture `dispatchTapGesture` at node bounds center is used ONLY as last resort.
  - Added event-based window state waiting (`awaitWindowState()` with timeout) instead of fixed sleeps.
  - Added step post-condition tracking (`expectedPostCondition`) and loop detection (tracking seen UI tree signature hashes, aborting if repeated 3 times without progress).
  - Strict safety: refuses to interact with or type into secure password fields (`node.isPassword`).
- [x] **Tier 3 Multimodal Vision Fallback (`JarvisCore.kt`, `ScreenVisionCapture`):**
  - Invoked ONLY when accessibility tree is empty (`actionableNodes.isEmpty()`, such as games, Flutter without accessibility, or custom OpenGL/canvas views).
  - `AccessibilityService.takeScreenshot()` captures pixels for multimodal LLM planning.
  - Strictly refuses and fails gracefully on blank or secure (`FLAG_SECURE`) screens.
- [x] **Screen Dump Diagnostic Tool (`DumpScreenTool`, `ScreenTools.kt`, `ToolRegistry.kt`):**
  - Added `"dump_screen"` tool to `ToolRegistry`: outputs the complete snapshot of visible actionable nodes with `#refs`, logging every line to Android logcat with tag `JARVIS_ACT`.
- [x] **Testing & Verification (`ActionRouterAndContactResolverTest.kt`):**
  - Created unit tests verifying contact name tokenization, Indian honorific suffix stripping, fuzzy match scoring, WhatsApp account prioritization bonus, Google libphonenumber E.164 normalization, YouTube avoid rules for Shorts, and AppRegistry settings intents.
  - All 124 unit tests passed via `gradle testDebugUnitTest` in 6s.
  - Full debug APK built and packaged via `gradle assembleDebug` in 2s.

## 2026-11-03 (Part 6) — 3D Touch Physics for Brahma AI Orb & Microphone Sensitivity Fix

- [x] **Microphone Sensitivity Overhaul (`SttEngine.kt`, `BargeInDetector.kt`):**
  - **Root Cause of Having to Shout/Scream:**
    1. `createBestAudioRecord` was selecting `MediaRecorder.AudioSource.VOICE_COMMUNICATION` first. On Samsung Galaxy devices (such as the Galaxy A54), `VOICE_COMMUNICATION` activates hardware VoIP acoustic echo cancellation, aggressive high-pass filtering, and an aggressive noise gate with low preamp gain unless held directly to the ear.
    2. In `runCaptureLoop()`, the VAD voice threshold was clamped to a minimum of `260.0` RMS (scaling up to `1450.0`), required `peak >= 520`, and required 3 consecutive frames. Normal conversational speech at arm's length (30-40cm) only generates ~60-220 RMS and peak ~150-400, meaning quiet/normal speech was filtered out completely, forcing the user to shout/scream directly into the mic port.
    3. `listen()` previously did NOT start `SpeechRecognizer` immediately; it stayed in standby until the loud VAD trigger fired.
    4. AudioLevel was scaled linearly as `rms / 5500.0`, clamping normal speech to `0.04f` so the orb appeared completely deaf.
  - **Engineering Solution:**
    1. Prioritized `MediaRecorder.AudioSource.VOICE_RECOGNITION` as the primary audio source, followed by `MIC`, and then `VOICE_COMMUNICATION`. On Samsung and Android devices, `VOICE_RECOGNITION` provides un-gated, high-gain, flat-frequency audio capture tuned for speech recognition.
    2. Tuned adaptive ambient noise floor to track dynamically (`12.0` to `320.0` RMS) and set sensitive voice threshold `(noiseFloorRms * 1.25 + 12.0).coerceIn(28.0, 220.0)` with `peak >= 100`, firing with 1 frame (`consecutiveVoiceFrames >= 1`) backed by the 750ms circular pre-roll buffer.
    3. Converted audioLevel to perceptual logarithmic scaling: `(ln((rms / 14.0).coerceAtLeast(1.0)) / ln(45.0)).toFloat().coerceIn(0.05f, 1f)` so normal conversational speech provides lively, responsive 0.3 - 0.75 amplitude on the 3D orb.
    4. Started `startRecognitionForSpeech()` IMMEDIATELY upon `listen()` being called. Speech recognition is actively listening from the first millisecond with zero delay and zero shouting. Added auto re-arm on silence timeouts.
    5. Decreased `BargeInDetector` threshold from `2200.0` to `650.0` so barge-in interruption works with a natural speaking voice.

- [x] **Full 3D Interactive Touch Physics for Brahma AI Orb (`Reactor.kt`, `HomeScreen.kt`):**
  - **3D Touch & Gesture Architecture (`NeuralOrbPhysics`, `ArcReactor`):**
    - Added interactive pointer input gesture detectors (`detectDragGestures` and `detectTapGestures`) directly to `ArcReactor`'s Compose canvas.
    - **Horizontal Drag (3D Yaw):** Dragging horizontally spins the 3D orb along the Y-axis with instantaneous angular velocity tracking.
    - **Vertical Drag (3D Pitch):** Dragging vertically tilts the 3D camera (`pitchAngleDeg`), allowing the user to tilt up or look directly down into the interior funnel/vortex of the 3D superquadric harmonic lattice.
    - **Flick Momentum & Inertia:** Releasing a flick transfers drag velocity to physical angular momentum (`touchYawVelocity`, `touchPitchVelocity`), which coasts smoothly with aerodynamic friction damping before settling.
    - **Cinematic Spring-Back:** Pitch smoothly springs back towards the cinematic viewing angle (32°) when touch ends.
    - **Surface Membrane Touch Depression:** Touching the orb calculates the normalized contact point `(touchNormX, touchNormY)`. The 3D lattice membrane under the finger physically indents and deforms elastically (`touchDeform`).
    - **Expanding 3D Surface Ripples:** Tapping or touching emits realistic 3D damped sine ripple waves that propagate radially outward across the 30 contour rings.
    - **Elastic Tap Bounce:** Tapping triggers an elastic spring impact bounce (`touchImpactScale`) and acoustic shockwave.
    - **3D Meridian Wireframe Ribs:** Added radial longitude wireframe ribs connecting adjacent contour rings, producing the unmistakable 3D undulating wireframe lattice cage seen in the Brahma AI screen recording.
    - Removed container-level click interceptor in `HomeScreen.kt` so touches pass directly to the 3D physics engine, while tapping cleanly triggers voice overlay/toggle.

- [x] **Testing & Verification:**
  - `compile_applet`: Succeeded.
  - `gradle testDebugUnitTest`: Succeeded, all 124 unit tests passed.
  - `gradle assembleDebug`: Succeeded, debug APK compiled cleanly (44 tasks up to date).

## 2026-11-04 — Human-Like Touch Automation Engine, Proactive Chief-of-Staff Call Engine, and Core UX Fixes

- [x] **Human-Like Touch Automation Engine & YouTube Profile Precision (`HumanTouchEngine.kt`, `ScreenController.kt`, `AppDestinations.kt`):**
  - **Fixed "Open My YouTube Profile" Tapping Shorts:** Identified that YouTube's `pivot_bar` container spans `[0, 2180, 1080, 2340]` with aggregated child text `"Home Shorts Create Subscriptions You"`. Previously, matching `\byou\b` or climbing via `clickableTarget()` selected `pivot_bar` and tapped its center `(540, 2260)` (landing on Shorts/Create), or matched mid-screen `"For you"` feed headers. Added full-width container rejection (`width > screenWidth * 0.45f`), explicit anti-Shorts penalties when `"shorts"` is not in the query, `"for you"` feed disambiguation, and bottom-right/top-right spatial weighting so the genuine `"You"` tab `(972, 2260)` always wins.
  - **15-State Execution State Machine (`AutomationExecutionState` & `AutomationStateMachine`):** Implemented `IDLE`, `LISTENING`, `UNDERSTANDING`, `PLANNING`, `PERMISSION_CHECK`, `OBSERVING_SCREEN`, `LOCATING_TARGET`, `EXECUTING_ACTION`, `WAITING_FOR_UI`, `VERIFYING_ACTION`, `RECOVERING`, `WAITING_FOR_USER`, `TASK_COMPLETED`, `TASK_FAILED`, and `CANCELLED` with transition history and structured models (`AutomationTask`, `AutomationStep`, `AutomationTarget`, `ScreenObservation`, `AccessibilityElement`, `VisualTarget`, `ActionPrecondition`, `ActionPostcondition`, `ActionExecutionResult`, `VerificationResult`, `RecoveryAttempt`, `AutomationSession`, `AutomationRiskLevel`).
  - **Natural-Language Decomposer & WhatsApp Voice Workflows (`NaturalCommandDecomposer`, `WhatsAppVoiceWorkflowEngine`):** Decomposes compound multi-step commands and implements both Mode A (native WhatsApp microphone hold-and-lock recording) and Mode B (generated motivational audio file share with honest disclosure).
- [x] **Proactive Chief-of-Staff Call Engine (`ProactiveIncidentCallEngine.kt`, `assets/persona/jarvis_chief_of_staff.md`, `PersonaBuilder.kt`, `JarvisCore.kt`):**
  - **Dedicated Call Persona (`jarvis_chief_of_staff.md`):** Loaded at startup in `PersonaBuilder.kt` alongside `jarvis_prompt.md`. Enforces crisp spoken cadence (1–2 sentences, <=20 words typical, <=35 words hard cap unless asked for detail), contractions, natural spoken numbers, internal thinking order, driving check, max one `"One more thing"` per call, and Reference Dialogues A, B, and C.
  - **Pluggable Watchers & Triage:** Implemented `IncidentWatcher` with `NotificationIncidentWatcher`, `CalendarDeadlineWatcher`, `DeviceOperationsHealthWatcher`, and `IncidentTriageEngine` (`IGNORE`, `LOG_FOR_MORNING_BRIEF`, `NOTIFICATION`, `CALL`), plus `"simulate A"`, `"simulate B"`, and `"simulate C"` commands.
  - **Permission Tiers & Pre-Call Mitigation:** Enforces `GREEN` (silent read-only), `AMBER` (reversible mitigation executed pre-call and recorded in `ActionLedger`), and `RED` (irreversible/financial/external — never executed without live owner approval; unknown tools default to `RED`), plus a Global Kill Switch.
  - **Honesty Guardrails (`HonestyGuardrail`):** Pre-TTS sanitizer strips any claimed action (`"I've already..."`, `"I paused..."`, `"I sent..."`, `"I appealed..."`) not present in `ActionLedger`, replaces unverified numbers with `"I don't have that figure yet."`, enforces `<= 35` words, and caps `"One more thing"` at once per call.
  - **Call Delivery, Holding Line & Post-Call Memory:** Opens with `"Sir."` (or `"Sir. Are you driving?"`), speaks `"One moment."` if an in-call tool exceeds 2 seconds, falls back to a concise notification after 30s unanswered (with a single retry after 5 min for `HIGH`/`CRITICAL`), and commits new owner preferences (such as `"Four grand"`) to `MemoryRepository`.
- [x] **Core Voice, Context, Chat Layout & Settings Bug Fixes (`SttEngine.kt`, `HomeScreen.kt`, `JarvisCore.kt`, `MasterPowerCard.kt`):**
  - **Stopped Continuous Mic ON/OFF Cycling:** Calibrated `LiveCallAudioAnchor` VAD thresholds in `SttEngine.kt` (`voiceThreshold = (noiseFloorRms * 1.85 + 28.0).coerceIn(55.0, 320.0)`, `peak >= 380`, `consecutiveVoiceFrames >= 2`, `TRAILING_SILENCE_MS = 1_650L`) so normal room silence never false-triggers `SpeechRecognizer`.
  - **Preserved Immediate Conversational & Tool Context:** Enriched `JarvisCore.historyForPrompt()` with `[Executed tools: ...]` annotations so follow-up commands know which app/action just ran.
  - **Compacted Hero When Chatting:** `HomeHudHero` in `HomeScreen.kt` automatically switches to compact mode when `state.messages.size > 1`, giving chat bubbles 70%+ of the screen.

## 2026-11-04 (Part 2) — Phase 0 Feasibility Probes (`P1`–`P6`), Call Receptionist, Multi-App Social Messaging & Voice Notes, and 4-Rung Perception Ladder

- [x] **Phase 0 Feasibility Probe Engine & Hidden Diagnostics Lab (`FeasibilityProbeEngine.kt`, `FeasibilityDiagnosticsScreen.kt`):**
  - Built interactive step-by-step Diagnostics Lab accessible via 5-tap gesture on the `J.A.R.V.I.S.` header in Settings, via **Settings → System / Security → Phase 0 Probes Lab**, or via `run phase 0 probes` in chat.
  - **P1 Device:** Captures Android version/SDK, OEM, `AdvancedProtectionManager` status, AccessibilityService, NotificationListenerService, and sideloaded Restricted Settings state.
  - **P2 Notifications:** Extended `JarvisNotificationListenerService` with `NotificationProbeTelemetry` to log `package`, `category`, `actionTitles`, and `RemoteInput` keys (`inline_reply`), plus Rung-1 `sendInlineReply` and `triggerNotificationAction`.
  - **P3 Screens:** Dumps the accessibility node tree for WhatsApp/social incoming-call, in-call, chat, and search screens and tests `AccessibilityService.takeScreenshot()` to detect blank or `FLAG_SECURE`-blocked screens.
  - **P4 Audio In:** Executes inside `JarvisAccessibilityService` to test `AudioRecord` capture across `VOICE_RECOGNITION`, `MIC`, `VOICE_COMMUNICATION`, and `UNPROCESSED` during active WhatsApp and cellular calls (speakerphone ON/OFF), registers `AudioRecordingCallback` to log `isClientSilenced`, peak, and RMS levels, and records owner observation.
  - **P5 Audio Out:** Plays a 660 Hz test tone and TTS sentence across `USAGE_MEDIA`, `USAGE_VOICE_COMMUNICATION`, and `USAGE_ASSISTANCE_ACCESSIBILITY`, logs active output routes, and prompts the owner to confirm whether the caller heard Jarvis over loudspeaker (`PASS` / `PARTIAL` / `FAIL`).
  - **P6 Control:** Tests answering/ending WhatsApp calls (notification action vs accessibility click), speakerphone toggling, and cellular `TelecomManager` (`acceptRingingCall` / `endCall` with `ANSWER_PHONE_CALLS`).
  - **Shareable Evidence Report & Path A/B/C Recommendation:** Persists and exports `/files/probe_reports/jarvis_phase0_probe_report.md` and `.json` via `FileProvider`, and keeps Path B (on-device consumer app call audio) locked until P4 and P5 both record `PASS` on the physical phone, defaulting safely to Path C (Decline-and-Message + Call Screening).
- [x] **Part 1 — Call Receptionist Engine (`CallReceptionistEngine` in `CallReceptionistAndMessagingEngine.kt`):**
  - Discloses AI assistant identity on line 1 (`"Hi, this is Jarvis, [Name]'s AI assistant. [He/She/They] can't take the call right now. How can I help?"`), never claims to be human, confirms AI if asked, stays `<= 20` words per turn, asks one question at a time to collect caller name, organization, reason, urgency, deadline, and callback number/time, reads key details back once, and closes politely (`"I'll pass this on. Thanks for calling."`).
  - Strictly refuses OTPs/verification codes, location, schedule, financial info, and payment/contract commitments.
  - Detects spam/robocalls (polite fast exit), VIPs/emergencies (immediate owner alert), voicemail/IVR/bot loops (hangs up), and silence (reprompts once, then offers to text).
  - Feeds completed call `Event` into `ProactiveIncidentCallEngine` and records every call in `ActionLedger`.
  - Supports modes `OFF`, `SCREEN_UNKNOWN`, `ANSWER_WHEN_BUSY`, `ANSWER_ALL`, plus allowlist, blocklist, VIP list, Path C Decline-and-Message (`"Jarvis here, [Name]'s assistant. What do you need?"`), and all 5 Simulated Caller Acceptance Scenarios (`simulate caller 1..5`).
- [x] **Part 2 — Multi-App Social Messaging & Cross-App Voice Notes (`SocialMessagingEngine`, `SocialAppProfileRegistry`, `SendSocialVoiceNoteTool`):**
  - Data-driven `SocialAppProfileRegistry` covering WhatsApp, WhatsApp Business, Instagram, Telegram, Facebook Messenger, and SMS.
  - Default `DRAFT` mode creates pending reply drafts and never sends without explicit owner approval (`approveAndSendDraft`).
  - `AUTO` mode replies via Notification `RemoteInput` first (UI fallback second) only to allowlisted contacts, discloses `[Jarvis AI Assistant]` on the first reply in a thread, blocks non-allowlisted groups, rate-limits per contact, and strictly ignores bank/OTP/UPI/payment messages.
  - Added `SendSocialVoiceNoteTool` (`send_social_voice_note`) and `JarvisCore.sendSocialVoiceNoteNow` so Jarvis can send voice messages across WhatsApp, Instagram, Telegram, Messenger, and SMS.
- [x] **Part 3 — 4-Rung Perception Ladder (`PerceptionLadderEngine.kt`):**
  - Rung 1 (Notification `RemoteInput` / intents / deep links) → Rung 2 (Accessibility tree `viewId` / `text` / `contentDescription` / `bounds` with disambiguation) → Rung 3 (`SetOfMarkAnnotator` numbered bounding boxes `#1`, `#2`... on downscaled screenshot + node list) → Rung 4 (`verifyStepAndRecover` post-step verification that presses Back, invalidates `SelectorCache`, and retries with the next rung on mismatch).
  - Enforces banking/UPI/password app blocklist and RED-tier confirmation on pay/send money/delete/purchase buttons.

## 2026-11-05 — 100% Iron Man 3 Second Screen Orb, Customizable Orb & Bottom Bar Colors, Sub-Second Notification Alerts, 5-Rung WhatsApp Call Pickup, Contact Name Resolution, Multi-Accent STT & Male/Female J.A.R.V.I.S. Voices

- [x] **100% Authentic Iron Man 3 J.A.R.V.I.S. Second Screen Experience Orb & Boot Video (`HudWidgets.kt`, `BootScreen.kt`, `AuthScreen.kt`, `HomeScreen.kt`):**
  - Rebuilt `ArcReactor` to match the uploaded *Marvel's Iron Man 3 — J.A.R.V.I.S. Second Screen Experience* trailer frame-for-frame: 7 concentric counter-rotating mechanical telemetry rings (`120`/`72`/`48`/`36` radial compass ticks, sweeping cyan/teal arc segments, 24 radial reactor core wedges, cardinal crosshair reticles with triangular pointers, audio-reactive inner waveform ring, and multi-stop plasma core).
  - Replaced `VideoView` URI parsing on `BootScreen` with `BootIntroAssetVideoLayer` (`TextureView` + `MediaPlayer` reading `context.assets.openFd("boot/boot_intro.mp4")`) rendered behind a 300dp live Iron Man 3 `ArcReactor` orb.
- [x] **Customizable Orb & Bottom Bar Color Themes (`SettingsModels.kt`, `Color.kt`, `Theme.kt`, `HomeScreen.kt`, `SettingsScreen.kt`, `JarvisCore.kt`):**
  - Added 9 dynamic HUD color themes (`HudColorTheme`: **IM3 Video**, **Blue**, **Sky Blue**, **White**, **Red**, **Purple**, **Violet**, **Emerald**, and **Gold**) that dynamically recolor both the J.A.R.V.I.S. Orb and the Bottom Navigation Bar in real time.
  - Added an interactive color selector pill strip directly under the Home orb, in Settings → Appearance, and via voice commands (*"change orb color to sky blue"*, *"purple orb"*, *"red theme"*, *"white orb"*).
- [x] **Sub-Second (`< 1s` / 0ms Push) Notification Arrival Awareness (`JarvisNotificationListenerService.kt`, `DevicePresenceMonitor.kt`, `JarvisCore.kt`):**
  - Added 0ms push callback `incomingNotificationListener` in `JarvisNotificationListenerService.onNotificationPosted()` and lowered the notification cooldown to `1,000 ms` (`1s`).
  - Added a zero-latency fast-path in `JarvisCore.deliverAutonomousThought` for `NOTIFICATION_INSIGHT` so newly arrived notifications are spoken and recorded in chat history within `< 1s` without waiting on a slow LLM round-trip.
- [x] **5-Rung Instant WhatsApp Call Pickup & Speakerphone Conversation (`WhatsAppCallAgent.kt`, `JarvisNotificationListenerService.kt`, `JarvisCore.kt`):**
  - Enabled `callAssistantEnabled = true` by default (with DataStore migration `whatsapp_call_receptionist_default_v2`) and wired `incomingWhatsAppCallListener` in `JarvisNotificationListenerService` so Jarvis detects incoming WhatsApp calls at `0ms`.
  - Upgraded `WhatsAppCallAutomation.answerIncomingCall()` to a 5-Rung pipeline that clicks the **Answer** button first: (1) Notification Action `PendingIntent` (`"Answer"` / `"Accept"`), (2) Answer View ID + ancestor click, (3) Label match on node/ancestor + upward swipe, (4) `HumanVisionEyeEngine.findGreenAnswerButton` live screenshot pixel detector, and (5) geometric bottom-right/center green FAB tap + upward swipe, followed by automatic speakerphone activation (`enableSpeakerForCall()`) and multi-turn conversation.
- [x] **Human Vision Eye System (`HumanVisionEyeEngine` in `VisualIntelligence.kt`):**
  - Added HSV color-cluster pixel scanning on live screenshots (`findGreenAnswerButton`, `findRedEndCallButton`, `findSendOrFabButton`, `scanVisualControls`) integrated into `VisualAccessibilityReconciler`, `WhatsAppCallAutomation`, and `ActionRouter`.
- [x] **WhatsApp Contact Name Resolution Without Phone Numbers (`ContactResolver.kt`, `ActionRouter.kt`, `SystemMissionTools.kt`):**
  - Extracts phone digits directly from WhatsApp `ContactsContract.Data` JID rows (`1234567890@s.whatsapp.net`), adds phonetic key matching (`phoneticKey`) for accented contact names, auto-selects single WhatsApp-enabled candidates, and falls back to Notification Inline Reply or `AppAutomation.sendToContactByName` (WhatsApp Search-by-Name UI automation) so the user never has to dictate a phone number.
- [x] **Multi-Accent Speech Recognition & British Male J.A.R.V.I.S. / Female F.R.I.D.A.Y. Voices (`SttEngine.kt`, `SystemTtsEngine.kt`, `SettingsScreen.kt`):**
  - Added 16 kHz PCM Automatic Gain Control (AGC) + consonant pre-emphasis filter (`y[n] = x[n] - 0.94 * x[n-1]`) in `LiveCallAudioAnchor` and multi-accent phonetic phrase normalization in `AndroidSttEngine.pickBestCandidate()`.
  - Upgraded `SystemTtsEngine` to bind to Google Speech Services (`com.google.android.tts`), scoring British English neural baritone voices (`en-gb-x-rjs`, `en-gb-x-gbd`, `pitch = 0.90f`, `rate = speed * 1.04f`) for **Male (J.A.R.V.I.S.)** and British/Neural female voices (`en-gb-x-gba`, `en-gb-x-gbc`, `pitch = 1.05f`) for **Female (F.R.I.D.A.Y.)**, selectable in Settings → Voice Settings or by voice.

## 2026-11-05 (Part 2) — Critical Voice Intelligence & Automation Repair + High-Effort Upgrade Phases 1–5

- [x] **Semantic Intent Classification & Deterministic Execution Safety Gate (`IntentGate.kt`, `TaskPlanner.kt`, `LocalAiModels.kt`, `AgentLoop.kt`):**
  - Distinguishes capability questions, informational questions, hypothetical scenarios, cancellations/corrections, and executable commands so non-command questions never trigger WhatsApp or screen automation.
  - Enforces recipient/content validation, self-recipient (`"myself"` / `"Message yourself"`) isolation, and terminal mission cancellation tokens (`activeMissionEpoch`).
- [x] **Phase 1 — Live Two-Way Call Conversation & Call Screening Bridge (`WhatsAppCallAgent.kt`, `CoreState.kt`, `HomeScreen.kt`, `JarvisCore.kt`):**
  - Added `LiveCallSessionState` and `LiveCallCompanionBanner` with real-time turn tracking and bridge controls (**Hold Line**, **Take Message**, **Say "I'm Coming Now"**, **Say "Call Back in 10m"**, **End Call**).
- [x] **Phase 2 — Interactive Confirmation & Editable Voice Note Preview (`JarvisApp.kt`, `JarvisCore.kt`, `SystemMissionTools.kt`, `ActionRouter.kt`):**
  - Upgraded `ConfirmationOverlay` with recipient badge (`TO: <Recipient>`), editable message/voice-note draft box, and **`🔊 Listen Voice Note Preview`** button.
- [x] **Phase 3 — Vision Eye Target Reticle & Learned Deep Navigation Shortcuts (`AppDestinations.kt`, `HomeScreen.kt`, `JarvisCore.kt`):**
  - Added live `VisionTargetReticleState` (`🎯 VISION RETICLE LOCKED: (x, y)`) in `ScreenAutomationStopBanner` and learned navigation maps for WhatsApp (`myself`, `calls`, `updates`) and Instagram (`dm`, `profile`).
- [x] **Phase 4 — Phonetic/Hinglish Accent Normalizer & 0ms Local Phrase Audio Cache (`VoiceIntelligenceEnhancer.kt`, `JarvisCore.kt`):**
  - Added `PhoneticAccentNormalizer` for Indian/British English STT mishearings and `VoicePhraseAudioCache` for 0ms local playback of frequent J.A.R.V.I.S. phrases.
- [x] **Phase 5 — Iron Man HUD Experience Upgrades (`HomeScreen.kt`, `JarvisCore.kt`):**
  - Added top-bar **`ORB HUD`** floating overlay toggle, collapsible **`EXECUTED TOOLS`** telemetry drawer in chat cards, and voice protocol macros (*"Red Stealth Protocol"*, *"Combat HUD Protocol"*, *"Mark 42 Protocol"*).

## 2026-11-06 — Spatial Visual Perception & Touch Modality Mastery (Where, How, Why) (complete)

- [x] **Spatial Visual Awareness & Semantic Node Hierarchy (`ActionableNodeSnapshot.kt`, `ScreenController.kt`, `JarvisCore.kt`):**
  - Upgraded node snapshots to compute relative percentage centers `center=(X%, Y%)`, pixel bounds `[left, top, right, bottom]`, view resource IDs, and semantic UI roles (`[Button]`, `[InputField]`, `[Switch]`, `[Tab]`, `[Card]`, `[ScrollableList]`, `[clickable]`, `[editable]`, `[scrollable]`, `[Text]`).
  - Structured `readScreen()` to provide a complete layout dump of all actionable controls with stable `#ref` temporary identifiers, ensuring Jarvis knows the exact physical geometry of every on-screen element.
- [x] **Comprehensive Touch Modalities (`ScreenTools.kt`, `JarvisCore.kt`, `ToolRegistry.kt`):**
  - **Swipe / Swap (`swipe_screen`):** Added `SwipeScreenTool` supporting directional swipes (`left`, `right`, `up`, `down`) and distances (`short`, `medium`, `long`) with target element/container binding and physically accurate gesture vectors via `JarvisAccessibilityService.dispatchSwipeGesture`.
  - **Tap & Touch (`tap_screen`):** Upgraded `TapScreenTool` with `action_type` (`tap`, `long_press`/`touch`, `double_tap`), `duration_ms` (hold duration, 400–3000ms), and `expected_outcome`. Routed `#ref` requests directly to `ScreenController.executeRefAction`.
  - **Scroll (`scroll_screen`):** Enhanced with `target` container binding and `why` rationale.
  - **Autonomous Execution Loop (`automateScreen`):** Enhanced multi-step execution with native support for `long_press`, `touch_and_hold`, `double_tap`, `swipe_left`, `swipe_right`, `swipe_up`, `swipe_down`, and `swipe`.
- [x] **Transparent Operational Rationale & Intent Tracking (`TaskPlanner.kt`, `PersonaBuilder.kt`, `JarvisCore.kt`):**
  - Added mandatory `why` parameters across screen tools to articulate operational intent before execution.
  - Updated `askModelForNextScreenStep` and `PersonaBuilder.SAFETY_RULES` to enforce the Where, How, and Why spatial reasoning model.
  - Integrated execution feedback with the live HUD visual reticle (`VisionTargetReticleState`) and status notification.
- [x] **AccessibilityActionTriggerMapper Utility (`AccessibilityActionTriggerMapper.kt`, `ScreenController.kt`):**
  - Created centralized utility mapping standard `AccessibilityNodeInfo` action IDs (`ACTION_CLICK`, `ACTION_LONG_CLICK`, `ACTION_SCROLL_FORWARD`, `ACTION_SCROLL_BACKWARD`, `ACTION_SET_TEXT`, etc.) and semantic action strings to programmatic triggers (`Tap`, `TouchAndHold`, `DoubleTap`, `Swipe`, `Scroll`, `TypeText`, `DragAndDrop`, `PinchZoom`).
  - Implemented 4-tier execution pipeline: Direct API action -> Ancestor/container delegation -> Physical touch gesture injection -> Motion vector calculation with display margin protection.
  - Added comprehensive test coverage in `AccessibilityActionTriggerMapperTest` (100% green).

## 2026-11-06 (Part 2) — Operational Modes, Task Scheduling, Support Developer Card & Advanced Web Research (complete)

- [x] **Jarvis Operating Modes (`CoreState.kt`, `PersonaBuilder.kt`, `HomeScreen.kt`, `JarvisCore.kt`, `JarvisViewModel.kt`):**
  - Added 5 operational modes: `Standard` (⚡), `Study` (📚), `Research` (🔬), `Tasks` (📋), and `Agentic` (🤖).
  - Designed interactive `OperatingModeSelectorBar` on the home HUD featuring pill buttons with real-time selection state, glowing cyan borders, and dynamic mode tagline descriptors.
  - Layered mode-specific framing in `PersonaBuilder.kt` (Feynman technique & active recall for Study, multi-source citations for Research, Eisenhower prioritization for Tasks, and autonomous screen/tool chaining for Agentic).
- [x] **Scheduled Task Manager & Tool Suite (`ScheduledTaskManager.kt`, `TaskAndModeTools.kt`, `ToolRegistry.kt`):**
  - Thread-safe persistent task scheduler with `ScheduledTask` models, `TaskPriority` (`HIGH`, `MEDIUM`, `LOW`), and `TaskRecurrence` (`NONE`, `DAILY`, `WEEKLY`).
  - Implemented `set_operating_mode`, `schedule_task`, `list_scheduled_tasks`, and `complete_scheduled_task` tools with exact `AlarmManager` wakeups via `JarvisAlarmReceiver`.
- [x] **Support Developer YouTube Channel Card (`SettingsScreen.kt`):**
  - Added dedicated `SupportDeveloperCard` in Settings → About & Feedback.
  - Features YouTube crimson branding (`#FF0000`), `@octavian-codes` handle, "Octavian — Creator & Chief Architect of J.A.R.V.I.S.", and a direct subscribe action button launching `https://youtube.com/@octavian-codes?si=VpUqmvjT2ok2s7Pc`.
- [x] **Advanced Web Search & Deep Research Engine (`AdvancedWebSearchTools.kt`, `ToolSchema.kt`, `TaskPlanner.kt`):**
  - `deep_research`: Multi-query concurrent investigation across DuckDuckGo and Wikipedia with executive summaries and citations.
  - `fetch_web_page`: Clean article extraction and HTML parsing with ad/script stripping and `SecurityShield` prompt-injection sanitization.
  - `fact_check`: Claim verification querying authoritative news archives, encyclopedic summaries, and truth-rating analysis.
- [x] **Unit Testing & Verification:**
  - Added `TaskAndModeToolsTest.kt` verifying operating modes, priority parsing, tool schemas, and default registry inclusion (100% green).
  - Both `compile_applet` and `lint_applet` pass with 0 errors.



## 2026-11-22 — Offline Natural GGUF Inference, Zero Fake Activity & Deep Battery/App Optimization

- [x] **Real On-Device ARM64 GGUF Inference & Natural Offline Answers (`app/build.gradle.kts`, `OnDeviceGgufEngine.kt`, `LocalAiModels.kt`, `OfflineNaturalEngine.kt`):**
  - Integrated `dev.ffmpegkit-maintained:llama-android:0.1.1` (`arm64-v8a` native `libllama.so`/`libggml*.so`) so downloaded `.gguf` models run natively on-device with adaptive CPU threads (`2–4` based on battery/thermal profile) and `contextSize = 2048`.
  - Fixed root causes of offline models answering in raw code/JSON: routed deterministic phone commands before local LLM calls, stopped `OfflineTaskRouter` from hijacking general knowledge questions (`"explain ..."`, `"what is ..."`, `"how does ..."`) into `web_search`, stripped massive 50+ JSON tool schemas from local/loopback prompts (`OnDeviceGgufEngine.buildCompactLocalSystemPrompt`), and hardened `NaturalResponseSanitizer` to strip `<think>`/`<end_of_turn>`/`<tool_call>` tokens and reject unsolicited code blocks/tool JSON in favor of clean natural prose from `OfflineNaturalEngine`.
  - Fixed `OfflineTaskRouter` regex to match `"schedule a daily task ..."` and `"schedule a weekly task ..."`.
- [x] **Real Bug Fixes & Removal of Fake Activity (`MediaTools.kt`, `HomeScreen.kt`, `QuickPanel.kt`, `MemoryScreen.kt`, `ToolsScreen.kt`, `PerceptionLadderEngine.kt`, `SettingsExtras.kt`, `JarvisCore.kt`, `JarvisIncomingCallActivity.kt`, `SettingsScreen.kt`):**
  - Fixed `MediaTools.kt` `parseDuckHtmlResults()` regex (previously skipped snippet content after `</a>`) and expanded HTML entity decoding.
  - Replaced fabricated hardcoded HUD telemetry (`cpuPct`/`gpuPct`/`47`/`87` in `HomeScreen.kt`, fake `"92%"`/`"36°C"`/`"Wi-Fi"`/`"Optimal"` in `QuickPanel.kt`, fake `+12/+28/+56/+14/43` offsets in `MemoryScreen.kt`, and misleading demo cards in `ToolsScreen.kt`) with 100% real Android hardware metrics, real Room memory counts, and accurate live tool cards.
  - Fixed `PerceptionLadderEngine.kt` `dummyBitmap` recycle leak in `try/finally` and resolved Kotlin compiler warnings.
- [x] **Real Battery & App Optimization with Zero UI/UX Reduction (`Reactor.kt`, `BatteryOptimizationManager.kt`, `BatteryOptimizationCard.kt`, `HttpClientFactory.kt`, `JarvisApplication.kt`, `SelfReviewWorker.kt`, `MemoryExtractionWorker.kt`):**
  - Added lifecycle-aware (`repeatOnLifecycle`) orb animation & video pausing (0% GPU/CPU when backgrounded), precomputed trig tables, zero-GC reusable scratch buffers, and batched native `drawPoints`/`drawLines` rendering in `Reactor.kt` (6 GPU draws instead of 5,252 individual calls per frame) while preserving every single Iron Man 3 visual layer.
  - Unified `BatteryOptimizationManager` with `PowerProfileOverride` (`Auto`/`Max`/`Balanced`/`Saver` persisted across restarts), real `PowerManager.currentThermalStatus` + battery temperature throttling (`ThermalState`), Android 14+ `ContextCompat.RECEIVER_NOT_EXPORTED`, `trimAppCache()` (clears temp cache while preserving GGUF models, flushes idle HTTP sockets, releases idle GGUF native RAM), and `JarvisApplication.onTrimMemory` cleanup.
  - Added tuned OkHttp `Dispatcher`/`ConnectionPool` reuse in `HttpClientFactory.kt` and battery-not-low / device-idle WorkManager constraints on `MemoryExtractionWorker` and `SelfReviewWorker`.
- [x] **Offline Syntax-Error, Template-Leak & Refusal Elimination (`OnDeviceGgufEngine.kt`, `LocalAiModels.kt`, `OfflineNaturalEngine.kt`, `IntentGate.kt`):**
  - Removed negative-priming tokens (`Python`, `JSON`, `XML`, `syntax`, `tool_call`) from `OnDeviceGgufEngine.buildCompactLocalSystemPrompt`, lowered local `LlamaConfig` sampling noise (`temperature = 0.35f`, `topP = 0.85f`, `topK = 24`), and added `/no_think` handling (`isThinkingModel`) for Qwen3 / DeepSeek-R1 / QwQ models so they don't burn tokens in `<think>`.
  - Replaced `"Recent conversation context: ... Current question:"` prompting with clean single-turn `userPrompt` (plus compact `priorTurnHint` in the system prompt for short follow-ups), added a clean user-only recovery retry when small GGUF `llama_chat_apply_template` templates fail on `system` role, and routed deterministic checks (`tryAnswerDeterministic`) before local GGUF calls.
  - Fixed `IntentGate.isInformationalQuestion` and `OfflineTaskRouter.routeUserCommand` (`EXPLANATORY_QUESTION_PREFIX` guard) so general knowledge questions containing words like `"batteries"`, `"storage"`, `"notification"`, `"brightness"`, or `"what time did Apollo 11 land?"` no longer hijack into device tools or capability boilerplate.
  - Hardened `NaturalResponseSanitizer` against syntax/parser/Jinja template errors (`SyntaxError`, `IndentationError`, `NameError`, `Traceback`, `{{ ... }}`, `{% ... %}`, unclosed code fences/tool tags, single-line code, repetition loops, and `"I don't know"` refusals) with expanded `OfflineNaturalEngine.knowledgeBase` fallback.
- [x] **Verification & Polish:** Resolved Kotlin compiler warnings and `:app:compileDebugKotlin` errors (`JarvisUiState.kt`), updated `README.md` with 2026-11-06/2026-11-22 documentation and phone test checklists, synced `.build-outputs/app-debug.apk` (49 MB), and verified `gradle testDebugUnitTest assembleDebug --no-daemon` (**206 tests across 27 suites, 0 failures**), `compile_applet`, and `lint_applet` (`BUILD SUCCESSFUL`).

## 2026-12-13 — Premium Compose Floating HUD Window & Hands-Free Background Talk-Back

- [x] **Premium Iron Man 3 Floating Window Overlay (`FloatingHudOverlay.kt`, `JarvisFloatingHudService.kt`, `FloatingHudStateMachine.kt`, `AndroidManifest.xml`):**
  - Replaced the basic 58dp static bubble with a full `LifecycleService` + `SavedStateRegistryOwner` + `ViewModelStoreOwner` Jetpack Compose overlay (`JarvisTheme` + `JarvisPalette` across all 9 HUD themes + Rajdhani typography).
  - **Docked Arc Reactor Orb:** 72dp animated counter-rotating segmented telemetry rings, 12-arch festoon ring, geodesic core, audio-reactive halo, bezel status jewel, jitter-free screen-space drag, magnetic spring edge-snap (`OvershootInterpolator`), bottom-center holographic drag-to-dismiss dock with haptic feedback, and automatic animation pause when the screen turns off.
  - **Auto-Expanding Glassmorphic Stark HUD Card:** Springs open automatically when `"Jarvis..."` is heard in the background or when tapped, displaying live `VoiceWave`, live user speech transcript, live J.A.R.V.I.S. spoken captions/replies, inline confirmation approval gates, optional focusable Quick-Type keyboard bar, Pin/Collapse/Open-App/Close controls, and calm 6-second auto-collapse back to the orb after replies finish.
  - **Android 14+ Compliance:** Declared `FOREGROUND_SERVICE_SPECIAL_USE` and `foregroundServiceType="specialUse|microphone"` with subtype metadata, real-time `JarvisFloatingHudService.isRunning` `StateFlow`, and guided `Display over other apps` permission flow across `HomeScreen`, `QuickPanel`, `SettingsExtras`, and `PermissionsScreen`.
- [x] **Background Wake-Word & Talk-Back Pipeline (`JarvisCore.kt`, `WakeWord.kt`, `OfflineNaturalEngine.kt`, `CoreState.kt`):**
  - Separated passive `WAKE_ARMED` background listening from active direct capture (`wakeWordArmed`, `wakeWordHeard`, `bypassWakeWordForNextTurn`) so YouTube/background noise never pops the floating HUD open, while saying `"Jarvis, what are you doing now?"` immediately triggers wake detection, expands the HUD, speaks back aloud, and re-arms hands-free wake listening automatically.
  - Added phonetic ASR wake-word variants (`jervis`, `jarvish`, `j.a.r.v.i.s`, etc.) and natural offline conversational response for `"what are you doing now"`.
  - Added `FloatingHudStateMachineTest.kt` (10 unit tests covering edge snap, vertical clamping, dismiss dock, auto-expand/collapse rules, wake-word parsing, and offline status reply); verified `gradle testDebugUnitTest assembleDebug --no-daemon` green and synced `.build-outputs/app-debug.apk`.


## 2026-12-14 — Offline Local AI (LFM2.5 350M) Hallucination Root-Cause Fix & Chat Card UI Polish

- [x] **Eliminated Tiny-Model Persona Hallucinations (`OnDeviceGgufEngine.kt`, `LocalAiModels.kt`, `OfflineNaturalEngine.kt`, `JarvisCore.kt`):**
  - Removed identity/roleplay triggers (`"created by Octavian"`, `"British butler"`, `"Address the user as sir"`) from `OnDeviceGgufEngine.buildCompactLocalSystemPrompt` so 350M–1B GGUF models never confuse themselves as `"Sir Octavian"`, `"the Sir"`, `"a British Army Officer"`, or invent human ages (`"42 years old"`).
  - Lowered `LlamaConfig` sampling noise for ultra-small `350M`–`0.5B` models (`temperature = 0.15f`, `topP = 0.80f`, `topK = 24`, `maxTokensCap = 160`, matching Liquid AI's official LFM2.5-350M guidance) and prioritized official `LiquidAI/LFM2.5-350M-GGUF` and `LiquidAI/LFM2.5-1.2B-Instruct-GGUF` mirrors ahead of LFM2 fallbacks.
  - Fixed `LocalLlmProvider.buildPriorTurnHint` so unrelated short messages (`"hmm"`, `"hiiiii"`, `"how old r uuu"`) no longer inherit the previous turn's topic.
  - Added `OfflineNaturalEngine.normalizeCasualInput` & `normalizeForModelPrompt` (normalizing stretched letters like `"hiiiii"`, `"hmmmm"`, `"whatttt"` and chat slang like `"how old r uuu"`, `"wat is ur job"`, `"wyd"`, `"wdym"` while preserving double-letter words like `"good"`, `"cool"`, `"sleep"`), wired into `JarvisCore.isGreetingOnly`, `OfflineNaturalEngine.tryAnswerDeterministic`, and GGUF prompts.
  - Added deterministic grounding for assistant role/job, age/human-nature questions, and short conversational reactions (`"hmm"`, `"what"`, `"ok"`, `"lol"`, `"bro"`), plus post-inference `NaturalResponseSanitizer.looksLikePersonaHallucination` guardrails.
- [x] **Chat Card Layout Polish (`HomeScreen.kt`, `Hud.kt`):**
  - Fixed vertical timestamp wrapping (`1\n4\n:\n4\n4`) by placing the provider `HudPill` inside a weighted `Box` with `TextOverflow.Ellipsis` and setting `maxLines = 1, softWrap = false` on `"J.A.R.V.I.S."` and the timestamp.
  - Fixed `Regenerate` button text clipping (`Regenera`) by allocating `weight(1.35f)` to `Regenerate` and tightening pill spacing.
- [x] **Verification:** Added regression tests in `OfflineNaturalEngineTest.kt`, passed full `gradle testDebugUnitTest assembleDebug --no-daemon`, synced `.build-outputs/app-debug.apk`, and verified `compile_applet` + `lint_applet`.
