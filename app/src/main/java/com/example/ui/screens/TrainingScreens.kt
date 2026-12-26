package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.MedShieldColors
import kotlinx.coroutines.delay

@Composable
fun TrainingModulesScreen(
    onStartQuiz: () -> Unit,
    onAskAi: (String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var showUrdu by remember { mutableStateOf(true) }
    val lessons = remember(selectedCategory) {
        if (selectedCategory == "All") TrainingContent.lessons
        else TrainingContent.lessons.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ElevatedCard(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Healthcare Cybersecurity Academy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Harmless defensive cybersecurity modules with English content and simple Urdu explanations.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Show Urdu explanations", style = MaterialTheme.typography.labelLarge)
                        Switch(checked = showUrdu, onCheckedChange = { showUrdu = it })
                    }
                    Button(onClick = onStartQuiz, modifier = Modifier.heightIn(min = 48.dp)) { Text("Take Quiz") }
                }
            }
        }

        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (listOf("All") + TrainingCategories.ALL).forEach { cat ->
                FilterChip(selected = selectedCategory == cat, onClick = { selectedCategory = cat }, label = { Text(cat) })
            }
        }

        lessons.forEach { lesson ->
            ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(lesson.category, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("${lesson.durationMin} min", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(lesson.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(lesson.englishSummary, style = MaterialTheme.typography.bodySmall)
                    if (showUrdu) {
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Simple Urdu Explanation", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(lesson.urduSummary, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    lesson.keyTakeaways.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    TextButton(onClick = { onAskAi("Generate 3 practice MCQs with English and simple Urdu explanations on '${lesson.category}' for hospital staff.") }) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Practice MCQs with MedShield AI")
                    }
                }
            }
        }
    }
}

