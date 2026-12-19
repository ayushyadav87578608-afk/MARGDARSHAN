package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.font.FontWeight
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
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoubtsScreen(
    doubts: List<DoubtRecord>,
    defaultClassName: String,
    preselectedTeacher: String?,
    onClearPreselectedTeacher: () -> Unit,
    isSubmitting: Boolean,
    onSubmitDoubt: (subject: String, className: String, teacher: String, question: String, onSuccess: () -> Unit) -> Unit,
    onToggleResolved: (DoubtRecord) -> Unit,
    onSaveNote: (DoubtRecord, String) -> Unit,
    onDeleteDoubt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var statusFilter by remember { mutableStateOf("ALL") }
    var showAskSheet by remember { mutableStateOf(false) }
    var selectedTeacher by remember { mutableStateOf("Miss Nitu Yadav") }
    var selectedSubject by remember { mutableStateOf("Hindi") }
    var selectedClass by remember(defaultClassName) { mutableStateOf(defaultClassName) }
    var questionInput by remember { mutableStateOf("") }
    var noteTarget by remember { mutableStateOf<DoubtRecord?>(null) }
    var noteInput by remember { mutableStateOf("") }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(preselectedTeacher) {
        if (preselectedTeacher != null) {
            selectedTeacher = preselectedTeacher
            selectedSubject = if (preselectedTeacher == "Miss Nitu Yadav") "Hindi" else "Science"
            showAskSheet = true
            onClearPreselectedTeacher()
        }
    }

    val filteredDoubts = remember(doubts, statusFilter) {
        val sorted = doubts.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        when (statusFilter) {
            "OPEN" -> sorted.filter { it.status == "OPEN" }
            "RESOLVED" -> sorted.filter { it.status == "RESOLVED" }
            else -> sorted
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAskSheet = true },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.testTag("ask_doubt_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Ask a Doubt")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Doubt Support",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            HindiText(
                text = "सवालों का समाधान • Miss Nitu Yadav & Miss Shivani Yadav",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13f
            )
            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL" to "All (${doubts.size})", "OPEN" to "Open", "RESOLVED" to "Resolved").forEach { (key, label) ->
                    FilterChip(
                        selected = statusFilter == key,
                        onClick = { statusFilter = key },
                        label = { Text(label) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = 84.dp, top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (filteredDoubts.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Forum,
                            title = "No doubts submitted yet",
                            description = "Stuck on a Hindi grammar rule or Maths equation? Ask Miss Nitu Yadav or Miss Shivani Yadav directly.",
                            actionLabel = "Ask a Doubt",
                            onActionClick = { showAskSheet = true }
                        )
                    }
                } else {
                    items(filteredDoubts, key = { it.id.ifBlank { it.questionText } }) { doubt ->
                        DoubtCard(
                            doubt = doubt,
                            onToggleResolved = { onToggleResolved(doubt) },
                            onAddNote = {
                                noteTarget = doubt
                                noteInput = doubt.studentNote
                            },
                            onDelete = { onDeleteDoubt(doubt.id) }
                        )
                    }
                }
            }
        }
    }

    if (showAskSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAskSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Ask Your Teacher",
                    style = MaterialTheme.typography.titleLarge
                )
                HindiText(
                    text = "अपना प्रश्न लिखें और शिक्षक चुनें",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13f
                )
                Text("Select Teacher", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CoachingCurriculum.allSubjects.forEach { subject ->
                        FilterChip(
                            selected = selectedSubject == subject,
                            onClick = { selectedSubject = subject },
                            label = { Text(subject) }
                        )
                    }
                }
                Text("Class", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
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
                    value = questionInput,
                    onValueChange = { if (it.length <= 500) questionInput = it },
                    label = { Text("Your Question (5–500 characters)") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("doubt_question_input")
                )
                Button(
                    onClick = {
                        onSubmitDoubt(selectedSubject, selectedClass, selectedTeacher, questionInput) {
                            questionInput = ""
                            showAskSheet = false
                        }
                    },
                    enabled = !isSubmitting && questionInput.trim().length >= 5,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_doubt_button")
                ) {
                    Text(if (isSubmitting) "Sending…" else "Submit Doubt")
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    noteTarget?.let { target ->
        ModalBottomSheet(
            onDismissRequest = { noteTarget = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Add Solution / Study Note", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { if (it.length <= 300) noteInput = it },
                    label = { Text("What did you learn from this doubt?") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onSaveNote(target, noteInput)
                        noteTarget = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Save Note")
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DoubtCard(
    doubt: DoubtRecord,
    onToggleResolved: () -> Unit,
    onAddNote: () -> Unit,
    onDelete: () -> Unit
) {
    val isResolved = doubt.status == "RESOLVED"
    val formatter = remember { SimpleDateFormat("dd MMM • hh:mm a", Locale.getDefault()) }
    val dateLabel = formatter.format((doubt.updatedAt ?: doubt.createdAt ?: Timestamp.now()).toDate())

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
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(
                        label = if (isResolved) "Resolved" else "Open",
                        containerColor = if (isResolved) EmeraldContainer else SaffronContainer,
                        contentColor = if (isResolved) OnEmeraldContainer else OnSaffronContainer
                    )
                    StatusPill(
                        label = "${doubt.subject} • ${doubt.className}",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = stringResource(R.string.cd_delete_doubt),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            HindiText(
                text = doubt.questionText,
                fontSize = 14.5f,
                fontWeight = FontWeight.Medium
            )
            if (doubt.studentNote.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HindiText(
                        text = "Note: ${doubt.studentNote}",
                        fontSize = 12.5f,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            Text(
                text = "To: ${doubt.teacherName} • $dateLabel",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onToggleResolved) {
                    Icon(
                        imageVector = if (isResolved) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = stringResource(R.string.cd_resolve_doubt),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (isResolved) "Reopen" else "Mark Resolved")
                }
                TextButton(onClick = onAddNote) {
                    Text(if (doubt.studentNote.isBlank()) "Add Solution Note" else "Edit Note")
                }
            }
        }
    }
}
