package com.smartcallid.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.smartcallid.app.data.local.SeedData.toEntity
import com.smartcallid.app.data.local.dao.CallLogDao
import com.smartcallid.app.data.local.dao.CompanyDao
import com.smartcallid.app.data.local.entity.CallLogEntity
import com.smartcallid.app.data.local.entity.CompanyEntity
import com.smartcallid.app.data.local.entity.CompanyNumberEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Database(
    entities = [
        CompanyEntity::class,
        CompanyNumberEntity::class,
        CallLogEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SmartCallDatabase : RoomDatabase() {

    abstract fun companyDao(): CompanyDao
    abstract fun callLogDao(): CallLogDao

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val dao = companyDao()
        if (dao.getCompanyCount() > 0) return@withContext

        SeedData.getInitialCompanies().forEach { seed ->
            val existing = dao.getCompanyBySlug(seed.company.slug)
            val companyId = existing?.id ?: dao.insertCompany(seed.company)
            val entities = seed.numbers.map { it.toEntity(companyId) }
            if (entities.isNotEmpty()) {
                dao.insertNumbers(entities)
            }
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: SmartCallDatabase? = null

        fun getInstance(context: Context): SmartCallDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SmartCallDatabase::class.java,
                    "smart_call_id.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
