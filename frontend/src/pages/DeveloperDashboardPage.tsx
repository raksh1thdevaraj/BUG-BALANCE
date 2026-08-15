import React, { useState, useEffect } from 'react';
import { useAuth } from '../auth/AuthContext';
import { triageApi } from '../api/triageApi';
import { WorkloadSummary } from '../types';
import { UserCheck, CheckCircle2, AlertCircle, Save, Sparkles, RefreshCw, Tag } from 'lucide-react';

export const DeveloperDashboardPage: React.FC = () => {
  const { user } = useAuth();
  const [workload, setWorkload] = useState<WorkloadSummary | null>(null);
  const [skills, setSkills] = useState<string>('Java, Spring Boot, React, SQL');
  const [saving, setSaving] = useState(false);
  const [saveMsg, setSaveMsg] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (user && user.developerId) {
      fetchWorkload(user.developerId);
    }
  }, [user]);

  const fetchWorkload = async (devId: number) => {
    setLoading(true);
    try {
      const data = await triageApi.getDeveloperWorkload(devId);
      setWorkload(data);
    } catch (err) {
      console.error('Failed to load developer workload', err);
    } finally {
      setLoading(false);
    }
  };

  const handleSaveSkills = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user || !user.developerId) return;

    setSaving(true);
    setSaveMsg(null);
    try {
      await triageApi.updateDeveloperSkills(user.developerId, skills);
      setSaveMsg('Self-declared skills updated successfully!');
    } catch (err: any) {
      alert('Failed to update skills');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="space-y-6 max-w-4xl mx-auto">
      <div>
        <h1 className="text-2xl font-bold text-slate-100 tracking-tight">Developer Dashboard</h1>
        <p className="text-sm text-slate-400">View your active workload, normalized capacity score, and manage self-declared skills.</p>
      </div>

      {/* Metric Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <div className="bg-slate-900 border border-slate-800 rounded-2xl p-5 space-y-2">
          <div className="text-xs text-slate-400 font-medium">My Open Issue Load</div>
          <div className="text-3xl font-bold font-mono text-teal-400">{workload?.openIssueCount ?? 0}</div>
          <div className="text-[11px] text-slate-400">Active assigned issues</div>
        </div>

        <div className="bg-slate-900 border border-slate-800 rounded-2xl p-5 space-y-2">
          <div className="text-xs text-slate-400 font-medium">Team Average Load</div>
          <div className="text-3xl font-bold font-mono text-slate-100">{workload?.teamAverage.toFixed(1) ?? '0.0'}</div>
          <div className="text-[11px] text-slate-400">Average across active team</div>
        </div>

        <div className="bg-slate-900 border border-slate-800 rounded-2xl p-5 space-y-2">
          <div className="text-xs text-slate-400 font-medium">Workload State</div>
          <div className="text-lg font-bold text-slate-100">
            {workload?.isOverloaded ? (
              <span className="text-amber-400 flex items-center gap-1">
                <AlertCircle className="w-4 h-4" /> Overloaded
              </span>
            ) : (
              <span className="text-emerald-400 flex items-center gap-1">
                <CheckCircle2 className="w-4 h-4" /> Capacity Available
              </span>
            )}
          </div>
          <div className="text-[11px] text-slate-400">
            Normalized: <span className="font-mono text-teal-400">{workload?.normalizedWorkload.toFixed(2) ?? '0.00'}</span>
          </div>
        </div>
      </div>

      {/* Self-Declared Skills Editor (Cold-Start Fallback) */}
      <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 shadow-xl space-y-4">
        <div className="flex items-center justify-between border-b border-slate-800 pb-3">
          <div className="flex items-center gap-2">
            <Sparkles className="w-5 h-5 text-teal-400" />
            <h2 className="text-base font-bold text-slate-100">Self-Declared Skills (Cold-Start Management)</h2>
          </div>
          <span className="text-[10px] bg-teal-500/20 text-teal-300 px-2 py-0.5 rounded border border-teal-500/30 font-semibold">
            Fallback Expertise Signal
          </span>
        </div>

        {saveMsg && (
          <div className="p-3 bg-emerald-500/10 border border-emerald-500/30 rounded-xl text-emerald-300 text-xs flex items-center gap-2">
            <CheckCircle2 className="w-4 h-4 text-emerald-400" />
            <span>{saveMsg}</span>
          </div>
        )}

        <form onSubmit={handleSaveSkills} className="space-y-4">
          <div className="space-y-1">
            <label className="text-xs font-semibold text-slate-300">Declared Technologies & Domain Expertise</label>
            <input
              type="text"
              value={skills}
              onChange={(e) => setSkills(e.target.value)}
              placeholder="e.g. Java, Spring Boot, React, SQL, Security, PostgreSQL"
              className="w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2.5 text-xs text-slate-100 focus:outline-none focus:border-teal-500/60 font-mono"
            />
            <p className="text-[11px] text-slate-500">
              When you have zero or few historical fixes in a component, the triage algorithm uses your declared skills as a cold-start candidate signal.
            </p>
          </div>

          <button
            type="submit"
            disabled={saving}
            className="px-4 py-2 bg-teal-600 hover:bg-teal-500 text-white font-medium text-xs rounded-xl transition-all flex items-center gap-1.5 shadow-md shadow-teal-900/20 disabled:opacity-50"
          >
            <Save className="w-3.5 h-3.5" />
            <span>{saving ? 'Saving...' : 'Update Skills Profile'}</span>
          </button>
        </form>
      </div>
    </div>
  );
};
