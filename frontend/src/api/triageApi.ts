import axiosClient from './axiosClient';
import { ApiResponse, RankedCandidate, Assignment, WorkloadSummary } from '../types';

export const triageApi = {
  getSuggestions: async (issueId: number, strategy: string = 'WORKLOAD_AWARE', lambda: number = 0.3, topK: number = 5): Promise<RankedCandidate[]> => {
    const response = await axiosClient.get<ApiResponse<RankedCandidate[]>>(`/issues/${issueId}/suggestions`, {
      params: { strategy, lambda, topK },
    });
    return response.data.data;
  },

  assignIssue: async (issueId: number, developerId: number, matchedTopSuggestion: boolean): Promise<Assignment> => {
    const response = await axiosClient.post<ApiResponse<Assignment>>('/assignments', {
      issueId,
      developerId,
      matchedTopSuggestion,
    });
    return response.data.data;
  },

  getTeamWorkload: async (): Promise<WorkloadSummary[]> => {
    const response = await axiosClient.get<ApiResponse<WorkloadSummary[]>>('/team/workload');
    return response.data.data;
  },

  getDeveloperWorkload: async (developerId: number): Promise<WorkloadSummary> => {
    const response = await axiosClient.get<ApiResponse<WorkloadSummary>>(`/developers/${developerId}/workload`);
    return response.data.data;
  },

  updateDeveloperSkills: async (developerId: number, skills: string): Promise<any> => {
    const response = await axiosClient.put<ApiResponse<any>>(`/developers/${developerId}/skills`, { skills });
    return response.data.data;
  },
};
