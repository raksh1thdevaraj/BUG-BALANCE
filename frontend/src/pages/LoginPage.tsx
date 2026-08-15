import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import { authApi } from '../api/authApi';
import { DEMO_USERS } from '../config/demoConfig';
import { Bug, Lock, Mail, AlertCircle, ArrowRight } from 'lucide-react';

export const LoginPage: React.FC = () => {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const { login } = useAuth();
  const navigate = useNavigate();

  const handleLoginExecution = async (targetEmail: string, targetPass: string) => {
    setError(null);
    setLoading(true);

    try {
      const response = await authApi.login(targetEmail, targetPass);
      login(response);
      navigate('/dashboard');
    } catch (err: any) {
      if (!err.response) {
        setError('Unable to connect to the authentication server. Please make sure the backend is running.');
      } else if (err.response.status === 401) {
        setError('Invalid email or password.');
      } else {
        setError('Something went wrong while signing in. Please try again.');
      }
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    await handleLoginExecution(email, password);
  };

  const handleQuickDemoLogin = async (demoEmail: string, demoPass: string) => {
    setEmail(demoEmail);
    setPassword(demoPass);
    await handleLoginExecution(demoEmail, demoPass);
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-950 px-4 py-12 relative overflow-hidden">
      {/* Subtle Background Accent Blurs */}
      <div className="absolute top-1/4 left-1/2 -translate-x-1/2 w-96 h-96 bg-teal-500/10 blur-[120px] rounded-full pointer-events-none"></div>

      <div className="max-w-md w-full space-y-8 bg-slate-900 border border-slate-800 p-8 rounded-2xl shadow-2xl relative z-10">
        <div className="text-center space-y-2">
          <div className="inline-flex items-center justify-center w-12 h-12 rounded-xl bg-teal-500/20 border border-teal-500/30 text-teal-400 mb-2">
            <Bug className="w-6 h-6" />
          </div>
          <h1 className="text-2xl font-bold text-slate-100 tracking-tight">Sign in to BugBalance</h1>
          <p className="text-sm text-slate-400">Intelligent Bug Triage & Developer Workload Balancing Platform</p>
        </div>

        {error && (
          <div className="p-3 bg-red-500/10 border border-red-500/30 rounded-xl text-red-400 text-xs flex items-center gap-2">
            <AlertCircle className="w-4 h-4 shrink-0" />
            <span>{error}</span>
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-5">
          <div className="space-y-1 text-left">
            <label className="text-xs font-semibold text-slate-300">Email Address</label>
            <div className="relative">
              <Mail className="w-4 h-4 text-slate-500 absolute left-3 top-1/2 -translate-y-1/2" />
              <input
                type="email"
                required
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="user@bugbalance.org"
                className="w-full bg-slate-950 border border-slate-800 rounded-xl pl-9 pr-4 py-2.5 text-sm text-slate-100 placeholder-slate-600 focus:outline-none focus:border-teal-500/60 focus:ring-1 focus:ring-teal-500/60 transition-all"
              />
            </div>
          </div>

          <div className="space-y-1 text-left">
            <label className="text-xs font-semibold text-slate-300">Password</label>
            <div className="relative">
              <Lock className="w-4 h-4 text-slate-500 absolute left-3 top-1/2 -translate-y-1/2" />
              <input
                type="password"
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="••••••••"
                className="w-full bg-slate-950 border border-slate-800 rounded-xl pl-9 pr-4 py-2.5 text-sm text-slate-100 placeholder-slate-600 focus:outline-none focus:border-teal-500/60 focus:ring-1 focus:ring-teal-500/60 transition-all"
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={loading}
            className="w-full py-2.5 px-4 bg-teal-600 hover:bg-teal-500 text-white font-medium text-sm rounded-xl transition-all flex items-center justify-center gap-2 disabled:opacity-50 shadow-lg shadow-teal-900/20"
          >
            {loading ? 'Authenticating...' : 'Sign In'}
            <ArrowRight className="w-4 h-4" />
          </button>
        </form>

        {/* Quick Demo Login Credentials */}
        <div className="pt-4 border-t border-slate-800/80 text-left">
          <div className="text-[11px] font-semibold text-slate-400 uppercase tracking-wider mb-2">Quick Demo Access</div>
          <div className="grid grid-cols-3 gap-2">
            <button
              type="button"
              onClick={() => handleQuickDemoLogin(DEMO_USERS.admin.email, DEMO_USERS.admin.password)}
              disabled={loading}
              className="px-2 py-1.5 bg-slate-800/60 hover:bg-slate-800 border border-slate-700/60 rounded-lg text-xs text-purple-300 font-medium transition-colors text-center disabled:opacity-50"
            >
              Admin
            </button>
            <button
              type="button"
              onClick={() => handleQuickDemoLogin(DEMO_USERS.teamLead.email, DEMO_USERS.teamLead.password)}
              disabled={loading}
              className="px-2 py-1.5 bg-slate-800/60 hover:bg-slate-800 border border-slate-700/60 rounded-lg text-xs text-amber-300 font-medium transition-colors text-center disabled:opacity-50"
            >
              Team Lead
            </button>
            <button
              type="button"
              onClick={() => handleQuickDemoLogin(DEMO_USERS.developer.email, DEMO_USERS.developer.password)}
              disabled={loading}
              className="px-2 py-1.5 bg-slate-800/60 hover:bg-slate-800 border border-slate-700/60 rounded-lg text-xs text-teal-300 font-medium transition-colors text-center disabled:opacity-50"
            >
              Developer
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
