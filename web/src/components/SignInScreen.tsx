import { useState } from 'react';
import { useAuth } from '../contexts/AuthContext';
import { Mail, Lock, Phone, Chrome, Smartphone, User } from 'lucide-react';

type Lang = 'en' | 'hi';

const t = {
  en: {
    title: 'Anamol Dive',
    subtitle: 'Sign in to continue',
    google: 'Continue with Google',
    email: 'Email / Password',
    phone: 'Phone OTP',
    guest: 'Continue as Guest',
    emailLabel: 'Email',
    passwordLabel: 'Password',
    signin: 'Sign In',
    signup: 'Create Account',
    phoneLabel: 'Phone Number',
    sendOtp: 'Send OTP',
    or: 'or',
    already: "Don't have an account?",
    alreadySignup: 'Already have an account?',
  },
  hi: {
    title: 'अनमोल डाइव',
    subtitle: 'जारी रखने के लिए साइन इन करें',
    google: 'गूगल से जारी रखें',
    email: 'ईमेल / पासवर्ड',
    phone: 'फोन ओटीपी',
    guest: 'गेस्ट के रूप में जारी रखें',
    emailLabel: 'ईमेल',
    passwordLabel: 'पासवर्ड',
    signin: 'साइन इन करें',
    signup: 'खाता बनाएं',
    phoneLabel: 'फोन नंबर',
    sendOtp: 'ओटीपी भेजें',
    or: 'या',
    already: 'खाता नहीं है?',
    alreadySignup: 'पहले से खाता है?',
  },
};

interface Props {
  onSignedIn: () => void;
}

export default function SignInScreen({ onSignedIn }: Props) {
  const { signInWithGoogle, signInWithEmail, signUpWithEmail, signInWithPhone } = useAuth();
  const [lang, setLang] = useState<Lang>('en');
  const [mode, setMode] = useState<'login' | 'signup'>('login');
  const [method, setMethod] = useState<'google' | 'email' | 'phone' | 'guest'>('google');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [phone, setPhone] = useState('');
  const [loading, setLoading] = useState(false);
  const T = t[lang];

  const handleGoogle = async () => {
    setLoading(true);
    try {
      await signInWithGoogle();
      onSignedIn();
    } catch (e: any) {
      alert(e.message || 'Google sign-in failed');
    } finally {
      setLoading(false);
    }
  };

  const handleEmail = async () => {
    setLoading(true);
    try {
      if (mode === 'login') {
        await signInWithEmail(email, password);
      } else {
        await signUpWithEmail(email, password);
      }
      onSignedIn();
    } catch (e: any) {
      alert(e.message || 'Authentication failed');
    } finally {
      setLoading(false);
    }
  };

  const handlePhone = async () => {
    setLoading(true);
    try {
      // Prototype: simulate OTP flow
      await signInWithPhone(phone, { current: null } as any);
      setTimeout(() => {
        alert('OTP sent (demo). In production, verify OTP here.');
        onSignedIn();
      }, 1000);
    } catch (e: any) {
      alert(e.message || 'Phone auth failed');
    } finally {
      setLoading(false);
    }
  };

  const handleGuest = () => {
    onSignedIn();
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50 dark:bg-gray-900 p-4">
      <div className="max-w-md w-full glass-panel p-8 md:p-12 rounded-3xl shadow-2xl">
        {/* Language switch */}
        <div className="flex justify-between items-center mb-8">
          <div className="flex items-center gap-2">
            <User className="w-5 h-5 text-anamol-600 dark:text-anamol-400" />
            <span className="text-sm font-medium text-gray-600 dark:text-gray-300">{lang === 'en' ? 'English' : 'हिन्दी'}</span>
          </div>
          <button
            onClick={() => setLang(lang === 'en' ? 'hi' : 'en')}
            className="px-3 py-1.5 rounded-lg border border-white/20 dark:border-gray-700/50 bg-white/50 dark:bg-gray-800/50 text-sm text-gray-700 dark:text-gray-200 transition-colors"
          >
            🌐
          </button>
        </div>

        <div className="text-center mb-10">
          <div className="w-12 h-12 bg-anamol-600 rounded-2xl flex items-center justify-center text-white font-bold text-xl mx-auto mb-3 shadow-lg shadow-anamol-600/30">
            🤿
          </div>
          <h1 className="text-3xl font-bold text-gray-900 dark:text-white text-balance">{T.title}</h1>
          <p className="mt-2 text-gray-600 dark:text-gray-400">{T.subtitle}</p>
        </div>

        {/* Method selector pills */}
        <div className="flex gap-2 mb-8">
          {['google', 'email', 'phone', 'guest'].map((m) => (
            <button
              key={m}
              onClick={() => setMethod(m as any)}
              className={`flex-1 px-4 py-2.5 rounded-xl text-sm font-medium transition-all border ${
                method === m
                  ? 'bg-anamol-600 border-anamol-600 text-white shadow-lg shadow-anamol-600/30'
                  : 'bg-white/50 dark:bg-gray-800/50 border-white/20 dark:border-gray-700/50 text-gray-600 dark:text-gray-300 hover:bg-white/70 dark:hover:bg-gray-700/70'
              }`}
            >
              {m === 'google' && <Chrome className="w-4 h-4 mr-2" />}
              {m === 'email' && <Mail className="w-4 h-4 mr-2" />}
              {m === 'phone' && <Phone className="w-4 h-4 mr-2" />}
              {m === 'guest' && <Smartphone className="w-4 h-4 mr-2" />}
              {T[m === 'google' ? 'google' : m === 'email' ? 'email' : m === 'phone' ? 'phone' : 'guest']}
            </button>
          ))}
        </div>

        {/* Google Sign-In */}
        {method === 'google' && (
          <button
            onClick={handleGoogle}
            disabled={loading}
            className="w-full btn-primary flex items-center justify-center gap-2 mb-6"
          >
            <Chrome className="w-5 h-5" />
            {loading ? 'Signing in...' : T.google}
          </button>
        )}

        {/* Email / Password */}
        {method === 'email' && (
          <div className="space-y-3">
            <input
              type="email"
              placeholder={T.emailLabel}
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="input-field mb-2"
            />
            <input
              type="password"
              placeholder={T.passwordLabel}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="input-field"
            />
            <div className="flex gap-2">
              <button
                onClick={handleEmail}
                disabled={loading}
                className="flex-1 btn-primary"
              >
                {loading ? '...' : mode === 'login' ? T.signin : T.signup}
              </button>
              <button
                onClick={() => setMode(mode === 'login' ? 'signup' : 'login')}
                className="px-4 py-3 text-sm text-anamol-600 dark:text-anamol-400 font-medium hover:underline"
              >
                {mode === 'login' ? T.alreadySignup : T.already}
              </button>
            </div>
          </div>
        )}

        {/* Phone */}
        {method === 'phone' && (
          <div className="space-y-3">
            <input
              type="tel"
              placeholder={T.phoneLabel}
              value={phone}
              onChange={(e) => setPhone(e.target.value)}
              className="input-field mb-2"
            />
            <button
              onClick={handlePhone}
              disabled={loading}
              className="w-full btn-primary"
            >
              {loading ? '...' : T.sendOtp}
            </button>
          </div>
        )}

        {/* Guest */}
        {method === 'guest' && (
          <button
            onClick={handleGuest}
            className="w-full btn-primary py-4"
          >
            {T.guest}
          </button>
        )}

        <div className="mt-8 text-center">
          <p className="text-sm text-gray-500 dark:text-gray-400">
            {T.or}
          </p>
        </div>
      </div>
    </div>
  );
}
