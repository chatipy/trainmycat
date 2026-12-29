package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.CatTrainingViewModel
import com.example.ui.components.CatGraphicSelector
import com.example.ui.components.VetCatIllustration
import com.example.ui.theme.CatAcademyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize local SQLite Room database and repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = CatTrainingRepository(
            catDao = database.catProfileDao(),
            milestoneDao = database.milestoneDao(),
            noteDao = database.veterinaryNoteDao(),
            chatDao = database.chatMessageDao()
        )

        setContent {
            // Attach ViewModel supplying Factory
            val viewModel: CatTrainingViewModel = viewModel(
                factory = CatTrainingViewModel.provideFactory(this.application, repository)
            )
            val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

            CatAcademyTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(viewModel)
                }
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: CatTrainingViewModel) {
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val catProfileOpt by viewModel.catProfile.collectAsStateWithLifecycle()
    val lang by viewModel.appLanguage.collectAsStateWithLifecycle()
    val selectedChapterId by viewModel.selectedChapterId.collectAsStateWithLifecycle()

    val isBackEnabled = selectedChapterId != null || activeTab != 0
    androidx.activity.compose.BackHandler(enabled = isBackEnabled) {
        if (selectedChapterId != null) {
            viewModel.selectChapter(null)
        } else if (activeTab != 0) {
            viewModel.activeTab.value = 0
        }
    }
    
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("main_scaffold"),
        topBar = {
            val isDark by viewModel.isDarkMode.collectAsStateWithLifecycle()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(64.dp)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.primary, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "T",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Text(
                        text = AppTranslations.getString("app_name", lang),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Language Toggle Button
                    TextButton(
                        onClick = { viewModel.toggleLanguage() },
                        modifier = Modifier.testTag("language_toggle_btn")
                    ) {
                        Text(
                            text = if (lang == "en") "বাংলা" else "EN",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    IconButton(
                        onClick = { viewModel.toggleDarkMode() },
                        modifier = Modifier.testTag("theme_toggle_btn")
                    ) {
                        Text(
                            text = if (isDark) "☀️" else "🌙",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bottom_nav_bar"),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { viewModel.activeTab.value = 0 },
                    icon = { Icon(Icons.Default.Star, contentDescription = "Guides") },
                    label = { Text(AppTranslations.getString("guides", lang), style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier.testTag("tab_guides")
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { viewModel.activeTab.value = 1 },
                    icon = { Icon(Icons.Default.Favorite, contentDescription = "Ask Vet") },
                    label = { Text(AppTranslations.getString("ask_vet_ai", lang), style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier.testTag("tab_chart")
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { viewModel.activeTab.value = 2 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "My Cat") },
                    label = { Text(AppTranslations.getString("profile", lang), style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier.testTag("tab_profile")
                )
                NavigationBarItem(
                    selected = activeTab == 3,
                    onClick = { viewModel.activeTab.value = 3 },
                    icon = { Icon(Icons.Default.Create, contentDescription = "Vet Notes") },
                    label = { Text(AppTranslations.getString("logs_tips", lang), style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier.testTag("tab_tips")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                0 -> GuidesTabScreen(viewModel)
                1 -> AskVetTabScreen(viewModel)
                2 -> MyCatTabScreen(viewModel)
                3 -> SavedTipsTabScreen(viewModel)
            }
        }
    }
}

// ==========================================
// SCREEN 1: Vet Training Guides
// ==========================================
@Composable
fun GuidesTabScreen(viewModel: CatTrainingViewModel) {
    val selectedChapterId by viewModel.selectedChapterId.collectAsStateWithLifecycle()
    val milestones by viewModel.milestones.collectAsStateWithLifecycle()
    val lang by viewModel.appLanguage.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = selectedChapterId,
        transitionSpec = {
            fadeIn() togetherWith fadeOut()
        },
        label = "chapter_transition"
    ) { chapterId ->
        if (chapterId == null) {
            ChaptersList(
                viewModel = viewModel,
                completedMilestones = milestones,
                lang = lang
            )
        } else {
            val chapters = AppTranslations.getChapters(lang)
            val chapter = chapters.firstOrNull { it.id == chapterId }
            if (chapter != null) {
                ChapterDetail(
                    viewModel = viewModel,
                    chapter = chapter,
                    completedMilestones = milestones,
                    lang = lang
                )
            }
        }
    }
}

@Composable
fun ChaptersList(
    viewModel: CatTrainingViewModel,
    completedMilestones: List<MilestoneItem>,
    lang: String
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(screenHorizontalPadding())
            .testTag("chapters_list"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Hero Welcome Card with custom illustration
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .testTag("welcome_hero"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.3f)
                            .padding(end = 8.dp)
                    ) {
                        Text(
                            text = AppTranslations.getString("academy_lessons", lang),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = AppTranslations.getString("hero_description", lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(0.7f)
                            .height(130.dp)
                    ) {
                        VetCatIllustration(Modifier.fillMaxSize())
                    }
                }
            }
        }

        item {
            Text(
                text = AppTranslations.getString("course_curriculum", lang),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        items(AppTranslations.getChapters(lang)) { chapter ->
            val totalSteps = chapter.steps.size
            val completedCount = completedMilestones.count { it.chapterId == chapter.id && it.isCompleted }
            val progressPercentage = if (totalSteps > 0) (completedCount.toFloat() / totalSteps) else 0f

            Card(
                onClick = { viewModel.selectChapter(chapter.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chapter_${chapter.id}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(4.dp)
                    ) {
                        CatGraphicSelector(type = chapter.graphicType, modifier = Modifier.fillMaxSize())
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = chapter.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = chapter.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Badge(
                                containerColor = if (chapter.difficulty == "Easy" || chapter.difficulty == "সহজ") Color(110, 195, 110)
                                                 else if (chapter.difficulty == "Medium" || chapter.difficulty == "মাঝারি") MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                                 else Color(210, 100, 100)
                            ) {
                                Text(
                                    chapter.difficulty, 
                                    color = Color.White, 
                                    style = MaterialTheme.typography.bodySmall, 
                                    modifier = Modifier.padding(horizontal = 4.getHorizontalDP(), vertical = 2.dp)
                                )
                            }
                            Text(
                                "⌛ ${chapter.duration}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            LinearProgressIndicator(
                                progress = { progressPercentage },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "${(progressPercentage * 100).toInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChapterDetail(
    viewModel: CatTrainingViewModel,
    chapter: TrainingChapter,
    completedMilestones: List<MilestoneItem>,
    lang: String
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(screenHorizontalPadding())
            .testTag("chapter_detail_${chapter.id}")
    ) {
        // Flat Back Button
        TextButton(
            onClick = { viewModel.selectChapter(null) },
            modifier = Modifier.padding(vertical = 4.dp),
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = AppTranslations.getString("back", lang))
            Spacer(modifier = Modifier.width(4.dp))
            Text(AppTranslations.getString("back_to_guides", lang), fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Header Illustration Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            CatGraphicSelector(type = chapter.graphicType, modifier = Modifier.fillMaxHeight())
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = chapter.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = chapter.subtitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = chapter.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Dr. Emily Advice Box
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Favorite, 
                        contentDescription = "Vet Advice", 
                        tint = MaterialTheme.colorScheme.primary, 
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        AppTranslations.getString("emily_prescription", lang),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = chapter.vetQuote,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = AppTranslations.getString("training_milestones", lang),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = AppTranslations.getString("mark_as_success_desc", lang),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        chapter.steps.forEachIndexed { index, step ->
            val milestoneKey = "${chapter.id}_${step.id}"
            val isCompleted = completedMilestones.any { it.id == milestoneKey && it.isCompleted }

            Card(
                modifier = Modifier
                    .fillPrimaryKeyItem()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) 
                                     else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    width = 1.dp, 
                    color = if (isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) 
                            else MaterialTheme.colorScheme.outlineVariant
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Checkbox(
                            checked = isCompleted,
                            onCheckedChange = { checked ->
                                viewModel.toggleMilestone(chapter.id, step.id, checked)
                            },
                            modifier = Modifier.testTag("step_check_${step.id}")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${AppTranslations.getString("step_label", lang)} ${index + 1}: ${step.title}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = step.instruction,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Tip box inside step
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "${AppTranslations.getString("clinical_tip", lang)}${step.vetTip}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(40.dp))
    }
}

// ==========================================
// SCREEN 2: Ask Vet (AI Consultation Chat)
// ==========================================
@Composable
fun AskVetTabScreen(viewModel: CatTrainingViewModel) {
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val chatInput by viewModel.chatInput.collectAsStateWithLifecycle()
    val isChatLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()
    val lang by viewModel.appLanguage.collectAsStateWithLifecycle()
    
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current

    // Scoll to bottom on new messages
    LaunchedEffect(messages.size, isChatLoading) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ask_vet_screen")
    ) {
        // Doctor header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.primary, shape = CircleShape)
                        .padding(2.dp)
                ) {
                    VetCatIllustration(Modifier.fillMaxSize())
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        if (lang == "bn") "ডাঃ মিঠুন সরকার, ডিভিএম" else "Dr. Mitun Sarkar, DVM",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color(110, 195, 110), shape = CircleShape)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            if (lang == "bn") "অনলাইন আচরণ বিশেষজ্ঞ" else "Online Feline Specialist",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
            
            // Clear history button
            IconButton(
                onClick = { viewModel.clearChatMessages() },
                modifier = Modifier.testTag("clear_chat_button")
            ) {
                Icon(
                    Icons.Default.Delete, 
                    contentDescription = AppTranslations.getString("clear", lang), 
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }

        // Messages scrolling viewport
        Box(modifier = Modifier.weight(1f)) {
            if (messages.isEmpty() && !isChatLoading) {
                EmptyChatPlaceholder(lang, onSuggestionClick = { suggestion ->
                    viewModel.chatInput.value = suggestion
                    viewModel.sendChatMessage()
                })
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(messages) { message ->
                        ChatBubble(message, lang, onSaveRequest = { title, content ->
                            viewModel.saveVetResponseAsNote(title, content)
                        })
                    }

                    if (isChatLoading) {
                        item {
                            DotTypingIndicator(lang)
                        }
                    }
                }
            }
        }

        // Send workspace row at bottom
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = chatInput,
                onValueChange = { viewModel.chatInput.value = it },
                placeholder = { Text(AppTranslations.getString("ask_placeholder", lang)) },
                modifier = Modifier
                    .weight(1f)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .testTag("chat_text_field"),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                textStyle = MaterialTheme.typography.bodyMedium,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(
                    onSend = { 
                        viewModel.sendChatMessage()
                        focusManager.clearFocus()
                    }
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = { 
                    viewModel.sendChatMessage()
                    focusManager.clearFocus()
                },
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                            )
                        ),
                        shape = CircleShape
                    )
                    .testTag("send_message_button")
            ) {
                Icon(
                    Icons.Default.Send, 
                    contentDescription = "Send", 
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

fun parseMarkdown(text: String): AnnotatedString {
    return buildAnnotatedString {
        val lines = text.split("\n")
        lines.forEachIndexed { lineIndex, line ->
            var currentLine = line
            // Check for list bullet points
            if (currentLine.trim().startsWith("* ") || currentLine.trim().startsWith("- ")) {
                append("  • ")
                currentLine = currentLine.trim().substring(2)
            } else if (currentLine.trim().startsWith("### ")) {
                currentLine = currentLine.trim().substring(4)
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(currentLine)
                }
                if (lineIndex < lines.size - 1) {
                    append("\n")
                }
                return@forEachIndexed
            }
            
            // Now parse bold (**bold**) and italics (*italics*) in this line
            var i = 0
            while (i < currentLine.length) {
                if (currentLine.startsWith("**", i)) {
                    val end = currentLine.indexOf("**", i + 2)
                    if (end != -1) {
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(currentLine.substring(i + 2, end))
                        }
                        i = end + 2
                    } else {
                        append("**")
                        i += 2
                    }
                } else if (currentLine.startsWith("*", i)) {
                    val end = currentLine.indexOf("*", i + 1)
                    if (end != -1) {
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(currentLine.substring(i + 1, end))
                        }
                        i = end + 1
                    } else {
                        append("*")
                        i += 1
                    }
                } else {
                    append(currentLine[i].toString())
                    i++
                }
            }
            if (lineIndex < lines.size - 1) {
                append("\n")
            }
        }
    }
}

@Composable
fun EmptyChatPlaceholder(lang: String, onSuggestionClick: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(screenHorizontalPadding())
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.size(120.dp)) {
            VetCatIllustration(Modifier.fillMaxSize())
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            AppTranslations.getString("pocket_vet_title", lang),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            AppTranslations.getString("pocket_vet_desc", lang),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = if (lang == "bn") "পরামর্শের জন্য আলতো চাপুন:" else "Tap a suggestion to ask:",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        val suggestions = if (lang == "bn") {
            listOf(
                "আমার বিড়াল লিটার বক্সের বাইরে প্রস্রাব করছে কেন?",
                "আমার বিড়ালছানার কামড়ানো কীভাবে বন্ধ করব?",
                "আমার বিড়াল সারারাত মিউ মিউ করে কেন?",
                "নতুন বিড়ালের সাথে পুরানো বিড়ালের পরিচয় কীভাবে করাব?",
                "বিড়ালের সঠিক খাদ্য ও পুষ্টি কেমন হওয়া উচিত?"
            )
        } else {
            listOf(
                "Why is my cat peeing outside the litter box?",
                "How do I stop my kitten from biting my hands?",
                "Why does my cat keep meowing all night?",
                "How do I introduce a new cat to my household?",
                "What is the healthiest diet and water routine for a cat?"
            )
        }
        
        suggestions.forEach { suggestion ->
            Card(
                onClick = { onSuggestionClick(suggestion) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.PlayArrow,
                        contentDescription = "Suggestion",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = suggestion,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ChatBubble(
    message: ChatMessageItem,
    lang: String,
    onSaveRequest: (title: String, content: String) -> Unit
) {
    val isUser = message.sender == "user"
    val userGradient = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
        )
    )
    val vetGradient = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
        )
    )
    
    val bubbleShape = if (isUser) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
    } else {
        RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
    }

    var wasBookmarked by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape)
                    .padding(2.dp)
                    .align(Alignment.Top)
            ) {
                VetCatIllustration(Modifier.fillMaxSize())
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Box(
            modifier = Modifier
                .widthIn(max = 280.getHorizontalDP())
                .background(
                    brush = if (isUser) userGradient else vetGradient,
                    shape = bubbleShape
                )
                .border(
                    width = 1.dp,
                    color = if (isUser) Color.Transparent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    shape = bubbleShape
                )
                .padding(14.dp)
        ) {
            Column {
                Text(
                    text = parseMarkdown(message.messageText),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Render contextual "Save to Vet Notes" button on Dr. Emily's posts
                if (!isUser) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                if (!wasBookmarked) {
                                    val previewText = if (message.messageText.length > 40) message.messageText.take(40) + "..." else message.messageText
                                    val logPrefix = if (lang == "bn") "পরামর্শ" else "Consult"
                                    onSaveRequest("$logPrefix: $previewText", message.messageText)
                                    wasBookmarked = true
                                }
                            },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(
                                if (wasBookmarked) Icons.Default.Check else Icons.Default.Add,
                                contentDescription = "Bookmark tip",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                if (wasBookmarked) AppTranslations.getString("saved_to_logs", lang) else AppTranslations.getString("save_as_note", lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        if (isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f), CircleShape)
                    .align(Alignment.Top),
                contentAlignment = Alignment.Center
            ) {
                Text("🧑", fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun DotTypingIndicator(lang: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "dots")
    val dotAlpha1 by infiniteTransition.animateFloat(
        initialValue = 0.2f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(500, delayMillis = 0), RepeatMode.Reverse),
        label = "d1"
    )
    val dotAlpha2 by infiniteTransition.animateFloat(
        initialValue = 0.2f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(500, delayMillis = 150), RepeatMode.Reverse),
        label = "d2"
    )
    val dotAlpha3 by infiniteTransition.animateFloat(
        initialValue = 0.2f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(500, delayMillis = 300), RepeatMode.Reverse),
        label = "d3"
    )

    Row(
        modifier = Modifier
            .background(
                MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val typingText = if (lang == "bn") "ডাঃ মিঠুন সরকার উত্তর তৈরি করছেন " else "Dr. Mitun Sarkar is compiling answers "
        Text(typingText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box(modifier = Modifier.size(6.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = dotAlpha1), CircleShape))
        Box(modifier = Modifier.size(6.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = dotAlpha2), CircleShape))
        Box(modifier = Modifier.size(6.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = dotAlpha3), CircleShape))
    }
}

// ==========================================
// SCREEN 3: My Cat Profile & Academy Progress
// ==========================================
@Composable
fun MyCatTabScreen(viewModel: CatTrainingViewModel) {
    val catProfileOpt by viewModel.catProfile.collectAsStateWithLifecycle()
    val milestones by viewModel.milestones.collectAsStateWithLifecycle()
    val lang by viewModel.appLanguage.collectAsStateWithLifecycle()
    
    val isEditingProfile by viewModel.isEditingProfile.collectAsStateWithLifecycle()
    val editName by viewModel.editName.collectAsStateWithLifecycle()
    val editAgeMonths by viewModel.editAgeMonths.collectAsStateWithLifecycle()
    val editBreed by viewModel.editBreed.collectAsStateWithLifecycle()
    val editEnergy by viewModel.editEnergy.collectAsStateWithLifecycle()
    val editFocus by viewModel.editFocus.collectAsStateWithLifecycle()

    val totalAcademySteps = AppTranslations.getChapters(lang).sumOf { it.steps.size }
    val completedStepsCount = milestones.count { it.isCompleted }
    val overallMilestonePercentage = if (totalAcademySteps > 0) (completedStepsCount.toFloat() / totalAcademySteps) else 0f

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(screenHorizontalPadding())
            .testTag("profile_screen"),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = AppTranslations.getString("academy_enrollment", lang),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Cat patient bio card
        catProfileOpt?.let { cat ->

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cat_profile_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    if (isEditingProfile) {
                        // Editable Form
                        Text(AppTranslations.getString("edit_profile", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { viewModel.editName.value = it },
                            label = { Text(AppTranslations.getString("name_label", lang)) },
                            modifier = Modifier.fillMaxWidth().testTag("edit_name")
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = editAgeMonths,
                            onValueChange = { viewModel.editAgeMonths.value = it },
                            label = { Text("${AppTranslations.getString("age_label", lang)} (${AppTranslations.getString("months_old", lang).trim()})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = editBreed,
                            onValueChange = { viewModel.editBreed.value = it },
                            label = { Text(AppTranslations.getString("breed_label", lang)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Text("${AppTranslations.getString("energy_level", lang)}:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("Low", "Medium", "High").forEach { level ->
                                val active = editEnergy == level
                                val levelText = when (level) {
                                    "Low" -> if (lang == "bn") "কম" else "Low"
                                    "Medium" -> if (lang == "bn") "মাঝারি" else "Medium"
                                    "High" -> if (lang == "bn") "বেশি" else "High"
                                    else -> level
                                }
                                FilterChip(
                                    selected = active,
                                    onClick = { viewModel.editEnergy.value = level },
                                    label = { Text(levelText) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { viewModel.toggleProfileEdit() }) {
                                Text(AppTranslations.getString("cancel", lang))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(onClick = { viewModel.saveEditedProfile() }) {
                                Text(AppTranslations.getString("save_changes", lang))
                            }
                        }

                    } else {
                        // Display Mode
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(90.dp)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape)
                                    .padding(8.dp)
                            ) {
                                VetCatIllustration(Modifier.fillMaxSize())
                            }

                            Spacer(modifier = Modifier.width(20.dp))

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = cat.name,
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(
                                        onClick = { viewModel.toggleProfileEdit() },
                                        modifier = Modifier.size(24.dp).testTag("edit_profile_btn")
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = AppTranslations.getString("edit_profile", lang), modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                Text(
                                    text = "${AppTranslations.getString("breed_label", lang)}: ${cat.breed}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                                Text(
                                    text = "${AppTranslations.getString("age_label", lang)}: ${cat.ageMonths}${AppTranslations.getString("months_old", lang)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Divider(color = MaterialTheme.colorScheme.outlineVariant)

                        Spacer(modifier = Modifier.height(16.dp))

                        // Attributes chips Row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val energyDisplay = when (cat.energyLevel) {
                                "Low" -> if (lang == "bn") "কম" else "Low"
                                "Medium" -> if (lang == "bn") "মাঝারি" else "Medium"
                                "High" -> if (lang == "bn") "বেশি" else "High"
                                else -> cat.energyLevel
                            }

                            val focusDisplay = when (cat.behaviorFocus) {
                                "Litter Box Training" -> if (lang == "bn") "লিটার বক্স প্রশিক্ষণ" else "Litter Box Training"
                                "Socialization" -> if (lang == "bn") "সামাজিকীকরণ" else "Socialization"
                                "Leash Training" -> if (lang == "bn") "লিস প্রশিক্ষণ" else "Leash Training"
                                "Clicker Training" -> if (lang == "bn") "ক্লিকার প্রশিক্ষণ" else "Clicker Training"
                                else -> cat.behaviorFocus
                            }

                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(AppTranslations.getString("energy_level", lang).uppercase(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    Text(energyDisplay, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(AppTranslations.getString("focus_area", lang).uppercase(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                    Text(focusDisplay, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }

        // overall accomplishment panel
        Card(
            modifier = Modifier.fillMaxWidth().testTag("stats_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = AppTranslations.getString("training_stats", lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (lang == "bn") "ট্রেন মাই ক্যাটে সম্পন্ন ডায়েরি সমূহ:" else "Overall completed training items in Train My Cat:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val progressLabel = if (lang == "bn") {
                        "${totalAcademySteps}-এর মধ্যে ${completedStepsCount}টি বিদ্যায়তন সম্পন্ন"
                    } else {
                        "${completedStepsCount} of ${totalAcademySteps} Milestones reached"
                    }
                    Text(
                        text = progressLabel,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "${(overallMilestonePercentage * 100).toInt()}%",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { overallMilestonePercentage },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }

        // Reset progress panel
        Button(
            onClick = { viewModel.resetAllAppProgress() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .testTag("reset_progress_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Warning, contentDescription = "Reset")
            Spacer(modifier = Modifier.width(8.dp))
            Text(AppTranslations.getString("reset_progress", lang), fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// ==========================================
// SCREEN 4: Vet Logs & Saved Tips List
// ==========================================
@Composable
fun SavedTipsTabScreen(viewModel: CatTrainingViewModel) {
    val notes by viewModel.savedNotes.collectAsStateWithLifecycle()
    val noteTitle by viewModel.noteTitleInput.collectAsStateWithLifecycle()
    val noteContent by viewModel.noteContentInput.collectAsStateWithLifecycle()
    val noteCategory by viewModel.noteCategoryInput.collectAsStateWithLifecycle()
    val lang by viewModel.appLanguage.collectAsStateWithLifecycle()

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(screenHorizontalPadding())
            .testTag("notes_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (lang == "bn") "প্রশিক্ষণ ডায়েরি ও তথ্য" else "Training Diary & Hints",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Slide down form to insert manual entries
        Card(
            modifier = Modifier.fillMaxWidth().testTag("add_note_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (lang == "bn") "✍️ প্রশিক্ষণ ডায়েরি লিখুন" else "✍️ Write Training Log & Diary",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = noteTitle,
                    onValueChange = { viewModel.noteTitleInput.value = it },
                    placeholder = { Text(if (lang == "bn") "যেমন: টমি হাত নাড়ানো ধাপ ১ শিখে গেছে!" else "e.g. Milo mastered clicker step 1!") },
                    label = { Text(if (lang == "bn") "শিরোনাম" else "Title") },
                    modifier = Modifier.fillMaxWidth().testTag("note_title_field")
                )

                OutlinedTextField(
                    value = noteContent,
                    onValueChange = { viewModel.noteContentInput.value = it },
                    placeholder = { Text(if (lang == "bn") "কী ভাল ছিল বা ডাঃ মিঠুন সরকারকে কী জিজ্ঞাসা করতে চান তা লিখুন..." else "Describe what went well or questions you have to ask Dr. Mitun Sarkar later...") },
                    label = { Text(if (lang == "bn") "বিবরণ ও ডায়েরি" else "Details & Logs") },
                    modifier = Modifier.fillMaxWidth().testTag("note_content_field")
                )

                // Row of tags selection
                Text(if (lang == "bn") "শ্রেণী ট্যাগ:" else "Category tag:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    listOf("Behavior", "Litter", "Clicker", "Diet", "Medical").forEach { cat ->
                        val selected = noteCategory == cat
                        val catDisplay = when (cat) {
                            "Behavior" -> if (lang == "bn") "আচরণ" else "Behavior"
                            "Litter" -> if (lang == "bn") "লিটার" else "Litter"
                            "Clicker" -> if (lang == "bn") "ক্লিকার" else "Clicker"
                            "Diet" -> if (lang == "bn") "খাবার" else "Diet"
                            "Medical" -> if (lang == "bn") "চিকিৎসা" else "Medical"
                            else -> cat
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.noteCategoryInput.value = cat },
                            label = { Text(catDisplay) }
                        )
                    }
                }

                Button(
                    onClick = { 
                        viewModel.createCustomNote() 
                        focusManager.clearFocus()
                    },
                    modifier = Modifier.fillMaxWidth().testTag("note_save_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(if (lang == "bn") "ডায়েরি সংরক্ষণ করুন" else "Save Log Entry", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (lang == "bn") "সংরক্ষিত ডায়েরি ও পরামর্শসমূহ" else "Saved Logs & Bookmarked Tips",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        if (notes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (lang == "bn") "এখনও কোনো ডায়েরি সংরক্ষিত নেই। ডাক্তারের পরামর্শ বা আপনার নিজস্ব ডায়েরি বিবরণ এখানে প্রদর্শিত হবে।" else "No logs saved yet. Bookmarked consultation lines or manual entries will appear here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            notes.forEach { note ->
                Card(
                     modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .testTag("note_item_${note.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val displayCategory = when (note.category.lowercase()) {
                                "behavior" -> if (lang == "bn") "আচরণ" else "Behavior"
                                "litter" -> if (lang == "bn") "লিটার" else "Litter"
                                "clicker" -> if (lang == "bn") "ক্লিকার" else "Clicker"
                                "diet" -> if (lang == "bn") "খাবার" else "Diet"
                                "medical" -> if (lang == "bn") "চিকিৎসা" else "Medical"
                                else -> note.category
                            }
                            Badge(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)) {
                                Text(
                                    displayCategory.uppercase(), 
                                    color = MaterialTheme.colorScheme.primary, 
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 4.getHorizontalDP(), vertical = 2.dp),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            
                            IconButton(
                                onClick = { viewModel.deleteNote(note) },
                                modifier = Modifier.size(24.dp).testTag("delete_note_btn_${note.id}")
                            ) {
                                Icon(
                                    Icons.Default.Delete, 
                                    contentDescription = "Delete", 
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = note.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = note.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// ==========================================
// ADAPTIVE MEASUREMENTS & DIMENSIONS
// ==========================================
@Composable
fun screenHorizontalPadding() = 16.dp

fun Modifier.fillPrimaryKeyItem(): Modifier = this.fillMaxWidth()

fun Int.getHorizontalDP(): androidx.compose.ui.unit.Dp = this.dp

fun Float.getHorizontalDP(): androidx.compose.ui.unit.Dp = this.dp