@Composable
fun QuizCenterScreen(
    customQuestions: List<CustomQuestion>,
    attempts: List<QuizAttempt>,
    onSaveAttempt: (String, Int, Int, Int) -> Unit,
    onAddCustomQuestion: (QuizQuestionItem) -> Unit
) {
    val sem = MedShieldColors.semantics
    val allQuestions = remember(customQuestions) {
        TrainingContent.defaultQuestions + customQuestions.map {
            QuizQuestionItem(
                id = it.id,
                category = it.category,
                question = it.question,
                options = it.options,
                correctIndex = it.correctIndex.toInt().coerceIn(0, (it.options.size - 1).coerceAtLeast(0)),
                explanationEn = it.explanationEn,
                explanationUr = it.explanationUr,
                difficulty = it.difficulty,
                isCustom = true
            )
        }
    }

    var inQuiz by remember { mutableStateOf(false) }
    var currentIndex by remember { mutableStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableStateOf(0) }
    var elapsedSec by remember { mutableStateOf(0) }
    var quizFinished by remember { mutableStateOf(false) }
    var showAddQuestion by remember { mutableStateOf(false) }

    LaunchedEffect(inQuiz, quizFinished) {
        if (inQuiz && !quizFinished) {
            while (true) {
                delay(1000L)
                elapsedSec++
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!inQuiz && !quizFinished) {
            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Cybersecurity Staff Quiz Center", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("${allQuestions.size} total questions (${customQuestions.size} custom admin questions). Timed quiz with instant English & Urdu explanations.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                currentIndex = 0; selectedOption = null; score = 0; elapsedSec = 0; quizFinished = false; inQuiz = true
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("start_quiz_button")
                        ) { Text("Start Timed Quiz") }
                        OutlinedButton(
                            onClick = { showAddQuestion = true },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("Add Question") }
                    }
                }
            }

            SectionHeader("Attempt History (${attempts.size})")
            if (attempts.isEmpty()) {
                EmptyStateCard(Icons.Outlined.Quiz, "No quiz attempts yet", "Complete a quiz to track scores and unlock your readiness certificate badge.")
            } else {
                attempts.forEach { a ->
                    ElevatedCard(shape = RoundedCornerShape(14.dp)) {
                        ListItem(
                            headlineContent = { Text("${a.category} — ${a.score}/${a.total} (${a.percentage}%)", fontWeight = FontWeight.SemiBold) },
                            supportingContent = { Text("Duration: ${a.durationSec}s") },
                            trailingContent = {
                                StatusPill(
                                    label = if (a.passed) "PASSED" else "REVIEW",
                                    bgColor = if (a.passed) sem.safeContainer else sem.suspiciousContainer,
                                    contentColor = if (a.passed) sem.safe else sem.suspicious
                                )
                            }
                        )
                    }
                }
            }
        } else if (quizFinished) {
            val total = allQuestions.size.coerceAtLeast(1)
            val pct = (score * 100) / total
            val passed = pct >= 70
            ElevatedCard(shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(
                        if (passed) Icons.Outlined.WorkspacePremium else Icons.Outlined.Replay,
                        contentDescription = null,
                        tint = if (passed) sem.safe else sem.suspicious,
                        modifier = Modifier.size(52.dp)
                    )
                    Text(if (passed) "Certificate Unlocked!" else "Keep Practicing", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Score: $score / $total ($pct%) • Time: ${elapsedSec}s", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (passed) "MedShield Defensive Cybersecurity Awareness — Saved to Firestore." else "Review explanations and retry to reach 70%+.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { inQuiz = false; quizFinished = false },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) { Text("Back to Quiz Center") }
                }
            }
        } else {
            val q = allQuestions[currentIndex]
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                StatusPill("Q ${currentIndex + 1}/${allQuestions.size}", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                Text("Timer: ${elapsedSec}s  •  Score: $score", style = MaterialTheme.typography.labelLarge)
            }
            LinearProgressIndicator(
                progress = { (currentIndex + 1f) / allQuestions.size.coerceAtLeast(1) },
                modifier = Modifier.fillMaxWidth().height(6.dp)
            )
            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(q.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(q.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    q.options.forEachIndexed { idx, opt ->
                        val answered = selectedOption != null
                        val isCorrect = idx == q.correctIndex
                        val isChosen = idx == selectedOption
                        val colors = when {
                            answered && isCorrect -> ButtonDefaults.buttonColors(containerColor = sem.safeContainer, contentColor = sem.safe)
                            answered && isChosen && !isCorrect -> ButtonDefaults.buttonColors(containerColor = sem.phishingContainer, contentColor = sem.phishing)
                            else -> ButtonDefaults.outlinedButtonColors()
                        }
                        OutlinedButton(
                            onClick = {
                                if (!answered) {
                                    selectedOption = idx
                                    if (idx == q.correctIndex) score++
                                }
                            },
                            colors = colors,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(opt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.fillMaxWidth())
                        }
                    }

                    if (selectedOption != null) {
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Explanation (EN): ${q.explanationEn}", style = MaterialTheme.typography.bodySmall)
                                if (q.explanationUr.isNotBlank()) {
                                    Text("اردو وضاحت: ${q.explanationUr}", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        Button(
                            onClick = {
                                if (currentIndex < allQuestions.lastIndex) {
                                    currentIndex++
                                    selectedOption = null
                                } else {
                                    quizFinished = true
                                    onSaveAttempt("All Categories", score, allQuestions.size, elapsedSec)
                                }
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Text(if (currentIndex < allQuestions.lastIndex) "Next Question" else "Finish & Save Attempt")
                        }
                    }
                }
            }
        }
    }

    if (showAddQuestion) {
        var cat by remember { mutableStateOf(TrainingCategories.ALL.first()) }
        var question by remember { mutableStateOf("") }
        var optA by remember { mutableStateOf("") }
        var optB by remember { mutableStateOf("") }
        var optC by remember { mutableStateOf("") }
        var correct by remember { mutableStateOf(0) }
        var expEn by remember { mutableStateOf("") }
        var expUr by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddQuestion = false },
            title = { Text("Create Custom MCQ") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(cat, { cat = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(question, { question = it }, label = { Text("Question *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(optA, { optA = it }, label = { Text("Option 1 *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(optB, { optB = it }, label = { Text("Option 2 *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(optC, { optC = it }, label = { Text("Option 3") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0, 1, 2).forEach { idx ->
                            FilterChip(selected = correct == idx, onClick = { correct = idx }, label = { Text("Ans #${idx + 1}") })
                        }
                    }
                    OutlinedTextField(expEn, { expEn = it }, label = { Text("Explanation (EN)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(expUr, { expUr = it }, label = { Text("Urdu Explanation") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val opts = listOf(optA, optB, optC).filter { it.isNotBlank() }
                        onAddCustomQuestion(
                            QuizQuestionItem("", cat, question, opts, correct.coerceIn(0, opts.lastIndex), expEn, expUr, "Medium", true)
                        )
                        showAddQuestion = false
                    },
                    enabled = question.length >= 3 && optA.isNotBlank() && optB.isNotBlank()
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddQuestion = false }) { Text("Cancel") } }
        )
    }
}
