package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- 1. Entities ---

@Entity(tableName = "cat_profile")
data class CatProfileItem(
    @PrimaryKey val id: Int = 1, // Single active pet profile for simplicity
    val name: String,
    val ageMonths: Int,
    val breed: String,
    val energyLevel: String = "Medium", // "Low", "Medium", "High"
    val behaviorFocus: String = "Litter Box Training"
)

@Entity(tableName = "training_milestones")
data class MilestoneItem(
    @PrimaryKey val id: String, // format: "chapterId_stepId"
    val chapterId: String,
    val stepId: String,
    val isCompleted: Boolean,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "veterinary_notes")
data class VeterinaryNoteItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val category: String, // e.g. "Litter", "Clicker", "Diet", "Behavior"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String, // "user" or "vet"
    val messageText: String,
    val timestamp: Long = System.currentTimeMillis()
)

// --- 2. DAOs ---

@Dao
interface CatProfileDao {
    @Query("SELECT * FROM cat_profile WHERE id = 1 LIMIT 1")
    fun getProfileFlow(): Flow<CatProfileItem?>

    @Query("SELECT * FROM cat_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileDirect(): CatProfileItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: CatProfileItem)
}

@Dao
interface MilestoneDao {
    @Query("SELECT * FROM training_milestones")
    fun getAllMilestonesFlow(): Flow<List<MilestoneItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveMilestone(milestone: MilestoneItem)

    @Query("DELETE FROM training_milestones")
    suspend fun clearAllMilestones()
}

@Dao
interface VeterinaryNoteDao {
    @Query("SELECT * FROM veterinary_notes ORDER BY createdAt DESC")
    fun getAllNotesFlow(): Flow<List<VeterinaryNoteItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveNote(note: VeterinaryNoteItem)

    @Delete
    suspend fun deleteNote(note: VeterinaryNoteItem)
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessagesFlow(): Flow<List<ChatMessageItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageItem)

    @Query("DELETE FROM chat_messages")
    suspend fun clearHistory()
}
