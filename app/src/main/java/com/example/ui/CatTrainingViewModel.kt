package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CatTrainingViewModel(
    application: Application,
    private val repository: CatTrainingRepository
) : AndroidViewModel(application) {

    // --- State Expositions ---
    val activeTab = MutableStateFlow(0) // 0: Guides, 1: Ask Vet, 2: My Cat, 3: Saved Tips
    val selectedChapterId = MutableStateFlow<String?>(null)

    private val prefs = application.getSharedPreferences("cat_academy_settings", android.content.Context.MODE_PRIVATE)
    val isDarkMode = MutableStateFlow(prefs.getBoolean("is_dark_mode", false))
    val appLanguage = MutableStateFlow(prefs.getString("app_language", "en") ?: "en")

    fun toggleDarkMode() {
        val nextValue = !isDarkMode.value
        isDarkMode.value = nextValue
        prefs.edit().putBoolean("is_dark_mode", nextValue).apply()
    }

    fun toggleLanguage() {
        val nextValue = if (appLanguage.value == "en") "bn" else "en"
        appLanguage.value = nextValue
        prefs.edit().putString("app_language", nextValue).apply()
    }

    // DB backed flows
    val catProfile = repository.catProfileFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val milestones = repository.allMilestonesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val savedNotes = repository.allNotesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val chatMessages = repository.allMessagesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // UI Input States
    val chatInput = MutableStateFlow("")
    val isChatLoading = MutableStateFlow(false)

    // Notes Input States
    val noteTitleInput = MutableStateFlow("")
    val noteContentInput = MutableStateFlow("")
    val noteCategoryInput = MutableStateFlow("Behavior")

    // Profile Edit States (For toggling edit mode)
    val isEditingProfile = MutableStateFlow(false)
    val editName = MutableStateFlow("")
    val editAgeMonths = MutableStateFlow("")
    val editBreed = MutableStateFlow("")
    val editEnergy = MutableStateFlow("Medium")
    val editFocus = MutableStateFlow("Litter Box Training")

    init {
        // Initialize with default data if empty
        viewModelScope.launch(Dispatchers.IO) {
            // Check if profile exists, if not, write a default cute one
            val currentProfile = repository.catProfileFlow.first()
            if (currentProfile == null) {
                repository.saveProfile(
                    CatProfileItem(
                        id = 1,
                        name = "Milo",
                        ageMonths = 4,
                        breed = "Domestic Shorthair",
                        energyLevel = "High",
                        behaviorFocus = "Clicker Training"
                    )
                )
            }

            // Check if chat history is empty, if so, load welcome text
            val currentChat = repository.allMessagesFlow.first()
            if (currentChat.isEmpty()) {
                repository.insertChatMessage(
                    sender = "vet",
                    text = "Hello! I am Dr. Mitun Sarkar, your pocket feline behavioral specialist. 🐾\nWhat training or behavioral puzzles can I solve for you and your kitty today?"
                )
            }
            
            // Insert standard note hints if empty
            val currentNotes = repository.allNotesFlow.first()
            if (currentNotes.isEmpty()) {
                repository.saveNote(
                    VeterinaryNoteItem(
                        title = "Dr. Mitun Sarkar's Golden Rule",
                        content = "Felines learn through association & reward, never volume. A click and a treat within 1 second of action is 100x more powerful than raising your voice.",
                        category = "Clicker"
                    )
                )
                repository.saveNote(
                    VeterinaryNoteItem(
                        title = "Litter Box Separation",
                        content = "Always keep the feeding station at least 6 feet away from their litter box. In nature, cats would never eliminate near their carcass hunting and eating territory.",
                        category = "Litter"
                    )
                )
            }
        }
    }

    // --- Actions ---

    fun selectChapter(chapterId: String?) {
        selectedChapterId.value = chapterId
    }

    fun toggleMilestone(chapterId: String, stepId: String, isChecked: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveMilestone(chapterId, stepId, isChecked)
        }
    }

    fun toggleProfileEdit() {
        val current = catProfile.value
        if (!isEditingProfile.value && current != null) {
            editName.value = current.name
            editAgeMonths.value = current.ageMonths.toString()
            editBreed.value = current.breed
            editEnergy.value = current.energyLevel
            editFocus.value = current.behaviorFocus
        }
        isEditingProfile.value = !isEditingProfile.value
    }

    fun saveEditedProfile() {
        viewModelScope.launch(Dispatchers.IO) {
            val age = editAgeMonths.value.toIntOrNull() ?: 3
            repository.saveProfile(
                CatProfileItem(
                    id = 1,
                    name = editName.value.ifBlank { "Milo" },
                    ageMonths = age,
                    breed = editBreed.value.ifBlank { "Domestic Shorthair" },
                    energyLevel = editEnergy.value,
                    behaviorFocus = editFocus.value
                )
            )
            isEditingProfile.value = false
        }
    }

    fun sendChatMessage() {
        val text = chatInput.value.trim()
        if (text.isEmpty() || isChatLoading.value) return

        chatInput.value = ""
        isChatLoading.value = true

        viewModelScope.launch {
            // Write User message to Room database
            repository.insertChatMessage("user", text)

            // Consult Gemini API
            val response = repository.askVeterinaryAI(text)

            // Write Doctor response to Room database
            repository.insertChatMessage("vet", response)
            isChatLoading.value = false
        }
    }

    fun clearChatMessages() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearChatHistory()
            repository.insertChatMessage(
                sender = "vet",
                text = "Hello! I am Dr. Mitun Sarkar, DVM. Chat history cleared. What feline training challenges or questions can I assist you with now?"
            )
        }
    }

    fun createCustomNote() {
        val title = noteTitleInput.value.trim()
        val content = noteContentInput.value.trim()
        if (title.isEmpty() || content.isEmpty()) return

        viewModelScope.launch(Dispatchers.IO) {
            repository.saveNote(
                VeterinaryNoteItem(
                    title = title,
                    content = content,
                    category = noteCategoryInput.value
                )
            )
            noteTitleInput.value = ""
            noteContentInput.value = ""
        }
    }

    fun saveVetResponseAsNote(title: String, content: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveNote(
                VeterinaryNoteItem(
                    title = title,
                    content = content,
                    category = "AI Vet Tips"
                )
            )
        }
    }

    fun deleteNote(note: VeterinaryNoteItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteNote(note)
        }
    }

    fun resetAllAppProgress() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearAllMilestones()
        }
    }

    // --- Factory ---
    companion object {
        fun provideFactory(
            application: Application,
            repository: CatTrainingRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(CatTrainingViewModel::class.java)) {
                    return CatTrainingViewModel(application, repository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
}
