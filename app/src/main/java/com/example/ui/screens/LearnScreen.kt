package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CoachingCurriculum
import com.example.data.LiveClassSession
import com.example.data.StudyMaterialItem
import com.example.data.StudyProgressRecord
import com.example.data.VideoLecture
import com.example.ui.components.ClassBandFilterRow
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HindiText
import com.example.ui.components.StatusPill
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.LiveCrimsonContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.OnLiveCrimsonContainer
import com.example.ui.theme.OnSaffronContainer
import com.example.ui.theme.SaffronContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    selectedClassBand: String,
    onSelectClassBand: (String) -> Unit,
    progressRecords: List<StudyProgressRecord>,
    onToggleBookmark: (resourceId: String, title: String, type: String, subject: String, existing: StudyProgressRecord?) -> Unit,
    onToggleCompleted: (resourceId: String, title: String, type: String, subject: String, existing: StudyProgressRecord?) -> Unit,
    onAskTeacherDoubt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val progressById = remember(progressRecords) {
        progressRecords.associateBy { it.resourceId }
    }
    var activeVideo by remember { mutableStateOf<VideoLecture?>(null) }
    var activeNote by remember { mutableStateOf<StudyMaterialItem?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val tabs = listOf("Live", "Videos", "Notes PDF")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Online Learning",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        HindiText(
            text = "घर बैठे पढ़ाई • लाइव क्लास, वीडियो एवं PDF नोट्स",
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
                    modifier = Modifier.testTag("learn_tab_$idx")
                ) {
                    Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        ClassBandFilterRow(
            selectedBand = selectedClassBand,
            onSelectBand = onSelectClassBand
        )
        Spacer(Modifier.height(8.dp))

        when (selectedTab) {
            0 -> {
                val liveList = CoachingCurriculum.liveClasses.filter {
                    selectedClassBand == "ALL" || it.classBand == selectedClassBand
                }
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (liveList.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.LiveTv,
                                title = "No live batch in this filter",
                                description = "Switch to All (1–12) to view today's live sessions with Miss Nitu Yadav & Miss Shivani Yadav.",
                                actionLabel = "Show All Classes",
                                onActionClick = { onSelectClassBand("ALL") }
                            )
                        }
                    } else {
                        items(liveList, key = { it.id }) { session ->
                            LiveClassCard(
                                session = session,
                                progress = progressById[session.id],
                                onToggleRemind = {
                                    onToggleBookmark(
                                        session.id, session.title, "LIVE_CLASS", session.subject,
                                        progressById[session.id]
                                    )
                                },
                                onToggleAttended = {
                                    onToggleCompleted(
                                        session.id, session.title, "LIVE_CLASS", session.subject,
                                        progressById[session.id]
                                    )
                                }
                            )
                        }
                    }
                }
            }
            1 -> {
                val videos = CoachingCurriculum.videoLectures.filter {
                    selectedClassBand == "ALL" || it.classBand == selectedClassBand
                }
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (videos.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.PlayArrow,
                                title = "No videos for this class filter",
                                description = "Explore recorded lectures for Classes 1 to 12 across Hindi, Maths, Science & SST.",
                                actionLabel = "Show All Videos",
                                onActionClick = { onSelectClassBand("ALL") }
                            )
                        }
                    } else {
                        items(videos, key = { it.id }) { video ->
                            VideoLectureCard(
                                video = video,
                                progress = progressById[video.id],
                                onOpen = { activeVideo = video },
                                onToggleBookmark = {
                                    onToggleBookmark(
                                        video.id, video.title, "VIDEO", video.subject,
                                        progressById[video.id]
                                    )
                                }
                            )
                        }
                    }
                }
            }
            else -> {
                val notes = CoachingCurriculum.studyMaterials.filter {
                    selectedClassBand == "ALL" || it.classBand == selectedClassBand
                }
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (notes.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Description,
                                title = "No PDF notes in this class filter",
                                description = "Switch to All (1–12) to browse all bilingual study materials and formula sheets.",
                                actionLabel = "Show All Notes",
                                onActionClick = { onSelectClassBand("ALL") }
                            )
                        }
                    } else {
                        items(notes, key = { it.id }) { item ->
                            StudyMaterialCard(
                                item = item,
                                progress = progressById[item.id],
                                onOpen = { activeNote = item },
                                onToggleBookmark = {
                                    onToggleBookmark(
                                        item.id, item.title, "NOTE", item.subject,
                                        progressById[item.id]
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Video Lesson Detail Sheet
    activeVideo?.let { video ->
        val prog = progressById[video.id]
        ModalBottomSheet(
            onDismissRequest = { activeVideo = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(video.subject, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                    StatusPill("Class ${video.classBand}", SaffronContainer, OnSaffronContainer)
                    StatusPill(video.durationLabel, MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.colorScheme.onSurfaceVariant)
                }
                HindiText(
                    text = video.title,
                    fontSize = 19f,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${video.chapter} • Taught by ${video.teacherName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Lesson Key Points",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        video.keyPoints.forEachIndexed { i, point ->
                            HindiText(
                                text = "${i + 1}. $point",
                                fontSize = 13f,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onToggleCompleted(
                                video.id, video.title, "VIDEO", video.subject, prog
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = if (prog?.completed == true) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (prog?.completed == true) "Completed" else "Mark Watched")
                    }
                    OutlinedButton(
                        onClick = {
                            activeVideo = null
                            onAskTeacherDoubt(video.teacherName)
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Ask Doubt")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Study Material Reader Sheet
    activeNote?.let { note ->
        val prog = progressById[note.id]
        ModalBottomSheet(
            onDismissRequest = { activeNote = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(note.formatLabel, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                    StatusPill("${note.pagesCount} pages", SaffronContainer, OnSaffronContainer)
                }
                HindiText(
                    text = note.title,
                    fontSize = 19f,
                    fontWeight = FontWeight.Bold
                )
                HindiText(
                    text = note.summaryHindi,
                    fontSize = 13.5f,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Chapter Highlights",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        note.keyHighlights.forEach { bullet ->
                            HindiText(
                                text = "• $bullet",
                                fontSize = 13f,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onToggleCompleted(
                                note.id, note.title, "NOTE", note.subject, prog
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(if (prog?.completed == true) "Reviewed" else "Mark Read")
                    }
                    OutlinedButton(
                        onClick = {
                            onToggleBookmark(
                                note.id, note.title, "NOTE", note.subject, prog
                            )
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = if (prog?.bookmarked == true) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (prog?.bookmarked == true) "Saved" else "Save")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun LiveClassCard(
    session: LiveClassSession,
    progress: StudyProgressRecord?,
    onToggleRemind: () -> Unit,
    onToggleAttended: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            1.dp,
            if (session.isLiveNow) LiveCrimson.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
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
                if (session.isLiveNow) {
                    StatusPill("LIVE NOW", LiveCrimsonContainer, OnLiveCrimsonContainer, LiveCrimson)
                } else {
                    StatusPill("Class ${session.classBand}", SaffronContainer, OnSaffronContainer)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${session.scheduleText} • ${session.durationMinutes}m",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = session.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            HindiText(
                text = "${session.titleHindi} • ${session.teacherName}",
                fontSize = 12.5f,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onToggleAttended,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (progress?.completed == true) EmeraldContainer
                        else MaterialTheme.colorScheme.primary,
                        contentColor = if (progress?.completed == true) OnEmeraldContainer
                        else MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(if (progress?.completed == true) "Attended" else if (session.isLiveNow) "Mark Joined" else "Mark Ready")
                }
                IconButton(onClick = onToggleRemind) {
                    Icon(
                        imageVector = if (progress?.bookmarked == true) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                        contentDescription = stringResource(R.string.cd_bookmark),
                        tint = if (progress?.bookmarked == true) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoLectureCard(
    video: VideoLecture,
    progress: StudyProgressRecord?,
    onOpen: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onOpen)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (progress?.completed == true) EmeraldContainer
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (progress?.completed == true) Icons.Rounded.CheckCircle else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = if (progress?.completed == true) OnEmeraldContainer else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                HindiText(
                    text = video.title,
                    fontSize = 14.5f,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2
                )
                Text(
                    text = "${video.subject} • Class ${video.classBand} • ${video.durationLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = video.teacherName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            IconButton(onClick = onToggleBookmark) {
                Icon(
                    imageVector = if (progress?.bookmarked == true) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = stringResource(R.string.cd_bookmark),
                    tint = if (progress?.bookmarked == true) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StudyMaterialCard(
    item: StudyMaterialItem,
    progress: StudyProgressRecord?,
    onOpen: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onOpen)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SaffronContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Description,
                    contentDescription = null,
                    tint = OnSaffronContainer,
                    modifier = Modifier.size(26.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                HindiText(
                    text = item.title,
                    fontSize = 14.5f,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2
                )
                Text(
                    text = "${item.formatLabel} • Class ${item.classBand} • ${item.pagesCount} pages",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (progress?.completed == true) {
                    StatusPill("Reviewed", EmeraldContainer, OnEmeraldContainer)
                }
            }
            IconButton(onClick = onToggleBookmark) {
                Icon(
                    imageVector = if (progress?.bookmarked == true) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = stringResource(R.string.cd_bookmark),
                    tint = if (progress?.bookmarked == true) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
