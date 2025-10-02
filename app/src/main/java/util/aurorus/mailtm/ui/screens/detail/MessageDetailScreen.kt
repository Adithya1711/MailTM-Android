package util.aurorus.mailtm.ui.screens.detail

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jsoup.Jsoup
import util.aurorus.mailtm.domain.model.Account
import util.aurorus.mailtm.domain.model.Attachment
import util.aurorus.mailtm.domain.model.Message
import util.aurorus.mailtm.domain.repository.MailRepository
import util.aurorus.mailtm.util.DateUtils
import util.aurorus.mailtm.util.FileUtils
import util.aurorus.mailtm.util.Resource
import javax.inject.Inject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageDetailScreen(
    messageId: String,
    navController: NavController,
    viewModel: MessageDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(messageId) {
        viewModel.loadMessage(messageId)
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Message") },
            text = { Text("Are you sure you want to delete this message?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteMessage()
                        showDeleteDialog = false
                        navController.popBackStack()
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Message") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                uiState.message == null -> {
                    Text(
                        text = "Message not found",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    MessageDetailContent(
                        message = uiState.message!!,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
fun MessageDetailContent(
    message: Message,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = message.subject,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "From",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = message.from.getDisplayName(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = message.from.address,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = DateUtils.formatFullDate(message.createdAt),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (message.to.isNotEmpty()) {
                        HorizontalDivider()
                        Text(
                            text = "To",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        message.to.forEach { recipient ->
                            Text(
                                text = "${recipient.getDisplayName()} <${recipient.address}>",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    if (message.cc.isNotEmpty()) {
                        HorizontalDivider()
                        Text(
                            text = "CC",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        message.cc.forEach { recipient ->
                            Text(
                                text = "${recipient.getDisplayName()} <${recipient.address}>",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        if (message.attachments.isNotEmpty()) {
            item {
                Text(
                    text = "Attachments (${message.attachments.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            items(message.attachments) { attachment ->
                AttachmentItem(attachment = attachment)
            }
        }

        item {
            HorizontalDivider()
        }

        item {
            if (message.html != null && message.html.isNotEmpty()) {
                HtmlContent(html = message.html.joinToString(""))
            } else if (message.text != null) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                Text(
                    text = message.intro,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun AttachmentItem(attachment: Attachment) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.AttachFile,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = attachment.filename,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = FileUtils.formatFileSize(attachment.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                    )
                }
            }
            IconButton(onClick = { /* Handle download */ }) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = "Download",
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
fun HtmlContent(html: String) {
    val cleanHtml = remember(html) {
        Jsoup.parse(html).body().html()
    }

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                webViewClient = WebViewClient()
                settings.javaScriptEnabled = false
                settings.setSupportZoom(true)
                settings.builtInZoomControls = true
                settings.displayZoomControls = false
                loadDataWithBaseURL(null, cleanHtml, "text/html", "UTF-8", null)
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(500.dp)
    )
}

data class MessageDetailUiState(
    val isLoading: Boolean = false,
    val message: Message? = null,
    val activeAccount: Account? = null,
    val error: String? = null
)

@HiltViewModel
class MessageDetailViewModel @Inject constructor(
    private val repository: MailRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MessageDetailUiState())
    val uiState: StateFlow<MessageDetailUiState> = _uiState.asStateFlow()

    private var currentMessageId: String? = null

    init {
        observeActiveAccount()
    }

    private fun observeActiveAccount() {
        viewModelScope.launch {
            repository.getActiveAccount().collect { account ->
                _uiState.value = _uiState.value.copy(activeAccount = account)
            }
        }
    }

    fun loadMessage(messageId: String) {
        currentMessageId = messageId
        val account = _uiState.value.activeAccount ?: return

        viewModelScope.launch {
            // Observe the message
            repository.getMessageFlow(messageId).collect { message ->
                _uiState.value = _uiState.value.copy(message = message)
            }
        }

        // Fetch from API and mark as seen
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            // First get the message
            repository.getMessage(messageId, account.token)

            // Then immediately mark as seen
            repository.markMessageAsSeen(messageId, account.token)

            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }

    fun deleteMessage() {
        val account = _uiState.value.activeAccount ?: return
        val messageId = currentMessageId ?: return

        viewModelScope.launch {
            repository.deleteMessage(messageId, account.token)
        }
    }
}