package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import android.telephony.euicc.EuiccManager
import androidx.core.content.ContextCompat
import com.example.model.DetectedSimSlot
import com.example.model.PreferredSimLine
import com.example.model.SimCardType
import com.example.model.SimHardwareStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object KdfSimDetector {

    fun hasPhoneStatePermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    fun scanDeviceSimAndEsim(
        context: Context,
        preferredLine: PreferredSimLine = PreferredSimLine.AUTO_DUAL
    ): SimHardwareStatus {
        val pm = context.packageManager
        val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        val euiccManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            context.getSystemService(Context.EUICC_SERVICE) as? EuiccManager
        } else null

        val hasEuiccFeature = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pm.hasSystemFeature(PackageManager.FEATURE_TELEPHONY_EUICC)
        } else false

        val isEuiccEnabled = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                euiccManager?.isEnabled == true
            } else false
        } catch (_: Exception) {
            false
        }

        val isEsimSupported = isEuiccEnabled || hasEuiccFeature

        val modemCount = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                (telephonyManager?.activeModemCount ?: 1).coerceAtLeast(1)
            } else {
                @Suppress("DEPRECATION")
                (telephonyManager?.phoneCount ?: 1).coerceAtLeast(1)
            }
        } catch (_: Exception) {
            2
        }

        val hasPerm = hasPhoneStatePermission(context)
        val detectedSlots = mutableListOf<DetectedSimSlot>()

        // 1. Query active subscriptions via SubscriptionManager if permission is granted
        if (hasPerm) {
            try {
                val subManager = context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager
                val activeSubs = subManager?.activeSubscriptionInfoList.orEmpty()
                for (sub in activeSubs) {
                    val isEsim = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        sub.isEmbedded
                    } else false
                    val carrier = sub.carrierName?.toString()?.takeIf { it.isNotBlank() } ?: "Operador Móvil"
                    val display = sub.displayName?.toString()?.takeIf { it.isNotBlank() }
                        ?: if (isEsim) "Perfil eSIM Digital" else "SIM Física ${sub.simSlotIndex + 1}"
                    val country = sub.countryIso?.uppercase(Locale.ROOT)?.takeIf { it.isNotBlank() } ?: "MX/INT"
                    val mcc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        sub.mccString ?: ""
                    } else {
                        @Suppress("DEPRECATION")
                        sub.mcc.takeIf { it > 0 }?.toString() ?: ""
                    }
                    val mnc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        sub.mncString ?: ""
                    } else {
                        @Suppress("DEPRECATION")
                        sub.mnc.takeIf { it > 0 }?.toString() ?: ""
                    }
                    val mccMnc = if (mcc.isNotEmpty() || mnc.isNotEmpty()) "$mcc-$mnc" else "Red Activa"

                    detectedSlots.add(
                        DetectedSimSlot(
                            slotIndex = sub.simSlotIndex.coerceAtLeast(0),
                            subscriptionId = sub.subscriptionId,
                            simType = if (isEsim) SimCardType.ESIM_EMBEDDED else SimCardType.PHYSICAL_SIM,
                            displayName = display,
                            carrierName = carrier,
                            countryIso = country,
                            mccMnc = mccMnc,
                            stateDescription = if (isEsim) "Perfil eSIM Activo (eUICC)" else "Tarjeta SIM Física Activa",
                            isReady = true,
                            isEmbeddedEsim = isEsim
                        )
                    )
                }
            } catch (_: Exception) {
                // Fall back to slot state inspection below
            }
        }

        // 2. Also inspect hardware slots via TelephonyManager & EuiccManager so both Physical SIM and eSIM hardware are always visible
        if (detectedSlots.isEmpty()) {
            val baseCarrier = try {
                telephonyManager?.networkOperatorName?.takeIf { it.isNotBlank() }
                    ?: telephonyManager?.simOperatorName?.takeIf { it.isNotBlank() }
                    ?: "Red KDF / Operador"
            } catch (_: Exception) {
                "Red KDF / Operador"
            }

            val baseCountry = try {
                telephonyManager?.simCountryIso?.uppercase(Locale.ROOT)?.takeIf { it.isNotBlank() }
                    ?: telephonyManager?.networkCountryIso?.uppercase(Locale.ROOT)?.takeIf { it.isNotBlank() }
                    ?: Locale.getDefault().country.ifBlank { "MX" }
            } catch (_: Exception) {
                "MX"
            }

            // Slot 0: Physical Nano-SIM
            val slot0State = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    telephonyManager?.getSimState(0) ?: TelephonyManager.SIM_STATE_UNKNOWN
                } else {
                    telephonyManager?.simState ?: TelephonyManager.SIM_STATE_UNKNOWN
                }
            } catch (_: Exception) {
                TelephonyManager.SIM_STATE_UNKNOWN
            }

            val slot0Ready = slot0State == TelephonyManager.SIM_STATE_READY
            val slot0Desc = formatSimStateCode(slot0State, isEsim = false)

            detectedSlots.add(
                DetectedSimSlot(
                    slotIndex = 0,
                    subscriptionId = 1,
                    simType = SimCardType.PHYSICAL_SIM,
                    displayName = "Ranura 1 • SIM Normal (Nano-SIM)",
                    carrierName = if (slot0Ready) baseCarrier else "Bandeja SIM Física 1 ($baseCarrier)",
                    countryIso = baseCountry,
                    mccMnc = "Slot Físico #1",
                    stateDescription = slot0Desc,
                    isReady = slot0Ready,
                    isEmbeddedEsim = false
                )
            )

            // Slot 1 / eSIM (eUICC)
            val slot1State = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && modemCount >= 2) {
                    telephonyManager?.getSimState(1) ?: TelephonyManager.SIM_STATE_UNKNOWN
                } else {
                    TelephonyManager.SIM_STATE_UNKNOWN
                }
            } catch (_: Exception) {
                TelephonyManager.SIM_STATE_UNKNOWN
            }

            val esimReady = isEsimSupported || slot1State == TelephonyManager.SIM_STATE_READY
            val esimDesc = when {
                isEuiccEnabled -> "Chip eUICC Activo • Listo para Perfil eSIM"
                hasEuiccFeature -> "Hardware eSIM Detectado en Placa"
                slot1State == TelephonyManager.SIM_STATE_READY -> "Ranura 2 / eSIM Activa"
                else -> "Modo Dual-SIM / eSIM Virtual KDF"
            }

            detectedSlots.add(
                DetectedSimSlot(
                    slotIndex = 1,
                    subscriptionId = 2,
                    simType = SimCardType.ESIM_EMBEDDED,
                    displayName = if (isEsimSupported) "eSIM Embebida (Chip eUICC)" else "Ranura 2 / eSIM Digital",
                    carrierName = if (isEsimSupported) "Módulo eSIM ($baseCarrier)" else "Línea Secundaria / eSIM",
                    countryIso = baseCountry,
                    mccMnc = if (isEsimSupported) "eUICC LPA" else "Slot #2",
                    stateDescription = esimDesc,
                    isReady = esimReady,
                    isEmbeddedEsim = true
                )
            )
        } else {
            // If SubscriptionManager returned only a physical SIM, still include the eSIM hardware status entry so user can see eSIM capability
            val hasEsimEntry = detectedSlots.any { it.isEmbeddedEsim }
            if (!hasEsimEntry) {
                detectedSlots.add(
                    DetectedSimSlot(
                        slotIndex = detectedSlots.size,
                        subscriptionId = 99,
                        simType = SimCardType.ESIM_EMBEDDED,
                        displayName = if (isEsimSupported) "Módulo eSIM Digital (eUICC)" else "Soporte eSIM / Línea Virtual",
                        carrierName = if (isEuiccEnabled) "Chip eUICC Habilitado en Dispositivo" else "Sin perfil eSIM descargado",
                        countryIso = Locale.getDefault().country.ifBlank { "MX" },
                        mccMnc = if (isEsimSupported) "eUICC Nativo" else "Estándar",
                        stateDescription = if (isEuiccEnabled) {
                            "Hardware eSIM compatible y activo"
                        } else if (hasEuiccFeature) {
                            "Chip eUICC presente (Sin perfil activo)"
                        } else {
                            "Este dispositivo usa SIM Física estándar"
                        },
                        isReady = isEsimSupported,
                        isEmbeddedEsim = true
                    )
                )
            }
        }

        val physicalPresent = detectedSlots.any { !it.isEmbeddedEsim && it.isReady }
        val esimPresent = detectedSlots.any { it.isEmbeddedEsim && it.isReady }

        val esimStatusSummary = when {
            isEuiccEnabled && esimPresent -> "eSIM Activa (Chip eUICC Habilitado)"
            isEuiccEnabled -> "Compatible con eSIM (Chip eUICC Detectado)"
            hasEuiccFeature -> "Soporte de Hardware eSIM Detectado"
            else -> "SIM Física Estándar (Sin chip eUICC dedicado)"
        }

        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

        return SimHardwareStatus(
            isEsimHardwareSupported = isEsimSupported,
            esimHardwareFeaturePresent = hasEuiccFeature,
            esimChipStatusText = esimStatusSummary,
            modemSlotCount = modemCount,
            dualSimSupported = modemCount >= 2 || isEsimSupported,
            hasPhoneStatePermission = hasPerm,
            physicalSimPresent = physicalPresent,
            activeEsimProfilePresent = esimPresent,
            detectedSlots = detectedSlots,
            preferredSimLine = preferredLine,
            lastScanTime = timestamp
        )
    }

    fun resolveActiveSimBadgeForCall(status: SimHardwareStatus): String {
        return when (status.preferredSimLine) {
            PreferredSimLine.PHYSICAL_SIM -> {
                val physical = status.detectedSlots.firstOrNull { !it.isEmbeddedEsim }
                "SIM 1 Física (${physical?.carrierName ?: "Nano-SIM"})"
            }
            PreferredSimLine.ESIM_DIGITAL -> {
                val esim = status.detectedSlots.firstOrNull { it.isEmbeddedEsim }
                "eSIM Digital (${esim?.carrierName ?: "eUICC"})"
            }
            PreferredSimLine.PHYSICAL_SIM_2 -> {
                "SIM 2 Secundaria"
            }
            PreferredSimLine.AUTO_DUAL -> {
                when {
                    status.activeEsimProfilePresent && status.physicalSimPresent -> "Dual: SIM Física + eSIM"
                    status.activeEsimProfilePresent -> "eSIM Digital (eUICC)"
                    status.physicalSimPresent -> "SIM 1 Física (Nano-SIM)"
                    status.isEsimHardwareSupported -> "SIM Física / eSIM Lista"
                    else -> "SIM 1 Física"
                }
            }
        }
    }

    fun openSystemEsimOrSimSettings(context: Context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val euiccIntent = Intent(EuiccManager.ACTION_MANAGE_EMBEDDED_SUBSCRIPTIONS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (euiccIntent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(euiccIntent)
                    return
                }
            }
        } catch (_: Exception) {}

        try {
            val simSettingsIntent = Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(simSettingsIntent)
        } catch (_: Exception) {
            try {
                val wirelessIntent = Intent(Settings.ACTION_WIRELESS_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(wirelessIntent)
            } catch (_: Exception) {}
        }
    }

    private fun formatSimStateCode(simState: Int, isEsim: Boolean): String {
        val kind = if (isEsim) "eSIM" else "SIM Física"
        return when (simState) {
            TelephonyManager.SIM_STATE_READY -> "$kind Detectada y Lista (SIM_STATE_READY)"
            TelephonyManager.SIM_STATE_ABSENT -> "Bandeja sin $kind insertada"
            TelephonyManager.SIM_STATE_PIN_REQUIRED -> "$kind protegida con PIN"
            TelephonyManager.SIM_STATE_PUK_REQUIRED -> "$kind bloqueada con PUK"
            TelephonyManager.SIM_STATE_NETWORK_LOCKED -> "$kind con bloqueo de operador"
            TelephonyManager.SIM_STATE_NOT_READY -> "$kind inicializando radio..."
            else -> "$kind en espera / línea disponible"
        }
    }
}
