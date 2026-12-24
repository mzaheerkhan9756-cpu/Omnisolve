package com.example.ui.subjects

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AcademicCatalog
import com.example.data.SolutionRecord
import com.example.data.SubjectId
import com.example.ui.components.SubjectBadge
import com.example.ui.theme.LocalOmniColors
import com.example.ui.theme.PlusJakartaSans

@Composable
fun SubjectsHomeScreen(
    recentHistory: List<SolutionRecord>,
    onSelectSubject: (SubjectId) -> Unit,
    onOpenHistory: (SolutionRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalOmniColors.current
    val subjects = AcademicCatalog.allSubjects

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.appBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Greeting
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.hero_title),
                        style = MaterialTheme.typography.displaySmall,
                        color = colors.heroTitle,
                        fontSize = 27.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.hero_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.heroSubtitle,
                        fontSize = 15.sp
                    )
                }
            }

            // 2-Column Subject Grid (exact layout: 2, 2, 1 left-aligned)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val rows = subjects.chunked(2)
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { subject ->
                                SubjectCard(
                                    subject = subject,
                                    onClick = { onSelectSubject(subject) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Recent Activity Section
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.recent_activity_title),
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = colors.sectionHeading,
                    modifier = Modifier.padding(start = 2.dp, bottom = 2.dp)
                )
            }

            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recent_activity_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.cardSurface,
                    shadowElevation = if (colors.isLightMode) 2.dp else 4.dp,
                    border = if (colors.isLightMode) BorderStroke(1.dp, colors.cardBorder) else null
                ) {
                    if (recentHistory.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = colors.cardChevron,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "Solved problems will appear here for quick review.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.cardSubtitle
                            )
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            recentHistory.take(8).forEachIndexed { index, record ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("recent_item_${index}")
                                        .clickable { onOpenHistory(record) }
                                        .padding(horizontal = 16.dp, vertical = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(
                                                SpanStyle(
                                                    color = colors.cardSubtitle,
                                                    fontWeight = FontWeight.Normal
                                                )
                                            ) {
                                                append("Solved: ")
                                            }
                                            withStyle(
                                                SpanStyle(
                                                    color = colors.cardTitle,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            ) {
                                                append(record.title)
                                            }
                                        },
                                        fontFamily = PlusJakartaSans,
                                        fontSize = 15.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = colors.cardChevron,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                if (index < recentHistory.take(8).lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        thickness = 1.dp,
                                        color = colors.cardDivider
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectCard(
    subject: SubjectId,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalOmniColors.current
    Surface(
        modifier = modifier
            .testTag("subject_card_${subject.name.lowercase()}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = colors.cardSurface,
        shadowElevation = if (colors.isLightMode) 2.dp else 4.dp,
        border = if (colors.isLightMode) BorderStroke(1.dp, colors.cardBorder) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 13.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Badge + uppercase category label
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SubjectBadge(subject = subject, size = 32.dp)
                Text(
                    text = subject.categoryLabel,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    lineHeight = 13.sp,
                    letterSpacing = 0.45.sp,
                    color = colors.cardSubtitle,
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title
            Text(
                text = subject.title,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 16.5.sp,
                lineHeight = 21.sp,
                color = colors.cardTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(3.dp))

            // Subtitle + subtle right chevron
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = subject.subtitle,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp,
                    color = colors.cardSubtitle,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colors.cardChevron,
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .size(18.dp)
                )
            }
        }
    }
}
