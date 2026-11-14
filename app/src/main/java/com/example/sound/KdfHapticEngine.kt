package com.example.sound

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import com.example.model.HapticPatternMode

/**
 * Motor de Retroalimentación Háptica Heráldica KDF A&O.
 * Ejecuta patrones táctiles inspirados en escapes de alta relojería suiza
 * al marcar dígitos, establecer enlaces VoWiFi, recibir llamadas o rotar claves.
 */
object KdfHapticEngine {
    private const val TAG = "KdfHapticEngine"

    @Volatile
    var currentMode: HapticPatternMode = HapticPatternMode.HERALDIC_ROYAL

    private fun getVibrator(context: Context): Vibrator? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (e: Exception) {
            Log.w(TAG, "Vibrator unavailable: ${e.message}")
            null
        }
    }

    fun pulseDigitKey(context: Context) {
        if (currentMode == HapticPatternMode.SILENT) return
        val vibrator = getVibrator(context) ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = when (currentMode) {
                    HapticPatternMode.HERALDIC_ROYAL ->
                        VibrationEffect.createWaveform(longArrayOf(0, 14, 24, 22), intArrayOf(0, 140, 0, 210), -1)
                    HapticPatternMode.TACTICAL_CRISP ->
                        VibrationEffect.createOneShot(16, 180)
                    HapticPatternMode.SILENT -> return
                }
                vibrator.vibrate(effect)
            }
        } catch (e: Exception) {
            Log.d(TAG, "Haptic digit pulse ignored: ${e.message}")
        }
    }

    fun pulseCallConnected(context: Context) {
        if (currentMode == HapticPatternMode.SILENT) return
        val vibrator = getVibrator(context) ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // Triple cadencia heráldica de enlace seguro establecido
                val timings = longArrayOf(0, 30, 45, 30, 55, 70)
                val amplitudes = intArrayOf(0, 150, 0, 180, 0, 255)
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            }
        } catch (e: Exception) {
            Log.d(TAG, "Haptic call connect ignored: ${e.message}")
        }
    }

    fun pulseIncomingAlert(context: Context) {
        if (currentMode == HapticPatternMode.SILENT) return
        val vibrator = getVibrator(context) ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val timings = longArrayOf(0, 80, 70, 80, 120, 160)
                val amplitudes = intArrayOf(0, 200, 0, 200, 0, 255)
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            }
        } catch (e: Exception) {
            Log.d(TAG, "Haptic incoming alert ignored: ${e.message}")
        }
    }

    fun pulseCipherRotation(context: Context) {
        if (currentMode == HapticPatternMode.SILENT) return
        val vibrator = getVibrator(context) ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val timings = longArrayOf(0, 25, 35, 25, 35, 25, 50, 110)
                val amplitudes = intArrayOf(0, 120, 0, 160, 0, 200, 0, 255)
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            }
        } catch (e: Exception) {
            Log.d(TAG, "Haptic cipher rotation ignored: ${e.message}")
        }
    }
}
