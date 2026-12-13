package com.smartcallid.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.smartcallid.app.SmartCallIdApp
import com.smartcallid.app.data.local.dao.CompanyWithNumberCount
import com.smartcallid.app.data.local.entity.CallLogEntity
import com.smartcallid.app.data.local.entity.CompanyEntity
import com.smartcallid.app.data.local.entity.CompanyNumberEntity
import com.smartcallid.app.data.model.NumberMatchType
import com.smartcallid.app.data.model.VerificationStatus
import com.smartcallid.app.data.preferences.ThemeMode
import com.smartcallid.app.data.preferences.UserPreferences
import com.smartcallid.app.domain.IdentificationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SmartCallIdApp
    private val repository = app.repository
    private val prefsRepo = app.preferencesRepository
    private val ringtonePlayer = app.ringtonePlayer

    val companies: StateFlow<List<CompanyWithNumberCount>> =
        repository.observeCompanies()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentCalls: StateFlow<List<CallLogEntity>> =
        repository.observeRecentCalls(100)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalCallCount: StateFlow<Int> =
        repository.observeTotalCallCount()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val verifiedCallCount: StateFlow<Int> =
        repository.observeVerifiedCallCount()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val preferences: StateFlow<UserPreferences> =
        prefsRepo.preferences
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    private val _simulationResult = MutableStateFlow<IdentificationResult?>(null)
    val simulationResult: StateFlow<IdentificationResult?> = _simulationResult.asStateFlow()

    fun observeCompany(companyId: Long): Flow<CompanyEntity?> =
        repository.observeCompany(companyId)

    fun observeNumbersForCompany(companyId: Long): Flow<List<CompanyNumberEntity>> =
        repository.observeNumbersForCompany(companyId)

    fun simulateIncomingLookup(rawNumber: String) {
        viewModelScope.launch {
            val result = repository.identifyAndLogCall(
                rawNumber = rawNumber,
                ringtonePlayed = null
            )
            _simulationResult.value = result
        }
    }

    fun clearSimulationResult() {
        _simulationResult.value = null
    }

    fun addCompany(name: String, category: String, colorHex: Long) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addCompany(name, category, colorHex)
        }
    }

    fun deleteCompany(company: CompanyEntity) {
        viewModelScope.launch {
            repository.deleteCompany(company)
        }
    }

    fun updateCompanyRingtone(companyId: Long, uri: String?, title: String) {
        viewModelScope.launch {
            repository.updateCompanyRingtone(companyId, uri, title)
        }
    }

    fun updateCompanyAlertEnabled(companyId: Long, enabled: Boolean) {
        viewModelScope.launch {
            repository.updateCompanyAlertEnabled(companyId, enabled)
        }
    }

    fun addCompanyNumber(
        companyId: Long,
        rawNumber: String,
        matchType: NumberMatchType,
        status: VerificationStatus,
        sourceNote: String
    ) {
        viewModelScope.launch {
            repository.addCompanyNumber(companyId, rawNumber, matchType, status, sourceNote)
        }
    }

    fun deleteCompanyNumber(number: CompanyNumberEntity) {
        viewModelScope.launch {
            repository.deleteCompanyNumber(number)
        }
    }

    fun tagCallToCompany(rawNumber: String, companyId: Long) {
        viewModelScope.launch {
            repository.addCompanyNumber(
                companyId = companyId,
                rawNumber = rawNumber,
                matchType = NumberMatchType.EXACT,
                status = VerificationStatus.VERIFIED,
                sourceNote = "Tagged from Recent Activity"
            )
        }
    }

    fun clearCallHistory() {
        viewModelScope.launch {
            repository.clearCallHistory()
        }
    }

    fun previewRingtone(uriString: String?) {
        if (uriString.isNullOrBlank()) return
        ringtonePlayer.previewRingtone(uriString)
    }

    fun stopRingtonePreview() {
        ringtonePlayer.stopAll()
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setCustomRingtoneEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setCustomRingtoneEnabled(enabled) }
    }

    fun setRespectSystemRingerMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setRespectSystemRingerMode(enabled) }
    }

    fun setCustomVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setCustomVibrationEnabled(enabled) }
    }

    fun setCallerNotificationEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setCallerNotificationEnabled(enabled) }
    }
}
