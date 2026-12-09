package com.cowlsly.sovereignvault.data.local

import androidx.room.TypeConverter
import com.cowlsly.sovereignvault.data.model.CredentialType
import com.cowlsly.sovereignvault.data.model.ProviderType
import com.cowlsly.sovereignvault.data.model.AgentType
import com.cowlsly.sovereignvault.data.model.OperationStatus
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.*

/**
 * Room TypeConverters for custom types
 */
class Converters {

    private val gson = Gson()
    private val isoFormatter = DateTimeFormatter.ISO_INSTANT.withZone(ZoneOffset.UTC)

    @TypeConverter
    fun fromInstant(value: Long?): Instant? = value?.let { Instant.ofEpochMilli(it) }

    @TypeConverter
    fun toInstant(value: Instant?): Long? = value?.toEpochMilli()

    @TypeConverter
    fun fromCredentialType(value: Int?): CredentialType? = value?.let { CredentialType.fromValue(it) }

    @TypeConverter
    fun toCredentialType(value: CredentialType?): Int? = value?.value

    @TypeConverter
    fun fromProviderType(value: Int?): ProviderType? = value?.let { ProviderType.fromValue(it) }

    @TypeConverter
    fun toProviderType(value: ProviderType?): Int? = value?.value

    @TypeConverter
    fun fromAgentType(value: Int?): AgentType? = value?.let { AgentType.fromValue(it) }

    @TypeConverter
    fun toAgentType(value: AgentType?): Int? = value?.value

    @TypeConverter
    fun fromOperationStatus(value: Int?): OperationStatus? = value?.let { OperationStatus.fromValue(it) }

    @TypeConverter
    fun toOperationStatus(value: OperationStatus?): Int? = value?.value

    @TypeConverter
    fun fromStringMap(value: String?): Map<String, String>? = value?.let {
        val type: Type = object : TypeToken<Map<String, String>>() {}.type
        gson.fromJson(it, type)
    }

    @TypeConverter
    fun toStringMap(value: Map<String, String>?): String? = value?.let { gson.toJson(it) }

    @TypeConverter
    fun fromStringList(value: String?): List<String>? = value?.let {
        val type: Type = object : TypeToken<List<String>>() {}.type
        gson.fromJson(it, type)
    }

    @TypeConverter
    fun toStringList(value: List<String>?): String? = value?.let { gson.toJson(it) }

    @TypeConverter
    fun fromStringSet(value: String?): Set<String>? = value?.let {
        val type: Type = object : TypeToken<Set<String>>() {}.type
        gson.fromJson(it, type)
    }

    @TypeConverter
    fun toStringSet(value: Set<String>?): String? = value?.let { gson.toJson(it) }

    @TypeConverter
    fun fromJson(value: String?): Any? = value?.let { gson.fromJson(it, Any::class.java) }

    @TypeConverter
    fun toJson(value: Any?): String? = value?.let { gson.toJson(it) }

    @TypeConverter
    fun fromUUID(value: String?): UUID? = value?.let { UUID.fromString(it) }

    @TypeConverter
    fun toUUID(value: UUID?): String? = value?.toString()

    @TypeConverter
    fun fromDate(value: Long?): Date? = value?.let { Date(it) }

    @TypeConverter
    fun toDate(value: Date?): Long? = value?.time
}
