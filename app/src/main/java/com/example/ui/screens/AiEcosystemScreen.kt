package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ai.AiChatMessage
import com.example.data.cache.CompressedImageResult
import com.example.data.cache.ImageOptimizer
import com.example.data.firebase.UiState
import com.example.data.model.SupportTicket
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CanvasLight
import com.example.ui.theme.Crimson50
import com.example.ui.theme.Crimson600
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.Navy900
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Royal50
import com.example.ui.theme.Royal600

/**
 * Unified AI Business Ecosystem Hub powered by Firebase AI Logic:
 * 1) Bengali/English AI Business Assistant
 * 2) AI Document OCR (Photo Picker + client compression + Gemini multimodal)
 * 3) AI Photo Enhancement (Gemini Nano Banana + on-device compression preview)
 * 4) Smart Customer Support + Automated Invoice & Ledger Reports
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiEcosystemScreen(
    initialTab: Int = 0,
    profile: UserProfile,
    aiMessages: List<AiChatMessage>,
    aiStreaming: Boolean,
    aiChatError: String?,
    ocrState: UiState<String>?,
    photoAiState: UiState<Bitmap>?,
    supportAiState: UiState<String>?,
    reportAiState: UiState<String>?,
    ticketsState: UiState<List<SupportTicket>>,
    onSendChat: (String) -> Unit,
    onClearChat: () -> Unit,
    onRunOcr: (Bitmap) -> Unit,
    onRunPhotoEnhance: (Bitmap, String) -> Unit,
    onGenerateSupportDraft: (subject: String, message: String, roleLabel: String) -> Unit,
    onGenerateReport: (isOwner: Boolean) -> Unit,
    onCreateTicket: (subject: String, message: String, priority: String) -> Unit,
    onUpdateTicket: (ticketId: String, status: String, adminReply: String) -> Unit,
    onNotify: (String) -> Unit,
    onClose: () -> Unit,
) {
    BackHandler { onClose() }

    val language = LocalAppLanguage.current
    val isBengali = language == AppLanguage.BENGALI
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }

    val tabs = if (isBengali) {
        listOf("এআই সহায়ক", "ওসিআর", "ফটো এআই", "রিপোর্ট ও সাপোর্ট")
    } else {
        listOf("Assistant", "Doc OCR", "Photo AI", "Support & Reports")
    }

    Scaffold(
        containerColor = CanvasLight,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Navy900, titleContentColor = PureWhite),
                navigationIcon = {
                    IconButton(onClick = onClose, modifier = Modifier.testTag("ai_hub_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PureWhite, modifier = Modifier.size(20.dp))
                        Column {
                            Text(
                                text = if (isBengali) "ফাবসি এআই ইকোসিস্টেম" else "Fubsy AI Ecosystem",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                            )
                            Text(
                                text = "Firebase AI Logic • ${profile.role}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Royal50,
                                maxLines = 1,
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = PureWhite,
                contentColor = Royal600,
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("ai_tab_$idx"),
                    )
                }
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(modifier = Modifier.widthIn(max = 840.dp).fillMaxSize()) {
                    when (selectedTab) {
                        0 -> AiAssistantTab(
                            isBengali = isBengali,
                            messages = aiMessages,
                            isStreaming = aiStreaming,
                            errorMessage = aiChatError,
                            onSend = onSendChat,
                            onClear = onClearChat,
                        )
                        1 -> AiOcrTab(
                            isBengali = isBengali,
                            ocrState = ocrState,
                            onRunOcr = onRunOcr,
                            onNotify = onNotify,
                        )
                        2 -> AiPhotoEnhanceTab(
                            isBengali = isBengali,
                            photoState = photoAiState,
                            onRunEnhance = onRunPhotoEnhance,
                            onNotify = onNotify,
                        )
                        else -> SupportAndReportsTab(
                            isBengali = isBengali,
                            profile = profile,
                            supportAiState = supportAiState,
                            reportAiState = reportAiState,
                            ticketsState = ticketsState,
                            onGenerateSupportDraft = onGenerateSupportDraft,
                            onGenerateReport = onGenerateReport,
                            onCreateTicket = onCreateTicket,
                            onUpdateTicket = onUpdateTicket,
                            onNotify = onNotify,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiAssistantTab(
    isBengali: Boolean,
    messages: List<AiChatMessage>,
    isStreaming: Boolean,
    errorMessage: String?,
    onSend: (String) -> Unit,
    onClear: () -> Unit,
) {
    var input by remember { mutableStateOf("") }
    val suggestions = if (isBengali) {
        listOf(
            "প্যান কার্ড ও সরকারি ফর্মের জন্য ছবি ও ডকুমেন্ট সাইজ কত হওয়া উচিত?",
            "আমার ছোট ব্যবসা বৃদ্ধির ৩টি মার্কেটিং পরিকল্পনা দাও",
            "ফাবসি পয়েন্টে সার্ভিস প্রোভাইডার হওয়ার সুবিধা কী?",
        )
    } else {
        listOf(
            "What photo & document sizes are best for WB govt & PAN portals?",
            "Suggest 3 growth strategies for a local West Bengal service center",
            "How does Fubsy Point booking & commission settlement work?",
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.SmartToy, contentDescription = null, tint = Royal600)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBengali) "বাংলা ও ইংরেজি এআই বিজনেস সহায়ক" else "Bengali & English Business Assistant",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                )
            }
            if (messages.isNotEmpty()) {
                IconButton(onClick = onClear, modifier = Modifier.testTag("ai_clear_chat")) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear chat", tint = InkSecondary)
                }
            }
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(6.dp))
            AiErrorCard(errorMessage)
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 8.dp),
        ) {
            items(suggestions) { prompt ->
                FilterChip(
                    selected = false,
                    onClick = { onSend(prompt) },
                    label = { Text(prompt, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 220.dp)) },
                    modifier = Modifier.height(48.dp),
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 6.dp),
        ) {
            if (messages.isEmpty()) {
                item {
                    EmptyStatePanel(
                        title = if (isBengali) "ফাবসি এআই সহায়কের সাথে কথা বলুন" else "Ask Fubsy Business AI",
                        subtitle = if (isBengali) {
                            "স্টুডিও গাইড, ব্যবসার হিসাব, কাস্টমার ড্রাফট বা বাংলা অনুবাদের জন্য প্রশ্ন লিখুন।"
                        } else {
                            "Ask in Bengali or English about studio workflows, pricing strategy, WB forms, or drafts."
                        },
                        showIllustration = false,
                    )
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start,
                    ) {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = if (msg.isUser) Navy900 else PureWhite),
                            border = if (msg.isUser) null else BorderStroke(1.dp, BorderSoft),
                            modifier = Modifier.widthIn(max = 560.dp),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = msg.text.ifBlank { if (isBengali) "লিখছে..." else "Thinking..." },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (msg.isUser) PureWhite else InkPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text(if (isBengali) "বাংলা বা ইংরেজিতে প্রশ্ন লিখুন..." else "Ask in Bengali or English...") },
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).testTag("ai_chat_input"),
            )
            Button(
                onClick = {
                    val q = input
                    input = ""
                    onSend(q)
                },
                enabled = input.trim().isNotBlank() && !isStreaming,
                colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(52.dp).testTag("ai_chat_send"),
            ) {
                if (isStreaming) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = PureWhite, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = PureWhite)
                }
            }
        }
    }
}

@Composable
private fun AiOcrTab(
    isBengali: Boolean,
    ocrState: UiState<String>?,
    onRunOcr: (Bitmap) -> Unit,
    onNotify: (String) -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var pickedImage by remember { mutableStateOf<CompressedImageResult?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            ImageOptimizer.decodeAndOptimize(context, uri, maxDimensionPx = 1400, maxBytes = 850_000)
                .onSuccess { res ->
                    pickedImage = res
                    onRunOcr(res.bitmap)
                }
                .onFailure { err ->
                    onNotify(err.message ?: "Unable to read selected image.")
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, BorderSoft),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.DocumentScanner, contentDescription = null, tint = Royal600)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isBengali) "এআই ডকুমেন্ট ওসিআর (OCR)" else "AI Document OCR",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                    )
                }
                Text(
                    text = if (isBengali) {
                        "ফর্ম, রসিদ বা ডকুমেন্টের ছবি বেছে নিন। স্বয়ংক্রিয়ভাবে সাইজ কমিয়ে Gemini AI দিয়ে টেক্সট বের করা হবে।"
                    } else {
                        "Pick a photo via Android Photo Picker. Image is optimized client-side before Gemini extracts structured text."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
                Button(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_ocr_image_button"),
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isBengali) "গ্যালারি থেকে ডকুমেন্ট বাছুন" else "Pick Document Image")
                }
            }
        }

        pickedImage?.let { img ->
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, BorderSoft)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Image(
                        bitmap = img.bitmap.asImageBitmap(),
                        contentDescription = "Selected document preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(12.dp)),
                    )
                    Text(
                        text = "Optimized: ${img.width}x${img.height}px • ${img.jpegBytes.size / 1024} KB JPEG",
                        style = MaterialTheme.typography.labelSmall,
                        color = Emerald600,
                    )
                }
            }
        }

        when (ocrState) {
            null -> Unit
            is UiState.Loading -> {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Royal600)
                    Text(if (isBengali) "ডকুমেন্ট থেকে লেখা পড়া হচ্ছে..." else "Extracting document text...", color = Royal600)
                }
            }
            is UiState.Error -> AiErrorCard(ocrState.message)
            is UiState.Success -> {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, Royal600.copy(alpha = 0.25f))) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (isBengali) "শনাক্তকৃত টেক্সট" else "Extracted Text", style = MaterialTheme.typography.titleSmall, color = Navy900)
                            TextButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(ocrState.data))
                                    onNotify("Copied OCR text.")
                                },
                                modifier = Modifier.height(48.dp),
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy")
                            }
                        }
                        Text(ocrState.data, style = MaterialTheme.typography.bodyMedium, color = InkPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun AiPhotoEnhanceTab(
    isBengali: Boolean,
    photoState: UiState<Bitmap>?,
    onRunEnhance: (Bitmap, String) -> Unit,
    onNotify: (String) -> Unit,
) {
    val context = LocalContext.current
    var sourceImg by remember { mutableStateOf<CompressedImageResult?>(null) }
    var instruction by remember {
        mutableStateOf("Enhance portrait lighting clarity and clean neutral studio background while keeping natural identity.")
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            ImageOptimizer.decodeAndOptimize(context, uri, maxDimensionPx = 1024, maxBytes = 750_000)
                .onSuccess { res -> sourceImg = res }
                .onFailure { err -> onNotify(err.message ?: "Unable to open photo.") }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, BorderSoft)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Royal600)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isBengali) "এআই ফটো এনহ্যান্সমেন্ট ও কমপ্রেশন" else "AI Photo Enhancement & Compressor",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                    )
                }
                Text(
                    text = if (isBengali) {
                        "কমপ্রেস করা প্রিভিউ অফলাইনেই তৈরি হয়। ক্লাউড এআই এডিটিংয়ের জন্য Firebase Blaze বিলিং এবং ইন্টারনেট প্রয়োজন।"
                    } else {
                        "Client-side resolution & KB optimization runs offline; cloud AI editing via Gemini Nano Banana requires internet and Firebase Blaze billing."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_photo_ai_button"),
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isBengali) "ছবি নির্বাচন করুন" else "Choose Source Photo")
                }

                sourceImg?.let { img ->
                    Image(
                        bitmap = img.bitmap.asImageBitmap(),
                        contentDescription = "Source photo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(12.dp)),
                    )
                    Surface(color = Emerald50, shape = RoundedCornerShape(10.dp)) {
                        Text(
                            text = "Portal-ready compressed size: ${img.jpegBytes.size / 1024} KB (${img.width}x${img.height}px)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald600,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                    OutlinedTextField(
                        value = instruction,
                        onValueChange = { instruction = it },
                        label = { Text(if (isBengali) "এআই এনহ্যান্সমেন্ট নির্দেশনা" else "AI Enhancement Prompt") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = { onRunEnhance(img.bitmap, instruction) },
                        enabled = photoState !is UiState.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("run_photo_ai_button"),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isBengali) "এআই ফটো এনহ্যান্স করুন" else "Enhance with Gemini AI")
                    }
                }
            }
        }

        when (photoState) {
            null -> Unit
            is UiState.Loading -> {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Royal600)
                    Text(if (isBengali) "এআই ছবি প্রক্রিয়াকরণ চলছে..." else "Enhancing studio photo...", color = Royal600)
                }
            }
            is UiState.Error -> AiErrorCard(photoState.message)
            is UiState.Success -> {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, Royal600.copy(alpha = 0.25f))) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (isBengali) "এনহ্যান্সড ফলাফল" else "Enhanced Result", style = MaterialTheme.typography.titleSmall, color = Navy900)
                        Image(
                            bitmap = photoState.data.asImageBitmap(),
                            contentDescription = "AI Enhanced studio photo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth().height(230.dp).clip(RoundedCornerShape(12.dp)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SupportAndReportsTab(
    isBengali: Boolean,
    profile: UserProfile,
    supportAiState: UiState<String>?,
    reportAiState: UiState<String>?,
    ticketsState: UiState<List<SupportTicket>>,
    onGenerateSupportDraft: (subject: String, message: String, roleLabel: String) -> Unit,
    onGenerateReport: (isOwner: Boolean) -> Unit,
    onCreateTicket: (subject: String, message: String, priority: String) -> Unit,
    onUpdateTicket: (ticketId: String, status: String, adminReply: String) -> Unit,
    onNotify: (String) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("NORMAL") }
    val tickets = (ticketsState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // 1. Automated Invoice & Report Assistant
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, BorderSoft)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Description, contentDescription = null, tint = Royal600)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isBengali) "স্বয়ংক্রিয় ইনভয়েস ও রিপোর্ট সহায়তা" else "Automated Invoice & Report Assistant",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                        )
                    }
                    Text(
                        text = if (isBengali) {
                            "আপনার আসল বুকিং ও পেমেন্ট লেজার থেকে তাৎক্ষণিক ইনভয়েস ও সেটেলমেন্ট রিপোর্ট তৈরি করুন।"
                        } else {
                            "Generate a structured invoice and settlement report strictly from live Firestore bookings and payments."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                    Button(
                        onClick = { onGenerateReport(profile.isPrivilegedAdmin) },
                        enabled = reportAiState !is UiState.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = Navy900),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("generate_ai_report_button"),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isBengali) "এআই লেজার রিপোর্ট তৈরি করুন" else "Generate AI Invoice & Report")
                    }
                    when (reportAiState) {
                        null -> Unit
                        is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Royal600)
                        is UiState.Error -> AiErrorCard(reportAiState.message)
                        is UiState.Success -> {
                            Surface(color = Royal50, shape = RoundedCornerShape(12.dp)) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(reportAiState.data, style = MaterialTheme.typography.bodySmall, color = InkPrimary)
                                    TextButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(reportAiState.data))
                                            onNotify("Report copied.")
                                        },
                                        modifier = Modifier.height(48.dp),
                                    ) { Text("Copy Report") }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Smart Customer Support & Ticket Composer
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, BorderSoft)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = Royal600)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isBengali) "স্মার্ট কাস্টমার সাপোর্ট ও টিকিট" else "Smart Customer Support & Tickets",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                        )
                    }
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text(if (isBengali) "বিষয়" else "Subject") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("support_subject_input"),
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text(if (isBengali) "সমস্যার বিবরণ লিখুন" else "Describe your question or issue") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("support_message_input"),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onGenerateSupportDraft(subject, message, profile.role) },
                            enabled = message.trim().length >= 3 && supportAiState !is UiState.Loading,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("ai_support_draft_button"),
                        ) {
                            Text(if (isBengali) "এআই পরামর্শ" else "AI Help")
                        }
                        Button(
                            onClick = {
                                onCreateTicket(subject, message, priority)
                                subject = ""
                                message = ""
                            },
                            enabled = subject.trim().length >= 2 && message.trim().length >= 2,
                            colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("submit_ticket_button"),
                        ) {
                            Text(if (isBengali) "টিকিট পাঠান" else "Submit Ticket")
                        }
                    }

                    when (supportAiState) {
                        null -> Unit
                        is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Royal600)
                        is UiState.Error -> AiErrorCard(supportAiState.message)
                        is UiState.Success -> {
                            Surface(color = Royal50, shape = RoundedCornerShape(12.dp)) {
                                Text(supportAiState.data, style = MaterialTheme.typography.bodySmall, color = InkPrimary, modifier = Modifier.padding(12.dp))
                            }
                        }
                    }
                }
            }
        }

        // 3. Support Tickets Feed
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = Royal600)
                Text(
                    text = if (isBengali) "সাপোর্ট টিকিট (${tickets.size})" else "Support Tickets (${tickets.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                )
            }
        }

        if (tickets.isEmpty()) {
            item {
                Text(
                    text = if (isBengali) "এখনও কোনো সাপোর্ট টিকিট নেই।" else "No support tickets submitted yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
            }
        } else {
            items(tickets.take(15), key = { it.id }) { ticket ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, BorderSoft)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(ticket.subject, style = MaterialTheme.typography.titleSmall, color = InkPrimary, modifier = Modifier.weight(1f))
                            StatusPill(ticket.status)
                        }
                        Text(ticket.message, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        if (ticket.adminReply.isNotBlank()) {
                            Surface(color = Emerald50, shape = RoundedCornerShape(10.dp)) {
                                Text("Admin Reply: ${ticket.adminReply}", style = MaterialTheme.typography.labelSmall, color = Emerald600, modifier = Modifier.padding(8.dp))
                            }
                        }
                        if (profile.isPrivilegedAdmin && ticket.status != "RESOLVED") {
                            OutlinedButton(
                                onClick = {
                                    onUpdateTicket(
                                        ticket.id,
                                        "RESOLVED",
                                        ticket.adminReply.ifBlank { "Reviewed and resolved by Fubsy Point Support." },
                                    )
                                },
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text("Mark Resolved")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiErrorCard(message: String) {
    Surface(
        color = Crimson50,
        border = BorderStroke(1.dp, Crimson600.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Warning, contentDescription = null, tint = Crimson600, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(message, style = MaterialTheme.typography.bodySmall, color = Crimson600)
        }
    }
}
