import React from 'react';

interface ScoreBarProps {
  score: number;
  label?: string;
  colorClass?: string;
}

export const ScoreBar: React.FC<ScoreBarProps> = ({ score, label, colorClass = 'bg-teal-500' }) => {
  const percentage = Math.min(100, Math.max(0, score * 100));

  return (
    <div className="space-y-1 w-full">
      {label && (
        <div className="flex justify-between text-[11px] font-semibold text-slate-300">
          <span>{label}</span>
          <span className="font-mono text-teal-400">{(score).toFixed(2)}</span>
        </div>
      )}
      <div className="h-2 w-full bg-slate-950 rounded-full overflow-hidden border border-slate-800">
        <div
          className={`h-full ${colorClass} transition-all duration-500 rounded-full`}
          style={{ width: `${percentage}%` }}
        />
      </div>
    </div>
  );
};
