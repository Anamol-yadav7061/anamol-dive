import { useState, useRef, useEffect } from 'react';
import { Mic, Bot, Play, Square, Settings as SettingsIcon } from 'lucide-react';
import SwarmCursorCanvas from './SwarmCursorCanvas';

interface Props {
  onSettingsClick: () => void;
}

const MODELS = [
  { id: 'gemini-pro-vision', label: 'Gemini Pro Vision', smart: true },
  { id: 'claude-3-opus', label: 'Claude 3 Opus', smart: true },
  { id: 'gpt-4', label: 'GPT-4', smart: true },
  { id: 'gemini-flash', label: 'Gemini Flash', smart: false },
  { id: 'claude-3-haiku', label: 'Claude 3 Haiku', smart: false },
  { id: 'gpt-3.5-turbo', label: 'GPT-3.5 Turbo', smart: false },
];

export default function HomeScreen({ onSettingsClick }: Props) {
  const [goal, setGoal] = useState('');
  const [fastModel, setFastModel] = useState('gemini-flash');
  const [smartModel, setSmartModel] = useState('claude-3-opus');
  const [isRunning, setIsRunning] = useState(false);
  const [stepLog, setStepLog] = useState<string[]>([]);
  const textareaRef = useRef<HTMLTextAreaElement>(null);

  const addStep = (text: string) => {
    setStepLog((prev) => [...prev, text]);
  };

  const handleStart = () => {
    if (!goal.trim()) return;
    setIsRunning(true);
    setStepLog([`Task started: "${goal}"`]);
    addStep('OBSERVE: Taking screenshot + reading UI tree...');
    addStep('THINK: Planning steps...');
    addStep('ACT: Executing first action...');
    addStep('VERIFY: Checking result...');

    // Simulate agent loop for demo
    let step = 1;
    const interval = setInterval(() => {
      step++;
      if (step <= 5) {
        addStep(`Step ${step}: Executing action...`);
      } else {
        addStep('✅ Task completed successfully!');
        clearInterval(interval);
        setIsRunning(false);
      }
    }, 1500);
  };

  const handleStop = () => {
    setIsRunning(false);
    addStep('⏹ Task stopped by user');
  };

  return (
    <div className="space-y-6">
      {/* App Title */}
      <div className="text-center">
        <div className="inline-flex items-center gap-2 px-4 py-1.5 bg-anamol-100 dark:bg-anamol-900/30 text-anamol-700 dark:text-anamol-300 rounded-full text-sm font-semibold mb-2">
          <Bot className="w-4 h-4" /> AI Agent
        </div>
        <h2 className="text-2xl font-bold text-gray-900 dark:text-white text-balance">Anamol Dive</h2>
        <p className="text-gray-600 dark:text-gray-400 mt-1">Tell me what to do on your phone screen.</p>
      </div>

      {/* Input Box */}
      <div className="glass-panel p-4 rounded-3xl shadow-xl border border-white/20 dark:border-gray-700/50">
        <textarea
          ref={textareaRef}
          placeholder="What should I do? (e.g., 'Order pizza', 'Book a cab', 'Fill this form')"
          value={goal}
          onChange={(e) => setGoal(e.target.value)}
          rows={3}
          className="w-full resize-none border-none bg-transparent focus:ring-0 text-gray-900 dark:text-gray-100 placeholder-gray-400 dark:placeholder-gray-500 text-lg leading-relaxed"
        />
        <div className="flex items-center justify-between mt-4 pt-4 border-t border-white/20 dark:border-gray-700/50">
          <div className="flex items-center gap-3">
            <label className="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wider">Fast model</label>
            <select
              value={fastModel}
              onChange={(e) => setFastModel(e.target.value)}
              className="bg-transparent text-sm text-gray-700 dark:text-gray-300 focus:outline-none"
            >
              {MODELS.filter((m) => !m.smart).map((m) => (
                <option key={m.id} value={m.id}>{m.label}</option>
              ))}
            </select>
          </div>
          <div className="flex items-center gap-3">
            <label className="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wider">Smart model</label>
            <select
              value={smartModel}
              onChange={(e) => setSmartModel(e.target.value)}
              className="bg-transparent text-sm text-gray-700 dark:text-gray-300 focus:outline-none"
            >
              {MODELS.filter((m) => m.smart).map((m) => (
                <option key={m.id} value={m.id}>{m.label}</option>
              ))}
            </select>
          </div>
        </div>
      </div>

      {/* Start / Stop Button */}
      <div className="flex justify-center">
        <button
          onClick={isRunning ? handleStop : handleStart}
          disabled={!goal.trim() && !isRunning}
          className={`w-full py-4 rounded-2xl font-bold text-lg transition-all shadow-lg ${
            isRunning
              ? 'btn-danger'
              : 'bg-anamol-600 text-white shadow-anamol-600/30 hover:scale-[1.02] active:scale-[0.98]'
          }`}
        >
          {isRunning ? (
            <>
              <Square className="w-5 h-5 mr-2" /> Stop
            </>
          ) : (
            <>
              <Play className="w-5 h-5 mr-2" /> Start Task
            </>
          )}
        </button>
      </div>

      {/* Swarm Cursor Canvas (Simulation Area) */}
      <div className="glass-panel p-1 rounded-2xl shadow-xl border border-white/20 dark:border-gray-700/50 overflow-hidden">
        <div className="flex items-center justify-between px-4 py-3 border-b border-white/10 dark:border-gray-700/30">
          <span className="text-xs font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wider">Agent View (Simulation)</span>
          <div className="flex items-center gap-1 px-2 py-1 rounded-lg bg-white/30 dark:bg-gray-700/30 text-xs font-medium">
            <div className="w-2 h-2 rounded-full bg-green-500 animate-pulse mr-1.5" />
            Simulated Screen
          </div>
        </div>
        <SwarmCursorCanvas isRunning={isRunning} />
      </div>

      {/* Step Log */}
      <div className="glass-panel rounded-2xl overflow-hidden border border-white/20 dark:border-gray-700/50 max-h-64">
        <div className="p-4 border-b border-white/10 dark:border-gray-700/30 flex items-center justify-between">
          <span className="text-xs font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wider">Step Log</span>
          <button
            onClick={() => setStepLog([])}
            className="text-xs text-anamol-600 dark:text-anamol-400 hover:underline"
          >
            Clear
          </button>
        </div>
        <div className="p-3 space-y-1 overflow-y-auto max-h-[300px]">
          {stepLog.length === 0 && (
            <p className="text-xs text-gray-500 dark:text-gray-400 italic text-center py-4">No steps yet. Tap Start to begin.</p>
          )}
          {stepLog.map((step, i) => (
            <div key={i} className="flex items-start gap-2 px-2 py-1 text-xs">
              <div className="w-1.5 h-1.5 rounded-full bg-anamol-500 mt-1.5 flex-shrink-0" />
              <span className="text-gray-700 dark:text-gray-300 leading-snug">{step}</span>
            </div>
          ))}
        </div>
      </div>

      {/* Settings shortcut */}
      <div className="flex justify-center">
        <button
          onClick={onSettingsClick}
          className="px-6 py-2 rounded-xl border border-white/20 dark:border-gray-700/50 bg-white/50 dark:bg-gray-800/50 text-sm font-medium text-gray-700 dark:text-gray-300 hover:bg-white/70 dark:hover:bg-gray-700/70 transition-colors flex items-center gap-2"
        >
          <SettingsIcon className="w-4 h-4" /> Control Modes & Settings
        </button>
      </div>
    </div>
  );
}
