import React, { useState, useEffect } from 'react';
import { datasetApi, Dataset, DatasetQualityReport, ModelVersion, ColumnMappingSuggestion } from '../api/datasetApi';
import { Database, Github, FileText, CheckCircle2, AlertCircle, RefreshCw, UploadCloud, Info, Sliders, Cpu, BarChart2 } from 'lucide-react';

export const DataImportPage: React.FC = () => {
  const [source, setSource] = useState<'GITHUB' | 'CSV'>('GITHUB');
  const [repository, setRepository] = useState<string>('https://github.com/facebook/react');
  const [csvContent, setCsvContent] = useState<string>('');
  const [datasetName, setDatasetName] = useState<string>('');
  const [mappings, setMappings] = useState<Record<string, string>>({});
  const [detectedColumns, setDetectedColumns] = useState<string[]>([]);
  const [loading, setLoading] = useState(false);
  const [detecting, setDetecting] = useState(false);
  const [training, setTraining] = useState(false);

  const [datasets, setDatasets] = useState<Dataset[]>([]);
  const [activeModel, setActiveModel] = useState<ModelVersion | null>(null);
  const [selectedQualityReport, setSelectedQualityReport] = useState<DatasetQualityReport | null>(null);
  const [resultMsg, setResultMsg] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    loadDatasetHistory();
  }, []);

  const loadDatasetHistory = async () => {
    try {
      const [dsList, model] = await Promise.all([
        datasetApi.getAllDatasets(),
        datasetApi.getActiveModel().catch(() => null),
      ]);
      setDatasets(dsList);
      if (model) setActiveModel(model);
    } catch (err) {
      console.error('Failed to load dataset history', err);
    }
  };

  const handleDetectColumns = async () => {
    if (!csvContent.trim()) return;
    setDetecting(true);
    setError(null);
    try {
      const suggestion: ColumnMappingSuggestion = await datasetApi.detectCsvColumns(csvContent);
      setDetectedColumns(suggestion.detectedColumns);
      setMappings(suggestion.suggestedMappings);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to detect CSV headers.');
    } finally {
      setDetecting(false);
    }
  };

  const handleImport = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setResultMsg(null);
    setError(null);

    try {
      let ds: Dataset;
      if (source === 'GITHUB') {
        ds = await datasetApi.importGitHubDataset(repository);
      } else {
        ds = await datasetApi.importCsvDataset(datasetName || 'CSV Upload', csvContent, mappings);
      }

      if (ds.validRecords === 0) {
        setResultMsg(`Repository "${ds.name}" connected successfully! (0 usable issues found on GitHub).`);
      } else {
        setResultMsg(`Successfully imported dataset "${ds.name}" with ${ds.validRecords} valid records! Quality Score: ${ds.qualityScore}/100.`);
      }

      loadDatasetHistory();
      if (ds.id && ds.totalRecords > 0) {
        const report = await datasetApi.getQualityReport(ds.id);
        setSelectedQualityReport(report);
      }
    } catch (err: any) {
      if (err.response?.status === 403) {
        setError('Access Denied: Permission required to perform dataset ingestion.');
      } else if (err.response?.status === 401) {
        setError('Session expired. Please log in again.');
      } else {
        setError(err.response?.data?.message || err.message || 'Dataset import failed. Please verify repository accessibility.');
      }
    } finally {
      setLoading(false);
    }
  };

  const handleTrainModel = async (datasetId?: number, algo?: string) => {
    setTraining(true);
    setError(null);
    try {
      const model = await datasetApi.trainModel(datasetId, algo || 'TFIDF_SIMILARITY');
      setActiveModel(model);
      setResultMsg(`Model ${model.version} (${model.algorithmType}) trained successfully! Top-3 Accuracy: ${(model.top3Accuracy * 100).toFixed(1)}%.`);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Model training failed.');
    } finally {
      setTraining(false);
    }
  };

  const handleViewQuality = async (id: number) => {
    try {
      const report = await datasetApi.getQualityReport(id);
      setSelectedQualityReport(report);
    } catch (err) {
      console.error(err);
    }
  };

  const handleSampleCsvPaste = () => {
    const sample = `Issue ID,Title,Description,Component,Status,Priority,Assignee,Created At,Closed At
BUG-201,"Fix memory leak in HTTP connection pool","High concurrency causes heap exhaustion","Backend Services","CLOSED","HIGH","Raj Patel (Senior Dev)","2026-07-01T10:00:00Z","2026-07-05T14:30:00Z"
BUG-202,"React component re-renders excessively on state update","State change triggers full tree dirtying","Frontend UI","CLOSED","MEDIUM","Sam Taylor (Frontend Lead)","2026-07-10T12:00:00Z","2026-07-12T16:00:00Z"
BUG-203,"PostgreSQL composite index missing on developer_expertise","Slow queries during candidate ranking","Database & Persistence","CLOSED","HIGH","Alex Vance (Backend Dev)","2026-07-15T09:00:00Z","2026-07-18T11:00:00Z"`;
    setCsvContent(sample);
  };

  return (
    <div className="space-y-6 max-w-5xl mx-auto pb-12">
      <div>
        <h1 className="text-2xl font-bold text-slate-100 tracking-tight">Dataset Ingestion & Model Training</h1>
        <p className="text-sm text-slate-400">Import GitHub repos or CSV files, map column metadata, inspect quality reports, and train bug triage models.</p>
      </div>

      {/* Source Selector Tabs */}
      <div className="flex gap-3 bg-slate-900 border border-slate-800 p-1.5 rounded-2xl">
        <button
          type="button"
          onClick={() => setSource('GITHUB')}
          className={`flex-1 flex items-center justify-center gap-2 py-2.5 px-4 rounded-xl text-xs font-semibold transition-all ${
            source === 'GITHUB'
              ? 'bg-teal-500/20 text-teal-300 border border-teal-500/30 shadow-md'
              : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/50'
          }`}
        >
          <Github className="w-4 h-4" />
          <span>GitHub REST API (URL / Repo)</span>
        </button>
        <button
          type="button"
          onClick={() => setSource('CSV')}
          className={`flex-1 flex items-center justify-center gap-2 py-2.5 px-4 rounded-xl text-xs font-semibold transition-all ${
            source === 'CSV'
              ? 'bg-teal-500/20 text-teal-300 border border-teal-500/30 shadow-md'
              : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/50'
          }`}
        >
          <FileText className="w-4 h-4" />
          <span>CSV File & Interactive Mapping</span>
        </button>
      </div>

      {/* Result / Error Banners */}
      {resultMsg && (
        <div className="p-4 bg-emerald-500/10 border border-emerald-500/30 rounded-2xl text-emerald-300 text-xs flex items-center gap-3">
          <CheckCircle2 className="w-5 h-5 shrink-0 text-emerald-400" />
          <div className="font-medium">{resultMsg}</div>
        </div>
      )}

      {error && (
        <div className="p-4 bg-red-500/10 border border-red-500/30 rounded-2xl text-red-400 text-xs flex items-center gap-3">
          <AlertCircle className="w-5 h-5 shrink-0" />
          <span>{error}</span>
        </div>
      )}

      {/* Active Model Status Banner */}
      {activeModel && (
        <div className="p-4 bg-slate-900 border border-slate-800 rounded-2xl flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div className="flex items-center gap-3">
            <div className="w-9 h-9 rounded-xl bg-teal-500/20 text-teal-400 border border-teal-500/30 flex items-center justify-center">
              <Cpu className="w-5 h-5" />
            </div>
            <div>
              <div className="flex items-center gap-2">
                <h3 className="text-sm font-bold text-slate-100">{activeModel.name}</h3>
                <span className="px-2 py-0.5 rounded-full text-[10px] font-bold bg-teal-500/20 text-teal-300 border border-teal-500/30">
                  {activeModel.version} Active
                </span>
              </div>
              <p className="text-xs text-slate-400">Algorithm: {activeModel.algorithmType} • Train: {activeModel.trainingSize} • Test: {activeModel.testSize}</p>
            </div>
          </div>

          <div className="flex items-center gap-4 text-xs font-mono">
            <div className="text-right">
              <div className="text-[10px] text-slate-400">Top-1 Accuracy</div>
              <div className="font-bold text-teal-400">{(activeModel.top1Accuracy * 100).toFixed(1)}%</div>
            </div>
            <div className="text-right border-l border-slate-800 pl-4">
              <div className="text-[10px] text-slate-400">Top-3 Accuracy</div>
              <div className="font-bold text-emerald-400">{(activeModel.top3Accuracy * 100).toFixed(1)}%</div>
            </div>
          </div>
        </div>
      )}

      {/* Form Container */}
      <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 shadow-xl space-y-6">
        <form onSubmit={handleImport} className="space-y-5">
          {source === 'GITHUB' ? (
            <div className="space-y-3">
              <label className="text-xs font-semibold text-slate-300 flex items-center justify-between">
                <span>GitHub Repository URL or owner/repo</span>
                <span className="text-[11px] text-slate-500">Full URLs supported</span>
              </label>
              <div className="relative">
                <Github className="w-4 h-4 text-slate-500 absolute left-3 top-1/2 -translate-y-1/2" />
                <input
                  type="text"
                  required
                  value={repository}
                  onChange={(e) => setRepository(e.target.value)}
                  placeholder="https://github.com/facebook/react"
                  className="w-full bg-slate-950 border border-slate-800 rounded-xl pl-9 pr-4 py-2.5 text-xs text-slate-100 placeholder-slate-600 focus:outline-none focus:border-teal-500/60 transition-all font-mono"
                />
              </div>
              <p className="text-[11px] text-slate-500">
                Pulls closed issue metadata, label components, and assignees. Set <code className="text-teal-400">GITHUB_TOKEN</code> env variable to enable 5,000 req/hr rate limits.
              </p>
            </div>
          ) : (
            <div className="space-y-4">
              <div className="space-y-1.5">
                <label className="text-xs font-semibold text-slate-300">Dataset Name</label>
                <input
                  type="text"
                  value={datasetName}
                  onChange={(e) => setDatasetName(e.target.value)}
                  placeholder="e.g. Bugzilla Release 4.0 Export"
                  className="w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-xs text-slate-100 placeholder-slate-600 focus:outline-none focus:border-teal-500/60"
                />
              </div>

              <div className="space-y-2">
                <div className="flex items-center justify-between">
                  <label className="text-xs font-semibold text-slate-300">CSV Content</label>
                  <div className="flex items-center gap-3">
                    <button
                      type="button"
                      onClick={handleSampleCsvPaste}
                      className="text-[11px] text-teal-400 hover:underline flex items-center gap-1 font-medium"
                    >
                      <Info className="w-3 h-3" />
                      <span>Sample CSV</span>
                    </button>
                    <button
                      type="button"
                      onClick={handleDetectColumns}
                      disabled={detecting || !csvContent.trim()}
                      className="px-2.5 py-1 bg-slate-800 hover:bg-slate-700 text-slate-200 text-[11px] font-semibold rounded-lg border border-slate-700 disabled:opacity-50"
                    >
                      {detecting ? 'Detecting...' : 'Detect CSV Headers'}
                    </button>
                  </div>
                </div>
                <textarea
                  rows={6}
                  required
                  value={csvContent}
                  onChange={(e) => setCsvContent(e.target.value)}
                  placeholder="Issue ID,Title,Description,Component,Status,Priority,Assignee,Created At,Closed At..."
                  className="w-full bg-slate-950 border border-slate-800 rounded-xl p-3 text-xs text-slate-100 font-mono placeholder-slate-600 focus:outline-none focus:border-teal-500/60 transition-all"
                ></textarea>
              </div>

              {/* Column Mapping Table */}
              {detectedColumns.length > 0 && (
                <div className="p-4 bg-slate-950 border border-slate-800 rounded-xl space-y-3">
                  <div className="text-xs font-bold text-slate-200 flex items-center gap-1.5">
                    <Sliders className="w-3.5 h-3.5 text-teal-400" />
                    <span>Interactive Column Mapping (CSV Column → BugBalance Field)</span>
                  </div>
                  <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-3">
                    {[
                      { key: 'externalId', label: 'Issue ID' },
                      { key: 'title', label: 'Title' },
                      { key: 'description', label: 'Description' },
                      { key: 'component', label: 'Component' },
                      { key: 'assignee', label: 'Assignee' },
                      { key: 'priority', label: 'Priority' },
                    ].map((field) => (
                      <div key={field.key} className="space-y-1">
                        <label className="text-[11px] font-medium text-slate-400">{field.label}</label>
                        <select
                          value={mappings[field.key] || ''}
                          onChange={(e) => setMappings({ ...mappings, [field.key]: e.target.value })}
                          className="w-full bg-slate-900 border border-slate-800 text-slate-200 rounded-lg px-2 py-1.5 text-xs focus:outline-none focus:border-teal-500"
                        >
                          <option value="">-- Auto Match --</option>
                          {detectedColumns.map((col) => (
                            <option key={col} value={col}>{col}</option>
                          ))}
                        </select>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          )}

          <button
            type="submit"
            disabled={loading}
            className="w-full py-3 px-4 bg-teal-600 hover:bg-teal-500 text-white font-semibold text-xs rounded-xl transition-all flex items-center justify-center gap-2 disabled:opacity-50 shadow-lg shadow-teal-900/20"
          >
            {loading ? (
              <>
                <RefreshCw className="w-4 h-4 animate-spin" />
                <span>Importing & Normalizing Dataset...</span>
              </>
            ) : (
              <>
                <UploadCloud className="w-4 h-4" />
                <span>Execute Dataset Ingestion</span>
              </>
            )}
          </button>
        </form>
      </div>

      {/* Quality Report Modal / Card */}
      {selectedQualityReport && (
        <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 shadow-xl space-y-4">
          <div className="flex items-center justify-between border-b border-slate-800 pb-3">
            <div className="flex items-center gap-2">
              <BarChart2 className="w-5 h-5 text-teal-400" />
              <h2 className="text-base font-bold text-slate-100">Dataset Quality Analysis: {selectedQualityReport.datasetName}</h2>
            </div>
            <button
              onClick={() => setSelectedQualityReport(null)}
              className="text-xs text-slate-400 hover:text-slate-200"
            >
              Close
            </button>
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
            <div className="p-3 bg-slate-950 rounded-xl border border-slate-800 text-center">
              <div className="text-[10px] text-slate-400 uppercase">Quality Score</div>
              <div className="text-xl font-bold font-mono text-teal-400">{selectedQualityReport.qualityScore}/100</div>
            </div>
            <div className="p-3 bg-slate-950 rounded-xl border border-slate-800 text-center">
              <div className="text-[10px] text-slate-400 uppercase">Valid Records</div>
              <div className="text-xl font-bold font-mono text-emerald-400">{selectedQualityReport.validRecords} / {selectedQualityReport.totalRecords}</div>
            </div>
            <div className="p-3 bg-slate-950 rounded-xl border border-slate-800 text-center">
              <div className="text-[10px] text-slate-400 uppercase">Missing Assignees</div>
              <div className="text-xl font-bold font-mono text-amber-400">{selectedQualityReport.missingAssigneePercentage}%</div>
            </div>
            <div className="p-3 bg-slate-950 rounded-xl border border-slate-800 text-center">
              <div className="text-[10px] text-slate-400 uppercase">Unique Devs</div>
              <div className="text-xl font-bold font-mono text-purple-400">{selectedQualityReport.uniqueDevelopersCount}</div>
            </div>
          </div>
        </div>
      )}

      {/* Dataset History & Model Training Controls */}
      <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 shadow-xl space-y-4">
        <div className="flex items-center justify-between">
          <h2 className="text-base font-bold text-slate-100 flex items-center gap-2">
            <Database className="w-4 h-4 text-teal-400" />
            <span>Imported Datasets & Model Training</span>
          </h2>
          <button
            onClick={() => handleTrainModel(undefined, 'TFIDF_SIMILARITY')}
            disabled={training}
            className="px-3 py-1.5 bg-teal-600 hover:bg-teal-500 text-white font-semibold text-xs rounded-xl transition-all flex items-center gap-1.5 disabled:opacity-50"
          >
            {training ? <RefreshCw className="w-3.5 h-3.5 animate-spin" /> : <Cpu className="w-3.5 h-3.5" />}
            <span>Train Model Now</span>
          </button>
        </div>

        {datasets.length === 0 ? (
          <div className="p-6 text-center text-xs text-slate-500">No imported datasets recorded yet.</div>
        ) : (
          <div className="space-y-3">
            {datasets.map((ds) => (
              <div key={ds.id} className="p-4 bg-slate-950 rounded-xl border border-slate-800 flex items-center justify-between gap-4">
                <div>
                  <div className="font-bold text-xs text-slate-100 flex items-center gap-2">
                    <span>{ds.name}</span>
                    <span className="px-2 py-0.5 bg-slate-900 text-slate-400 rounded text-[10px] font-mono border border-slate-800">
                      {ds.sourceType}
                    </span>
                  </div>
                  <div className="text-[11px] text-slate-400 mt-0.5">
                    Records: {ds.validRecords} valid / {ds.totalRecords} total • Quality: {ds.qualityScore}/100 • {new Date(ds.createdAt).toLocaleDateString()}
                  </div>
                </div>

                <div className="flex items-center gap-2">
                  <button
                    onClick={() => handleViewQuality(ds.id)}
                    className="px-2.5 py-1 bg-slate-900 hover:bg-slate-800 text-slate-300 text-[11px] rounded-lg border border-slate-800 font-medium"
                  >
                    Quality Report
                  </button>
                  <button
                    onClick={() => handleTrainModel(ds.id, 'TFIDF_SIMILARITY')}
                    disabled={training}
                    className="px-2.5 py-1 bg-teal-600/20 hover:bg-teal-600/30 text-teal-300 text-[11px] rounded-lg border border-teal-500/30 font-medium disabled:opacity-50"
                  >
                    Train Model
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};
