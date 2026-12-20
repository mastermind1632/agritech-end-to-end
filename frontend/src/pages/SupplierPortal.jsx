import { useEffect, useState } from 'react';
import Modal from '../components/Modal';
import useLive from '../hooks/useLive';
import { api, marketApi } from '../lib/api';
import useLang from '../hooks/useLang';
import { productImageUrl, shrinkImage } from '../lib/market';

const emptySupplier = { name: '', location: '', contact: '' };
const emptyProduct = { productName: '', price: '', comparisonKey: '', packSize: '', packUnit: '' };

export default function SupplierPortal({ farmer }) {
  const { t } = useLang();
  const [suppliers, setSuppliers] = useState([]);
  const [selected, setSelected] = useState('');
  const [loadError, setLoadError] = useState('');
  const [supplierModal, setSupplierModal] = useState(null);
  const [productModal, setProductModal] = useState(null);
  const [photo, setPhoto] = useState(null);
  const [sForm, setSForm] = useState(emptySupplier);
  const [pForm, setPForm] = useState(emptyProduct);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [flash, setFlash] = useState('');

  const loadSuppliers = async (pick) => {
    try {
      const list = (await (farmer?.role === 'ADMIN' ? marketApi.suppliers() : marketApi.mine())) || [];
      setSuppliers(list);
      setSelected((cur) => pick ?? (list.some((s) => s.id === cur) ? cur : list[0]?.id || ''));
    } catch (e) { setLoadError(e.message); }
  };
  useEffect(() => { loadSuppliers(); }, []);

  const { data, error: dataError, refresh } = useLive(async () => {
    const [products, notifications, count] = await Promise.all([
      marketApi.products(selected), api(`/notifications/supplier/${selected}`), api(`/notifications/supplier/${selected}/unread-count`)
    ]);
    return { products: products || [], notifications: notifications || [], count: count || 0 };
  }, [selected], { enabled: !!selected, interval: 10000 });
  const { products = [], notifications = [], count = 0 } = data || {};
  const current = suppliers.find((s) => s.id === selected);

  const note = (m) => { setFlash(t(m)); setTimeout(() => setFlash(''), 3500); };
  const run = async (fn, done) => {
    setError(''); setBusy(true);
    try { await fn(); done(); } catch (e) { setError(e.message); } finally { setBusy(false); }
  };

  const openNewSupplier = () => { setSForm(emptySupplier); setError(''); setSupplierModal('new'); };
  const openEditSupplier = () => { setSForm({ name: current.name || '', location: current.location || '', contact: current.contact || '' }); setError(''); setSupplierModal('edit'); };
  const saveSupplier = (e) => {
    e.preventDefault();
    run(async () => {
      if (supplierModal === 'new') { const created = await marketApi.createSupplier(sForm); await loadSuppliers(created.id); note('Supplier added.'); }
      else { await marketApi.updateSupplier(selected, sForm); await loadSuppliers(selected); note('Supplier updated.'); }
    }, () => setSupplierModal(null));
  };
  const removeSupplier = async () => {
    if (!window.confirm(t('Delete supplier "{name}"? Its products will no longer be reachable.', { name: current.name }))) return;
    try { await marketApi.deleteSupplier(selected); await loadSuppliers(''); note('Supplier deleted.'); } catch (e) { setLoadError(e.message); }
  };

  const openNewProduct = () => { setPForm(emptyProduct); setError(''); setProductModal('new'); };
  const openEditProduct = (p) => { setPForm({ productName: p.productName, price: String(p.price),
    comparisonKey: p.comparisonKey || '', packSize: p.packSize == null ? '' : String(p.packSize), packUnit: p.packUnit || '' }); setError(''); setProductModal(p); };
  const saveProduct = (e) => {
    e.preventDefault();
    const body = { productName: pForm.productName, price: Number(pForm.price), comparisonKey: pForm.comparisonKey,
      packSize: pForm.packSize === '' ? null : Number(pForm.packSize), packUnit: pForm.packUnit };
    run(async () => {
      const saved = productModal === 'new' ? await marketApi.addProduct(selected, body) : await marketApi.updateProduct(productModal.id, body);
      if (photo) await marketApi.uploadProductImage(saved.id, await shrinkImage(photo));
      note(productModal === 'new' ? 'Product added.' : 'Product updated.');
      await refresh();
    }, () => setProductModal(null));
  };
  const removeProduct = async (p) => {
    if (!window.confirm(t('Delete "{item}"?', { item: p.productName }))) return;
    try { await marketApi.deleteProduct(p.id); note('Product deleted.'); refresh(); } catch (e) { setLoadError(e.message); }
  };
  const markRead = async (id) => { try { await api(`/notifications/${id}/read`, { method: 'PUT' }); refresh(); } catch (e) { setLoadError(e.message); } };

  return (
    <>
      <div className="page-head">
        <div><p className="eyebrow">{t('FOR SUPPLIERS')}</p><h1>{t('Supplier portal')}</h1><p className="muted">{t('List the suppliers and products you sell here. Farmers will see them in the Supplier Shop and can buy them together through Group Orders.')}</p></div>
        <div className="head-actions">
          {suppliers.length > 0 && <select className="filter" value={selected} onChange={(e) => setSelected(e.target.value)}>{suppliers.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}</select>}
          <button className="primary" onClick={openNewSupplier}>{t('+ Add supplier')}</button>
        </div>
      </div>
      {flash && <div className="notice">{flash}</div>}
      {(dataError || loadError) && <div className="error">{loadError || dataError}</div>}

      {!suppliers.length ? (
        <div className="empty"><span className="empty-icon">▤</span><b>{t('No suppliers yet')}</b><p>{t('Add your first supplier, then list products for it.')}</p><button className="primary" onClick={openNewSupplier}>{t('+ Add supplier')}</button></div>
      ) : (
        <>
          <section className="stats">
            <div className="stat-card"><span>{t('Listed products')}</span><strong>{products.length}</strong><small>{t('Active catalogue')}</small></div>
            <div className="stat-card"><span>{t('Unread alerts')}</span><strong>{count}</strong><small className="positive">{t('Group-order activity')}</small></div>
            <div className="stat-card"><span>{t('Location')}</span><strong>{current?.location || '—'}</strong><small>{current?.contact || t('No contact set')}</small></div>
          </section>
          <div className="head-actions" style={{ padding: '0 48px 16px' }}>
            <button className="secondary" onClick={openEditSupplier}>{t('Edit supplier')}</button>
            <button className="secondary" onClick={removeSupplier}>{t('Delete supplier')}</button>
          </div>
          <div className="dashboard-grid">
            <section className="panel">
              <div className="panel-head"><div><p className="eyebrow">{t('CATALOGUE')}</p><h2>{t('Products')}</h2></div><button className="primary" onClick={openNewProduct}>{t('+ Add product')}</button></div>
              {products.map((p) => (
                <div className="list-row" key={p.id}>{p.imageId
                    ? <img src={productImageUrl(p.imageId)} alt="" loading="lazy" style={{ width: 44, height: 44, objectFit: 'cover', borderRadius: 10 }} />
                    : <span className="round-icon">❧</span>}
                  <div style={{ flex: 1 }}><b>{p.productName}</b><p>{t('Listed at R {price}', { price: Number(p.price).toFixed(2) })}</p></div>
                  <button className="text-button" onClick={() => openEditProduct(p)}>{t('Edit')}</button>
                  <button className="text-button" onClick={() => removeProduct(p)}>{t('Delete')}</button>
                </div>))}
              {!products.length && <div className="empty"><span className="empty-icon">▤</span><b>{t('No products listed')}</b><p>{t('Click "Add product" to list your first item.')}</p></div>}
            </section>
            <section className="panel">
              <div className="panel-head"><div><p className="eyebrow">{t('INBOX')}</p><h2>{t('Group-order alerts')}</h2></div></div>
              {notifications.slice(0, 10).map((n) => (
                <div className="list-row" key={n.id}><span className="round-icon">◔</span>
                  <div style={{ flex: 1 }}><b>{n.read ? t('Read') : t('New alert')}</b><p>{t(n.message)}</p></div>
                  {!n.read && <button className="text-button" onClick={() => markRead(n.id)}>{t('Mark read')}</button>}
                </div>))}
              {!notifications.length && <div className="empty"><span className="empty-icon">◔</span><b>{t('No alerts')}</b><p>{t("Alerts appear when farmers create or join group orders for this supplier's products.")}</p></div>}
            </section>
          </div>
        </>
      )}

      <Modal open={!!supplierModal} title={supplierModal === 'edit' ? 'Edit supplier' : 'Add supplier'} onClose={() => setSupplierModal(null)}>
        <form onSubmit={saveSupplier} className="modal-form">
          <label>{t('Name')}<input value={sForm.name} onChange={(e) => setSForm({ ...sForm, name: e.target.value })} placeholder="Limpopo Agri Co-op" required /></label>
          <label>{t('Location')}<input value={sForm.location} onChange={(e) => setSForm({ ...sForm, location: e.target.value })} placeholder="Polokwane" /></label>
          <label>{t('Contact')}<input value={sForm.contact} onChange={(e) => setSForm({ ...sForm, contact: e.target.value })} placeholder="015 123 4567" /></label>
          {error && <div className="error" style={{ margin: 0 }}>{error}</div>}
          <button className="primary full" disabled={busy}>{busy ? t('Saving…') : t('Save supplier →')}</button>
        </form>
      </Modal>
      <Modal open={!!productModal} title={productModal === 'new' ? 'Add product' : 'Edit product'} onClose={() => { setPhoto(null); setProductModal(null); }}>
        <form onSubmit={saveProduct} className="modal-form">
          <label>{t('Product name')}<input value={pForm.productName} onChange={(e) => setPForm({ ...pForm, productName: e.target.value })} placeholder="50kg NPK fertilizer" required /></label>
          <label>{t('Price (ZAR)')}<input type="number" min="0" step="0.01" inputMode="decimal" value={pForm.price} onChange={(e) => setPForm({ ...pForm, price: e.target.value })} required /></label>
          <label>{t('Product specification code (optional)')}<input maxLength={150} value={pForm.comparisonKey}
            onChange={e => setPForm({ ...pForm, comparisonKey: e.target.value })} /></label>
          <label>{t('Pack size')}<input type="number" min="0.001" max="999999999.999" step="0.001" value={pForm.packSize}
            onChange={e => setPForm({ ...pForm, packSize: e.target.value })} required={!!pForm.comparisonKey} /></label>
          <label>{t('Pack unit')}<select value={pForm.packUnit} onChange={e => setPForm({ ...pForm, packUnit: e.target.value })}
            required={!!pForm.comparisonKey}><option value="">{t('Not recorded')}</option><option value="kg">kg</option>
            <option value="l">{t('litres')}</option><option value="unit">{t('units')}</option></select></label>
          <label>{t('Product photo (optional)')}<input type="file" accept="image/*" onChange={(e) => setPhoto(e.target.files[0] || null)} /></label>
          {productModal && productModal !== 'new' && productModal.imageId && !photo && (
            <div><img src={productImageUrl(productModal.imageId)} alt="" style={{ maxWidth: 120, borderRadius: 8, display: 'block', marginBottom: 6 }} />
              <button type="button" className="text-button" onClick={() => run(async () => { await marketApi.removeProductImage(productModal.id); await refresh(); }, () => setProductModal(null))}>{t('Remove photo')}</button></div>)}
          {error && <div className="error" style={{ margin: 0 }}>{error}</div>}
          <button className="primary full" disabled={busy}>{busy ? t('Saving…') : t('Save product →')}</button>
        </form>
      </Modal>
    </>
  );
}
