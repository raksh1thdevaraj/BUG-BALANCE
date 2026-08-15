import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { issueApi } from '../api/issueApi';
import { Issue } from '../types';
import { StatusBadge } from '../components/StatusBadge';
import { PriorityBadge } from '../components/PriorityBadge';
import { RecommendationCard } from '../components/RecommendationCard';
import { ArrowLeft, Bug, Calendar, Tag, UserCheck, AlertCircle } from 'lucide-react';

export const IssueDetailPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const [issue, setIssue] = useState<Issue | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const navigate = useNavigate();

  useEffect(() => {
    if (id) {
      fetchIssueDetail(Number(id));
    }
  }, [id]);

  const fetchIssueDetail = async (issueId: number) => {
    setLoading(true);
    setError(null);
    try {
      const data = await issueApi.getIssueById(issueId);
      setIssue(data);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to load issue details');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="py-20 text-center text-slate-500">
        <Bug className="w-8 h-8 mx-auto mb-2 animate-bounce text-teal-400" />
        <p className="text-sm font-medium">Loading issue details...</p>
      </div>
    );
  }

  if (error || !issue) {
    return (
      <div className="max-w-md mx-auto py-12 text-center space-y-4">
        <div className="p-4 bg-red-500/10 border border-red-500/30 rounded-2xl text-red-400 text-sm flex items-center gap-3">
          <AlertCircle className="w-5 h-5 shrink-0" />
          <span>{error || 'Issue not found'}</span>
        </div>
        <Link to="/issues" className="inline-flex items-center gap-2 text-xs text-teal-400 hover:underline">
          <ArrowLeft className="w-4 h-4" />
          Back to Issue Queue
        </Link>
      </div>
    );
  }

  return (
    <div className="space-y-6 max-w-5xl mx-auto">
      {/* Back Button */}
      <button
        onClick={() => navigate('/issues')}
        className="inline-flex items-center gap-2 text-xs text-slate-400 hover:text-slate-200 transition-colors"
      >
        <ArrowLeft className="w-4 h-4" />
        <span>Back to Queue</span>
      </button>

      {/* Header Info */}
      <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-4 shadow-xl">
        <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-800 pb-4">
          <div className="flex items-center gap-3">
            <span className="font-mono text-sm font-bold text-teal-400 bg-teal-500/10 px-2.5 py-1 rounded-lg border border-teal-500/20">
              {issue.externalId || `#${issue.id}`}
            </span>
            <StatusBadge status={issue.status} />
            <PriorityBadge priority={issue.priority} />
          </div>

          <div className="flex items-center gap-2 text-xs text-slate-400">
            <Calendar className="w-4 h-4 text-slate-500" />
            <span>Created {new Date(issue.createdAt).toLocaleString()}</span>
          </div>
        </div>

        <h1 className="text-xl font-bold text-slate-100 tracking-tight">{issue.title}</h1>

        <div className="flex flex-wrap items-center gap-4 text-xs">
          <div className="flex items-center gap-1.5 bg-slate-950 px-3 py-1.5 rounded-lg border border-slate-800 text-slate-300">
            <Tag className="w-3.5 h-3.5 text-teal-400" />
            <span className="font-medium">{issue.component?.name || 'General'}</span>
          </div>

          <div className="flex items-center gap-1.5 bg-slate-950 px-3 py-1.5 rounded-lg border border-slate-800 text-slate-300">
            <UserCheck className="w-3.5 h-3.5 text-amber-400" />
            <span>Assignee: <strong className="text-slate-100">{issue.actualFixer?.displayName || 'Unassigned'}</strong></span>
          </div>
        </div>

        {/* Issue Description */}
        <div className="pt-4 border-t border-slate-800/80">
          <h3 className="text-xs font-semibold uppercase tracking-wider text-slate-400 mb-2">Description</h3>
          <div className="bg-slate-950/80 border border-slate-800 rounded-xl p-4 text-sm text-slate-300 leading-relaxed whitespace-pre-wrap">
            {issue.description || 'No detailed description provided.'}
          </div>
        </div>
      </div>

      {/* Live Recommendation Engine Centerpiece */}
      <RecommendationCard
        issue={issue}
        onAssignmentComplete={() => fetchIssueDetail(issue.id)}
      />
    </div>
  );
};
