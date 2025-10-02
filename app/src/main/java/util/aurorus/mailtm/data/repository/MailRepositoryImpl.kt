// data/repository/MailRepositoryImpl.kt
package util.aurorus.mailtm.data.repository

import android.util.Log
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import util.aurorus.mailtm.data.local.dao.AccountDao
import util.aurorus.mailtm.data.local.dao.MessageDao
import util.aurorus.mailtm.data.local.entity.AccountEntity
import util.aurorus.mailtm.data.local.entity.MessageEntity
import util.aurorus.mailtm.data.remote.api.MailTmApiService
import util.aurorus.mailtm.data.remote.dto.*
import util.aurorus.mailtm.domain.model.*
import util.aurorus.mailtm.domain.repository.MailRepository
import util.aurorus.mailtm.util.Resource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MailRepositoryImpl @Inject constructor(
    private val apiService: MailTmApiService,
    private val accountDao: AccountDao,
    private val messageDao: MessageDao,
    private val gson: Gson
) : MailRepository {

    override suspend fun getDomains(): Resource<List<Domain>> {
        return try {
            val response = apiService.getDomains()
            val domains = response.domains.map { it.toDomain() }
            Resource.Success(domains)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch domains")
        }
    }

    override suspend fun createAccount(email: String, password: String): Resource<Account> {
        return try {
            val createResponse = apiService.createAccount(
                CreateAccountRequest(email, password)
            )

            val loginResponse = apiService.login(
                LoginRequest(email, password)
            )

            val account = Account(
                id = createResponse.accountId,
                address = email,
                password = password,
                token = loginResponse.token,
                quota = createResponse.quota,
                used = createResponse.used,
                isActive = true,
                createdAt = createResponse.createdAt,
                updatedAt = createResponse.updatedAt
            )

            // Deactivate all accounts
            accountDao.deactivateAllAccounts()

            // Save to database
            accountDao.insertAccount(account.toEntity())

            Resource.Success(account)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to create account")
        }
    }

    override suspend fun loginAccount(email: String, password: String): Resource<Account> {
        return try {
            val loginResponse = apiService.login(
                LoginRequest(email, password)
            )

            val accountResponse = apiService.getAccount(
                loginResponse.id,
                "Bearer ${loginResponse.token}"
            )

            val account = Account(
                id = accountResponse.accountId,
                address = email,
                password = password,
                token = loginResponse.token,
                quota = accountResponse.quota,
                used = accountResponse.used,
                isActive = true,
                createdAt = accountResponse.createdAt,
                updatedAt = accountResponse.updatedAt
            )

            // Deactivate all accounts
            accountDao.deactivateAllAccounts()

            // Save to database
            accountDao.insertAccount(account.toEntity())

            Resource.Success(account)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to login")
        }
    }

    override suspend fun deleteAccount(accountId: String): Resource<Unit> {
        return try {
            val account = accountDao.getAccountById(accountId)
            if (account != null) {
                apiService.deleteAccount(accountId, "Bearer ${account.token}")
                messageDao.deleteMessagesByAccount(accountId)
                accountDao.deleteAccountById(accountId)
            }
            Resource.Success(Unit)
        } catch (e: Exception) {
            // Even if API call fails, delete locally
            messageDao.deleteMessagesByAccount(accountId)
            accountDao.deleteAccountById(accountId)
            Resource.Success(Unit)
        }
    }

    override fun getAllAccounts(): Flow<List<Account>> {
        return accountDao.getAllAccounts().map { entities ->
            entities.map { it.toAccount() }
        }
    }

    override fun getActiveAccount(): Flow<Account?> {
        return accountDao.getActiveAccount().map { it?.toAccount() }
    }

    override suspend fun switchAccount(accountId: String): Resource<Unit> {
        return try {
            accountDao.deactivateAllAccounts()
            accountDao.setActiveAccount(accountId)
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to switch account")
        }
    }

    override suspend fun fetchMessages(accountId: String, token: String): Resource<List<Message>> {
        return try {
            Log.d("MailRepository", "Fetching messages for account: $accountId")
            val response = apiService.getMessages("Bearer $token")
            Log.d("MailRepository", "Received ${response.messages.size} messages")

            val messages = response.messages.map { dto ->
                dto.toMessage().also { message ->
                    messageDao.insertMessage(message.toEntity())
                    Log.d("MailRepository", "Saved message: ${message.subject}")
                }
            }
            Resource.Success(messages)
        } catch (e: Exception) {
            Log.e("MailRepository", "Error fetching messages", e)
            Resource.Error(e.message ?: "Failed to fetch messages")
        }
    }
    override fun getMessages(accountId: String): Flow<List<Message>> {
        return messageDao.getMessagesByAccount(accountId).map { entities ->
            entities.map { it.toMessage() }
        }
    }

    override suspend fun getMessage(messageId: String, token: String): Resource<Message> {
        return try {
            val response = apiService.getMessage(messageId, "Bearer $token")
            val message = response.toMessageDetail()
            messageDao.insertMessage(message.toEntity())
            Resource.Success(message)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch message")
        }
    }

    override fun getMessageFlow(messageId: String): Flow<Message?> {
        return messageDao.getMessageByIdFlow(messageId).map { it?.toMessage() }
    }

    override suspend fun markMessageAsSeen(messageId: String, token: String): Resource<Message> {
        return try {
            // Only mark as seen locally, don't sync with server
            messageDao.markAsSeen(messageId)

            // Get the updated message from local database
            val message = messageDao.getMessageById(messageId)
            if (message != null) {
                Resource.Success(message.toMessage())
            } else {
                Resource.Error("Message not found")
            }
        } catch (e: Exception) {
            Log.e("MailRepository", "Failed to mark as seen locally", e)
            Resource.Error(e.message ?: "Failed to mark as seen")
        }
    }

    override suspend fun deleteMessage(messageId: String, token: String): Resource<Unit> {
        return try {
            apiService.deleteMessage(messageId, "Bearer $token")
            messageDao.deleteMessageById(messageId)
            Resource.Success(Unit)
        } catch (e: Exception) {
            messageDao.deleteMessageById(messageId)
            Resource.Error(e.message ?: "Failed to delete message")
        }
    }

    override fun getUnreadCount(accountId: String): Flow<Int> {
        return messageDao.getUnreadCount(accountId)
    }

    // Mapper extensions
    private fun DomainDto.toDomain() = Domain(
        id = domainId,
        domain = domain,
        isActive = isActive,
        isPrivate = isPrivate
    )

    private fun AccountEntity.toAccount() = Account(
        id = id,
        address = address,
        password = password,
        token = token,
        quota = quota,
        used = used,
        isActive = isActive,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun Account.toEntity() = AccountEntity(
        id = id,
        address = address,
        password = password,
        token = token,
        quota = quota,
        used = used,
        isActive = isActive,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun MessageDto.toMessage() = Message(
        id = messageId,
        accountId = accountId.removePrefix("/accounts/"),
        msgId = msgId,
        from = from.toEmailAddress(),
        to = to.map { it.toEmailAddress() },
        cc = cc?.map { it.toEmailAddress() } ?: emptyList(),
        bcc = bcc?.map { it.toEmailAddress() } ?: emptyList(),
        subject = subject,
        intro = intro,
        text = null,
        html = null,
        seen = seen,
        isDeleted = isDeleted,
        hasAttachments = hasAttachments,
        size = size,
        attachments = emptyList(),
        downloadUrl = downloadUrl,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun MessageDetailDto.toMessageDetail() = Message(
        id = messageId,
        accountId = accountId.removePrefix("/accounts/"),
        msgId = msgId,
        from = from.toEmailAddress(),
        to = to.map { it.toEmailAddress() },
        cc = cc?.map { it.toEmailAddress() } ?: emptyList(),
        bcc = bcc?.map { it.toEmailAddress() } ?: emptyList(),
        subject = subject,
        intro = intro,
        text = text,
        html = html,
        seen = seen,
        isDeleted = isDeleted,
        hasAttachments = hasAttachments,
        size = size,
        attachments = attachments?.map { it.toAttachment() } ?: emptyList(),
        downloadUrl = downloadUrl,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun EmailAddressDto.toEmailAddress() = EmailAddress(
        address = address,
        name = name
    )

    private fun AttachmentDto.toAttachment() = Attachment(
        id = id,
        filename = filename,
        contentType = contentType,
        disposition = disposition,
        transferEncoding = transferEncoding,
        related = related,
        size = size,
        downloadUrl = downloadUrl
    )

    private fun Message.toEntity() = MessageEntity(
        id = id,
        accountId = accountId,
        msgId = msgId,
        fromAddress = from.address,
        fromName = from.name,
        toAddresses = gson.toJson(to.map { it.address }),
        ccAddresses = if (cc.isNotEmpty()) gson.toJson(cc.map { it.address }) else null,
        bccAddresses = if (bcc.isNotEmpty()) gson.toJson(bcc.map { it.address }) else null,
        subject = subject,
        intro = intro,
        text = text,
        html = if (html != null) gson.toJson(html) else null,
        seen = seen,
        isDeleted = isDeleted,
        hasAttachments = hasAttachments,
        size = size,
        attachments = if (attachments.isNotEmpty()) gson.toJson(attachments) else null,
        downloadUrl = downloadUrl,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun MessageEntity.toMessage(): Message {
        val toList = gson.fromJson(toAddresses, Array<String>::class.java).map {
            EmailAddress(it, null)
        }
        val ccList = ccAddresses?.let {
            gson.fromJson(it, Array<String>::class.java).map { addr ->
                EmailAddress(addr, null)
            }
        } ?: emptyList()
        val bccList = bccAddresses?.let {
            gson.fromJson(it, Array<String>::class.java).map { addr ->
                EmailAddress(addr, null)
            }
        } ?: emptyList()
        val htmlList = html?.let {
            gson.fromJson(it, Array<String>::class.java).toList()
        }
        val attachmentList = attachments?.let {
            gson.fromJson(it, Array<Attachment>::class.java).toList()
        } ?: emptyList()

        return Message(
            id = id,
            accountId = accountId,
            msgId = msgId,
            from = EmailAddress(fromAddress, fromName),
            to = toList,
            cc = ccList,
            bcc = bccList,
            subject = subject,
            intro = intro,
            text = text,
            html = htmlList,
            seen = seen,
            isDeleted = isDeleted,
            hasAttachments = hasAttachments,
            size = size,
            attachments = attachmentList,
            downloadUrl = downloadUrl,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}