package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppDatabase
import com.example.data.ResumeRepository
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

enum class AppScreen {
    DASHBOARD,
    CREATE,
    PREVIEW,
    EDIT
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Room Database & Repository initialization
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = ResumeRepository(database.resumeDao())
        
        // Manual ViewModel construction with Factory
        val factory = CVViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, factory)[CVViewModel::class.java]

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var currentScreen by remember { mutableStateOf(AppScreen.DASHBOARD) }
                    
                    val resumes by viewModel.resumes.collectAsStateWithLifecycle()
                    val currentResume by viewModel.currentResume.collectAsStateWithLifecycle()
                    val generationState by viewModel.generationState.collectAsStateWithLifecycle()
                    val generationError by viewModel.generationError.collectAsStateWithLifecycle()

                    // Back button handling logic cleanly
                    val handleBack = {
                        when (currentScreen) {
                            AppScreen.CREATE -> {
                                viewModel.generationState.value = "IDLE"
                                viewModel.generationError.value = null
                                currentScreen = AppScreen.DASHBOARD
                            }
                            AppScreen.PREVIEW -> currentScreen = AppScreen.DASHBOARD
                            AppScreen.EDIT -> currentScreen = AppScreen.PREVIEW
                            else -> finish()
                        }
                    }

                    // Native Android Back gesture interceptor for non-dashboard screens
                    BackHandler(enabled = currentScreen != AppScreen.DASHBOARD) {
                        handleBack()
                    }

                    // Safe non-composition redirect if resume gets deleted/cleared
                    LaunchedEffect(currentScreen, currentResume) {
                        if ((currentScreen == AppScreen.PREVIEW || currentScreen == AppScreen.EDIT) && currentResume == null) {
                            currentScreen = AppScreen.DASHBOARD
                        }
                    }

                    when (currentScreen) {
                        AppScreen.DASHBOARD -> {
                            DashboardScreen(
                                resumes = resumes,
                                onSelectResume = { resume ->
                                    viewModel.selectResume(resume)
                                    currentScreen = AppScreen.PREVIEW
                                },
                                onDeleteResume = { resume ->
                                    viewModel.deleteResume(resume)
                                },
                                onNavigateToCreate = {
                                    viewModel.generationState.value = "IDLE"
                                    viewModel.generationError.value = null
                                    currentScreen = AppScreen.CREATE
                                }
                            )
                        }

                        AppScreen.CREATE -> {
                            CreateScreen(
                                onNavigateBack = handleBack,
                                onGenerateCV = { input ->
                                    viewModel.generateCVFromInput(input) {
                                        currentScreen = AppScreen.PREVIEW
                                    }
                                },
                                generationState = generationState,
                                generationError = generationError
                            )
                        }

                        AppScreen.PREVIEW -> {
                            val resume = currentResume
                            if (resume != null) {
                                CVPreviewScreen(
                                    resume = resume,
                                    onNavigateBack = handleBack,
                                    onEditResume = {
                                        currentScreen = AppScreen.EDIT
                                    },
                                    onUpdateFormat = { updatedFormat ->
                                        viewModel.updateSelectedFormat(updatedFormat)
                                    }
                                )
                            }
                        }

                        AppScreen.EDIT -> {
                            val resume = currentResume
                            if (resume != null) {
                                CVEditScreen(
                                    resume = resume,
                                    onNavigateBack = handleBack,
                                    onSaveResume = { updatedResume ->
                                        viewModel.saveResume(updatedResume)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
