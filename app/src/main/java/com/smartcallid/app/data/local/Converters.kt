package com.smartcallid.app.data.local

import androidx.room.TypeConverter
import com.smartcallid.app.data.model.NumberMatchType
import com.smartcallid.app.data.model.VerificationStatus

class Converters {
    @TypeConverter
    fun fromVerificationStatus(status: VerificationStatus): String = status.name

    @TypeConverter
    fun toVerificationStatus(value: String): VerificationStatus =
        VerificationStatus.entries.firstOrNull { it.name == value } ?: VerificationStatus.UNKNOWN

    @TypeConverter
    fun fromMatchType(type: NumberMatchType): String = type.name

    @TypeConverter
    fun toMatchType(value: String): NumberMatchType =
        NumberMatchType.entries.firstOrNull { it.name == value } ?: NumberMatchType.EXACT
}
