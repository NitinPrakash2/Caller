package com.smartcallid.app.service

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.telephony.PhoneStateListener
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat

/**
 * Manages company-specific ringtone playback and vibration during incoming calls,
 * plus in-app ringtone previews. Automatically stops on CALL_STATE_OFFHOOK / IDLE
 * or after a 45-second safety timeout.
 */
class CompanyRingtonePlayer(private val context: Context) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

    private var mediaPlayer: MediaPlayer? = null
    private var activeCallback: Any? = null
    private var isCallRingtoneActive = false

    private val safetyStopRunnable = Runnable { stopAll() }

    /**
     * Attempts to start custom company ringtone playback.
     * Returns true if custom audio/vibration was started (so system ringer can be silenced),
     * or false if the system should handle ringing normally.
     */
    @Synchronized
    fun startCompanyRingtone(
        ringtoneUriString: String,
        respectSystemRingerMode: Boolean,
        customVibrationEnabled: Boolean
    ): Boolean {
        stopAll()

        val ringerMode = audioManager.ringerMode
        if (respectSystemRingerMode && ringerMode == AudioManager.RINGER_MODE_SILENT) {
            return false
        }

        val shouldPlayAudio = !respectSystemRingerMode || ringerMode == AudioManager.RINGER_MODE_NORMAL
        val shouldVibrate = customVibrationEnabled &&
            (!respectSystemRingerMode || ringerMode != AudioManager.RINGER_MODE_SILENT)

        var startedAnything = false

        if (shouldPlayAudio) {
            val uri = runCatching { Uri.parse(ringtoneUriString) }.getOrNull()
            if (uri != null) {
                startedAnything = startMediaPlayer(uri, looping = true)
            }
        }

        if (shouldVibrate) {
            startVibrationPattern()
            startedAnything = true
        }

        if (startedAnything) {
            isCallRingtoneActive = true
            registerCallStateStopListener()
            mainHandler.postDelayed(safetyStopRunnable, CALL_TIMEOUT_MS)
        }

        return startedAnything
    }

    @Synchronized
    fun previewRingtone(ringtoneUriString: String) {
        stopAll()
        val uri = runCatching { Uri.parse(ringtoneUriString) }.getOrNull() ?: return
        if (startMediaPlayer(uri, looping = false)) {
            mainHandler.postDelayed(safetyStopRunnable, PREVIEW_TIMEOUT_MS)
        }
    }

    @Synchronized
    fun stopAll() {
        mainHandler.removeCallbacks(safetyStopRunnable)
        isCallRingtoneActive = false
        unregisterCallStateStopListener()

        runCatching {
            mediaPlayer?.apply {
                if (isPlaying) stop()
                reset()
                release()
            }
        }
        mediaPlayer = null

        runCatching {
            getVibrator()?.cancel()
        }
    }

    private fun startMediaPlayer(uri: Uri, looping: Boolean): Boolean {
        return runCatching {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context, uri)
                isLooping = looping
                setOnCompletionListener {
                    if (!looping) stopAll()
                }
                setOnErrorListener { _, _, _ ->
                    stopAll()
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = player
            true
        }.getOrElse {
            mediaPlayer = null
            false
        }
    }

    private fun startVibrationPattern() {
        val vibrator = getVibrator() ?: return
        if (!vibrator.hasVibrator()) return
        val timings = longArrayOf(0, 400, 300, 400, 800)
        val effect = VibrationEffect.createWaveform(timings, 0)
        vibrator.vibrate(effect)
    }

    @Suppress("DEPRECATION")
    private fun getVibrator(): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private fun hasReadPhoneState(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) ==
            PackageManager.PERMISSION_GRANTED

    private fun registerCallStateStopListener() {
        if (!hasReadPhoneState()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val callback = object : TelephonyCallback(), TelephonyCallback.CallStateListener {
                override fun onCallStateChanged(state: Int) {
                    if (isCallRingtoneActive && state != TelephonyManager.CALL_STATE_RINGING) {
                        stopAll()
                    }
                }
            }
            runCatching {
                telephonyManager.registerTelephonyCallback(context.mainExecutor, callback)
                activeCallback = callback
            }
        } else {
            @Suppress("DEPRECATION")
            val listener = object : PhoneStateListener() {
                @Deprecated("Deprecated in Java")
                override fun onCallStateChanged(state: Int, phoneNumber: String?) {
                    if (isCallRingtoneActive && state != TelephonyManager.CALL_STATE_RINGING) {
                        stopAll()
                    }
                }
            }
            @Suppress("DEPRECATION")
            runCatching {
                telephonyManager.listen(listener, PhoneStateListener.LISTEN_CALL_STATE)
                activeCallback = listener
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun unregisterCallStateStopListener() {
        val cb = activeCallback ?: return
        activeCallback = null
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && cb is TelephonyCallback) {
                telephonyManager.unregisterTelephonyCallback(cb)
            } else if (cb is PhoneStateListener) {
                telephonyManager.listen(cb, PhoneStateListener.LISTEN_NONE)
            }
        }
    }

    companion object {
        private const val CALL_TIMEOUT_MS = 45_000L
        private const val PREVIEW_TIMEOUT_MS = 8_000L
    }
}
