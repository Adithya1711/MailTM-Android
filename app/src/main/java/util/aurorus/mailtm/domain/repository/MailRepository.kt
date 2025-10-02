// domain/repository/MailRepository.kt
package util.aurorus.mailtm.domain.repository

import kotlinx.coroutines.flow.Flow
import util.aurorus.mailtm.domain.model.*
import util.aurorus.mailtm.util.Resource

interface MailRepository {
    // Domains
    suspend fun getDomains(): Resource<List<Domain>>

    // Accounts
    suspend fun createAccount(email: String, password: String): Resource<Account>
    suspend fun loginAccount(email: String, password: String): Resource<Account>
    suspend fun deleteAccount(accountId: String): Resource<Unit>
    fun getAllAccounts(): Flow<List<Account>>
    fun getActiveAccount(): Flow<Account?>
    suspend fun switchAccount(accountId: String): Resource<Unit>

    // Messages
    suspend fun fetchMessages(accountId: String, token: String): Resource<List<Message>>
    fun getMessages(accountId: String): Flow<List<Message>>
    suspend fun getMessage(messageId: String, token: String): Resource<Message>
    fun getMessageFlow(messageId: String): Flow<Message?>
    suspend fun markMessageAsSeen(messageId: String, token: String): Resource<Message>
    suspend fun deleteMessage(messageId: String, token: String): Resource<Unit>
    fun getUnreadCount(accountId: String): Flow<Int>
}