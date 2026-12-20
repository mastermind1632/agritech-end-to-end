import { useEffect, useState } from 'react';
import { donationApi } from '../../lib/api';
import { useToast } from '../Toast';
import Badge from '../Badge';
import Modal from '../Modal';
import EmptyState from '../EmptyState';
import { SkeletonCards } from '../Skeleton';
import useLang from '../../hooks/useLang';
import { date, money } from '../../lib/format';
import { UNITS, inDays, pledgeStatus, poolStatus, qty } from './helpers';

/**
 * Pooled drives. An organisation posts what it needs ("200 kg of maize meal"); several farmers each pledge a part.
 * farmers pledge, organisations manage their own drives, administrators only look.
 */
export default function Drives({ role, onChange }) {
  const toast = useToast();
  const { t } = useLang();
  const isOrg = role === 'CHARITY';
  const isFarmer = role === 'FARMER';
  const [pools, setPools] = useState(null);
  const [pledges, setPledges] = useState([]);
  const [pledging, setPledging] = useState(null);
  const [form, setForm] = useState({ quantity: '', valuePerUnit: '' });
  const [creating, setCreating] = useState(false);
  const [draft, setDraft] = useState({ title: '', product: '', unit: 'kg', targetQuantity: '', description: '', deadline: inDays(14) });
  const [viewing, setViewing] = useState(null);
  const [viewList, setViewList] = useState([]);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const load = () => {
    (isOrg ? donationApi.myPools() : donationApi.pools('open')).then(setPools).catch((e) => { toast.error(e.message); setPools([]); });
    if (isFarmer) donationApi.myPledges().then(setPledges).catch(() => {});
  };
  useEffect(() => { load(); /* eslint-disable-next-line */ }, []);
  const refresh = () => { load(); onChange?.(); };

  const submitPledge = async (e) => {
    e.preventDefault(); setError(''); setBusy(true);
    try {
      await donationApi.pledge(pledging.id, { quantity: Number(form.quantity), valuePerUnit: form.valuePerUnit ? Number(form.valuePerUnit) : null });
      setPledging(null); toast.success(t('Thank you! Your pledge was sent. Take it to the organisation and they will confirm it.')); refresh();
    } catch (err) { setError(err.message); }
    setBusy(false);
  };
  const cancelPledge = async (p) => {
    if (!window.confirm(t('Cancel this pledge?'))) return;
    try { await donationApi.cancelPledge(p.id); toast.success(t('Pledge cancelled.')); refresh(); } catch (e) { toast.error(e.message); }
  };
  const createPool = async (e) => {
    e.preventDefault(); setError(''); setBusy(true);
    try {
      await donationApi.createPool({ ...draft, targetQuantity: Number(draft.targetQuantity), deadline: draft.deadline || null });
      setCreating(false); toast.success(t('Your drive is live. Farmers can pledge now.')); refresh();
    } catch (err) { setError(err.message); }
    setBusy(false);
  };
  const closePool = async (p) => {
    if (!window.confirm(t('Close this drive? Farmers who promised produce will be told.'))) return;
    try { await donationApi.closePool(p.id); toast.success(t('Drive closed.')); refresh(); } catch (e) { toast.error(e.message); }
  };
  const openPledges = async (p) => {
    setViewing(p);
    try { setViewList(await donationApi.poolPledges(p.id)); } catch (e) { toast.error(e.message); setViewList([]); }
  };
  const received = async (pl) => {
    try {
      await donationApi.pledgeReceived(pl.id);
      toast.success(t('Received. A receipt was created for the farmer.'));
      setViewList(await donationApi.poolPledges(viewing.id)); refresh();
    } catch (e) { toast.error(e.message); }
  };

  return (
    <div className="fm-body">
      {isOrg && (
        <div className="head-actions" style={{ padding: '0 48px 16px' }}>
          <button className="primary" onClick={() => { setError(''); setCreating(true); }}>{t('+ Start a drive')}</button>
        </div>
      )}
      {!pools ? <SkeletonCards count={3} /> : !pools.length ? (
        <EmptyState icon="♡" title={isOrg ? 'No drives yet' : 'No open drives right now'}
          text={isOrg ? 'Start a drive for something you need regularly, such as maize meal or vegetables, and farmers can each give a part.'
            : 'When an organisation near you asks for help, you will see it here and can pledge a part of what they need.'}
          action={isOrg ? 'Start a drive' : null} onAction={() => setCreating(true)} />
      ) : (
        <div className="group-grid flush">
          {pools.map((p) => {
            const pct = Math.min(100, (Number(p.pledgedQuantity) / Number(p.targetQuantity)) * 100);
            const [label, tone] = poolStatus(p.status);
            return (
              <article className="group-card" key={p.id}>
                <div className="group-top"><span className="round-icon">♡</span><Badge tone={tone}>{label}</Badge></div>
                <p className="eyebrow">{p.organisationName.toUpperCase()}{p.organisationLocation ? ` · ${p.organisationLocation.toUpperCase()}` : ''}</p>
                <h2>{p.title}</h2>
                <p className="muted">
                  {t('{have} of {target} promised', { have: qty(p.pledgedQuantity, p.unit), target: qty(p.targetQuantity, p.unit) })} · {p.pledgeCount} {t(p.pledgeCount === 1 ? 'farmer' : 'farmers')}
                  {p.deadline && <><br />{t('Give by {day}', { day: date(p.deadline) })}</>}
                </p>
                {p.description && <p className="muted" style={{ marginTop: 6 }}>{p.description}</p>}
                <div className="progress"><span style={{ width: `${pct}%` }} /></div>
                <div className="group-foot">
                  <b>{t('{pct}% filled', { pct: Math.round(pct) })}</b>
                  <div className="row-wrap">
                    {p.taxReceipts && <Badge tone="info" title="This organisation can help with a tax receipt. Ask them to confirm.">Tax receipts</Badge>}
                    {isOrg && p.mine && <button className="secondary" onClick={() => openPledges(p)}>{t('See pledges')}</button>}
                    {isOrg && p.mine && (p.status === 'OPEN' || p.status === 'FILLED') && <button className="link-btn" onClick={() => closePool(p)}>{t('Close')}</button>}
                    {isFarmer && p.status === 'OPEN' && <button className="primary" onClick={() => { setError(''); setForm({ quantity: '', valuePerUnit: '' }); setPledging(p); }}>{t('Pledge →')}</button>}
                  </div>
                </div>
              </article>
            );
          })}
        </div>
      )}

      {isFarmer && pledges.length > 0 && (
        <div className="panel" style={{ margin: '0 48px 48px' }}>
          <div className="panel-head"><h2>{t('My pledges')}</h2></div>
          {pledges.map((p) => {
            const [label, tone] = pledgeStatus(p.status);
            return (
              <div className="list-row" key={p.id}>
                <span className="round-icon">♡</span>
                <div style={{ flex: 1 }}>
                  <b>{qty(p.quantity, p.unit)} {p.product}</b> · {p.poolTitle}
                  <p>{p.organisationName} · {date(p.createdAt)}</p>
                </div>
                <Badge tone={tone}>{label}</Badge>
                {p.status === 'PLEDGED' && <button className="link-btn" onClick={() => cancelPledge(p)}>{t('Cancel')}</button>}
              </div>
            );
          })}
        </div>
      )}

      <Modal open={!!pledging} title="Pledge to this drive" onClose={() => setPledging(null)}>
        {pledging && (
          <form onSubmit={submitPledge} className="modal-form">
            <p className="modal-copy">{t('{org} still needs {left} of {product}. Say how much you can give. You take it to them yourself, and they confirm when it arrives.', { org: pledging.organisationName, left: qty(pledging.remaining, pledging.unit), product: pledging.product })}</p>
            <label>{t('How much can you give? ({unit})', { unit: pledging.unit })}
              <input type="number" min="0.01" max={Number(pledging.remaining)} step="any" value={form.quantity} onChange={(e) => setForm({ ...form, quantity: e.target.value })} required />
            </label>
            <label>{t('What would one {unit} normally cost? (R, optional, shown on your receipt)', { unit: pledging.unit })}
              <input type="number" min="0" step="0.01" value={form.valuePerUnit} onChange={(e) => setForm({ ...form, valuePerUnit: e.target.value })} />
            </label>
            {error && <div className="error">{error}</div>}
            <button className="primary full" disabled={busy}>{t('Send my pledge →')}</button>
          </form>
        )}
      </Modal>

      <Modal open={creating} title="Start a drive" onClose={() => setCreating(false)}>
        <form onSubmit={createPool} className="modal-form">
          <label>{t('Short title')}<input value={draft.title} onChange={(e) => setDraft({ ...draft, title: e.target.value })} maxLength={150} placeholder={t('e.g. Maize meal for the school feeding scheme')} required /></label>
          <label>{t('What do you need?')}<input value={draft.product} onChange={(e) => setDraft({ ...draft, product: e.target.value })} maxLength={100} placeholder={t('e.g. Maize meal')} required /></label>
          <div className="form-grid">
            <label>{t('How much?')}<input type="number" min="1" step="any" value={draft.targetQuantity} onChange={(e) => setDraft({ ...draft, targetQuantity: e.target.value })} required /></label>
            <label>{t('Unit')}<select value={draft.unit} onChange={(e) => setDraft({ ...draft, unit: e.target.value })}>{UNITS.map((u) => <option key={u} value={u}>{u}</option>)}</select></label>
          </div>
          <label>{t('Last day to give')}<input type="date" min={inDays(0)} value={draft.deadline} onChange={(e) => setDraft({ ...draft, deadline: e.target.value })} /></label>
          <label>{t('Who is it for?')}<textarea rows={2} value={draft.description} onChange={(e) => setDraft({ ...draft, description: e.target.value })} maxLength={500} /></label>
          {error && <div className="error">{error}</div>}
          <button className="primary full" disabled={busy}>{t('Publish drive →')}</button>
        </form>
      </Modal>

      <Modal open={!!viewing} title="Pledges to your drive" onClose={() => setViewing(null)}>
        {viewing && (
          <div className="modal-form">
            <p className="modal-copy"><b>{viewing.title}</b></p>
            {!viewList.length ? <p className="muted">{t('Nobody has pledged yet.')}</p> : viewList.map((pl) => {
              const [label, tone] = pledgeStatus(pl.status);
              return (
                <div className="list-row" key={pl.id}>
                  <div style={{ flex: 1 }}>
                    <b>{pl.farmerName}</b> · {qty(pl.quantity, pl.unit)}
                    <p>{pl.farmerContact || ''} {Number(pl.valuePerUnit) > 0 ? `· ${money(pl.valuePerUnit)} ${t('each')}` : ''}</p>
                  </div>
                  <Badge tone={tone}>{label}</Badge>
                  {pl.status === 'PLEDGED' && <button className="primary" onClick={() => received(pl)}>{t('Received')}</button>}
                </div>
              );
            })}
          </div>
        )}
      </Modal>
    </div>
  );
}
