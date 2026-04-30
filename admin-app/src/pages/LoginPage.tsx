import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';

export default function LoginPage() {
  const { isAuthenticated, login } = useAuth();
  const navigate = useNavigate();
  const [storeId, setStoreId] = useState('');
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (isAuthenticated) navigate('/dashboard', { replace: true });
  }, [isAuthenticated, navigate]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(''); setLoading(true);
    try {
      await login(Number(storeId), username, password);
      navigate('/dashboard', { replace: true });
    } catch (err: any) {
      setError(err.response?.status === 423 ? '계정이 잠겼습니다. 30분 후 다시 시도해주세요.' : '로그인에 실패했습니다.');
    } finally { setLoading(false); }
  };

  return (
    <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '100vh', background: '#f0f2f5' }}>
      <form onSubmit={handleSubmit} data-testid="admin-login-form" className="card" style={{ width: '400px', padding: '32px' }}>
        <h1 style={{ textAlign: 'center', marginBottom: '24px' }}>🏪 매장 관리자</h1>
        {error && <div data-testid="admin-login-error" style={{ color: 'red', marginBottom: '16px', textAlign: 'center' }}>{error}</div>}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
          <input data-testid="admin-store-id" type="number" placeholder="매장 ID" value={storeId} onChange={e => setStoreId(e.target.value)} required style={{ padding: '12px', borderRadius: '6px', border: '1px solid #ddd', fontSize: '14px' }} />
          <input data-testid="admin-username" type="text" placeholder="사용자명" value={username} onChange={e => setUsername(e.target.value)} required style={{ padding: '12px', borderRadius: '6px', border: '1px solid #ddd', fontSize: '14px' }} />
          <input data-testid="admin-password" type="password" placeholder="비밀번호" value={password} onChange={e => setPassword(e.target.value)} required style={{ padding: '12px', borderRadius: '6px', border: '1px solid #ddd', fontSize: '14px' }} />
          <button data-testid="admin-login-submit" type="submit" className="btn-primary" disabled={loading} style={{ padding: '14px' }}>{loading ? '로그인 중...' : '로그인'}</button>
        </div>
      </form>
    </div>
  );
}
