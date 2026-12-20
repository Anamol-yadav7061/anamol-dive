package com.anamoldive.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SignInScreen(onSignedIn: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isSignup by remember { mutableStateOf(false) }
    var langHi by remember { mutableStateOf(false) }

    val tTitle = if (langHi) "अनमोल डाइव" else "Anamol Dive"
    val tSub = if (langHi) "जारी रखने के लिए साइन इन करें" else "Sign in to continue"
    val tGoogle = if (langHi) "गूगल से जारी रखें" else "Continue with Google"
    val tEmail = if (langHi) "ईमेल" else "Email"
    val tPass = if (langHi) "पासवर्ड" else "Password"
    val tSignin = if (langHi) "साइन इन करें" else "Sign In"
    val tSignup = if (langHi) "खाता बनाएं" else "Create Account"
    val tGuest = if (langHi) "गेस्ट के रूप में जारी रखें" else "Continue as Guest"
    val tToggle = if (langHi) "English" else "हिन्दी"

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { langHi = !langHi }) { Text(tToggle) }
            }
            Spacer(Modifier.height(12.dp))
            Text("🤿", fontSize = 48.sp)
            Spacer(Modifier.height(8.dp))
            Text(tTitle, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(tSub, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
            Spacer(Modifier.height(28.dp))

            Button(
                onClick = onSignedIn, // Wire real Google Sign-In via Firebase in production
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text(tGoogle) }

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text(tEmail) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text(tPass) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onSignedIn, // Wire Firebase email auth in production
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text(if (isSignup) tSignup else tSignin) }
            TextButton(onClick = { isSignup = !isSignup }) {
                Text(if (isSignup) (if (langHi) "पहले से खाता है? साइन इन" else "Already have an account? Sign in") else (if (langHi) "खाता नहीं है? बनाएं" else "No account? Create one"))
            }

            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onSignedIn, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
                Text(tGuest)
            }

            Spacer(Modifier.height(18.dp))
            Text(
                if (langHi) "फोन OTP: Firebase कंसोल में सक्षम करें" else "Phone OTP: enable in Firebase Console",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )
        }
    }
}
