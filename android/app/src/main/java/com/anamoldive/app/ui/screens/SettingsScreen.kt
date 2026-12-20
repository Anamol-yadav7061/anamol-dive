package com.anamoldive.app.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.anamoldive.app.control.ControlManager
import com.anamoldive.app.control.ControlMode
import com.anamoldive.app.settings.KeyVault
import com.anamoldive.app.settings.SettingsStore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit, onSignOut: () -> Unit) {
    val context = LocalContext.current
    val store = remember { SettingsStore(context) }
    val vault = remember { KeyVault(context, userId = "default") }
    val controlManager = remember { ControlManager(context) }

    var selectedMode by remember { mutableStateOf(store.controlMode) }
    var darkTheme by remember { mutableStateOf(store.darkTheme) }
    var hindi by remember { mutableStateOf(store.language == "hi") }
    var reduceMotion by remember { mutableStateOf(store.reduceMotion) }
    var blockedApps by remember { mutableStateOf(store.blockedApps.joinToString(", ")) }
    var maxSteps by remember { mutableStateOf(store.maxSteps.toString()) }

    var geminiKey by remember { mutableStateOf(vault.getGeminiKey()) }
    var claudeKey by remember { mutableStateOf(vault.getClaudeKey()) }
    var openAiKey by remember { mutableStateOf(vault.getOpenAiKey()) }
    var customUrl by remember { mutableStateOf(vault.getCustomBaseUrl()) }
    var customModel by remember { mutableStateOf(vault.getCustomModel()) }
    var customKey by remember { mutableStateOf(vault.getCustomKey()) }

    var statusRefresh by remember { mutableIntStateOf(0) }
    val statuses = remember(statusRefresh) { ControlMode.values().map { controlManager.availability(it) } }

    fun t(en: String, hi: String) = if (hindi) hi else en

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(t("Settings", "सेटिंग्स")) },
                navigationIcon = { TextButton(onClick = onBack) { Text("← " + t("Back", "वापस")) } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionTitle(t("Control mode", "कंट्रोल मोड"))
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    statuses.forEach { s ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = selectedMode == s.mode, onClick = { selectedMode = s.mode; store.controlMode = s.mode })
                            Column(Modifier.weight(1f)) {
                                Text(s.mode.label, fontWeight = FontWeight.Medium)
                                Text(s.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                            }
                            BadgePill(if (s.available) t("Ready", "तैयार") else t("Setup needed", "सेटअप चाहिए"), s.available)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { statusRefresh++ }) { Text(t("Check again", "फिर जांचें")) }
                        OutlinedButton(onClick = {
                            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                            context.startActivity(intent)
                        }) { Text(t("Open Accessibility", "Accessibility खोलें")) }
                    }
                    OutlinedButton(onClick = {
                        // Open overlay settings; user can grant manually.
                        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
                        context.startActivity(intent)
                    }) { Text(t("Open Overlay permission", "Overlay अनुमति खोलें")) }
                }
            }

            SectionTitle(t("Setup guides", "सेटअप गाइड"))
            GuideCard("Accessibility", t(
                "1. Open Accessibility settings.\n2. Find Anamol Dive.\n3. Turn it on and confirm.\n4. Return and tap Check again.",
                "1. Accessibility सेटिंग खोलें।\n2. Anamol Dive चुनें।\n3. चालू करें और पुष्टि करें।\n4. वापस आकर 'फिर जांचें' दबाएं।"
            ))
            GuideCard("Shizuku (ADB)", t(
                "1. Install & start Shizuku.\n2. Pair/start via wireless debugging or ADB.\n3. Grant permission to Anamol Dive.\n4. Tap Check again.",
                "1. Shizuku इंस्टॉल/स्टार्ट करें।\n2. Wireless debugging/ADB से शुरू करें।\n3. Anamol Dive को अनुमति दें।\n4. 'फिर जांचें' दबाएं।"
            ))

            SectionTitle(t("API keys (encrypted)", "API keys (एन्क्रिप्टेड)"))
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SecretField("Gemini API key", geminiKey) { geminiKey = it }
                    SecretField("Claude API key", claudeKey) { claudeKey = it }
                    SecretField("OpenAI API key", openAiKey) { openAiKey = it }
                    OutlinedTextField(value = customUrl, onValueChange = { customUrl = it }, label = { Text("Custom base URL") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = customModel, onValueChange = { customModel = it }, label = { Text("Custom model") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    SecretField("Custom API key (optional)", customKey) { customKey = it }
                    Button(onClick = {
                        vault.saveGeminiKey(geminiKey)
                        vault.saveClaudeKey(claudeKey)
                        vault.saveOpenAiKey(openAiKey)
                        vault.saveCustomBaseUrl(customUrl)
                        vault.saveCustomModel(customModel)
                        vault.saveCustomKey(customKey)
                    }) { Text(t("Save keys", "Keys सेव करें")) }
                    Text(t("Keys are stored encrypted on-device and never logged.", "Keys डिवाइस पर एन्क्रिप्टेड रहती हैं और कभी लॉग नहीं होतीं।"),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                }
            }

            SectionTitle(t("App settings", "ऐप सेटिंग्स"))
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ToggleRow(t("Dark theme", "डार्क थीम"), darkTheme) { darkTheme = it; store.darkTheme = it }
                    ToggleRow(t("Hindi language", "हिंदी भाषा"), hindi) { hindi = it; store.language = if (it) "hi" else "en" }
                    ToggleRow(t("Reduce motion", "कम मोशन"), reduceMotion) { reduceMotion = it; store.reduceMotion = it }
                    OutlinedTextField(value = maxSteps, onValueChange = { maxSteps = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text(t("Max steps", "अधिकतम कदम")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = blockedApps, onValueChange = { blockedApps = it },
                        label = { Text(t("Blocked apps (comma separated packages)", "ब्लॉक ऐप्स (कॉमा से पैकेज)")) }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            store.maxSteps = maxSteps.toIntOrNull() ?: 20
                            store.blockedApps = blockedApps.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
                        }) { Text(t("Save settings", "सेटिंग्स सेव करें")) }
                        OutlinedButton(onClick = { store.clearLogs() }) { Text(t("Clear logs", "लॉग साफ करें")) }
                    }
                }
            }

            SectionTitle(t("Troubleshooting", "समस्या समाधान"))
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("• " + t("If actions fail, check the selected control mode.", "अगर एक्शन फेल हों, चुना हुआ कंट्रोल मोड जांचें।"), style = MaterialTheme.typography.bodySmall)
                    Text("• " + t("Accessibility must be enabled after every reinstall.", "हर reinstall के बाद Accessibility फिर से चालू करें।"), style = MaterialTheme.typography.bodySmall)
                    Text("• " + t("Shizuku must be running and authorized.", "Shizuku चल रहा और authorized होना चाहिए।"), style = MaterialTheme.typography.bodySmall)
                    Text("• " + t("For payments/messages, the agent will ask for confirmation.", "पेमेंट/मैसेज के लिए एजेंट पुष्टि मांगेगा।"), style = MaterialTheme.typography.bodySmall)
                }
            }

            Button(
                onClick = {
                    vault.clear()
                    store.onboarded = false
                    onSignOut()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) { Text(t("Sign out", "साइन आउट")) }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun BadgePill(text: String, ok: Boolean) {
    val color = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    Surface(color = color.copy(alpha = 0.12f), shape = RoundedCornerShape(999.dp)) {
        Text(text, color = color, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
    }
}

@Composable
private fun GuideCard(title: String, body: String) {
    Card(shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text(title, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(4.dp))
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f))
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun SecretField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        visualTransformation = PasswordVisualTransformation()
    )
}
