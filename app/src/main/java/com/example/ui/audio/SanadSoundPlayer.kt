package com.example.ui.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.media.ToneGenerator
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.R
import java.util.Locale

class SanadSoundPlayer(context: Context) {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private var tapSoundId: Int = 0
    private var successSoundId: Int = 0
    private var tapLoaded = false
    private var successLoaded = false
    private var ttsReady = false
    private var arabicTtsSupported = false

    @Volatile
    var enabled: Boolean = true

    private val mediaAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(mediaAttributes)
        .build()
        .apply {
            setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) {
                    if (sampleId == tapSoundId) tapLoaded = true
                    if (sampleId == successSoundId) successLoaded = true
                }
            }
            tapSoundId = load(appContext, R.raw.sfx_tap, 1)
            successSoundId = load(appContext, R.raw.sfx_success, 1)
        }

    private var textToSpeech: TextToSpeech? = null

    init {
        boostMediaVolumeIfLow()
        textToSpeech = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val tts = textToSpeech ?: return@TextToSpeech
                tts.setAudioAttributes(mediaAttributes)

                val candidates = listOf(
                    Locale.forLanguageTag("ar-EG"),
                    Locale.forLanguageTag("ar-SA"),
                    Locale.forLanguageTag("ar")
                )
                var chosenSupported = false
                for (locale in candidates) {
                    val result = tts.setLanguage(locale)
                    if (result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        chosenSupported = true
                        break
                    }
                }

                val selectedMaleVoice = selectBestArabicMaleVoice(tts.voices)
                if (selectedMaleVoice != null) {
                    tts.voice = selectedMaleVoice
                    tts.setPitch(0.88f)
                } else {
                    tts.setPitch(0.74f)
                }

                tts.setSpeechRate(0.96f)
                arabicTtsSupported = chosenSupported || selectedMaleVoice != null
                ttsReady = true
            }
        }
    }

    private fun boostMediaVolumeIfLow() {
        try {
            val am = audioManager ?: return
            val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val currentVol = am.getStreamVolume(AudioManager.STREAM_MUSIC)
            if (maxVol > 0 && currentVol < maxVol) {
                am.setStreamVolume(AudioManager.STREAM_MUSIC, maxVol, 0)
            }
        } catch (_: Exception) {
        }
    }

    private fun buildTtsParams(): Bundle = Bundle().apply {
        putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC)
    }

    private fun selectBestArabicMaleVoice(voices: Set<Voice>?): Voice? {
        if (voices.isNullOrEmpty()) return null
        val arabicVoices = voices.filter { voice ->
            voice.locale.language.equals("ar", ignoreCase = true)
        }
        if (arabicVoices.isEmpty()) return null

        fun isExplicitMale(voice: Voice): Boolean {
            val name = voice.name.lowercase(Locale.ROOT)
            val features = voice.features.joinToString(" ").lowercase(Locale.ROOT)
            if (name.contains("female") || features.contains("female")) return false
            return name.contains("male") ||
                features.contains("male") ||
                name.contains("-ard-") ||
                name.contains("-arc-") ||
                name.contains("-arm-") ||
                name.contains("tarik") ||
                name.contains("maged")
        }

        val maleVoices = arabicVoices.filter(::isExplicitMale)
        if (maleVoices.isNotEmpty()) {
            return maleVoices.firstOrNull { !it.isNetworkConnectionRequired }
                ?: maleVoices.first()
        }

        return null
    }

    fun speak(label: String) {
        if (!enabled) return
        boostMediaVolumeIfLow()
        val cleanText = label.trim()
        if (cleanText.isEmpty()) {
            playTap()
            return
        }
        val tts = textToSpeech
        if (ttsReady && tts != null && arabicTtsSupported) {
            tts.speak(
                cleanText,
                TextToSpeech.QUEUE_FLUSH,
                buildTtsParams(),
                "sanad_${System.currentTimeMillis()}"
            )
        } else {
            if (ttsReady && tts != null) {
                tts.speak(
                    cleanText,
                    TextToSpeech.QUEUE_FLUSH,
                    buildTtsParams(),
                    "sanad_${System.currentTimeMillis()}"
                )
            }
            playTap()
        }
    }

    fun playTap() {
        if (!enabled) return
        boostMediaVolumeIfLow()
        if (tapLoaded && tapSoundId != 0) {
            soundPool.play(tapSoundId, 1.0f, 1.0f, 1, 0, 1.0f)
        } else {
            playFallbackTone(ToneGenerator.TONE_PROP_BEEP, 45)
        }
    }

    fun playSuccess(spokenMessage: String? = null) {
        if (!enabled) return
        boostMediaVolumeIfLow()
        if (successLoaded && successSoundId != 0) {
            soundPool.play(successSoundId, 1.0f, 1.0f, 1, 0, 1.0f)
        } else {
            playFallbackTone(ToneGenerator.TONE_PROP_ACK, 140)
        }
        if (!spokenMessage.isNullOrBlank() && ttsReady && arabicTtsSupported) {
            textToSpeech?.speak(
                spokenMessage,
                TextToSpeech.QUEUE_ADD,
                buildTtsParams(),
                "sanad_success_${System.currentTimeMillis()}"
            )
        }
    }

    private fun playFallbackTone(tone: Int, durationMs: Int) {
        try {
            val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
            tg.startTone(tone, durationMs)
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            textToSpeech?.stop()
            textToSpeech?.shutdown()
        } catch (_: Exception) {
        }
        textToSpeech = null
        soundPool.release()
    }
}

val LocalSanadSound = staticCompositionLocalOf<SanadSoundPlayer?> { null }
