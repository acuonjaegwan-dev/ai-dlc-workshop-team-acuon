import { createContext, useContext, useState, useEffect, ReactNode } from 'react';
import { api } from '../services/api';

interface AuthState { token: string | null; storeId: number | null; role: string | null; username: string | null; }

interface AuthContextType extends AuthState {
  isAuthenticated: boolean;
  isOwner: boolean;
  login: (storeId: number, username: string, password: string) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextType | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [auth, setAuth] = useState<AuthState>(() => {
    const saved = localStorage.getItem('admin_auth');
    return saved ? JSON.parse(saved) : { token: null, storeId: null, role: null, username: null };
  });

  useEffect(() => {
    if (auth.token) localStorage.setItem('admin_auth', JSON.stringify(auth));
  }, [auth]);

  const login = async (storeId: number, username: string, password: string) => {
    const response = await api.post('/api/auth/admin/login', { storeId, username, password });
    const { token, role } = response.data;
    setAuth({ token, storeId, role, username });
  };

  const logout = () => {
    setAuth({ token: null, storeId: null, role: null, username: null });
    localStorage.removeItem('admin_auth');
  };

  return (
    <AuthContext.Provider value={{ ...auth, isAuthenticated: !!auth.token, isOwner: auth.role === 'OWNER', login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used within AuthProvider');
  return context;
}
