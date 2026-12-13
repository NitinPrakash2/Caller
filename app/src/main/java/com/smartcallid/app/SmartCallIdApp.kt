package com.smartcallid.app

import android.app.Application
import com.smartcallid.app.data.local.SmartCallDatabase
import com.smartcallid.app.data.preferences.UserPreferencesRepository
import com.smartcallid.app.data.repository.SmartCallRepository
import com.smartcallid.app.service.CallerNotificationHelper
import com.smartcallid.app.service.CompanyRingtonePlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SmartCallIdApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var database: SmartCallDatabase
        private set

    lateinit var repository: SmartCallRepository
        private set

    lateinit var preferencesRepository: UserPreferencesRepository
        private set

    lateinit var ringtonePlayer: CompanyRingtonePlayer
        private set

    override fun onCreate() {
        super.onCreate()
        database = SmartCallDatabase.getInstance(this)
        repository = SmartCallRepository(database)
        preferencesRepository = UserPreferencesRepository(this)
        ringtonePlayer = CompanyRingtonePlayer(this)

        CallerNotificationHelper.ensureChannel(this)
        appScope.launch {
            repository.ensureSeeded()
        }
    }
}
