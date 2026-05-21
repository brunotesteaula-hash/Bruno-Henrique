package com.example.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Education
import com.example.data.JsonUtils
import com.example.data.Resume
import com.example.data.WorkExperience

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CVEditScreen(
    resume: Resume,
    onNavigateBack: () -> Unit,
    onSaveResume: (Resume) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    // Form inputs state
    var fullName by remember { mutableStateOf(resume.fullName) }
    var title by remember { mutableStateOf(resume.title) }
    var email by remember { mutableStateOf(resume.email) }
    var phone by remember { mutableStateOf(resume.phone) }
    var location by remember { mutableStateOf(resume.location) }
    var linkedinUrl by remember { mutableStateOf(resume.linkedinUrl) }
    var githubUrl by remember { mutableStateOf(resume.githubUrl) }
    var website by remember { mutableStateOf(resume.website) }
    
    var summaryAts by remember { mutableStateOf(resume.summaryAts) }
    var summaryPerformance by remember { mutableStateOf(resume.summaryPerformance) }
    var summaryCreative by remember { mutableStateOf(resume.summaryCreative) }
    
    var skills by remember { mutableStateOf(resume.skills) }
    var languages by remember { mutableStateOf(resume.languages) }
    var certifications by remember { mutableStateOf(resume.certifications) }

    // Experiences lists
    val initialExperiences = remember(resume.experienceJson) {
        JsonUtils.deserializeExperiences(resume.experienceJson).toMutableStateList()
    }
    
    // Educations lists
    val initialEducations = remember(resume.educationJson) {
        JsonUtils.deserializeEducation(resume.educationJson).toMutableStateList()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Editar Currículo", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("edit_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            val updatedResume = resume.copy(
                                fullName = fullName,
                                title = title,
                                email = email,
                                phone = phone,
                                location = location,
                                linkedinUrl = linkedinUrl,
                                githubUrl = githubUrl,
                                website = website,
                                summaryAts = summaryAts,
                                summaryPerformance = summaryPerformance,
                                summaryCreative = summaryCreative,
                                skills = skills,
                                experienceJson = JsonUtils.serializeExperiences(initialExperiences.toList()),
                                educationJson = JsonUtils.serializeEducation(initialEducations.toList()),
                                languages = languages,
                                certifications = certifications
                            )
                            onSaveResume(updatedResume)
                            Toast.makeText(context, "Currículo Atualizado com Sucesso!", Toast.LENGTH_SHORT).show()
                            onNavigateBack()
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("save_resume_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Salvar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // Personal & Contact Section
            Text(
                text = "Detalhes Pessoais & Contato",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Nome Completo") },
                modifier = Modifier.fillMaxWidth().testTag("edit_name_input"),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Cargo Principal / Título") },
                modifier = Modifier.fillMaxWidth().testTag("edit_title_input"),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("E-mail") },
                    modifier = Modifier.weight(1f).testTag("edit_email_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Telefone") },
                    modifier = Modifier.weight(1f).testTag("edit_phone_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Localização (Cidade, UF)") },
                    modifier = Modifier.weight(1.2f).testTag("edit_location_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = linkedinUrl,
                    onValueChange = { linkedinUrl = it },
                    label = { Text("LinkedIn URL") },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                try {
                                    val clipText = clipboardManager.getText()?.text
                                    if (!clipText.isNullOrBlank()) {
                                        linkedinUrl = clipText
                                    }
                                } catch (e: Exception) {
                                    // ignored
                                }
                            },
                            modifier = Modifier.testTag("edit_paste_linkedin_button")
                        ) {
                            Icon(Icons.Default.ContentPaste, contentDescription = "Colar Link")
                        }
                    },
                    modifier = Modifier.weight(1.8f).testTag("edit_linkedin_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

            // Professional Summaries Section
            Text(
                text = "Resumos Otimizados de IA",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            OutlinedTextField(
                value = summaryAts,
                onValueChange = { summaryAts = it },
                label = { Text("Resumo Foco ATS (Cronológico)") },
                modifier = Modifier.fillMaxWidth().height(120.dp).testTag("edit_summary_ats"),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = summaryPerformance,
                onValueChange = { summaryPerformance = it },
                label = { Text("Resumo Foco Performance (Métricas)") },
                modifier = Modifier.fillMaxWidth().height(120.dp).testTag("edit_summary_performance"),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = summaryCreative,
                onValueChange = { summaryCreative = it },
                label = { Text("Resumo Foco Moderno / Proposta de Valor") },
                modifier = Modifier.fillMaxWidth().height(120.dp).testTag("edit_summary_creative"),
                shape = RoundedCornerShape(12.dp)
            )

            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

            // Skills Section
            Text(
                text = "Competências & Informações Adicionais",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            OutlinedTextField(
                value = skills,
                onValueChange = { skills = it },
                label = { Text("Competências / Keywords (Separadas por Vírgula)") },
                modifier = Modifier.fillMaxWidth().testTag("edit_skills"),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = languages,
                onValueChange = { languages = it },
                label = { Text("Idiomas (Ex: Inglês - Avançado)") },
                modifier = Modifier.fillMaxWidth().testTag("edit_languages"),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = certifications,
                onValueChange = { certifications = it },
                label = { Text("Certificações & Cursos Extra") },
                modifier = Modifier.fillMaxWidth().testTag("edit_certifications"),
                shape = RoundedCornerShape(12.dp)
            )

            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

            // Dynamic Work Experiences
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Experiência Profissional (${initialExperiences.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                TextButton(
                    onClick = {
                        initialExperiences.add(WorkExperience(role = "Novo Cargo", company = "Nova Empresa", period = "2024 - Presente"))
                    },
                    modifier = Modifier.testTag("add_exp_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Adicionar")
                }
            }

            initialExperiences.forEachIndexed { index, exp ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Cargo #${index + 1}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            IconButton(
                                onClick = { initialExperiences.removeAt(index) },
                                modifier = Modifier.size(24.dp).testTag("delete_exp_$index")
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Remover", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        OutlinedTextField(
                            value = exp.role,
                            onValueChange = { newRole ->
                                initialExperiences[index] = exp.copy(role = newRole)
                            },
                            label = { Text("Cargo") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = exp.company,
                                onValueChange = { newComp ->
                                    initialExperiences[index] = exp.copy(company = newComp)
                                },
                                label = { Text("Empresa") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp)
                            )

                            OutlinedTextField(
                                value = exp.period,
                                onValueChange = { newPeriod ->
                                    initialExperiences[index] = exp.copy(period = newPeriod)
                                },
                                label = { Text("Período") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp)
                            )
                        }

                        OutlinedTextField(
                            value = exp.description,
                            onValueChange = { newDesc ->
                                initialExperiences[index] = exp.copy(description = newDesc)
                            },
                            label = { Text("Tópicos / Bullet points de Atuação") },
                            modifier = Modifier.fillMaxWidth().height(100.dp),
                            shape = RoundedCornerShape(8.dp)
                        )

                        OutlinedTextField(
                            value = exp.achievements,
                            onValueChange = { newAch ->
                                initialExperiences[index] = exp.copy(achievements = newAch)
                            },
                            label = { Text("Métricas / Resultados Conquistados (Opcional)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }
            }

            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

            // Dynamic Educations
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Formação Acadêmica (${initialEducations.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                TextButton(
                    onClick = {
                        initialEducations.add(Education(degree = "Nova Graduação", institution = "Nova Instituição", period = "2020 - 2024"))
                    },
                    modifier = Modifier.testTag("add_edu_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Adicionar")
                }
            }

            initialEducations.forEachIndexed { index, edu ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Formação #${index + 1}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            IconButton(
                                onClick = { initialEducations.removeAt(index) },
                                modifier = Modifier.size(24.dp).testTag("delete_edu_$index")
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Remover", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        OutlinedTextField(
                            value = edu.degree,
                            onValueChange = { newDeg ->
                                initialEducations[index] = edu.copy(degree = newDeg)
                            },
                            label = { Text("Curso / Grau") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = edu.institution,
                                onValueChange = { newInst ->
                                    initialEducations[index] = edu.copy(institution = newInst)
                                },
                                label = { Text("Instituição") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp)
                            )

                            OutlinedTextField(
                                value = edu.period,
                                onValueChange = { newPer ->
                                    initialEducations[index] = edu.copy(period = newPer)
                                },
                                label = { Text("Período") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp)
                            )
                        }

                        OutlinedTextField(
                            value = edu.details,
                            onValueChange = { newDet ->
                                initialEducations[index] = edu.copy(details = newDet)
                            },
                            label = { Text("Detalhes Adicionais / Destaques") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
