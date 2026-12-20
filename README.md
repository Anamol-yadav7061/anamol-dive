# Anamol Dive

**Anamol Dive** is a powerful AI agent app that takes over the screen and performs tasks for the user — fast, fearless, precise, like skydiving. The name is **Anamol Dive** everywhere.

This repository contains:
- `web/` — Part A: React + TypeScript + Tailwind web prototype (runs in browser)
- `android/` — Part B: Native Android app (Kotlin, Jetpack Compose, Accessibility + Shizuku)

## Features
- **AI Agent Loop**: OBSERVE (screenshot + UI tree) → THINK/PLAN → ACT → VERIFY → REPEAT
- **Bring-your-own API keys**: Google Gemini, Anthropic Claude, OpenAI GPT/Codex, custom OpenAI-compatible endpoint
- **Per-user encrypted vault**: keys stored with Android Keystore / EncryptedSharedPreferences, tied to signed-in user
- **Sign-in**: Google, Email/Password, Phone OTP, Guest mode (Firebase Auth)
- **Cute Swarm Cursors**: pastel cursors that split, act in parallel, and merge back (canvas/GPU, 60fps target)
- **Control Modes**: Accessibility Service (fallback), Shizuku (fast), Demo/Simulation
- **Safety**: confirmation before sensitive actions, masked secrets, blocked apps, local-only logs, max-steps limit
- **UI**: simple home screen, floating overlay, emergency STOP, dark/light mode, Hindi + English

## Part A — Web Prototype (Run on Phone)
```bash
cd web
pnpm install
pnpm run dev
```
Or open in [Replit](https://replit.com) / [StackBlitz](https://stackblitz.com) and upload the `web/` folder.

Build:
```bash
pnpm run build
```

## Part B — Native Android App
### Requirements
- Android Studio (Hedgehog+ recommended) or AIDE on Android
- Android SDK 26+
- A Firebase project (for Auth)

### Setup
1. Create a Firebase project at https://console.firebase.google.com
2. Enable Authentication: Google, Email/Password, Phone
3. Register Android app with package `com.anamoldive.app`
4. Download `google-services.json` and place it in `android/app/`
5. Open `android/` in Android Studio and build

### Permissions
- **Accessibility Service**: Settings → Accessibility → Anamol Dive → ON
- **Overlay**: Allow display over other apps
- **Shizuku (optional)**: Install Shizuku, start via Wireless Debugging, grant permission to Anamol Dive

### Control Modes
- **Accessibility**: works for everyone (required fallback)
- **Shizuku**: faster/more powerful when granted
- **Demo**: no permissions, simulated screen

## Security & Privacy
- API keys are encrypted per user and never logged
- Passwords/OTPs/card numbers are never sent to models
- Sensitive actions require confirmation
- Blocked apps list supported
- Local-only logs with clear option

## License
MIT
