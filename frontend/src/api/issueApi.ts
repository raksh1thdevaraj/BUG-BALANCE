import axiosClient from './axiosClient';
import { ApiResponse, Issue, Component, RankedCandidate, Assignment } from '../types';

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface IssueFilterParams {
  status?: string;
  componentId?: number;
  priority?: string;
  query?: string;
  page?: number;
  size?: number;
  sortBy?: string;
  sortDir?: string;
}

export const issueApi = {
  getIssues: async (params: IssueFilterParams = {}): Promise<PageResponse<Issue>> => {
    const response = await axiosClient.get<ApiResponse<PageResponse<Issue>>>('/issues', {
      params,
    });
    return response.data.data;
  },

  getIssueById: async (id: number): Promise<Issue> => {
    const response = await axiosClient.get<ApiResponse<Issue>>(`/issues/${id}`);
    return response.data.data;
  },

  getComponents: async (): Promise<Component[]> => {
    const response = await axiosClient.get<ApiResponse<Component[]>>('/components');
    return response.data.data;
  },

  importData: async (source: string, repository?: string, csvContent?: string): Promise<{ importedCount: number; updatedCount: number; message: string }> => {
    const response = await axiosClient.post<ApiResponse<{ importedCount: number; updatedCount: number; message: string }>>('/issues/import', {
      source,
      repository,
      csvContent,
    });
    return response.data.data;
  },
};
