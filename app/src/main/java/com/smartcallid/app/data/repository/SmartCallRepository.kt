package com.smartcallid.app.data.repository

import com.smartcallid.app.data.local.SmartCallDatabase
import com.smartcallid.app.data.local.dao.CompanyWithNumberCount
import com.smartcallid.app.data.local.entity.CallLogEntity
import com.smartcallid.app.data.local.entity.CompanyEntity
import com.smartcallid.app.data.local.entity.CompanyNumberEntity
import com.smartcallid.app.data.model.NumberMatchType
import com.smartcallid.app.data.model.VerificationStatus
import com.smartcallid.app.domain.CallIdentifierEngine
import com.smartcallid.app.domain.IdentificationResult
import com.smartcallid.app.domain.PhoneNumberNormalizer
import kotlinx.coroutines.flow.Flow
import java.util.Locale

class SmartCallRepository(private val database: SmartCallDatabase) {

    private val companyDao = database.companyDao()
    private val callLogDao = database.callLogDao()
    private val identifierEngine = CallIdentifierEngine(companyDao)

    fun observeCompanies(): Flow<List<CompanyWithNumberCount>> =
        companyDao.observeCompaniesWithCount()

    fun observeCompany(companyId: Long): Flow<CompanyEntity?> =
        companyDao.observeCompanyById(companyId)

    fun observeNumbersForCompany(companyId: Long): Flow<List<CompanyNumberEntity>> =
        companyDao.observeNumbersForCompany(companyId)

    fun observeRecentCalls(limit: Int = 100): Flow<List<CallLogEntity>> =
        callLogDao.observeRecentCalls(limit)

    fun observeTotalCallCount(): Flow<Int> = callLogDao.observeTotalCallCount()

    fun observeVerifiedCallCount(): Flow<Int> =
        callLogDao.observeCountByStatus(VerificationStatus.VERIFIED)

    suspend fun ensureSeeded() {
        database.ensureSeeded()
    }

    suspend fun identifyAndLogCall(
        rawNumber: String,
        ringtonePlayed: String?
    ): IdentificationResult {
        database.ensureSeeded()
        val result = identifierEngine.identify(rawNumber)
        callLogDao.insertCallLog(
            CallLogEntity(
                phoneNumber = rawNumber,
                normalizedNumber = result.normalizedNumber,
                companyId = result.companyId,
                companyName = result.companyName,
                companyColorHex = result.companyColorHex,
                verificationStatus = result.status,
                matchedSource = result.matchedSource,
                ringtonePlayed = ringtonePlayed
            )
        )
        return result
    }

    suspend fun addCompany(
        name: String,
        category: String,
        brandColorHex: Long
    ): Long {
        val cleanName = name.trim()
        val baseSlug = cleanName.lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifEmpty { "company" }
        val uniqueSlug = "$baseSlug-${System.currentTimeMillis()}"
        return companyDao.insertCompany(
            CompanyEntity(
                name = cleanName,
                slug = uniqueSlug,
                category = category.trim().ifEmpty { "Custom" },
                brandColorHex = brandColorHex,
                ringtoneTitle = "System Default",
                isBuiltIn = false
            )
        )
    }

    suspend fun deleteCompany(company: CompanyEntity) {
        companyDao.deleteCompany(company)
    }

    suspend fun updateCompanyRingtone(
        companyId: Long,
        ringtoneUri: String?,
        ringtoneTitle: String
    ) {
        companyDao.updateRingtone(companyId, ringtoneUri, ringtoneTitle)
    }

    suspend fun updateCompanyAlertEnabled(companyId: Long, enabled: Boolean) {
        companyDao.updateCustomAlertEnabled(companyId, enabled)
    }

    suspend fun addCompanyNumber(
        companyId: Long,
        rawNumber: String,
        matchType: NumberMatchType,
        status: VerificationStatus,
        sourceNote: String
    ): Boolean {
        val normalized = PhoneNumberNormalizer.normalize(rawNumber)
        if (normalized.length < 4) return false

        // Prefix rules are never elevated to VERIFIED to prevent false positives
        val safeStatus = if (matchType == NumberMatchType.PREFIX) {
            VerificationStatus.POSSIBLE_MATCH
        } else {
            status
        }

        companyDao.insertNumber(
            CompanyNumberEntity(
                companyId = companyId,
                phoneNumber = rawNumber.trim(),
                normalizedNumber = normalized,
                matchType = matchType,
                verificationStatus = safeStatus,
                sourceNote = sourceNote.trim().ifEmpty { "User Added" }
            )
        )

        // Update any existing recent call logs for this number if exact match
        if (matchType == NumberMatchType.EXACT) {
            val company = companyDao.getCompanyById(companyId)
            if (company != null) {
                callLogDao.relabelCallsForNumber(
                    normalizedNumber = normalized,
                    companyId = company.id,
                    companyName = company.name,
                    companyColorHex = company.brandColorHex,
                    status = safeStatus,
                    source = sourceNote.trim().ifEmpty { "User Tagged" }
                )
            }
        }
        return true
    }

    suspend fun deleteCompanyNumber(number: CompanyNumberEntity) {
        companyDao.deleteNumber(number)
    }

    suspend fun clearCallHistory() {
        callLogDao.clearAllLogs()
    }
}
