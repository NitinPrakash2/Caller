package com.smartcallid.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "companies",
    indices = [Index(value = ["slug"], unique = true)]
)
data class CompanyEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val slug: String,
    val category: String,
    val brandColorHex: Long,
    val ringtoneUri: String? = null,
    val ringtoneTitle: String = "System Default",
    val customAlertEnabled: Boolean = true,
    val isBuiltIn: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
