package com.example.ui.subjects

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AcademicCatalog
import com.example.data.GradeLevel
import com.example.data.SubjectId
import com.example.data.TopicItem
import com.example.ui.components.SubjectBadge
import com.example.ui.theme.LocalOmniColors
import com.example.ui.theme.PlusJakartaSans

@Composable
fun SubjectGradesScreen(
    subject: SubjectId,
    onSelectTopic: (TopicItem) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val colors = LocalOmniColors.current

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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Back + Subject Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("grades_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = colors.heroTitle
                        )
                    }
                    SubjectBadge(subject = subject, size = 38.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = subject.title,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            color = colors.heroTitle
                        )
                        Text(
                            text = "Ordered from Elementary to University",
                            fontFamily = PlusJakartaSans,
                            fontSize = 12.5.sp,
                            color = colors.heroSubtitle
                        )
                    }
                }
            }

            // Strictly ordered lowest-to-highest grade sections
            AcademicCatalog.allGradeLevels.forEach { gradeLevel ->
                val topics = AcademicCatalog.topicsFor(subject, gradeLevel)
                if (topics.isNotEmpty()) {
                    item(key = gradeLevel.name) {
                        GradeTierSection(
                            gradeLevel = gradeLevel,
                            topics = topics,
                            onSelectTopic = onSelectTopic
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GradeTierSection(
    gradeLevel: GradeLevel,
    topics: List<TopicItem>,
    onSelectTopic: (TopicItem) -> Unit
) {
    val colors = LocalOmniColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Tier Header with progression number pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(start = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(gradeLevel.accentColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = gradeLevel.order.toString(),
                    color = Color.White,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
            }
            Column {
                Text(
                    text = gradeLevel.title,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = colors.heroTitle
                )
                Text(
                    text = gradeLevel.gradeRange,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp,
                    color = colors.heroSubtitle
                )
            }
        }

        // Topic cards wrapped in crisp white container card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = colors.cardSurface,
            shadowElevation = if (colors.isLightMode) 2.dp else 4.dp,
            border = if (colors.isLightMode) BorderStroke(1.dp, colors.cardBorder) else null
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                topics.forEachIndexed { index, topic ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("topic_card_${topic.id}")
                            .clickable { onSelectTopic(topic) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(gradeLevel.accentColor)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = topic.title,
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp,
                                color = colors.cardTitle
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = topic.description,
                                fontFamily = PlusJakartaSans,
                                fontSize = 12.5.sp,
                                color = colors.cardSubtitle,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.cardChevron,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    if (index < topics.lastIndex) {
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
