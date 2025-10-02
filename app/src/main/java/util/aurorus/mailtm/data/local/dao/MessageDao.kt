// data/local/dao/MessageDao.kt
package util.aurorus.mailtm.data.local.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import util.aurorus.mailtm.data.local.entity.MessageEntity

@Dao
interface MessageDao {

    @Query("SELECT * FROM messages WHERE accountId = :accountId AND isDeleted = 0 ORDER BY createdAt DESC")
    fun getMessagesByAccount(accountId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE id = :messageId")
    suspend fun getMessageById(messageId: String): MessageEntity?

    @Query("SELECT * FROM messages WHERE id = :messageId")
    fun getMessageByIdFlow(messageId: String): Flow<MessageEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)

    @Update
    suspend fun updateMessage(message: MessageEntity)

    @Query("UPDATE messages SET seen = 1 WHERE id = :messageId")
    suspend fun markAsSeen(messageId: String)

    @Delete
    suspend fun deleteMessage(message: MessageEntity)

    @Query("DELETE FROM messages WHERE accountId = :accountId")
    suspend fun deleteMessagesByAccount(accountId: String)

    @Query("DELETE FROM messages WHERE id = :messageId")
    suspend fun deleteMessageById(messageId: String)

    @Query("SELECT COUNT(*) FROM messages WHERE accountId = :accountId AND seen = 0 AND isDeleted = 0")
    fun getUnreadCount(accountId: String): Flow<Int>
}