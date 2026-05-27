import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderName: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isMine: Boolean, // True if I sent it, False if I received it
    val status: String = "PENDING"
)