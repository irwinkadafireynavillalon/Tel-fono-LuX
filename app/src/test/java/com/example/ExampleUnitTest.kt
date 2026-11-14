package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.security.KdfAesCrypto
import com.example.model.AppThemeMode
import com.example.model.AutoRecordRule
import com.example.model.RecordingAudioFormat
import com.example.model.WifiCallingMode
import com.example.viewmodel.PhoneViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleUnitTest {

    private fun getApp(): Application = ApplicationProvider.getApplicationContext()

    @Test
    fun testAes256EncryptionAndDecryption() {
        val originalNote = "Protocolo de cifrado ZRTP forzado a 48kHz. Conmutador satelital activo."
        val cipherText = KdfAesCrypto.encrypt(originalNote)
        assertNotEquals(originalNote, cipherText)

        val decrypted = KdfAesCrypto.decrypt(cipherText)
        assertEquals(originalNote, decrypted)
    }

    @Test
    fun testDialerInputAndBackspace() {
        val viewModel = PhoneViewModel(getApp())
        viewModel.onAppendDigit("6")
        viewModel.onAppendDigit("8")
        viewModel.onAppendDigit("9")
        assertEquals("689", viewModel.uiState.value.dialerInput)

        viewModel.onBackspace()
        assertEquals("68", viewModel.uiState.value.dialerInput)

        viewModel.onClearDialer()
        assertEquals("", viewModel.uiState.value.dialerInput)
    }

    @Test
    fun testStartCallAndRecording() {
        val viewModel = PhoneViewModel(getApp())
        viewModel.startCall("+34689123456", "Lord Alejandro de Silva")

        val activeCall = viewModel.uiState.value.activeCall
        assertTrue(activeCall.isInCall)
        assertEquals("+34689123456", activeCall.number)
        assertEquals("Lord Alejandro de Silva", activeCall.contactName)

        // Toggle recording
        assertFalse(activeCall.isRecording)
        viewModel.toggleCallRecording()
        assertTrue(viewModel.uiState.value.activeCall.isRecording)

        // End call
        viewModel.endCall()
        assertFalse(viewModel.uiState.value.activeCall.isInCall)
    }

    @Test
    fun testNpuPowerSaveToggle() {
        val viewModel = PhoneViewModel(getApp())
        assertFalse(viewModel.uiState.value.telemetry.isNpuPowerSaveMode)

        viewModel.setNpuPowerSaveMode(true)
        assertTrue(viewModel.uiState.value.telemetry.isNpuPowerSaveMode)
        assertEquals(1.15, viewModel.uiState.value.telemetry.npuPowerConsumptionWatts, 0.01)

        viewModel.setNpuPowerSaveMode(false)
        assertFalse(viewModel.uiState.value.telemetry.isNpuPowerSaveMode)
        assertEquals(3.20, viewModel.uiState.value.telemetry.npuPowerConsumptionWatts, 0.01)
    }

    @Test
    fun testWifiCallingToggles() {
        val viewModel = PhoneViewModel(getApp())
        assertTrue(viewModel.uiState.value.isWifiCallingEnabled)

        viewModel.setWifiCallingMode(WifiCallingMode.CELLULAR_PREFERRED)
        assertEquals(WifiCallingMode.CELLULAR_PREFERRED, viewModel.uiState.value.wifiCallingMode)

        viewModel.setWifiCallingEnabled(false)
        assertFalse(viewModel.uiState.value.isWifiCallingEnabled)
    }

    @Test
    fun testRecordingSettings() {
        val viewModel = PhoneViewModel(getApp())
        viewModel.setAutoRecordRule(AutoRecordRule.ALL_CALLS)
        assertEquals(AutoRecordRule.ALL_CALLS, viewModel.uiState.value.autoRecordRule)

        viewModel.setRecordingFormat(RecordingAudioFormat.OPUS)
        assertEquals(RecordingAudioFormat.OPUS, viewModel.uiState.value.recordingFormat)
    }

    @Test
    fun testThemeModeSwitching() {
        val viewModel = PhoneViewModel(getApp())
        assertEquals(AppThemeMode.DARK, viewModel.uiState.value.appThemeMode)

        viewModel.setAppThemeMode(AppThemeMode.LIGHT)
        assertEquals(AppThemeMode.LIGHT, viewModel.uiState.value.appThemeMode)

        viewModel.setAppThemeMode(AppThemeMode.DARK)
        assertEquals(AppThemeMode.DARK, viewModel.uiState.value.appThemeMode)
    }

    @Test
    fun testMotorolaHiddenCodesStrictFiltering() {
        val motorolaCodes = com.example.model.HiddenCodesCatalog.getFilteredCodes(com.example.model.DeviceBrand.MOTOROLA)

        // Universal code like *#06# (IMEI) MUST be present
        val hasImeiCode = motorolaCodes.any { it.code == "*#06#" }
        assertTrue("Universal IMEI code *#06# must be present on Motorola", hasImeiCode)

        // Motorola exclusive code *#*#2486#*#* (CQA) MUST be present
        val hasMotoCqa = motorolaCodes.any { it.code == "*#*#2486#*#*" }
        assertTrue("Motorola exclusive code *#*#2486#*#* must be present", hasMotoCqa)

        // CRITICAL REQUIREMENT: Samsung proprietary code *#*#9090#*#* MUST NOT be present on Motorola
        val hasSamsungCode = motorolaCodes.any { it.code == "*#*#9090#*#*" }
        assertFalse("Samsung ServiceMode *#*#9090#*#* must NEVER appear on Motorola", hasSamsungCode)

        val hasSamsungSensor = motorolaCodes.any { it.code == "*#0*#" }
        assertFalse("Samsung *#0*# must NEVER appear on Motorola", hasSamsungSensor)
    }

    @Test
    fun testSamsungHiddenCodesFiltering() {
        val samsungCodes = com.example.model.HiddenCodesCatalog.getFilteredCodes(com.example.model.DeviceBrand.SAMSUNG)

        // Universal code like *#06# (IMEI) MUST be present
        assertTrue(samsungCodes.any { it.code == "*#06#" })

        // Samsung exclusive code *#*#9090#*#* MUST be present
        assertTrue(samsungCodes.any { it.code == "*#*#9090#*#*" })

        // Motorola exclusive code MUST NOT be present on Samsung
        assertFalse(samsungCodes.any { it.code == "*#*#2486#*#*" })
    }

    @Test
    fun testDeveloperModeUnlockingAndHiddenModal() {
        val viewModel = PhoneViewModel(getApp())
        assertFalse(viewModel.uiState.value.isDeveloperModeEnabled)

        // 7 taps to unlock developer mode
        for (i in 1..7) {
            viewModel.onVersionHeaderTapped()
        }
        assertTrue("Modo Desarrollador must be enabled after 7 taps", viewModel.uiState.value.isDeveloperModeEnabled)

        // Open modal
        viewModel.setHiddenCodesModalOpen(true)
        assertTrue(viewModel.uiState.value.isHiddenCodesModalOpen)

        // Load secret code into dialer
        viewModel.loadSecretCodeIntoDialer("*#06#")
        assertEquals("*#06#", viewModel.uiState.value.dialerInput)
        assertFalse(viewModel.uiState.value.isHiddenCodesModalOpen)
    }

    @Test
    fun testAntiTrackingMasterAndAudit() {
        val viewModel = PhoneViewModel(getApp())
        assertTrue(viewModel.uiState.value.antiTrackingState.isAntiTrackingMasterEnabled)

        // Disable master
        viewModel.toggleAntiTrackingMaster(false)
        assertFalse(viewModel.uiState.value.antiTrackingState.isAntiTrackingMasterEnabled)
        assertFalse(viewModel.uiState.value.antiTrackingState.isImsiCatcherDefenseActive)
        assertFalse(viewModel.uiState.value.antiTrackingState.isSilentSmsBlockerActive)

        // Enable master
        viewModel.toggleAntiTrackingMaster(true)
        assertTrue(viewModel.uiState.value.antiTrackingState.isAntiTrackingMasterEnabled)
        assertTrue(viewModel.uiState.value.antiTrackingState.isImsiCatcherDefenseActive)
        assertTrue(viewModel.uiState.value.antiTrackingState.isSilentSmsBlockerActive)
    }

    @Test
    fun testSevenThemePresetsAvailableAndSwitchable() {
        val viewModel = PhoneViewModel(getApp())
        val presets = com.example.model.KdfThemePreset.values()

        // Verify exactly 7 themes are available
        assertEquals(7, presets.size)

        // Test switching to each of the 7 themes
        for (preset in presets) {
            viewModel.setThemePreset(preset)
            assertEquals(preset, viewModel.uiState.value.currentThemePreset)
            assertEquals(
                if (preset.isDark) AppThemeMode.DARK else AppThemeMode.LIGHT,
                viewModel.uiState.value.appThemeMode
            )
        }
    }

    @Test
    fun testThirtyRingtonesAvailable() {
        assertEquals(30, com.example.model.KDF_RINGTONE_OPTIONS.size)
        // Check uniqueness of all 30 names
        val uniqueNames = com.example.model.KDF_RINGTONE_OPTIONS.toSet()
        assertEquals(30, uniqueNames.size)
    }

    @Test
    fun testCipherRotationWithZeroWipe() {
        val initialGen = KdfAesCrypto.getKeyGenerationCount()
        val initialFingerprint = KdfAesCrypto.getActiveKeyFingerprint()

        // Encrypt test data with initial cipher
        val secretNote = "ZRTP session key exchanged over VoWiFi IPsec tunnel."
        val cipher1 = KdfAesCrypto.encrypt(secretNote)
        assertEquals(secretNote, KdfAesCrypto.decrypt(cipher1))

        // Rotate cipher to PBKDF2_QUANTUM_512 with new passphrase using Zero-Wipe
        val newFingerprint = KdfAesCrypto.replaceCipherAndWipePrevious(
            "SWISS-BANKING-QUANTUM-SECRET-2026",
            com.example.model.KdfCipherAlgorithm.PBKDF2_QUANTUM_512
        )

        assertEquals(com.example.model.KdfCipherAlgorithm.PBKDF2_QUANTUM_512, KdfAesCrypto.getActiveAlgorithm())
        assertEquals(initialGen + 1, KdfAesCrypto.getKeyGenerationCount())
        assertNotEquals(initialFingerprint, newFingerprint)

        // Verify that under the new cipher, data encrypted with new key decrypts properly
        val cipher2 = KdfAesCrypto.encrypt(secretNote)
        assertEquals(secretNote, KdfAesCrypto.decrypt(cipher2))
    }


    @Test
    fun testAudioPrivacyAndProfiles() {
        val viewModel = PhoneViewModel(getApp())
        assertTrue(viewModel.uiState.value.isAudioPrivacyEnabled)

        viewModel.setAudioPrivacyProfile(com.example.model.AudioPrivacyProfile.BUNKER_60DB)
        assertEquals(com.example.model.AudioPrivacyProfile.BUNKER_60DB, viewModel.uiState.value.audioPrivacyProfile)

        viewModel.setAudioPrivacyEnabled(false)
        assertFalse(viewModel.uiState.value.isAudioPrivacyEnabled)

        viewModel.setAudioPrivacyEnabled(true)
        assertTrue(viewModel.uiState.value.isAudioPrivacyEnabled)
    }

    @Test
    fun testHeraldicHapticModes() {
        val viewModel = PhoneViewModel(getApp())
        assertEquals(com.example.model.HapticPatternMode.HERALDIC_ROYAL, viewModel.uiState.value.hapticPatternMode)

        viewModel.setHapticPatternMode(com.example.model.HapticPatternMode.TACTICAL_CRISP)
        assertEquals(com.example.model.HapticPatternMode.TACTICAL_CRISP, viewModel.uiState.value.hapticPatternMode)

        viewModel.setHapticPatternMode(com.example.model.HapticPatternMode.SILENT)
        assertEquals(com.example.model.HapticPatternMode.SILENT, viewModel.uiState.value.hapticPatternMode)
    }

    @Test
    fun testTelemetryDataSeriesIntegrity() {
        val viewModel = PhoneViewModel(getApp())
        val telemetry = viewModel.uiState.value.telemetry
        assertTrue(telemetry.latencyHistoryMs.isNotEmpty())
        assertTrue(telemetry.jitterHistoryMs.isNotEmpty())
        assertTrue(telemetry.packetLossHistory.isNotEmpty())
        assertTrue(telemetry.latencyMs > 0)
    }
}


