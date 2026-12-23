package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CoachingCurriculum
import com.example.data.FacultyMember
import com.example.data.QuizSet
import com.example.data.StudentProfile
import com.example.data.StudyMaterialItem
import com.example.ui.components.ClassBandFilterRow
import com.example.ui.components.HindiText
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.OnSaffronContainer
import com.example.ui.theme.SaffronBright
import com.example.ui.theme.SaffronContainer

@Composable
fun HomeScreen(
    profile: StudentProfile?,
    fallbackName: String,
    selectedClassBand: String,
    unreadNoticesCount: Int,
    onSelectClassBand: (String) -> Unit,
    onOpenAdmission: () -> Unit,
    onOpenLearnTab: (Int) -> Unit,
    onOpenTestsTab: (Int) -> Unit,
    onStartQuiz: (QuizSet) -> Unit,
    onOpenDoubts: (String?) -> Unit,
    onOpenFees: () -> Unit,
    onOpenNotices: () -> Unit,
    onOpenClassesRoadmap: () -> Unit,
    onOpenDashboard: () -> Unit,
    onOpenPdf: (StudyMaterialItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val studentName = profile?.studentName?.ifBlank { fallbackName } ?: fallbackName
    val firstName = studentName.substringBefore(" ").ifBlank { "Student" }
    val class10TotalQuestions = CoachingCurriculum.quizSets
        .filter { it.classBand == "Class 10" }
        .sumOf { it.questions.size }
    val dailyQuiz = CoachingCurriculum.quizSets.first()
    val featuredPdf = CoachingCurriculum.studyMaterials.firstOrNull { it.pdfUrl != null }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.margdarshan_emblem_1797863449780),
                        contentDescription = stringResource(R.string.cd_app_logo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Column {
                        Text(
                            text = "Margdarshan Coaching",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Bhagwatpur, Supaul • Namaste, $firstName",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onOpenNotices,
                    modifier = Modifier.testTag("home_notifications_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadNoticesCount > 0) {
                                Badge(containerColor = LiveCrimson) {
                                    Text(unreadNoticesCount.toString(), color = Color.White)
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = stringResource(R.string.cd_notifications),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = NavyPrimary,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_campus_1797863467205),
                        contentDescription = stringResource(R.string.cd_hero_campus),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(216.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(216.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        NavyDark.copy(alpha = 0.92f),
                                        NavyPrimary.copy(alpha = 0.72f),
                                        NavyDark.copy(alpha = 0.35f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusPill(
                            label = "Classes 1–12 • Admissions Open",
                            containerColor = SaffronBright,
                            contentColor = NavyDark
                        )
                        HindiText(
                            text = stringResource(R.string.coaching_tagline),
                            color = SaffronBright,
                            fontSize = 14f,
                            fontWeight = FontWeight.SemiBold
                        )
                        HindiText(
                            text = stringResource(R.string.coaching_promise),
                            color = Color.White,
                            fontSize = 21f,
                            fontWeight = FontWeight.Bold
                        )
                        HindiText(
                            text = stringResource(R.string.admission_subtitle),
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 13f
                        )
                        Spacer(Modifier.height(6.dp))
                        val monthlyFee = CoachingCurriculum.monthlyFeeForClass(profile?.className ?: "Class 10")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onOpenAdmission,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SaffronBright,
                                    contentColor = NavyDark
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("hero_admission_button")
                            ) {
                                Text(
                                    text = "Admission ₹99",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Button(
                                onClick = onOpenFees,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White.copy(alpha = 0.2f),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("hero_monthly_fee_button")
                            ) {
                                Text(
                                    text = "Monthly ₹$monthlyFee",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            ClassBandFilterRow(
                selectedBand = selectedClassBand,
                onSelectBand = onSelectClassBand
            )
        }

        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .clickable { onOpenTestsTab(2) }
                    .testTag("home_daily_practice_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.secondary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Quiz,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Class 10th $class10TotalQuestions+ Question Bank",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        HindiText(
                            text = "कक्षा 10 के सभी विषयों के $class10TotalQuestions+ महत्वपूर्ण वस्तुनिष्ठ प्रश्न",
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                            fontSize = 12.5f
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        if (featuredPdf != null) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                        .clickable { onOpenPdf(featuredPdf) }
                        .testTag("home_featured_pdf_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PictureAsPdf,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            StatusPill(
                                label = "Featured PDF • Class 10",
                                containerColor = SaffronContainer,
                                contentColor = OnSaffronContainer
                            )
                            HindiText(
                                text = featuredPdf.title,
                                fontSize = 14.5f,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            HindiText(
                                text = "दो चर वाले रैखिक समीकरण युग्म • ऐप में पढ़ें",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12f,
                                maxLines = 1
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Our Teachers",
                    subtitleHindi = "अनुभवी शिक्षकों के मार्गदर्शन में विशेष तैयारी"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CoachingCurriculum.facultyMembers.forEach { teacher ->
                        FacultySpotlightCard(
                            teacher = teacher,
                            onAskDoubt = { onOpenDoubts(teacher.name) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Explore Features",
                    subtitleHindi = "कक्षा 1 से 12 तक की संपूर्ण सुविधाएँ"
                )
                val shortcuts = listOf(
                    QuickShortcut("Admission ₹99", "UPI / QR नामांकन", Icons.Rounded.Badge, onOpenAdmission),
                    QuickShortcut("Video Lectures", "वीडियो देखें", Icons.Rounded.PlayCircle, { onOpenLearnTab(0) }),
                    QuickShortcut("Notes & PDF", "स्टडी मटेरियल", Icons.Rounded.Description, { onOpenLearnTab(1) }),
                    QuickShortcut("Test Series", "ऑनलाइन टेस्ट", Icons.Rounded.Assignment, { onOpenTestsTab(1) }),
                    QuickShortcut("Mock Tests", "अपनी तैयारी परखें", Icons.Rounded.School, { onOpenTestsTab(2) }),
                    QuickShortcut("Online Results", "रिजल्ट देखें", Icons.Rounded.Star, { onOpenTestsTab(3) }),
                    QuickShortcut("Fee Payment", "ऑनलाइन फीस", Icons.Rounded.AccountBalanceWallet, onOpenFees),
                    QuickShortcut("Doubt Support", "सवाल पूछें", Icons.Rounded.Forum, { onOpenDoubts(null) }),
                    QuickShortcut("All Classes 1–12", "विशेष तैयारी", Icons.Rounded.MenuBook, onOpenClassesRoadmap),
                    QuickShortcut("Student Hub", "डैशबोर्ड", Icons.Rounded.Dashboard, onOpenDashboard),
                    QuickShortcut("Notices", "जरूरी सूचनाएँ", Icons.Rounded.Campaign, onOpenNotices),
                    QuickShortcut("10th 110+ Qs", "बोर्ड प्रश्न बैंक", Icons.Rounded.Quiz, { onStartQuiz(dailyQuiz) })
                )
                shortcuts.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { item ->
                            QuickShortcutCard(
                                shortcut = item,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .clickable(onClick = onOpenClassesRoadmap)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Special Preparation (Classes 1–12)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        HindiText(
                            text = "हिंदी, गणित एवं सभी विषयों की विशेष तैयारी",
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                            fontSize = 12.5f
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HindiText(
                        text = stringResource(R.string.coaching_motto),
                        color = MaterialTheme.colorScheme.secondary,
                        fontSize = 16f,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Margdarshan Coaching • Bhagwatpur, Supaul",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { dialCoachingPhone(context) }
                            .testTag("home_helpline_call_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = "Call Coaching Helpline",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Helpline: +91 ${CoachingCurriculum.COACHING_PHONE_NUMBER}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class QuickShortcut(
    val title: String,
    val subtitleHindi: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
private fun QuickShortcutCard(
    shortcut: QuickShortcut,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = shortcut.onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = shortcut.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = shortcut.title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                HindiText(
                    text = shortcut.subtitleHindi,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11f,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun FacultySpotlightCard(
    teacher: FacultyMember,
    onAskDoubt: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Image(
                painter = painterResource(id = teacher.avatarRes),
                contentDescription = teacher.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.5.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                        shape = CircleShape
                    )
            )
            Text(
                text = teacher.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = teacher.subjects,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            HindiText(
                text = teacher.bioHindi,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11f,
                maxLines = 2
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onAskDoubt)
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Ask Doubt",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}
