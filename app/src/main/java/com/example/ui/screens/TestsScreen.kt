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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CoachingCurriculum
import com.example.data.QuizSet
import com.example.data.TestResultRecord
import com.example.ui.components.CoachingStatTile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HindiText
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.OnSaffronContainer
import com.example.ui.theme.SaffronContainer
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
        QuizAttemptScreen(
            quiz = activeQuiz,
            onClose = onCloseQuiz,
            onSubmitScore = { correct ->
                onSaveResult(activeQuiz, correct)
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
        val class10Total = remember {
            CoachingCurriculum.quizSets
                .filter { it.classBand == "Class 10" }
                .sumOf { it.questions.size }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tests & Results",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            StatusPill(
                label = "Class 10th: $class10Total Qs",
                containerColor = SaffronContainer,
                contentColor = OnSaffronContainer
            )
        }
        HindiText(
            text = "कक्षा 10 के $class10Total+ वस्तुनिष्ठ प्रश्न • टेस्ट सीरीज, मॉक टेस्ट एवं रिजल्ट",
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
                    label = { Text(label, maxLines = 1) },
                    modifier = Modifier.testTag("tests_tab_$idx")
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        when (selectedTab) {
            0 -> QuizList(
                quizzes = CoachingCurriculum.quizSets.filter { it.testType == "DAILY_PRACTICE" },
                onStartQuiz = onStartQuiz
            )

            1 -> QuizList(
                quizzes = CoachingCurriculum.quizSets.filter { it.testType == "TEST_SERIES" },
                onStartQuiz = onStartQuiz
            )

            2 -> QuizList(
                quizzes = CoachingCurriculum.quizSets.filter { it.testType == "MOCK_TEST" },
                onStartQuiz = onStartQuiz
            )

            else -> ResultsHistoryList(
                results = results,
                onTakeDailyTest = { onSelectTab(0) }
            )
        }
    }
}

@Composable
private fun QuizList(
    quizzes: List<QuizSet>,
    onStartQuiz: (QuizSet) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(quizzes, key = { it.id }) { quiz ->
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            label = "${quiz.subject} • ${quiz.classBand}",
                            containerColor = SaffronContainer,
                            contentColor = OnSaffronContainer
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${quiz.durationMinutes} min • ${quiz.questions.size} Qs",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = quiz.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Difficulty: ${quiz.difficulty}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { onStartQuiz(quiz) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("start_quiz_${quiz.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Start Online Test")
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultsHistoryList(
    results: List<TestResultRecord>,
    onTakeDailyTest: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
    val avg = if (results.isEmpty()) 0 else results.map { it.percentage }.average().toInt()
    val best = results.maxOfOrNull { it.percentage } ?: 0

    LazyColumn(
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CoachingStatTile(
                    value = "${results.size}",
                    label = "Completed",
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                CoachingStatTile(
                    value = "$avg%",
                    label = "Average",
                    accentColor = EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                )
                CoachingStatTile(
                    value = "$best%",
                    label = "Best Score",
                    accentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (results.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.EmojiEvents,
                    title = "No test results yet",
                    description = "Attempt any Daily Practice set, Test Series, or Mock Test to record your score.",
                    actionLabel = "Take Daily Practice",
                    onActionClick = onTakeDailyTest
                )
            }
        } else {
            items(results, key = { it.id }) { res ->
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
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(EmeraldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${res.percentage}%",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = OnEmeraldContainer
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = res.quizTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${res.subject} • ${res.correctCount}/${res.totalCount} correct",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val dateStr = res.createdAt?.toDate()?.let { formatter.format(it) } ?: "Just now"
                            Text(
                                text = dateStr,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizAttemptScreen(
    quiz: QuizSet,
    onClose: () -> Unit,
    onSubmitScore: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val selectedAnswers = remember(quiz.id) { mutableStateMapOf<Int, Int>() }
    var currentIndex by remember(quiz.id) { mutableIntStateOf(0) }
    var submitted by remember(quiz.id) { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = quiz.title,
            subtitleHindi = "${quiz.subject} • ${quiz.questions.size} Questions",
            onBack = onClose
        )

        if (!submitted) {
            val question = quiz.questions[currentIndex]
            val selectedOpt = selectedAnswers[currentIndex]

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Question ${currentIndex + 1} of ${quiz.questions.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    StatusPill(
                        label = "${selectedAnswers.size}/${quiz.questions.size} Answered",
                        containerColor = SaffronContainer,
                        contentColor = OnSaffronContainer
                    )
                }
                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / quiz.questions.size.toFloat() },
                    modifier = Modifier.fillMaxWidth()
                )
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
                        HindiText(
                            text = question.prompt,
                            fontSize = 16.5f,
                            fontWeight = FontWeight.Bold
                        )
                        question.options.forEachIndexed { optIdx, optionText ->
                            val isSelected = selectedOpt == optIdx
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable { selectedAnswers[currentIndex] = optIdx }
                                    .testTag("quiz_option_$optIdx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isSelected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    HindiText(
                                        text = optionText,
                                        fontSize = 14.5f,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { if (currentIndex > 0) currentIndex-- },
                    enabled = currentIndex > 0,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Previous")
                }
                if (currentIndex < quiz.questions.lastIndex) {
                    Button(
                        onClick = { currentIndex++ },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Next")
                    }
                } else {
                    Button(
                        onClick = {
                            val correctCount = quiz.questions.indices.count { idx ->
                                selectedAnswers[idx] == quiz.questions[idx].correctIndex
                            }
                            submitted = true
                            onSubmitScore(correctCount)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("submit_quiz_button")
                    ) {
                        Text("Submit Test")
                    }
                }
            }
        } else {
            val correctCount = quiz.questions.indices.count { idx ->
                selectedAnswers[idx] == quiz.questions[idx].correctIndex
            }
            val pct = ((correctCount * 100f) / quiz.questions.size.coerceAtLeast(1)).toInt()

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = EmeraldContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = OnEmeraldContainer,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "Score: $correctCount / ${quiz.questions.size} ($pct%)",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = OnEmeraldContainer
                            )
                            Text(
                                text = "Result saved to your online dashboard!",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnEmeraldContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                items(quiz.questions.size) { idx ->
                    val q = quiz.questions[idx]
                    val chosen = selectedAnswers[idx]
                    val isCorrect = chosen == q.correctIndex
                    Surface(
                        shape = MaterialTheme.shapes.large,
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
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isCorrect) EmeraldPrimary else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isCorrect) "Correct" else "Review Answer",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isCorrect) EmeraldPrimary else MaterialTheme.colorScheme.error
                                )
                            }
                            HindiText(text = "${idx + 1}. ${q.prompt}", fontSize = 14.5f, fontWeight = FontWeight.SemiBold)
                            HindiText(
                                text = "Correct: ${q.options[q.correctIndex]}",
                                fontSize = 13f,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            HindiText(
                                text = q.explanation,
                                fontSize = 12.5f,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    Button(
                        onClick = onClose,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Back to Tests")
                    }
                }
            }
        }
    }
}
