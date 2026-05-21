package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiClient
import com.example.data.JsonUtils
import com.example.data.Resume
import com.example.data.ResumeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CVViewModel(private val repository: ResumeRepository) : ViewModel() {

    val resumes: StateFlow<List<Resume>> = repository.allResumes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val currentResume = MutableStateFlow<Resume?>(null)
    val loading = MutableStateFlow(false)
    val generationState = MutableStateFlow("IDLE") // "IDLE", "ANALYZING", "OPTIMIZING", "SUCCESS", "ERROR"
    val generationError = MutableStateFlow<String?>(null)

    fun selectResume(resume: Resume?) {
        currentResume.value = resume
    }

    fun updateSelectedFormat(format: String) {
        val resume = currentResume.value ?: return
        val updated = resume.copy(selectedFormat = format)
        currentResume.value = updated
        viewModelScope.launch {
            repository.updateResume(updated)
        }
    }

    fun deleteResume(resume: Resume) {
        viewModelScope.launch {
            repository.deleteResume(resume)
            if (currentResume.value?.id == resume.id) {
                currentResume.value = null
            }
        }
    }

    fun saveResume(resume: Resume) {
        viewModelScope.launch {
            loading.value = true
            if (resume.id == 0) {
                val newId = repository.insertResume(resume)
                currentResume.value = resume.copy(id = newId.toInt())
            } else {
                repository.updateResume(resume)
                currentResume.value = resume
            }
            loading.value = false
        }
    }

    fun generateCVFromInput(userInput: String, onComplete: (Resume) -> Unit) {
        viewModelScope.launch {
            generationState.value = "ANALYZING"
            generationError.value = null
            loading.value = true
            
            try {
                generationState.value = "ANALYZING" // "Analisando dados do LinkedIn/Perfil..."
                val response = GeminiClient.generateCV(userInput)
                if (response != null) {
                    generationState.value = "OPTIMIZING" // "Otimizando com palavras-chave de recrutamento..."
                    val resume = Resume(
                        title = if (response.title.isNotBlank()) response.title else "Currículo de Sucesso",
                        fullName = response.fullName,
                        email = response.email,
                        phone = response.phone,
                        location = response.location,
                        summaryAts = response.summaryAts,
                        summaryPerformance = response.summaryPerformance,
                        summaryCreative = response.summaryCreative,
                        skills = response.skills,
                        experienceJson = JsonUtils.serializeExperiences(response.experiences),
                        educationJson = JsonUtils.serializeEducation(response.educations),
                        languages = response.languages,
                        certifications = response.certifications,
                        recruiterTips = response.recruiterTips,
                        selectedFormat = "ATS"
                    )
                    val newId = repository.insertResume(resume)
                    val finalResume = resume.copy(id = newId.toInt())
                    currentResume.value = finalResume
                    generationState.value = "SUCCESS"
                    onComplete(finalResume)
                } else {
                    generationError.value = "O Gemini API não retornou dados. Certifique-se de configurar sua chave de API nos Segredos do AI Studio."
                    generationState.value = "ERROR"
                }
            } catch (e: Exception) {
                generationError.value = "Erro ao gerar currículo: ${e.message}"
                generationState.value = "ERROR"
            } finally {
                loading.value = false
            }
        }
    }
}

class CVViewModelFactory(private val repository: ResumeRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CVViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CVViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
