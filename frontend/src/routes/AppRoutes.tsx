import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { ProtectedRoute } from '../auth/ProtectedRoute';
import { LoginPage } from '../pages/LoginPage';
import { DashboardPage } from '../pages/DashboardPage';
import { IssueQueuePage } from '../pages/IssueQueuePage';
import { IssueDetailPage } from '../pages/IssueDetailPage';
import { DataImportPage } from '../pages/DataImportPage';
import { TeamLeadDashboardPage } from '../pages/TeamLeadDashboardPage';
import { DeveloperDashboardPage } from '../pages/DeveloperDashboardPage';
import { EvaluationDashboardPage } from '../pages/EvaluationDashboardPage';
import { ConnectedReposPage } from '../pages/ConnectedReposPage';
import { RealTimeIssuesPage } from '../pages/RealTimeIssuesPage';
import { Navbar } from '../components/Navbar';
import { Sidebar } from '../components/Sidebar';

const MainLayout: React.FC = () => {
  return (
    <div className="min-h-screen bg-slate-950 text-slate-100 flex flex-col">
      <Navbar />
      <div className="flex flex-1">
        <Sidebar />
        <main className="flex-1 p-6 overflow-y-auto">
          <Routes>
            <Route path="/dashboard" element={<DashboardPage />} />
            <Route path="/issues" element={<IssueQueuePage />} />
            <Route path="/issues/:id" element={<IssueDetailPage />} />
            <Route path="/github/repositories" element={<ConnectedReposPage />} />
            <Route path="/github/realtime" element={<RealTimeIssuesPage />} />
            <Route path="/team" element={<TeamLeadDashboardPage />} />
            <Route path="/developer/me" element={<DeveloperDashboardPage />} />
            <Route path="/evaluation" element={<EvaluationDashboardPage />} />
            <Route element={<ProtectedRoute allowedRoles={['ADMIN']} />}>
              <Route path="/import" element={<DataImportPage />} />
            </Route>
            <Route path="*" element={<Navigate to="/dashboard" replace />} />
          </Routes>
        </main>
      </div>
    </div>
  );
};

export const AppRoutes: React.FC = () => {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route element={<ProtectedRoute />}>
        <Route path="/*" element={<MainLayout />} />
      </Route>
      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  );
};
