package com.smartcallid.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.smartcallid.app.data.local.entity.CallLogEntity
import com.smartcallid.app.data.model.VerificationStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface CallLogDao {

    @Query("SELECT * FROM call_logs ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecentCalls(limit: Int = 100): Flow<List<CallLogEntity>>

    @Query("SELECT COUNT(*) FROM call_logs")
    fun observeTotalCallCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM call_logs WHERE verificationStatus = :status")
    fun observeCountByStatus(status: VerificationStatus): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLog(callLog: CallLogEntity): Long

    @Query(
        """
        UPDATE call_logs
        SET companyId = :companyId,
            companyName = :companyName,
            companyColorHex = :companyColorHex,
            verificationStatus = :status,
            matchedSource = :source
        WHERE normalizedNumber = :normalizedNumber
        """
    )
    suspend fun relabelCallsForNumber(
        normalizedNumber: String,
        companyId: Long,
        companyName: String,
        companyColorHex: Long,
        status: VerificationStatus,
        source: String
    )

    @Query("DELETE FROM call_logs")
    suspend fun clearAllLogs()
}
