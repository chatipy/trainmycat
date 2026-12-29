package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.flow.Flow
import java.net.ConnectException

class CatTrainingRepository(
    private val catDao: CatProfileDao,
    private val milestoneDao: MilestoneDao,
    private val noteDao: VeterinaryNoteDao,
    private val chatDao: ChatMessageDao
) {
    // --- Database Exposure ---
    val catProfileFlow: Flow<CatProfileItem?> = catDao.getProfileFlow()
    val allMilestonesFlow: Flow<List<MilestoneItem>> = milestoneDao.getAllMilestonesFlow()
    val allNotesFlow: Flow<List<VeterinaryNoteItem>> = noteDao.getAllNotesFlow()
    val allMessagesFlow: Flow<List<ChatMessageItem>> = chatDao.getAllMessagesFlow()

    suspend fun saveProfile(profile: CatProfileItem) {
        catDao.saveProfile(profile)
    }

    suspend fun saveMilestone(chapterId: String, stepId: String, isCompleted: Boolean) {
        val id = "${chapterId}_${stepId}"
        milestoneDao.saveMilestone(MilestoneItem(id, chapterId, stepId, isCompleted))
    }

    suspend fun saveNote(note: VeterinaryNoteItem) {
        noteDao.saveNote(note)
    }

    suspend fun deleteNote(note: VeterinaryNoteItem) {
        noteDao.deleteNote(note)
    }

    suspend fun insertChatMessage(sender: String, text: String) {
        chatDao.insertMessage(ChatMessageItem(sender = sender, messageText = text))
    }

    suspend fun clearChatHistory() {
        chatDao.clearHistory()
    }

    suspend fun clearAllMilestones() {
        milestoneDao.clearAllMilestones()
    }

    // --- Gemini API Support ---
    suspend fun askVeterinaryAI(prompt: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        
        // 1. Fallback indicator checks
        val isKeyMissing = apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY" || apiKey.startsWith("MY_")
        
        if (isKeyMissing) {
            Log.w("CatTrainingRepo", "Gemini API key is blank or placeholder. Using expert offline veterinarian database.")
            return generateExpertOfflineResponse(prompt)
        }

        // 2. Build the structural body
        val systemMessage = "You are Dr. Mitun Sarkar, a compassionate, highly experienced feline behavioral veterinarian (DVM). Always provide friendly, scientifically-grounded, positive-reinforcement based feline training advice. Include a distinct '🩺 Dr. Mitun Sarkar\\'s Vet Tip' section."
        
        val requestBody = GeminiGenerateContentRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(GeminiPart(text = prompt))
                )
            ),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = systemMessage))
            )
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, requestBody)
            val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            
            if (!responseText.isNullOrBlank()) {
                responseText
            } else {
                "🩺 Dr. Mitun Sarkar says: 'I received your query about cat behavior but couldn't generate a text response. Please ensure your request contains behavioral keywords like biting, scratching, litter training, or social introduction.'"
            }
        } catch (e: Exception) {
            Log.e("CatTrainingRepo", "Gemini call failed, employing offline database fallback", e)
            val errorMessage = e.message ?: "Unknown error"
            // If connection failure or key problems, default gracefully to high-quality vet advice
            val localResponse = generateExpertOfflineResponse(prompt)
            if (e is ConnectException) {
                "$localResponse\n\n*(Note: Showing offline veterinary guidance due to connectivity status)*"
            } else {
                localResponse
            }
        }
    }

    private fun generateExpertOfflineResponse(prompt: String): String {
        val query = prompt.lowercase()
        return when {
            query.contains("litter") || query.contains("box") || query.contains("pee") || query.contains("poop") || query.contains("accident") -> {
                """
                🩺 **Dr. Mitun Sarkar (Veterinarian DVM) says:**
                
                It sounds like you need help with **Litter Box Behavior**. Elimination problems are one of the most common feline vet visits, but they are highly fixable!
                
                ### Action Plan:
                1. **Exclude Medical Causes First**: Take your cat to a local physical vet to check for a UTI (Urinary Tract Infection) or bladder stones. Pain during peeing causes box avoidance.
                2. **Rule of Boxes**: Ensure you have $1.5$ boxes per cat (i.e., if you have 1 cat, you need **2 boxes** in different rooms).
                3. **Ditch the Covers**: Many cats feel trapped in hooded, covered litter boxes. Choose wide, open-top bins.
                4. **Unscented, Fine Clumping Litter**: Avoid floral-scented litters. Cats' noses are incredibly delicate.
                
                🩺 **Dr. Mitun Sarkar's Vet Tip:** 
                *Always scoop twice daily! If the box is not clean, they will find your soft rug or clean laundry basket as an alternative. Use enzyme cleaners like Nature's Miracle on any accident areas to completely destroy the scent marker.*
                """.trimIndent()
            }
            query.contains("bite") || query.contains("biting") || query.contains("scratch") || query.contains("cheat") || query.contains("couch") || query.contains("furniture") -> {
                """
                🩺 **Dr. Mitun Sarkar (Veterinarian DVM) says:**
                
                Let's address **Aggressive Scratching or Biting behavior**! Scratching surfaces and hunting are essential mechanical and emotional desires for your cat.
                
                ### Action Plan:
                1. **Redirect Scratching**: Put massive vertical sisal posts right next to the furniture they like to claw. Ensure they do not wobble.
                2. **Use Deterrents**: Apply temporary double-stick training tape on couch corners. They hate sticky tactile feelings.
                3. **Hands Are Not Toys**: Never let your kitten chase or play-bite your fingers. Use long fishing-pole style wand toys to keep play far from your skin.
                4. **Freeze & Ignore**: If they bite, shout a high-pitched 'OW!' and immediately walk away for 5 minutes. Negative punishment (withdrawing attention) works wonders!
                
                🩺 **Dr. Mitun Sarkar's Vet Tip:** 
                *Never hit or spray your cat with water. It does not teach them not to do the behavior; it only teaches them to fear you and scratch when you leave the room.*
                """.trimIndent()
            }
            query.contains("meow") || query.contains("night") || query.contains("sleep") || query.contains("wake") -> {
                """
                🩺 **Dr. Mitun Sarkar (Veterinarian DVM) says:**
                
                Is your cat **keeping you awake at night**? Crepuscular animals are naturally active during dusk and dawn, but they can adapt to our sleep cycle!
                
                ### Action Plan:
                1. **The 'Hunt, Catch, Groom, Sleep' Loop**: Engage in a heavy 15-minute wand play session right before midnight. Immediately feed them a hearty dinner directly after. This cues their natural digest-and-sleep cycle.
                2. **Deploy Puzzle Feeders**: Put dry kibble in rolling puzzle toys so they 'hunt' for food quietly during 3 AM.
                3. **Absolute Ignoring**: If you talk, cuddle, or feed them when they meow at your bedroom door, you have rewarded the behavior. Even shouting 'No!' is attention. Ignore them completely.
                
                🩺 **Dr. Mitun Sarkar's Vet Tip:** 
                *Do not open your door! Invest in a white-noise machine or earplugs for a week. Once they learn meowing achieves exactly zero results, the nighttime concerts will cease.*
                """.trimIndent()
            }
            query.contains("introduce") || query.contains("other cat") || query.contains("new cat") || query.contains("fight") || query.contains("hiss") -> {
                """
                🩺 **Dr. Mitun Sarkar (Veterinarian DVM) says:**
                
                Introducing **new cats** must be done slowly. Cats are territorial, and a rushed introduction can result in permanent lifetime hostility.
                
                ### Action Plan:
                1. **Separate Rooms**: Keep the new cat in a sanctuary bedroom with food, litter, and water. Do not let them see each other yet.
                2. **Scent Swapping**: Rub a towel on Cat A's cheeks, then place it under Cat B's food dish. Let them associate the sibling's scent with tasty food!
                3. **Feed Through Door**: Feed both cats their dinners at the same time, on opposite sides of the closed door. They will eat while smelling each other.
                4. **First Visuals**: Use a screen gate or open the door a crack. Give extra premium wet food and liquid cat treats. If they hiss, close the door and take a step back.
                
                🩺 **Dr. Mitun Sarkar's Vet Tip:** 
                *Patience is key! This process can take anywhere from 10 days to 2 months. Never rush them. Letting them 'fight it out' is an absolute myth and creates severe neurological trauma.*
                """.trimIndent()
            }
            query.contains("food") || query.contains("diet") || query.contains("water") || query.contains("eat") || query.contains("fat") || query.contains("weight") -> {
                """
                🩺 **Dr. Mitun Sarkar (Veterinarian DVM) says:**
                
                Let's discuss **Nutrition and Hydration**! Cats are obligate carnivores, meaning they require animal tissue nutrients (like taurine) to survive.
                
                ### Action Plan:
                1. **Increase Wet Food**: Canned wet food provides water. Domestic cats have low thirst drives and often suffer chronic mild dehydration on dry kibble alone.
                2. **Moving Water**: Cats prefer running water over standing bowls. Buy a ceramic or stainless-steel triple-filtering pet fountain.
                3. **Keep Food & Water Separate**: In nature, cats hunt away from watering holes, which might be contaminated by carcasses. Place the water fountain in a different room than their food bowls.
                
                🩺 **Dr. Mitun Sarkar's Vet Tip:** 
                *Measure their calories! Over 50% of domestic felines are clinically obese. Ask your vet for their exact RER (Resting Energy Requirement) based on age, weight, and spay/neuter status.*
                """.trimIndent()
            }
            else -> {
                """
                🩺 **Welcome to Train My Cat, I am Dr. Mitun Sarkar!**
                
                I'm ready to answer any questions regarding cat training, litter training, grooming desensitization, clicker target instructions, clicking protocols, physical wellness, or dietary issues.
                
                Here are some popular topics you can ask me about:
                - *"How can I clicker train a kitten to sit?"*
                - *"Why is my cat peeing on my bathroom bath mat?"*
                - *"What to do when my kitten attacks my ankles?"*
                - *"Tips for getting my cat comfortable in their carrying crate."*
                
                Feel free to state your issue and I will provide expert positive veterinary guidance!
                """.trimIndent()
            }
        }
    }
}
