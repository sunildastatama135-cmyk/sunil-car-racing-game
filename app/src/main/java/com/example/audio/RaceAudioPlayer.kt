package com.example.audio

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RaceAudioPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile
    private var enabled: Boolean = true
    private var toneGenerator: ToneGenerator? = null

    private fun ensureTone(): ToneGenerator? {
        if (toneGenerator == null) {
            toneGenerator = runCatching {
                ToneGenerator(AudioManager.STREAM_MUSIC, 65)
            }.getOrNull()
        }
        return toneGenerator
    }

    fun setEnabled(isEnabled: Boolean) {
        enabled = isEnabled
    }

    fun playCountdownTick() {
        if (!enabled) return
        scope.launch {
            runCatching { ensureTone()?.startTone(ToneGenerator.TONE_PROP_BEEP, 110) }
        }
    }

    fun playGo() {
        if (!enabled) return
        scope.launch {
            runCatching { ensureTone()?.startTone(ToneGenerator.TONE_PROP_BEEP2, 260) }
        }
    }

    fun playNitro() {
        if (!enabled) return
        scope.launch {
            runCatching { ensureTone()?.startTone(ToneGenerator.TONE_SUP_PIP, 180) }
        }
    }

    fun playBoostPad() {
        if (!enabled) return
        scope.launch {
            runCatching { ensureTone()?.startTone(ToneGenerator.TONE_PROP_ACK, 130) }
        }
    }

    fun playCoinPickup() {
        if (!enabled) return
        scope.launch {
            runCatching { ensureTone()?.startTone(ToneGenerator.TONE_DTMF_D, 65) }
        }
    }

    fun playBump() {
        if (!enabled) return
        scope.launch {
            runCatching { ensureTone()?.startTone(ToneGenerator.TONE_PROP_NACK, 110) }
        }
    }

    fun playVictory() {
        if (!enabled) return
        scope.launch {
            runCatching {
                val tg = ensureTone() ?: return@runCatching
                tg.startTone(ToneGenerator.TONE_DTMF_1, 110)
                delay(125)
                tg.startTone(ToneGenerator.TONE_DTMF_5, 110)
                delay(125)
                tg.startTone(ToneGenerator.TONE_DTMF_9, 130)
                delay(150)
                tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 320)
            }
        }
    }

    fun playFinish() {
        if (!enabled) return
        scope.launch {
            runCatching {
                val tg = ensureTone() ?: return@runCatching
                tg.startTone(ToneGenerator.TONE_PROP_ACK, 200)
                delay(220)
                tg.startTone(ToneGenerator.TONE_PROP_BEEP, 180)
            }
        }
    }

    fun release() {
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }
}
