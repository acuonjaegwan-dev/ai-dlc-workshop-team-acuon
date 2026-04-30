import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';

export default function LoginPage() {
  const { isAuthenticated, login } = useAuth();
  const navigate = useNavigate();
  const [storeId, setStoreId] = useState('');
  const [tableId, setTableId] = useState('');
  const [tableNumber, setTableNumber] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (isAuthenticated) navigate('/menu', { replace: true });
  }, [isAuthenticated, navigate]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await login(Number(storeId), Number(tableId), Number(tableNumber), password);
      navigate('/menu', { replace: true });
    } catch {
      setError('인증에 실패했습니다. 정보를 확인해주세요.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '100vh', padding: '20px' }}>
      <form onSubmit={handleSubmit} data-testid="login-form" className="card" style={{ width: '100%', maxWidth: '400px' }}>
        <h1 style={{ textAlign: 'center', marginBottom: '24px', fontSize: '24px' }}>🍽️ 테이블 설정</h1>
        {error && <div data-testid="login-error" style={{ color: 'red', marginBottom: '16px', textAlign: 'center' }}>{error}</div>}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
          <input data-testid="login-store-id" type="number" placeholder="매장 ID" value={storeId} onChange={e => setStoreId(e.target.value)} required style={{ padding: '14px', borderRadius: '8px', border: '1px solid #ddd', fontSize: '16px' }} />
          <input data-testid="login-table-id" type="number" placeholder="테이블 ID" value={tableId} onChange={e => setTableId(e.target.value)} required style={{ padding: '14px', borderRadius: '8px', border: '1px solid #ddd', fontSize: '16px' }} />
          <input data-testid="login-table-number" type="number" placeholder="테이블 번호" value={tableNumber} onChange={e => setTableNumber(e.target.value)} required style={{ padding: '14px', borderRadius: '8px', border: '1px solid #ddd', fontSize: '16px' }} />
          <input data-testid="login-password" type="password" placeholder="비밀번호" value={password} onChange={e => setPassword(e.target.value)} required style={{ padding: '14px', borderRadius: '8px', border: '1px solid #ddd', fontSize: '16px' }} />
          <button data-testid="login-submit" type="submit" className="btn-primary" disabled={loading}>{loading ? '인증 중...' : '시작하기'}</button>
        </div>
      </form>
    </div>
  );
}
