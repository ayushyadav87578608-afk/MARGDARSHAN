package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CoachingCurriculum
import com.example.data.QuizSet
import com.example.data.TestResultRecord
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HindiText
import com.example.ui.components.StatusPill
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.LiveCrimsonContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.OnLiveCrimsonContainer
import com.example.ui.theme.OnSaffronContainer
import com.example.ui.theme.SaffronContainer
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun TestsScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    results: List<TestResultRecord>,
    activeQuiz: QuizSet?,
    onStartQuiz: (QuizSet) -> Unit,
    onCloseQuiz: () -> Unit,
    onSaveResult: (QuizSet, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeQuiz != null) {
        QuizRunnerScreen(
            quiz = activeQuiz,
            onExit = onCloseQuiz,
            onCompleteAndSave = { correctCount ->
                onSaveResult(activeQuiz, correctCount)
            },
            onViewResults = {
                onCloseQuiz()
                onSelectTab(3)
            },
            modifier = modifier
        )
        return
    }

    val tabs = listOf("Daily", "Series", "Mock", "Results")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Tests & Results",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        HindiText(
            text = "टेस्ट सीरीज, मॉक टेस्ट, डेली प्रैक्टिस एवं ऑनलाइन रिजल्ट",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13f
        )
        Spacer(Modifier.height(12.dp))

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            tabs.forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = selectedTab == idx,
                    onClick = { onSelectTab(idx) },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
                    modifier = Modifier.testTag("tests_tab_$idx")
                ) {
                    Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        if (selectedTab == 3) {
            val sortedResults = remember(results) {
                results.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            LazyColumn(
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (sortedResults.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Star,
                            title = "No test results yet",
                            description = "Attempt any Daily Practice Set, Test Series, or Mock Test to see your online scorecard saved here.",
                            actionLabel = "Start Daily Practice",
                            onActionClick = { onStartQuiz(CoachingCurriculum.quizSets.first()) }
                        )
                    }
                } else {
                    items(sortedResults, key = { it.id.ifBlank { "${it.testId}_${it.score}_${it.createdAt}" } }) { result ->
                        TestResultCard(result = result)
                    }
                }
            }
        } else {
            val filterType = when (selectedTab) {
                0 -> "DAILY_PRACTICE"
                1 -> "TEST_SERIES"
                else -> "MOCK_TEST"
            }
            val quizzes = CoachingCurriculum.quizSets.filter { it.testType == filterType }
            LazyColumn(
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(quizzes, key = { it.id }) { quiz ->
                    QuizCatalogCard(
                        quiz = quiz,
                        bestPercent = results.filter { it.testId == quiz.id }.maxOfOrNull { it.percentage.toInt() },
                        onStart = { onStartQuiz(quiz) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizCatalogCard(
    quiz: QuizSet,
    bestPercent: Int?,
    onStart: () -> Unit
) {
    val icon = when (quiz.testType) {
        "DAILY_PRACTICE" -> Icons.Rounded.Quiz
        "TEST_SERIES" -> Icons.Rounded.Assignment
        else -> Icons.Rounded.School
    }
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(quiz.subject, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                    StatusPill(quiz.difficulty, SaffronContainer, OnSaffronContainer)
                }
                if (bestPercent != null) {
                    StatusPill("Best $bestPercent%", EmeraldContainer, OnEmeraldContainer)
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = quiz.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "${quiz.questions.size} Questions",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${quiz.durationMinutes} min • Class ${quiz.classBand}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Button(
                onClick = onStart,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("start_quiz_${quiz.id}")
            ) {
                Text(if (bestPercent != null) "Attempt Again" else "Start Test")
            }
        }
    }
}

@Composable
private fun TestResultCard(result: TestResultRecord) {
    val formatter = remember { SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.getDefault()) }
    val dateText = formatter.format((result.createdAt ?: Timestamp.now()).toDate())
    val pct = result.percentage.toInt()
    val badgeBg = when {
        pct >= 75 -> EmeraldContainer
        pct >= 45 -> SaffronContainer
        else -> LiveCrimsonContainer
    }
    val badgeFg = when {
        pct >= 75 -> OnEmeraldContainer
        pct >= 45 -> OnSaffronContainer
        else -> OnLiveCrimsonContainer
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = badgeFg
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = result.testTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${result.subject} • Score ${result.correctCount}/${result.totalQuestions} • Wrong ${result.wrongCount}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun QuizRunnerScreen(
    quiz: QuizSet,
    onExit: () -> Unit,
    onCompleteAndSave: (Int) -> Unit,
    onViewResults: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onExit)

    var currentIndex by remember(quiz.id) { mutableIntStateOf(0) }
    val selectedAnswers = remember(quiz.id) { mutableStateMapOf<Int, Int>() }
    var submitted by remember(quiz.id) { mutableStateOf(false) }

    val total = quiz.questions.size
    val currentQuestion = quiz.questions[currentIndex]
    val selectedOption = selectedAnswers[currentIndex]

    val correctCount = quiz.questions.indices.count { i ->
        selectedAnswers[i] == quiz.questions[i].correctIndex
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onExit) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = quiz.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (submitted) "Test Completed & Saved" else "Question ${currentIndex + 1} of $total",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (!submitted) {
            LinearProgressIndicator(
                progress = { (currentIndex + 1f) / total.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
            )

            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    StatusPill(
                        label = quiz.subject,
                        containerColor = SaffronContainer,
                        contentColor = OnSaffronContainer
                    )
                    HindiText(
                        text = currentQuestion.prompt,
                        fontSize = 17.5f,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        currentQuestion.options.forEachIndexed { idx, opt ->
                            val isSelected = selectedOption == idx
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(
                                    if (isSelected) 2.dp else 1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedAnswers[currentIndex] = idx }
                                    .testTag("quiz_option_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.surfaceContainerLowest
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = ('A' + idx).toString(),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    HindiText(
                                        text = opt,
                                        fontSize = 14.5f,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (currentIndex > 0) {
                    OutlinedButton(
                        onClick = { currentIndex -= 1 },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Previous")
                    }
                }
                if (currentIndex < total - 1) {
                    Button(
                        onClick = { currentIndex += 1 },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("quiz_next_button")
                    ) {
                        Text("Next")
                    }
                } else {
                    Button(
                        onClick = {
                            submitted = true
                            onCompleteAndSave(correctCount)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("quiz_submit_button")
                    ) {
                        Text("Submit Test")
                    }
                }
            }
        } else {
            val percentage = ((correctCount * 100.0) / total).toInt()
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "$percentage%",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White
                    )
                    Text(
                        text = "Score: $correctCount / $total",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                    HindiText(
                        text = if (percentage >= 75) "शाबाश! बहुत बढ़िया तैयारी।" else "अच्छा प्रयास! व्याख्या देखकर पुनः अभ्यास करें।",
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 13.5f
                    )
                }
            }

            quiz.questions.forEachIndexed { idx, q ->
                val chosen = selectedAnswers[idx]
                val isCorrect = chosen == q.correctIndex
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                contentDescription = null,
                                tint = if (isCorrect) EmeraldPrimary else LiveCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Q${idx + 1} • ${if (isCorrect) "Correct" else "Review"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isCorrect) EmeraldPrimary else LiveCrimson,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        HindiText(text = q.prompt, fontSize = 14f, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "Correct Answer: ${q.options[q.correctIndex]}",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Medium
                        )
                        HindiText(
                            text = "व्याख्या: ${q.explanation}",
                            fontSize = 12.5f,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Button(
                onClick = onViewResults,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("View All Online Results")
            }
        }
    }
}
