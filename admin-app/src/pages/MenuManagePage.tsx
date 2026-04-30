import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { api } from '../services/api';

interface Category { id: number; name: string; sortOrder: number; }
interface Menu { id: number; name: string; price: number; description: string; imageUrl: string; categoryId: number; sortOrder: number; }

export default function MenuManagePage() {
  const { storeId, isOwner } = useAuth();
  const navigate = useNavigate();
  const [categories, setCategories] = useState<Category[]>([]);
  const [menus, setMenus] = useState<Menu[]>([]);
  const [selectedCategory, setSelectedCategory] = useState<number | null>(null);
  const [showForm, setShowForm] = useState(false);
  const [editMenu, setEditMenu] = useState<Menu | null>(null);
  const [form, setForm] = useState({ name: '', price: '', description: '', categoryId: '' });

  useEffect(() => {
    if (!storeId) return;
    api.get(`/api/stores/${storeId}/categories`).then(res => setCategories(res.data));
    loadMenus();
  }, [storeId]);

  const loadMenus = (catId?: number) => {
    if (!storeId) return;
    const params = catId ? `?categoryId=${catId}` : '';
    api.get(`/api/stores/${storeId}/menus${params}`).then(res => setMenus(res.data));
  };

  const handleSave = async () => {
    if (!storeId) return;
    const data = { name: form.name, price: Number(form.price), description: form.description, categoryId: Number(form.categoryId) };
    try {
      if (editMenu) {
        await api.put(`/api/stores/${storeId}/menus/${editMenu.id}`, data);
      } else {
        await api.post(`/api/stores/${storeId}/menus`, data);
      }
      setShowForm(false); setEditMenu(null); setForm({ name: '', price: '', description: '', categoryId: '' });
      loadMenus(selectedCategory || undefined);
    } catch { alert('저장에 실패했습니다.'); }
  };

  const handleDelete = async (menuId: number) => {
    if (!confirm('이 메뉴를 삭제하시겠습니까?')) return;
    try {
      await api.delete(`/api/stores/${storeId}/menus/${menuId}`);
      loadMenus(selectedCategory || undefined);
    } catch { alert('삭제에 실패했습니다.'); }
  };

  const openEdit = (menu: Menu) => {
    setEditMenu(menu);
    setForm({ name: menu.name, price: String(menu.price), description: menu.description || '', categoryId: String(menu.categoryId) });
    setShowForm(true);
  };

  if (!isOwner) {
    return (
      <div style={{ padding: '20px', textAlign: 'center' }}>
        <h2>권한이 없습니다</h2>
        <p>메뉴 관리는 사장님(OWNER)만 가능합니다.</p>
        <button onClick={() => navigate('/dashboard')} className="btn-primary" style={{ marginTop: '16px' }}>대시보드로 돌아가기</button>
      </div>
    );
  }

  return (
    <div style={{ padding: '20px' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
        <h1>🍽️ 메뉴 관리</h1>
        <div style={{ display: 'flex', gap: '8px' }}>
          <button data-testid="add-menu-btn" onClick={() => { setEditMenu(null); setForm({ name: '', price: '', description: '', categoryId: categories[0]?.id?.toString() || '' }); setShowForm(true); }} className="btn-primary">메뉴 추가</button>
          <button onClick={() => navigate('/dashboard')} style={{ background: '#eee', color: '#333', padding: '8px 16px' }}>대시보드</button>
        </div>
      </div>

      <div style={{ display: 'flex', gap: '8px', marginBottom: '16px', flexWrap: 'wrap' }}>
        <button onClick={() => { setSelectedCategory(null); loadMenus(); }} style={{ padding: '8px 16px', borderRadius: '20px', background: !selectedCategory ? '#1976d2' : '#eee', color: !selectedCategory ? 'white' : '#333' }}>전체</button>
        {categories.map(cat => (
          <button key={cat.id} onClick={() => { setSelectedCategory(cat.id); loadMenus(cat.id); }}
            style={{ padding: '8px 16px', borderRadius: '20px', background: selectedCategory === cat.id ? '#1976d2' : '#eee', color: selectedCategory === cat.id ? 'white' : '#333' }}>{cat.name}</button>
        ))}
      </div>

      <table data-testid="menu-table" style={{ width: '100%', borderCollapse: 'collapse', background: 'white', borderRadius: '8px', overflow: 'hidden' }}>
        <thead>
          <tr style={{ background: '#f5f5f5' }}>
            <th style={{ padding: '12px', textAlign: 'left' }}>메뉴명</th>
            <th style={{ padding: '12px', textAlign: 'right' }}>가격</th>
            <th style={{ padding: '12px', textAlign: 'left' }}>카테고리</th>
            <th style={{ padding: '12px', textAlign: 'center' }}>관리</th>
          </tr>
        </thead>
        <tbody>
          {menus.map(menu => (
            <tr key={menu.id} data-testid={`menu-row-${menu.id}`} style={{ borderBottom: '1px solid #eee' }}>
              <td style={{ padding: '12px' }}>{menu.name}</td>
              <td style={{ padding: '12px', textAlign: 'right' }}>{menu.price.toLocaleString()}원</td>
              <td style={{ padding: '12px' }}>{categories.find(c => c.id === menu.categoryId)?.name || '-'}</td>
              <td style={{ padding: '12px', textAlign: 'center' }}>
                <button data-testid={`edit-menu-${menu.id}`} onClick={() => openEdit(menu)} style={{ marginRight: '8px', background: '#eee', padding: '4px 12px' }}>수정</button>
                <button data-testid={`delete-menu-${menu.id}`} onClick={() => handleDelete(menu.id)} className="btn-danger" style={{ padding: '4px 12px' }}>삭제</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      {showForm && (
        <div style={{ position: 'fixed', top: 0, left: 0, right: 0, bottom: 0, background: 'rgba(0,0,0,0.5)', display: 'flex', justifyContent: 'center', alignItems: 'center', zIndex: 1000 }}>
          <div data-testid="menu-form-modal" className="card" style={{ width: '500px', padding: '24px' }}>
            <h2 style={{ marginBottom: '16px' }}>{editMenu ? '메뉴 수정' : '메뉴 추가'}</h2>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <input data-testid="menu-form-name" placeholder="메뉴명" value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} style={{ padding: '10px', border: '1px solid #ddd', borderRadius: '6px' }} />
              <input data-testid="menu-form-price" type="number" placeholder="가격" value={form.price} onChange={e => setForm({ ...form, price: e.target.value })} style={{ padding: '10px', border: '1px solid #ddd', borderRadius: '6px' }} />
              <textarea data-testid="menu-form-description" placeholder="설명" value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} style={{ padding: '10px', border: '1px solid #ddd', borderRadius: '6px', minHeight: '80px' }} />
              <select data-testid="menu-form-category" value={form.categoryId} onChange={e => setForm({ ...form, categoryId: e.target.value })} style={{ padding: '10px', border: '1px solid #ddd', borderRadius: '6px' }}>
                {categories.map(cat => <option key={cat.id} value={cat.id}>{cat.name}</option>)}
              </select>
              <div style={{ display: 'flex', gap: '8px', justifyContent: 'flex-end' }}>
                <button onClick={() => setShowForm(false)} style={{ background: '#eee', padding: '10px 20px' }}>취소</button>
                <button data-testid="menu-form-save" onClick={handleSave} className="btn-primary" style={{ padding: '10px 20px' }}>저장</button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
