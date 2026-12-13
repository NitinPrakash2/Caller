package com.smartcallid.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.smartcallid.app.data.model.VerificationStatus

@Entity(
    tableName = "call_logs",
    indices = [Index(value = ["timestamp"])]
)
data class CallLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val phoneNumber: String,
    val normalizedNumber: String,
    val companyId: Long? = null,
    val companyName: String? = null,
    val companyColorHex: Long? = null,
    val verificationStatus: VerificationStatus,
    val matchedSource: String? = null,
    val ringtonePlayed: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
