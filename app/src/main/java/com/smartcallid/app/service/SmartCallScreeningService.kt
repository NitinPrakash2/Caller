package com.smartcallid.app.service

import android.telecom.Call
import android.telecom.CallScreeningService
import com.smartcallid.app.SmartCallIdApp
import com.smartcallid.app.data.model.VerificationStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Official Android CallScreeningService (API 29+) that identifies incoming callers
 * against the local Room database without requiring the app to be the Default Dialer.
 */
class SmartCallScreeningService : CallScreeningService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onScreenCall(callDetails: Call.Details) {
        if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING) {
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }

        val rawNumber = callDetails.handle?.schemeSpecificPart.orEmpty()
        val app = application as SmartCallIdApp

        serviceScope.launch {
            val prefs = app.preferencesRepository.preferences.first()
            val result = app.repository.identifyAndLogCall(
                rawNumber = rawNumber,
                ringtonePlayed = null
            )

            var silenceSystemRinger = false
            val canPlayCustomRingtone = prefs.customRingtoneEnabled &&
                result.status != VerificationStatus.UNKNOWN &&
                result.customAlertEnabled &&
                !result.ringtoneUri.isNullOrBlank()

            if (canPlayCustomRingtone) {
                silenceSystemRinger = app.ringtonePlayer.startCompanyRingtone(
                    ringtoneUriString = result.ringtoneUri!!,
                    respectSystemRingerMode = prefs.respectSystemRingerMode,
                    customVibrationEnabled = prefs.customVibrationEnabled
                )
            }

            if (prefs.callerNotificationEnabled) {
                CallerNotificationHelper.showCallerNotification(this@SmartCallScreeningService, result)
            }

            val response = CallResponse.Builder()
                .setDisallowCall(false)
                .setRejectCall(false)
                .setSkipCallLog(false)
                .setSkipNotification(false)
                .setSilenceCall(silenceSystemRinger)
                .build()

            respondToCall(callDetails, response)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
