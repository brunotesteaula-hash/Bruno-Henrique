package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Education
import com.example.data.JsonUtils
import com.example.data.Resume
import com.example.data.WorkExperience

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CVPreviewScreen(
    resume: Resume,
    onNavigateBack: () -> Unit,
    onEditResume: () -> Unit,
    onUpdateFormat: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    val experiences = remember(resume.experienceJson) {
        JsonUtils.deserializeExperiences(resume.experienceJson)
    }
    
    val educations = remember(resume.educationJson) {
        JsonUtils.deserializeEducation(resume.educationJson)
    }

    val activeSummary = when (resume.selectedFormat) {
        "PERFORMANCE" -> resume.summaryPerformance
        "CREATIVE" -> resume.summaryCreative
        else -> resume.summaryAts
    }

    // Export formats helper
    val formattedTxtForExport = remember(resume, experiences, educations) {
        val expStr = experiences.joinToString("\n\n") { exp ->
            val bullets = exp.description.split("\n").joinToString("\n") { "  * $it" }
            "Cargo: ${exp.role}\nEmpresa: ${exp.company} | ${exp.period}\nResumo de Impacto:\n$bullets\n${if (exp.achievements.isNotBlank()) "  Métricas de Sucesso: ${exp.achievements}" else ""}"
        }
        val eduStr = educations.joinToString("\n\n") { edu ->
            "Curso: ${edu.degree}\nInstituição: ${edu.institution} | ${edu.period}\nDetalhes: ${edu.details}"
        }
        """
        ========================================================
        ${resume.fullName.uppercase()}
        ${resume.title}
        ========================================================
        Contato: ${resume.email} | ${resume.phone} | ${resume.location}
        LinkedIn: ${resume.linkedinUrl}
        ${if (resume.githubUrl.isNotBlank()) "GitHub: ${resume.githubUrl}" else ""}
        ${if (resume.website.isNotBlank()) "Website: ${resume.website}" else ""}
        
        RESUMO PROFISSIONAL (${resume.selectedFormat} FORMAT)
        --------------------------------------------------------
        $activeSummary
        
        EXPERIÊNCIA PROFISSIONAL
        --------------------------------------------------------
        $expStr
        
        FORMAÇÃO ACADÊMICA
        --------------------------------------------------------
        $eduStr
        
        PRINCIPAIS COMPETÊNCIAS / KEYWORDS
        --------------------------------------------------------
        ${resume.skills}
        
        IDIOMAS
        --------------------------------------------------------
        ${resume.languages}
        
        CERTIFICAÇÕES E CURSOS EXTRA
        --------------------------------------------------------
        ${resume.certifications}
        
        ========================================================
        Gerado pelo CV Matador IA
        ========================================================
        """.trimIndent()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Visualização de CV", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("preview_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(formattedTxtForExport))
                            Toast.makeText(context, "Currículo copiado para a Área de Transferência!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("copy_cv_icon")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copiar Texto")
                    }
                    IconButton(
                        onClick = onEditResume,
                        modifier = Modifier.testTag("edit_cv_icon")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar Currículo")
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
        ) {
            // Recruiter Format tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple("ATS", "ATS Cronológico", Icons.Default.Dns),
                    Triple("PERFORMANCE", "Métricas", Icons.Default.TrendingUp),
                    Triple("CREATIVE", "Moderno (RH)", Icons.Default.Lightbulb)
                ).forEach { (formatCode, label, icon) ->
                    val isSelected = resume.selectedFormat == formatCode
                    FilterChip(
                        selected = isSelected,
                        onClick = { onUpdateFormat(formatCode) },
                        label = { Text(label) },
                        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chip_format_$formatCode")
                    )
                }
            }

            // Quick Info Callout about format
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.TipsAndUpdates,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = when (resume.selectedFormat) {
                            "PERFORMANCE" -> "Formato focado em conquistas quantificáveis, ideal para start-ups e posições executivas."
                            "CREATIVE" -> "Formato moderno focado na sua proposta de valor única e resumos dinâmicos."
                            else -> "Formato de escaneamento cronológico limpo, ideal para corporações multinacionais que usam robôs ATS."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Content body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // The CV Mockup Sheet page
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (MaterialTheme.colorScheme.background == Color.White) Color.White else MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 0.5.dp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Candidate Name Card
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = resume.fullName.ifEmpty { "Seu Nome Completo" },
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = resume.title.ifEmpty { "Seu Cargo Profissional" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // Contact details row
                            Text(
                                text = "${resume.email}  •  ${resume.phone}\n${resume.location}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center,
                                lineHeight = 16.sp
                            )
                            
                            if (resume.linkedinUrl.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Badge,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = resume.linkedinUrl,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))

                        // Professional Summary
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "RESUMO PROFISSIONAL",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = activeSummary.ifEmpty { "Sem resumo profissional disponível de momento para este formato." },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Justify,
                                lineHeight = 20.sp
                            )
                        }

                        // Skills and Keywords Section
                        if (resume.skills.isNotBlank()) {
                            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "COMPETÊNCIAS & ATS KEYWORDS",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    resume.skills.split(",").forEach { skill ->
                                        if (skill.trim().isNotBlank()) {
                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                                        RoundedCornerShape(6.dp)
                                                    )
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = skill.trim(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Work Experience Section
                        if (experiences.isNotEmpty()) {
                            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "EXPERIÊNCIA PROFISSIONAL",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                experiences.forEach { exp ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = exp.role,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = exp.period,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = exp.company,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                        )
                                        
                                        // Bullet description items
                                        if (exp.description.isNotBlank()) {
                                            exp.description.split("\n").forEach { bullet ->
                                                if (bullet.trim().isNotBlank()) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(start = 4.dp),
                                                        verticalAlignment = Alignment.Top
                                                    ) {
                                                        Text(
                                                            text = "•",
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.padding(end = 8.dp)
                                                        )
                                                        Text(
                                                            text = bullet.trim().removePrefix("-").removePrefix("•").trim(),
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            lineHeight = 18.sp
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // Quantifiable achievements
                                        if (exp.achievements.isNotBlank()) {
                                            AnimatedVisibility(
                                                visible = resume.selectedFormat == "PERFORMANCE" || resume.selectedFormat == "ATS",
                                                enter = expandVertically() + fadeIn(),
                                                exit = shrinkVertically() + fadeOut()
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .padding(top = 4.dp)
                                                        .background(
                                                            MaterialTheme.colorScheme.successColorContainer().copy(alpha = 0.3f),
                                                            RoundedCornerShape(8.dp)
                                                        )
                                                        .border(
                                                            1.dp,
                                                            MaterialTheme.colorScheme.successColorContainer().copy(alpha = 0.6f),
                                                            RoundedCornerShape(8.dp)
                                                        )
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(10.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.CheckCircle,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.successGreenColor(),
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(
                                                            text = "Métrica de Conquista: ${exp.achievements}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.successGreenColor()
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }

                        // Education Section
                        if (educations.isNotEmpty()) {
                            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "FORMAÇÃO ACADÊMICA",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                educations.forEach { edu ->
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = edu.degree,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = edu.period,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = edu.institution,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                        )
                                        if (edu.details.isNotBlank()) {
                                            Text(
                                                text = edu.details,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                                lineHeight = 14.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Languages / Certifications row
                        if (resume.languages.isNotBlank() || resume.certifications.isNotBlank()) {
                            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                if (resume.languages.isNotBlank()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "IDIOMAS",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = resume.languages,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                if (resume.certifications.isNotBlank()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "CERTIFICAÇÕES",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = resume.certifications,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // AI Strategic Tips Section
                if (resume.recruiterTips.isNotBlank()) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                        ),
                        border = borderStrokeSuccess(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TipsAndUpdates,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Dicas do Recrutador IA",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = resume.recruiterTips,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }

                // Call to actions buttons
                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(formattedTxtForExport))
                        Toast.makeText(context, "Currículo copiado para a Área de Transferência!", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("copy_text_button")
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Copiar Texto para colar no Word/PDF", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onEditResume,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .navigationBarsPadding()
                        .testTag("edit_manually_button")
                ) {
                    Icon(Icons.Default.EditNote, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ajustar / Editar Informações", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// Custom flow-layout implementation for Compose because Google flow helper is in another dependency.
// Very simple, robust wrapping layout.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable FlowRowScope.() -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement,
        content = content
    )
}

// Helper styling extensions
fun ColorScheme.successGreenColor(): Color {
    return Color(0xFF2E7D32)
}

fun ColorScheme.successColorContainer(): Color {
    return Color(0xFFE8F5E9)
}

fun borderStrokeSuccess(color: Color) = androidx.compose.foundation.BorderStroke(1.dp, color)
