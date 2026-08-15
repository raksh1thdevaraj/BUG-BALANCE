import React, { createContext, useContext, useState, useEffect } from 'react';
import { User, AuthResponse } from '../types';

interface AuthContextType {
  user: User | null;
  token: string | null;
  isAuthenticated: boolean;
  login: (authData: AuthResponse) => void;
  logout: () => void;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [token, setToken] = useState<string | null>(() => localStorage.getItem('bugbalance_token'));
  const [user, setUser] = useState<User | null>(() => {
    const savedUser = localStorage.getItem('bugbalance_user');
    return savedUser ? JSON.parse(savedUser) : null;
  });

  const login = (authData: AuthResponse) => {
    const userData: User = {
      userId: authData.userId,
      email: authData.email,
      name: authData.name,
      role: authData.role,
      developerId: authData.developerId,
    };
    setToken(authData.token);
    setUser(userData);
    localStorage.setItem('bugbalance_token', authData.token);
    localStorage.setItem('bugbalance_user', JSON.stringify(userData));
  };

  const logout = () => {
    setToken(null);
    setUser(null);
    localStorage.removeItem('bugbalance_token');
    localStorage.removeItem('bugbalance_user');
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        isAuthenticated: !!token && !!user,
        login,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};
