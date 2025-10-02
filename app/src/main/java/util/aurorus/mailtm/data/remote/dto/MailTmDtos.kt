// data/remote/dto/MailTmDtos.kt
package util.aurorus.mailtm.data.remote.dto

import com.google.gson.annotations.SerializedName

data class DomainDto(
    @SerializedName("@id") val id: String,
    @SerializedName("@type") val type: String,
    @SerializedName("id") val domainId: String,
    @SerializedName("domain") val domain: String,
    @SerializedName("isActive") val isActive: Boolean,
    @SerializedName("isPrivate") val isPrivate: Boolean,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("updatedAt") val updatedAt: String
)

data class DomainsResponse(
    @SerializedName("hydra:member") val domains: List<DomainDto>
)

data class CreateAccountRequest(
    @SerializedName("address") val address: String,
    @SerializedName("password") val password: String
)

data class AccountDto(
    @SerializedName("@id") val id: String,
    @SerializedName("@type") val type: String,
    @SerializedName("id") val accountId: String,
    @SerializedName("address") val address: String,
    @SerializedName("quota") val quota: Int,
    @SerializedName("used") val used: Int,
    @SerializedName("isDisabled") val isDisabled: Boolean,
    @SerializedName("isDeleted") val isDeleted: Boolean,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("updatedAt") val updatedAt: String
)

data class LoginRequest(
    @SerializedName("address") val address: String,
    @SerializedName("password") val password: String
)

data class TokenResponse(
    @SerializedName("token") val token: String,
    @SerializedName("id") val id: String
)

data class MessageDto(
    @SerializedName("@id") val id: String,
    @SerializedName("@type") val type: String,
    @SerializedName("id") val messageId: String,
    @SerializedName("accountId") val accountId: String,
    @SerializedName("msgid") val msgId: String?,
    @SerializedName("from") val from: EmailAddressDto,
    @SerializedName("to") val to: List<EmailAddressDto>,
    @SerializedName("cc") val cc: List<EmailAddressDto>? = null,
    @SerializedName("bcc") val bcc: List<EmailAddressDto>? = null,
    @SerializedName("subject") val subject: String,
    @SerializedName("intro") val intro: String,
    @SerializedName("seen") val seen: Boolean,
    @SerializedName("isDeleted") val isDeleted: Boolean,
    @SerializedName("hasAttachments") val hasAttachments: Boolean,
    @SerializedName("size") val size: Int,
    @SerializedName("downloadUrl") val downloadUrl: String?,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("updatedAt") val updatedAt: String
)

data class MessagesResponse(
    @SerializedName("hydra:member") val messages: List<MessageDto>,
    @SerializedName("hydra:totalItems") val totalItems: Int
)

data class MessageDetailDto(
    @SerializedName("@id") val id: String,
    @SerializedName("@type") val type: String,
    @SerializedName("id") val messageId: String,
    @SerializedName("accountId") val accountId: String,
    @SerializedName("msgid") val msgId: String?,
    @SerializedName("from") val from: EmailAddressDto,
    @SerializedName("to") val to: List<EmailAddressDto>,
    @SerializedName("cc") val cc: List<EmailAddressDto>? = null,
    @SerializedName("bcc") val bcc: List<EmailAddressDto>? = null,
    @SerializedName("subject") val subject: String,
    @SerializedName("intro") val intro: String,
    @SerializedName("seen") val seen: Boolean,
    @SerializedName("isDeleted") val isDeleted: Boolean,
    @SerializedName("hasAttachments") val hasAttachments: Boolean,
    @SerializedName("size") val size: Int,
    @SerializedName("downloadUrl") val downloadUrl: String?,
    @SerializedName("text") val text: String?,
    @SerializedName("html") val html: List<String>?,
    @SerializedName("attachments") val attachments: List<AttachmentDto>?,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("updatedAt") val updatedAt: String
)

data class EmailAddressDto(
    @SerializedName("address") val address: String,
    @SerializedName("name") val name: String?
)

data class AttachmentDto(
    @SerializedName("id") val id: String,
    @SerializedName("filename") val filename: String,
    @SerializedName("contentType") val contentType: String,
    @SerializedName("disposition") val disposition: String,
    @SerializedName("transferEncoding") val transferEncoding: String,
    @SerializedName("related") val related: Boolean,
    @SerializedName("size") val size: Int,
    @SerializedName("downloadUrl") val downloadUrl: String
)