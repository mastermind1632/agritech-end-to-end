import { useEffect, useState } from 'react';
import { donationApi } from '../../lib/api';
import { useToast } from '../Toast';
import Badge from '../Badge';
import Modal from '../Modal';
import EmptyState from '../EmptyState';
import { SkeletonCards } from '../Skeleton';
import useLang from '../../hooks/useLang';
import { date, money } from '../../lib/format';
import { daysLabel, offerStatus, qty } from './helpers';

/** For an approved organisation: produce it can collect, and what it has already said it will collect. */
export default function Collect({ onChange, goTab }) {
  const toast = useToast();
  const { t } = useLang();
  const [everything, setEverything] = useState(false);
  const [open, setOpen] = useState(null);
  const [mine, setMine] = useState(null);
  const [receiving, setReceiving] = useState(null);
  const [amount, setAmount] = useState('');
  const [busy, setBusy] = useState(false);

  const load = () => {
    donationApi.nearby(everything).then(setOpen).catch((e) => { toast.error(e.message); setOpen([]); });
    donationApi.claimed().then(setMine).catch((e) => { toast.error(e.message); setMine([]); });
  };
  useEffect(() => { setOpen(null); load(); /* eslint-disable-next-line */ }, [everything]);
  const refresh = () => { load(); onChange?.(); };

  const act = async (fn, ok) => {
    setBusy(true);
    try { await fn(); toast.success(ok); refresh(); } catch (e) { toast.error(e.message); refresh(); }
    setBusy(false);
  };
  const claim = (o) => act(() => donationApi.claim(o.id), t('Thank you. The farmer has been told you are coming.'));
  const release = (o) => window.confirm(t('Tell the farmer you can no longer collect this? It will be offered to other organisations.'))
    && act(() => donationApi.release(o.id), t('The offer was handed back.'));
  const confirmReceived = async (e) => {
    e.preventDefault();
    await act(() => donationApi.received(receiving.id, Number(amount)), t('Received. A receipt was created for the farmer.'));
    setReceiving(null);
  };

  const active = (mine || []).filter((o) => o.status === 'CLAIMED');
  const done = (mine || []).filter((o) => o.status !== 'CLAIMED');

  return (
    <div className="fm-body">
      {active.length > 0 && (
        <>
          <h2 style={{ padding: '0 48px', fontFamily: 'Manrope' }}>{t('You are collecting')}</h2>
          <div className="group-grid flush">
            {active.map((o) => (
              <article className="group-card" key={o.id}>
                <div className="group-top"><span className="round-icon">❧</span><Badge tone="warn">{offerStatus(o, true)[0]}</Badge></div>
                <h2>{qty(o.quantity, o.unit)} {o.product}</h2>
                <p className="muted">
                  {t('Collect by {day}', { day: date(o.collectBy) })}<br />
                  <b>{o.farmerName}</b>{o.farmerContact ? ` · ${o.farmerContact}` : ''}<br />
                  {o.pickupDetails || o.location}
                </p>
                {o.conditionNote && <p className="muted" style={{ marginTop: 6 }}>{o.conditionNote}</p>}
                <div className="group-foot" style={{ marginTop: 12 }}>
                  <button className="link-btn" onClick={() => release(o)}>{t('We cannot make it')}</button>
                  <button className="primary" onClick={() => { setReceiving(o); setAmount(String(Number(o.quantity))); }}>{t('We received it')}</button>
                </div>
              </article>
            ))}
          </div>
        </>
      )}

      <div className="page-head" style={{ padding: '8px 48px 12px' }}>
        <h2 style={{ fontFamily: 'Manrope', margin: 0 }}>{t('Fresh produce to collect')}</h2>
        <label className="row-wrap" style={{ fontSize: 12 }}>
          <input type="checkbox" checked={everything} onChange={(e) => setEverything(e.target.checked)} /> {t('Also show offers outside my area')}
        </label>
      </div>
      {!open ? <SkeletonCards count={3} /> : !open.length ? (
        <EmptyState icon="❧" title="Nothing to collect right now"
          text="When a farmer near you has produce that will spoil, you will be told straight away and it will appear here." />
      ) : (
        <div className="group-grid flush">
          {open.map((o) => (
            <article className="group-card" key={o.id}>
              <div className="group-top">
                <span className="round-icon">❧</span>
                <Badge tone={o.daysLeft <= 1 ? 'bad' : 'warn'}>{daysLabel(o.daysLeft)}</Badge>
              </div>
              <h2>{qty(o.quantity, o.unit)} {o.product}</h2>
              <p className="muted">
                {o.location}{o.distanceKm != null ? ` · ${t('{km} km away', { km: o.distanceKm })}` : ''}<br />
                {t('Worth about {value}', { value: money(o.estimatedValue) })} · {t('Collect by {day}', { day: date(o.collectBy) })}
              </p>
              {o.conditionNote && <p className="muted" style={{ marginTop: 6 }}>{o.conditionNote}</p>}
              <div className="group-foot" style={{ marginTop: 12 }}>
                <span />
                <button className="primary" disabled={busy} onClick={() => claim(o)}>{t('We will collect it')}</button>
              </div>
            </article>
          ))}
        </div>
      )}

      {done.length > 0 && (
        <p className="muted" style={{ padding: '0 48px 32px' }}>
          {t('{n} earlier donations received.', { n: done.filter((o) => o.status === 'COLLECTED').length })}{' '}
          <button className="link-btn" onClick={() => goTab('receipts')}>{t('See receipts')}</button>
        </p>
      )}

      <Modal open={!!receiving} title="Confirm what you received" onClose={() => setReceiving(null)}>
        {receiving && (
          <form onSubmit={confirmReceived} className="modal-form">
            <p className="modal-copy">{t('The farmer offered {q}. If you received less, change the amount. This creates the donation receipt.', { q: qty(receiving.quantity, receiving.unit) })}</p>
            <label>{t('Amount received ({unit})', { unit: receiving.unit })}
              <input type="number" min="0.01" max={Number(receiving.quantity)} step="any" value={amount} onChange={(e) => setAmount(e.target.value)} required />
            </label>
            <button className="primary full" disabled={busy}>{t('Confirm and create receipt')}</button>
          </form>
        )}
      </Modal>
    </div>
  );
}
