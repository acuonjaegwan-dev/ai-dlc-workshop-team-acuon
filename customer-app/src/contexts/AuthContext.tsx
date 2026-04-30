import { createContext, useContext, useState, useEffect, ReactNode } from 'react';
import { api } from '../services/api';

interface AuthState {
  token: string | null;
  storeId: number | null;
  tableId: number | null;
  tableNumber: number | null;
}

interface AuthContextType extends AuthState {
  isAuthenticated: boolean;
  login: (storeId: number, tableId: number, tableNumber: number, password: string) => Promise<void>;
}

const AuthContext = createContext<AuthContextType | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [auth, setAuth] = useState<AuthState>(() => {
    const saved = localStorage.getItem('table_auth');
    return saved ? JSON.parse(saved) : { token: null, storeId: null, tableId: null, tableNumber: null };
  });

  useEffect(() => {
    if (auth.token) {
      localStorage.setItem('table_auth', JSON.stringify(auth));
      api.defaults.headers.common['Authorization'] = `Bearer ${auth.token}`;
    }
  }, [auth]);

  const login = async (storeId: number, tableId: number, tableNumber: number, password: string) => {
    const response = await api.post('/api/auth/table/login', { storeId, tableId, tableNumber, password });
    const { token } = response.data;
    setAuth({ token, storeId, tableId, tableNumber });
  };

  return (
    <AuthContext.Provider value={{ ...auth, isAuthenticated: !!auth.token, login }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used within AuthProvider');
  return context;
}
