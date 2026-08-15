---
name: ui-design-system
description: UI/UX design system, visual theme, component layout, and responsiveness guidelines matching the Design Document.
---

# UI/UX Design System Skill

## Purpose
Ensures frontend UI components, styling, typography, colors, responsive layouts, and interactive feedback adhere strictly to the project UX/UI Design Document.

## Design Guidelines
1. **Visual Theme**: Information-dense, clean developer-tool aesthetic. Neutral dark-on-light slate grays (`bg-slate-50`, `text-slate-900`, `border-slate-200`).
2. **Accent Color Discipline**: Reserve indigo/teal accent (`bg-indigo-600`, `text-indigo-600`) EXCLUSIVELY for algorithm output elements (score bars, recommendation badges, evaluation charts) so the research contribution stands out.
3. **Status Badges**:
   - `OPEN`: Blue pill badge (`bg-blue-100 text-blue-800`).
   - `ASSIGNED`: Amber pill badge (`bg-amber-100 text-amber-800`).
   - `CLOSED`: Green pill badge (`bg-emerald-100 text-emerald-800`).
4. **Layout Structure**: Collapsible left sidebar navigation + top header + main content viewport (minimum target resolution: 1280px).
5. **UI Component Inventory**:
   - `RecommendationCard`: Visual centerpiece with candidate rank, score breakdown bar, and explanation text bullets.
   - `DataTable`: Sticky header, dense rows, sortable columns, empty state handler.
   - `ChartWrapper`: Responsive container for Recharts graphs with labeled axes and legends.
   - `LoadingSpinner` & `ErrorBanner`: Centralized loading/error UI states.
