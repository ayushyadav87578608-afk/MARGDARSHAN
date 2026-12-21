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
import androidx.compose.material.icons.rounded.PictureAsPdf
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
    onOpenPdf: (StudyMaterialItem) -> Unit,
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
                    label = { Text(label, maxLines = 1) },
                    modifier = Modifier.testTag("learn_tab_$idx")
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        ClassBandFilterRow(
            selectedBand = selectedClassBand,
            onSelectBand = onSelectClassBand
        )
        Spacer(Modifier.height(10.dp))

        when (selectedTab) {
            0 -> {
                val liveItems = CoachingCurriculum.liveClasses.filter {
                    selectedClassBand == "ALL" || it.classBand == selectedClassBand
                }
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (liveItems.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.LiveTv,
                                title = "No live sessions in this band",
                                description = "Select 'All (1–12)' to view all scheduled live batches.",
                                actionLabel = "Show All Classes",
                                onActionClick = { onSelectClassBand("ALL") }
                            )
                        }
                    } else {
                        items(liveItems, key = { it.id }) { session ->
                            val record = progressById[session.id]
                            LiveClassCard(
                                session = session,
                                isBookmarked = record?.bookmarked == true,
                                isCompleted = record?.completed == true,
                                onToggleRemind = {
                                    onToggleBookmark(
                                        session.id,
                                        session.title,
                                        "LIVE_CLASS",
                                        session.subject,
                                        record
                                    )
                                },
                                onToggleAttended = {
                                    onToggleCompleted(
                                        session.id,
                                        session.title,
                                        "LIVE_CLASS",
                                        session.subject,
                                        record
                                    )
                                },
                                onAskDoubt = { onAskTeacherDoubt(session.teacherName) }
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
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (videos.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.PlayArrow,
                                title = "No video lectures in this band",
                                description = "Tap below to view lectures for all classes 1 to 12.",
                                actionLabel = "Show All Classes",
                                onActionClick = { onSelectClassBand("ALL") }
                            )
                        }
                    } else {
                        items(videos, key = { it.id }) { video ->
                            val record = progressById[video.id]
                            VideoLectureCard(
                                video = video,
                                isBookmarked = record?.bookmarked == true,
                                isCompleted = record?.completed == true,
                                onOpen = { activeVideo = video },
                                onToggleBookmark = {
                                    onToggleBookmark(
                                        video.id,
                                        video.title,
                                        "VIDEO",
                                        video.subject,
                                        record
                                    )
                                },
                                onToggleCompleted = {
                                    onToggleCompleted(
                                        video.id,
                                        video.title,
                                        "VIDEO",
                                        video.subject,
                                        record
                                    )
                                }
                            )
                        }
                    }
                }
            }

            else -> {
                val materials = CoachingCurriculum.studyMaterials.filter {
                    selectedClassBand == "ALL" || it.classBand == selectedClassBand
                }
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (materials.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Description,
                                title = "No PDF notes in this band",
                                description = "Switch to 'All (1–12)' to browse Bihar Board & coaching PDF notes.",
                                actionLabel = "Show All Notes",
                                onActionClick = { onSelectClassBand("ALL") }
                            )
                        }
                    } else {
                        items(materials, key = { it.id }) { item ->
                            val record = progressById[item.id]
                            StudyMaterialCard(
                                item = item,
                                isBookmarked = record?.bookmarked == true,
                                isCompleted = record?.completed == true,
                                onOpen = {
                                    if (item.pdfUrl != null) {
                                        onOpenPdf(item)
                                    } else {
                                        activeNote = item
                                    }
                                },
                                onToggleBookmark = {
                                    onToggleBookmark(
                                        item.id,
                                        item.title,
                                        "NOTE",
                                        item.subject,
                                        record
                                    )
                                },
                                onToggleCompleted = {
                                    onToggleCompleted(
                                        item.id,
                                        item.title,
                                        "NOTE",
                                        item.subject,
                                        record
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    val selectedVideo = activeVideo
    if (selectedVideo != null) {
        val record = progressById[selectedVideo.id]
        ModalBottomSheet(
            onDismissRequest = { activeVideo = null },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatusPill(
                    label = "${selectedVideo.subject} • ${selectedVideo.durationLabel}",
                    containerColor = SaffronContainer,
                    contentColor = OnSaffronContainer
                )
                HindiText(
                    text = selectedVideo.title,
                    fontSize = 19f,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${selectedVideo.chapter} • Taught by ${selectedVideo.teacherName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Key Revision Points",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        selectedVideo.keyPoints.forEachIndexed { idx, pt ->
                            HindiText(
                                text = "${idx + 1}. $pt",
                                fontSize = 13.5f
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
                                selectedVideo.id,
                                selectedVideo.title,
                                "VIDEO",
                                selectedVideo.subject,
                                record
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(if (record?.completed == true) "Completed" else "Mark Watched")
                    }
                    OutlinedButton(
                        onClick = {
                            activeVideo = null
                            onAskTeacherDoubt(selectedVideo.teacherName)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Ask Teacher")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    val selectedNote = activeNote
    if (selectedNote != null) {
        val record = progressById[selectedNote.id]
        ModalBottomSheet(
            onDismissRequest = { activeNote = null },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatusPill(
                    label = "${selectedNote.formatLabel} • ${selectedNote.pagesCount} pages",
                    containerColor = SaffronContainer,
                    contentColor = OnSaffronContainer
                )
                HindiText(
                    text = selectedNote.title,
                    fontSize = 19f,
                    fontWeight = FontWeight.Bold
                )
                HindiText(
                    text = selectedNote.summaryHindi,
                    fontSize = 13.5f,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = MaterialTheme.shapes.large,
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
                        selectedNote.keyHighlights.forEachIndexed { idx, pt ->
                            HindiText(
                                text = "${idx + 1}. $pt",
                                fontSize = 13.5f
                            )
                        }
                    }
                }
                Button(
                    onClick = {
                        onToggleCompleted(
                            selectedNote.id,
                            selectedNote.title,
                            "NOTE",
                            selectedNote.subject,
                            record
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(if (record?.completed == true) "Reviewed" else "Mark Notes Read")
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun LiveClassCard(
    session: LiveClassSession,
    isBookmarked: Boolean,
    isCompleted: Boolean,
    onToggleRemind: () -> Unit,
    onToggleAttended: () -> Unit,
    onAskDoubt: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            1.dp,
            if (session.isLiveNow) LiveCrimson.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
        ),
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (session.isLiveNow) {
                        StatusPill(
                            label = "LIVE NOW",
                            containerColor = LiveCrimsonContainer,
                            contentColor = OnLiveCrimsonContainer,
                            leadingDotColor = LiveCrimson
                        )
                    } else {
                        StatusPill(
                            label = "Class ${session.classBand}",
                            containerColor = SaffronContainer,
                            contentColor = OnSaffronContainer
                        )
                    }
                    Text(
                        text = "${session.durationMinutes} min",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onToggleRemind) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                        contentDescription = "Remind me",
                        tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = session.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            HindiText(
                text = session.titleHindi,
                fontSize = 13f,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${session.scheduleText} • ${session.teacherName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onToggleAttended,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCompleted) EmeraldContainer else MaterialTheme.colorScheme.primary,
                        contentColor = if (isCompleted) OnEmeraldContainer else MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (isCompleted) "Attended" else "Mark Attended")
                }
                OutlinedButton(
                    onClick = onAskDoubt,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Ask Doubt")
                }
            }
        }
    }
}

@Composable
private fun VideoLectureCard(
    video: VideoLecture,
    isBookmarked: Boolean,
    isCompleted: Boolean,
    onOpen: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleCompleted: () -> Unit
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
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    label = "${video.subject} • Class ${video.classBand}",
                    containerColor = SaffronContainer,
                    contentColor = OnSaffronContainer
                )
                Row {
                    IconButton(onClick = onToggleCompleted) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = stringResource(R.string.cd_mark_complete),
                            tint = if (isCompleted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = stringResource(R.string.cd_bookmark),
                            tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            HindiText(
                text = video.title,
                fontSize = 15.5f,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
            Text(
                text = "${video.chapter} • ${video.teacherName} • ${video.durationLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onOpen,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Open Lecture Summary")
            }
        }
    }
}

@Composable
private fun StudyMaterialCard(
    item: StudyMaterialItem,
    isBookmarked: Boolean,
    isCompleted: Boolean,
    onOpen: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleCompleted: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            1.dp,
            if (item.pdfUrl != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onOpen)
            .testTag("study_material_${item.id}")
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        label = item.formatLabel,
                        containerColor = if (item.pdfUrl != null) MaterialTheme.colorScheme.primaryContainer else SaffronContainer,
                        contentColor = if (item.pdfUrl != null) MaterialTheme.colorScheme.onPrimaryContainer else OnSaffronContainer
                    )
                    Text(
                        text = "${item.pagesCount} pages",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    IconButton(onClick = onToggleCompleted) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = stringResource(R.string.cd_mark_complete),
                            tint = if (isCompleted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = stringResource(R.string.cd_bookmark),
                            tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            HindiText(
                text = item.title,
                fontSize = 15.5f,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
            HindiText(
                text = item.summaryHindi,
                fontSize = 13f,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3
            )
            Button(
                onClick = onOpen,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = if (item.pdfUrl != null) Icons.Rounded.PictureAsPdf else Icons.Rounded.Description,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(if (item.pdfUrl != null) stringResource(R.string.pdf_open_in_app) else "Read Chapter Notes")
            }
        }
    }
}
