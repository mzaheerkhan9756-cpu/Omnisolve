package com.example.ui.subjects

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.SolutionRecord
import com.example.data.TopicItem
import com.example.ui.components.MathRichText
import com.example.ui.components.SubjectBadge
import com.example.ui.theme.AnswerBgTint
import com.example.ui.theme.AnswerBorderTint
import com.example.ui.theme.AnswerInk
import com.example.ui.theme.ErrorBgTint
import com.example.ui.theme.ErrorInk
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LocalOmniColors
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.ShieldBlueBottom
import java.io.File

@Composable
fun SolverScreen(
    topic: TopicItem?,
    historyRecord: SolutionRecord?,
    problemInput: String,
    attachedBitmap: Bitmap?,
    solverState: SolverUiState,
    onProblemInputChange: (String) -> Unit,
    onAttachImageUri: (Uri) -> Unit,
    onClearImage: () -> Unit,
    onSolve: () -> Unit,
    onDeleteHistory: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val colors = LocalOmniColors.current
    val isHistoryOnly = topic == null && historyRecord != null

    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onAttachImageUri(uri)
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = tempCameraUri
        if (success && uri != null) {
            onAttachImageUri(uri)
        }
    }

    fun launchCameraCapture() {
        val dir = File(context.cacheDir, "solver_photos").apply { mkdirs() }
        val photoFile = File(dir, "problem_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            photoFile
        )
        tempCameraUri = uri
        takePictureLauncher.launch(uri)
    }

    val headerSubject = topic?.subject ?: historyRecord!!.subject
    val headerTitle = topic?.title ?: historyRecord!!.title
    val headerSubtitle = topic?.let { "${it.gradeLevel.title} · ${it.gradeLevel.gradeRange}" }
        ?: "${historyRecord!!.gradeLevel.title} · ${historyRecord.topicTitle}"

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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("solver_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = colors.heroTitle
                        )
                    }
                    SubjectBadge(subject = headerSubject, size = 36.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = headerTitle,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = colors.heroTitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = headerSubtitle,
                            fontFamily = PlusJakartaSans,
                            fontSize = 12.sp,
                            color = colors.heroSubtitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (isHistoryOnly && historyRecord != null) {
                        IconButton(
                            onClick = { onDeleteHistory(historyRecord.id) },
                            modifier = Modifier.testTag("delete_history_item_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete_item),
                                tint = colors.heroSubtitle
                            )
                        }
                    }
                }
            }

            // Input Workspace (shown when solving inside a topic)
            if (topic != null) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = colors.cardSurface,
                        shadowElevation = 3.dp,
                        border = if (colors.isLightMode) BorderStroke(1.dp, colors.cardBorder) else null
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Enter your problem or attach a photo",
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = InkPrimary
                            )

                            OutlinedTextField(
                                value = problemInput,
                                onValueChange = onProblemInputChange,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("solver_problem_input"),
                                placeholder = {
                                    Text(
                                        text = "Type an equation, word problem, or chemistry reaction…",
                                        fontFamily = PlusJakartaSans,
                                        fontSize = 13.5.sp,
                                        color = InkSecondary.copy(alpha = 0.7f)
                                    )
                                },
                                minLines = 3,
                                maxLines = 6,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = InkPrimary,
                                    unfocusedTextColor = InkPrimary,
                                    focusedBorderColor = topic.subject.badgeColor,
                                    unfocusedBorderColor = Color(0xFFD0D7E2),
                                    focusedContainerColor = Color(0xFFF8FAFC),
                                    unfocusedContainerColor = Color(0xFFF8FAFC)
                                )
                            )

                            // Attached Photo Preview
                            AnimatedVisibility(visible = attachedBitmap != null) {
                                attachedBitmap?.let { bmp ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(150.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(1.dp, Color(0xFFD0D7E2), RoundedCornerShape(12.dp))
                                    ) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = "Attached problem photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        IconButton(
                                            onClick = onClearImage,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(6.dp)
                                                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove photo",
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Photo / Camera / Solve Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("solver_photo_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoLibrary,
                                        contentDescription = null,
                                        tint = InkPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = stringResource(R.string.solver_photo_btn),
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp,
                                        color = InkPrimary
                                    )
                                }

                                OutlinedButton(
                                    onClick = { launchCameraCapture() },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("solver_camera_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CameraAlt,
                                        contentDescription = null,
                                        tint = InkPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = stringResource(R.string.solver_camera_btn),
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp,
                                        color = InkPrimary
                                    )
                                }

                                Button(
                                    onClick = onSolve,
                                    enabled = solverState !is SolverUiState.Loading,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ShieldBlueBottom,
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("solver_submit_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Solve",
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Sample Problem Chips
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Try a sample problem",
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = colors.heroSubtitle,
                            modifier = Modifier.padding(start = 2.dp)
                        )
                        topic.sampleProblems.forEachIndexed { idx, sample ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sample_problem_${idx}")
                                    .clickable { onProblemInputChange(sample) },
                                shape = RoundedCornerShape(14.dp),
                                color = colors.panelSurface,
                                border = BorderStroke(1.dp, colors.panelBorder)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = sample,
                                        fontFamily = PlusJakartaSans,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp,
                                        color = colors.heroTitle
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (historyRecord != null) {
                // Prompt recap card when reopened from Recent Activity
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.panelSurface,
                        border = BorderStroke(1.dp, colors.panelBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "PROBLEM",
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.8.sp,
                                color = colors.heroSubtitle
                            )
                            MathRichText(
                                source = historyRecord.problemText,
                                color = colors.heroTitle,
                                fontSize = 14.5.sp
                            )
                        }
                    }
                }
            }

            // Loading / Error / Structured Solution Result
            when (val state = solverState) {
                is SolverUiState.Idle -> Unit
                is SolverUiState.Loading -> {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = colors.cardSurface
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(26.dp),
                                    color = ShieldBlueBottom,
                                    strokeWidth = 3.dp
                                )
                                Column {
                                    Text(
                                        text = state.statusMessage,
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "Breaking down equations step by step…",
                                        fontFamily = PlusJakartaSans,
                                        fontSize = 12.5.sp,
                                        color = InkSecondary
                                    )
                                }
                            }
                        }
                    }
                }
                is SolverUiState.Error -> {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("solver_error_card"),
                            shape = RoundedCornerShape(16.dp),
                            color = ErrorBgTint,
                            border = BorderStroke(1.dp, ErrorInk.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = ErrorInk
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Unable to solve",
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = ErrorInk
                                    )
                                    Text(
                                        text = state.message,
                                        fontFamily = PlusJakartaSans,
                                        fontSize = 12.5.sp,
                                        color = ErrorInk
                                    )
                                }
                            }
                        }
                    }
                }
                is SolverUiState.Success -> {
                    val sol = state.solution

                    // 1. Given Data
                    item {
                        SolutionSectionCard(
                            title = stringResource(R.string.solver_given_data),
                            icon = Icons.Rounded.Info,
                            accentColor = Color(0xFF0C6F7D)
                        ) {
                            MathRichText(
                                source = sol.givenData,
                                color = InkPrimary,
                                fontSize = 14.5.sp
                            )
                        }
                    }

                    // 2. Formula Used
                    item {
                        SolutionSectionCard(
                            title = stringResource(R.string.solver_formula_used),
                            icon = Icons.Rounded.Functions,
                            accentColor = Color(0xFF7B2CBF)
                        ) {
                            MathRichText(
                                source = sol.formulaUsed,
                                color = InkPrimary,
                                fontSize = 15.5.sp,
                                displayBoxed = true
                            )
                        }
                    }

                    // 3. Step-by-Step Calculation
                    item {
                        SolutionSectionCard(
                            title = stringResource(R.string.solver_steps),
                            icon = Icons.Rounded.AutoAwesome,
                            accentColor = Color(0xFFF57C00)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                sol.steps.forEachIndexed { idx, stepText ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 2.dp)
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF252946)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = (idx + 1).toString(),
                                                color = Color.White,
                                                fontFamily = PlusJakartaSans,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp
                                            )
                                        }
                                        MathRichText(
                                            source = stepText,
                                            color = InkPrimary,
                                            fontSize = 14.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. Final Answer
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("solver_final_answer_card"),
                            shape = RoundedCornerShape(18.dp),
                            color = AnswerBgTint,
                            border = BorderStroke(1.5.dp, AnswerBorderTint)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = AnswerInk,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.solver_final_answer),
                                            fontFamily = PlusJakartaSans,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.5.sp,
                                            color = AnswerInk
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("OmniSolve Answer", sol.finalAnswer))
                                            Toast.makeText(context, "Answer copied", Toast.LENGTH_SHORT).show()
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ContentCopy,
                                            contentDescription = stringResource(R.string.cd_copy_result),
                                            tint = AnswerInk,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                MathRichText(
                                    source = sol.finalAnswer,
                                    color = AnswerInk,
                                    fontSize = 16.sp,
                                    displayBoxed = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SolutionSectionCard(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Text(
                    text = title,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = InkPrimary
                )
            }
            content()
        }
    }
}
