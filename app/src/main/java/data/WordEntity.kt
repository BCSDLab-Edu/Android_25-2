package data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity (tableName = "word_table")
data class WordEntity(
    @PrimaryKey (autoGenerate = true)
    val id: Int = 0,
    val word: String,
    val meaning: String,
    val imagePath: String
)