import React from 'react';
import { NavLink } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import { LayoutDashboard, ListTodo, Users, BarChart3, Database, UserCheck } from 'lucide-react';

export const Sidebar: React.FC = () => {
  const { user } = useAuth();

  const links = [
    { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard, roles: ['ADMIN', 'TEAM_LEAD', 'DEVELOPER'] },
    { to: '/issues', label: 'Issue Queue', icon: ListTodo, roles: ['ADMIN', 'TEAM_LEAD', 'DEVELOPER'] },
    { to: '/github/realtime', label: 'Real-Time GitHub Issues', icon: ListTodo, roles: ['ADMIN', 'TEAM_LEAD', 'DEVELOPER'] },
    { to: '/github/repositories', label: 'Connected Repositories', icon: Database, roles: ['ADMIN', 'TEAM_LEAD'] },
    { to: '/team', label: 'Team Workload', icon: Users, roles: ['ADMIN', 'TEAM_LEAD'] },
    { to: '/developer/me', label: 'My Workload & Skills', icon: UserCheck, roles: ['DEVELOPER'] },
    { to: '/evaluation', label: 'Research Evaluation', icon: BarChart3, roles: ['ADMIN', 'TEAM_LEAD'] },
    { to: '/import', label: 'Dataset Ingestion', icon: Database, roles: ['ADMIN'] },
  ];

  const visibleLinks = links.filter((link) => user && link.roles.includes(user.role));

  return (
    <aside className="w-64 bg-slate-900 border-r border-slate-800 flex flex-col justify-between p-4 sticky top-16 h-[calc(100vh-4rem)]">
      <div className="space-y-1">
        <div className="px-3 py-2 text-[10px] font-bold uppercase tracking-wider text-slate-500">Navigation</div>
        {visibleLinks.map((link) => {
          const Icon = link.icon;
          return (
            <NavLink
              key={link.to}
              to={link.to}
              className={({ isActive }) =>
                `flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-all ${
                  isActive
                    ? 'bg-teal-500/10 text-teal-400 border border-teal-500/30 font-semibold'
                    : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/60'
                }`
              }
            >
              <Icon className="w-4 h-4" />
              <span>{link.label}</span>
            </NavLink>
          );
        })}
      </div>

      <div className="bg-slate-950/80 border border-slate-800/80 rounded-xl p-3 text-xs text-slate-400 space-y-1">
        <div className="text-slate-300 font-semibold flex items-center justify-between">
          <span>Active Strategy</span>
          <span className="text-[10px] bg-teal-500/20 text-teal-300 px-1.5 py-0.5 rounded font-mono">λ = 0.3</span>
        </div>
        <p className="text-[11px] text-slate-500">Workload-Aware Developer Ranking</p>
      </div>
    </aside>
  );
};
