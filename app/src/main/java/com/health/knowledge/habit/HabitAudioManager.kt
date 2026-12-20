package com.health.knowledge.habit

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.health.knowledge.R
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.exp
import kotlin.math.sin

/**
 * Audio & Text-to-Speech (TTS) Subsystem for Smart Habit & Routine Engine.
 *
 * Fallback sequence for TTS_VOICE:
 *   Primary device TTS (bn-BD locale) -> Secondary (en-US locale) -> Fallback preset chime.
 *
 * Bundled preset sound keys:
 *   - "water_drop"       -> R.raw.water_drop
 *   - "soft_bell"        -> R.raw.soft_bell
 *   - "medication_chime" -> R.raw.medication_chime
 *
 * Stop system:
 *   Every alert playback runs in a "session" identified by a generation token. Calling
 *   [stopAllAlertAudio] increments the token, stops/releases all players, and invalidates
 *   pending chained callbacks (for example chime -> TTS), so nothing restarts after stop.
 *   While an alert is playing, short-lived guards listen for screen-off (power button),
 *   volume changes, and audio-focus loss. A 60 second safety cap always stops the alert.
 */
@Singleton
class HabitAudioManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val lock = Any()

    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    private var activeMediaPlayer: MediaPlayer? = null
    private var activeAudioTrack: AudioTrack? = null
    private var activeRingtone: Ringtone? = null

    @Volatile
    private var sessionToken: Long = 0L

    @Volatile
    private var isAlertSessionActive: Boolean = false

    @Volatile
    private var isTtsSpeaking: Boolean = false

    // Playback guards (registered only while an alert is playing)
    private var guardsRegistered = false
    private var screenOffReceiver: BroadcastReceiver? = null
    private var volumeButtonReceiver: BroadcastReceiver? = null
    private var volumeObserver: ContentObserver? = null
    private var focusRequest: AudioFocusRequest? = null
    private var hasAudioFocus = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _speakingText = MutableStateFlow<String?>(null)
    val speakingText: StateFlow<String?> = _speakingText.asStateFlow()

    private val safetyCapRunnable = Runnable {
        if (isAlertSessionActive) {
            stopAllAlertAudio()
        }
    }

    private val audioFocusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS -> stopAllAlertAudio()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                // Ignore transient loss while our own TTS engine starts/speaks so we do not
                // stop our own announcement. Permanent loss always stops.
                if (!isTtsSpeaking) stopAllAlertAudio()
            }
        }
    }

    /**
     * Stops all alert audio immediately and invalidates pending chained playback.
     * Thread-safe and safe to call when nothing is playing.
     */
    fun stopAllAlertAudio() {
        var player: MediaPlayer? = null
        var track: AudioTrack? = null
        var ringtone: Ringtone? = null
        var engine: TextToSpeech? = null
        synchronized(lock) {
            sessionToken += 1L
            isAlertSessionActive = false
            isTtsSpeaking = false
            player = activeMediaPlayer
            activeMediaPlayer = null
            track = activeAudioTrack
            activeAudioTrack = null
            ringtone = activeRingtone
            activeRingtone = null
            engine = tts
        }

        player?.let { mp ->
            runCatching { if (mp.isPlaying) mp.stop() }
            runCatching { mp.reset() }
            runCatching { mp.release() }
        }
        track?.let { audioTrack ->
            runCatching {
                if (audioTrack.playState == AudioTrack.PLAYSTATE_PLAYING) audioTrack.stop()
            }
            runCatching { audioTrack.release() }
        }
        ringtone?.let { rt ->
            runCatching { if (rt.isPlaying) rt.stop() }
        }
        runCatching { engine?.stop() }

        _isSpeaking.value = false
        _speakingText.value = null

        mainHandler.removeCallbacks(safetyCapRunnable)
        if (Looper.myLooper() == Looper.getMainLooper()) {
            cleanupPlaybackGuards()
        } else {
            mainHandler.post { cleanupPlaybackGuards() }
        }
    }

    fun stopSpeaking() {
        stopAllAlertAudio()
    }

    fun toggleSpeakText(
        text: String,
        fallbackSoundKey: String = SOUND_SOFT_BELL
    ) {
        val cleanText = text.trim()
        if (_isSpeaking.value && (_speakingText.value == cleanText || cleanText.isEmpty())) {
            stopSpeaking()
            return
        }

        stopSpeaking()
        val token = synchronized(lock) {
            sessionToken += 1L
            sessionToken
        }
        _isSpeaking.value = true
        _speakingText.value = cleanText
        speakWithFallback(cleanText, fallbackSoundKey, token)
    }

    companion object {
        const val SOUND_WATER_DROP = "water_drop"
        const val SOUND_SOFT_BELL = "soft_bell"
        const val SOUND_MEDICATION_CHIME = "medication_chime"

        /** Maximum time any alert audio can play before it stops itself. */
        const val ALERT_MAX_DURATION_MS = 60_000L

        /** Broadcast sent by the system when a hardware volume key changes a stream volume. */
        private const val ACTION_VOLUME_CHANGED = "android.media.VOLUME_CHANGED_ACTION"
    }

    /**
     * Executes the configured alert payload (TTS Voice + Preset Chime, Preset Tone only, or System Default).
     */
    fun playReminderAlert(
        audioMode: String,
        presetSoundKey: String?,
        spokenText: String
    ) {
        stopAllAlertAudio()
        val token = startAlertSession()
        _isSpeaking.value = true
        _speakingText.value = spokenText.trim().takeIf { it.isNotEmpty() }

        val safePresetKey = presetSoundKey?.takeIf { it.isNotBlank() } ?: SOUND_SOFT_BELL

        when (audioMode) {
            HabitScheduleCalculator.AUDIO_TTS_VOICE -> {
                // Play short intro chime first, then speak Bangla/English TTS prompt.
                // The callback only runs if the session token is still valid.
                playPresetSound(safePresetKey, onComplete = {
                    if (token == sessionToken) {
                        speakWithFallback(
                            text = spokenText,
                            fallbackSoundKey = safePresetKey,
                            token = token
                        )
                    }
                }, token = token)
            }

            HabitScheduleCalculator.AUDIO_PRESET_TONE -> {
                playPresetSound(safePresetKey, onComplete = null, token = token)
            }

            HabitScheduleCalculator.AUDIO_SYSTEM_DEFAULT -> {
                playSystemDefaultNotificationSound(fallbackSoundKey = safePresetKey, token = token)
            }

            else -> {
                playPresetSound(safePresetKey, onComplete = null, token = token)
            }
        }
    }

    /**
     * Speaks text using primary locale `bn-BD` (Bengali), falling back to `en-US`,
     * and if TTS is unavailable on the device, plays the bundled preset tone.
     */
    fun speakWithFallback(
        text: String,
        fallbackSoundKey: String = SOUND_SOFT_BELL
    ) {
        speakWithFallback(text, fallbackSoundKey, sessionToken)
    }

    private fun speakWithFallback(
        text: String,
        fallbackSoundKey: String,
        token: Long
    ) {
        val cleanText = text.trim()
        if (token != sessionToken) return
        if (cleanText.isEmpty()) {
            playPresetSound(fallbackSoundKey, onComplete = null, token = token)
            return
        }

        scope.launch {
            if (token != sessionToken) return@launch
            try {
                val existingEngine = tts
                if (existingEngine != null && isTtsReady) {
                    configureLocaleAndSpeak(existingEngine, cleanText, fallbackSoundKey, token)
                } else {
                    existingEngine?.let { runCatching { it.shutdown() } }
                    var engineRef: TextToSpeech? = null
                    engineRef = TextToSpeech(context) { status ->
                        val engine = engineRef
                        if (token != sessionToken) {
                            runCatching { engine?.shutdown() }
                        } else if (status == TextToSpeech.SUCCESS && engine != null) {
                            isTtsReady = true
                            configureLocaleAndSpeak(engine, cleanText, fallbackSoundKey, token)
                        } else {
                            isTtsReady = false
                            playPresetSound(fallbackSoundKey, onComplete = null, token = token)
                        }
                    }
                    tts = engineRef
                }
            } catch (_: Exception) {
                if (token == sessionToken) {
                    playPresetSound(fallbackSoundKey, onComplete = null, token = token)
                }
            }
        }
    }

    private fun configureLocaleAndSpeak(
        engine: TextToSpeech,
        text: String,
        fallbackSoundKey: String,
        token: Long
    ) {
        if (token != sessionToken) return
        try {
            val bnBdLocale = Locale("bn", "BD")
            val bnInLocale = Locale("bn", "IN")
            val enUsLocale = Locale.US

            val bnResult = engine.setLanguage(bnBdLocale)
            val languageSetOk = if (bnResult == TextToSpeech.LANG_MISSING_DATA || bnResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                val bnInResult = engine.setLanguage(bnInLocale)
                if (bnInResult == TextToSpeech.LANG_MISSING_DATA || bnInResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    val enResult = engine.setLanguage(enUsLocale)
                    enResult != TextToSpeech.LANG_MISSING_DATA && enResult != TextToSpeech.LANG_NOT_SUPPORTED
                } else {
                    true
                }
            } else {
                true
            }

            if (!languageSetOk) {
                playPresetSound(fallbackSoundKey, onComplete = null, token = token)
                return
            }

            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            engine.setAudioAttributes(attrs)
            engine.setSpeechRate(0.95f)
            engine.setPitch(1.0f)

            val utteranceId = "habit_tts_${UUID.randomUUID()}"
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    if (token == sessionToken) {
                        isTtsSpeaking = true
                        _isSpeaking.value = true
                    }
                }

                override fun onDone(utteranceId: String?) {
                    if (token != sessionToken) return
                    isTtsSpeaking = false
                    _isSpeaking.value = false
                    _speakingText.value = null
                    finishAlertSession(token)
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    if (token != sessionToken) return
                    isTtsSpeaking = false
                    _isSpeaking.value = false
                    _speakingText.value = null
                    playPresetSound(fallbackSoundKey, onComplete = null, token = token)
                }
            })

            if (token != sessionToken) return

            val params = Bundle().apply {
                putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_ALARM)
            }
            // Mark speaking before speak() so our own TTS engine focus request does not
            // trigger a self-stop through the audio focus listener.
            isTtsSpeaking = true
            val speakResult = engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
            if (speakResult == TextToSpeech.ERROR) {
                isTtsSpeaking = false
                if (token == sessionToken) {
                    playPresetSound(fallbackSoundKey, onComplete = null, token = token)
                }
            }
        } catch (_: Exception) {
            isTtsSpeaking = false
            if (token == sessionToken) {
                playPresetSound(fallbackSoundKey, onComplete = null, token = token)
            }
        }
    }

    /**
     * Plays bundled raw audio file (`water_drop.ogg`, `soft_bell.ogg`, `medication_chime.ogg`).
     */
    fun playPresetSound(soundKey: String?, onComplete: (() -> Unit)? = null) {
        playPresetSound(soundKey, onComplete, sessionToken)
    }

    private fun playPresetSound(
        soundKey: String?,
        onComplete: (() -> Unit)?,
        token: Long
    ) {
        val resId = when (soundKey) {
            SOUND_WATER_DROP -> R.raw.water_drop
            SOUND_MEDICATION_CHIME -> R.raw.medication_chime
            else -> R.raw.soft_bell
        }

        scope.launch(Dispatchers.Main) {
            if (token != sessionToken) return@launch
            try {
                val previous = synchronized(lock) {
                    val current = activeMediaPlayer
                    activeMediaPlayer = null
                    current
                }
                previous?.let { player ->
                    runCatching { if (player.isPlaying) player.stop() }
                    runCatching { player.release() }
                }
                if (token != sessionToken) return@launch

                val afd = context.resources.openRawResourceFd(resId)
                if (afd == null) {
                    playSynthesizedFallbackTone(soundKey, onComplete, token)
                    return@launch
                }

                val mp = MediaPlayer()
                mp.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()

                mp.setOnCompletionListener { player ->
                    runCatching { player.release() }
                    val wasActive = synchronized(lock) {
                        if (activeMediaPlayer === player) {
                            activeMediaPlayer = null
                            true
                        } else {
                            false
                        }
                    }
                    if (!wasActive || token != sessionToken) return@setOnCompletionListener
                    if (onComplete != null) {
                        onComplete.invoke()
                    } else {
                        finishAlertSession(token)
                    }
                }
                mp.setOnErrorListener { player, _, _ ->
                    runCatching { player.release() }
                    synchronized(lock) {
                        if (activeMediaPlayer === player) activeMediaPlayer = null
                    }
                    if (token == sessionToken) {
                        playSynthesizedFallbackTone(soundKey, onComplete, token)
                    }
                    true
                }
                mp.prepare()
                if (token != sessionToken) {
                    runCatching { mp.release() }
                    return@launch
                }
                synchronized(lock) {
                    activeMediaPlayer = mp
                }
                if (token != sessionToken) {
                    // A stop raced with registration; make sure nothing plays.
                    val stale = synchronized(lock) {
                        if (activeMediaPlayer === mp) {
                            activeMediaPlayer = null
                            true
                        } else {
                            false
                        }
                    }
                    if (stale) runCatching { mp.release() }
                    return@launch
                }
                mp.start()
            } catch (_: Exception) {
                if (token == sessionToken) {
                    playSynthesizedFallbackTone(soundKey, onComplete, token)
                }
            }
        }
    }

    private fun playSystemDefaultNotificationSound(fallbackSoundKey: String, token: Long) {
        scope.launch(Dispatchers.Main) {
            if (token != sessionToken) return@launch
            try {
                val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                val ringtone = RingtoneManager.getRingtone(context, uri)
                if (ringtone != null) {
                    val accepted = synchronized(lock) {
                        if (token != sessionToken) {
                            false
                        } else {
                            activeRingtone = ringtone
                            true
                        }
                    }
                    if (!accepted) return@launch
                    ringtone.play()
                } else {
                    playPresetSound(fallbackSoundKey, onComplete = null, token = token)
                }
            } catch (_: Exception) {
                if (token == sessionToken) {
                    playPresetSound(fallbackSoundKey, onComplete = null, token = token)
                }
            }
        }
    }

    /**
     * Hardware-safe PCM synthesizer fallback in case MediaPlayer fails on a headless or restricted device.
     */
    private fun playSynthesizedFallbackTone(
        soundKey: String?,
        onComplete: (() -> Unit)?,
        token: Long
    ) {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            if (token != sessionToken) return@launch
            var track: AudioTrack? = null
            try {
                val sampleRate = 22050
                val numSamples = (sampleRate * 0.45).toInt()
                val pcm = ShortArray(numSamples)
                val baseFreq = when (soundKey) {
                    SOUND_WATER_DROP -> 740.0
                    SOUND_MEDICATION_CHIME -> 880.0
                    else -> 528.0
                }
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-t * 5.0)
                    val sample = env * sin(2.0 * Math.PI * baseFreq * t)
                    pcm[i] = (sample * 24000).toInt().coerceIn(-32767, 32767).toShort()
                }
                val created = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                val accepted = synchronized(lock) {
                    if (token != sessionToken) {
                        false
                    } else {
                        activeAudioTrack = created
                        true
                    }
                }
                if (!accepted) {
                    runCatching { created.release() }
                    return@launch
                }
                track = created
                created.write(pcm, 0, pcm.size)
                if (token != sessionToken) return@launch
                created.play()
                delay(500L)
            } catch (_: Exception) {
                // Ignore audio error
            } finally {
                track?.let { current ->
                    synchronized(lock) {
                        if (activeAudioTrack === current) activeAudioTrack = null
                    }
                    if (token == sessionToken) {
                        runCatching {
                            if (current.playState == AudioTrack.PLAYSTATE_PLAYING) current.stop()
                        }
                        runCatching { current.release() }
                    }
                }
                if (token == sessionToken) {
                    if (onComplete != null) {
                        scope.launch {
                            if (token == sessionToken) onComplete.invoke()
                        }
                    } else {
                        finishAlertSession(token)
                    }
                }
            }
        }
    }

    // ─── Session and guard management ───────────────────────────────────────────────────────

    private fun startAlertSession(): Long {
        val token = synchronized(lock) {
            sessionToken += 1L
            isAlertSessionActive = true
            sessionToken
        }
        mainHandler.post {
            if (token != sessionToken || !isAlertSessionActive) return@post
            registerPlaybackGuards()
            mainHandler.removeCallbacks(safetyCapRunnable)
            mainHandler.postDelayed(safetyCapRunnable, ALERT_MAX_DURATION_MS)
        }
        return token
    }

    private fun finishAlertSession(token: Long) {
        mainHandler.post {
            if (token == sessionToken) {
                stopAllAlertAudio()
            }
        }
    }

    private fun registerPlaybackGuards() {
        if (guardsRegistered) return
        guardsRegistered = true

        val screenReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == Intent.ACTION_SCREEN_OFF) {
                    stopAllAlertAudio()
                }
            }
        }
        screenOffReceiver = screenReceiver
        runCatching {
            val filter = IntentFilter(Intent.ACTION_SCREEN_OFF)
            registerDynamicReceiver(screenReceiver, filter)
        }.onFailure { screenOffReceiver = null }

        val volumeReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                stopAllAlertAudio()
            }
        }
        volumeButtonReceiver = volumeReceiver
        runCatching {
            val filter = IntentFilter(ACTION_VOLUME_CHANGED)
            registerDynamicReceiver(volumeReceiver, filter)
        }.onFailure { volumeButtonReceiver = null }

        val observer = object : ContentObserver(mainHandler) {
            override fun onChange(selfChange: Boolean) {
                stopAllAlertAudio()
            }
        }
        volumeObserver = observer
        runCatching {
            context.contentResolver.registerContentObserver(
                Settings.System.CONTENT_URI,
                true,
                observer
            )
        }.onFailure { volumeObserver = null }

        requestAlertAudioFocus()
    }

    private fun registerDynamicReceiver(receiver: BroadcastReceiver, filter: IntentFilter) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            context.registerReceiver(receiver, filter)
        }
    }

    private fun cleanupPlaybackGuards() {
        if (isAlertSessionActive) return
        guardsRegistered = false
        screenOffReceiver?.let { runCatching { context.unregisterReceiver(it) } }
        volumeButtonReceiver?.let { runCatching { context.unregisterReceiver(it) } }
        volumeObserver?.let {
            runCatching { context.contentResolver.unregisterContentObserver(it) }
        }
        screenOffReceiver = null
        volumeButtonReceiver = null
        volumeObserver = null
        abandonAlertAudioFocus()
    }

    private fun requestAlertAudioFocus() {
        if (hasAudioFocus) return
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                    .setAudioAttributes(attrs)
                    .setAcceptsDelayedFocusGain(false)
                    .setOnAudioFocusChangeListener(audioFocusChangeListener, mainHandler)
                    .build()
                focusRequest = request
                hasAudioFocus =
                    audioManager.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            } else {
                @Suppress("DEPRECATION")
                hasAudioFocus = audioManager.requestAudioFocus(
                    audioFocusChangeListener,
                    AudioManager.STREAM_ALARM,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
                ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            }
        } catch (_: Exception) {
            hasAudioFocus = false
        }
    }

    private fun abandonAlertAudioFocus() {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { audioManager?.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                audioManager?.abandonAudioFocus(audioFocusChangeListener)
            }
        }
        focusRequest = null
        hasAudioFocus = false
    }
}
