package com.smartcallid.app.data.local

import com.smartcallid.app.data.local.entity.CompanyEntity
import com.smartcallid.app.data.local.entity.CompanyNumberEntity
import com.smartcallid.app.data.model.NumberMatchType
import com.smartcallid.app.data.model.VerificationStatus
import com.smartcallid.app.domain.PhoneNumberNormalizer

data class SeedCompany(
    val company: CompanyEntity,
    val numbers: List<SeedNumber>
)

data class SeedNumber(
    val phoneNumber: String,
    val matchType: NumberMatchType,
    val status: VerificationStatus,
    val sourceNote: String
)

/**
 * On-device seed database built from officially published Indian company helplines.
 * Companies without an official public phone line (e.g. Meesho, Blinkit, Zepto)
 * intentionally have 0 hardcoded numbers to avoid false positives or scam-number confusion;
 * users can tag their masked delivery callback numbers locally in 1 tap.
 */
object SeedData {

    fun getInitialCompanies(): List<SeedCompany> = listOf(
        SeedCompany(
            company = CompanyEntity(
                name = "Amazon",
                slug = "amazon",
                category = "E-Commerce",
                brandColorHex = 0xFFFF9900,
                ringtoneTitle = "System Default",
                isBuiltIn = true
            ),
            numbers = listOf(
                SeedNumber("180012009009", NumberMatchType.EXACT, VerificationStatus.VERIFIED, "Official Amazon India Customer Support"),
                SeedNumber("180012001571", NumberMatchType.EXACT, VerificationStatus.VERIFIED, "Official Amazon Pay Support"),
                SeedNumber("180012001637", NumberMatchType.EXACT, VerificationStatus.VERIFIED, "Official Amazon Pay Fraud/Unauthorized Reporting"),
                SeedNumber("18004197355", NumberMatchType.EXACT, VerificationStatus.VERIFIED, "Official Amazon Seller Support"),
                SeedNumber("180030009009", NumberMatchType.EXACT, VerificationStatus.VERIFIED, "Amazon India Legacy Toll-Free")
            )
        ),
        SeedCompany(
            company = CompanyEntity(
                name = "Flipkart",
                slug = "flipkart",
                category = "E-Commerce",
                brandColorHex = 0xFF2874F0,
                ringtoneTitle = "System Default",
                isBuiltIn = true
            ),
            numbers = listOf(
                SeedNumber("18002029898", NumberMatchType.EXACT, VerificationStatus.VERIFIED, "Official Flipkart Toll-Free Customer Care"),
                SeedNumber("04445614700", NumberMatchType.EXACT, VerificationStatus.VERIFIED, "Official Flipkart Alternate Support"),
                SeedNumber("9880956318", NumberMatchType.EXACT, VerificationStatus.VERIFIED, "Official Flipkart WhatsApp Support")
            )
        ),
        SeedCompany(
            company = CompanyEntity(
                name = "Meesho",
                slug = "meesho",
                category = "Social Commerce",
                brandColorHex = 0xFFF43397,
                ringtoneTitle = "System Default",
                isBuiltIn = true
            ),
            numbers = emptyList() // Meesho uses in-app callbacks only; no official public helpline
        ),
        SeedCompany(
            company = CompanyEntity(
                name = "Blinkit",
                slug = "blinkit",
                category = "Quick Commerce",
                brandColorHex = 0xFFF8CB46,
                ringtoneTitle = "System Default",
                isBuiltIn = true
            ),
            numbers = emptyList() // Blinkit uses in-app support only; no official public helpline
        ),
        SeedCompany(
            company = CompanyEntity(
                name = "Zepto",
                slug = "zepto",
                category = "Quick Commerce",
                brandColorHex = 0xFF6B21A8,
                ringtoneTitle = "System Default",
                isBuiltIn = true
            ),
            numbers = emptyList() // Zepto uses in-app support only; no official public helpline
        ),
        SeedCompany(
            company = CompanyEntity(
                name = "Swiggy",
                slug = "swiggy",
                category = "Food & Instamart",
                brandColorHex = 0xFFFC8019,
                ringtoneTitle = "System Default",
                isBuiltIn = true
            ),
            numbers = listOf(
                SeedNumber("08067466729", NumberMatchType.EXACT, VerificationStatus.VERIFIED, "Official Swiggy / Instamart Support")
            )
        ),
        SeedCompany(
            company = CompanyEntity(
                name = "Zomato",
                slug = "zomato",
                category = "Food Delivery",
                brandColorHex = 0xFFE23744,
                ringtoneTitle = "System Default",
                isBuiltIn = true
            ),
            numbers = listOf(
                SeedNumber("01141171852", NumberMatchType.EXACT, VerificationStatus.VERIFIED, "Official Zomato Support Line")
            )
        ),
        SeedCompany(
            company = CompanyEntity(
                name = "Domino's",
                slug = "dominos",
                category = "Food & QSR",
                brandColorHex = 0xFF006491,
                ringtoneTitle = "System Default",
                isBuiltIn = true
            ),
            numbers = listOf(
                SeedNumber("18002081234", NumberMatchType.EXACT, VerificationStatus.VERIFIED, "Official Domino's India Toll-Free")
            )
        )
    )

    fun SeedNumber.toEntity(companyId: Long): CompanyNumberEntity = CompanyNumberEntity(
        companyId = companyId,
        phoneNumber = phoneNumber,
        normalizedNumber = PhoneNumberNormalizer.normalize(phoneNumber),
        matchType = matchType,
        verificationStatus = status,
        sourceNote = sourceNote
    )
}
