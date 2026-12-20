import { useState } from 'react';
import { useAuth } from './contexts/AuthContext';
import { useTheme } from './contexts/ThemeContext';
import SignInScreen from './components/SignInScreen';
import HomeScreen from './components/HomeScreen';
import SettingsScreen from './components/SettingsScreen';
import TaskHistoryScreen from './components/TaskHistoryScreen';
import OnboardingSlides from './components/OnboardingSlides';

type Screen = 'signin' | 'onboarding' | 'home' | 'settings' | 'history';

export default function App() {
  const { user, loading } = useAuth();
  const { theme, toggleTheme } = useTheme();
  const [screen, setScreen] = useState<Screen>('signin');
  const [completedOnboarding, setCompletedOnboarding] = useState(false);

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-anamol-600">
        <div className="animate-bounce-gentle text-4xl font-bold text-white">Anamol Dive</div>
      </div>
    );
  }

  // If not signed in, show sign-in screen
  if (!user) {
    return <SignInScreen onSignedIn={() => setScreen('onboarding')} />;
  }

  // If signed in but onboarding not completed
  if (!completedOnboarding) {
    return (
      <OnboardingSlides onComplete={() => setCompletedOnboarding(true)} />
    );
  }

  return (
    <div className="min-h-screen transition-colors duration-300">
      {/* Header */}
      <header className="glass-panel sticky top-0 z-20 border-b border-white/20 dark:border-gray-700/50 px-4 py-3">
        <div className="max-w-5xl mx-auto flex flex-col md:flex-row md:items-center md:justify-between gap-3">
          <div className="flex items-center gap-2">
            <div className="w-8 h-8 bg-anamol-600 rounded-lg flex items-center justify-center text-white font-bold text-lg">🤿</div>
            <span className="text-xl font-bold text-gray-900 dark:text-white tracking-tight">Anamol Dive</span>
          </div>
          <div className="flex items-center gap-2">
            <button
              onClick={toggleTheme}
              className="p-2 rounded-xl bg-white/50 dark:bg-gray-700/50 border border-white/20 dark:border-gray-700/50 hover:scale-105 transition-all"
              aria-label="Toggle theme"
            >
              {theme === 'light' ? '🌙' : '☀️'}
            </button>
            <button
              onClick={() => setScreen('settings')}
              className="px-3 py-1.5 text-sm text-gray-600 dark:text-gray-300 hover:text-anamol-600 dark:hover:text-anamol-400 rounded-lg hover:bg-white/30 dark:hover:bg-gray-700/30 transition-colors"
            >
              Settings
            </button>
            <button
              onClick={() => setScreen('history')}
              className="px-3 py-1.5 text-sm text-gray-600 dark:text-gray-300 hover:text-anamol-600 dark:hover:text-anamol-400 rounded-lg hover:bg-white/30 dark:hover:bg-gray-700/30 transition-colors"
            >
              History
            </button>
          </div>
        </div>
      </header>

      {/* Main content */}
      <main className="max-w-5xl mx-auto px-4 py-8">
        {screen === 'home' && <HomeScreen onSettingsClick={() => setScreen('settings')} />}
        {screen === 'settings' && <SettingsScreen onBackClick={() => setScreen('home')} />}
        {screen === 'history' && (
          <TaskHistoryScreen onBackClick={() => setScreen('home')} onRunTask={() => setScreen('home')} />
        )}
      </main>
    </div>
  );
}
