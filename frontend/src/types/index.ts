export type UserRole = 'ADMIN' | 'TEAM_LEAD' | 'DEVELOPER';

export interface User {
  userId: number;
  email: string;
  name: string;
  role: UserRole;
  developerId?: number | null;
}

export interface AuthResponse {
  token: string;
  userId: number;
  email: string;
  name: string;
  role: UserRole;
  developerId?: number | null;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export interface Component {
  id: number;
  name: string;
  description?: string;
}

export interface Developer {
  id: number;
  displayName: string;
  email?: string;
  isActive: boolean;
  joinedAt: string;
  selfDeclaredSkills?: string;
}

export interface Issue {
  id: number;
  externalId?: string;
  source: string;
  title: string;
  description?: string;
  component?: Component;
  status: 'OPEN' | 'ASSIGNED' | 'CLOSED';
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
  issueType?: 'BUG' | 'FEATURE' | 'DOCUMENTATION' | 'QUESTION' | 'PERFORMANCE' | 'SECURITY';
  issueTypeConfidence?: number;
  priorityConfidence?: number;
  overallConfidence?: number;
  triageStatus?: 'AUTO_TRIAGED' | 'REVIEW_RECOMMENDED' | 'LOW_CONFIDENCE';
  createdAt: string;
  closedAt?: string;
  actualFixer?: Developer;
}

export interface RankedCandidate {
  developerId: number;
  displayName: string;
  rank: number;
  expertiseScore: number;
  similarityScore?: number;
  componentMatchScore?: number;
  labelMatchScore?: number;
  workloadScore: number;
  workloadPenalty?: number;
  finalScore: number;
  explanationBullets: string[];
  topHistoricalFixes?: string[];
  isBroadMatch?: boolean;
}

export interface Assignment {
  id: number;
  issueId: number;
  developerId: number;
  developerName: string;
  matchedTopSuggestion: boolean;
  decidedByEmail: string;
  decidedAt: string;
}

export interface WorkloadSummary {
  developerId: number;
  displayName: string;
  openIssueCount: number;
  teamAverage: number;
  normalizedWorkload: number;
  isOverloaded: boolean;
}

export interface EvaluationResult {
  runId: number;
  strategy: string;
  lambdaValue?: number;
  top1Accuracy: number;
  top3Accuracy: number;
  top5Accuracy: number;
  workloadVariance: number;
  giniCoefficient: number;
  runAt: string;
}

export interface LambdaSweepPoint {
  lambda: number;
  top3Accuracy: number;
  workloadVariance: number;
  giniCoefficient: number;
}

export interface ClassificationMetrics {
  accuracy: number;
  precision: number;
  recall: number;
  macroF1: number;
  weightedF1: number;
  classes: string[];
  confusionMatrix: number[][];
}

export interface MlMetricsReport {
  datasetVersion: string;
  trainedAt: string;
  trainingRecords: number;
  testingRecords: number;
  trainingTimeSec: number;
  inferenceLatencyMs: number;
  modelSizeMb: number;
  issueType: ClassificationMetrics;
  priority: ClassificationMetrics;
}
