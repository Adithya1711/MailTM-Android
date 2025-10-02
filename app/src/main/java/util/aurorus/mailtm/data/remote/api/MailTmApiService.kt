// data/remote/api/MailTmApiService.kt
package util.aurorus.mailtm.data.remote.api

import retrofit2.Response
import retrofit2.http.*
import util.aurorus.mailtm.data.remote.dto.*

interface MailTmApiService {

    @GET("domains")
    suspend fun getDomains(
        @Query("page") page: Int = 1
    ): DomainsResponse

    @POST("accounts")
    suspend fun createAccount(
        @Body request: CreateAccountRequest
    ): AccountDto

    @POST("token")
    suspend fun login(
        @Body request: LoginRequest
    ): TokenResponse

    @GET("accounts/{id}")
    suspend fun getAccount(
        @Path("id") accountId: String,
        @Header("Authorization") token: String
    ): AccountDto

    @DELETE("accounts/{id}")
    suspend fun deleteAccount(
        @Path("id") accountId: String,
        @Header("Authorization") token: String
    ): Response<Unit>

    @GET("messages")
    suspend fun getMessages(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 1
    ): MessagesResponse

    @GET("messages/{id}")
    suspend fun getMessage(
        @Path("id") messageId: String,
        @Header("Authorization") token: String
    ): MessageDetailDto

    @PATCH("messages/{id}")
    suspend fun markAsSeen(
        @Path("id") messageId: String,
        @Header("Authorization") token: String,
        @Body body: Map<String, Boolean> = mapOf("seen" to true)
    ): MessageDetailDto

    @DELETE("messages/{id}")
    suspend fun deleteMessage(
        @Path("id") messageId: String,
        @Header("Authorization") token: String
    ): Response<Unit>
}