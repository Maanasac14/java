/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import { useState } from 'react';

const DB_SOLUTIONS: Record<string, string> = {
  nullreferenceexception:
    'DB Solution: NullReferenceException - Fix: Use new keyword, check if (obj != null)',
  nullpointerexception:
    'DB Solution: NullReferenceException - Fix: Use new keyword, check if (obj != null)',
  nullreference:
    'DB Solution: NullReferenceException - Fix: Use new keyword, check if (obj != null)',
  arrayindexoutofboundsexception:
    'DB Solution: OutOfBounds - Fix: check i < array.length',
  outofbounds:
    'DB Solution: OutOfBounds - Fix: check i < array.length',
};

export default function App() {
  const [errorText, setErrorText] = useState('Paste Your Error Here');
  const [solutionText, setSolutionText] = useState('Solution Will Show Here');
  const [isLoading, setIsLoading] = useState(false);

  const handleFindSolution = async () => {
    const raw = errorText.trim();
    if (!raw || raw === 'Paste Your Error Here') {
      setSolutionText('Please paste a Java error first.');
      return;
    }

    const input = raw.toLowerCase();
    for (const key of Object.keys(DB_SOLUTIONS)) {
      if (input.includes(key)) {
        setSolutionText(DB_SOLUTIONS[key]);
        return;
      }
    }

    // NOT IN DB - CALL REAL GEMINI VIA SERVER API
    setIsLoading(true);
    setSolutionText('Calling Gemini AI...');
    try {
      const res = await fetch('/api/ai-solution', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ error: raw }),
      });
      const data = await res.json();
      if (!res.ok) {
        setSolutionText(
          `AI Error: ${data.error || 'Unable to reach Gemini AI.'}`
        );
        return;
      }
      setSolutionText(`AI Solution (Gemini):\n${data.solution}`);
    } catch {
      setSolutionText('Offline Mode: Unable to reach Gemini AI right now.');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <main className="min-h-screen w-full flex items-center justify-center bg-[#d4d4d4] p-4 select-none">
      {/* Java Swing JFrame: 560x460, FlowLayout, default Swing gray */}
      <div
        role="application"
        aria-label="JavaFixer"
        className="w-[560px] h-[460px] max-w-full bg-[#eeeeee] border border-[#7a7a7a] shadow-[0_6px_20px_rgba(0,0,0,0.22)] flex flex-col overflow-hidden"
      >
        {/* Default Swing Neutral Gray Title Bar (no _ □ X icons) */}
        <div className="h-[28px] shrink-0 bg-gradient-to-b from-[#ececec] to-[#d6d6d6] border-b border-[#9e9e9e] px-2.5 flex items-center">
          <span className="text-[12px] font-normal text-[#222222] tracking-normal">
            JavaFixer
          </span>
        </div>

        {/* JFrame Content Pane: FlowLayout centered, default Swing gray (#EEEEEE) */}
        <div className="flex-1 bg-[#eeeeee] px-3 py-2 flex flex-col items-center justify-start gap-2">
          {/* Top JTextArea (9, 44) inside JScrollPane */}
          <div className="w-[504px] max-w-full border border-[#7a7a7a] bg-[#ffffff] shadow-[inset_1px_1px_0_#c8c8c8]">
            <textarea
              id="in"
              aria-label="Paste Your Error Here"
              rows={9}
              cols={44}
              value={errorText}
              onFocus={(e) => {
                if (e.currentTarget.value === 'Paste Your Error Here') {
                  e.currentTarget.select();
                }
              }}
              onChange={(e) => setErrorText(e.target.value)}
              spellCheck={false}
              className="swing-scrollpane block w-full h-[176px] resize-none overflow-y-scroll bg-[#ffffff] text-[#111111] font-mono text-[13px] leading-[1.4] px-1.5 py-1 outline-none select-text"
            />
          </div>

          {/* Middle JButton "Find Solution" centered */}
          <button
            type="button"
            disabled={isLoading}
            onClick={handleFindSolution}
            className="px-4 py-[4px] bg-gradient-to-b from-[#f7f7f7] via-[#eaeaea] to-[#d6d6d6] hover:from-[#fcfcfc] hover:to-[#dedede] active:from-[#d4d4d4] active:to-[#e2e2e2] disabled:opacity-70 border border-[#7a7a7a] rounded-[2px] shadow-[inset_0_1px_0_#ffffff] active:shadow-[inset_1px_1px_2px_rgba(0,0,0,0.2)] text-[12px] font-bold text-[#222222] cursor-pointer focus:outline focus:outline-1 focus:outline-dashed focus:outline-[#555555] focus:outline-offset-[-3px]"
          >
            Find Solution
          </button>

          {/* Bottom JTextArea (9, 44) inside JScrollPane, read-only */}
          <div className="w-[504px] max-w-full border border-[#7a7a7a] bg-[#f4f4f4] shadow-[inset_1px_1px_0_#c8c8c8]">
            <textarea
              id="out"
              aria-label="Solution Will Show Here"
              rows={9}
              cols={44}
              readOnly
              value={solutionText}
              spellCheck={false}
              className="swing-scrollpane block w-full h-[176px] resize-none overflow-y-scroll bg-[#f4f4f4] text-[#111111] font-mono text-[13px] leading-[1.4] px-1.5 py-1 outline-none select-text cursor-default"
            />
          </div>
        </div>
      </div>
    </main>
  );
}
