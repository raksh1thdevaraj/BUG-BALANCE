import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { issueApi, PageResponse } from '../api/issueApi';
import { Issue, Component } from '../types';
import { StatusBadge } from '../components/StatusBadge';
import { PriorityBadge } from '../components/PriorityBadge';
import { Search, Filter, Bug, ChevronLeft, ChevronRight, RefreshCw, Calendar, Tag } from 'lucide-react';

export const IssueQueuePage: React.FC = () => {
  const [issuesPage, setIssuesPage] = useState<PageResponse<Issue> | null>(null);
  const [components, setComponents] = useState<Component[]>([]);
  const [loading, setLoading] = useState(true);

  // Filters State
  const [status, setStatus] = useState<string>('ALL');
  const [componentId, setComponentId] = useState<number | undefined>(undefined);
  const [priority, setPriority] = useState<string>('ALL');
  const [searchQuery, setSearchQuery] = useState<string>('');
  const [page, setPage] = useState<number>(0);

  const navigate = useNavigate();

  useEffect(() => {
    fetchComponents();
  }, []);

  useEffect(() => {
    fetchIssues();
  }, [status, componentId, priority, page]);

  const fetchComponents = async () => {
    try {
      const data = await issueApi.getComponents();
      setComponents(data);
    } catch (err) {
      console.error('Failed to load taxonomy components', err);
    }
  };

  const fetchIssues = async () => {
    setLoading(true);
    try {
      const data = await issueApi.getIssues({
        status: status === 'ALL' ? undefined : status,
        componentId: componentId,
        priority: priority === 'ALL' ? undefined : priority,
        query: searchQuery,
        page: page,
        size: 10,
        sortBy: 'createdAt',
        sortDir: 'DESC',
      });
      setIssuesPage(data);
    } catch (err) {
      console.error('Failed to load issues', err);
    } finally {
      setLoading(false);
    }
  };

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setPage(0);
    fetchIssues();
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-100 tracking-tight">Issue Queue</h1>
          <p className="text-sm text-slate-400">Browse, filter, and inspect incoming software issues for developer triage.</p>
        </div>
        <button
          onClick={fetchIssues}
          className="inline-flex items-center gap-2 px-3 py-2 bg-slate-900 hover:bg-slate-800 border border-slate-800 text-slate-300 rounded-xl text-xs font-medium transition-colors self-start md:self-auto"
        >
          <RefreshCw className="w-3.5 h-3.5" />
          <span>Refresh</span>
        </button>
      </div>

      {/* Filter & Search Toolbar */}
      <div className="bg-slate-900 border border-slate-800 rounded-2xl p-4 space-y-4">
        <div className="flex flex-col lg:flex-row gap-4 justify-between">
          {/* Search Input */}
          <form onSubmit={handleSearchSubmit} className="relative flex-1">
            <Search className="w-4 h-4 text-slate-500 absolute left-3 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="Search title or description..."
              className="w-full bg-slate-950 border border-slate-800 rounded-xl pl-9 pr-4 py-2 text-xs text-slate-100 placeholder-slate-600 focus:outline-none focus:border-teal-500/60 transition-all"
            />
          </form>

          {/* Filter Dropdowns & Status Pills */}
          <div className="flex flex-wrap items-center gap-3">
            {/* Status Pills */}
            <div className="flex items-center bg-slate-950 p-1 rounded-xl border border-slate-800 text-xs">
              {['ALL', 'OPEN', 'ASSIGNED', 'CLOSED'].map((st) => (
                <button
                  key={st}
                  onClick={() => { setStatus(st); setPage(0); }}
                  className={`px-3 py-1 rounded-lg font-medium transition-all ${
                    status === st
                      ? 'bg-teal-500/20 text-teal-400 font-semibold shadow-sm'
                      : 'text-slate-400 hover:text-slate-200'
                  }`}
                >
                  {st}
                </button>
              ))}
            </div>

            {/* Component Filter Dropdown */}
            <select
              value={componentId || ''}
              onChange={(e) => { setComponentId(e.target.value ? Number(e.target.value) : undefined); setPage(0); }}
              className="bg-slate-950 border border-slate-800 text-xs text-slate-300 rounded-xl px-3 py-2 focus:outline-none focus:border-teal-500/60"
            >
              <option value="">All Components</option>
              {components.map((c) => (
                <option key={c.id} value={c.id}>{c.name}</option>
              ))}
            </select>
          </div>
        </div>
      </div>

      {/* Issues Table */}
      <div className="bg-slate-900 border border-slate-800 rounded-2xl overflow-hidden shadow-xl">
        <div className="overflow-x-auto">
          <table className="w-full text-left border-collapse">
            <thead>
              <tr className="border-b border-slate-800 bg-slate-950/60 text-[11px] font-semibold uppercase tracking-wider text-slate-400">
                <th className="py-3 px-4">ID</th>
                <th className="py-3 px-4">Title</th>
                <th className="py-3 px-4">Component</th>
                <th className="py-3 px-4">Priority</th>
                <th className="py-3 px-4">Status</th>
                <th className="py-3 px-4">Created</th>
                <th className="py-3 px-4">Fixer / Assignee</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800/60 text-xs">
              {loading ? (
                <tr>
                  <td colSpan={7} className="py-12 text-center text-slate-500">
                    <div className="flex justify-center items-center gap-2">
                      <RefreshCw className="w-4 h-4 animate-spin text-teal-400" />
                      <span>Loading issues queue...</span>
                    </div>
                  </td>
                </tr>
              ) : !issuesPage || issuesPage.content.length === 0 ? (
                <tr>
                  <td colSpan={7} className="py-12 text-center text-slate-500">
                    <Bug className="w-8 h-8 mx-auto mb-2 text-slate-600" />
                    <p className="text-slate-400 font-medium">No issues found matching criteria</p>
                    <p className="text-[11px]">Try adjusting your search query or filter options.</p>
                  </td>
                </tr>
              ) : (
                issuesPage.content.map((issue) => (
                  <tr
                    key={issue.id}
                    onClick={() => navigate(`/issues/${issue.id}`)}
                    className="hover:bg-slate-800/50 cursor-pointer transition-colors"
                  >
                    <td className="py-3.5 px-4 font-mono font-medium text-teal-400">
                      {issue.externalId || `#${issue.id}`}
                    </td>
                    <td className="py-3.5 px-4 font-medium text-slate-100 max-w-md truncate">
                      {issue.title}
                    </td>
                    <td className="py-3.5 px-4">
                      <span className="inline-flex items-center gap-1 text-[11px] font-medium text-slate-300 bg-slate-950 px-2 py-1 rounded-md border border-slate-800">
                        <Tag className="w-3 h-3 text-slate-500" />
                        {issue.component?.name || 'General'}
                      </span>
                    </td>
                    <td className="py-3.5 px-4">
                      <PriorityBadge priority={issue.priority} />
                    </td>
                    <td className="py-3.5 px-4">
                      <StatusBadge status={issue.status} />
                    </td>
                    <td className="py-3.5 px-4 text-slate-400">
                      {new Date(issue.createdAt).toLocaleDateString()}
                    </td>
                    <td className="py-3.5 px-4 text-slate-300 font-medium">
                      {issue.actualFixer?.displayName || (
                        <span className="text-slate-500 italic">Unassigned</span>
                      )}
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        {/* Pagination Footer */}
        {issuesPage && issuesPage.totalPages > 1 && (
          <div className="px-4 py-3 border-t border-slate-800 bg-slate-950/60 flex items-center justify-between text-xs text-slate-400">
            <div>
              Showing page <span className="font-semibold text-slate-200">{issuesPage.number + 1}</span> of{' '}
              <span className="font-semibold text-slate-200">{issuesPage.totalPages}</span> ({issuesPage.totalElements} total issues)
            </div>
            <div className="flex items-center gap-2">
              <button
                disabled={issuesPage.number === 0}
                onClick={() => setPage(issuesPage.number - 1)}
                className="p-1.5 rounded-lg bg-slate-900 border border-slate-800 hover:bg-slate-800 disabled:opacity-40 transition-colors"
              >
                <ChevronLeft className="w-4 h-4" />
              </button>
              <button
                disabled={issuesPage.number >= issuesPage.totalPages - 1}
                onClick={() => setPage(issuesPage.number + 1)}
                className="p-1.5 rounded-lg bg-slate-900 border border-slate-800 hover:bg-slate-800 disabled:opacity-40 transition-colors"
              >
                <ChevronRight className="w-4 h-4" />
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};
