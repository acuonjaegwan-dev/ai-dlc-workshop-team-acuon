import { useState, useEffect } from 'react';
import { useAuth } from '../contexts/AuthContext';
import { api } from '../services/api';

interface OrderItem { menuName: string; quantity: number; unitPrice: number; subtotal: number; }
interface Order { id: number; orderNumber: string; status: string; totalAmount: number; items: OrderItem[]; createdAt: string; }

const statusLabels: Record<string, string> = { PENDING: '대기중', PREPARING: '준비중', COMPLETED: '완료' };
const statusColors: Record<string, string> = { PENDING: '#FFA726', PREPARING: '#42A5F5', COMPLETED: '#66BB6A' };

export default function OrdersPage() {
  const { storeId, tableId } = useAuth();
  const [orders, setOrders] = useState<Order[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!storeId || !tableId) return;
    // TODO: sessionId를 실제 활성 세션에서 가져와야 함
    api.get(`/api/stores/${storeId}/tables/${tableId}/orders/all`).then(res => {
      setOrders(res.data);
      setLoading(false);
    }).catch(() => setLoading(false));
  }, [storeId, tableId]);

  if (loading) return <div style={{ padding: '16px' }}>로딩 중...</div>;

  return (
    <div style={{ padding: '16px' }}>
      <h2 style={{ marginBottom: '16px' }}>주문 내역</h2>
      {orders.length === 0 ? (
        <div data-testid="orders-empty" style={{ textAlign: 'center', padding: '40px', color: '#999' }}>주문 내역이 없습니다</div>
      ) : (
        orders.map(order => (
          <div key={order.id} data-testid={`order-${order.id}`} className="card" style={{ marginBottom: '12px' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '8px' }}>
              <span style={{ fontWeight: 'bold' }}>{order.orderNumber}</span>
              <span data-testid={`order-status-${order.id}`} style={{ padding: '4px 12px', borderRadius: '12px', fontSize: '12px', fontWeight: 'bold', background: statusColors[order.status] + '20', color: statusColors[order.status] }}>
                {statusLabels[order.status] || order.status}
              </span>
            </div>
            <div style={{ fontSize: '12px', color: '#999', marginBottom: '8px' }}>{new Date(order.createdAt).toLocaleString('ko-KR')}</div>
            {order.items.map((item, idx) => (
              <div key={idx} style={{ display: 'flex', justifyContent: 'space-between', fontSize: '14px', padding: '4px 0' }}>
                <span>{item.menuName} x {item.quantity}</span>
                <span>{item.subtotal.toLocaleString()}원</span>
              </div>
            ))}
            <div style={{ borderTop: '1px solid #eee', marginTop: '8px', paddingTop: '8px', display: 'flex', justifyContent: 'space-between', fontWeight: 'bold' }}>
              <span>합계</span>
              <span style={{ color: '#ff6b35' }}>{order.totalAmount.toLocaleString()}원</span>
            </div>
          </div>
        ))
      )}
    </div>
  );
}
