import React, { useState, useEffect } from 'react';
import { githubApi } from '../api/githubApi';
import { Issue } from '../types';
import { Radio, Sparkles, RefreshCw, CheckCircle2, UserCheck, AlertCircle, ExternalLink, ArrowRight, Shield, Zap, Cpu, Terminal, ChevronDown, ChevronUp } from 'lucide-react';
import { Link } from 'react-router-dom';

interface DiagnosticsState {
  eventsReceivedCount: number;
  lastEventType: string | null;
  lastEventTimestamp: string | null;
  lastError: string | null;
  mockWebhookStatus: 'IDLE' | 'DELIVERING' | 'SUCCESS' | 'FAILED';
}

export const RealTimeIssuesPage: React.FC = () => {
  const [issues, setIssues] = useState<Issue[]>([]);
  const [loading, setLoading] = useState(true);
  const [triggeringMock, setTriggeringMock] = useState(false);
  const [sseStatus, setSseStatus] = useState<'CONNECTING' | 'CONNECTED' | 'DISCONNECTED'>('CONNECTING');
  const [liveLog, setLiveLog] = useState<string | null>(null);
  const [showDiagnostics, setShowDiagnostics] = useState(false);

  const [diagnostics, setDiagnostics] = useState<DiagnosticsState>({
    eventsReceivedCount: 0,
    lastEventType: null,
    lastEventTimestamp: null,
    lastError: null,
    mockWebhookStatus: 'IDLE',
  });

  useEffect(() => {
    fetchIssues();
    const cleanup = setupSseStream();
    return () => {
      cleanup();
    };
  }, []);

  const fetchIssues = async () => {
    setLoading(true);
    try {
      const data = await githubApi.getRealTimeIssues();
      setIssues(data);
    } catch (err: any) {
      console.error('Failed to fetch real-time issues', err);
      setDiagnostics(prev => ({ ...prev, lastError: err?.message || 'Failed to fetch issues' }));
    } finally {
      setLoading(false);
    }
  };

  const setupSseStream = () => {
    const eventSource = new EventSource('/api/github/events/stream');

    const updateDiagOnEvent = (type: string) => {
      setDiagnostics(prev => ({
        ...prev,
        eventsReceivedCount: prev.eventsReceivedCount + 1,
        lastEventType: type,
        lastEventTimestamp: new Date().toLocaleTimeString(),
        lastError: null,
      }));
    };

    eventSource.onopen = () => {
      setSseStatus('CONNECTED');
    };

    eventSource.addEventListener('connected', (e: any) => {
      setSseStatus('CONNECTED');
      updateDiagOnEvent('connected');
    });

    eventSource.addEventListener('ping', (e: any) => {
      setSseStatus('CONNECTED');
      updateDiagOnEvent('ping');
    });

    eventSource.addEventListener('issue_detected', (e: any) => {
      try {
        const data = JSON.parse(e.data);
        setLiveLog(`New GitHub Issue Detected: ${data.externalId} - "${data.title}" [${data.issueType || 'BUG'} / ${data.priority || 'MEDIUM'}]`);
        updateDiagOnEvent('issue_detected');
        fetchIssues();
      } catch (err: any) {
        console.error('Error parsing issue_detected event', err);
      }
    });

    eventSource.addEventListener('analysis_started', (e: any) => {
      try {
        const data = JSON.parse(e.data);
        setLiveLog(data.message || `Analyzing Issue ${data.issueId}... Extracting NLP features & ranking developers`);
        updateDiagOnEvent('analysis_started');
      } catch (err: any) {}
    });

    eventSource.addEventListener('recommendation_ready', (e: any) => {
      try {
        const data = JSON.parse(e.data);
        setLiveLog(`Recommendation Ready for ${data.externalId}: Top Dev = ${data.recommendedDeveloper} (Score: ${Math.round((data.confidenceScore || 0) * 100)}%)`);
        updateDiagOnEvent('recommendation_ready');
        fetchIssues();
      } catch (err: any) {}
    });

    eventSource.onerror = (err) => {
      if (eventSource.readyState === EventSource.CLOSED) {
        setSseStatus('DISCONNECTED');
        setDiagnostics(prev => ({ ...prev, lastError: 'SSE Connection Closed' }));
      } else if (eventSource.readyState === EventSource.CONNECTING) {
        setSseStatus('CONNECTING');
      }
    };

    return () => {
      eventSource.close();
    };
  };

  const handleSimulateWebhook = async () => {
    setTriggeringMock(true);
    setDiagnostics(prev => ({ ...prev, mockWebhookStatus: 'DELIVERING' }));

    const mockTitles = [
      "Application crashes after login",
      "Memory leak in TF-IDF Vectorizer process",
      "Authentication JWT token expiration handling failed",
      "NullPointerException in Spring Security Filter",
      "PostgreSQL connection timeout during evaluation batch"
    ];
    const mockBodies = [
      "NullPointerException occurs after valid authentication in AuthController.",
      "Heap usage spikes over 80% when processing large document corpora.",
      "Expired token throws 500 error instead of returning clean 401 response.",
      "Thread pool exhaustion detected during high load replay.",
      "Database connection pool runs out of connections under peak concurrency."
    ];
    const randIdx = Math.floor(Math.random() * mockTitles.length);

    try {
      await githubApi.triggerMockWebhook({
        title: mockTitles[randIdx],
        body: mockBodies[randIdx],
        labels: ["bug", "auth"],
        repository: "demo/test-repository"
      });
      setDiagnostics(prev => ({ ...prev, mockWebhookStatus: 'SUCCESS' }));
      await fetchIssues();
    } catch (err: any) {
      console.error('Failed to trigger mock webhook', err);
      setDiagnostics(prev => ({ ...prev, mockWebhookStatus: 'FAILED', lastError: err?.message || 'Mock webhook call failed' }));
    } finally {
      setTriggeringMock(false);
    }
  };

  return (
    <div className="space-y-6 max-w-6xl mx-auto pb-12">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-100 tracking-tight flex items-center gap-2">
            <Radio className="w-6 h-6 text-teal-400 animate-pulse" />
            <span>Real-Time GitHub Issues & Triage</span>
          </h1>
          <p className="text-sm text-slate-400">Live webhook event stream, automated NLP feature extraction, issue type & priority predictions, and developer workload ranking.</p>
        </div>

        <div className="flex items-center gap-3 self-start sm:self-auto">
          <button
            onClick={handleSimulateWebhook}
            disabled={triggeringMock}
            className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-teal-500/20 hover:bg-teal-500/30 border border-teal-500/40 text-teal-300 text-xs font-semibold transition-all shadow-lg shadow-teal-500/10 cursor-pointer disabled:opacity-50"
          >
            <Zap className={`w-3.5 h-3.5 ${triggeringMock ? 'animate-bounce' : ''}`} />
            <span>{triggeringMock ? 'Delivering Webhook...' : 'Simulate Mock Webhook'}</span>
          </button>

          {/* SSE Stream Status Badge */}
          <div className="flex items-center gap-2 px-3 py-1.5 rounded-xl bg-slate-900 border border-slate-800 text-xs">
            <span className="relative flex h-2.5 w-2.5">
              {sseStatus === 'CONNECTED' && (
                <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-teal-400 opacity-75"></span>
              )}
              <span
                className={`relative inline-flex rounded-full h-2.5 w-2.5 ${
                  sseStatus === 'CONNECTED' ? 'bg-teal-400' : sseStatus === 'CONNECTING' ? 'bg-amber-400' : 'bg-rose-500'
                }`}
              ></span>
            </span>
            <span className="font-semibold text-slate-200">
              {sseStatus === 'CONNECTED' ? 'Live SSE Stream Active' : sseStatus === 'CONNECTING' ? 'Connecting to Stream...' : 'SSE Stream Disconnected'}
            </span>
          </div>
        </div>
      </div>

      {/* Live Log Banner */}
      {liveLog && (
        <div className="p-3 bg-teal-500/10 border border-teal-500/30 rounded-xl text-teal-300 text-xs flex items-center justify-between gap-2 font-mono animate-fade-in">
          <div className="flex items-center gap-2">
            <Cpu className="w-4 h-4 text-teal-400 animate-pulse" />
            <span>{liveLog}</span>
          </div>
          <span className="text-[10px] text-teal-400/60 uppercase">Real-Time Event</span>
        </div>
      )}

      {/* Issues Queue Table */}
      <div className="bg-slate-900 border border-slate-800 rounded-2xl shadow-xl overflow-hidden">
        <div className="p-5 border-b border-slate-800 flex items-center justify-between">
          <h2 className="text-sm font-bold text-slate-100 flex items-center gap-2">
            <Sparkles className="w-4 h-4 text-teal-400" />
            <span>GitHub Incoming Issues Queue ({issues.length})</span>
          </h2>
          <button
            onClick={fetchIssues}
            disabled={loading}
            className="p-1.5 text-slate-400 hover:text-slate-200 transition-colors"
          >
            <RefreshCw className={`w-4 h-4 ${loading ? 'animate-spin' : ''}`} />
          </button>
        </div>

        {loading && issues.length === 0 ? (
          <div className="py-12 text-center text-xs text-slate-500 flex items-center justify-center gap-2">
            <RefreshCw className="w-4 h-4 animate-spin text-teal-400" />
            <span>Loading real-time GitHub issues...</span>
          </div>
        ) : issues.length === 0 ? (
          <div className="p-12 text-center text-xs text-slate-400 flex flex-col items-center gap-3">
            <p>No real-time GitHub issues received yet. Connect a repository or click "Simulate Mock Webhook" to test live triage.</p>
            <button
              onClick={handleSimulateWebhook}
              className="px-4 py-2 bg-teal-500 hover:bg-teal-400 text-slate-950 font-bold rounded-xl text-xs transition-colors flex items-center gap-2 cursor-pointer"
            >
              <Zap className="w-4 h-4" />
              <span>Send Sample Webhook Event</span>
            </button>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse text-xs">
              <thead>
                <tr className="border-b border-slate-800 text-slate-400 font-semibold uppercase text-[10px]">
                  <th className="py-3 px-4">Issue ID / Number</th>
                  <th className="py-3 px-4">Title</th>
                  <th className="py-3 px-4">ML Predicted Type</th>
                  <th className="py-3 px-4">ML Predicted Priority</th>
                  <th className="py-3 px-4">Triage Status</th>
                  <th className="py-3 px-4">Recommended Developer</th>
                  <th className="py-3 px-4 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800/60 text-slate-200">
                {issues.map((issue) => {
                  const typeConf = Math.round((issue.issueTypeConfidence || 0.95) * 100);
                  const prioConf = Math.round((issue.priorityConfidence || 0.91) * 100);
                  const overallConf = Math.round((issue.overallConfidence || 0.93) * 100);
                  
                  const isAutoTriaged = (issue.triageStatus || 'AUTO_TRIAGED') === 'AUTO_TRIAGED';
                  const isReview = issue.triageStatus === 'REVIEW_RECOMMENDED';

                  return (
                    <tr key={issue.id} className="hover:bg-slate-950/50 transition-colors">
                      <td className="py-3.5 px-4 font-mono font-bold text-slate-300">
                        {issue.externalId || `#${issue.id}`}
                      </td>
                      <td className="py-3.5 px-4 font-semibold text-slate-100 max-w-xs truncate">
                        {issue.title}
                      </td>
                      <td className="py-3.5 px-4">
                        <div className="flex items-center gap-1.5">
                          <span className="px-2 py-0.5 rounded bg-blue-500/20 text-blue-300 font-mono text-[11px] font-bold border border-blue-500/30">
                            {issue.issueType || 'BUG'}
                          </span>
                          <span className="text-[10px] text-slate-400 font-mono">
                            {typeConf}%
                          </span>
                        </div>
                      </td>
                      <td className="py-3.5 px-4">
                        <div className="flex items-center gap-1.5">
                          <span
                            className={`px-2 py-0.5 rounded text-[10px] font-bold font-mono border ${
                              issue.priority === 'CRITICAL'
                                ? 'bg-red-500/20 text-red-300 border-red-500/30'
                                : issue.priority === 'HIGH'
                                ? 'bg-amber-500/20 text-amber-300 border-amber-500/30'
                                : issue.priority === 'MEDIUM'
                                ? 'bg-yellow-500/20 text-yellow-300 border-yellow-500/30'
                                : 'bg-slate-800 text-slate-300 border-slate-700'
                            }`}
                          >
                            {issue.priority || 'MEDIUM'}
                          </span>
                          <span className="text-[10px] text-slate-400 font-mono">
                            {prioConf}%
                          </span>
                        </div>
                      </td>
                      <td className="py-3.5 px-4">
                        <span
                          className={`px-2 py-0.5 rounded-full text-[10px] font-bold border flex items-center gap-1 w-fit ${
                            isAutoTriaged
                              ? 'bg-emerald-500/20 text-emerald-300 border-emerald-500/30'
                              : isReview
                              ? 'bg-amber-500/20 text-amber-300 border-amber-500/30'
                              : 'bg-rose-500/20 text-rose-300 border-rose-500/30'
                          }`}
                        >
                          <Shield className="w-3 h-3" />
                          <span>{issue.triageStatus || 'AUTO_TRIAGED'} ({overallConf}%)</span>
                        </span>
                      </td>
                      <td className="py-3.5 px-4 font-semibold text-teal-400">
                        {issue.actualFixer?.displayName || 'Workload-Aware Rank Ready'}
                      </td>
                      <td className="py-3.5 px-4 text-right">
                        <Link
                          to={`/issues/${issue.id}`}
                          className="inline-flex items-center gap-1 text-xs text-teal-400 hover:text-teal-300 font-semibold"
                        >
                          <span>View Triage</span>
                          <ArrowRight className="w-3.5 h-3.5" />
                        </Link>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Connection Diagnostics (Development / Audit Tool) */}
      <div className="bg-slate-900/60 border border-slate-800/80 rounded-2xl p-4 text-xs space-y-3">
        <button
          onClick={() => setShowDiagnostics(!showDiagnostics)}
          className="flex items-center justify-between w-full text-slate-400 hover:text-slate-200 transition-colors font-semibold"
        >
          <div className="flex items-center gap-2">
            <Terminal className="w-4 h-4 text-teal-400" />
            <span>Real-Time SSE Stream Diagnostics & Developer Telemetry</span>
          </div>
          {showDiagnostics ? <ChevronUp className="w-4 h-4" /> : <ChevronDown className="w-4 h-4" />}
        </button>

        {showDiagnostics && (
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 pt-2 font-mono text-[11px] text-slate-300 border-t border-slate-800/60">
            <div className="bg-slate-950 p-2.5 rounded-xl border border-slate-800">
              <span className="text-slate-500 block text-[10px] uppercase">SSE Status</span>
              <span className={`font-bold ${sseStatus === 'CONNECTED' ? 'text-teal-400' : 'text-amber-400'}`}>
                {sseStatus}
              </span>
            </div>
            <div className="bg-slate-950 p-2.5 rounded-xl border border-slate-800">
              <span className="text-slate-500 block text-[10px] uppercase">Events Received</span>
              <span className="font-bold text-slate-100">{diagnostics.eventsReceivedCount}</span>
            </div>
            <div className="bg-slate-950 p-2.5 rounded-xl border border-slate-800">
              <span className="text-slate-500 block text-[10px] uppercase">Last Event Type</span>
              <span className="font-bold text-teal-300">{diagnostics.lastEventType || 'None'}</span>
            </div>
            <div className="bg-slate-950 p-2.5 rounded-xl border border-slate-800">
              <span className="text-slate-500 block text-[10px] uppercase">Mock Webhook</span>
              <span className={`font-bold ${diagnostics.mockWebhookStatus === 'SUCCESS' ? 'text-emerald-400' : 'text-slate-300'}`}>
                {diagnostics.mockWebhookStatus}
              </span>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};
