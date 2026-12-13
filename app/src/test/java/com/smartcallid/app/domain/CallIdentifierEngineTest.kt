package com.smartcallid.app.domain

import com.smartcallid.app.data.local.dao.CompanyDao
import com.smartcallid.app.data.local.dao.CompanyWithNumberCount
import com.smartcallid.app.data.local.dao.NumberWithCompany
import com.smartcallid.app.data.local.entity.CompanyEntity
import com.smartcallid.app.data.local.entity.CompanyNumberEntity
import com.smartcallid.app.data.model.NumberMatchType
import com.smartcallid.app.data.model.VerificationStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CallIdentifierEngineTest {

    private class FakeCompanyDao(
        private val exactMatches: List<NumberWithCompany> = emptyList(),
        private val prefixRules: List<NumberWithCompany> = emptyList()
    ) : CompanyDao {
        override suspend fun findExactMatch(
            candidates: List<String>,
            exactType: NumberMatchType
        ): NumberWithCompany? = exactMatches.firstOrNull { it.number.normalizedNumber in candidates }

        override suspend fun getAllPrefixRules(prefixType: NumberMatchType): List<NumberWithCompany> =
            prefixRules

        override fun observeCompaniesWithCount(): Flow<List<CompanyWithNumberCount>> = emptyFlow()
        override fun observeCompanyById(companyId: Long): Flow<CompanyEntity?> = emptyFlow()
        override suspend fun getCompanyById(companyId: Long): CompanyEntity? = null
        override suspend fun getCompanyBySlug(slug: String): CompanyEntity? = null
        override suspend fun getCompanyCount(): Int = 0
        override suspend fun insertCompany(company: CompanyEntity): Long = 0L
        override suspend fun updateCompany(company: CompanyEntity) {}
        override suspend fun deleteCompany(company: CompanyEntity) {}
        override suspend fun updateRingtone(companyId: Long, ringtoneUri: String?, ringtoneTitle: String) {}
        override suspend fun updateCustomAlertEnabled(companyId: Long, enabled: Boolean) {}
        override fun observeNumbersForCompany(companyId: Long): Flow<List<CompanyNumberEntity>> = emptyFlow()
        override suspend fun insertNumber(number: CompanyNumberEntity): Long = 0L
        override suspend fun insertNumbers(numbers: List<CompanyNumberEntity>) {}
        override suspend fun deleteNumber(number: CompanyNumberEntity) {}
    }

    @Test
    fun `exact match returns VERIFIED with company details`() = runTest {
        val dao = FakeCompanyDao(
            exactMatches = listOf(
                NumberWithCompany(
                    number = CompanyNumberEntity(
                        id = 1,
                        companyId = 10,
                        phoneNumber = "18002029898",
                        normalizedNumber = "18002029898",
                        matchType = NumberMatchType.EXACT,
                        verificationStatus = VerificationStatus.VERIFIED,
                        sourceNote = "Official Flipkart Care"
                    ),
                    companyName = "Flipkart",
                    companyColorHex = 0xFF2874F0,
                    ringtoneUri = "content://ringtone/flipkart",
                    ringtoneTitle = "Flipkart Chime",
                    customAlertEnabled = true
                )
            )
        )

        val result = CallIdentifierEngine(dao).identify("1800-202-9898")
        assertEquals(VerificationStatus.VERIFIED, result.status)
        assertEquals("Flipkart", result.companyName)
        assertEquals("content://ringtone/flipkart", result.ringtoneUri)
    }

    @Test
    fun `prefix rule always returns POSSIBLE_MATCH`() = runTest {
        val dao = FakeCompanyDao(
            prefixRules = listOf(
                NumberWithCompany(
                    number = CompanyNumberEntity(
                        id = 2,
                        companyId = 20,
                        phoneNumber = "0226950",
                        normalizedNumber = "226950",
                        matchType = NumberMatchType.PREFIX,
                        verificationStatus = VerificationStatus.VERIFIED,
                        sourceNote = "Virtual Pool"
                    ),
                    companyName = "Zepto",
                    companyColorHex = 0xFF6B21A8,
                    ringtoneUri = null,
                    ringtoneTitle = "System Default",
                    customAlertEnabled = true
                )
            )
        )

        val result = CallIdentifierEngine(dao).identify("02269501234")
        assertEquals(VerificationStatus.POSSIBLE_MATCH, result.status)
        assertEquals("Zepto", result.companyName)
    }

    @Test
    fun `unknown number returns UNKNOWN`() = runTest {
        val result = CallIdentifierEngine(FakeCompanyDao()).identify("+91 9876543210")
        assertEquals(VerificationStatus.UNKNOWN, result.status)
        assertNull(result.companyName)
    }
}
