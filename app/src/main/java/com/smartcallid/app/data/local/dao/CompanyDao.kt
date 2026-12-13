package com.smartcallid.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.smartcallid.app.data.local.entity.CompanyEntity
import com.smartcallid.app.data.local.entity.CompanyNumberEntity
import com.smartcallid.app.data.model.NumberMatchType
import kotlinx.coroutines.flow.Flow

data class CompanyWithNumberCount(
    @Embedded val company: CompanyEntity,
    val numberCount: Int
)

data class NumberWithCompany(
    @Embedded val number: CompanyNumberEntity,
    val companyName: String,
    val companyColorHex: Long,
    val ringtoneUri: String?,
    val ringtoneTitle: String,
    val customAlertEnabled: Boolean
)

@Dao
interface CompanyDao {

    @Query(
        """
        SELECT c.*, COUNT(n.id) AS numberCount
        FROM companies c
        LEFT JOIN company_numbers n ON c.id = n.companyId
        GROUP BY c.id
        ORDER BY c.isBuiltIn DESC, c.name ASC
        """
    )
    fun observeCompaniesWithCount(): Flow<List<CompanyWithNumberCount>>

    @Query("SELECT * FROM companies WHERE id = :companyId LIMIT 1")
    fun observeCompanyById(companyId: Long): Flow<CompanyEntity?>

    @Query("SELECT * FROM companies WHERE id = :companyId LIMIT 1")
    suspend fun getCompanyById(companyId: Long): CompanyEntity?

    @Query("SELECT * FROM companies WHERE slug = :slug LIMIT 1")
    suspend fun getCompanyBySlug(slug: String): CompanyEntity?

    @Query("SELECT COUNT(*) FROM companies")
    suspend fun getCompanyCount(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCompany(company: CompanyEntity): Long

    @Update
    suspend fun updateCompany(company: CompanyEntity)

    @Delete
    suspend fun deleteCompany(company: CompanyEntity)

    @Query(
        """
        UPDATE companies
        SET ringtoneUri = :ringtoneUri, ringtoneTitle = :ringtoneTitle
        WHERE id = :companyId
        """
    )
    suspend fun updateRingtone(companyId: Long, ringtoneUri: String?, ringtoneTitle: String)

    @Query("UPDATE companies SET customAlertEnabled = :enabled WHERE id = :companyId")
    suspend fun updateCustomAlertEnabled(companyId: Long, enabled: Boolean)

    // --- Numbers ---

    @Query("SELECT * FROM company_numbers WHERE companyId = :companyId ORDER BY verificationStatus ASC, createdAt DESC")
    fun observeNumbersForCompany(companyId: Long): Flow<List<CompanyNumberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNumber(number: CompanyNumberEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNumbers(numbers: List<CompanyNumberEntity>)

    @Delete
    suspend fun deleteNumber(number: CompanyNumberEntity)

    @Query(
        """
        SELECT n.*, c.name AS companyName, c.brandColorHex AS companyColorHex,
               c.ringtoneUri AS ringtoneUri, c.ringtoneTitle AS ringtoneTitle,
               c.customAlertEnabled AS customAlertEnabled
        FROM company_numbers n
        INNER JOIN companies c ON n.companyId = c.id
        WHERE n.matchType = :exactType AND n.normalizedNumber IN (:candidates)
        ORDER BY CASE WHEN n.verificationStatus = 'VERIFIED' THEN 0 ELSE 1 END
        LIMIT 1
        """
    )
    suspend fun findExactMatch(
        candidates: List<String>,
        exactType: NumberMatchType = NumberMatchType.EXACT
    ): NumberWithCompany?

    @Query(
        """
        SELECT n.*, c.name AS companyName, c.brandColorHex AS companyColorHex,
               c.ringtoneUri AS ringtoneUri, c.ringtoneTitle AS ringtoneTitle,
               c.customAlertEnabled AS customAlertEnabled
        FROM company_numbers n
        INNER JOIN companies c ON n.companyId = c.id
        WHERE n.matchType = :prefixType
        """
    )
    suspend fun getAllPrefixRules(
        prefixType: NumberMatchType = NumberMatchType.PREFIX
    ): List<NumberWithCompany>
}
