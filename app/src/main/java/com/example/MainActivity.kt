package com.example

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.NoteRepository
import com.example.ui.AppScreen
import com.example.ui.DashboardScreen
import com.example.ui.MindMapCanvasScreen
import com.example.ui.NoteEditorScreen
import com.example.ui.NoteViewModel
import com.example.ui.NoteViewModelFactory
import com.example.ui.theme.NoteSyncTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize DB and Repository layers
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = NoteRepository(applicationContext, database.noteDao())

        // 2. Instantiate Main State Driver
        val viewModel = ViewModelProvider(
            this,
            NoteViewModelFactory(applicationContext, repository)
        )[NoteViewModel::class.java]

        // 3. Set content layout with tailored design systems
        setContent {
            NoteSyncTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val currentScreen by viewModel.currentScreen.collectAsState()
                    val activeAlert by viewModel.activeAlert.collectAsState()

                    activeAlert?.let { alert ->
                        AlertDialog(
                            onDismissRequest = { viewModel.dismissAlert() },
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (alert.type == "ALARM") Icons.Default.Alarm else Icons.Default.Timer,
                                        contentDescription = alert.type,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (alert.type == "ALARM") "Alarm Alert" else "Timer Completed",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            },
                            text = {
                                Column {
                                    Text(
                                        text = alert.taskTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = alert.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            confirmButton = {
                                Button(
                                    onClick = { viewModel.dismissAlert() }
                                ) {
                                    Text("Dismiss")
                                }
                            }
                        )
                    }

                    when (currentScreen) {
                        AppScreen.Dashboard -> {
                            DashboardScreen(
                                viewModel = viewModel,
                                onAddNote = {
                                    viewModel.navigateTo(AppScreen.NoteEditor, null)
                                },
                                onEditNote = { note ->
                                    viewModel.navigateTo(AppScreen.NoteEditor, note)
                                },
                                onOpenMindMap = { note ->
                                    viewModel.navigateTo(AppScreen.MindMapCanvas, note)
                                }
                            )
                        }
                        AppScreen.NoteEditor -> {
                            NoteEditorScreen(
                                viewModel = viewModel,
                                onBack = {
                                    viewModel.navigateTo(AppScreen.Dashboard, null)
                                }
                            )
                        }
                        AppScreen.MindMapCanvas -> {
                            MindMapCanvasScreen(
                                viewModel = viewModel,
                                onBack = {
                                    viewModel.navigateTo(AppScreen.Dashboard, null)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
