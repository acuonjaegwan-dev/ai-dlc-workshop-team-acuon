import { useState, useEffect } from 'react';
import { useAuth } from '../contexts/AuthContext';
import { useCart } from '../contexts/CartContext';
import { api } from '../services/api';

interface Category { id: number; name: string; }
interface Menu { id: number; name: string; price: number; description: string; imageUrl: string; categoryId: number; }

export default function MenuPage() {
  const { storeId } = useAuth();
  const { addItem } = useCart();
  const [categories, setCategories] = useState<Category[]>([]);
  const [menus, setMenus] = useState<Menu[]>([]);
  const [selectedCategory, setSelectedCategory] = useState<number | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!storeId) return;
    api.get(`/api/stores/${storeId}/categories`).then(res => {
      setCategories(res.data);
      if (res.data.length > 0) setSelectedCategory(res.data[0].id);
    });
  }, [storeId]);

  useEffect(() => {
    if (!storeId) return;
    setLoading(true);
    const params = selectedCategory ? `?categoryId=${selectedCategory}` : '';
    api.get(`/api/stores/${storeId}/menus${params}`).then(res => {
      setMenus(res.data);
      setLoading(false);
    });
  }, [storeId, selectedCategory]);

  const handleAddToCart = (menu: Menu) => {
    addItem({ menuId: menu.id, menuName: menu.name, unitPrice: menu.price });
  };

  return (
    <div style={{ padding: '16px' }}>
      <h2 style={{ marginBottom: '16px' }}>메뉴</h2>
      <div data-testid="category-tabs" style={{ display: 'flex', gap: '8px', overflowX: 'auto', marginBottom: '16px', paddingBottom: '8px' }}>
        {categories.map(cat => (
          <button key={cat.id} data-testid={`category-${cat.id}`}
            onClick={() => setSelectedCategory(cat.id)}
            style={{ padding: '10px 20px', borderRadius: '20px', whiteSpace: 'nowrap', fontSize: '14px',
              background: selectedCategory === cat.id ? '#ff6b35' : '#f0f0f0',
              color: selectedCategory === cat.id ? 'white' : '#666', border: 'none', minHeight: '44px' }}>
            {cat.name}
          </button>
        ))}
      </div>
      {loading ? <p>로딩 중...</p> : (
        <div data-testid="menu-grid" style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: '12px' }}>
          {menus.map(menu => (
            <div key={menu.id} data-testid={`menu-card-${menu.id}`} className="card" style={{ cursor: 'pointer' }}>
              {menu.imageUrl && <img src={menu.imageUrl} alt={menu.name} style={{ width: '100%', height: '120px', objectFit: 'cover', borderRadius: '8px', marginBottom: '8px' }} />}
              <h3 style={{ fontSize: '16px', marginBottom: '4px' }}>{menu.name}</h3>
              {menu.description && <p style={{ fontSize: '12px', color: '#999', marginBottom: '8px' }}>{menu.description}</p>}
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <span style={{ fontWeight: 'bold', color: '#ff6b35' }}>{menu.price.toLocaleString()}원</span>
                <button data-testid={`add-to-cart-${menu.id}`} onClick={() => handleAddToCart(menu)}
                  className="btn-primary" style={{ padding: '8px 16px', fontSize: '14px', minHeight: '44px' }}>담기</button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
