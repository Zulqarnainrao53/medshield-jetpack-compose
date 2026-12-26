package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.*
import com.example.ui.components.DemoBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.viewmodel.MedShieldAiUiState

@Composable
fun MedShieldAiScreen(
    aiState: MedShieldAiUiState,
    settings: InstituteSettings,
    knowledgeDocs: List<KnowledgeDoc>,
    pendingPrompt: String?,
    onConsumePendingPrompt: () -> Unit,
    onSetMode: (AiAssistantMode) -> Unit,
    onSend: (String) -> Unit,
    onNewChat: () -> Unit,
    onSelectConversation: (String) -> Unit,
    onDeleteConversation: (String) -> Unit,
    onRegenerate: () -> Unit,
    onOpenKnowledgeBase: () -> Unit,
    onClearError: () -> Unit
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var showHistorySheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val aiPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_ai_medshield) else null

    LaunchedEffect(pendingPrompt) {
        if (!pendingPrompt.isNullOrBlank()) {
            onConsumePendingPrompt()
            onSend(pendingPrompt)
        }
    }

    LaunchedEffect(aiState.messages.size, aiState.streamingText.length) {
        val total = aiState.messages.size + if (aiState.isStreaming) 1 else 0
        if (total > 0) listState.animateScrollToItem(total)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // AI Header Bar
        Surface(tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        AsyncImage(
                            model = R.drawable.img_ai_medshield,
                            contentDescription = "MedShield AI",
                            placeholder = aiPreview,
                            error = aiPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp))
                        )
                        Column {
                            Text("MedShield AI", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Gemini via Firebase AI Logic • No patient data sent", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row {
                        IconButton(onClick = { showHistorySheet = true }) {
                            Icon(Icons.Outlined.History, contentDescription = "Conversation history")
                        }
                        IconButton(onClick = onOpenKnowledgeBase) {
                            Icon(Icons.Outlined.MenuBook, contentDescription = "Knowledge base")
                        }
                        IconButton(onClick = onNewChat) {
                            Icon(Icons.Outlined.AddComment, contentDescription = "New chat")
                        }
                    }
                }
                // Model / Mode Selector
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AiAssistantMode.entries.forEach { mode ->
                        FilterChip(
                            selected = aiState.selectedMode == mode,
                            onClick = { onSetMode(mode) },
                            label = { Text("${mode.label} (${mode.modelName.removePrefix("gemini-")})") }
                        )
                    }
                }
            }
        }

        // Messages Thread
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (aiState.messages.isEmpty() && !aiState.isStreaming) {
                item {
                    ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                "Hello! I am MedShield AI. I can help with healthcare institute information, cybersecurity awareness, phishing detection and staff quiz preparation. How can I assist you today?",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text("Suggested Questions:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            listOf(
                                "Generate 3 phishing awareness MCQs with Urdu explanations",
                                "What should staff do if ransomware appears on a reception PC?",
                                "Summarize our institute contact details and business hours",
                                "How does SPF/DKIM/DMARC verification protect hospital email?"
                            ).forEach { prompt ->
                                OutlinedCard(
                                    onClick = { onSend(prompt) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(prompt, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                                }
                            }
                        }
                    }
                }
            }

            items(aiState.messages, key = { it.id.ifBlank { "${it.role}_${it.text.hashCode()}" } }) { msg ->
                val isUser = msg.role == "user"
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart) {
                    Surface(
                        color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        contentColor = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        tonalElevation = if (isUser) 0.dp else 2.dp,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.widthIn(max = 320.dp)
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(msg.text, style = MaterialTheme.typography.bodyMedium)
                            if (!isUser) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(msg.modelUsed.ifBlank { "gemini" }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row {
                                        IconButton(
                                            onClick = {
                                                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                cb.setPrimaryClip(ClipData.newPlainText("MedShield AI", msg.text))
                                                Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                                            }
                                        ) {
                                            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy response", modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = onRegenerate, enabled = !aiState.isStreaming) {
                                            Icon(Icons.Outlined.Refresh, contentDescription = "Regenerate response", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (aiState.isStreaming) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.widthIn(max = 320.dp)
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (aiState.streamingText.isBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Text("MedShield AI is thinking (${aiState.streamingModel})...", style = MaterialTheme.typography.bodySmall)
                                }
                            } else {
                                Text(aiState.streamingText, style = MaterialTheme.typography.bodyMedium)
                                Text("Streaming • ${aiState.streamingModel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        if (!aiState.errorMessage.isNullOrBlank()) {
            Surface(color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(aiState.errorMessage.orEmpty(), color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    TextButton(onClick = onClearError) { Text("Dismiss") }
                }
            }
        }

        // Chat Input Bar
        Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth().imePadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask MedShield AI (no patient PII)...") },
                    maxLines = 4,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.weight(1f).testTag("ai_chat_input")
                )
                FilledIconButton(
                    onClick = {
                        val toSend = inputText.trim()
                        if (toSend.isNotBlank()) {
                            inputText = ""
                            onSend(toSend)
                        }
                    },
                    enabled = inputText.isNotBlank() && !aiState.isStreaming,
                    modifier = Modifier.size(48.dp).testTag("ai_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message")
                }
            }
        }
    }

    if (showHistorySheet) {
        var search by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showHistorySheet = false },
            title = { Text("Previous Conversations (${aiState.conversations.size})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(search, { search = it }, placeholder = { Text("Search chats...") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    val list = aiState.conversations.filter { search.isBlank() || it.title.contains(search, ignoreCase = true) }
                    if (list.isEmpty()) {
                        Text("No saved conversations yet.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        Column(Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            list.forEach { conv ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable {
                                            onSelectConversation(conv.id)
                                            showHistorySheet = false
                                        }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(conv.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                        Text("${conv.mode} • ${conv.modelUsed}", style = MaterialTheme.typography.labelSmall)
                                    }
                                    IconButton(onClick = { onDeleteConversation(conv.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete chat", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showHistorySheet = false }) { Text("Close") } }
        )
    }
}

@Composable
fun KnowledgeBaseScreen(
    docs: List<KnowledgeDoc>,
    onAddDoc: (String, String, String) -> Unit,
    onDeleteDoc: (String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAdd = true },
                icon = { Icon(Icons.Outlined.NoteAdd, contentDescription = null) },
                text = { Text("Add Document") }
            )
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "Approved documents uploaded here are supplied as trusted grounding context to MedShield AI.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (docs.isEmpty()) {
                EmptyStateCard(Icons.Outlined.MenuBook, "No knowledge documents", "Add institute policies, FAQs, or cybersecurity SOPs for MedShield AI.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 84.dp)) {
                    items(docs, key = { it.id }) { doc ->
                        ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        StatusPill(doc.category, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                                        if (doc.demo) DemoBadge()
                                    }
                                    IconButton(onClick = { onDeleteDoc(doc.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete document", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Text(doc.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(doc.content, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Policy") }
        var content by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Approved Document") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(category, { category = it }, label = { Text("Category (Policy/FAQ/SOP/Cybersecurity)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(content, { content = it }, label = { Text("Content *") }, minLines = 4, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { onAddDoc(title, category, content); showAdd = false }, enabled = title.isNotBlank() && content.isNotBlank()) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}
