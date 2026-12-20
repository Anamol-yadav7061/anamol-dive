import { useState } from 'react';
import { ArrowRight, CheckCircle, Play, Shield, Smartphone, Bot, Sparkles } from 'lucide-react';

type Lang = 'en' | 'hi';

const t = {
  en: {
    slide1Title: 'Meet Anamol Dive',
    slide1Desc: 'Your AI agent that takes over the screen and does tasks for you — just like a skydiver: fast, fearless, precise.',
    slide2Title: 'Cute Swarm Cursors',
    slide2Desc: 'Watch the cursor split into many to tap, type, and scroll in parallel across your apps.',
    slide3Title: 'Safe & Private',
    slide3Desc: 'Your API keys stay encrypted. Confirm before payments or deletions. You stay in control.',
    checklistTitle: 'Permission Checklist',
    checklist1: 'Enable Accessibility Service',
    checklist2: 'Grant Overlay Permission',
    checklist3: 'Add AI API Keys (Gemini / Claude / OpenAI)',
    getStarted: 'Get Started',
    skip: 'Skip',
  },
  hi: {
    slide1Title: 'अनमोल डाइव से मिलें',
    slide1Desc: 'आपका AI एजेंट जो स्क्रीन पर कब्जा कर आपके लिए कार्य करता है — एक स्काईडाइवर की तरह: तेज़, निडर, सटीक।',
    slide2Title: 'क्यूट स्वार्म कर्सर',
    slide2Desc: 'कर्सर को कई हिस्सों में बँटते देखें जो आपके ऐप्स पर एक साथ टैप, टाइप और स्क्रोल करते हैं।',
    slide3Title: 'सुरक्षित और निजी',
    slide3Desc: 'आपकी API कुंजियाँ एन्क्रिप्टेड रहती हैं। भुगतान या डिलीशन से पहले पुष्टि करें। आप नियंत्रण में रहते हैं।',
    checklistTitle: 'अनुमति चेकलिस्ट',
    checklist1: 'एक्सेसिबिलिटी सेवा सक्षम करें',
    checklist2: 'ओवरले अनुमति दें',
    checklist3: 'AI API कुंजियाँ जोड़ें (जेमिनी / क्लॉड / ओपनएआई)',
    getStarted: 'शुरू करें',
    skip: 'छोड़ें',
  },
};

interface Slide {
  title: string;
  desc: string;
  icon: React.ReactNode;
}

const SLIDES_EN: Slide[] = [
  {
    title: t.slide1Title,
    desc: t.slide1Desc,
    icon: <Bot className="w-12 h-12 text-anamol-600" />,
  },
  {
    title: t.slide2Title,
    desc: t.slide2Desc,
    icon: <Sparkles className="w-12 h-12 text-anamol-600" />,
  },
  {
    title: t.slide3Title,
    desc: t.slide3Desc,
    icon: <Shield className="w-12 h-12 text-anamol-600" />,
  },
];

const SLIDES_HI: Slide[] = [
  {
    title: t.slide1Title,
    desc: t.slide1Desc,
    icon: <Bot className="w-12 h-12 text-anamol-600" />,
  },
  {
    title: t.slide2Title,
    desc: t.slide2Desc,
    icon: <Sparkles className="w-12 h-12 text-anamol-600" />,
  },
  {
    title: t.slide3Title,
    desc: t.slide3Desc,
    icon: <Shield className="w-12 h-12 text-anamol-600" />,
  },
];

interface Props {
  onComplete: () => void;
}

