import React, { useState, useEffect } from 'react';
import { triageApi } from '../api/triageApi';
import { RankedCandidate, Issue } from '../types';
import { ScoreBar } from './ScoreBar';
import { Sparkles, CheckCircle2, UserCheck, AlertTriangle, Info, ChevronDown, Sliders } from 'lucide-react';

interface RecommendationCardProps {
  issue: Issue;
  onAssignmentComplete?: () => void;
}

export const RecommendationCard: React.FC<RecommendationCardProps> = ({ issue, onAssignmentComplete }) => {
  const [candidates, setCandidates] = useState<RankedCandidate[]>([]);
  const [strategy, setStrategy] = useState<string>('WORKLOAD_AWARE');
  const [lambda, setLambda] = useState<number>(0.3);
  const [loading, setLoading] = useState(true);
  const [assigningId, setAssigningId] = useState<number | null>(null);
  const [successMsg, setSuccessMsg] = useState<string | null>(null);
  const [showOverrideMenu, setShowOverrideMenu] = useState(false);

  useEffect(() => {
    fetchSuggestions();
  }, [issue.id, strategy, lambda]);

  const fetchSuggestions = async () => {
    setLoading(true);
    try {
      const data = await triageApi.getSuggestions(issue.id, strategy, lambda, 5);
      setCandidates(data);
    } catch (err) {
      console.error('Failed to fetch recommendations', err);
    } finally {
      setLoading(false);
    }
  };

  const handleAssign = async (candidate: RankedCandidate, isTop: boolean) => {
    setAssigningId(candidate.developerId);
    setSuccessMsg(null);
    try {
      await triageApi.assignIssue(issue.id, candidate.developerId, isTop);
      setSuccessMsg(`Issue successfully assigned to ${candidate.displayName}!`);
      if (onAssignmentComplete) {
        onAssignmentComplete();
      }
    } catch (err: any) {
      alert(err.response?.data?.message || 'Assignment failed');
    } finally {
      setAssigningId(null);
    }
  };

  return (
    <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-6 shadow-xl relative overflow-hidden">
      {/* Header & Controls */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-slate-800 pb-4">
        <div className="flex items-center gap-2">
          <div className="w-8 h-8 rounded-lg bg-teal-500/20 text-teal-400 flex items-center justify-center border border-teal-500/30">
            <Sparkles className="w-4 h-4" />
          </div>
          <div>
            <h2 className="text-base font-bold text-slate-100 tracking-tight">Workload-Aware Developer Recommendations</h2>
            <p className="text-xs text-slate-400">Algorithmic recommendation combining expertise and team load penalty.</p>
          </div>
        </div>

        {/* Strategy Controls */}
        <div className="flex items-center gap-3 bg-slate-950 p-1.5 rounded-xl border border-slate-800 text-xs">
          <div className="flex items-center gap-1 text-slate-400 font-medium px-2">
            <Sliders className="w-3.5 h-3.5 text-teal-400" />
            <span>Strategy:</span>
          </div>

          <select
            value={strategy}
            onChange={(e) => setStrategy(e.target.value)}
            className="bg-slate-900 border border-slate-700 text-slate-200 rounded-lg px-2.5 py-1 text-xs focus:outline-none focus:border-teal-500"
          >
            <option value="WORKLOAD_AWARE">Workload-Aware (λ={lambda})</option>
            <option value="ACCURACY_ONLY">Expertise-Only (λ=0)</option>
            <option value="RANDOM">Random Baseline</option>
          </select>

          {strategy === 'WORKLOAD_AWARE' && (
            <div className="flex items-center gap-1.5 px-2 border-l border-slate-800">
              <span className="text-slate-400">λ:</span>
              <input
                type="range"
                min="0.0"
                max="1.0"
                step="0.1"
                value={lambda}
                onChange={(e) => setLambda(parseFloat(e.target.value))}
                className="w-16 accent-teal-400 cursor-pointer"
              />
              <span className="font-mono text-teal-400 font-bold w-6">{lambda}</span>
            </div>
          )}
        </div>
      </div>

      {successMsg && (
        <div className="p-3 bg-emerald-500/10 border border-emerald-500/30 rounded-xl text-emerald-300 text-xs flex items-center gap-2">
          <CheckCircle2 className="w-4 h-4 text-emerald-400" />
          <span>{successMsg}</span>
        </div>
      )}

      {/* Candidate List */}
      {loading ? (
        <div className="py-12 text-center text-slate-500 text-xs flex justify-center items-center gap-2">
          <Sparkles className="w-4 h-4 animate-spin text-teal-400" />
          <span>Computing developer candidate rankings...</span>
        </div>
      ) : candidates.length === 0 ? (
        <div className="p-8 text-center bg-slate-950/60 border border-slate-800 rounded-xl text-xs text-slate-400">
          No eligible developer candidates found for this component.
        </div>
      ) : (
        <div className="space-y-4">
          {candidates.map((cand, idx) => {
            const isTop = idx === 0;
            return (
              <div
                key={cand.developerId}
                className={`p-5 rounded-2xl border transition-all space-y-3 ${
                  isTop
                    ? 'bg-slate-950/80 border-teal-500/50 shadow-lg shadow-teal-950/20'
                    : 'bg-slate-950/40 border-slate-800/80 hover:border-slate-700'
                }`}
              >
                <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
                  <div className="flex items-center gap-3">
                    <span
                      className={`w-7 h-7 rounded-lg flex items-center justify-center font-bold text-xs font-mono ${
                        isTop
                          ? 'bg-teal-500 text-slate-950 shadow-md shadow-teal-500/30'
                          : 'bg-slate-800 text-slate-400 border border-slate-700'
                      }`}
                    >
                      #{cand.rank}
                    </span>

                    <div>
                      <div className="flex items-center gap-2">
                        <span className="font-bold text-sm text-slate-100">{cand.displayName}</span>
                        {isTop && (
                          <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-teal-500/10 text-teal-300 border border-teal-500/30">
                            Top Recommendation
                          </span>
                        )}
                        {cand.isBroadMatch && (
                          <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-amber-500/10 text-amber-300 border border-amber-500/30">
                            Broad Match
                          </span>
                        )}
                      </div>

                      {/* Sub-Score Badges */}
                      <div className="flex flex-wrap items-center gap-2 mt-1.5 text-[11px]">
                        <span className="text-slate-400 bg-slate-900 px-2.5 py-0.5 rounded border border-slate-800">
                          Expertise: <strong className="text-teal-400 font-mono">{cand.expertiseScore.toFixed(2)}</strong>
                        </span>
                        {cand.similarityScore !== undefined && (
                          <span className="text-slate-400 bg-slate-900 px-2.5 py-0.5 rounded border border-slate-800">
                            Similarity: <strong className="text-indigo-400 font-mono">{cand.similarityScore.toFixed(2)}</strong>
                          </span>
                        )}
                        {cand.componentMatchScore !== undefined && (
                          <span className="text-slate-400 bg-slate-900 px-2.5 py-0.5 rounded border border-slate-800">
                            Component: <strong className="text-purple-400 font-mono">{cand.componentMatchScore.toFixed(2)}</strong>
                          </span>
                        )}
                        {cand.workloadPenalty !== undefined && cand.workloadPenalty > 0 && (
                          <span className="text-slate-400 bg-slate-900 px-2.5 py-0.5 rounded border border-slate-800">
                            Penalty: <strong className="text-rose-400 font-mono">-{cand.workloadPenalty.toFixed(2)}</strong>
                          </span>
                        )}
                      </div>
                    </div>
                  </div>

                  {/* Score & Assign Button */}
                  <div className="flex items-center gap-4 self-end sm:self-auto">
                    <div className="text-right">
                      <div className="text-[10px] font-semibold text-slate-400 uppercase tracking-wider">Final Score</div>
                      <div className="text-lg font-bold font-mono text-teal-400">{cand.finalScore.toFixed(2)}</div>
                    </div>

                    <button
                      onClick={() => handleAssign(cand, isTop)}
                      disabled={assigningId === cand.developerId || issue.status === 'ASSIGNED'}
                      className={`px-4 py-2 rounded-xl text-xs font-semibold transition-all flex items-center gap-1.5 ${
                        isTop
                          ? 'bg-teal-600 hover:bg-teal-500 text-white shadow-lg shadow-teal-900/30'
                          : 'bg-slate-800 hover:bg-slate-700 text-slate-200 border border-slate-700'
                      } disabled:opacity-50`}
                    >
                      <UserCheck className="w-3.5 h-3.5" />
                      <span>{assigningId === cand.developerId ? 'Assigning...' : isTop ? 'Accept Top Suggestion' : 'Override & Assign'}</span>
                    </button>
                  </div>
                </div>

                {/* Score Bar */}
                <ScoreBar score={cand.finalScore} colorClass={isTop ? 'bg-teal-500' : 'bg-slate-600'} />

                {/* Explanation Bullets */}
                <div className="bg-slate-900/60 p-3 rounded-xl border border-slate-800/80 text-xs space-y-2">
                  <div className="text-[11px] font-semibold text-slate-400 uppercase tracking-wider flex items-center gap-1">
                    <Info className="w-3 h-3 text-teal-400" />
                    <span>Recommendation Rationale</span>
                  </div>
                  <ul className="list-disc list-inside text-slate-300 space-y-0.5 pl-1">
                    {cand.explanationBullets.map((bullet, bIdx) => (
                      <li key={bIdx} className="leading-relaxed">{bullet}</li>
                    ))}
                  </ul>

                  {cand.topHistoricalFixes && cand.topHistoricalFixes.length > 0 && (
                    <div className="pt-2 border-t border-slate-800/60 space-y-1">
                      <div className="text-[10px] font-semibold text-slate-400 uppercase tracking-wider">Top Matching Historical Fixes:</div>
                      <div className="flex flex-wrap gap-1.5">
                        {cand.topHistoricalFixes.map((fix, fIdx) => (
                          <span key={fIdx} className="px-2 py-0.5 bg-slate-950 text-slate-300 rounded text-[11px] border border-slate-800">
                            {fix}
                          </span>
                        ))}
                      </div>
                    </div>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
};
