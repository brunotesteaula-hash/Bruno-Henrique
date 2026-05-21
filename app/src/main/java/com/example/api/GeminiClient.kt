package com.example.api

import com.example.BuildConfig
import com.example.data.Education
import com.example.data.WorkExperience
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val responseMimeType: String? = "application/json",
    val temperature: Float? = 0.7f
)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = GenerationConfig(),
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class TextCandidate(
    val content: Content
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<TextCandidate>? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCVResponse(
    val fullName: String = "",
    val title: String = "",
    val email: String = "",
    val phone: String = "",
    val location: String = "",
    val summaryAts: String = "",
    val summaryPerformance: String = "",
    val summaryCreative: String = "",
    val skills: String = "",
    val experiences: List<WorkExperience> = emptyList(),
    val educations: List<Education> = emptyList(),
    val languages: String = "",
    val certifications: String = "",
    val recruiterTips: String = ""
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
        retrofit
    }

    val cvAdapter = moshi.adapter(GeminiCVResponse::class.java)
}

object GeminiClient {
    suspend fun generateCV(userInput: String): GeminiCVResponse? = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext null
        }

        val requestPrompt = """
            Analise os dados de entrada fornecidos pelo usuário para construir um Currículo (CV) Profissional de Altíssimo Impacto ("CV Matador"), otimizado para sistemas ATS e recrutadores modernos.

            Os dados fornecidos podem ser um link do LinkedIn ou o texto completo de um currículo antigo.
            Dados do Usuário:
            $userInput

            Por favor, reescreva, organize e gere os seguintes dados estruturados como um objeto JSON exatamente de acordo com os seguintes campos:
            - 'fullName': Nome completo do candidato (deduzido ou estimado).
            - 'title': Cargo principal (deduzido ou estimado de forma imponente, ex: "Gerente de Projetos Seniores", "Desenvolvedor Backend Pleno").
            - 'email': Endereço de e-mail (ou campo vazio).
            - 'phone': Número de telefone (ou campo vazio).
            - 'location': Cidade, Estado ou País do candidato (ou campo vazio).
            - 'summaryAts': Resumo Profissional focado em keywords cruciais da área, com vocabulário técnico e alta pontuação em sistemas ATS (robôs de triagem automática).
            - 'summaryPerformance': Resumo Profissional altamente focado em resultados tangíveis, conquistas, e valor gerado (ex: "Liderou projetos...", "Alavancou performance...").
            - 'summaryCreative': Resumo moderno, direto, focado na proposta de valor única do profissional para atrair atenção imediata do gestor de contratação.
            - 'skills': Habilidades técnicas e comportamentais mais procuradas para este cargo em 2026, separadas por vírgula (ex: "Java, Spring Boot, AWS, Scrum, Liderança de Equipes").
            - 'experiences': Uma lista de até 4 experiências de trabalho reais ou simuladas baseadas nos dados. Cada experiência DEVE ter os campos:
                * 'company': Nome da empresa.
                * 'role': Título do cargo reescrito de forma imponente.
                * 'period': Período de atuação (ex: "Janeiro de 2022 - Presente").
                * 'description': 3 a 4 tópicos curtos (bullets) demonstrando atividades de impacto em português, usando verbos de ação poderosos.
                * 'achievements': 1 a 2 resultados ou métricas de sucesso quantificadas estimadas para aquele cargo (ex: "Reduziu o tempo de resposta em 20% com refatoração", "Gerenciou orçamento de R$50k economizando 10%").
            - 'educations': Lista de formações. Cada uma tem: 'institution', 'degree', 'period', 'details'.
            - 'languages': Idiomas (ex: "Português (Nativo), Inglês (Fluente)").
            - 'certifications': Certificações relevantes para a área (se houver, ou que façam sentido sugerir).
            - 'recruiterTips': Dicas estratégicas personalizadas escritas por um consultor de carreira sênior especificamente sobre como esse profissional deve se comportar em entrevistas de seleção para este papel, dicas sobre o mercado atual e que palavras-chave as empresas buscam especificamente.

            Atenção: Seu retorno deve ser EXCLUSIVAMENTE um objeto JSON bruto que possa ser convertido pela biblioteca Moshi. Não inclua blocos de formatação markdown como ```json e ``` antes e depois do resultado, apenas as chaves do JSON bruto. Se a entrada for muito vaga, use de sua experiência em recursos humanos para gerar simulações realistas e úteis que orientarão o candidato sobre como um currículo perfeito ideal deve parecer.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = requestPrompt)))),
            generationConfig = GenerationConfig(responseMimeType = "application/json")
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (jsonText != null) {
                // Remove potential markdown blocks if LLM failed to obey direct output rule
                var cleanedJson = jsonText.trim()
                if (cleanedJson.startsWith("```json")) {
                    cleanedJson = cleanedJson.substringAfter("```json")
                }
                if (cleanedJson.endsWith("```")) {
                    cleanedJson = cleanedJson.substringBeforeLast("```")
                }
                cleanedJson = cleanedJson.trim()
                
                RetrofitClient.cvAdapter.fromJson(cleanedJson)
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
