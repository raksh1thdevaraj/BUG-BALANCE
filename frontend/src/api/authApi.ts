import axiosClient from './axiosClient';
import { ApiResponse, AuthResponse } from '../types';

export const authApi = {
  login: async (email: string, password: String): Promise<AuthResponse> => {
    const response = await axiosClient.post<ApiResponse<AuthResponse>>('/auth/login', {
      email,
      password,
    });
    return response.data.data;
  },

  register: async (email: string, name: string, password: String, role: string): Promise<AuthResponse> => {
    const response = await axiosClient.post<ApiResponse<AuthResponse>>('/auth/register', {
      email,
      name,
      password,
      role,
    });
    return response.data.data;
  },
};
