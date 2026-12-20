import { useState } from 'react';
import { ArrowLeft, Shield, Phone, Lock, Palette, Moon, Sun, Globe, Info, Battery, Wifi } from 'lucide-react';

type Lang = 'en' | 'hi';

const t = {
  en: {
    title: 'Settings',
    back: 'Back',
    controlMode: 'Control Mode',
    accessibility: 'Accessibility Service',
    accessibilityDesc: 'Works for everyone. Required fallback.',
    shizuku: 'Shizuku',
    shizukuDesc: 'Faster & more powerful. Optional.',
    demo: 'Demo / Simulation',
    demoDesc: 'No permissions. Runs on simulated screen.',
    status: 'Status',
    enabled: 'Enabled',
    notEnabled: 'Not enabled',
    notInstalled: 'Not installed',
    setupGuide: 'Setup Guide',
    checkAgain: 'Check Again',
    openSettings: 'Open Settings Page',
    troubleshooting: 'Troubleshooting',
    reboot: 'Service stops after reboot? Re-enable Accessibility.',
    battery: 'Battery optimization? Disable for Anamol Dive.',
    restricted: 'Android 13+/14+ restricted? Allow display over other apps.',
    apiKeys: 'AI Provider API Keys',
    apiKeysDesc: 'Stored encrypted per user. Never logged.',
    gemini: 'Google Gemini API Key',
    claude: 'Anthropic Claude API Key',
    openai: 'OpenAI API Key',
    custom: 'Custom OpenAI-Compatible Endpoint',
    baseUrl: 'Base URL',
    modelName: 'Model Name',
    saveKeys: 'Save Keys',
    theme: 'Theme',
    language: 'Language',
    english: 'English',
    hindi: 'हिन्दी',
    reduceMotion: 'Reduce Motion',
    reduceMotionDesc: 'Replace swarm with simple fades',
    blockedApps: 'Blocked Apps',
    blockedAppsDesc: 'Banking, payments, etc. Agent will skip these.',
    clearLogs: 'Clear Local Logs',
    account: 'Account',
    signOut: 'Sign Out',
    profile: 'Profile',
  },
  hi: {
    title: 'सेटिंग्स',
    back: 'वापस',
    controlMode: 'नियंत्रण मोड',
    accessibility: 'एक्सेसिबिलिटी सेवा',
    accessibilityDesc: 'सबके लिए काम करता है। आवश्यक बैकअप।',
    shizuku: 'शिजुकू',
    shizukuDesc: 'तेज़ और अधिक शक्तिशाली। वैकल्पिक।',
    demo: 'डेमो / सिमुलेशन',
    demoDesc: 'कोई अनुमति नहीं। सिमुलेटेड स्क्रीन पर चलता है।',
    status: 'स्थिति',
    enabled: 'सक्षम',
    notEnabled: 'सक्षम नहीं',
    notInstalled: 'स्थापित नहीं',
    setupGuide: 'सेटअप गाइड',
    checkAgain: 'फिर से जाँचें',
    openSettings: 'सेटिंग्स पेज खोलें',
    troubleshooting: 'समस्या समाधान',
    reboot: 'रीबूट के बाद सेवा रुकती है? एक्सेसिबिलिटी पुनः सक्षम करें।',
    battery: 'बैटरी अनुकूलन? अनमोल डाइव के लिए अक्षम करें।',
    restricted: 'एंड्रॉइड 13+/14+ प्रतिबंधित? अन्य ऐप्स पर प्रदर्शन की अनुमति दें।',
    apiKeys: 'AI प्रदाता API कुंजी',
    apiKeysDesc: 'प्रति उपयोगकर्ता एन्क्रिप्टेड संग्रहीत। कभी लॉग नहीं।',
    gemini: 'गूगल जेमिनी API कुंजी',
    claude: 'एंथ्रोपिक क्लॉड API कुंजी',
    openai: 'ओपनएआई API कुंजी',
    custom: 'कस्टम ओपनएआई-संगत अंत बिंदु',
    baseUrl: 'बेस यूआरएल',
    modelName: 'मॉडल नाम',
    saveKeys: 'कुंजी सहेजें',
    theme: 'थीम',
    language: 'भाषा',
    english: 'अंग्रेज़ी',
    hindi: 'हिन्दी',
    reduceMotion: 'गति कम करें',
    reduceMotionDesc: 'स्वार्म के बजाय साधारण फेड',
    blockedApps: 'अवरुद्ध ऐप्स',
    blockedAppsDesc: 'बैंकिंग, भुगतान आदि। एजेंट इनको छोड़ देगा।',
    clearLogs: 'स्थानीय लॉग साफ़ करें',
    account: 'खाता',
    signOut: 'साइन आउट',
    profile: 'प्रोफ़ाइल',
  },
};

interface Props {
  onBackClick: () => void;
}

