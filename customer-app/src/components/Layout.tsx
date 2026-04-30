import { ReactNode } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { useCart } from '../contexts/CartContext';

export default function Layout({ children }: { children: ReactNode }) {
  const navigate = useNavigate();
  const location = useLocation();
  const { itemCount } = useCart();

  const tabs = [
    { path: '/menu', label: '메뉴', icon: '🍽️' },
    { path: '/cart', label: `장바구니${itemCount > 0 ? ` (${itemCount})` : ''}`, icon: '🛒' },
    { path: '/orders', label: '주문내역', icon: '📋' },
  ];

  return (
    <div style={{ paddingBottom: '70px' }}>
      {children}
      <nav data-testid="bottom-nav" style={{
        position: 'fixed', bottom: 0, left: 0, right: 0,
        display: 'flex', background: 'white', borderTop: '1px solid #e0e0e0',
        padding: '8px 0', zIndex: 100,
      }}>
        {tabs.map(tab => (
          <button
            key={tab.path}
            data-testid={`nav-${tab.path.slice(1)}`}
            onClick={() => navigate(tab.path)}
            style={{
              flex: 1, display: 'flex', flexDirection: 'column', alignItems: 'center',
              background: 'none', border: 'none', padding: '8px',
              color: location.pathname === tab.path ? '#ff6b35' : '#999',
              fontWeight: location.pathname === tab.path ? 'bold' : 'normal',
              fontSize: '12px', minHeight: '44px',
            }}
          >
            <span style={{ fontSize: '20px' }}>{tab.icon}</span>
            {tab.label}
          </button>
        ))}
      </nav>
    </div>
  );
}
