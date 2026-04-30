import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { useCart } from '../contexts/CartContext';
import { api } from '../services/api';

export default function CartPage() {
  const { storeId, tableId } = useAuth();
  const { items, updateQuantity, removeItem, clearCart, totalAmount } = useCart();
  const navigate = useNavigate();
  const [orderResult, setOrderResult] = useState<string | null>(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleOrder = async () => {
    if (items.length === 0) return;
    setLoading(true);
    setError('');
    try {
      const response = await api.post(`/api/stores/${storeId}/orders`, {
        tableId,
        items: items.map(i => ({ menuId: i.menuId, menuName: i.menuName, quantity: i.quantity, unitPrice: i.unitPrice })),
      });
      setOrderResult(response.data.orderNumber);
      clearCart();
      setTimeout(() => navigate('/menu', { replace: true }), 5000);
    } catch {
      setError('주문에 실패했습니다. 다시 시도해주세요.');
    } finally {
      setLoading(false);
    }
  };

  if (orderResult) {
    return (
      <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', minHeight: '60vh', padding: '20px' }}>
        <div data-testid="order-success" className="card" style={{ textAlign: 'center', padding: '32px' }}>
          <h2 style={{ color: '#4CAF50', marginBottom: '16px' }}>✅ 주문 완료!</h2>
          <p style={{ fontSize: '24px', fontWeight: 'bold', marginBottom: '8px' }}>{orderResult}</p>
          <p style={{ color: '#999' }}>5초 후 메뉴 화면으로 이동합니다</p>
        </div>
      </div>
    );
  }

  return (
    <div style={{ padding: '16px' }}>
      <h2 style={{ marginBottom: '16px' }}>장바구니</h2>
      {error && <div data-testid="cart-error" style={{ color: 'red', marginBottom: '16px' }}>{error}</div>}
      {items.length === 0 ? (
        <div data-testid="cart-empty" style={{ textAlign: 'center', padding: '40px', color: '#999' }}>
          <p>장바구니가 비어있습니다</p>
          <button className="btn-primary" onClick={() => navigate('/menu')} style={{ marginTop: '16px' }}>메뉴 보기</button>
        </div>
      ) : (
        <>
          {items.map(item => (
            <div key={item.menuId} data-testid={`cart-item-${item.menuId}`} className="card" style={{ marginBottom: '12px', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <div>
                <h3 style={{ fontSize: '16px' }}>{item.menuName}</h3>
                <p style={{ color: '#ff6b35', fontWeight: 'bold' }}>{(item.unitPrice * item.quantity).toLocaleString()}원</p>
              </div>
              <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                <button data-testid={`qty-decrease-${item.menuId}`} onClick={() => updateQuantity(item.menuId, item.quantity - 1)} className="btn-secondary" style={{ width: '44px', height: '44px', padding: 0 }}>-</button>
                <span data-testid={`qty-value-${item.menuId}`} style={{ minWidth: '30px', textAlign: 'center', fontWeight: 'bold' }}>{item.quantity}</span>
                <button data-testid={`qty-increase-${item.menuId}`} onClick={() => updateQuantity(item.menuId, item.quantity + 1)} className="btn-secondary" style={{ width: '44px', height: '44px', padding: 0 }}>+</button>
                <button data-testid={`remove-item-${item.menuId}`} onClick={() => removeItem(item.menuId)} style={{ background: 'none', color: '#999', fontSize: '20px', minWidth: '44px', minHeight: '44px' }}>✕</button>
              </div>
            </div>
          ))}
          <div style={{ position: 'fixed', bottom: '70px', left: 0, right: 0, padding: '16px', background: 'white', borderTop: '1px solid #e0e0e0' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '12px' }}>
              <span style={{ fontSize: '18px', fontWeight: 'bold' }}>총 금액</span>
              <span data-testid="cart-total" style={{ fontSize: '18px', fontWeight: 'bold', color: '#ff6b35' }}>{totalAmount.toLocaleString()}원</span>
            </div>
            <button data-testid="order-submit" onClick={handleOrder} className="btn-primary" disabled={loading} style={{ width: '100%', padding: '16px', fontSize: '18px' }}>
              {loading ? '주문 중...' : `${totalAmount.toLocaleString()}원 주문하기`}
            </button>
          </div>
        </>
      )}
    </div>
  );
}
