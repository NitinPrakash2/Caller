package com.smartcallid.app.domain

import com.smartcallid.app.data.local.dao.CompanyDao
import com.smartcallid.app.data.local.dao.NumberWithCompany
import com.smartcallid.app.data.model.VerificationStatus

data class IdentificationResult(
    val rawNumber: String,
    val normalizedNumber: String,
    val status: VerificationStatus,
    val companyId: Long? = null,
    val companyName: String? = null,
    val companyColorHex: Long? = null,
    val ringtoneUri: String? = null,
    val ringtoneTitle: String? = null,
    val customAlertEnabled: Boolean = false,
    val matchedSource: String? = null
)

/**
 * Pure 3-tier on-device call identification engine:
 * 1. Exact match -> VERIFIED (or POSSIBLE_MATCH if stored as unconfirmed)
 * 2. Prefix rule match -> Always capped at POSSIBLE_MATCH (never falsely claims VERIFIED)
 * 3. No match -> UNKNOWN
 */
class CallIdentifierEngine(private val companyDao: CompanyDao) {

    suspend fun identify(rawPhoneNumber: String): IdentificationResult {
        val normalized = PhoneNumberNormalizer.normalize(rawPhoneNumber)
        val candidates = PhoneNumberNormalizer.buildLookupCandidates(rawPhoneNumber)

        if (candidates.isEmpty()) {
            return IdentificationResult(
                rawNumber = rawPhoneNumber,
                normalizedNumber = "",
                status = VerificationStatus.UNKNOWN,
                matchedSource = "Empty or private caller ID"
            )
        }

        // Tier 1: Exact match lookup
        val exactMatch = companyDao.findExactMatch(candidates)
        if (exactMatch != null) {
            return exactMatch.toResult(
                rawNumber = rawPhoneNumber,
                normalized = normalized,
                overrideStatus = exactMatch.number.verificationStatus
            )
        }

        // Tier 2: Prefix rule lookup (never escalates beyond POSSIBLE_MATCH)
        val prefixRules = companyDao.getAllPrefixRules()
        val matchedPrefix = findLongestPrefixMatch(candidates, prefixRules)
        if (matchedPrefix != null) {
            return matchedPrefix.toResult(
                rawNumber = rawPhoneNumber,
                normalized = normalized,
                overrideStatus = VerificationStatus.POSSIBLE_MATCH
            )
        }

        // Tier 3: Unknown
        return IdentificationResult(
            rawNumber = rawPhoneNumber,
            normalizedNumber = normalized,
            status = VerificationStatus.UNKNOWN,
            matchedSource = null
        )
    }

    private fun findLongestPrefixMatch(
        candidates: List<String>,
        rules: List<NumberWithCompany>
    ): NumberWithCompany? {
        var best: NumberWithCompany? = null
        var bestLen = 0
        for (rule in rules) {
            val prefix = rule.number.normalizedNumber
            if (prefix.length < 4) continue
            val matchesAny = candidates.any { it.startsWith(prefix) }
            if (matchesAny && prefix.length > bestLen) {
                best = rule
                bestLen = prefix.length
            }
        }
        return best
    }

    private fun NumberWithCompany.toResult(
        rawNumber: String,
        normalized: String,
        overrideStatus: VerificationStatus
    ) = IdentificationResult(
        rawNumber = rawNumber,
        normalizedNumber = normalized,
        status = overrideStatus,
        companyId = number.companyId,
        companyName = companyName,
        companyColorHex = companyColorHex,
        ringtoneUri = ringtoneUri,
        ringtoneTitle = ringtoneTitle,
        customAlertEnabled = customAlertEnabled,
        matchedSource = number.sourceNote
    )
}
