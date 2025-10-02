// data/local/entity/Entities.kt
package util.aurorus.mailtm.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import util.aurorus.mailtm.data.local.Converters

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val id: String,
    val address: String,
    val password: String,
    val token: String,
    val quota: Int,
    val used: Int,
    val isActive: Boolean,
    val createdAt: String,
    val updatedAt: String
)

@Entity(tableName = "messages")
@TypeConverters(Converters::class)
data class MessageEntity(
    @PrimaryKey val id: String,
    val accountId: String,
    val msgId: String?,
    val fromAddress: String,
    val fromName: String?,
    val toAddresses: String, // JSON string
    val ccAddresses: String?, // JSON string
    val bccAddresses: String?, // JSON string
    val subject: String,
    val intro: String,
    val text: String?,
    val html: String?, // JSON array as string
    val seen: Boolean,
    val isDeleted: Boolean,
    val hasAttachments: Boolean,
    val size: Int,
    val attachments: String?, // JSON string
    val downloadUrl: String?,
    val createdAt: String,
    val updatedAt: String
)