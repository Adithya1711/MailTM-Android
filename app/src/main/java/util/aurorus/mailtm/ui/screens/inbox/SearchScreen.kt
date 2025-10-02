// ui/screens/inbox/SearchScreen.kt
package util.aurorus.mailtm.ui.screens.inbox

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import util.aurorus.mailtm.domain.model.Message
import util.aurorus.mailtm.domain.repository.MailRepository
import javax.inject.Inject

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
fun SearchScreen(
    navController: NavController,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(searchQuery) {
        viewModel.search(searchQuery)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search messages...") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedIndicatorColor = MaterialTheme.colorScheme.surface,
                            unfocusedIndicatorColor = MaterialTheme.colorScheme.surface
                        ),
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            items(uiState.results) { message ->
                MessageItem(
                    message = message,
                    onClick = {
                        navController.navigate(
                            util.aurorus.mailtm.ui.navigation.Screen.MessageDetail.createRoute(message.id)
                        )
                    }
                )
                Divider()
            }
        }
    }
}

data class SearchUiState(
    val query: String = "",
    val results: List<Message> = emptyList(),
    val isLoading: Boolean = false
)

@OptIn(FlowPreview::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: MailRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val searchQuery = MutableStateFlow("")

    init {
        searchQuery
            .debounce(300)
            .distinctUntilChanged()
            .onEach { query ->
                _uiState.value = _uiState.value.copy(query = query, isLoading = true)
                performSearch(query)
            }
            .launchIn(viewModelScope)
    }

    fun search(query: String) {
        searchQuery.value = query
    }

    private suspend fun performSearch(query: String) {
        if (query.isEmpty()) {
            _uiState.value = _uiState.value.copy(results = emptyList(), isLoading = false)
            return
        }

        repository.getActiveAccount().collect { account ->
            account?.let {
                repository.getMessages(it.id).collect { messages ->
                    val filtered = messages.filter { message ->
                        message.subject.contains(query, ignoreCase = true) ||
                                message.from.address.contains(query, ignoreCase = true) ||
                                message.intro.contains(query, ignoreCase = true)
                    }
                    _uiState.value = _uiState.value.copy(
                        results = filtered,
                        isLoading = false
                    )
                }
            }
        }
    }
}