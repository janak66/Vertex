package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.entities.AgentEntity
import com.example.data.local.entities.ConversationEntity
import com.example.data.local.entities.KnowledgeDocEntity
import com.example.data.local.entities.MemoryEntity
import com.example.data.local.entities.MessageEntity
import com.example.data.local.entities.ProjectEntity
import com.example.data.local.entities.PromptTemplateEntity
import com.example.data.local.entities.WorkspaceEntity
import com.example.data.repository.VertexRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SheetType {
    NONE,
    AGENTS,
    KNOWLEDGE_BASE,
    CODE_INTERPRETER,
    MEMORY,
    ADMIN,
    SETTINGS,
    CANVAS
}

class VertexViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: VertexRepository

    val conversations: StateFlow<List<ConversationEntity>>
    val projects: StateFlow<List<ProjectEntity>>
    val workspaces: StateFlow<List<WorkspaceEntity>>
    val agents: StateFlow<List<AgentEntity>>
    val memories: StateFlow<List<MemoryEntity>>
    val promptTemplates: StateFlow<List<PromptTemplateEntity>>
    val knowledgeDocs: StateFlow<List<KnowledgeDocEntity>>

    private val _currentConversationId = MutableStateFlow<String?>(null)
    val currentConversationId: StateFlow<String?> = _currentConversationId.asStateFlow()

    val messages: StateFlow<List<MessageEntity>>

    // Controls & Mode Toggles
    private val _selectedModelId = MutableStateFlow("gemini-3.5-flash")
    val selectedModelId: StateFlow<String> = _selectedModelId.asStateFlow()

    private val _selectedWorkspaceId = MutableStateFlow("default")
    val selectedWorkspaceId: StateFlow<String> = _selectedWorkspaceId.asStateFlow()

    private val _selectedProjectId = MutableStateFlow<String?>(null)
    val selectedProjectId: StateFlow<String?> = _selectedProjectId.asStateFlow()

    private val _selectedAgent = MutableStateFlow<AgentEntity?>(null)
    val selectedAgent: StateFlow<AgentEntity?> = _selectedAgent.asStateFlow()

    private val _isDeepResearch = MutableStateFlow(false)
    val isDeepResearch: StateFlow<Boolean> = _isDeepResearch.asStateFlow()

    private val _isThinkMode = MutableStateFlow(false)
    val isThinkMode: StateFlow<Boolean> = _isThinkMode.asStateFlow()

    private val _isWebSearch = MutableStateFlow(false)
    val isWebSearch: StateFlow<Boolean> = _isWebSearch.asStateFlow()

    private val _isCodeMode = MutableStateFlow(false)
    val isCodeMode: StateFlow<Boolean> = _isCodeMode.asStateFlow()

    private val _isMathMode = MutableStateFlow(false)
    val isMathMode: StateFlow<Boolean> = _isMathMode.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _activeSheet = MutableStateFlow(SheetType.NONE)
    val activeSheet: StateFlow<SheetType> = _activeSheet.asStateFlow()

    private val _canvasContent = MutableStateFlow<String?>(null)
    val canvasContent: StateFlow<String?> = _canvasContent.asStateFlow()

    private val _isVoiceLive = MutableStateFlow(false)
    val isVoiceLive: StateFlow<Boolean> = _isVoiceLive.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    init {
        val dao = AppDatabase.getDatabase(application).vertexDao()
        repository = VertexRepository(dao)

        conversations = repository.conversations.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        projects = repository.projects.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        workspaces = repository.workspaces.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        agents = repository.agents.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        memories = repository.memories.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        promptTemplates = repository.promptTemplates.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        knowledgeDocs = repository.knowledgeDocs.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        messages = _currentConversationId.flatMapLatest { id ->
            if (id != null) repository.getMessagesForConversation(id)
            else flowOf(emptyList())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
            // Initialize default conversation if none exists
            val currentList = conversations.value
            if (currentList.isNotEmpty()) {
                _currentConversationId.value = currentList.first().id
            } else {
                val newId = repository.createNewConversation(title = "Welcome to Vertex")
                _currentConversationId.value = newId
            }
        }
    }

    fun selectConversation(id: String) {
        _currentConversationId.value = id
    }

    fun createNewChat(title: String = "New Chat") {
        viewModelScope.launch {
            val newId = repository.createNewConversation(
                title = title,
                modelId = _selectedModelId.value,
                workspaceId = _selectedWorkspaceId.value,
                projectId = _selectedProjectId.value
            )
            _currentConversationId.value = newId
        }
    }

    fun sendMessage(userText: String, attachmentsJson: String? = null) {
        if (userText.isBlank() && attachmentsJson.isNullOrBlank()) return

        val activeConvId = _currentConversationId.value ?: return

        viewModelScope.launch {
            _isGenerating.value = true
            repository.sendMessage(
                conversationId = activeConvId,
                userText = userText,
                modelId = _selectedModelId.value,
                isDeepResearch = _isDeepResearch.value,
                isThinkMode = _isThinkMode.value,
                isWebSearch = _isWebSearch.value,
                isCodeMode = _isCodeMode.value,
                isMathMode = _isMathMode.value,
                selectedAgent = _selectedAgent.value,
                attachmentsJson = attachmentsJson
            )
            _isGenerating.value = false
        }
    }

    fun deleteConversation(id: String) {
        viewModelScope.launch {
            repository.deleteConversation(id)
            if (_currentConversationId.value == id) {
                val remaining = conversations.value.filter { it.id != id }
                if (remaining.isNotEmpty()) {
                    _currentConversationId.value = remaining.first().id
                } else {
                    createNewChat()
                }
            }
        }
    }

    fun setModelId(modelId: String) {
        _selectedModelId.value = modelId
    }

    fun setWorkspaceId(workspaceId: String) {
        _selectedWorkspaceId.value = workspaceId
    }

    fun setProjectId(projectId: String?) {
        _selectedProjectId.value = projectId
    }

    fun selectAgent(agent: AgentEntity?) {
        _selectedAgent.value = agent
    }

    fun toggleDeepResearch() { _isDeepResearch.value = !_isDeepResearch.value }
    fun toggleThinkMode() { _isThinkMode.value = !_isThinkMode.value }
    fun toggleWebSearch() { _isWebSearch.value = !_isWebSearch.value }
    fun toggleCodeMode() { _isCodeMode.value = !_isCodeMode.value }
    fun toggleMathMode() { _isMathMode.value = !_isMathMode.value }

    fun setSearchQuery(query: String) { _searchQuery.value = query }

    fun openSheet(sheet: SheetType) { _activeSheet.value = sheet }
    fun closeSheet() { _activeSheet.value = SheetType.NONE }

    fun openCanvas(content: String) {
        _canvasContent.value = content
        _activeSheet.value = SheetType.CANVAS
    }

    fun setVoiceLive(active: Boolean) {
        _isVoiceLive.value = active
    }

    fun addMemory(key: String, value: String) {
        viewModelScope.launch {
            repository.insertMemory(key, value)
        }
    }

    fun deleteMemory(id: String) {
        viewModelScope.launch {
            repository.deleteMemory(id)
        }
    }

    fun addKnowledgeDoc(title: String, fileType: String, content: String) {
        viewModelScope.launch {
            repository.addKnowledgeDoc(title, fileType, content)
        }
    }

    fun deleteKnowledgeDoc(id: String) {
        viewModelScope.launch {
            repository.deleteKnowledgeDoc(id)
        }
    }
}
