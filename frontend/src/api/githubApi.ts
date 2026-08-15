import axiosClient from './axiosClient';
import { ApiResponse, Issue } from '../types';

export interface GitHubRepository {
  id: number;
  owner: string;
  name: string;
  fullName: string;
  url: string;
  description?: string;
  starsCount: number;
  openIssuesCount: number;
  closedIssuesCount: number;
  webhookStatus: string;
  lastSyncedAt?: string;
  lastWebhookAt?: string;
  lastError?: string;
  createdAt: string;
}

export interface SyncResponse {
  repository: string;
  imported: number;
  updated: number;
  status: string;
}

export interface WebhookStatusResponse {
  repository: string;
  webhookStatus: string;
  payloadUrl: string;
  deliveriesReceived: number;
  lastWebhookAt?: string;
  lastError?: string;
}

export const githubApi = {
  getRepositories: async (): Promise<GitHubRepository[]> => {
    const response = await axiosClient.get<ApiResponse<GitHubRepository[]>>('/github/repositories');
    return response.data.data;
  },

  getRepositoryById: async (id: number): Promise<GitHubRepository> => {
    const response = await axiosClient.get<ApiResponse<GitHubRepository>>(`/github/repositories/${id}`);
    return response.data.data;
  },

  connectRepository: async (repositoryUrl: string): Promise<GitHubRepository> => {
    const response = await axiosClient.post<ApiResponse<GitHubRepository>>('/github/repositories/connect', { repositoryUrl });
    return response.data.data;
  },

  syncRepository: async (id: number): Promise<SyncResponse> => {
    const response = await axiosClient.post<ApiResponse<SyncResponse>>(`/github/repositories/${id}/sync`);
    return response.data.data;
  },

  setupWebhook: async (id: number): Promise<any> => {
    const response = await axiosClient.post<ApiResponse<any>>(`/github/repositories/${id}/webhook/setup`);
    return response.data.data;
  },

  getWebhookStatus: async (id: number): Promise<WebhookStatusResponse> => {
    const response = await axiosClient.get<ApiResponse<WebhookStatusResponse>>(`/github/repositories/${id}/webhook/status`);
    return response.data.data;
  },

  disconnectRepository: async (id: number): Promise<void> => {
    await axiosClient.delete(`/github/repositories/${id}`);
  },

  getRepositoryIssues: async (id: number): Promise<Issue[]> => {
    const response = await axiosClient.get<ApiResponse<Issue[]>>(`/github/repositories/${id}/issues`);
    return response.data.data;
  },

  getRealTimeIssues: async (): Promise<Issue[]> => {
    const response = await axiosClient.get<ApiResponse<Issue[]>>('/github/realtime-issues');
    return response.data.data;
  },

  triggerMockWebhook: async (data?: { title?: string; body?: string; labels?: string[]; repository?: string }): Promise<any> => {
    const response = await axiosClient.post<ApiResponse<any>>('/github/webhook/mock', data || {});
    return response.data.data;
  },
};
