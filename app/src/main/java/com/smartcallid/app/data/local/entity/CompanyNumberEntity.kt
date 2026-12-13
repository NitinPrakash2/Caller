package com.smartcallid.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.smartcallid.app.data.model.NumberMatchType
import com.smartcallid.app.data.model.VerificationStatus

@Entity(
    tableName = "company_numbers",
    foreignKeys = [
        ForeignKey(
            entity = CompanyEntity::class,
            parentColumns = ["id"],
            childColumns = ["companyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["normalizedNumber"])
    ]
)
data class CompanyNumberEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val companyId: Long,
    val phoneNumber: String,
    val normalizedNumber: String,
    val matchType: NumberMatchType = NumberMatchType.EXACT,
    val verificationStatus: VerificationStatus = VerificationStatus.VERIFIED,
    val sourceNote: String = "User Added",
    val createdAt: Long = System.currentTimeMillis()
)
