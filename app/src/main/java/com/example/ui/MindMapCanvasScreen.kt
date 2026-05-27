package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MindMapNodeEntity
import coil.compose.AsyncImage
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindMapCanvasScreen(
    viewModel: NoteViewModel,
    onBack: () -> Unit
) {
    val currentNote by viewModel.selectedNote.collectAsState()
    val nodes by viewModel.selectedNoteNodes.collectAsState()
    
    // Voice recording statuses for nodes creation
    val isRecordingAudio by viewModel.isRecordingAudio.collectAsState()
    val audioDuration by viewModel.audioDuration.collectAsState()
    val isPlayingAudio by viewModel.isPlayingAudio.collectAsState()

    var newNodeText by remember { mutableStateOf("") }
    var attachedImagePath by remember { mutableStateOf<String?>(null) }
    var activeRecordedVoicePath by remember { mutableStateOf<String?>(null) }

    // Dialogue prompts
    var showSketchPicker by remember { mutableStateOf(false) }
    var activeLinkingNodeId by remember { mutableStateOf<Long?>(null) }

    val presetImages = listOf(
        "https://images.unsplash.com/photo-1517842645767-c639042777db?w=200&q=80",
        "https://images.unsplash.com/photo-1434030216411-0b793f4b4173?w=200&q=80",
        "https://images.unsplash.com/photo-1531297484001-80022131f5a1?w=200&q=80",
        "https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?w=200&q=80"
    )

    if (currentNote == null) return

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Mind Map Workspace", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(currentNote!!.title.ifEmpty { "Draft Workspace" }, style = MaterialTheme.typography.bodySmall)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("mind_map_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
        ) {
            // Creators and recorders drawer
            Surface(
                tonalElevation = 4.dp,
                shape = RoundedCornerShape(0.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "Sprout Mind Map Card Node (Auto Dating & Numbering)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newNodeText,
                            onValueChange = { newNodeText = it },
                            placeholder = { Text("Topic name / task block...", fontSize = 12.sp) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("node_input_field"),
                            shape = RoundedCornerShape(10.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))

                        // Mic Rec button for node specific voice memo
                        IconButton(
                            onClick = {
                                if (isRecordingAudio) {
                                    val file = viewModel.stopVoiceRecording(saveAttachmentToSelectedNote = false)
                                    if (file != null) {
                                        activeRecordedVoicePath = file.absolutePath
                                    }
                                } else {
                                    viewModel.startVoiceRecording()
                                }
                            },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (isRecordingAudio) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = if (isRecordingAudio) Icons.Default.StopCircle else Icons.Default.Mic,
                                contentDescription = "Node Voice Memo",
                                tint = if (isRecordingAudio) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Preset sketch binder button
                        IconButton(
                            onClick = { showSketchPicker = true },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (attachedImagePath != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Bind Sketch image",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Add Button
                        IconButton(
                            onClick = {
                                if (newNodeText.isNotEmpty()) {
                                    viewModel.addMindMapNode(
                                        noteId = currentNote!!.id,
                                        text = newNodeText,
                                        imagePath = attachedImagePath,
                                        voicePath = activeRecordedVoicePath,
                                        // Random offset near center for sprout
                                        posX = 150f + (0..100).random(),
                                        posY = 200f + (0..100).random()
                                    )
                                    newNodeText = ""
                                    attachedImagePath = null
                                    activeRecordedVoicePath = null
                                }
                            },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("node_add_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add node")
                        }
                    }

                    // Recording indicator ticker
                    if (isRecordingAudio) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color.Red)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Voice recording for card: ${audioDuration}s / 60s cap", fontSize = 10.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Pre-staged card markers indicators
                    if (attachedImagePath != null || activeRecordedVoicePath != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (attachedImagePath != null) {
                                AttachmentIndicatorChip(label = "Blueprint ready", icon = Icons.Default.Image) { attachedImagePath = null }
                            }
                            if (activeRecordedVoicePath != null) {
                                AttachmentIndicatorChip(label = "Voice Memo ready", icon = Icons.Default.Mic) { activeRecordedVoicePath = null }
                            }
                        }
                    }
                }
            }

            // Dot-grid Drag-and-Line Canvas field
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                val lineColor = MaterialTheme.colorScheme.primary
                // Background coordinates dot rendering
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val dotSpacing = 30.dp.toPx()
                    val pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f, dotSpacing), 0f)
                    
                    // Draw node linkages
                    val nodeMap = nodes.associateBy { it.id }
                    nodes.forEach { node ->
                        val startX = node.posX + 100.dp.toPx() // link from middle-centers of card width
                        val startY = node.posY + 44.dp.toPx()
                        
                        val connectedIds = node.connectedToIds.split(",").filter { it.isNotEmpty() }
                        connectedIds.forEach { connIdStr ->
                            val linkedNode = nodeMap[connIdStr.toLongOrNull()]
                            if (linkedNode != null) {
                                val endX = linkedNode.posX + 100.dp.toPx()
                                val endY = linkedNode.posY + 44.dp.toPx()
                                
                                drawLine(
                                    color = lineColor,
                                    start = Offset(startX, startY),
                                    end = Offset(endX, endY),
                                    strokeWidth = 3.dp.toPx(),
                                    pathEffect = PathEffect.cornerPathEffect(10f)
                                )
                            }
                        }
                    }
                }

                // Instructions panel inside sandbox
                Text(
                    "Link: Click 'Link' on Card #1, then tap another Card. Drag cards to arrange.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp)
                )

                // Drag Card nodes loops
                nodes.forEach { node ->
                    MindMapCardNode(
                        node = node,
                        isConnectingActive = activeLinkingNodeId != null && activeLinkingNodeId != node.id,
                        isLinkSource = activeLinkingNodeId == node.id,
                        onDrag = { dx, dy ->
                            viewModel.updateMindMapNodePosition(node, node.posX + dx, node.posY + dy)
                        },
                        onDelete = { viewModel.deleteMindMapNode(node) },
                        onLinkTrigger = {
                            if (activeLinkingNodeId == null) {
                                activeLinkingNodeId = node.id
                            } else if (activeLinkingNodeId == node.id) {
                                activeLinkingNodeId = null
                            } else {
                                // Add dual connection linkage
                                viewModel.updateMindMapNodeConnections(node, activeLinkingNodeId!!)
                                viewModel.updateMindMapNodeConnections(nodeMapNodeLocal(nodes, activeLinkingNodeId!!), node.id)
                                activeLinkingNodeId = null
                            }
                        },
                        onPlayVoice = { path ->
                            viewModel.playVoiceNote(path)
                        },
                        isPlaying = isPlayingAudio
                    )
                }
            }
        }
    }

    // Illustrations selector popup
    if (showSketchPicker) {
        AlertDialog(
            onDismissRequest = { showSketchPicker = false },
            confirmButton = {
                TextButton(onClick = { showSketchPicker = false }) {
                    Text("Close")
                }
            },
            title = { Text("Choose Card Sketch") },
            text = {
                Column {
                    presetImages.forEachIndexed { i, url ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    attachedImagePath = url
                                    showSketchPicker = false
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            ) {
                                AsyncImage(model = url, contentDescription = null, modifier = Modifier.fillMaxSize())
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Illustration Blueprint #${i + 1}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        )
    }
}

private fun nodeMapNodeLocal(nodes: List<MindMapNodeEntity>, id: Long): MindMapNodeEntity {
    return nodes.first { it.id == id }
}

@Composable
fun MindMapCardNode(
    node: MindMapNodeEntity,
    isConnectingActive: Boolean,
    isLinkSource: Boolean,
    onDrag: (Float, Float) -> Unit,
    onDelete: () -> Unit,
    onLinkTrigger: () -> Unit,
    onPlayVoice: (String) -> Unit,
    isPlaying: Boolean
) {
    val dateStr = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(node.timestamp))

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = when {
            isLinkSource -> MaterialTheme.colorScheme.primaryContainer
            isConnectingActive -> MaterialTheme.colorScheme.secondaryContainer
            else -> MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isLinkSource) 3.dp else 1.dp,
            color = if (isLinkSource) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
        ),
        tonalElevation = 8.dp,
        modifier = Modifier
            .offset { IntOffset(node.posX.roundToInt(), node.posY.roundToInt()) }
            .width(200.dp)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x, dragAmount.y)
                }
            }
            .testTag("mind_map_card_${node.id}")
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Header: Numbering and deletion
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Node #${node.nodeNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row {
                    IconButton(onClick = onLinkTrigger, modifier = Modifier.size(20.dp)) {
                        Icon(
                            imageVector = if (isLinkSource) Icons.Default.Close else Icons.Default.Link,
                            contentDescription = "Link node",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = onDelete, modifier = Modifier.size(20.dp)) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete node",
                            tint = Color.Red.copy(alpha = 0.8f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Body text
            Text(
                text = node.text,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Transcription review if available
            if (!node.transcription.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = node.transcription,
                    style = MaterialTheme.typography.labelSmall,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    fontSize = 8.sp,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2
                )
            }

            // Image attachment preview inside node
            node.imagePath?.let { path ->
                Spacer(modifier = Modifier.height(6.dp))
                Box(modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(6.dp))) {
                    AsyncImage(model = path, contentDescription = null, modifier = Modifier.fillMaxSize())
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Footer auto-date and mini play record buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(dateStr, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                
                if (node.voicePath != null) {
                    IconButton(
                        onClick = { onPlayVoice(node.voicePath) },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                            contentDescription = "Play Node Memo",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AttachmentIndicatorChip(label: String, icon: ImageVector, onClear: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(10.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, fontSize = 8.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = null,
            modifier = Modifier
                .size(10.dp)
                .clickable { onClear() },
            tint = MaterialTheme.colorScheme.primary
        )
    }
}
