package com.example.security

import com.example.data.EncryptedPrefsManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed class PanicEvent {
    object EmergencyWipeTriggered : PanicEvent()
    object StandardUnlockSuccess : PanicEvent()
    object InvalidPinEntered : PanicEvent()
    object DuressModeExited : PanicEvent()
}

class PanicManager(private val prefsManager: EncryptedPrefsManager) {

    private val _panicFlow = MutableSharedFlow<PanicEvent>()
    val panicFlow: SharedFlow<PanicEvent> = _panicFlow.asSharedFlow()

    suspend fun verifyAndExecutePin(inputPin: String): EncryptedPrefsManager.PinMatchResult {
        val result = prefsManager.verifyPin(inputPin)
        when (result) {
            EncryptedPrefsManager.PinMatchResult.DISTRESS -> {
                // Execute Panic Protocol!
                prefsManager.executeEmergencyPanicWipe()
                _panicFlow.emit(PanicEvent.EmergencyWipeTriggered)
            }
            EncryptedPrefsManager.PinMatchResult.STANDARD -> {
                _panicFlow.emit(PanicEvent.StandardUnlockSuccess)
            }
            EncryptedPrefsManager.PinMatchResult.INVALID -> {
                _panicFlow.emit(PanicEvent.InvalidPinEntered)
            }
        }
        return result
    }

    suspend fun triggerManualPanic() {
        prefsManager.executeEmergencyPanicWipe()
        _panicFlow.emit(PanicEvent.EmergencyWipeTriggered)
    }

    suspend fun exitDuressWithMasterPin(inputPin: String): Boolean {
        // Exit duress requires standard pin or master reset
        val result = prefsManager.verifyPin(inputPin)
        if (result == EncryptedPrefsManager.PinMatchResult.STANDARD) {
            prefsManager.exitDuressMode()
            _panicFlow.emit(PanicEvent.DuressModeExited)
            return true
        }
        return false
    }
}
