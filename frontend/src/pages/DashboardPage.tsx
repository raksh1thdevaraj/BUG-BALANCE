import React from 'react';
import { useAuth } from '../auth/AuthContext';
import { Bug, Users, BarChart3, ArrowUpRight, CheckCircle2, Clock, AlertTriangle } from 'lucide-react';
import { Link } from 'react-router-dom';

export const DashboardPage: React.FC = () => {
  const { user } = useAuth();

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-100 tracking-tight">Overview Dashboard</h1>
          <p className="text-sm text-slate-400">Welcome back, {user?.name}. Here is the current triage & workload status.</p>
        </div>
        <div className="text-xs font-mono bg-slate-900 border border-slate-800 px-3 py-1.5 rounded-lg text-slate-400">
          Role: <span className="text-teal-400 font-semibold">{user?.role}</span>
        </div>
      </div>

      {/* Metric Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div className="bg-slate-900 border border-slate-800 rounded-xl p-5 space-y-2">
          <div className="flex items-center justify-between text-slate-400 text-xs font-medium">
            <span>Unassigned Issues</span>
            <Bug className="w-4 h-4 text-amber-400" />
          </div>
          <div className="text-2xl font-bold text-slate-100">3</div>
          <div className="text-[11px] text-amber-400 flex items-center gap-1">
            <Clock className="w-3 h-3" />
            <span>Needing triage decision</span>
          </div>
        </div>

        <div className="bg-slate-900 border border-slate-800 rounded-xl p-5 space-y-2">
          <div className="flex items-center justify-between text-slate-400 text-xs font-medium">
            <span>Active Developers</span>
            <Users className="w-4 h-4 text-teal-400" />
          </div>
          <div className="text-2xl font-bold text-slate-100">4</div>
          <div className="text-[11px] text-teal-400 flex items-center gap-1">
            <CheckCircle2 className="w-3 h-3" />
            <span>All profiles operational</span>
          </div>
        </div>

        <div className="bg-slate-900 border border-slate-800 rounded-xl p-5 space-y-2">
          <div className="flex items-center justify-between text-slate-400 text-xs font-medium">
            <span>Active Strategy</span>
            <BarChart3 className="w-4 h-4 text-blue-400" />
          </div>
          <div className="text-lg font-bold text-slate-100">Workload-Aware</div>
          <div className="text-[11px] text-slate-400">
            Penalty factor <span className="font-mono text-teal-400 font-semibold">λ = 0.3</span>
          </div>
        </div>

        <div className="bg-slate-900 border border-slate-800 rounded-xl p-5 space-y-2">
          <div className="flex items-center justify-between text-slate-400 text-xs font-medium">
            <span>Historical Dataset</span>
            <CheckCircle2 className="w-4 h-4 text-emerald-400" />
          </div>
          <div className="text-2xl font-bold text-slate-100">8 Issues</div>
          <div className="text-[11px] text-emerald-400">
            Initial seed data loaded
          </div>
        </div>
      </div>

      {/* Role Action Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="text-base font-bold text-slate-100">Quick Actions</h2>
            <Bug className="w-5 h-5 text-slate-500" />
          </div>
          <p className="text-xs text-slate-400">Navigate directly to primary workflow tasks based on your permission level.</p>
          <div className="space-y-2">
            <Link
              to="/issues"
              className="flex items-center justify-between p-3 rounded-xl bg-slate-950/60 hover:bg-slate-800/80 border border-slate-800/80 text-sm text-slate-200 font-medium transition-all group"
            >
              <span>Browse Issue Queue</span>
              <ArrowUpRight className="w-4 h-4 text-slate-500 group-hover:text-teal-400 transition-colors" />
            </Link>
            {(user?.role === 'ADMIN' || user?.role === 'TEAM_LEAD') && (
              <Link
                to="/evaluation"
                className="flex items-center justify-between p-3 rounded-xl bg-slate-950/60 hover:bg-slate-800/80 border border-slate-800/80 text-sm text-slate-200 font-medium transition-all group"
              >
                <span>View Research Evaluation & λ-Sweep</span>
                <ArrowUpRight className="w-4 h-4 text-slate-500 group-hover:text-teal-400 transition-colors" />
              </Link>
            )}
          </div>
        </div>

        <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="text-base font-bold text-slate-100">System Status</h2>
            <AlertTriangle className="w-5 h-5 text-amber-400" />
          </div>
          <div className="space-y-2 text-xs">
            <div className="flex items-center justify-between p-2.5 rounded-lg bg-slate-950/50 border border-slate-800">
              <span className="text-slate-400">Backend Status</span>
              <span className="text-emerald-400 font-semibold">Online (Spring Boot 3.2)</span>
            </div>
            <div className="flex items-center justify-between p-2.5 rounded-lg bg-slate-950/50 border border-slate-800">
              <span className="text-slate-400">Database Connection</span>
              <span className="text-emerald-400 font-semibold">Connected (PostgreSQL 15)</span>
            </div>
            <div className="flex items-center justify-between p-2.5 rounded-lg bg-slate-950/50 border border-slate-800">
              <span className="text-slate-400">Evaluation Engine</span>
              <span className="text-teal-400 font-semibold">Ready for batch runs</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
