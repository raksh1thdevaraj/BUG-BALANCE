import React, { useState, useEffect } from 'react';
import { githubApi, GitHubRepository, WebhookStatusResponse } from '../api/githubApi';
import { Github, RefreshCw, Plus, CheckCircle2, AlertCircle, ExternalLink, Star, ShieldCheck, Trash2, Settings, Info, Activity } from 'lucide-react';

export const ConnectedReposPage: React.FC = () => {
  const [repositories, setRepositories] = useState<GitHubRepository[]>([]);
  const [repoUrl, setRepoUrl] = useState<string>('facebook/react');
  const [loading, setLoading] = useState(false);
  const [syncingId, setSyncingId] = useState<number | null>(null);
  const [actionId, setActionId] = useState<number | null>(null);
  const [successMsg, setSuccessMsg] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [webhookModal, setWebhookModal] = useState<WebhookStatusResponse | null>(null);

  useEffect(() => {
    fetchRepositories();
  }, []);

  const fetchRepositories = async () => {
    try {
      const data = await githubApi.getRepositories();
      setRepositories(data);
    } catch (err) {
      console.error('Failed to fetch repositories', err);
    }
  };

  const handleConnect = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setSuccessMsg(null);
    setError(null);

    try {
      const repo = await githubApi.connectRepository(repoUrl);
      setSuccessMsg(`Successfully connected real GitHub repository "${repo.fullName}"!`);
      setRepoUrl('');
      await fetchRepositories();
    } catch (err: any) {
      setError(err.response?.data?.message || err.message || 'Failed to connect GitHub repository. Please verify URL and repository accessibility.');
    } finally {
      setLoading(false);
    }
  };

  const handleSyncNow = async (id: number, fullName: string) => {
    setSyncingId(id);
    setSuccessMsg(null);
    setError(null);
    try {
      const res = await githubApi.syncRepository(id);
      setSuccessMsg(`Synchronization complete for ${fullName}: ${res.imported} new issues imported, ${res.updated} updated.`);
      await fetchRepositories();
    } catch (err: any) {
      setError(err.response?.data?.message || err.message || 'Repository synchronization failed.');
    } finally {
      setSyncingId(null);
    }
  };

  const handleSetupWebhook = async (id: number, fullName: string) => {
    setActionId(id);
    setSuccessMsg(null);
    setError(null);
    try {
      const res = await githubApi.setupWebhook(id);
      setSuccessMsg(res.message || `Webhook status updated for ${fullName}`);
      await fetchRepositories();
    } catch (err: any) {
      setError(err.response?.data?.message || err.message || 'Webhook setup failed.');
    } finally {
      setActionId(null);
    }
  };

  const handleViewWebhookStatus = async (id: number) => {
    setActionId(id);
    try {
      const status = await githubApi.getWebhookStatus(id);
      setWebhookModal(status);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to fetch webhook status diagnostics.');
    } finally {
      setActionId(null);
    }
  };

  const handleDisconnect = async (id: number, fullName: string) => {
    if (!window.confirm(`Are you sure you want to disconnect repository "${fullName}"?`)) return;
    setActionId(id);
    setSuccessMsg(null);
    setError(null);
    try {
      await githubApi.disconnectRepository(id);
      setSuccessMsg(`Disconnected repository "${fullName}".`);
      await fetchRepositories();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to disconnect repository.');
    } finally {
      setActionId(null);
    }
  };

  return (
    <div className="space-y-6 max-w-5xl mx-auto pb-12">
      <div>
        <h1 className="text-2xl font-bold text-slate-100 tracking-tight flex items-center gap-2">
          <Github className="w-6 h-6 text-teal-400" />
          <span>Connected GitHub Repositories</span>
        </h1>
        <p className="text-sm text-slate-400">Connect real GitHub public repositories, synchronize issues, configure webhooks, and inspect delivery telemetry.</p>
      </div>

      {/* Connect Repo Form */}
      <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 shadow-xl space-y-4">
        <h2 className="text-sm font-bold text-slate-100 flex items-center gap-2">
          <Plus className="w-4 h-4 text-teal-400" />
          <span>Connect New GitHub Repository</span>
        </h2>

        <form onSubmit={handleConnect} className="flex flex-col sm:flex-row gap-3">
          <div className="relative flex-1">
            <Github className="w-4 h-4 text-slate-500 absolute left-3.5 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              required
              value={repoUrl}
              onChange={(e) => setRepoUrl(e.target.value)}
              placeholder="owner/repository or https://github.com/owner/repository"
              className="w-full bg-slate-950 border border-slate-800 rounded-xl pl-10 pr-4 py-2.5 text-xs text-slate-100 placeholder-slate-600 focus:outline-none focus:border-teal-500/60 font-mono"
            />
          </div>

          <button
            type="submit"
            disabled={loading}
            className="px-5 py-2.5 bg-teal-600 hover:bg-teal-500 text-white font-semibold text-xs rounded-xl transition-all flex items-center justify-center gap-2 disabled:opacity-50 shadow-lg shadow-teal-900/20 shrink-0 cursor-pointer"
          >
            {loading ? <RefreshCw className="w-4 h-4 animate-spin" /> : <Github className="w-4 h-4" />}
            <span>Connect & Sync Repository</span>
          </button>
        </form>

        <p className="text-[11px] text-slate-500">
          Enter a public repository string (e.g. <code className="text-teal-300 font-mono">facebook/react</code>, <code className="text-teal-300 font-mono">pallets/flask</code>) or full URL. BugBalance will verify REST API accessibility, fetch metadata, and execute initial issue synchronization.
        </p>
      </div>

      {/* Webhook Endpoint Helper Box */}
      <div className="bg-slate-900/60 border border-teal-500/30 rounded-2xl p-5 space-y-2 text-xs">
        <h3 className="font-bold text-teal-300 flex items-center gap-2 text-xs">
          <ShieldCheck className="w-4 h-4 text-teal-400" />
          <span>Real GitHub Webhook Security & Configuration</span>
        </h3>
        <p className="text-slate-400">
          To receive real-time webhook deliveries when new issues are opened on GitHub, set up a webhook in GitHub Repository Settings (<code className="text-teal-300 bg-slate-950 px-1.5 py-0.5 rounded border border-slate-800">Settings &gt; Webhooks &gt; Add webhook</code>):
        </p>
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 pt-2 font-mono text-[11px]">
          <div className="bg-slate-950 p-2.5 rounded-xl border border-slate-800 space-y-1">
            <span className="text-slate-500 block">Payload URL:</span>
            <span className="text-teal-300 select-all font-bold">http://localhost:8080/api/github/webhook</span>
          </div>
          <div className="bg-slate-950 p-2.5 rounded-xl border border-slate-800 space-y-1">
            <span className="text-slate-500 block">Content type & Events:</span>
            <span className="text-slate-300 font-bold">application/json &bull; Issues</span>
          </div>
        </div>
      </div>

      {/* Result / Error Banners */}
      {successMsg && (
        <div className="p-4 bg-emerald-500/10 border border-emerald-500/30 rounded-2xl text-emerald-300 text-xs flex items-center gap-3">
          <CheckCircle2 className="w-5 h-5 shrink-0 text-emerald-400" />
          <span>{successMsg}</span>
        </div>
      )}

      {error && (
        <div className="p-4 bg-red-500/10 border border-red-500/30 rounded-2xl text-red-400 text-xs flex items-center gap-3">
          <AlertCircle className="w-5 h-5 shrink-0" />
          <span>{error}</span>
        </div>
      )}

      {/* Connected Repositories Grid */}
      <div className="space-y-4">
        <h2 className="text-base font-bold text-slate-100 flex items-center gap-2">
          <Github className="w-5 h-5 text-teal-400" />
          <span>Active Repositories ({repositories.length})</span>
        </h2>

        {repositories.length === 0 ? (
          <div className="p-12 text-center bg-slate-900 border border-slate-800 rounded-2xl text-xs text-slate-400">
            No GitHub repositories connected yet. Use the input box above to connect a repository.
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {repositories.map((repo) => (
              <div key={repo.id} className="bg-slate-900 border border-slate-800 rounded-2xl p-5 space-y-4 shadow-xl flex flex-col justify-between">
                <div className="space-y-2">
                  <div className="flex items-start justify-between gap-3">
                    <div>
                      <div className="flex items-center gap-2">
                        <h3 className="font-bold text-sm text-slate-100">{repo.fullName}</h3>
                        <a
                          href={repo.url}
                          target="_blank"
                          rel="noreferrer"
                          className="text-slate-400 hover:text-teal-400 transition-colors"
                        >
                          <ExternalLink className="w-3.5 h-3.5" />
                        </a>
                      </div>
                      <span className="text-[11px] text-slate-500">Owner: {repo.owner}</span>
                    </div>

                    <span className={`px-2.5 py-1 rounded-full text-[10px] font-bold border flex items-center gap-1 ${
                      repo.webhookStatus === 'ACTIVE'
                        ? 'bg-emerald-500/10 text-emerald-300 border-emerald-500/30'
                        : 'bg-amber-500/10 text-amber-300 border-amber-500/30'
                    }`}>
                      <ShieldCheck className="w-3 h-3 text-emerald-400" />
                      <span>{repo.webhookStatus || 'ACTIVE'}</span>
                    </span>
                  </div>

                  <p className="text-xs text-slate-400 line-clamp-2 leading-relaxed">
                    {repo.description || 'No description available for this repository.'}
                  </p>
                </div>

                <div className="space-y-3 pt-3 border-t border-slate-800/80">
                  <div className="flex items-center justify-between text-xs text-slate-400">
                    <div className="flex items-center gap-4">
                      <span className="flex items-center gap-1 font-mono">
                        <Star className="w-3.5 h-3.5 text-amber-400" />
                        <span>{repo.starsCount}</span>
                      </span>
                      <span className="flex items-center gap-1 font-mono">
                        <span className="w-2 h-2 rounded-full bg-teal-400"></span>
                        <span>{repo.openIssuesCount} Open</span>
                      </span>
                      <span className="flex items-center gap-1 font-mono">
                        <span className="w-2 h-2 rounded-full bg-slate-500"></span>
                        <span>{repo.closedIssuesCount} Closed</span>
                      </span>
                    </div>
                  </div>

                  <div className="flex items-center justify-between gap-2 pt-1 border-t border-slate-800/40">
                    <span className="text-[11px] text-slate-500 font-mono">
                      Synced: {repo.lastSyncedAt ? new Date(repo.lastSyncedAt).toLocaleTimeString() : 'Never'}
                    </span>

                    <div className="flex items-center gap-2">
                      <button
                        onClick={() => handleViewWebhookStatus(repo.id)}
                        title="Webhook Telemetry Diagnostics"
                        className="p-1.5 bg-slate-950 hover:bg-slate-800 text-slate-400 hover:text-teal-300 rounded-lg border border-slate-800 transition-colors"
                      >
                        <Activity className="w-3.5 h-3.5" />
                      </button>

                      <button
                        onClick={() => handleSyncNow(repo.id, repo.fullName)}
                        disabled={syncingId === repo.id}
                        className="px-3 py-1.5 bg-slate-800 hover:bg-slate-700 text-slate-200 font-semibold text-xs rounded-xl border border-slate-700 transition-all flex items-center gap-1.5 disabled:opacity-50 cursor-pointer"
                      >
                        <RefreshCw className={`w-3.5 h-3.5 ${syncingId === repo.id ? 'animate-spin' : ''}`} />
                        <span>{syncingId === repo.id ? 'Syncing...' : 'Sync Now'}</span>
                      </button>

                      <button
                        onClick={() => handleDisconnect(repo.id, repo.fullName)}
                        disabled={actionId === repo.id}
                        title="Disconnect Repository"
                        className="p-1.5 bg-rose-500/10 hover:bg-rose-500/20 text-rose-400 rounded-xl border border-rose-500/30 transition-colors cursor-pointer"
                      >
                        <Trash2 className="w-3.5 h-3.5" />
                      </button>
                    </div>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Webhook Status Diagnostics Modal */}
      {webhookModal && (
        <div className="fixed inset-0 bg-slate-950/80 backdrop-blur-sm flex items-center justify-center p-4 z-50">
          <div className="bg-slate-900 border border-slate-800 rounded-2xl max-w-md w-full p-6 space-y-4 shadow-2xl">
            <div className="flex items-center justify-between border-b border-slate-800 pb-3">
              <h3 className="font-bold text-sm text-slate-100 flex items-center gap-2">
                <Activity className="w-4 h-4 text-teal-400" />
                <span>Webhook Delivery Telemetry</span>
              </h3>
              <button
                onClick={() => setWebhookModal(null)}
                className="text-slate-400 hover:text-slate-200 text-xs font-bold px-2 py-1 bg-slate-800 rounded-lg"
              >
                Close
              </button>
            </div>

            <div className="space-y-3 text-xs font-mono">
              <div className="bg-slate-950 p-3 rounded-xl border border-slate-800 space-y-1">
                <span className="text-slate-500 block text-[10px] uppercase">Target Repository</span>
                <span className="text-slate-100 font-bold">{webhookModal.repository}</span>
              </div>

              <div className="bg-slate-950 p-3 rounded-xl border border-slate-800 space-y-1">
                <span className="text-slate-500 block text-[10px] uppercase">Payload Endpoint URL</span>
                <span className="text-teal-300 font-bold select-all break-all">{webhookModal.payloadUrl}</span>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div className="bg-slate-950 p-3 rounded-xl border border-slate-800 space-y-1">
                  <span className="text-slate-500 block text-[10px] uppercase">Deliveries Received</span>
                  <span className="text-emerald-400 font-bold text-sm">{webhookModal.deliveriesReceived}</span>
                </div>
                <div className="bg-slate-950 p-3 rounded-xl border border-slate-800 space-y-1">
                  <span className="text-slate-500 block text-[10px] uppercase">Webhook Status</span>
                  <span className="text-teal-400 font-bold text-xs">{webhookModal.webhookStatus}</span>
                </div>
              </div>

              <div className="bg-slate-950 p-3 rounded-xl border border-slate-800 space-y-1">
                <span className="text-slate-500 block text-[10px] uppercase">Last Webhook Delivery</span>
                <span className="text-slate-300">{webhookModal.lastWebhookAt ? new Date(webhookModal.lastWebhookAt).toLocaleString() : 'No deliveries recorded yet'}</span>
              </div>
            </div>

            <div className="pt-2">
              <button
                onClick={() => setWebhookModal(null)}
                className="w-full py-2 bg-slate-800 hover:bg-slate-700 text-slate-200 font-bold text-xs rounded-xl border border-slate-700 transition-colors"
              >
                Close Diagnostics
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
