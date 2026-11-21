import React, { useState } from 'react';
import { speechService } from '../services/speechService';

interface StudentVoiceControlBarProps {
  isListening: boolean;
  transcript: string;
  interimTranscript: string;
  feedbackMessage: string | null;
  toggleListening: () => void;
  onSimulateCommand?: (cmd: string) => void;
}

export const StudentVoiceControlBar: React.FC<StudentVoiceControlBarProps> = ({
  isListening,
  transcript,
  interimTranscript,
  feedbackMessage,
  toggleListening,
  onSimulateCommand,
}) => {
  const [manualInput, setManualInput] = useState('');
  const [isExpanded, setIsExpanded] = useState(false);

  const handleManualSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!manualInput.trim()) return;
    if (onSimulateCommand) {
      onSimulateCommand(manualInput.trim());
    }
    setManualInput('');
  };

  return (
    <div
      className="fixed bottom-4 right-4 z-50 flex flex-col items-end pointer-events-auto"
      style={{
        // Zero layout shift on host document
        transform: 'translateZ(0)',
      }}
      role="region"
      aria-label="Student Assistive Voice Control"
    >
      {/* Expanded Voice Command Tray */}
      {isExpanded && (
        <div className="mb-2 w-80 md:w-96 bg-white dark:bg-slate-800 rounded-2xl shadow-2xl border border-indigo-200 dark:border-indigo-900 p-4 transition-all duration-200 animate-in fade-in slide-in-from-bottom-2">
          <div className="flex items-center justify-between pb-2 border-b border-slate-100 dark:border-slate-700">
            <div className="flex items-center gap-2">
              <span className="flex h-2.5 w-2.5 relative">
                {isListening && (
                  <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-emerald-400 opacity-75"></span>
                )}
                <span
                  className={`relative inline-flex rounded-full h-2.5 w-2.5 ${
                    isListening ? 'bg-emerald-500' : 'bg-slate-400'
                  }`}
                ></span>
              </span>
              <span className="font-semibold text-sm text-slate-800 dark:text-slate-100">
                Assistive Voice Engine
              </span>
            </div>
            <button
              onClick={() => setIsExpanded(false)}
              className="text-slate-400 hover:text-slate-600 dark:hover:text-slate-200 text-xs px-1.5 py-0.5 rounded"
              aria-label="Close voice panel"
            >
              ✕
            </button>
          </div>

          {/* Feedback message & transcript */}
          <div className="my-3 min-h-[44px] bg-slate-50 dark:bg-slate-900/60 rounded-xl p-2.5 text-xs">
            {feedbackMessage ? (
              <p className="text-indigo-600 dark:text-indigo-400 font-medium">
                {feedbackMessage}
              </p>
            ) : isListening ? (
              <p className="text-emerald-600 dark:text-emerald-400 animate-pulse font-medium">
                Listening... {interimTranscript || 'Speak your command'}
              </p>
            ) : (
              <p className="text-slate-500 dark:text-slate-400">
                Microphone paused. Click the mic button or press <kbd className="px-1 py-0.5 bg-slate-200 dark:bg-slate-700 rounded text-[10px]">Alt + V</kbd>.
              </p>
            )}
            {transcript && !feedbackMessage && (
              <p className="mt-1 text-slate-700 dark:text-slate-300 italic">
                "{transcript}"
              </p>
            )}
          </div>

          {/* Quick Voice Prompt Shortcuts */}
          <div className="mb-3">
            <span className="text-[11px] font-medium text-slate-500 dark:text-slate-400 block mb-1.5">
              Try saying or typing:
            </span>
            <div className="flex flex-wrap gap-1.5">
              {[
                'go to assignments',
                'start timer',
                'flip card',
                'read screen',
                'set timer 25',
              ].map((cmd) => (
                <button
                  key={cmd}
                  onClick={() => onSimulateCommand && onSimulateCommand(cmd)}
                  className="text-[11px] px-2 py-0.5 bg-indigo-50 hover:bg-indigo-100 dark:bg-indigo-950/60 dark:hover:bg-indigo-900/80 text-indigo-700 dark:text-indigo-300 rounded-lg border border-indigo-100 dark:border-indigo-800 transition-colors"
                >
                  "{cmd}"
                </button>
              ))}
            </div>
          </div>

          {/* Manual input for quiet environments or non-mic setups */}
          <form onSubmit={handleManualSubmit} className="flex gap-1.5">
            <input
              type="text"
              value={manualInput}
              onChange={(e) => setManualInput(e.target.value)}
              placeholder="Type command (e.g. go to focus)..."
              className="flex-1 text-xs px-2.5 py-1.5 rounded-lg border border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-900 text-slate-800 dark:text-slate-200 focus:outline-none focus:ring-1 focus:ring-indigo-500"
            />
            <button
              type="submit"
              className="text-xs px-3 py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white font-medium rounded-lg transition-colors"
            >
              Run
            </button>
          </form>

          {/* Stop Audio Button */}
          <div className="mt-2.5 pt-2 border-t border-slate-100 dark:border-slate-700 flex justify-between items-center text-[11px] text-slate-500">
            <span>Voice navigation (Student Only)</span>
            <button
              onClick={() => speechService.stopSpeech()}
              className="hover:text-red-500 transition-colors text-[11px] underline"
            >
              Stop Audio
            </button>
          </div>
        </div>
      )}

      {/* Floating Trigger Pill */}
      <div className="flex items-center gap-2 bg-white dark:bg-slate-800 border border-indigo-200 dark:border-indigo-900 shadow-xl rounded-full p-1.5 pl-3">
        {feedbackMessage && !isExpanded && (
          <span className="text-xs font-medium text-indigo-600 dark:text-indigo-400 max-w-[200px] truncate">
            {feedbackMessage}
          </span>
        )}
        <button
          onClick={toggleListening}
          className={`flex items-center gap-1.5 px-3 py-2 rounded-full font-medium text-xs transition-all ${
            isListening
              ? 'bg-red-500 hover:bg-red-600 text-white shadow-md animate-pulse'
              : 'bg-indigo-600 hover:bg-indigo-700 text-white shadow-sm'
          }`}
          title="Toggle Student Voice Control (Alt + V)"
          aria-label={isListening ? 'Stop listening' : 'Start voice commands (Alt + V)'}
        >
          <span className="text-sm">{isListening ? '🛑' : '🎙️'}</span>
          <span>{isListening ? 'Listening...' : 'Voice Control (Alt+V)'}</span>
        </button>
        <button
          onClick={() => setIsExpanded(!isExpanded)}
          className="p-1.5 rounded-full hover:bg-slate-100 dark:hover:bg-slate-700 text-slate-600 dark:text-slate-300 text-xs"
          title="Toggle Voice Commands Panel"
          aria-label="Expand voice command options"
        >
          {isExpanded ? '▼' : '▲'}
        </button>
      </div>
    </div>
  );
};
