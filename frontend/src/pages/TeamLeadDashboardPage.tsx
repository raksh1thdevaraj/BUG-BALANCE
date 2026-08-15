import React, { useState, useEffect } from 'react';
import { triageApi } from '../api/triageApi';
import { WorkloadSummary } from '../types';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, ReferenceLine, Cell } from 'recharts';
import { Users, AlertTriangle, CheckCircle2, RefreshCw, BarChart2, ShieldAlert } from 'lucide-react';

export const TeamLeadDashboardPage: React.FC = () => {
  const [workloads, setWorkloads] = useState<WorkloadSummary[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchTeamWorkload();
  }, []);

  const fetchTeamWorkload = async () => {
    setLoading(true);
    try {
      const data = await triageApi.getTeamWorkload();
      setWorkloads(data);
    } catch (err) {
      console.error('Failed to load team workload', err);
    } finally {
      setLoading(false);
    }
  };

  const teamAverage = workloads.length > 0 ? workloads[0].teamAverage : 0;
  const overloadedDevs = workloads.filter((w) => w.isOverloaded);

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-100 tracking-tight">Team Workload Dashboard</h1>
          <p className="text-sm text-slate-400">Monitor active developer open-issue capacity and workload balance metrics.</p>
        </div>
        <button
          onClick={fetchTeamWorkload}
          className="inline-flex items-center gap-2 px-3 py-2 bg-slate-900 hover:bg-slate-800 border border-slate-800 text-slate-300 rounded-xl text-xs font-medium transition-colors self-start sm:self-auto"
        >
          <RefreshCw className="w-3.5 h-3.5" />
          <span>Refresh</span>
        </button>
      </div>

      {/* Overloaded Alert Banner */}
      {overloadedDevs.length > 0 && (
        <div className="p-4 bg-amber-500/10 border border-amber-500/30 rounded-2xl text-amber-300 text-xs flex items-center justify-between gap-3 shadow-lg">
          <div className="flex items-center gap-3">
            <ShieldAlert className="w-5 h-5 shrink-0 text-amber-400" />
            <div>
              <div className="font-bold text-sm">Workload Imbalance Warning</div>
              <div>
                {overloadedDevs.length} developer(s) operate 30%+ above team average load:{' '}
                <strong className="text-amber-200">{overloadedDevs.map((d) => d.displayName).join(', ')}</strong>.
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Chart Section */}
      <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-4 shadow-xl">
        <div className="flex items-center justify-between border-b border-slate-800 pb-3">
          <div className="flex items-center gap-2">
            <BarChart2 className="w-5 h-5 text-teal-400" />
            <h2 className="text-base font-bold text-slate-100">Developer Workload Distribution</h2>
          </div>
          <div className="text-xs text-slate-400 font-medium">
            Team Average Load: <span className="font-mono text-teal-400 font-bold">{teamAverage.toFixed(1)} issues</span>
          </div>
        </div>

        {loading ? (
          <div className="h-64 flex items-center justify-center text-xs text-slate-500 gap-2">
            <RefreshCw className="w-4 h-4 animate-spin text-teal-400" />
            <span>Loading workload distribution chart...</span>
          </div>
        ) : workloads.length === 0 ? (
          <div className="h-64 flex items-center justify-center text-xs text-slate-500">
            No developer workload data available.
          </div>
        ) : (
          <div className="h-72 w-full pt-4">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={workloads} margin={{ top: 20, right: 30, left: 0, bottom: 20 }}>
                <XAxis dataKey="displayName" stroke="#64748b" fontSize={11} tickLine={false} />
                <YAxis stroke="#64748b" fontSize={11} tickLine={false} allowDecimals={false} />
                <Tooltip
                  contentStyle={{ backgroundColor: '#0f172a', borderColor: '#334155', borderRadius: '12px', fontSize: '12px', color: '#f8fafc' }}
                  cursor={{ fill: '#1e293b' }}
                />
                <ReferenceLine y={teamAverage} stroke="#14b8a6" strokeDasharray="4 4" label={{ value: `Team Avg (${teamAverage.toFixed(1)})`, fill: '#14b8a6', fontSize: 11, position: 'top' }} />
                <Bar dataKey="openIssueCount" radius={[6, 6, 0, 0]}>
                  {workloads.map((entry, index) => (
                    <Cell key={`cell-${index}`} fill={entry.isOverloaded ? '#f59e0b' : '#14b8a6'} />
                  ))}
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          </div>
        )}
      </div>

      {/* Developer Capacity Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        {workloads.map((dev) => (
          <div
            key={dev.developerId}
            className={`p-5 rounded-2xl border space-y-3 ${
              dev.isOverloaded
                ? 'bg-slate-900 border-amber-500/40 shadow-lg shadow-amber-950/20'
                : 'bg-slate-900 border-slate-800'
            }`}
          >
            <div className="flex items-center justify-between">
              <span className="font-bold text-sm text-slate-100">{dev.displayName}</span>
              {dev.isOverloaded ? (
                <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-amber-500/10 text-amber-300 border border-amber-500/30">
                  Overloaded
                </span>
              ) : (
                <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-emerald-500/10 text-emerald-300 border border-emerald-500/30">
                  Balanced
                </span>
              )}
            </div>

            <div className="flex items-baseline justify-between pt-2">
              <span className="text-xs text-slate-400">Open Issues</span>
              <span className="text-2xl font-bold font-mono text-slate-100">{dev.openIssueCount}</span>
            </div>

            <div className="text-[11px] text-slate-400 flex justify-between border-t border-slate-800/80 pt-2">
              <span>Normalized Penalty:</span>
              <span className={`font-mono font-bold ${dev.normalizedWorkload > 0 ? 'text-amber-400' : 'text-emerald-400'}`}>
                {dev.normalizedWorkload > 0 ? `+${dev.normalizedWorkload.toFixed(2)}` : dev.normalizedWorkload.toFixed(2)}
              </span>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};
