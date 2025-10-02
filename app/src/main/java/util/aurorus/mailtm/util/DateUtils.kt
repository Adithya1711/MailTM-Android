// util/DateUtils.kt
package util.aurorus.mailtm.util

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    private val iso8601Format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.getDefault())
    private val displayFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())

    fun formatMessageDate(dateString: String): String {
        return try {
            val date = iso8601Format.parse(dateString) ?: return dateString
            val now = Calendar.getInstance()
            val messageDate = Calendar.getInstance().apply { time = date }

            when {
                now.get(Calendar.YEAR) == messageDate.get(Calendar.YEAR) &&
                        now.get(Calendar.DAY_OF_YEAR) == messageDate.get(Calendar.DAY_OF_YEAR) -> {
                    timeFormat.format(date)
                }
                now.get(Calendar.YEAR) == messageDate.get(Calendar.YEAR) -> {
                    dateFormat.format(date)
                }
                else -> {
                    displayFormat.format(date)
                }
            }
        } catch (e: Exception) {
            dateString
        }
    }

    fun formatFullDate(dateString: String): String {
        return try {
            val date = iso8601Format.parse(dateString) ?: return dateString
            displayFormat.format(date)
        } catch (e: Exception) {
            dateString
        }
    }
}