export default function SettingsScreen({ onBackClick }: Props) {
  const [lang, setLang] = useState<Lang>('en');
  const [controlMode, setControlMode] = useState<'accessibility' | 'shizuku' | 'demo'>('accessibility');
  const [theme, setTheme] = useState<'light' | 'dark'>('light');
  const [reduceMotion, setReduceMotion] = useState(false);
  const T = t[lang];

  const statuses = {
    accessibility: 'enabled',
    shizuku: 'not-installed',
    demo: 'enabled',
  };

  return (
    <div className="max-w-lg mx-auto space-y-6">
      <div className="flex items-center gap-2 mb-2">
        <ArrowLeft className="w-5 h-5 text-gray-500" onClick={onBackClick} />
        <h1 className="text-xl font-bold text-gray-900 dark:text-white">{T.title}</h1>
      </div>

      {/* Control Mode */}
      <div className="glass-panel p-5 rounded-2xl border border-white/20 dark:border-gray-700/50">
        <div className="flex items-center gap-2 mb-4">
          <Shield className="w-5 h-5 text-anamol-600 dark:text-anamol-400" />
          <span className="text-base font-semibold text-gray-900 dark:text-white">{T.controlMode}</span>
        </div>
        <div className="space-y-2">
          {[
            { id: 'accessibility', label: T.accessibility, desc: T.accessibilityDesc, icon: <Phone className="w-4 h-4" /> },
            { id: 'shizuku', label: T.shizuku, desc: T.shizukuDesc, icon: <Wifi className="w-4 h-4" /> },
            { id: 'demo', label: T.demo, desc: T.demoDesc, icon: <Info className="w-4 h-4" /> },
          ].map((m) => {
            const status = statuses[m.id as keyof typeof statuses];
            const statusColor =
              status === 'enabled' ? 'bg-green-100 dark:bg-green-900/30 text-green-700 dark:text-green-400' :
              status === 'not-installed' ? 'bg-gray-100 dark:bg-gray-800/50 text-gray-600 dark:text-gray-400' :
              'bg-yellow-100 dark:bg-yellow-900/30 text-yellow-700 dark:text-yellow-400';
            return (
              <div
                key={m.id}
                className={`flex items-center gap-3 px-4 py-3 rounded-xl border transition-colors ${
                  controlMode === m.id
                    ? 'bg-anamol-50 dark:bg-anamol-900/20 border-anamol-200 dark:border-anamol-800 ring-2 ring-anamol-500'
                    : 'bg-white/50 dark:bg-gray-800/50 border-white/20 dark:border-gray-700/50 hover:bg-gray-100 dark:hover:bg-gray-700/30'
                }`}
                onClick={() => setControlMode(m.id as any)}
              >
                {m.icon}
                <div className="flex-1">
                  <div className="flex items-center justify-between">
                    <span className="text-sm font-medium text-gray-900 dark:text-white">{m.label}</span>
                    <span className={`text-xs font-semibold px-2 py-0.5 rounded-full ${statusColor}`}>
                      {status === 'enabled' ? T.enabled : status === 'not-installed' ? T.notInstalled : T.notEnabled}
                    </span>
                  </div>
                  <p className="text-xs text-gray-500 dark:text-gray-400 mt-0.5">{m.desc}</p>
                </div>
              </div>
            );
          })}
        </div>

        <div className="mt-5 pt-4 border-t border-white/20 dark:border-gray-700/50 space-y-3">
          <button className="w-full py-2.5 rounded-lg border border-white/20 dark:border-gray-700/50 bg-white/30 dark:bg-gray-700/30 text-sm font-medium text-gray-700 dark:text-gray-300 flex items-center justify-center gap-2">
            <Globe className="w-4 h-4" /> {T.checkAgain}
          </button>
          <button className="w-full py-2.5 rounded-lg border border-white/20 dark:border-gray-700/50 bg-white/30 dark:bg-gray-700/30 text-sm font-medium text-gray-700 dark:text-gray-300 flex items-center justify-center gap-2">
            <Wifi className="w-4 h-4" /> {T.openSettings}
          </button>
        </div>

        <div className="mt-5 pt-4 border-t border-white/20 dark:border-gray-700/50">
          <h3 className="text-xs font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wider mb-3">{T.troubleshooting}</h3>
          <div className="space-y-2 text-xs text-gray-600 dark:text-gray-300">
            <p>• {T.reboot}</p>
            <p>• {T.battery}</p>
            <p>• {T.restricted}</p>
          </div>
        </div>
      </div>

      {/* API Keys */}
      <div className="glass-panel p-5 rounded-2xl border border-white/20 dark:border-gray-700/50">
        <div className="flex items-center gap-2 mb-4">
          <Lock className="w-5 h-5 text-anamol-600 dark:text-anamol-400" />
          <span className="text-base font-semibold text-gray-900 dark:text-white">{T.apiKeys}</span>
        </div>
        <p className="text-xs text-gray-500 dark:text-gray-400 mb-4">{T.apiKeysDesc}</p>
        <div className="space-y-3">
          {[
            { label: T.gemini, placeholder: 'sk-...' },
            { label: T.claude, placeholder: 'sk-ant-...' },
            { label: T.openai, placeholder: 'sk-...' },
          ].map((k) => (
            <div key={k.label} className="space-y-1">
              <label className="text-xs font-medium text-gray-600 dark:text-gray-300">{k.label}</label>
              <input
                type="password"
                placeholder={k.placeholder}
                className="input-field text-sm"
              />
            </div>
          ))}
          <div className="space-y-1">
            <label className="text-xs font-medium text-gray-600 dark:text-gray-300">{T.custom}</label>
            <input placeholder={T.baseUrl} className="input-field text-sm mb-1" />
            <input placeholder={T.modelName} className="input-field text-sm" />
          </div>
          <button className="w-full py-2.5 bg-anamol-600 text-white rounded-xl font-semibold text-sm shadow-lg shadow-anamol-600/30 hover:bg-anamol-700 transition-colors">
            {T.saveKeys}
          </button>
        </div>
      </div>

      {/* Appearance */}
      <div className="glass-panel p-5 rounded-2xl border border-white/20 dark:border-gray-700/50">
        <div className="space-y-4">
          <div className="flex items-center justify-between">
            <div>
              <span className="text-base font-semibold text-gray-900 dark:text-white">{T.theme}</span>
              <p className="text-xs text-gray-500 dark:text-gray-400">Dark / Light mode</p>
            </div>
            <button
              onClick={() => setTheme(theme === 'light' ? 'dark' : 'light')}
              className={`w-12 h-6 rounded-full p-0.5 transition-colors ${
                theme === 'light' ? 'bg-gray-300' : 'bg-anamol-600'
              }`}
            >
              <div className={`w-5 h-5 rounded-full bg-white shadow-sm transition-transform ${
                theme === 'light' ? 'translate-x-0' : 'translate-x-6'
              }`} />
            </button>
          </div>
          <div className="flex items-center justify-between">
            <div>
              <span className="text-base font-semibold text-gray-900 dark:text-white">{T.language}</span>
            </div>
            <button
              onClick={() => setLang(lang === 'en' ? 'hi' : 'en')}
              className={`px-3 py-1.5 rounded-lg border text-sm font-medium transition-colors ${
                lang === 'en'
                  ? 'bg-anamol-100 border-anamol-200 text-anamol-800'
                  : 'bg-white/50 dark:bg-gray-800/50 border-white/20 dark:border-gray-700/50 text-gray-700 dark:text-gray-300'
              }`}
            >
              {lang === 'en' ? T.hindi : T.english}
            </button>
          </div>
          <div className="flex items-center justify-between">
            <div>
              <span className="text-base font-semibold text-gray-900 dark:text-white">{T.reduceMotion}</span>
              <p className="text-xs text-gray-500 dark:text-gray-400">{T.reduceMotionDesc}</p>
            </div>
            <button
              onClick={() => setReduceMotion(!reduceMotion)}
              className={`w-10 h-5 rounded-full p-0.5 transition-colors ${
                reduceMotion ? 'bg-anamol-600' : 'bg-gray-300'
              }`}
            >
              <div className={`w-4 h-4 rounded-full bg-white shadow-sm transition-transform ${
                reduceMotion ? 'translate-x-5' : 'translate-x-1'
              }`} />
            </button>
          </div>
        </div>
      </div>

      {/* Blocked Apps */}
      <div className="glass-panel p-5 rounded-2xl border border-white/20 dark:border-gray-700/50">
        <div className="flex items-center gap-2 mb-3">
          <Shield className="w-5 h-5 text-red-500 dark:text-red-400" />
          <span className="text-base font-semibold text-gray-900 dark:text-white">{T.blockedApps}</span>
        </div>
        <p className="text-xs text-gray-500 dark:text-gray-400 mb-3">{T.blockedAppsDesc}</p>
        <input
          placeholder="e.g., Banking, Paytm, PhonePe"
          className="input-field mb-3"
        />
        <button className="w-full py-2.5 rounded-lg border border-white/20 dark:border-gray-700/50 bg-white/30 dark:bg-gray-700/30 text-sm font-medium text-gray-700 dark:text-gray-300">
          Add App
        </button>
      </div>

      <div className="flex items-center justify-between pt-4 border-t border-white/20 dark:border-gray-700/50">
        <button
          onClick={() => alert(T.clearLogs)}
          className="text-sm text-red-500 dark:text-red-400 hover:underline"
        >
          {T.clearLogs}
        </button>
        <button
          onClick={() => alert(T.signOut)}
          className="text-sm font-semibold text-red-500 dark:text-red-400 hover:underline"
        >
          {T.signOut}
        </button>
      </div>
    </div>
  );
}
