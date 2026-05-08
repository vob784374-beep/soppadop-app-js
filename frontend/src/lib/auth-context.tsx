'use client';

import { createContext, useContext, useState, useEffect, ReactNode } from 'react';
import { useRouter } from 'next/navigation';
import Cookies from 'js-cookie';
import { jwtDecode } from 'jwt-decode';
import { authApi } from '@/lib/api';

interface User {
  userId: number;
  username: string;
  email: string;
  fullName: string;
  avatar: string;
}

interface AuthContextType {
  user: User | null;
  loading: boolean;
  login: (username: string, password: string) => Promise<void>;
  register: (data: { username: string; email: string; password: string; fullName?: string }) => Promise<void>;
  logout: () => void;
  isAuthenticated: boolean;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);
  const router = useRouter();

  useEffect(() => {
    const token = Cookies.get('token');
    if (token) {
      try {
        const decoded: any = jwtDecode(token);
        setUser({
          userId: decoded.sub,
          username: decoded.sub,
          email: '',
          fullName: '',
          avatar: '',
        });
      } catch {
        Cookies.remove('token');
      }
    }
    setLoading(false);
  }, []);

  const login = async (username: string, password: string) => {
    const res = await authApi.login({ username, password });
    const { token, userId, username: uname, email, fullName, avatar } = res.data.data;
    Cookies.set('token', token);
    setUser({ userId, username: uname, email, fullName, avatar });
    router.push('/dashboard');
  };

  const register = async (data: { username: string; email: string; password: string; fullName?: string }) => {
    const res = await authApi.register(data);
    const { token, userId, username: uname, email, fullName, avatar } = res.data.data;
    Cookies.set('token', token);
    setUser({ userId, username: uname, email, fullName, avatar });
    router.push('/dashboard');
  };

  const logout = () => {
    authApi.logout();
    setUser(null);
    router.push('/login');
  };

  return (
    <AuthContext.Provider
      value={{ user, loading, login, register, logout, isAuthenticated: !!user }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}