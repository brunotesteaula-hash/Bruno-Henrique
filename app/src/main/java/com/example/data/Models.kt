package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@JsonClass(generateAdapter = true)
data class WorkExperience(
    val company: String = "",
    val role: String = "",
    val period: String = "",
    val description: String = "",
    val achievements: String = "" // O que o candidato conquistou (Métricas)
)

@JsonClass(generateAdapter = true)
data class Education(
    val institution: String = "",
    val degree: String = "",
    val period: String = "",
    val details: String = ""
)

@Entity(tableName = "resumes")
data class Resume(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val location: String = "",
    val linkedinUrl: String = "",
    val githubUrl: String = "",
    val website: String = "",
    
    // IA Otimiza o Conteúdo para 3 Categorias Distintas de Recrutamento
    val summaryAts: String = "",       // Foco em compatibilidade de robôs/ATS
    val summaryPerformance: String = "", // Foco em conquistas comerciais/métricas
    val summaryCreative: String = "",    // Foco em resumo moderno e engajador
    
    val skills: String = "",           // Lista de habilidades separadas por vírgula
    val experienceJson: String = "",   // Lista serializada de Experiências
    val educationJson: String = "",    // Lista serializada de Educação
    val languages: String = "",        // Idiomas
    val certifications: String = "",   // Certificações relevantes
    
    // Estado
    val selectedFormat: String = "ATS", // "ATS", "PERFORMANCE", "CREATIVE"
    val recruiterTips: String = "",     // Dicas e feedback da IA baseada na vaga
    val createdAt: Long = System.currentTimeMillis()
)

object JsonUtils {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val experiencesType = Types.newParameterizedType(List::class.java, WorkExperience::class.java)
    private val educationsType = Types.newParameterizedType(List::class.java, Education::class.java)

    private val experiencesAdapter = moshi.adapter<List<WorkExperience>>(experiencesType)
    private val educationsAdapter = moshi.adapter<List<Education>>(educationsType)

    fun serializeExperiences(list: List<WorkExperience>): String {
        return try {
            experiencesAdapter.toJson(list)
        } catch (e: Exception) {
            "[]"
        }
    }

    fun deserializeExperiences(json: String?): List<WorkExperience> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            experiencesAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun serializeEducation(list: List<Education>): String {
        return try {
            educationsAdapter.toJson(list)
        } catch (e: Exception) {
            "[]"
        }
    }

    fun deserializeEducation(json: String?): List<Education> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            educationsAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
