# Anamol Dive — Part A: Web Prototype

A complete, polished web prototype of **Anamol Dive** — an AI agent that controls your screen and performs tasks for you.

## Features (Part A)
- **Sign-in screen**: Google, Email/Password, Phone OTP, Guest mode (Hindi + English)
- **Home screen**: "What should I do?" box, model picker (fast/smart), START/STOP button
- **Swarm Cursor Canvas**: Cute pastel cursors that split, move in parallel, click with ripple, and merge back
- **Step log**: Live agent steps (Observe → Think → Act → Verify → Repeat)
- **Settings**: Control mode (Accessibility / Shizuku / Demo), API keys, theme, language, blocked apps
- **Task history**: Past tasks with re-run option
- **Onboarding**: 3 slides + permission checklist

## How to Run on Phone (No PC Needed)

### Option 1: Replit (Recommended)
1. Open [replit.com](https://replit.com) in your phone's Chrome browser
2. Sign in and click **"Create Repl"**
3. Choose **"Import from GitHub"** or **"Upload files"**
4. Upload all files from this folder (`anamol-dive-web/`)
5. Click **"Run"**

### Option 2: StackBlitz
1. Open [stackblitz.com](https://stackblitz.com) in phone browser
2. Create a new **React + Vite** project
3. Replace files with the ones from this folder
4. It auto-runs in the browser

## File Structure
```
anamol-dive-web/
├── index.html
├── package.json
├── vite.config.ts
├── tailwind.config.js
├── postcss.config.js
├── tsconfig.json
├── tsconfig.node.json
├── README.md
└── src/
    ├── main.tsx
    ├── index.css
    ├── App.tsx
    ├── lib/firebaseConfig.ts
    ├── contexts/
    │   ├── ThemeContext.tsx
    │   └── AuthContext.tsx
    └── components/
        ├── SignInScreen.tsx
        ├── HomeScreen.tsx
        ├── SwarmCursorCanvas.tsx
        ├── SettingsScreen.tsx
        ├── TaskHistoryScreen.tsx
        └── OnboardingSlides.tsx
```

## Next Step (Part B)
This web prototype runs in the browser. To build the **native Android app** with:
- AccessibilityService
- Shizuku integration
- SYSTEM_ALERT_WINDOW overlay
- MediaProjection screenshots

you will need **Android Studio** on a PC, or **AIDE** app on your phone.

Want me to continue with Part B (native Android) code?