package com.example.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

object KdfSoundManager {
    private const val TAG = "KdfSoundManager"
    private var appContext: Context? = null
    private var toneGenerator: ToneGenerator? = null
    private var mediaPlayer: MediaPlayer? = null
    private var activeSystemRingtone: Ringtone? = null
    private var ringingJob: Job? = null

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 85)
        } catch (e: Exception) {
            Log.w(TAG, "ToneGenerator init exception: ${e.message}")
        }
    }

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    /**
     * Encodes a custom user ringtone (MP3/WAV/OGG/System) as "custom|<label>|<uri>"
     */
    fun encodeCustomRingtone(label: String, uri: Uri): String {
        val cleanLabel = label.replace("|", " ").trim().ifBlank { "Mi Tono Personalizado" }
        return "custom|$cleanLabel|$uri"
    }

    fun formatRingtoneDisplayName(ringtoneValue: String): String {
        if (ringtoneValue.startsWith("custom|")) {
            val parts = ringtoneValue.split("|", limit = 3)
            if (parts.size >= 2 && parts[1].isNotBlank()) {
                return "🎵 ${parts[1]}"
            }
        }
        if (ringtoneValue.startsWith("content://") || ringtoneValue.startsWith("file://")) {
            return "🎵 Tono Personalizado"
        }
        return ringtoneValue
    }

    fun extractCustomUri(ringtoneValue: String): Uri? {
        return try {
            when {
                ringtoneValue.startsWith("custom|") -> {
                    val parts = ringtoneValue.split("|", limit = 3)
                    if (parts.size == 3) Uri.parse(parts[2]) else null
                }
                ringtoneValue.startsWith("content://") || ringtoneValue.startsWith("file://") -> {
                    Uri.parse(ringtoneValue)
                }
                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }

    fun resolveAudioTitle(context: Context, uri: Uri): String {
        try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = cursor.getString(idx)
                        if (!name.isNullOrBlank()) {
                            return name.substringBeforeLast(".")
                        }
                    }
                }
            }
        } catch (_: Exception) {}

        try {
            val rt = RingtoneManager.getRingtone(context, uri)
            val title = rt?.getTitle(context)
            if (!title.isNullOrBlank()) return title
        } catch (_: Exception) {}

        return uri.lastPathSegment?.substringAfterLast("/")?.substringBeforeLast(".") ?: "Tono del Usuario"
    }

    private fun getGenerator(): ToneGenerator? {
        if (toneGenerator == null) {
            try {
                toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 85)
            } catch (e: Exception) {
                Log.w(TAG, "Recreating ToneGenerator failed: ${e.message}")
            }
        }
        return toneGenerator
    }

    private fun playCustomUri(uri: Uri, looping: Boolean): Boolean {
        val ctx = appContext ?: return false
        return try {
            stopCustomPlayback()
            val mp = MediaPlayer()
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            mp.setDataSource(ctx, uri)
            mp.isLooping = looping
            mp.prepare()
            mp.start()
            mediaPlayer = mp
            true
        } catch (e: Exception) {
            Log.w(TAG, "MediaPlayer fallback to RingtoneManager: ${e.message}")
            try {
                val rt = RingtoneManager.getRingtone(ctx, uri)
                if (rt != null) {
                    rt.play()
                    activeSystemRingtone = rt
                    true
                } else {
                    false
                }
            } catch (ex: Exception) {
                Log.w(TAG, "Custom ringtone playback failed: ${ex.message}")
                false
            }
        }
    }

    private fun stopCustomPlayback() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (_: Exception) {}
        mediaPlayer = null

        try {
            activeSystemRingtone?.stop()
        } catch (_: Exception) {}
        activeSystemRingtone = null
    }

    fun playPreview(ringtoneName: String, scope: CoroutineScope): Job {
        stopRinging()
        return scope.launch(Dispatchers.Default) {
            val customUri = extractCustomUri(ringtoneName)
            if (customUri != null && playCustomUri(customUri, looping = false)) {
                delay(5500)
                stopCustomPlayback()
            } else {
                playPatternOnce(ringtoneName)
            }
        }
    }

    fun startRinging(ringtoneName: String, scope: CoroutineScope): Job {
        stopRinging()
        val job = scope.launch(Dispatchers.Default) {
            try {
                val customUri = extractCustomUri(ringtoneName)
                if (customUri != null && playCustomUri(customUri, looping = true)) {
                    while (isActive) {
                        delay(500)
                    }
                } else {
                    while (isActive) {
                        playPatternOnce(ringtoneName)
                        delay(1200) // Pause between ring cycles
                    }
                }
            } catch (e: Exception) {
                Log.d(TAG, "Ringing cancelled or error: ${e.message}")
            } finally {
                stopCustomPlayback()
            }
        }
        ringingJob = job
        return job
    }

    fun stopRinging() {
        ringingJob?.cancel()
        ringingJob = null
        stopCustomPlayback()
        try {
            toneGenerator?.stopTone()
        } catch (e: Exception) {
            // Ignore
        }
    }

    private suspend fun playPatternOnce(ringtoneName: String) {
        val tg = getGenerator() ?: return
        try {
            when (ringtoneName) {
                "Oro Imperial KDF" -> {
                    // Luxurious golden cadence: Rich chord sequence
                    tg.startTone(ToneGenerator.TONE_DTMF_A, 220)
                    delay(250)
                    tg.startTone(ToneGenerator.TONE_DTMF_B, 220)
                    delay(250)
                    tg.startTone(ToneGenerator.TONE_DTMF_C, 220)
                    delay(250)
                    tg.startTone(ToneGenerator.TONE_DTMF_D, 400)
                    delay(450)
                }
                "Plata Diamantina" -> {
                    // Crisp sparkling high chimes
                    tg.startTone(ToneGenerator.TONE_DTMF_9, 160)
                    delay(180)
                    tg.startTone(ToneGenerator.TONE_DTMF_6, 160)
                    delay(180)
                    tg.startTone(ToneGenerator.TONE_DTMF_3, 300)
                    delay(350)
                }
                "Satélite Cuántico A&O" -> {
                    // Futuristic pulsed quantum telemetry tones
                    repeat(3) {
                        tg.startTone(ToneGenerator.TONE_PROP_PROMPT, 100)
                        delay(140)
                    }
                    delay(180)
                    tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 350)
                    delay(400)
                }
                "Sinfonía Clásica Telecom" -> {
                    // Classic European Telecom Dual-Tone
                    tg.startTone(ToneGenerator.TONE_SUP_RINGTONE, 800)
                    delay(850)
                    tg.startTone(ToneGenerator.TONE_SUP_RINGTONE, 600)
                    delay(650)
                }
                "Alerta Encriptada KDF" -> {
                    // Tactical fast bursts
                    repeat(4) {
                        tg.startTone(ToneGenerator.TONE_CDMA_NETWORK_USA_RINGBACK, 120)
                        delay(150)
                    }
                }
                "Campana Suave de Zafiro" -> {
                    // Gentle melodic chime
                    tg.startTone(ToneGenerator.TONE_DTMF_1, 260)
                    delay(290)
                    tg.startTone(ToneGenerator.TONE_DTMF_5, 380)
                    delay(420)
                }
                "Frecuencia Resonante 432Hz" -> {
                    tg.startTone(ToneGenerator.TONE_DTMF_2, 320)
                    delay(350)
                    tg.startTone(ToneGenerator.TONE_DTMF_4, 320)
                    delay(350)
                    tg.startTone(ToneGenerator.TONE_DTMF_8, 500)
                    delay(550)
                }
                "Pulso DSP Cuántico" -> {
                    tg.startTone(ToneGenerator.TONE_PROP_ACK, 120)
                    delay(150)
                    tg.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
                    delay(150)
                    tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 280)
                    delay(320)
                }
                "Arpegio de Cristal Imperial" -> {
                    tg.startTone(ToneGenerator.TONE_DTMF_3, 140)
                    delay(160)
                    tg.startTone(ToneGenerator.TONE_DTMF_6, 140)
                    delay(160)
                    tg.startTone(ToneGenerator.TONE_DTMF_9, 140)
                    delay(160)
                    tg.startTone(ToneGenerator.TONE_DTMF_C, 350)
                    delay(400)
                }
                "Campanas de San Petersburgo" -> {
                    tg.startTone(ToneGenerator.TONE_DTMF_7, 300)
                    delay(350)
                    tg.startTone(ToneGenerator.TONE_DTMF_4, 300)
                    delay(350)
                    tg.startTone(ToneGenerator.TONE_DTMF_1, 550)
                    delay(600)
                }
                "Onda de Radio Espectral" -> {
                    repeat(2) {
                        tg.startTone(ToneGenerator.TONE_CDMA_ALERT_NETWORK_LITE, 180)
                        delay(220)
                    }
                    tg.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 350)
                    delay(400)
                }
                "Titán de Platino" -> {
                    tg.startTone(ToneGenerator.TONE_DTMF_B, 250)
                    delay(280)
                    tg.startTone(ToneGenerator.TONE_DTMF_8, 250)
                    delay(280)
                    tg.startTone(ToneGenerator.TONE_DTMF_5, 450)
                    delay(500)
                }
                "Melodía de Seda y Oro" -> {
                    tg.startTone(ToneGenerator.TONE_DTMF_A, 200)
                    delay(230)
                    tg.startTone(ToneGenerator.TONE_DTMF_3, 200)
                    delay(230)
                    tg.startTone(ToneGenerator.TONE_DTMF_6, 320)
                    delay(360)
                }
                "Campanilla Zen Minimalista" -> {
                    tg.startTone(ToneGenerator.TONE_DTMF_5, 400)
                    delay(600)
                }
                "Señal Criptográfica Alfa" -> {
                    tg.startTone(ToneGenerator.TONE_CDMA_KEYPAD_VOLUME_KEY_LITE, 90)
                    delay(120)
                    tg.startTone(ToneGenerator.TONE_CDMA_KEYPAD_VOLUME_KEY_LITE, 90)
                    delay(120)
                    tg.startTone(ToneGenerator.TONE_CDMA_NETWORK_USA_RINGBACK, 300)
                    delay(350)
                }
                "Eco Cósmico KDF" -> {
                    tg.startTone(ToneGenerator.TONE_PROP_PROMPT, 150)
                    delay(200)
                    tg.startTone(ToneGenerator.TONE_PROP_PROMPT, 120)
                    delay(180)
                    tg.startTone(ToneGenerator.TONE_DTMF_D, 400)
                    delay(450)
                }
                "Timbre Vintage de Cobre" -> {
                    repeat(2) {
                        tg.startTone(ToneGenerator.TONE_SUP_DIAL, 250)
                        delay(100)
                        tg.startTone(ToneGenerator.TONE_SUP_DIAL, 250)
                        delay(500)
                    }
                }
                "Chime Ejecutivo VIP" -> {
                    tg.startTone(ToneGenerator.TONE_DTMF_1, 150)
                    delay(180)
                    tg.startTone(ToneGenerator.TONE_DTMF_5, 150)
                    delay(180)
                    tg.startTone(ToneGenerator.TONE_DTMF_9, 350)
                    delay(400)
                }
                "Vórtice Electrónico 5G" -> {
                    tg.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 100)
                    delay(120)
                    tg.startTone(ToneGenerator.TONE_CDMA_MED_PBX_L, 100)
                    delay(120)
                    tg.startTone(ToneGenerator.TONE_CDMA_LOW_L, 250)
                    delay(300)
                }
                "Armonía Celeste" -> {
                    tg.startTone(ToneGenerator.TONE_DTMF_8, 220)
                    delay(250)
                    tg.startTone(ToneGenerator.TONE_DTMF_0, 220)
                    delay(250)
                    tg.startTone(ToneGenerator.TONE_DTMF_A, 450)
                    delay(500)
                }
                "Pulso Táctico Militar" -> {
                    repeat(3) {
                        tg.startTone(ToneGenerator.TONE_PROP_NACK, 120)
                        delay(150)
                    }
                }
                "Sinfonía Marconi 1901" -> {
                    // Morse-style sequence: dot-dot-dash
                    tg.startTone(ToneGenerator.TONE_DTMF_4, 100)
                    delay(140)
                    tg.startTone(ToneGenerator.TONE_DTMF_4, 100)
                    delay(140)
                    tg.startTone(ToneGenerator.TONE_DTMF_4, 320)
                    delay(380)
                }
                "Brisa Nocturna Platino" -> {
                    tg.startTone(ToneGenerator.TONE_DTMF_2, 280)
                    delay(320)
                    tg.startTone(ToneGenerator.TONE_DTMF_6, 420)
                    delay(480)
                }
                "Sonata de Oro Fino" -> {
                    tg.startTone(ToneGenerator.TONE_DTMF_A, 160)
                    delay(180)
                    tg.startTone(ToneGenerator.TONE_DTMF_B, 160)
                    delay(180)
                    tg.startTone(ToneGenerator.TONE_DTMF_C, 160)
                    delay(180)
                    tg.startTone(ToneGenerator.TONE_DTMF_0, 380)
                    delay(420)
                }
                "Alarma Cifrada Nivel 5" -> {
                    tg.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 350)
                    delay(400)
                    tg.startTone(ToneGenerator.TONE_CDMA_ALERT_NETWORK_LITE, 250)
                    delay(300)
                }
                "Campana de Catedral Imperial" -> {
                    tg.startTone(ToneGenerator.TONE_DTMF_7, 450)
                    delay(500)
                    tg.startTone(ToneGenerator.TONE_DTMF_3, 600)
                    delay(650)
                }
                "Onda Cuántica Subespacial" -> {
                    tg.startTone(ToneGenerator.TONE_PROP_PROMPT, 130)
                    delay(160)
                    tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 130)
                    delay(160)
                    tg.startTone(ToneGenerator.TONE_DTMF_D, 400)
                    delay(450)
                }
                "Chime de Salón Aristocrático" -> {
                    tg.startTone(ToneGenerator.TONE_DTMF_1, 200)
                    delay(230)
                    tg.startTone(ToneGenerator.TONE_DTMF_4, 200)
                    delay(230)
                    tg.startTone(ToneGenerator.TONE_DTMF_7, 400)
                    delay(450)
                }
                "Beep Radar de Alta Precisión" -> {
                    repeat(2) {
                        tg.startTone(ToneGenerator.TONE_PROP_BEEP, 100)
                        delay(120)
                        tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 160)
                        delay(250)
                    }
                }
                "Himno KDF Alpha & Omega" -> {
                    tg.startTone(ToneGenerator.TONE_DTMF_A, 250)
                    delay(280)
                    tg.startTone(ToneGenerator.TONE_DTMF_D, 250)
                    delay(280)
                    tg.startTone(ToneGenerator.TONE_DTMF_C, 250)
                    delay(280)
                    tg.startTone(ToneGenerator.TONE_DTMF_B, 500)
                    delay(550)
                }
                else -> {
                    tg.startTone(ToneGenerator.TONE_SUP_RINGTONE, 800)
                    delay(850)
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "playPattern error: ${e.message}")
        }
    }
}
