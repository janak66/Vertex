package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AdminPanelSheet
import com.example.ui.components.AgentsHubSheet
import com.example.ui.components.CanvasView
import com.example.ui.components.ChatMessageItem
import com.example.ui.components.CodeInterpreterSheet
import com.example.ui.components.KnowledgeBaseSheet
import com.example.ui.components.LiveVoiceDialog
import com.example.ui.components.MemoryManagerSheet
import com.example.ui.components.MessageComposer
import com.example.ui.components.SettingsSheet
import com.example.ui.components.SidebarDrawer
import com.example.ui.components.TopBar
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.VertexTheme
import com.example.ui.viewmodel.SheetType
import com.example.ui.viewmodel.VertexViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VertexTheme {
                VertexApp()
            }
        }
    }
}

@Composable
fun VertexApp(viewModel: VertexViewModel = viewModel()) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val currentConvId by viewModel.currentConversationId.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val workspaces by viewModel.workspaces.collectAsStateWithLifecycle()
    val agents by viewModel.agents.collectAsStateWithLifecycle()
    val memories by viewModel.memories.collectAsStateWithLifecycle()
    val promptTemplates by viewModel.promptTemplates.collectAsStateWithLifecycle()
    val knowledgeDocs by viewModel.knowledgeDocs.collectAsStateWithLifecycle()

    val selectedModelId by viewModel.selectedModelId.collectAsStateWithLifecycle()
    val selectedAgent by viewModel.selectedAgent.collectAsStateWithLifecycle()
    val isDeepResearch by viewModel.isDeepResearch.collectAsStateWithLifecycle()
    val isThinkMode by viewModel.isThinkMode.collectAsStateWithLifecycle()
    val isWebSearch by viewModel.isWebSearch.collectAsStateWithLifecycle()
    val isCodeMode by viewModel.isCodeMode.collectAsStateWithLifecycle()
    val isMathMode by viewModel.isMathMode.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val activeSheet by viewModel.activeSheet.collectAsStateWithLifecycle()
    val canvasContent by viewModel.canvasContent.collectAsStateWithLifecycle()
    val isVoiceLive by viewModel.isVoiceLive.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGenerating.collectAsStateWithLifecycle()

    var inputText by remember { mutableStateOf("") }
    var codeForSandbox by remember { mutableStateOf<String?>(null) }

    val activeConv = conversations.find { it.id == currentConvId }
    val listState = rememberLazyListState()

    // Auto-scroll to bottom when new messages arrive
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SidebarDrawer(
                conversations = conversations,
                currentConversationId = currentConvId,
                projects = projects,
                workspaces = workspaces,
                agents = agents,
                searchQuery = searchQuery,
                onSearchQueryChange = { viewModel.setSearchQuery(it) },
                onSelectConversation = { viewModel.selectConversation(it) },
                onNewChat = { viewModel.createNewChat() },
                onDeleteConversation = { viewModel.deleteConversation(it) },
                onOpenSheet = { viewModel.openSheet(it) },
                onCloseDrawer = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .testTag("main_scaffold"),
            containerColor = DarkBackground,
            topBar = {
                TopBar(
                    currentConversation = activeConv,
                    selectedModelId = selectedModelId,
                    isDeepResearch = isDeepResearch,
                    onModelSelected = { viewModel.setModelId(it) },
                    onToggleDeepResearch = { viewModel.toggleDeepResearch() },
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onNewChat = { viewModel.createNewChat() },
                    onOpenSearch = { scope.launch { drawerState.open() } },
                    onOpenSettings = { viewModel.openSheet(SheetType.SETTINGS) }
                )
            },
            bottomBar = {
                MessageComposer(
                    text = inputText,
                    onTextChange = { inputText = it },
                    isGenerating = isGenerating,
                    isDeepResearch = isDeepResearch,
                    isThinkMode = isThinkMode,
                    isWebSearch = isWebSearch,
                    isCodeMode = isCodeMode,
                    isMathMode = isMathMode,
                    selectedAgent = selectedAgent,
                    onToggleDeepResearch = { viewModel.toggleDeepResearch() },
                    onToggleThinkMode = { viewModel.toggleThinkMode() },
                    onToggleWebSearch = { viewModel.toggleWebSearch() },
                    onToggleCodeMode = { viewModel.toggleCodeMode() },
                    onToggleMathMode = { viewModel.toggleMathMode() },
                    onClearAgent = { viewModel.selectAgent(null) },
                    onSendMessage = {
                        val textToSend = inputText
                        inputText = ""
                        viewModel.sendMessage(textToSend)
                    },
                    onOpenLiveVoice = { viewModel.setVoiceLive(true) },
                    onOpenCanvas = { viewModel.openCanvas("") },
                    onOpenAgentsSheet = { viewModel.openSheet(SheetType.AGENTS) }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
            ) {
                // Messages List
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(messages, key = { it.id }) { msg ->
                        ChatMessageItem(
                            message = msg,
                            onRunCodeInSandbox = { code ->
                                codeForSandbox = code
                                viewModel.openSheet(SheetType.CODE_INTERPRETER)
                            },
                            onDeleteMessage = { msgId ->
                                // Optional message deletion
                            }
                        )
                    }
                }

                // Sheets & Overlay Dialogs
                when (activeSheet) {
                    SheetType.AGENTS -> {
                        AgentsHubSheet(
                            agents = agents,
                            selectedAgent = selectedAgent,
                            onSelectAgent = { viewModel.selectAgent(it) },
                            onClose = { viewModel.closeSheet() }
                        )
                    }
                    SheetType.KNOWLEDGE_BASE -> {
                        KnowledgeBaseSheet(
                            docs = knowledgeDocs,
                            onAddDoc = { title, type, content ->
                                viewModel.addKnowledgeDoc(title, type, content)
                            },
                            onDeleteDoc = { viewModel.deleteKnowledgeDoc(it) },
                            onClose = { viewModel.closeSheet() }
                        )
                    }
                    SheetType.CODE_INTERPRETER -> {
                        CodeInterpreterSheet(
                            initialCode = codeForSandbox,
                            onClose = {
                                codeForSandbox = null
                                viewModel.closeSheet()
                            }
                        )
                    }
                    SheetType.MEMORY -> {
                        MemoryManagerSheet(
                            memories = memories,
                            onAddMemory = { k, v -> viewModel.addMemory(k, v) },
                            onDeleteMemory = { viewModel.deleteMemory(it) },
                            onClose = { viewModel.closeSheet() }
                        )
                    }
                    SheetType.ADMIN -> {
                        AdminPanelSheet(onClose = { viewModel.closeSheet() })
                    }
                    SheetType.SETTINGS -> {
                        SettingsSheet(onClose = { viewModel.closeSheet() })
                    }
                    SheetType.CANVAS -> {
                        CanvasView(
                            initialContent = canvasContent,
                            onCloseCanvas = { viewModel.closeSheet() },
                            onRunInSandbox = { code ->
                                codeForSandbox = code
                                viewModel.openSheet(SheetType.CODE_INTERPRETER)
                            }
                        )
                    }
                    SheetType.NONE -> {}
                }

                if (isVoiceLive) {
                    LiveVoiceDialog(
                        onDismiss = { viewModel.setVoiceLive(false) },
                        onSendMessageFromVoice = { text -> viewModel.sendMessage(text) }
                    )
                }
            }
        }
    }
}
