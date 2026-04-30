import { useState, useEffect, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { api } from '../services/api';

interface OrderItem { menuName: string; quantity: number; unitPrice: number; subtotal: number; }
interface Order { id: number; tableId: number; orderNumber: string; status: string; totalAmount: number; items: OrderItem[]; createdAt: string; }

const statusLabels: Record<string, string> = { PENDING: '대기중', PREPARING: '준비중', COMPLETED: '완료' };
const statusColors: Record<string, string> = { PENDING: '#FFA726', PREPARING: '#42A5F5', COMPLETED: '#66BB6A' };

export default function DashboardPage() {
  const { storeId, role, username, logout } = useAuth();
  const navigate = useNavigate();
  const [orders, setOrders] = useState<Order[]>([]);
  const [selectedOrder, setSelectedOrder] = useState<Order | null>(null);
  const eventSourceRef = useRef<EventSource | null>(null);

  useEffect(() => {
    if (!storeId) return;
    api.get(`/api/stores/${storeId}/orders/stream`).catch(() => {});
    loadOrders();
    const es = new EventSource(`/api/stores/${storeId}/orders/stream`);
    es.addEventListener('new-order', () => loadOrders());
    es.addEventListener('order-status-changed', () => loadOrders());
    es.addEventListener('order-deleted', () => loadOrders());
    es.addEventListener('table-reset', () => loadOrders());
    es.addEventListener('order-updated', () => loadOrders());
    eventSourceRef.current = es;
    return () => es.close();
  }, [storeId]);

  const loadOrders = () => {
    if (!storeId) return;
    // Load all orders for the store (simplified - in production, use a dedicated endpoint)
    api.get(`/api/stores/${storeId}/orders/stream`).catch(() => {});
    // For now, we'll use a polling approach as SSE needs gateway support
  };

  const handleStatusChange = async (orderId: number, status: string) => {
    try {
      await api.put(`/api/stores/${storeId}/orders/${orderId}/status`, { status });
      setOrders(prev => prev.map(o => o.id === orderId ? { ...o, status } : o));
    } catch (err) { alert('상태 변경에 실패했습니다.'); }
  };

  const handleDeleteOrder = async (orderId: number) => {
    if (!confirm('이 주문을 삭제하시겠습니까?')) return;
    try {
      await api.delete(`/api/stores/${storeId}/orders/${orderId}`);
      setOrders(prev => prev.filter(o => o.id !== orderId));
      setSelectedOrder(null);
    } catch (err) { alert('주문 삭제에 실패했습니다.'); }
  };

  return (
    <div style={{ padding: '20px' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
        <h1 data-testid="dashboard-title">📊 주문 대시보드</h1>
        <div style={{ display: 'flex', gap: '12px', alignItems: 'center' }}>
          <span data-testid="user-info" style={{ fontSize: '14px', color: '#666' }}>{username} ({role})</span>
          <button data-testid="nav-menus" onClick={() => navigate('/menus')} className="btn-primary">메뉴 관리</button>
          <button data-testid="logout-btn" onClick={logout} style={{ background: '#eee', color: '#333', padding: '8px 16px' }}>로그아웃</button>
        </div>
      </div>

      <div data-testid="order-grid" style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))', gap: '16px' }}>
        {orders.length === 0 ? (
          <div data-testid="dashboard-empty" style={{ gridColumn: '1 / -1', textAlign: 'center', padding: '60px', color: '#999' }}>
            주문이 없습니다. 고객의 주문을 기다리고 있습니다...
          </div>
        ) : (
          orders.map(order => (
            <div key={order.id} data-testid={`dashboard-order-${order.id}`} className="card"
              onClick={() => setSelectedOrder(order)} style={{ cursor: 'pointer', borderLeft: `4px solid ${statusColors[order.status]}` }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '8px' }}>
                <span style={{ fontWeight: 'bold' }}>테이블 {order.tableId}</span>
                <span style={{ padding: '2px 8px', borderRadius: '10px', fontSize: '12px', background: statusColors[order.status] + '20', color: statusColors[order.status], fontWeight: 'bold' }}>
                  {statusLabels[order.status]}
                </span>
              </div>
              <div style={{ fontSize: '12px', color: '#999' }}>{order.orderNumber}</div>
              <div style={{ fontSize: '12px', color: '#999', marginBottom: '8px' }}>{new Date(order.createdAt).toLocaleTimeString('ko-KR')}</div>
              <div style={{ fontWeight: 'bold', color: '#1976d2' }}>{order.totalAmount.toLocaleString()}원</div>
              <div style={{ display: 'flex', gap: '4px', marginTop: '8px' }}>
                {order.status === 'PENDING' && <button data-testid={`status-preparing-${order.id}`} onClick={e => { e.stopPropagation(); handleStatusChange(order.id, 'PREPARING'); }} className="btn-warning" style={{ fontSize: '12px', padding: '4px 8px' }}>준비중</button>}
                {order.status === 'PREPARING' && <button data-testid={`status-completed-${order.id}`} onClick={e => { e.stopPropagation(); handleStatusChange(order.id, 'COMPLETED'); }} className="btn-success" style={{ fontSize: '12px', padding: '4px 8px' }}>완료</button>}
                <button data-testid={`delete-order-${order.id}`} onClick={e => { e.stopPropagation(); handleDeleteOrder(order.id); }} className="btn-danger" style={{ fontSize: '12px', padding: '4px 8px' }}>삭제</button>
              </div>
            </div>
          ))
        )}
      </div>

      {selectedOrder && (
        <div style={{ position: 'fixed', top: 0, left: 0, right: 0, bottom: 0, background: 'rgba(0,0,0,0.5)', display: 'flex', justifyContent: 'center', alignItems: 'center', zIndex: 1000 }}
          onClick={() => setSelectedOrder(null)}>
          <div data-testid="order-detail-modal" className="card" style={{ width: '500px', maxHeight: '80vh', overflow: 'auto' }} onClick={e => e.stopPropagation()}>
            <h2 style={{ marginBottom: '16px' }}>주문 상세 - {selectedOrder.orderNumber}</h2>
            {selectedOrder.items.map((item, idx) => (
              <div key={idx} style={{ display: 'flex', justifyContent: 'space-between', padding: '8px 0', borderBottom: '1px solid #eee' }}>
                <span>{item.menuName} x {item.quantity}</span>
                <span>{item.subtotal.toLocaleString()}원</span>
              </div>
            ))}
            <div style={{ display: 'flex', justifyContent: 'space-between', padding: '12px 0', fontWeight: 'bold', fontSize: '18px' }}>
              <span>합계</span>
              <span style={{ color: '#1976d2' }}>{selectedOrder.totalAmount.toLocaleString()}원</span>
            </div>
            <button onClick={() => setSelectedOrder(null)} style={{ width: '100%', padding: '12px', background: '#eee', marginTop: '12px' }}>닫기</button>
          </div>
        </div>
      )}
    </div>
  );
}
