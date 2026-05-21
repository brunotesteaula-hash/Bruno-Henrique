package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateScreen(
    onNavigateBack: () -> Unit,
    onGenerateCV: (String) -> Unit,
    generationState: String,
    generationError: String?,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = LinkedIn, 1 = Pasted CV, 2 = Manual Intro
    
    // Form Inputs
    var linkedinUrl by remember { mutableStateOf("") }
    var oldCvText by remember { mutableStateOf("") }
    var manualName by remember { mutableStateOf("") }
    var manualRole by remember { mutableStateOf("") }
    var manualSkills by remember { mutableStateOf("") }
    var manualExperiences by remember { mutableStateOf("") }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var uploadedFileName by remember { mutableStateOf<String?>(null) }
    var isUploadingFile by remember { mutableStateOf(false) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { selectedUri ->
            isUploadingFile = true
            try {
                context.contentResolver.openInputStream(selectedUri)?.use { inputStream ->
                    var resolvedName = "curriculo_antigo"
                    context.contentResolver.query(selectedUri, null, null, null, null)?.use { cursor ->
                        val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                        if (nameIndex != -1 && cursor.moveToFirst()) {
                            resolvedName = cursor.getString(nameIndex)
                        }
                    }
                    uploadedFileName = resolvedName

                    val bytes = inputStream.readBytes()
                    val textContent = if (resolvedName.endsWith(".txt", ignoreCase = true)) {
                        String(bytes, Charsets.UTF_8)
                    } else {
                        // Extract printable characters for raw documents/PDFs
                        val filteredBytes = bytes.filter { 
                            (it in 32..126) || it == 10.toByte() || it == 13.toByte() || (it in 128..255) 
                        }.toByteArray()
                        val rawString = String(filteredBytes, Charsets.UTF_8)
                        rawString.replace(Regex("[\\x00-\\x09\\x0B\\x0C\\x0E-\\x1F]"), "").trim()
                    }

                    if (textContent.length > 5) {
                        oldCvText = textContent
                    } else {
                        oldCvText = "DOCUMENTO IMPORTADO: $resolvedName\n(Adicione seus detalhes profissionais aqui para a inteligência artificial revisar)"
                    }
                }
            } catch (e: Exception) {
                oldCvText = "Erro ao ler o documento de currículo selecionado: ${e.localizedMessage}"
            } finally {
                isUploadingFile = false
            }
        }
    }

    val scrollState = rememberScrollState()

    // Smooth AI step text updates
    var processingPhaseText by remember { mutableStateOf("Fase 1: Preparando mecanismos de IA...") }
    LaunchedEffect(generationState) {
        if (generationState == "ANALYZING") {
            processingPhaseText = "Analisando perfil profissional fornecido..."
            delay(2500)
            if (generationState == "ANALYZING") {
                processingPhaseText = "Mapeando keywords cruciais da área..."
            }
        } else if (generationState == "OPTIMIZING") {
            processingPhaseText = "Redigindo resumo impecável focado em ATS corporativo..."
            delay(2500)
            if (generationState == "OPTIMIZING") {
                processingPhaseText = "Formatando experiências com verbos de ação proeminentes..."
            }
            delay(2500)
            if (generationState == "OPTIMIZING") {
                processingPhaseText = "Adicionando dicas exclusivas de RH para entrevistas..."
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Novo Currículo Matador", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Intro Header
                Column {
                    Text(
                        text = "Como você gostaria de começar?",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Escolha o método ideal para alimentar nossa Inteligência Artificial com suas habilidades.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                }

                // Custom Tab/Row Toggles
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val tabs = listOf("LinkedIn 🔗", "CV Antigo 📄", "Do Zero 📝")
                    tabs.forEachIndexed { index, title ->
                        Button(
                            onClick = { selectedTab = index },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedTab == index) MaterialTheme.colorScheme.primary else Color.Transparent,
                                contentColor = if (selectedTab == index) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            elevation = null,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("tab_button_$index")
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Clip
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Content Views depending on Selected Tab
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "tab_content_anim"
                ) { tab ->
                    when (tab) {
                        0 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text(
                                    text = "Inserir Link do LinkedIn",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                OutlinedTextField(
                                    value = linkedinUrl,
                                    onValueChange = { linkedinUrl = it },
                                    label = { Text("Link do seu Perfil LinkedIn") },
                                    placeholder = { Text("https://www.linkedin.com/in/seu-nome") },
                                    leadingIcon = { Icon(Icons.Default.Link, contentDescription = null) },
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
                                            modifier = Modifier.testTag("paste_linkedin_button")
                                        ) {
                                            Icon(Icons.Default.ContentPaste, contentDescription = "Colar Link")
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("linkedin_url_input"),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = "Insira o link ou use o botão 'Colar' para preencher instantaneamente. Nossa IA criará um currículo impecável focado no mercado para você.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }
                        1 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text(
                                    text = "Importar ou Colar Currículo Antigo",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            filePickerLauncher.launch("*/*")
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("upload_cv_document_button")
                                    ) {
                                        Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Fazer Upload", fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = {
                                            try {
                                                val clipText = clipboardManager.getText()?.text
                                                if (!clipText.isNullOrBlank()) {
                                                    oldCvText = clipText
                                                }
                                            } catch (e: Exception) {
                                                // fallback
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("paste_cv_text_button")
                                    ) {
                                        Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Colar Copiado", fontWeight = FontWeight.Bold)
                                    }
                                }

                                if (uploadedFileName != null) {
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("uploaded_file_indicator")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Icon(
                                                    imageVector = Icons.Default.Attachment,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(
                                                        text = "Arquivo Carregado:",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                                    )
                                                    Text(
                                                        text = uploadedFileName ?: "Curriculo_antigo",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            IconButton(
                                                onClick = {
                                                    uploadedFileName = null
                                                    oldCvText = ""
                                                },
                                                modifier = Modifier.testTag("clear_uploaded_file")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Limpar",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = oldCvText,
                                    onValueChange = { oldCvText = it },
                                    label = { Text("Informações do Currículo / Texto Solto") },
                                    placeholder = { Text("Cole aqui seu currículo antigo, faça upload de um arquivo, ou edite os dados extraídos acima para ajustar e melhorar com a IA...") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(240.dp)
                                        .testTag("old_cv_input"),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                Text(
                                    text = "Dica: Você pode ajustar livremente qualquer palavra do texto carregado antes de mandar para geração do Gemini.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                        }
                        2 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text(
                                    text = "Criação Rápida com IA",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                OutlinedTextField(
                                    value = manualName,
                                    onValueChange = { manualName = it },
                                    label = { Text("Nome Completo") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("manual_name_input"),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                OutlinedTextField(
                                    value = manualRole,
                                    onValueChange = { manualRole = it },
                                    label = { Text("Profissão / Cargo dos Sonhos") },
                                    placeholder = { Text("Ex: Desenvolvedor Mobile, Gerente de Vendas") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("manual_role_input"),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                OutlinedTextField(
                                    value = manualSkills,
                                    onValueChange = { manualSkills = it },
                                    label = { Text("Suas Competências (Opcional)") },
                                    placeholder = { Text("Ex: Liderança, Figma, SQL, Negociação") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("manual_skills_input"),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                OutlinedTextField(
                                    value = manualExperiences,
                                    onValueChange = { manualExperiences = it },
                                    label = { Text("Histórico Básico (Empresas/Projetos)") },
                                    placeholder = { Text("Ex: Trabalhei 2 anos na Empresa Alfa com vendas...") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                        .testTag("manual_exp_input"),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Error Message if failed
                if (generationError != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Atenção Crítica de Configuração",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = generationError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                // Generate Button
                Button(
                    onClick = {
                        val inputString = when (selectedTab) {
                            0 -> "LINKEDIN: $linkedinUrl"
                            1 -> "CV_ANTIGO: $oldCvText"
                            else -> "NOME: $manualName\nCARGO: $manualRole\nHABILIDADES: $manualSkills\nEXPERIENCIAS: $manualExperiences"
                        }
                        onGenerateCV(inputString)
                    },
                    enabled = generationState == "IDLE" || generationState == "ERROR",
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("generate_cv_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Otimizar & Gerar com IA",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // High-fidelity Loader Overlay
            if (generationState == "ANALYZING" || generationState == "OPTIMIZING") {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.75f))
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.background
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .padding(32.dp)
                            .fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                strokeWidth = 5.dp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = "Construindo CV Matador...",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("loading_title")
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = processingPhaseText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("loading_phase")
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Isso pode levar alguns segundos devido ao alto nível de reescrita que os algoritmos de recrutamento exigem.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
