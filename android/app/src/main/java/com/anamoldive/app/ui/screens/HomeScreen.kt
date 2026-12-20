package com.anamoldive.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.anamoldive.app.agent.AgentStep
import com.anamoldive.app.agent.AgentViewModel
import com.anamoldive.app.agent.StepKind

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    goal: String,
    onGoalChange: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHistory: () -> Unit,
    vm: AgentViewModel = viewModel()
) {
    // Keep external goal state in sync with the ViewModel.
    LaunchedEffect(goal) { if (vm.goal != goal) vm.onGoalChange(goal) }
    var fastModel by remember { mutableStateOf("Gemini Flash") }
    var smartModel by remember { mutableStateOf("GPT-4o") }
    var fastExpanded by remember { mutableStateOf(false) }
    var smartExpanded by remember { mutableStateOf(false) }
    val fastOptions = listOf("Gemini Flash", "Claude Haiku", "GPT-4o mini")
    val smartOptions = listOf("GPT-4o", "Claude Sonnet", "Gemini Pro")
    val listState = rememberLazyListState()

    LaunchedEffect(vm.stepLog.size) {
        if (vm.stepLog.isNotEmpty()) listState.animateScrollToItem(vm.stepLog.lastIndex)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Anamol Dive", fontWeight = FontWeight.Bold)
                        Text("Your AI agent, on your phone", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                },
                actions = {
                    TextButton(onClick = onOpenHistory) { Text("History") }
                    TextButton(onClick = onOpenSettings) { Text("Settings") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("What should I do?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)

            OutlinedTextField(
                value = goal,
                onValueChange = { onGoalChange(it); vm.onGoalChange(it) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
                placeholder = { Text("e.g. Open WhatsApp and message Mom \"I'll be late\"…") },
                trailingIcon = {
                    IconButton(onClick = { /* Voice hook: SpeechRecognizer can be wired here */ }) {
                        Text("🎤", fontSize = 20.sp)
                    }
                },
                shape = RoundedCornerShape(16.dp)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                ExposedDropdownMenuBox(expanded = fastExpanded, onExpandedChange = { fastExpanded = !fastExpanded }, modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = fastModel, onValueChange = {}, readOnly = true,
                        label = { Text("Fast model") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = fastExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = fastExpanded, onDismissRequest = { fastExpanded = false }) {
                        fastOptions.forEach { opt -> DropdownMenuItem(text = { Text(opt) }, onClick = { fastModel = opt; fastExpanded = false }) }
                    }
                }
                ExposedDropdownMenuBox(expanded = smartExpanded, onExpandedChange = { smartExpanded = !smartExpanded }, modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = smartModel, onValueChange = {}, readOnly = true,
                        label = { Text("Smart model") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = smartExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = smartExpanded, onDismissRequest = { smartExpanded = false }) {
                        smartOptions.forEach { opt -> DropdownMenuItem(text = { Text(opt) }, onClick = { smartModel = opt; smartExpanded = false }) }
                    }
                }
            }

            Button(
                onClick = {
                    if (vm.isRunning) vm.stop() else { vm.onGoalChange(goal); vm.start() }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (vm.isRunning) Color(0xFFDC2626) else MaterialTheme.colorScheme.primary
                )
            ) {
                Text(if (vm.isRunning) "STOP" else "START", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Live steps", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                StatusPill(vm.status)
            }

            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Step log
                Card(
                    modifier = Modifier.weight(1.4f).fillMaxHeight(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    if (vm.stepLog.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Steps will appear here.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                    } else {
                        LazyColumn(state = listState, modifier = Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(vm.stepLog) { step -> StepRow(step) }
                        }
                    }
                }

                // Simulated phone preview
                Card(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF111827))
                ) {
                    Column(Modifier.fillMaxSize().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Phone preview", color = Color(0xFF9CA3AF), fontSize = 11.sp)
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFF1F2937)).border(1.dp, Color(0xFF374151), RoundedCornerShape(18.dp))
                                .padding(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                FakeAppRow("🔍", if (goal.isBlank()) "Waiting for goal…" else goal.take(28))
                                FakeAppRow("💬", "Messages")
                                FakeAppRow("⚙️", "Settings")
                                Spacer(Modifier.weight(1f))
                                val last = vm.stepLog.lastOrNull()
                                Text(
                                    text = last?.let { "${it.kind}: ${it.message.take(40)}" } ?: "Idle",
                                    color = Color(0xFFA7F3D0),
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusPill(status: String) {
    val color = when (status) {
        "Running" -> Color(0xFF16A34A)
        "Error" -> Color(0xFFDC2626)
        "Stopped" -> Color(0xFFF59E0B)
        else -> Color(0xFF6B7280)
    }
    Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(color.copy(alpha = 0.12f)).padding(horizontal = 10.dp, vertical = 4.dp)) {
        Text(status, color = color, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StepRow(step: AgentStep) {
    val (icon, color) = when (step.kind) {
        StepKind.OBSERVE -> "👁" to Color(0xFF2563EB)
        StepKind.THINK -> "🧠" to Color(0xFF7C3AED)
        StepKind.PLAN -> "🗺" to Color(0xFF0EA5E9)
        StepKind.ACT -> "⚡" to Color(0xFFF59E0B)
        StepKind.VERIFY -> "✅" to Color(0xFF16A34A)
        StepKind.INFO -> "ℹ️" to Color(0xFF6B7280)
        StepKind.ERROR -> "⚠️" to Color(0xFFDC2626)
    }
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(icon, fontSize = 12.sp, modifier = Modifier.padding(end = 6.dp, top = 2.dp))
        Column {
            Text(step.kind.name, color = color, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            Text(step.message, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun FakeAppRow(icon: String, label: String) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFF374151)).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, fontSize = 14.sp)
        Spacer(Modifier.width(8.dp))
        Text(label, color = Color.White, fontSize = 11.sp, maxLines = 1)
    }
}
