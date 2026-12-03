package com.cowlsly.sovereignvault.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.Index
import androidx.room.ForeignKey
import java.time.Instant
import java.util.UUID

/**
 * Mapping between a credential alias and an AI agent, with an on/off switch.
 *
 * This is the access-control matrix row: one row per (credential, agent) pair.
 * isEnabled = true means that agent can resolve/use that credential through the broker.
 * Deny by default: if no row exists, access is denied.
 */
@Entity(
    tableName = "credential_agent_access",
    indices = [
        Index(value = ["credential_alias_id"]),
        Index(value = ["agent_id"]),
        Index(value = ["credential_alias_id", "agent_id"], unique = true)
    ],
    foreignKeys = [
        ForeignKey(
            entity = CredentialAlias::class,
            parentColumns = ["id"],
            childColumns = ["credential_alias_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AgentIdentity::class,
            parentColumns = ["id"],
            childColumns = ["agent_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class CredentialAgentAccess(
    @PrimaryKey val id: UUID = UUID.randomUUID(),

    @ColumnInfo(name = "credential_alias_id") val credentialAliasId: UUID,
    @ColumnInfo(name = "agent_id") val agentId: String,

    /** Access switch: ON = agent can use this credential, OFF = denied */
    @ColumnInfo(name = "is_enabled") val isEnabled: Boolean = false,

    @ColumnInfo(name = "granted_at") val grantedAt: Instant? = null,
    @ColumnInfo(name = "granted_by") val grantedBy: String? = null,
    @ColumnInfo(name = "updated_at") val updatedAt: Instant = Instant.now()
)
