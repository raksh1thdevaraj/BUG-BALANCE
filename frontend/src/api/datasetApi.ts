import axiosClient from './axiosClient';
import { ApiResponse } from '../types';

export interface Dataset {
  id: number;
  name: string;
  sourceType: 'GITHUB' | 'CSV';
  repositoryUrl?: string;
  totalRecords: number;
  validRecords: number;
  qualityScore: number;
  createdAt: string;
}

export interface DatasetQualityReport {
  datasetId: number;
  datasetName: string;
  totalRecords: number;
  validRecords: number;
  rejectedRecords: number;
  resolvedRecords: number;
  unresolvedRecords: number;
  uniqueDevelopersCount: number;
  missingAssigneePercentage: number;
  missingDescriptionPercentage: number;
  duplicatePercentage: number;
  qualityScore: number;
  bugsPerDeveloper: Record<string, number>;
  bugsPerComponent: Record<string, number>;
}

export interface ColumnMappingSuggestion {
  detectedColumns: string[];
  suggestedMappings: Record<string, string>;
}

export interface ModelVersion {
  id: number;
  name: string;
  version: string;
  algorithmType: string;
  trainingSize: number;
  testSize: number;
  top1Accuracy: number;
  top3Accuracy: number;
  top5Accuracy: number;
  f1Score: number;
  isActive: boolean;
  trainedAt: string;
}

export const datasetApi = {
  getAllDatasets: async (): Promise<Dataset[]> => {
    const response = await axiosClient.get<ApiResponse<Dataset[]>>('/datasets');
    return response.data.data;
  },

  getDatasetById: async (id: number): Promise<Dataset> => {
    const response = await axiosClient.get<ApiResponse<Dataset>>(`/datasets/${id}`);
    return response.data.data;
  },

  getQualityReport: async (id: number): Promise<DatasetQualityReport> => {
    const response = await axiosClient.get<ApiResponse<DatasetQualityReport>>(`/datasets/${id}/quality`);
    return response.data.data;
  },

  detectCsvColumns: async (csvContent: string): Promise<ColumnMappingSuggestion> => {
    const response = await axiosClient.post<ApiResponse<ColumnMappingSuggestion>>('/datasets/csv/detect-columns', { csvContent });
    return response.data.data;
  },

  importCsvDataset: async (name: string, csvContent: string, mappings: Record<string, string>): Promise<Dataset> => {
    const response = await axiosClient.post<ApiResponse<Dataset>>('/datasets/csv/import', { name, csvContent, mappings });
    return response.data.data;
  },

  importGitHubDataset: async (repositoryUrl: string): Promise<Dataset> => {
    const response = await axiosClient.post<ApiResponse<Dataset>>('/datasets/github/import', { repositoryUrl });
    return response.data.data;
  },

  getAllModels: async (): Promise<ModelVersion[]> => {
    const response = await axiosClient.get<ApiResponse<ModelVersion[]>>('/models');
    return response.data.data;
  },

  getActiveModel: async (): Promise<ModelVersion> => {
    const response = await axiosClient.get<ApiResponse<ModelVersion>>('/models/active');
    return response.data.data;
  },

  trainModel: async (datasetId?: number, algorithmType?: string): Promise<ModelVersion> => {
    const response = await axiosClient.post<ApiResponse<ModelVersion>>('/models/train', { datasetId, algorithmType });
    return response.data.data;
  },
};
