import { useState } from 'react';
import Modal from '../Modal';
import Badge from '../Badge';
import { donationApi } from '../../lib/api';
import { useToast } from '../Toast';
import useLang from '../../hooks/useLang';
import { money } from '../../lib/format';
import { UNITS, inDays, qty, currentPlace } from './helpers';

/**
 * Step 1: what the farmer has. Step 2: the choices side by side (give it away, sell it cheaper, keep selling), with
 * our suggestion marked, so the farmer picks the outcome that is worth the most to them.
 */
export default function OfferDialog({ open, farmer, onClose, onDone, setPage }) {
  const toast = useToast();
  const { t } = useLang();
  const fresh = () => ({ product: '', unit: 'kg', quantity: '', valuePerUnit: '', collectBy: inDays(2), location: farmer.location || '',
    latitude: null, longitude: null, pickupDetails: '', conditionNote: '' });
  const [form, setForm] = useState(fresh);
  const [options, setOptions] = useState(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  const set = (name) => (e) => setForm({ ...form, [name]: e.target.value });
  const body = () => ({ ...form, quantity: Number(form.quantity), valuePerUnit: Number(form.valuePerUnit) });
  const close = () => { setOptions(null); setError(''); setForm(fresh()); onClose(); };

  const share = async () => {
    try { const p = await currentPlace(); setForm((f) => ({ ...f, ...p })); toast.success(t('Your location was added.')); } catch (e) { toast.error(e.message); }
  };
  const look = async (e) => {
    e.preventDefault(); setError(''); setBusy(true);
    try { setOptions(await donationApi.preview(body())); } catch (err) { setError(err.message); }
    setBusy(false);
  };
  const choose = async (o) => {
    setError(''); setBusy(true);
    try {
      if (o.code === 'DONATE') {
        await donationApi.createOffer(body());
        toast.success(options.nearbyOrganisations
          ? t('Your offer is live. We have told {n} organisations near you.', { n: options.nearbyOrganisations })
          : t('Your offer is live. We will tell organisations near you as they join.'));
      } else if (o.code === 'DISCOUNT_SALE') {
        await donationApi.sellNow(body(), o.pricePerUnit);
        toast.success(t('Listed on the Farm Market at {price} each.', { price: money(o.pricePerUnit) }));
      } else { close(); setPage('farmmarket'); setBusy(false); return; }
      onDone(); close();
    } catch (err) { setError(err.message); }
    setBusy(false);
  };

  return (
    <Modal open={open} title={options ? 'What would you like to do?' : 'Produce that will not keep'} onClose={close}>
      {!options ? (
        <form onSubmit={look} className="modal-form">
          <p className="modal-copy">{t('Tell us what you have. Next we will show you what each choice could bring you.')}</p>
          <label>{t('What produce is it?')}<input value={form.product} onChange={set('product')} maxLength={100} placeholder={t('e.g. Tomatoes')} required /></label>
          <div className="form-grid">
            <label>{t('How much?')}<input type="number" min="0.01" step="any" value={form.quantity} onChange={set('quantity')} required /></label>
            <label>{t('Unit')}<select value={form.unit} onChange={set('unit')}>{UNITS.map((u) => <option key={u} value={u}>{u}</option>)}</select></label>
          </div>
          <label>{t('What would one {unit} normally sell for? (R)', { unit: form.unit })}
            <input type="number" min="0.01" step="0.01" value={form.valuePerUnit} onChange={set('valuePerUnit')} required />
          </label>
          <label>{t('Last day it is still good to collect')}<input type="date" min={inDays(0)} value={form.collectBy} onChange={set('collectBy')} required /></label>
          <label>{t('Where is it? (town)')}<input value={form.location} onChange={set('location')} maxLength={150} /></label>
          <button type="button" className="secondary" onClick={share}>{form.latitude != null ? t('Location added') : t('Use my location')}</button>
          <label>{t('How do people find you? (only shown to the organisation that collects)')}
            <textarea rows={2} value={form.pickupDetails} onChange={set('pickupDetails')} maxLength={500} />
          </label>
          <label>{t('Anything they should know about the produce?')}<input value={form.conditionNote} onChange={set('conditionNote')} maxLength={300} placeholder={t('e.g. Picked this morning')} /></label>
          {error && <div className="error">{error}</div>}
          <button className="primary full" disabled={busy}>{busy ? t('One moment...') : t('See my choices →')}</button>
        </form>
      ) : (
        <div className="modal-form">
          <p className="modal-copy">
            {options.daysLeft === 0 ? t('It must go today.') : t(options.daysLeft === 1 ? '{n} day left before it spoils.' : '{n} days left before it spoils.', { n: options.daysLeft })}
            {options.marketAveragePrice != null && <> {t('Other farmers are asking about {price} per {unit}.', { price: money(options.marketAveragePrice), unit: options.marketUnit })}</>}
          </p>
          {options.options.map((o) => (
            <div key={o.code} className="panel" style={{ padding: 16, borderColor: o.recommended ? '#77a991' : undefined }}>
              <div className="row-wrap" style={{ justifyContent: 'space-between' }}>
                <b>{t(o.title)}</b>{o.recommended && <Badge tone="good">Our suggestion</Badge>}
              </div>
              <p className="muted" style={{ margin: '6px 0' }}>{t(o.summary)}</p>
              <p style={{ margin: '4px 0 10px' }}>
                {o.code === 'DONATE'
                  ? <>{t('You get a record of your gift worth about')} <b>{money(o.estimatedValue)}</b>.{o.taxReceiptPossible && <> {t('Some organisations near you can help with a tax receipt.')}</>}</>
                  : <>{t('Could bring in up to')} <b>{money(o.estimatedValue)}</b>{o.pricePerUnit != null && <> ({money(o.pricePerUnit)} {t('each')})</>}.</>}
              </p>
              <button className={o.recommended ? 'primary' : 'secondary'} disabled={busy} onClick={() => choose(o)}>
                {o.code === 'DONATE' ? t('Offer it for free') : o.code === 'DISCOUNT_SALE' ? t('List it at {price} each', { price: money(o.pricePerUnit) }) : t('Go to the Farm Market')}
              </button>
            </div>
          ))}
          <p className="muted">{t('You are offering {q}.', { q: qty(form.quantity, form.unit) })}</p>
          {error && <div className="error">{error}</div>}
          <button className="link-btn" onClick={() => setOptions(null)}>{t('← Change my details')}</button>
        </div>
      )}
    </Modal>
  );
}
