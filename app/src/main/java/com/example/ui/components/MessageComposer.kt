package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.ViewKanban
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.AgentEntity
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.SecondaryCyan

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MessageComposer(
    text: String,
    onTextChange: (String) -> Unit,
    isGenerating: Boolean,
    isDeepResearch: Boolean,
    isThinkMode: Boolean,
    isWebSearch: Boolean,
    isCodeMode: Boolean,
    isMathMode: Boolean,
    selectedAgent: AgentEntity?,
    onToggleDeepResearch: () -> Unit,
    onToggleThinkMode: () -> Unit,
    onToggleWebSearch: () -> Unit,
    onToggleCodeMode: () -> Unit,
    onToggleMathMode: () -> Unit,
    onClearAgent: () -> Unit,
    onSendMessage: () -> Unit,
    onOpenLiveVoice: () -> Unit,
    onOpenCanvas: () -> Unit,
    onOpenAgentsSheet: () -> Unit
) {
    var showAttachMenu by remember { mutableStateOf(false) }
    var attachedFileName by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DarkSurface,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(10.dp)
        ) {
            // Mode Pills Bar
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (selectedAgent != null) {
                    PillChip(
                        label = "Agent: ${selectedAgent.name}",
                        icon = Icons.Default.SmartToy,
                        isActive = true,
                        activeColor = SecondaryCyan,
                        tag = "agent_active_pill"
                    ) { onClearAgent() }
                } else {
                    PillChip(
                        label = "+ Agent",
                        icon = Icons.Default.SmartToy,
                        isActive = false,
                        tag = "select_agent_pill"
                    ) { onOpenAgentsSheet() }
                }

                PillChip(
                    label = "Think",
                    icon = Icons.Default.Psychology,
                    isActive = isThinkMode,
                    tag = "think_mode_pill"
                ) { onToggleThinkMode() }

                PillChip(
                    label = "Web Search",
                    icon = Icons.Default.Public,
                    isActive = isWebSearch,
                    tag = "web_search_pill"
                ) { onToggleWebSearch() }

                PillChip(
                    label = "Code",
                    icon = Icons.Default.Code,
                    isActive = isCodeMode,
                    tag = "code_mode_pill"
                ) { onToggleCodeMode() }

                PillChip(
                    label = "Math",
                    icon = Icons.Default.Calculate,
                    isActive = isMathMode,
                    tag = "math_mode_pill"
                ) { onToggleMathMode() }

                PillChip(
                    label = "Canvas",
                    icon = Icons.Default.ViewKanban,
                    isActive = false,
                    tag = "canvas_pill"
                ) { onOpenCanvas() }
            }

            // Attached File Badge Preview
            if (attachedFileName != null) {
                Row(
                    modifier = Modifier
                        .padding(bottom = 6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(PrimaryViolet.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AttachFile,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = attachedFileName!!,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove file",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(14.dp)
                            .clickable { attachedFileName = null }
                    )
                }
            }

            // Input Text Field & Controls Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                // Attach Plus Button
                Box {
                    IconButton(
                        onClick = { showAttachMenu = true },
                        modifier = Modifier.testTag("attach_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = "Attach",
                            tint = PrimaryViolet,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showAttachMenu,
                        onDismissRequest = { showAttachMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("📄 Upload PDF / Document") },
                            onClick = {
                                attachedFileName = "Project_Requirement.pdf"
                                showAttachMenu = false
                            },
                            leadingIcon = { Icon(Icons.Default.AttachFile, contentDescription = null) }
                        )
                        DropdownMenuItem(
                            text = { Text("🖼️ Attach Image") },
                            onClick = {
                                attachedFileName = "diagram_mockup.png"
                                showAttachMenu = false
                            },
                            leadingIcon = { Icon(Icons.Default.Image, contentDescription = null) }
                        )
                        DropdownMenuItem(
                            text = { Text("📷 Camera Snapshot") },
                            onClick = {
                                attachedFileName = "camera_capture.jpg"
                                showAttachMenu = false
                            },
                            leadingIcon = { Icon(Icons.Default.CameraAlt, contentDescription = null) }
                        )
                    }
                }

                // Expanding Text Input
                OutlinedTextField(
                    value = text,
                    onValueChange = onTextChange,
                    placeholder = { Text("Ask Vertex anything...", fontSize = 14.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                        .testTag("message_input_field"),
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryViolet,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    maxLines = 5
                )

                // Voice Live Button
                IconButton(
                    onClick = onOpenLiveVoice,
                    modifier = Modifier.testTag("voice_mode_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Live Voice",
                        tint = SecondaryCyan,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Send or Stop Button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (isGenerating) Color.Red else PrimaryViolet)
                        .clickable {
                            if (!isGenerating) {
                                onSendMessage()
                                attachedFileName = null
                            }
                        }
                        .testTag("send_message_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isGenerating) Icons.Default.Stop else Icons.Default.Send,
                        contentDescription = if (isGenerating) "Stop" else "Send",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Character & Estimated Tokens Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, end = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "${text.length} chars • ~${text.length / 4} tokens",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
private fun PillChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isActive: Boolean,
    activeColor: Color = PrimaryViolet,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isActive) activeColor.copy(alpha = 0.2f)
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .border(
                width = 1.dp,
                color = if (isActive) activeColor else Color.Transparent,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isActive) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isActive) activeColor else MaterialTheme.colorScheme.onSurface
        )
    }
}
