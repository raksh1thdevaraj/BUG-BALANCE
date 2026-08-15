---
name: react-frontend
description: Guidance for building React 18 single-page application screens, components, routes, and state in BugBalance.
---

# React Frontend Development Skill

## Purpose
Guides the design and implementation of type-safe React screens, API service integration, role-adaptive dashboards, and chart visualizations.

## Instructions
1. **API Integration**: Wrap endpoints in `src/api/` using Axios with request interceptor attaching `Authorization: Bearer <token>`.
2. **Auth Context**: Store JWT token and current user role in `AuthContext` state. Wrap protected pages with `<ProtectedRoute allowedRoles={[...]} />`.
3. **Data Fetching**: Use TanStack React Query (`useQuery`, `useMutation`). Handle loading states (`LoadingSpinner`) and error banners (`ErrorBanner`) explicitly.
4. **Dashboards & Charts**: Use Recharts for workload bar charts, Top-k accuracy bar comparisons, and $\lambda$-sweep trade-off line charts. Wrap charts in composable `ChartWrapper`.
5. **Form Handling**: Use React Hook Form + Zod validation for login, dataset import, and manual assignment override dialogs.
