package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.AgentEntity
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.SecondaryCyan

@Composable
fun AgentsHubSheet(
    agents: List<AgentEntity>,
    selectedAgent: AgentEntity?,
    onSelectAgent: (AgentEntity?) -> Unit,
    onClose: () -> Unit
) {
    val allPresetAgents = rememberAgentList()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.85f)
            .testTag("agents_hub_sheet"),
        color = DarkSurface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxHeight()
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(PrimaryViolet),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SmartToy,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "VERTEX AI AGENTS HUB",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Select an autonomous specialist agent",
                            fontSize = 11.sp,
                            color = SecondaryCyan
                        )
                    }
                }

                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurface)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(12.dp))

            // Agents Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(allPresetAgents, key = { it.id }) { agent ->
                    val isSelected = selectedAgent?.id == agent.id

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isSelected) PrimaryViolet.copy(alpha = 0.25f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) PrimaryViolet else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                if (isSelected) onSelectAgent(null) else onSelectAgent(agent)
                                onClose()
                            }
                            .padding(12.dp)
                            .testTag("agent_card_${agent.id}")
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = getAgentIcon(agent.iconName),
                                    contentDescription = null,
                                    tint = if (isSelected) PrimaryViolet else SecondaryCyan,
                                    modifier = Modifier.size(22.dp)
                                )

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = PrimaryViolet,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = agent.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = agent.role,
                                fontSize = 10.sp,
                                color = SecondaryCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = agent.description,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberAgentList(): List<AgentEntity> {
    return listOf(
        AgentEntity("ag_planner", "Planner Agent", "Project Manager", "Breaks down goals into structured milestones.", "You are Vertex Planner Agent.", "EventNote"),
        AgentEntity("ag_research", "Research Agent", "Scholarly & Web Search", "Deep web synthesis with academic citations.", "You are Vertex Research Agent.", "Search"),
        AgentEntity("ag_coder", "Coding Agent", "Full-Stack Engineer", "Generates Kotlin, Python, JS, and Rust code.", "You are Vertex Coding Agent.", "Code"),
        AgentEntity("ag_testing", "Testing Agent", "QA Engineer", "Writes unit tests and integration suites.", "You are Vertex Testing Agent.", "CheckCircle"),
        AgentEntity("ag_debug", "Debugger Agent", "Root Cause Analysis", "Diagnoses runtime stack traces and memory leaks.", "You are Vertex Debugger Agent.", "BugReport"),
        AgentEntity("ag_security", "Security Agent", "AppSec Auditor", "Scans code for vulnerabilities, injection, & OWASP top 10.", "You are Vertex Security Agent.", "Security"),
        AgentEntity("ag_analyst", "Data Analyst Agent", "Data & SQL Specialist", "Analyzes datasets, SQL queries, and generates tables.", "You are Vertex Data Analyst Agent.", "Assessment"),
        AgentEntity("ag_marketing", "Marketing Agent", "Growth Specialist", "Crafts copy, campaign strategies, and SEO content.", "You are Vertex Marketing Agent.", "Speed"),
        AgentEntity("ag_writer", "Writer Agent", "Technical Author", "Drafts articles, documentation, and blog posts.", "You are Vertex Writer Agent.", "Edit"),
        AgentEntity("ag_presentation", "Presentation Agent", "Slide Designer", "Generates structured slide decks and outlines.", "You are Vertex Presentation Agent.", "Palette"),
        AgentEntity("ag_image", "Image Agent", "Visual Artist", "Generates prompts for image creation and editing.", "You are Vertex Image Agent.", "Image"),
        AgentEntity("ag_video", "Video Agent", "Motion Director", "Creates video storyboards and Veo prompts.", "You are Vertex Video Agent.", "Movie"),
        AgentEntity("ag_automation", "Automation Agent", "Workflow Builder", "Automates webhooks, scheduled tasks, and APIs.", "You are Vertex Automation Agent.", "SmartToy"),
        AgentEntity("ag_browser", "Browser Agent", "Web Scraping Agent", "Navigates websites, extracts data, and parses DOMs.", "You are Vertex Browser Agent.", "Language")
    )
}

private fun getAgentIcon(iconName: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (iconName) {
        "EventNote" -> Icons.Default.EventNote
        "Search" -> Icons.Default.Search
        "Code" -> Icons.Default.Code
        "CheckCircle" -> Icons.Default.CheckCircle
        "BugReport" -> Icons.Default.BugReport
        "Security" -> Icons.Default.Security
        "Assessment" -> Icons.Default.Assessment
        "Speed" -> Icons.Default.Speed
        "Edit" -> Icons.Default.Edit
        "Palette" -> Icons.Default.Palette
        "Image" -> Icons.Default.Image
        "Movie" -> Icons.Default.Movie
        "Language" -> Icons.Default.Language
        else -> Icons.Default.SmartToy
    }
}
