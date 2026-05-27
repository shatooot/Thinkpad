package com.example.ui

import android.app.DatePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NoteEntity
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    viewModel: NoteViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val currentNote by viewModel.selectedNote.collectAsState()

    // Form inputs
    var title by remember { mutableStateOf(currentNote?.title ?: "") }
    var content by remember { mutableStateOf(currentNote?.content ?: "") }
    var type by remember { mutableStateOf(currentNote?.type ?: "NOTE") } // "NOTE", "TASK", "EVENT"
    var priority by remember { mutableStateOf(currentNote?.priority ?: "Medium") }
    var rawDueDate by remember { mutableStateOf(currentNote?.dueDate) }
    var isCompleted by remember { mutableStateOf(currentNote?.isCompleted ?: false) }

    // Media fields
    var imagePath by remember { mutableStateOf(currentNote?.imagePath) }
    val audioPath by remember {
        derivedStateOf { currentNote?.audioPath }
    }
    val videoPath by remember {
        derivedStateOf { currentNote?.videoPath }
    }
    val transcription by remember {
        derivedStateOf { currentNote?.transcription }
    }

    // Local screen options
    var isEditTab by remember { mutableStateOf(true) } // true: Edit, false: Preview parsed Markdown
    val scrollState = rememberScrollState()

    // Voice recording states from viewModel
    val isRecordingAudio by viewModel.isRecordingAudio.collectAsState()
    val audioDuration by viewModel.audioDuration.collectAsState()
    val isPlayingAudio by viewModel.isPlayingAudio.collectAsState()

    // Video recording states
    val isRecordingVideo by viewModel.isRecordingVideo.collectAsState()
    val videoDuration by viewModel.videoDuration.collectAsState()

    // Markdown Guide Modal dialog
    var showMarkdownGuide by remember { mutableStateOf(false) }

    // Library of beautiful pre-bundled illustration templates
    var showSketchPicker by remember { mutableStateOf(false) }
    val presetSketches = listOf(
        "https://images.unsplash.com/photo-1517842645767-c639042777db?w=400&q=80", // brainstorming pencil
        "https://images.unsplash.com/photo-1434030216411-0b793f4b4173?w=400&q=80", // planning draft
        "https://images.unsplash.com/photo-1531297484001-80022131f5a1?w=400&q=80", // code monitor
        "https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?w=400&q=80"  // analytics board
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (currentNote == null) "Create Note" else "Edit Draft",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("editor_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Delete Note button
                    if (currentNote != null) {
                        IconButton(
                            onClick = {
                                viewModel.deleteNote(currentNote!!)
                                onBack()
                            },
                            modifier = Modifier.testTag("editor_delete_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Trash Note",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    
                    // Save Button
                    IconButton(
                        onClick = {
                            viewModel.saveNote(
                                title = title,
                                content = content,
                                type = type,
                                dueDate = rawDueDate,
                                priority = priority,
                                isCompleted = isCompleted,
                                imagePath = imagePath,
                                audioPath = audioPath,
                                videoPath = videoPath,
                                transcription = transcription
                            )
                        },
                        modifier = Modifier.testTag("editor_save_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Save Note",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Note type toggles: Note vs Task vs Event
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val types = listOf("NOTE", "TASK", "EVENT")
                types.forEach { t ->
                    val selected = type.uppercase() == t
                    Button(
                        onClick = { type = t },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                            .testTag("type_tab_$t"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        val icon = when (t) {
                            "TASK" -> Icons.Default.TaskAlt
                            "EVENT" -> Icons.Default.Event
                            else -> Icons.Default.Notes
                        }
                        Icon(icon, contentDescription = t, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(t, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Edit vs Raw Preview tabs
            TabRow(
                selectedTabIndex = if (isEditTab) 0 else 1,
                modifier = Modifier.fillMaxWidth(),
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = isEditTab,
                    onClick = { isEditTab = true },
                    text = { Text("Compose Markdown") }
                )
                Tab(
                    selected = !isEditTab,
                    onClick = { isEditTab = false },
                    text = { Text("Parsed Preview") }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (!isEditTab) {
                // Interactive Preview area
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = title.ifEmpty { "Untitled Document" },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    MarkdownText(
                        markdown = content.ifEmpty { "*No markdown text drafted. Compose notes next to local recordings to compile thoughts.*" }
                    )
                    
                    // Connected visual media preview
                    imagePath?.let { path ->
                        Spacer(modifier = Modifier.height(16.dp))
                        Box(modifier = Modifier.clip(RoundedCornerShape(12.dp))) {
                            AsyncImage(
                                model = path,
                                contentDescription = "Attached visual",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentScale = ContentScale.Fit
                            )
                        }
                    }
                }
            } else {
                // Formatting controls + TextInputs block
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .fillMaxWidth()
                ) {
                    // Document Title
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = { Text("Untitled Title") },
                        textStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .testTag("editor_title_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Priority / Due date fields (visible if TASK / EVENT)
                    if (type == "TASK" || type == "EVENT") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (type == "TASK") {
                                var expandedPriority by remember { mutableStateOf(false) }
                                Box(modifier = Modifier.weight(1f)) {
                                    OutlinedButton(
                                        onClick = { expandedPriority = true },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Priority: $priority", fontSize = 12.sp)
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                    }
                                    DropdownMenu(
                                        expanded = expandedPriority,
                                        onDismissRequest = { expandedPriority = false }
                                    ) {
                                        listOf("Low", "Medium", "High").forEach { pr ->
                                            DropdownMenuItem(
                                                text = { Text(pr) },
                                                onClick = {
                                                    priority = pr
                                                    expandedPriority = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            // Due Date trigger
                            val dateLabel = if (rawDueDate == null) "Choose Due Date" else {
                                SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(rawDueDate!!))
                            }
                            OutlinedButton(
                                onClick = {
                                    val calendar = Calendar.getInstance()
                                    if (rawDueDate != null) calendar.timeInMillis = rawDueDate!!
                                    DatePickerDialog(
                                        context,
                                        { _, y, m, d ->
                                            val selectedCal = Calendar.getInstance()
                                            selectedCal.set(y, m, d)
                                            rawDueDate = selectedCal.timeInMillis
                                        },
                                        calendar.get(Calendar.YEAR),
                                        calendar.get(Calendar.MONTH),
                                        calendar.get(Calendar.DAY_OF_MONTH)
                                    ).show()
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(dateLabel, fontSize = 11.sp, maxLines = 1)
                            }
                        }
                    }

                    if (type == "TASK" && currentNote != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        TaskTimingControlCenter(
                            note = currentNote!!,
                            viewModel = viewModel
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    // Markdown injection toolbar
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                FormatButton(icon = Icons.Default.FormatSize, desc = "Headline") {
                                    content += "\n## Heading"
                                }
                                FormatButton(icon = Icons.Default.FormatBold, desc = "Bold") {
                                    content += " **bold text** "
                                }
                                FormatButton(icon = Icons.Default.FormatListBulleted, desc = "Unordered list") {
                                    content += "\n- Bullet item "
                                }
                                FormatButton(icon = Icons.Default.HorizontalRule, desc = "Separator") {
                                    content += "\n---\n"
                                }
                                FormatButton(icon = Icons.Default.FormatQuote, desc = "Quotations") {
                                    content += "\n> Quote item"
                                }
                            }
                            IconButton(onClick = { showMarkdownGuide = true }) {
                                Icon(
                                    Icons.Default.HelpOutline,
                                    contentDescription = "Format Help",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Markdown Body Content Editor
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        placeholder = { Text("Draft markdown content, jobs scope, team milestones...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp)
                            .testTag("editor_body_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // --- Media Panel Section (Voice Note, Video Note, Sketch) ---
                    Text(
                        text = "Document Media Blueprint",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Voice Note Recorder Trigger
                        Button(
                            onClick = {
                                if (isRecordingAudio) {
                                    viewModel.stopVoiceRecording(saveAttachmentToSelectedNote = true)
                                } else {
                                    viewModel.startVoiceRecording()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRecordingAudio) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isRecordingAudio) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("audio_record_trigger")
                        ) {
                            Icon(
                                imageVector = if (isRecordingAudio) Icons.Default.StopCircle else Icons.Default.Mic,
                                contentDescription = "Voice note capture"
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isRecordingAudio) "Stop (${audioDuration}s)" else "Voice Rec", fontSize = 11.sp, maxLines = 1)
                        }

                        // Video note (1-Min record) trigger
                        Button(
                            onClick = {
                                if (isRecordingVideo) {
                                    viewModel.stopVideoRecording(saveAttachmentToSelectedNote = true)
                                } else {
                                    viewModel.startVideoRecording()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRecordingVideo) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isRecordingVideo) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("video_record_trigger")
                        ) {
                            Icon(
                                imageVector = if (isRecordingVideo) Icons.Default.StopCircle else Icons.Default.Videocam,
                                contentDescription = "Video capture"
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isRecordingVideo) "Stop (${videoDuration}s)" else "1m Video", fontSize = 11.sp, maxLines = 1)
                        }

                        // Sketch illustrator attachment
                        Button(
                            onClick = { showSketchPicker = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sketch_assign_trigger")
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Sketch illustration picker")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Illustration", fontSize = 11.sp, maxLines = 1)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Audio Playback block (if audio exists)
                    audioPath?.let { path ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("Voice Transcription", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = transcription ?: "Analyzing audio transcription...",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontStyle = FontStyle.Italic,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        if (isPlayingAudio) viewModel.stopPlayingVoiceNote() else viewModel.playVoiceNote(path)
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingAudio) Icons.Default.PauseCircleFilled else Icons.Default.PlayCircleFilled,
                                        contentDescription = "Play/Pause audio note",
                                        modifier = Modifier.size(36.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    // Video note player mock (if video exists)
                    videoPath?.let { path ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Videocam, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Immediate Video Note Captured", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.Black),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Simulating interactive play loop on media container
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.PlayCircle, contentDescription = "Play MP4 capture", tint = Color.White, modifier = Modifier.size(48.dp))
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Interactive 1-Min Playback Player", color = Color.White, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    // Image attachment block (if image exists)
                    imagePath?.let { path ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Image Blueprint attachment", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    IconButton(
                                        onClick = { imagePath = null },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove photo", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                AsyncImage(
                                    model = path,
                                    contentDescription = "Selected drawing",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }
                    }

                    // Camera Simulator overlay (if actively recording video)
                    AnimatedVisibility(visible = isRecordingVideo) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            color = Color.Black,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                // Flashing record symbol and grid lines
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(Color.Red)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("REC VIDEO: ${videoDuration}s / 60s LIMIT", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Camera Active Frame Buffer", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Markdown Guide Modal Sheet
    if (showMarkdownGuide) {
        AlertDialog(
            onDismissRequest = { showMarkdownGuide = false },
            confirmButton = {
                TextButton(onClick = { showMarkdownGuide = false }) {
                    Text("Understood")
                }
            },
            title = { Text("Markdown Guide Quick Reference") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    MarkdownRuleRow(syntax = "## Header", desc = "Creates a subsection Heading")
                    MarkdownRuleRow(syntax = "**text**", desc = "Formats matching words in BOLD weights")
                    MarkdownRuleRow(syntax = "- List item", desc = "Applies leading bullet markers")
                    MarkdownRuleRow(syntax = "---", desc = "Inserts a divider horizontal line rules")
                    MarkdownRuleRow(syntax = "> Text Block", desc = "Formats quote lines inside warm background bounds")
                }
            }
        )
    }

    // Illustration sketch picker Dialog
    if (showSketchPicker) {
        AlertDialog(
            onDismissRequest = { showSketchPicker = false },
            confirmButton = {
                TextButton(onClick = { showSketchPicker = false }) {
                    Text("Close")
                }
            },
            title = { Text("Select Blueprint Illustration") },
            text = {
                Column {
                    Text("Select a beautiful conceptual illustration to store next to markdown content and voice notes instantly:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presetSketches.forEachIndexed { i, url ->
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable {
                                        imagePath = url
                                        viewModel.attachImage(url)
                                        showSketchPicker = false
                                    }
                            ) {
                                AsyncImage(
                                    model = url,
                                    contentDescription = "Sketch option $i",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun FormatButton(icon: ImageVector, desc: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(34.dp)) {
        Icon(imageVector = icon, contentDescription = desc, modifier = Modifier.size(18.dp))
    }
}

@Composable
fun MarkdownRuleRow(syntax: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(syntax, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
        Text(desc, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
    }
}
