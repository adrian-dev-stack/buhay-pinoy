package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object PinoyAudioManager {
    private const val PREFS_NAME = "buhay_pinoy_audio_prefs"
    private const val KEY_MUSIC = "music_enabled"
    private const val KEY_SFX = "sfx_enabled"
    private const val KEY_DARK_MODE = "dark_mode_pref" // -1 = system, 0 = light, 1 = dark

    private var appContext: Context? = null
    private var mediaPlayer: MediaPlayer? = null
    private var soundPool: SoundPool? = null
    private var isForeground: Boolean = false

    private var idTap: Int = 0
    private var idAgeUp: Int = 0
    private var idCash: Int = 0
    private var idPositive: Int = 0
    private var idNegative: Int = 0
    private var idSiren: Int = 0
    private var idTrophy: Int = 0

    private val _musicEnabled = MutableStateFlow(true)
    val musicEnabled: StateFlow<Boolean> = _musicEnabled.asStateFlow()

    private val _sfxEnabled = MutableStateFlow(true)
    val sfxEnabled: StateFlow<Boolean> = _sfxEnabled.asStateFlow()

    private val _darkModeOverride = MutableStateFlow<Boolean?>(null)
    val darkModeOverride: StateFlow<Boolean?> = _darkModeOverride.asStateFlow()

    @Synchronized
    fun init(context: Context) {
        if (appContext != null) return
        val ctx = context.applicationContext
        appContext = ctx

        val prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _musicEnabled.value = prefs.getBoolean(KEY_MUSIC, true)
        _sfxEnabled.value = prefs.getBoolean(KEY_SFX, true)
        _darkModeOverride.value = when (prefs.getInt(KEY_DARK_MODE, -1)) {
            1 -> true
            0 -> false
            else -> null
        }

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(attrs)
            .build()
            .also { pool ->
                idTap = pool.load(ctx, R.raw.sfx_tap, 1)
                idAgeUp = pool.load(ctx, R.raw.sfx_age_up, 1)
                idCash = pool.load(ctx, R.raw.sfx_cash, 1)
                idPositive = pool.load(ctx, R.raw.sfx_positive, 1)
                idNegative = pool.load(ctx, R.raw.sfx_negative, 1)
                idSiren = pool.load(ctx, R.raw.sfx_siren, 1)
                idTrophy = pool.load(ctx, R.raw.sfx_trophy, 1)
            }
    }

    @Synchronized
    fun onForeground() {
        isForeground = true
        if (_musicEnabled.value) {
            startBgmLocked()
        }
    }

    @Synchronized
    fun onBackground() {
        isForeground = false
        pauseBgmLocked()
    }

    @Synchronized
    fun setMusicEnabled(enabled: Boolean) {
        _musicEnabled.value = enabled
        appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()
            ?.putBoolean(KEY_MUSIC, enabled)
            ?.apply()
        if (enabled && isForeground) {
            startBgmLocked()
        } else {
            pauseBgmLocked()
        }
    }

    @Synchronized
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

    @Synchronized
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

    private fun startBgmLocked() {
        val ctx = appContext ?: return
        try {
            val mp = mediaPlayer ?: MediaPlayer.create(ctx, R.raw.bgm_buhay_pinoy)?.apply {
                isLooping = true
                setVolume(0.26f, 0.26f)
            }.also { mediaPlayer = it }
            if (mp != null && !mp.isPlaying) {
                mp.start()
            }
        } catch (_: Throwable) {
            // Gracefully ignore audio focus/emulator hardware quirks
        }
    }

    private fun pauseBgmLocked() {
        try {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) mp.pause()
            }
        } catch (_: Throwable) {
            // Ignore state transition quirks
        }
    }

    private fun playSound(soundId: Int, volume: Float = 0.72f) {
        if (!_sfxEnabled.value || soundId == 0) return
        try {
            soundPool?.play(soundId, volume, volume, 1, 0, 1.0f)
        } catch (_: Throwable) {
            // Ignore audio hardware quirks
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
