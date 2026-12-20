package com.anamoldive.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Slide(val titleEn: String, val titleHi: String, val bodyEn: String, val bodyHi: String, val emoji: String)

@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    var hindi by remember { mutableStateOf(false) }
    var page by remember { mutableIntStateOf(0) }
    var micGranted by remember { mutableStateOf(false) }
    var overlayGranted by remember { mutableStateOf(false) }
    var accessibilityGranted by remember { mutableStateOf(false) }

    val slides = listOf(
        Slide("Welcome to Anamol Dive", "Anamol Dive में स्वागत है",
            "Your AI agent that can see, plan, and act on your phone to get things done.",
            "आपका AI एजेंट जो आपके फोन पर देखकर, प्लान करके काम पूरा करता है।", "🌊"),
        Slide("How it works", "यह कैसे काम करता है",
            "Give a goal in plain language. The agent observes the screen, thinks, and takes safe actions step by step.",
            "साधारण भाषा में goal दें। एजेंट स्क्रीन देखता है, सोचता है, और सुरक्षित कदम उठाता है।", "🧠"),
        Slide("Permissions & safety", "अनुमतियाँ और सुरक्षा",
            "We only use permissions you allow. Sensitive actions like payments always need your confirmation.",
            "हम सिर्फ वही अनुमतियाँ इस्तेमाल करते हैं जो आप दें। पेमेंट जैसे संवेदनशील काम में आपकी पुष्टि जरूरी है।", "🛡️")
    )

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                FilterChip(
                    selected = hindi,
                    onClick = { hindi = !hindi },
                    label = { Text(if (hindi) "हिंदी" else "English") }
                )
            }

            Spacer(Modifier.height(24.dp))

            val slide = slides[page]
            Box(
                modifier = Modifier.size(96.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(slide.emoji, fontSize = 40.sp)
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = if (hindi) slide.titleHi else slide.titleEn,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = if (hindi) slide.bodyHi else slide.bodyEn,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f),
                textAlign = TextAlign.Center
            )

            if (page == 2) {
                Spacer(Modifier.height(20.dp))
                PermissionRow(if (hindi) "माइक्रोफोन (आवाज़)" else "Microphone (voice)", micGranted) { micGranted = !micGranted }
                PermissionRow(if (hindi) "ओवरले (एजेंट बबल)" else "Overlay (agent bubble)", overlayGranted) { overlayGranted = !overlayGranted }
                PermissionRow(if (hindi) "एक्सेसिबिलिटी (कंट्रोल)" else "Accessibility (control)", accessibilityGranted) { accessibilityGranted = !accessibilityGranted }
                Text(
                    text = if (hindi) "आप इन्हें बाद में Settings में भी दे सकते हैं।" else "You can grant these later in Settings too.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(Modifier.weight(1f))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(slides.size) { i ->
                    Box(
                        modifier = Modifier.size(if (i == page) 10.dp else 8.dp).clip(CircleShape)
                            .background(if (i == page) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (page > 0) {
                    OutlinedButton(onClick = { page-- }, modifier = Modifier.weight(1f)) {
                        Text(if (hindi) "पीछे" else "Back")
                    }
                }
                Button(
                    onClick = { if (page < slides.lastIndex) page++ else onDone() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (page < slides.lastIndex) (if (hindi) "आगे" else "Next") else (if (hindi) "शुरू करें" else "Get Started"))
                }
            }
        }
    }
}

@Composable
private fun PermissionRow(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}