export default function OnboardingSlides({ onComplete }: Props) {
  const [lang, setLang] = useState<Lang>('en');
  const [step, setStep] = useState(0);
  const slides = lang === 'en' ? SLIDES_EN : SLIDES_HI;
  const T = t[lang];

  return (
    <div className="min-h-screen bg-gray-50 dark:bg-gray-900 flex flex-col">
      <header className="px-6 py-4 flex justify-between items-center border-b border-white/20 dark:border-gray-700/50 bg-white/50 dark:bg-gray-800/50">
        <div className="flex items-center gap-2">
          <div className="w-8 h-8 bg-anamol-600 rounded-lg flex items-center justify-center text-white font-bold text-lg">🤿</div>
          <span className="text-xl font-bold text-gray-900 dark:text-white">Anamol Dive</span>
        </div>
        <button
          onClick={() => setLang(lang === 'en' ? 'hi' : 'en')}
          className="text-sm text-gray-500 dark:text-gray-400 hover:text-anamol-600 dark:hover:text-anamol-400"
        >
          {lang === 'en' ? 'हिन्दी' : 'English'}
        </button>
      </header>

      <main className="flex-1 p-8">
        <div className="flex items-center justify-between mb-8">
          <span className="text-xs font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wider">
            {step + 1} / {slides.length}
          </span>
          <div className="flex gap-1">
            {slides.map((_, i) => (
              <div
                key={i}
                className={`w-2 h-2 rounded-full transition-all ${
                  i <= step ? 'bg-anamol-600' : 'bg-gray-300 dark:bg-gray-700'
                }`}
              />
            ))}
          </div>
        </div>

        <div className="relative h-64 overflow-hidden">
          {slides.map((slide, i) => (
            <div
              key={i}
              className={`absolute inset-0 flex flex-col items-center justify-center text-center transition-opacity duration-500 ${
                i === step ? 'opacity-100 z-10' : 'opacity-0 z-0 pointer-events-none'
              }`}
            >
              <div className="mb-6">{slide.icon}</div>
              <h2 className="text-2xl font-bold text-gray-900 dark:text-white mb-3 text-balance">{slide.title}</h2>
              <p className="text-lg text-gray-600 dark:text-gray-300 leading-relaxed max-w-md px-4">{slide.desc}</p>
            </div>
          ))}
        </div>

        <div className="mt-10 flex justify-between items-center">
          {step > 0 && (
            <button
              onClick={() => setStep(step - 1)}
              className="px-4 py-2 rounded-xl border border-white/20 dark:border-gray-700/50 bg-white/50 dark:bg-gray-800/50 text-sm font-medium text-gray-700 dark:text-gray-300 hover:bg-white/70 dark:hover:bg-gray-700/70 transition-colors"
            >
              <ArrowRight className="w-4 h-4 -rotate-180 mr-2" /> Back
            </button>
          )}
          {step < slides.length - 1 ? (
            <button
              onClick={() => setStep(step + 1)}
              className="px-6 py-3 bg-anamol-600 text-white rounded-xl font-semibold shadow-lg shadow-anamol-600/30 hover:bg-anamol-700 transition-all flex items-center gap-2"
            >
              Next <ArrowRight className="w-4 h-4" />
            </button>
          ) : (
            <button
              onClick={onComplete}
              className="px-6 py-3 bg-anamol-600 text-white rounded-xl font-semibold shadow-lg shadow-anamol-600/30 hover:bg-anamol-700 transition-all flex items-center gap-2"
            >
              <Play className="w-4 h-4 mr-2" /> {T.getStarted}
            </button>
          )}
          <button
            onClick={onComplete}
            className="text-sm text-gray-500 dark:text-gray-400 hover:text-anamol-600 dark:hover:text-anamol-400 underline"
          >
            {T.skip}
          </button>
        </div>
      </main>

      <footer className="px-6 py-4 border-t border-white/20 dark:border-gray-700/50 bg-white/50 dark:bg-gray-800/50 text-center">
        <div className="flex items-center justify-center gap-3 text-xs text-gray-500 dark:text-gray-400">
          <Smartphone className="w-4 h-4" />
          <span>Android + Web</span>
          <Shield className="w-4 h-4" />
          <span>Encrypted</span>
        </div>
      </footer>
    </div>
  );
}
