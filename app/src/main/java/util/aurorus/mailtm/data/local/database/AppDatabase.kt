// data/local/database/AppDatabase.kt
package util.aurorus.mailtm.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import util.aurorus.mailtm.data.local.Converters
import util.aurorus.mailtm.data.local.dao.AccountDao
import util.aurorus.mailtm.data.local.dao.MessageDao
import util.aurorus.mailtm.data.local.entity.AccountEntity
import util.aurorus.mailtm.data.local.entity.MessageEntity

@Database(
    entities = [AccountEntity::class, MessageEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun messageDao(): MessageDao
}