import { useState } from 'react';
import { ArrowLeft, Clock, Play, Trash2, CheckCircle } from 'lucide-react';

type Lang = 'en' | 'hi';

const t = {
  en: {
    title: 'Task History',
    back: 'Back',
    empty: 'No tasks yet',
    emptyDesc: 'Start a task from the home screen to see it here.',
    rerun: 'Re-run',
    delete: 'Delete',
    statusDone: 'Completed',
    statusFailed: 'Failed',
    statusRunning: 'Running',
  },
  hi: {
    title: 'कार्य इतिहास',
    back: 'वापस',
    empty: 'अभी कोई कार्य नहीं',
    emptyDesc: 'होम स्क्रीन से कोई कार्य शुरू करें ताकि यहाँ दिखाई दे।',
    rerun: 'फिर से चलाएँ',
    delete: 'हटाएँ',
    statusDone: 'पूर्ण',
    statusFailed: 'विफल',
    statusRunning: 'चल रहा है',
  },
};

interface Task {
  id: string;
  goal: string;
  status: 'done' | 'failed' | 'running';
  createdAt: string;
}

interface Props {
  onBackClick: () => void;
  onRunTask: () => void;
}

const MOCK_TASKS: Task[] = [
  { id: '1', goal: 'Order pizza on Zomato', status: 'done', createdAt: '2026-12-18 14:30' },
  { id: '2', goal: 'Book Uber to airport', status: 'done', createdAt: '2026-12-18 10:15' },
  { id: '3', goal: 'Fill Google Form', status: 'failed', createdAt: '2026-12-17 16:45' },
];

export default function TaskHistoryScreen({ onBackClick, onRunTask }: Props) {
  const [lang, setLang] = useState<Lang>('en');
  const T = t[lang];

  return (
    <div className="max-w-lg mx-auto space-y-6">
      <div className="flex items-center gap-2 mb-2">
        <ArrowLeft className="w-5 h-5 text-gray-500" onClick={onBackClick} />
        <h1 className="text-xl font-bold text-gray-900 dark:text-white">{T.title}</h1>
      </div>

      <div className="flex items-center justify-between mb-4">
        <button
          onClick={() => setLang(lang === 'en' ? 'hi' : 'en')}
          className="text-xs font-medium text-anamol-600 dark:text-anamol-400 hover:underline"
        >
          {lang === 'en' ? 'हिन्दी' : 'English'}
        </button>
        <button
          onClick={onRunTask}
          className="flex items-center gap-2 px-4 py-2 bg-anamol-600 text-white rounded-xl text-sm font-semibold shadow-lg shadow-anamol-600/30 hover:bg-anamol-700 transition-colors"
        >
          <Play className="w-4 h-4" /> New Task
        </button>
      </div>

      <div className="space-y-3">
        {MOCK_TASKS.length === 0 ? (
          <div className="glass-panel p-8 text-center rounded-2xl border border-white/20 dark:border-gray-700/50">
            <Clock className="w-10 h-10 text-gray-400 dark:text-gray-600 mx-auto mb-3" />
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-1">{T.empty}</h3>
            <p className="text-sm text-gray-500 dark:text-gray-400">{T.emptyDesc}</p>
          </div>
        ) : (
          MOCK_TASKS.map((task) => (
            <div
              key={task.id}
              className="glass-panel p-4 rounded-2xl border border-white/20 dark:border-gray-700/50 flex items-center justify-between"
            >
              <div className="flex-1">
                <div className="flex items-center gap-2 mb-1">
                  <CheckCircle
                    className={`w-4 h-4 ${
                      task.status === 'done' ? 'text-green-500' : task.status === 'failed' ? 'text-red-500' : 'text-yellow-500'
                    }`}
                  />
                  <span className={`text-xs font-semibold uppercase tracking-wider ${
                    task.status === 'done' ? 'text-green-600 dark:text-green-400' :
                    task.status === 'failed' ? 'text-red-600 dark:text-red-400' :
                    'text-yellow-600 dark:text-yellow-400'
                  }`}>
                    {task.status === 'done' ? T.statusDone : task.status === 'failed' ? T.statusFailed : T.statusRunning}
                  </span>
                </div>
                <p className="text-sm font-medium text-gray-900 dark:text-white">{task.goal}</p>
                <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">{task.createdAt}</p>
              </div>
              <div className="flex items-center gap-2">
                <button
                  onClick={() => onRunTask()}
                  className="p-2 text-anamol-600 dark:text-anamol-400 hover:bg-anamol-50 dark:hover:bg-anamol-900/20 rounded-lg transition-colors"
                  title={T.rerun}
                >
                  <Play className="w-4 h-4" />
                </button>
                <button
                  onClick={() => {}}
                  className="p-2 text-gray-400 hover:text-red-500 dark:hover:text-red-400 hover:bg-red-50 dark:hover:bg-red-900/20 rounded-lg transition-colors"
                  title={T.delete}
                >
                  <Trash2 className="w-4 h-4" />
                </button>
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
}
