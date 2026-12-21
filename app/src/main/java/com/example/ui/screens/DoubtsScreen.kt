package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CoachingCurriculum
import com.example.data.DoubtRecord
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HindiText
import com.example.ui.components.StatusPill
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.OnSaffronContainer
import com.example.ui.theme.SaffronContainer
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun DoubtsScreen(
    doubts: List<DoubtRecord>,
    defaultClassName: String,
    preselectedTeacher: String?,
    onClearPreselectedTeacher: () -> Unit,
    isSubmitting: Boolean,
    onSubmitDoubt: (subject: String, className: String, teacherName: String, questionText: String, onSuccess: () -> Unit) -> Unit,
    onToggleResolved: (DoubtRecord) -> Unit,
    onSaveNote: (DoubtRecord, String) -> Unit,
    onDeleteDoubt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTeacher by remember {
        mutableStateOf(preselectedTeacher ?: CoachingCurriculum.facultyMembers.first().name)
    }
    var selectedSubject by remember { mutableStateOf("Mathematics") }
    var selectedClass by remember { mutableStateOf(defaultClassName) }
    var questionText by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }
    var noteEditingDoubt by remember { mutableStateOf<DoubtRecord?>(null) }
    var noteInput by remember { mutableStateOf("") }

    LaunchedEffect(preselectedTeacher) {
        if (!preselectedTeacher.isNullOrBlank()) {
            selectedTeacher = preselectedTeacher
            onClearPreselectedTeacher()
        }
    }

    val formatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Doubt Support",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            HindiText(
                text = "सवालों का समाधान पाएँ • Miss Nitu Yadav एवं Miss Shivani Yadav से पूछें",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13f
            )
        }

        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Ask Teacher",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CoachingCurriculum.facultyMembers.forEach { teacher ->
                            FilterChip(
                                selected = selectedTeacher == teacher.name,
                                onClick = { selectedTeacher = teacher.name },
                                label = { Text(teacher.name) }
                            )
                        }
                    }

                    Text("Subject", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CoachingCurriculum.allSubjects.forEach { sub ->
                            FilterChip(
                                selected = selectedSubject == sub,
                                onClick = { selectedSubject = sub },
                                label = { Text(sub) }
                            )
                        }
                    }

                    Text("Class", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CoachingCurriculum.allClasses.forEach { cls ->
                            FilterChip(
                                selected = selectedClass == cls,
                                onClick = { selectedClass = cls },
                                label = { Text(cls) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = questionText,
                        onValueChange = { questionText = it; formError = null },
                        label = { Text("Write your question (Hindi or English)") },
                        placeholder = { Text("e.g., प्रश्नावली 3.3 का प्रश्न 2 समझाइए...") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("doubt_question_input")
                    )

                    if (!formError.isNullOrBlank()) {
                        Text(
                            text = formError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Button(
                        onClick = {
                            val trimmed = questionText.trim()
                            if (trimmed.length !in 5..500) {
                                formError = "Please describe your question (5–500 characters)."
                            } else {
                                onSubmitDoubt(selectedSubject, selectedClass, selectedTeacher, trimmed) {
                                    questionText = ""
                                }
                            }
                        },
                        enabled = !isSubmitting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("submit_doubt_button")
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Send Doubt to $selectedTeacher")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Your Doubts (${doubts.size})",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (doubts.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Forum,
                    title = "No doubts asked yet",
                    description = "Send any chapter question in Hindi or English to Miss Nitu Yadav or Miss Shivani Yadav above."
                )
            }
        } else {
            items(doubts, key = { it.id }) { doubt ->
                val isResolved = doubt.status == "RESOLVED"
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                label = if (isResolved) "RESOLVED" else "OPEN",
                                containerColor = if (isResolved) EmeraldContainer else SaffronContainer,
                                contentColor = if (isResolved) OnEmeraldContainer else OnSaffronContainer
                            )
                            Row {
                                IconButton(onClick = { onToggleResolved(doubt) }) {
                                    Icon(
                                        imageVector = if (isResolved) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = stringResource(R.string.cd_resolve_doubt),
                                        tint = if (isResolved) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        noteEditingDoubt = doubt
                                        noteInput = doubt.studentNote.orEmpty()
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EditNote,
                                        contentDescription = "Add follow-up note"
                                    )
                                }
                                IconButton(onClick = { onDeleteDoubt(doubt.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = stringResource(R.string.cd_delete_doubt),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                        HindiText(
                            text = doubt.questionText,
                            fontSize = 14.5f
                        )
                        Text(
                            text = "${doubt.subject} • ${doubt.className} • For ${doubt.teacherName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (!doubt.studentNote.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(10.dp))
                                    .padding(10.dp)
                            ) {
                                HindiText(
                                    text = "Note: ${doubt.studentNote}",
                                    fontSize = 12.5f,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        val timeText = doubt.createdAt?.toDate()?.let { formatter.format(it) } ?: "Just now"
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    val editing = noteEditingDoubt
    if (editing != null) {
        AlertDialog(
            onDismissRequest = { noteEditingDoubt = null },
            title = { Text("Add Solution / Study Note") },
            text = {
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it.take(300) },
                    label = { Text("Solution note (max 300 chars)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveNote(editing, noteInput)
                        noteEditingDoubt = null
                    }
                ) {
                    Text("Save Note")
                }
            },
            dismissButton = {
                TextButton(onClick = { noteEditingDoubt = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
