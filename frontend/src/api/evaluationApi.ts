import axiosClient from './axiosClient';
import { ApiResponse, EvaluationResult, LambdaSweepPoint } from '../types';

export const evaluationApi = {
  runEvaluation: async (strategies?: string[], lambdaValues?: number[]): Promise<EvaluationResult[]> => {
    const response = await axiosClient.post<ApiResponse<EvaluationResult[]>>('/evaluation/run', {
      strategies,
      lambdaValues,
    });
    return response.data.data;
  },

  getResults: async (): Promise<EvaluationResult[]> => {
    const response = await axiosClient.get<ApiResponse<EvaluationResult[]>>('/evaluation/results');
    return response.data.data;
  },

  getLambdaSweep: async (): Promise<LambdaSweepPoint[]> => {
    const response = await axiosClient.get<ApiResponse<LambdaSweepPoint[]>>('/evaluation/results/lambda-sweep');
    return response.data.data;
  },

  getMlMetrics: async (): Promise<any> => {
    const response = await axiosClient.get<ApiResponse<any>>('/evaluation/ml-metrics');
    return response.data.data;
  },
};
