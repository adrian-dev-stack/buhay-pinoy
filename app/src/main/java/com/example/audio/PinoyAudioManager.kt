package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Collections
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

object PinoyAudioManager {
    private const val PREFS_NAME = "buhay_pinoy_audio_prefs"
    private const val KEY_MUSIC = "music_enabled"
    private const val KEY_SFX = "sfx_enabled"
    private const val KEY_DARK_MODE = "dark_mode_pref" // -1 = system, 0 = light, 1 = dark
    private const val AUDIO_ATTRIBUTION_TAG = "game_audio"

    private val audioExecutor = Executors.newSingleThreadScheduledExecutor { r ->
        Thread(r, "PinoyAudioWorker").apply { isDaemon = true }
    }

    @Volatile
    private var initialized: Boolean = false
    @Volatile
    private var appContext: Context? = null
    @Volatile
    private var audioContext: Context? = null
    @Volatile
    private var isForeground: Boolean = false

    // Accessed exclusively on audioExecutor
    private var mediaPlayer: MediaPlayer? = null
    private var soundPool: SoundPool? = null
    private val loadedSoundIds: MutableSet<Int> = Collections.synchronizedSet(mutableSetOf())

    @Volatile private var idTap: Int = 0
    @Volatile private var idAgeUp: Int = 0
    @Volatile private var idCash: Int = 0
    @Volatile private var idPositive: Int = 0
    @Volatile private var idNegative: Int = 0
    @Volatile private var idSiren: Int = 0
    @Volatile private var idTrophy: Int = 0

    private val _musicEnabled = MutableStateFlow(true)
    val musicEnabled: StateFlow<Boolean> = _musicEnabled.asStateFlow()

    private val _sfxEnabled = MutableStateFlow(true)
    val sfxEnabled: StateFlow<Boolean> = _sfxEnabled.asStateFlow()

    private val _darkModeOverride = MutableStateFlow<Boolean?>(null)
    val darkModeOverride: StateFlow<Boolean?> = _darkModeOverride.asStateFlow()

    fun init(context: Context) {
        if (initialized) return
        initialized = true

        val baseCtx = context.applicationContext
        val attributedCtx = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            baseCtx.createAttributionContext(AUDIO_ATTRIBUTION_TAG)
        } else {
            baseCtx
        }
        appContext = baseCtx
        audioContext = attributedCtx

        val prefs = baseCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _musicEnabled.value = prefs.getBoolean(KEY_MUSIC, true)
        _sfxEnabled.value = prefs.getBoolean(KEY_SFX, true)
        _darkModeOverride.value = when (prefs.getInt(KEY_DARK_MODE, -1)) {
            1 -> true
            0 -> false
            else -> null
        }

        // Stagger SoundPool decoding slightly after first UI frame so cold-start stays smooth
        audioExecutor.schedule({
            try {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()

                val poolBuilder = SoundPool.Builder()
                    .setMaxStreams(6)
                    .setAudioAttributes(attrs)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    poolBuilder.setContext(attributedCtx)
                }

                val pool = poolBuilder.build()
                pool.setOnLoadCompleteListener { _, sampleId, status ->
                    if (status == 0) {
                        loadedSoundIds.add(sampleId)
                    }
                }

                soundPool = pool
                idTap = pool.load(attributedCtx, R.raw.sfx_tap, 1)
                idAgeUp = pool.load(attributedCtx, R.raw.sfx_age_up, 1)
                idCash = pool.load(attributedCtx, R.raw.sfx_cash, 1)
                idPositive = pool.load(attributedCtx, R.raw.sfx_positive, 1)
                idNegative = pool.load(attributedCtx, R.raw.sfx_negative, 1)
                idSiren = pool.load(attributedCtx, R.raw.sfx_siren, 1)
                idTrophy = pool.load(attributedCtx, R.raw.sfx_trophy, 1)
            } catch (_: Throwable) {
                // Gracefully ignore audio hardware quirks
            }
        }, 450L, TimeUnit.MILLISECONDS)
    }

    fun onForeground() {
        isForeground = true
        if (_musicEnabled.value) {
            audioExecutor.schedule({ startBgmOnWorker() }, 550L, TimeUnit.MILLISECONDS)
        }
    }

    fun onBackground() {
        isForeground = false
        audioExecutor.execute { pauseBgmOnWorker() }
    }

    fun setMusicEnabled(enabled: Boolean) {
        _musicEnabled.value = enabled
        appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()
            ?.putBoolean(KEY_MUSIC, enabled)
            ?.apply()
        audioExecutor.execute {
            if (enabled && isForeground) {
                startBgmOnWorker()
            } else {
                pauseBgmOnWorker()
            }
        }
    }

    fun setSfxEnabled(enabled: Boolean) {
        _sfxEnabled.value = enabled
        appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()
            ?.putBoolean(KEY_SFX, enabled)
            ?.apply()
        if (enabled) {
            playTap()
        }
    }

    fun setDarkModeOverride(override: Boolean?) {
        _darkModeOverride.value = override
        val raw = when (override) {
            true -> 1
            false -> 0
            null -> -1
        }
        appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()
            ?.putInt(KEY_DARK_MODE, raw)
            ?.apply()
        playTap()
    }

    private fun startBgmOnWorker() {
        if (!isForeground || !_musicEnabled.value) return
        val ctx = audioContext ?: appContext ?: return
        try {
            val mp = mediaPlayer ?: run {
                val afd = ctx.resources.openRawResourceFd(R.raw.bgm_buhay_pinoy) ?: return
                val created = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    MediaPlayer(ctx)
                } else {
                    MediaPlayer()
                }.apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    afd.use { fd ->
                        setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
                    }
                    isLooping = true
                    setVolume(0.26f, 0.26f)
                    prepare()
                }
                mediaPlayer = created
                created
            }
            if (isForeground && _musicEnabled.value && !mp.isPlaying) {
                mp.start()
            }
        } catch (_: Throwable) {
            // Gracefully ignore audio focus/emulator hardware quirks
        }
    }

    private fun pauseBgmOnWorker() {
        try {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) mp.pause()
            }
        } catch (_: Throwable) {
            // Ignore state transition quirks
        }
    }

    private fun playSound(soundId: Int, volume: Float = 0.72f) {
        if (!_sfxEnabled.value || soundId == 0 || soundId !in loadedSoundIds) return
        audioExecutor.execute {
            try {
                soundPool?.play(soundId, volume, volume, 1, 0, 1.0f)
            } catch (_: Throwable) {
                // Ignore audio hardware quirks
            }
        }
    }

    fun playTap() = playSound(idTap, 0.45f)
    fun playAgeUp() = playSound(idAgeUp, 0.72f)
    fun playCash() = playSound(idCash, 0.75f)
    fun playPositive() = playSound(idPositive, 0.68f)
    fun playNegative() = playSound(idNegative, 0.65f)
    fun playSiren() = playSound(idSiren, 0.78f)
    fun playTrophy() = playSound(idTrophy, 0.82f)
}
