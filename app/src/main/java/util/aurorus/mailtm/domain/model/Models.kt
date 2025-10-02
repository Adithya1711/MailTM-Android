// domain/model/Models.kt
package util.aurorus.mailtm.domain.model

data class Account(
    val id: String,
    val address: String,
    val password: String,
    val token: String,
    val quota: Int,
    val used: Int,
    val isActive: Boolean,
    val createdAt: String,
    val updatedAt: String
)

data class Message(
    val id: String,
    val accountId: String,
    val msgId: String?,
    val from: EmailAddress,
    val to: List<EmailAddress>,
    val cc: List<EmailAddress>,
    val bcc: List<EmailAddress>,
    val subject: String,
    val intro: String,
    val text: String?,
    val html: List<String>?,
    val seen: Boolean,
    val isDeleted: Boolean,
    val hasAttachments: Boolean,
    val size: Int,
    val attachments: List<Attachment>,
    val downloadUrl: String?,
    val createdAt: String,
    val updatedAt: String
)

data class EmailAddress(
    val address: String,
    val name: String?
) {
    fun getDisplayName(): String = name ?: address
}

data class Attachment(
    val id: String,
    val filename: String,
    val contentType: String,
    val disposition: String,
    val transferEncoding: String,
    val related: Boolean,
    val size: Int,
    val downloadUrl: String
)

data class Domain(
    val id: String,
    val domain: String,
    val isActive: Boolean,
    val isPrivate: Boolean
)